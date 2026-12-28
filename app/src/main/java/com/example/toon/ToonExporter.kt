package com.example.toon

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import kotlin.math.ceil
import kotlin.math.min

object ToonExporter {

    private fun exportsDir(context: Context): File =
        File(context.filesDir, "exports").apply { mkdirs() }

    private fun safeFileName(title: String, ext: String): String {
        val base = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "toon_sawah" }
        return "${base}_${System.currentTimeMillis()}.$ext"
    }

    suspend fun exportPosterPng(
        context: Context,
        renderer: ToonRenderer,
        story: ParsedStory,
        timeSec: Float,
        aspect: AspectRatio,
        style: GlobalStyleState,
        watermark: WatermarkState,
        overrides: StoryOverrides,
        sceneStates: Map<Int, SceneEditorState>,
        assets: Map<String, Bitmap>,
        cleanPoster: Boolean = false
    ): ExportUiState.Done = withContext(Dispatchers.Default) {
        val bmp = Bitmap.createBitmap(aspect.width, aspect.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        renderer.render(
            canvas = canvas,
            width = aspect.width,
            height = aspect.height,
            story = story,
            timeSec = timeSec,
            aspect = aspect,
            style = style,
            watermark = watermark,
            overrides = overrides,
            sceneStates = sceneStates,
            assets = assets,
            isPosterClean = cleanPoster,
            showSelectionBox = false
        )
        val fileName = safeFileName(story.title, "png")
        val file = File(exportsDir(context), fileName)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        val saved = saveToGallery(context, file, fileName, "image/png", isVideo = false)
        bmp.recycle()
        ExportUiState.Done(
            filePath = file.absolutePath,
            fileName = fileName,
            isVideo = false,
            fileSizeMb = file.length() / (1024f * 1024f),
            durationSec = 0f,
            savedToGallery = saved,
            message = if (saved) "Poster PNG tersimpan di Galeri!" else "Poster PNG siap dibagikan!"
        )
    }

    suspend fun exportVideoMp4(
        context: Context,
        renderer: ToonRenderer,
        story: ParsedStory,
        aspect: AspectRatio,
        style: GlobalStyleState,
        watermark: WatermarkState,
        overrides: StoryOverrides,
        sceneStates: Map<Int, SceneEditorState>,
        assets: Map<String, Bitmap>,
        decodedAudio: DecodedAudio?,
        ambient: AmbientMix,
        fps: Int = 30,
        isCancelled: () -> Boolean,
        onProgress: (Float, String) -> Unit
    ): ExportUiState = withContext(Dispatchers.Default) {
        val width = (aspect.width / 2) * 2
        val height = (aspect.height / 2) * 2
        val durationSec = story.totalDuration.coerceIn(1f, 90f)
        val totalFrames = ceil(durationSec * fps).toInt().coerceAtLeast(1)
        val fileName = safeFileName(story.title, "mp4")
        val outFile = File(exportsDir(context), fileName)

        // Prepare mixed PCM audio if user uploaded audio or enabled ambient sliders
        val doorTimes = story.scenes.mapIndexedNotNull { idx, sc ->
            if (sceneStates[idx]?.doorSound == true) sc.startTime else null
        }
        val hasAudio = decodedAudio != null || ambient.wind > 0.01f || ambient.birds > 0.01f ||
            ambient.rooster > 0.01f || ambient.cow > 0.01f || ambient.footsteps > 0.01f ||
            ambient.music > 0.01f || doorTimes.isNotEmpty()
        val mixedPcm = if (hasAudio) {
            onProgress(0.02f, "Menyiapkan audio & efek suara...")
            ToonAudio.buildMixedPcm(durationSec, decodedAudio, ambient, doorTimes)
        } else null

        val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 3_600_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var videoTrack = -1
        var audioTrack = -1
        var muxerStarted = false

        try {
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var frameIndex = 0

            fun drainVideo(endOfStream: Boolean) {
                if (endOfStream) {
                    try { videoEncoder.signalEndOfInputStream() } catch (_: Exception) {}
                }
                while (true) {
                    val idx = videoEncoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000 else 0)
                    when {
                        idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) return
                        }
                        idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                videoTrack = muxer.addTrack(videoEncoder.outputFormat)
                                if (mixedPcm == null) {
                                    muxer.start()
                                    muxerStarted = true
                                } else {
                                    val aFmt = MediaFormat.createAudioFormat(
                                        MediaFormat.MIMETYPE_AUDIO_AAC,
                                        ToonAudio.DEFAULT_SAMPLE_RATE,
                                        1
                                    ).apply {
                                        setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                                        setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
                                    }
                                    val testEnc = try {
                                        MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).also {
                                            it.configure(aFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                                            it.start()
                                        }
                                    } catch (_: Exception) { null }
                                    if (testEnc != null) {
                                        // Encode audio track format lazily after muxer starts below
                                        testEnc.stop(); testEnc.release()
                                    }
                                    muxer.start()
                                    muxerStarted = true
                                }
                            }
                        }
                        idx >= 0 -> {
                            val data = videoEncoder.getOutputBuffer(idx)
                            if (data != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0 && muxerStarted) {
                                bufferInfo.presentationTimeUs = (frameIndex.toLong() * 1_000_000L) / fps
                                data.position(bufferInfo.offset)
                                data.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(videoTrack, data, bufferInfo)
                            }
                            videoEncoder.releaseOutputBuffer(idx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                        }
                    }
                }
            }

            // Render every frame straight to the encoder's Surface (fast & hardware-accelerated!)
            val env = decodedAudio?.envelope30fps
            for (i in 0 until totalFrames) {
                if (isCancelled()) {
                    try { videoEncoder.stop(); videoEncoder.release() } catch (_: Exception) {}
                    try { muxer.release() } catch (_: Exception) {}
                    outFile.delete()
                    return@withContext ExportUiState.Idle
                }
                val timeSec = i.toFloat() / fps
                val canvas = inputSurface.lockCanvas(null)
                try {
                    renderer.render(
                        canvas = canvas,
                        width = width,
                        height = height,
                        story = story,
                        timeSec = timeSec,
                        aspect = aspect,
                        style = style,
                        watermark = watermark,
                        overrides = overrides,
                        sceneStates = sceneStates,
                        assets = assets,
                        audioEnvelope = env,
                        showSelectionBox = false,
                        lipSyncEnabled = ambient.lipSyncEnabled
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }
                frameIndex = i
                drainVideo(false)
                if (i % 4 == 0 || i == totalFrames - 1) {
                    val p = (i + 1).toFloat() / totalFrames
                    onProgress(
                        0.05f + p * 0.90f,
                        "Merender frame ${i + 1} / $totalFrames (${(p * 100).toInt()}%)"
                    )
                }
            }
            drainVideo(true)
            videoEncoder.stop()
            videoEncoder.release()
            if (muxerStarted) {
                muxer.stop()
            }
            muxer.release()

            val finalFile = if (mixedPcm != null) {
                onProgress(0.96f, "Menggabungkan audio ke MP4...")
                muxAudioIntoMp4(outFile, mixedPcm, ToonAudio.DEFAULT_SAMPLE_RATE, exportsDir(context), fileName) ?: outFile
            } else outFile

            val saved = saveToGallery(context, finalFile, finalFile.name, "video/mp4", isVideo = true)
            ExportUiState.Done(
                filePath = finalFile.absolutePath,
                fileName = finalFile.name,
                isVideo = true,
                fileSizeMb = finalFile.length() / (1024f * 1024f),
                durationSec = durationSec,
                audioDurationSec = decodedAudio?.durationSec,
                savedToGallery = saved,
                message = if (saved) "Video MP4 tersimpan di Galeri Movies/ToonSawah!" else "Video MP4 selesai dibuat!"
            )
        } catch (e: Exception) {
            try { videoEncoder.stop(); videoEncoder.release() } catch (_: Exception) {}
            try { muxer.release() } catch (_: Exception) {}
            ExportUiState.Error("Gagal ekspor video: ${e.message ?: "Error tidak diketahui"}")
        }
    }

    /** Mux mono PCM encoded as AAC into an existing H.264 MP4 file. Returns new file or null on failure. */
    private fun muxAudioIntoMp4(
        videoFile: File,
        pcm: ShortArray,
        sampleRate: Int,
        outDir: File,
        baseName: String
    ): File? {
        val mergedFile = File(outDir, "m_$baseName")
        var aEnc: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var vExtractor: android.media.MediaExtractor? = null
        return try {
            vExtractor = android.media.MediaExtractor().apply { setDataSource(videoFile.absolutePath) }
            var vTrackIdx = -1
            var vFormat: MediaFormat? = null
            for (i in 0 until vExtractor.trackCount) {
                val f = vExtractor.getTrackFormat(i)
                if ((f.getString(MediaFormat.KEY_MIME) ?: "").startsWith("video/")) {
                    vTrackIdx = i; vFormat = f; break
                }
            }
            if (vTrackIdx < 0 || vFormat == null) return null
            vExtractor.selectTrack(vTrackIdx)

            val aFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            aEnc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                configure(aFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }

            muxer = MediaMuxer(mergedFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val mVideoTrack = muxer.addTrack(vFormat)
            var mAudioTrack = -1
            var muxerStarted = false

            // First encode all AAC chunks into memory list so we get exact output format cleanly
            val aacPackets = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
            var finalAudioFormat: MediaFormat? = null
            val info = MediaCodec.BufferInfo()
            var samplePos = 0
            var inDone = false
            var outDone = false
            while (!outDone) {
                if (!inDone) {
                    val iIdx = aEnc.dequeueInputBuffer(5_000)
                    if (iIdx >= 0) {
                        val buf = aEnc.getInputBuffer(iIdx)!!
                        buf.clear()
                        val remaining = pcm.size - samplePos
                        if (remaining <= 0) {
                            aEnc.queueInputBuffer(iIdx, 0, 0, (samplePos.toLong() * 1_000_000L) / sampleRate, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inDone = true
                        } else {
                            val take = min(remaining, buf.remaining() / 2)
                            for (k in 0 until take) {
                                val s = pcm[samplePos + k].toInt()
                                buf.put((s and 0xFF).toByte())
                                buf.put(((s shr 8) and 0xFF).toByte())
                            }
                            val ptsUs = (samplePos.toLong() * 1_000_000L) / sampleRate
                            aEnc.queueInputBuffer(iIdx, 0, take * 2, ptsUs, 0)
                            samplePos += take
                        }
                    }
                }
                val oIdx = aEnc.dequeueOutputBuffer(info, 5_000)
                when {
                    oIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> finalAudioFormat = aEnc.outputFormat
                    oIdx >= 0 -> {
                        val ob = aEnc.getOutputBuffer(oIdx)
                        if (ob != null && info.size > 0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            ob.position(info.offset); ob.limit(info.offset + info.size)
                            val bytes = ByteArray(info.size)
                            ob.get(bytes)
                            val copyInfo = MediaCodec.BufferInfo().apply {
                                set(0, info.size, info.presentationTimeUs, info.flags)
                            }
                            aacPackets.add(bytes to copyInfo)
                        }
                        aEnc.releaseOutputBuffer(oIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outDone = true
                    }
                }
            }
            if (finalAudioFormat != null) {
                mAudioTrack = muxer.addTrack(finalAudioFormat)
            }
            muxer.start()
            muxerStarted = true

            // Copy video packets
            val vBuf = ByteBuffer.allocate(512 * 1024)
            val vInfo = MediaCodec.BufferInfo()
            while (true) {
                val sz = vExtractor.readSampleData(vBuf, 0)
                if (sz < 0) break
                vInfo.set(0, sz, vExtractor.sampleTime, vExtractor.sampleFlags)
                muxer.writeSampleData(mVideoTrack, vBuf, vInfo)
                vExtractor.advance()
            }
            // Write audio packets
            if (mAudioTrack >= 0) {
                aacPackets.forEach { (bytes, aInfo) ->
                    muxer.writeSampleData(mAudioTrack, ByteBuffer.wrap(bytes), aInfo)
                }
            }
            if (muxerStarted) muxer.stop()
            muxer.release(); muxer = null
            aEnc.stop(); aEnc.release(); aEnc = null
            vExtractor.release(); vExtractor = null
            videoFile.delete()
            mergedFile.renameTo(videoFile)
            videoFile
        } catch (_: Exception) {
            try { aEnc?.stop(); aEnc?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            try { vExtractor?.release() } catch (_: Exception) {}
            mergedFile.delete()
            null
        }
    }

    private fun saveToGallery(context: Context, file: File, displayName: String, mime: String, isVideo: Boolean): Boolean {
        return try {
            val resolver = context.contentResolver
            val collection = if (isVideo) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        if (isVideo) "${Environment.DIRECTORY_MOVIES}/ToonSawah" else "${Environment.DIRECTORY_PICTURES}/ToonSawah"
                    )
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(collection, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { it.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareFile(context: Context, filePath: String, isVideo: Boolean) {
        val file = File(filePath)
        if (!file.exists()) return
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (isVideo) "video/mp4" else "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, if (isVideo) "Bagikan Video" else "Bagikan Poster"))
    }
}
