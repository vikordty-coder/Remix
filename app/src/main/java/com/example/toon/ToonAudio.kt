package com.example.toon

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class DecodedAudio(
    val uri: Uri,
    val displayName: String,
    val pcmMono: ShortArray,
    val sampleRate: Int,
    val durationSec: Float,
    val envelope30fps: FloatArray
)

object ToonAudio {
    const val DEFAULT_SAMPLE_RATE = 22050

    /** Decode any user-picked audio file URI into mono 16-bit PCM + 30fps lip-sync envelope. */
    suspend fun decodeAudioUri(context: Context, uri: Uri, displayName: String): DecodedAudio =
        withContext(Dispatchers.IO) {
            val extractor = MediaExtractor()
            extractor.setDataSource(context, uri, null)
            var trackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    trackIndex = i
                    format = f
                    break
                }
            }
            require(trackIndex >= 0 && format != null) { "File bukan audio yang didukung" }
            extractor.selectTrack(trackIndex)

            val mime = format.getString(MediaFormat.KEY_MIME)!!
            val srcRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val srcChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            val codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            val outChunks = mutableListOf<ShortArray>()
            var totalFrames = 0
            var inputDone = false
            var outputDone = false
            val maxSeconds = 120

            try {
                while (!outputDone) {
                    if (!inputDone) {
                        val inIdx = codec.dequeueInputBuffer(10_000)
                        if (inIdx >= 0) {
                            val inBuf = codec.getInputBuffer(inIdx)!!
                            val sz = extractor.readSampleData(inBuf, 0)
                            if (sz < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sz, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                    val outIdx = codec.dequeueOutputBuffer(info, 10_000)
                    if (outIdx >= 0) {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            val nShorts = shortBuf.remaining()
                            val interleaved = ShortArray(nShorts)
                            shortBuf.get(interleaved)
                            val frames = nShorts / srcChannels
                            val mono = ShortArray(frames)
                            for (f in 0 until frames) {
                                var sum = 0
                                for (ch in 0 until srcChannels) sum += interleaved[f * srcChannels + ch]
                                mono[f] = (sum / srcChannels).toShort()
                            }
                            outChunks.add(mono)
                            totalFrames += frames
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0 || totalFrames > srcRate * maxSeconds) {
                            outputDone = true
                        }
                    }
                }
            } finally {
                codec.stop()
                codec.release()
                extractor.release()
            }

            // Downsample/copy to mono buffer at target rate
            val rawMono = ShortArray(totalFrames)
            var offset = 0
            outChunks.forEach {
                System.arraycopy(it, 0, rawMono, offset, it.size)
                offset += it.size
            }
            val resampled = if (srcRate == DEFAULT_SAMPLE_RATE) rawMono else resample(rawMono, srcRate, DEFAULT_SAMPLE_RATE)
            val durSec = resampled.size.toFloat() / DEFAULT_SAMPLE_RATE
            val env = computeEnvelope30fps(resampled, DEFAULT_SAMPLE_RATE)
            DecodedAudio(uri, displayName, resampled, DEFAULT_SAMPLE_RATE, durSec, env)
        }

    private fun resample(src: ShortArray, srcRate: Int, dstRate: Int): ShortArray {
        val ratio = srcRate.toFloat() / dstRate.toFloat()
        val dstLen = (src.size / ratio).toInt().coerceAtLeast(1)
        val out = ShortArray(dstLen)
        for (i in 0 until dstLen) {
            val sIdx = (i * ratio).toInt().coerceIn(0, src.lastIndex)
            out[i] = src[sIdx]
        }
        return out
    }

    fun computeEnvelope30fps(pcm: ShortArray, sampleRate: Int): FloatArray {
        val step = max(1, sampleRate / 30)
        val count = max(1, pcm.size / step)
        val raw = FloatArray(count)
        var maxVal = 0.001f
        for (i in 0 until count) {
            val start = i * step
            val end = min(pcm.size, start + step)
            var sumSq = 0.0
            for (j in start until end) {
                val n = pcm[j] / 32768f
                sumSq += n * n
            }
            val rms = sqrt(sumSq / max(1, end - start)).toFloat()
            raw[i] = rms
            if (rms > maxVal) maxVal = rms
        }
        return FloatArray(count) { i -> (raw[i] / maxVal).coerceIn(0f, 1f) }
    }

    /** Synthesize combined voice + ambient mix PCM for export or preview. */
    fun buildMixedPcm(
        durationSec: Float,
        voice: DecodedAudio?,
        ambient: AmbientMix,
        doorTimes: List<Float> = emptyList(),
        sampleRate: Int = DEFAULT_SAMPLE_RATE
    ): ShortArray {
        val totalSamples = (durationSec * sampleRate).toInt().coerceAtLeast(sampleRate)
        val out = ShortArray(totalSamples)
        val hasAmbient = ambient.wind > 0.01f || ambient.birds > 0.01f || ambient.rooster > 0.01f ||
            ambient.cow > 0.01f || ambient.footsteps > 0.01f || ambient.music > 0.01f || doorTimes.isNotEmpty()
        if (voice == null && !hasAmbient) return out

        val rng = Random(42)
        var lpWind = 0f
        val chords = arrayOf(
            floatArrayOf(261.63f, 329.63f, 392.00f), // C
            floatArrayOf(220.00f, 261.63f, 329.63f), // Am
            floatArrayOf(174.61f, 220.00f, 261.63f), // F
            floatArrayOf(196.00f, 246.94f, 293.66f)  // G
        )

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            var sample = 0f
            if (voice != null && i < voice.pcmMono.size) {
                sample += (voice.pcmMono[i] / 32768f) * ambient.voiceVolume.coerceIn(0f, 1.5f)
            }
            if (ambient.wind > 0.01f) {
                val n = rng.nextFloat() * 2f - 1f
                lpWind = lpWind * 0.96f + n * 0.04f
                sample += lpWind * ambient.wind * 0.28f * (0.65f + 0.35f * sin(t * 0.4f))
            }
            if (ambient.birds > 0.01f) {
                val phase = t % 2.7f
                if (phase < 0.18f) {
                    val f = 2200f + sin(phase * 42f) * 450f
                    sample += sin(2.0 * PI * f * t).toFloat() * ambient.birds * 0.06f * sin(phase / 0.18f * PI).toFloat()
                }
            }
            if (ambient.rooster > 0.01f) {
                val phase = t % 6.5f
                if (phase in 0.2f..1.1f) {
                    val p = (phase - 0.2f) / 0.9f
                    val f = 680f + sin(p * PI).toFloat() * 520f
                    sample += sin(2.0 * PI * f * t).toFloat() * ambient.rooster * 0.12f * sin(p * PI).toFloat()
                }
            }
            if (ambient.cow > 0.01f) {
                val phase = t % 7.5f
                if (phase in 0.4f..1.7f) {
                    val p = (phase - 0.4f) / 1.3f
                    val f = 140f - p * 25f
                    sample += sin(2.0 * PI * f * t).toFloat() * ambient.cow * 0.15f * sin(p * PI).toFloat()
                }
            }
            if (ambient.footsteps > 0.01f) {
                val phase = t % 0.52f
                if (phase < 0.055f) {
                    val env = 1f - phase / 0.055f
                    sample += (rng.nextFloat() * 2f - 1f) * env * env * ambient.footsteps * 0.16f
                }
            }
            if (ambient.music > 0.01f) {
                val ch = chords[((t / 3.0f).toInt()) % chords.size]
                val pad = (sin(2 * PI * ch[0] * t) + sin(2 * PI * ch[1] * t) + sin(2 * PI * ch[2] * t)) / 3.0
                sample += pad.toFloat() * ambient.music * 0.08f
            }
            for (dt in doorTimes) {
                val d = t - dt
                if (d in 0f..0.45f) {
                    val creak = sin(2.0 * PI * (240.0 + d * 180.0) * d).toFloat() * (1f - d / 0.45f) * 0.18f
                    sample += creak
                }
            }
            out[i] = (sample.coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
        }
        return out
    }
}

class ToonAudioPlayer {
    private val lock = Any()
    private val generation = java.util.concurrent.atomic.AtomicInteger(0)
    @Volatile
    private var activeThread: Thread? = null
    @Volatile
    private var activeTrack: AudioTrack? = null
    @Volatile
    private var volumeGain: Float = 1f

    fun setVolume(gain: Float) {
        volumeGain = gain.coerceIn(0f, 1.5f)
    }

    fun playFrom(pcm: ShortArray, sampleRate: Int, startSec: Float, gain: Float = volumeGain) {
        volumeGain = gain.coerceIn(0f, 1.5f)
        val gen = generation.incrementAndGet()
        releaseTrackOnly()
        if (pcm.isEmpty() || sampleRate <= 0) return
        val startSample = (startSec * sampleRate).toInt().coerceIn(0, pcm.lastIndex)
        if (pcm.size - startSample < 64) return

        val thread = Thread({
            var at: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                // Generous streaming buffer (~0.35s) prevents underrun glitches when UI renders Canvas frames
                val bufBytes = max(minBuf * 4, (sampleRate * 2 * 35) / 100)
                at = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (generation.get() != gen) {
                    at.release()
                    return@Thread
                }
                synchronized(lock) {
                    if (generation.get() != gen) {
                        at.release()
                        return@Thread
                    }
                    activeTrack = at
                }

                val chunkSize = 2048
                val buf = ShortArray(chunkSize)
                var pos = startSample
                var writtenTotal = 0
                val fadeSamples = 160
                var started = false

                while (generation.get() == gen && pos < pcm.size) {
                    val count = min(chunkSize, pcm.size - pos)
                    val curGain = volumeGain
                    for (i in 0 until count) {
                        var s = pcm[pos + i].toFloat() * curGain
                        if (writtenTotal + i < fadeSamples) {
                            s *= (writtenTotal + i).toFloat() / fadeSamples
                        }
                        buf[i] = s.coerceIn(-32767f, 32767f).toInt().toShort()
                    }
                    val written = at.write(buf, 0, count, AudioTrack.WRITE_BLOCKING)
                    if (written <= 0) break
                    pos += written
                    writtenTotal += written
                    // Pre-fill first chunk before starting playback so audio never clicks or starves on start
                    if (!started && generation.get() == gen) {
                        at.play()
                        started = true
                    }
                }
                // Let the tail drain cleanly if not cancelled
                if (generation.get() == gen && started) {
                    val waitMs = ((bufBytes / 2).toLong() * 1000L / sampleRate).coerceIn(60L, 400L)
                    try {
                        Thread.sleep(waitMs)
                    } catch (_: InterruptedException) {
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (at != null) {
                    synchronized(lock) {
                        if (activeTrack === at) activeTrack = null
                    }
                    try {
                        at.pause()
                        at.flush()
                        at.release()
                    } catch (_: Exception) {
                    }
                }
            }
        }, "ToonAudioStream-$gen").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY - 1
        }
        activeThread = thread
        thread.start()
    }

    private fun releaseTrackOnly() {
        val oldThread = activeThread
        activeThread = null
        oldThread?.interrupt()
        val oldTrack = synchronized(lock) {
            val t = activeTrack
            activeTrack = null
            t
        }
        if (oldTrack != null) {
            try {
                oldTrack.pause()
                oldTrack.flush()
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        generation.incrementAndGet()
        releaseTrackOnly()
    }
}
