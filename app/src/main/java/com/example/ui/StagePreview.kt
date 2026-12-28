package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toon.StudioUiState
import com.example.toon.ToonRenderer
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

private fun formatMmSs(sec: Float): String {
    val total = sec.coerceAtLeast(0f).toInt()
    val m = total / 60
    val s = total % 60
    return "%02d:%02d".format(m, s)
}

@Composable
fun StagePreview(
    state: StudioUiState,
    renderer: ToonRenderer,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onJumpScene: (Int) -> Unit,
    onDragLayer: (Float, Float) -> Unit,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onOpenJsonMaster: () -> Unit = {},
    onOpenAudioTool: () -> Unit = {},
    onOpenTextTool: () -> Unit = {},
    onOpenCoverExport: () -> Unit = {},
    onOpenAddScene: () -> Unit = {},
    isFullscreen: Boolean = false,
    onToggleFullscreen: () -> Unit = {},
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ratio = state.aspect.width.toFloat() / max(1, state.aspect.height)
    val sceneIdx = state.activeSceneIndex
    val isMuted = state.ambient.voiceVolume <= 0.01f
    val timelineScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Video Preview Stage (fills vertically like CapCut)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (compactMode) Modifier.height(210.dp)
                    else Modifier.weight(1f)
                )
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(ratio, matchHeightConstraintsFirst = true)
                    .clipToBounds()
                    .background(Color.Black)
                    .pointerInput(state.selectedLayerId, state.selectedFreeTextId, state.activeSceneIndex) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dx = dragAmount.x / max(1f, size.width.toFloat())
                            val dy = dragAmount.y / max(1f, size.height.toFloat())
                            onDragLayer(dx, dy)
                        }
                    }
                    .testTag("live_stage_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                    @Suppress("UNUSED_VARIABLE")
                    val tick = state.renderTick
                    drawIntoCanvas { canvas ->
                        renderer.render(
                            canvas = canvas.nativeCanvas,
                            width = size.width.toInt().coerceAtLeast(1),
                            height = size.height.toInt().coerceAtLeast(1),
                            story = state.story,
                            timeSec = state.currentTime,
                            aspect = state.aspect,
                            style = state.globalStyle,
                            watermark = state.watermark,
                            overrides = state.overrides,
                            sceneStates = state.sceneStates,
                            assets = state.assets,
                            audioEnvelope = state.decodedAudio?.envelope30fps,
                            selectedLayerId = state.selectedLayerId,
                            showSelectionBox = state.selectedLayerId != null || state.selectedFreeTextId != null,
                            lipSyncEnabled = state.ambient.lipSyncEnabled,
                            selectedFreeTextId = state.selectedFreeTextId
                        )
                    }
                }
            }
        }

        // Clean CapCut Single Transport Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.testTag("fullscreen_button")
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                    contentDescription = if (isFullscreen) "Keluar layar penuh" else "Layar penuh",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.testTag("play_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (state.isPlaying) "Jeda" else "Putar",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onOpenJsonMaster,
                modifier = Modifier.testTag("status_json_pill")
            ) {
                Icon(
                    Icons.Rounded.Code,
                    contentDescription = "Buka JSON",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onUndo,
                enabled = state.canUndo,
                modifier = Modifier.testTag("undo_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo",
                    tint = if (state.canUndo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(
                onClick = onRedo,
                enabled = state.canRedo,
                modifier = Modifier.testTag("redo_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Redo,
                    contentDescription = "Redo",
                    tint = if (state.canRedo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        if (!isFullscreen && !compactMode) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.5.dp)

            // CapCut Multi-Track Timeline Section
            CapCutTimeline(
                state = state,
                renderer = renderer,
                timelineScroll = timelineScroll,
                isMuted = isMuted,
                sceneIdx = sceneIdx,
                onSeek = onSeek,
                onJumpScene = onJumpScene,
                onToggleMute = onToggleMute,
                onOpenCoverExport = onOpenCoverExport,
                onOpenAddScene = onOpenAddScene,
                onOpenAudioTool = onOpenAudioTool,
                onOpenTextTool = onOpenTextTool
            )
        }
    }
}

@Composable
private fun CapCutTimeline(
    state: StudioUiState,
    renderer: ToonRenderer,
    timelineScroll: androidx.compose.foundation.ScrollState,
    isMuted: Boolean,
    sceneIdx: Int,
    onSeek: (Float) -> Unit,
    onJumpScene: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onOpenCoverExport: () -> Unit,
    onOpenAddScene: () -> Unit,
    onOpenAudioTool: () -> Unit,
    onOpenTextTool: () -> Unit
) {
    val activeScene = state.story.scenes.getOrNull(sceneIdx)
    val coverBmp = remember(state.story.title, sceneIdx, activeScene?.placeId, state.overrides.hashCode(), state.sceneStates[sceneIdx]?.hashCode(), state.aspect.id) {
        renderer.getSceneThumbnail(
            story = state.story,
            sceneIndex = sceneIdx,
            aspect = state.aspect,
            style = state.globalStyle,
            overrides = state.overrides,
            sceneStates = state.sceneStates,
            assets = state.assets
        )
    }

    val totalSec = max(0.5f, state.story.totalDuration)
    val tickStep = 2
    val maxTicks = max(2, ceil(totalSec / tickStep).toInt())
    val pxPerSec = 52.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D10))
            .padding(top = 6.dp, bottom = 10.dp)
    ) {
        val halfWidth = maxWidth / 2

        Column(modifier = Modifier.fillMaxWidth()) {
            // Time Ruler Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatMmSs(state.currentTime)} / ${formatMmSs(totalSec)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(halfWidth - 12.dp)
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(timelineScroll),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (t in 0..maxTicks) {
                        val sec = t * tickStep
                        Text(
                            text = formatMmSs(sec.toFloat()),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.width(pxPerSec * tickStep)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Main Video Filmstrip Row (left controls + right filmstrip anchored at center playhead)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Control Cluster (Bisukan audio + Sampul)
                Row(
                    modifier = Modifier
                        .width(halfWidth - 6.dp)
                        .padding(start = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute / Bisukan audio button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .width(52.dp)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleMute)
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag("timeline_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isMuted) "Aktifkan audio" else "Bisukan audio",
                            tint = if (isMuted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (isMuted) "Suara\nmati" else "Bisukan\naudio",
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            textAlign = TextAlign.Center,
                            color = if (isMuted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }

                    // Cover / Sampul thumbnail card
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCoverExport)
                            .testTag("timeline_cover_button")
                    ) {
                        Image(
                            bitmap = coverBmp.asImageBitmap(),
                            contentDescription = "Simpan sampul",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.36f))
                        )
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Sampul",
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Right Filmstrip Track (actual scene thumbnails!)
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .horizontalScroll(timelineScroll)
                            .padding(end = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        state.story.scenes.forEachIndexed { idx, sc ->
                            val active = idx == sceneIdx
                            val bmp = remember(state.story.title, idx, sc.placeId, sc.text.hashCode(), state.overrides.hashCode(), state.sceneStates[idx]?.hashCode(), state.aspect.id) {
                                renderer.getSceneThumbnail(
                                    story = state.story,
                                    sceneIndex = idx,
                                    aspect = state.aspect,
                                    style = state.globalStyle,
                                    overrides = state.overrides,
                                    sceneStates = state.sceneStates,
                                    assets = state.assets
                                )
                            }
                            val clipWidth = (sc.duration * 36f).coerceIn(76f, 220f).dp
                            val tiles = max(2, floor(clipWidth.value / 38f).toInt())
                            Surface(
                                onClick = {
                                    onJumpScene(idx)
                                    onSeek(sc.startTime)
                                },
                                shape = RoundedCornerShape(6.dp),
                                border = if (active) BorderStroke(1.5.dp, Color.White) else null,
                                color = Color.Black,
                                modifier = Modifier
                                    .width(clipWidth)
                                    .height(54.dp)
                                    .testTag("timeline_scene_$idx")
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        repeat(tiles) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "Adegan ${idx + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Black.copy(alpha = 0.6f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "A${idx + 1} · ${"%.1f".format(sc.duration)}s",
                                            fontSize = 8.sp,
                                            color = if (active) MaterialTheme.colorScheme.primary else Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CapCut White Square "+" Add Button pinned on right edge
                    Surface(
                        onClick = onOpenAddScene,
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(34.dp)
                            .testTag("timeline_add_scene_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Atur adegan",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Track 2: + Tambahkan audio
            val aud = state.decodedAudio
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(halfWidth - 6.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Surface(
                        onClick = onOpenAudioTool,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(34.dp)
                            .testTag("timeline_audio_icon")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.MusicNote,
                                contentDescription = "Buka Audio",
                                tint = if (aud != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    onClick = onOpenAudioTool,
                    shape = RoundedCornerShape(6.dp),
                    color = if (aud != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .padding(end = 10.dp)
                        .testTag("timeline_add_audio_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            if (aud != null) Icons.Rounded.GraphicEq else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (aud != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (aud != null) "${aud.displayName} (${"%.1f".format(aud.durationSec)}s)" else "Tambahkan audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (aud != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Track 3: + Tambahkan teks
            val currentSub = state.sceneStates[sceneIdx]?.customText?.ifBlank { activeScene?.text ?: "" } ?: activeScene?.text.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(halfWidth - 6.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Surface(
                        onClick = onOpenTextTool,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(34.dp)
                            .testTag("timeline_text_icon")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.TextFields,
                                contentDescription = "Buka Teks",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    onClick = onOpenTextTool,
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .padding(end = 10.dp)
                        .testTag("timeline_add_text_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (currentSub.isNotBlank()) currentSub else "Tambahkan teks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Fixed Center White Playhead Line (classic CapCut signature!)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
                .width(2.dp)
                .height(166.dp)
                .background(Color.White)
        )
    }
}
