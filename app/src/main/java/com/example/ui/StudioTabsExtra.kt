package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.toon.KeyframeEasing
import com.example.toon.MotionPreset
import com.example.toon.StudioUiState
import com.example.toon.ToonCatalog
import com.example.toon.ToonStudioViewModel

@Composable
fun LatarTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.importBgPhoto(uri)
    }
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importAssetZip(uri)
    }
    val scIdx = state.activeSceneIndex
    val curScene = state.story.scenes.getOrNull(scIdx)
    val ed = state.activeSceneEditor
    val activeTw = state.overrides.timeWeatherId.ifBlank { curScene?.timeWeather ?: "siang" }
    val activeCrop = state.overrides.cropId.ifBlank { curScene?.cropType ?: "padi" }
    val importedBgs = state.importedAssets.filter { it.kind == "bg" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ZIP Import Card for b_nama / t_nama / x_nama_pose / o_nama
        StudioCard(
            title = "Impor Paket Aset ZIP (${state.importedAssets.size})",
            icon = Icons.Outlined.FolderZip,
            accent = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = "Format: b_nama.jpg (latar), t_nama.png (tokoh), x_nama_pose.png (pose), o_nama.png (objek).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("latar_import_zip_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Outlined.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Impor ZIP Aset", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pick_bg_photo_button")
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Foto")
                }
            }
            if (importedBgs.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Latar dari ZIP (${importedBgs.size}):", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    importedBgs.forEach { entry ->
                        val bmp = state.assets[entry.key]
                        val active = ed.bg?.assetId == entry.key
                        Surface(
                            onClick = { vm.applyImportedBg(entry) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.width(116.dp)
                        ) {
                            Column {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = entry.baseName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.6f)
                                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                    )
                                }
                                Text(
                                    text = entry.baseName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (ed.bg != null) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.copyBgToAllScenes() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Terapkan ke Semua")
                    }
                    OutlinedButton(
                        onClick = { vm.updateActiveSceneEditor { it.copy(bg = null) } },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus latar foto")
                    }
                }
                ed.bg.let { bg ->
                    StudioSlider("Zoom Latar", bg.zoom, 0.7f..2.2f, "${(bg.zoom * 100).toInt()}%", { z ->
                        vm.updateActiveSceneEditor(recordUndo = false) { it.copy(bg = bg.copy(zoom = z)) }
                    })
                    StudioSlider("Kecerahan", bg.brightness, 50f..150f, "${bg.brightness.toInt()}%", { b ->
                        vm.updateActiveSceneEditor(recordUndo = false) { it.copy(bg = bg.copy(brightness = b)) }
                    })
                }
            }
        }

        // 200+ Canvas-Drawn Backgrounds
        StudioCard(title = "Latar Canvas (${ToonCatalog.ALL_PLACES.size}+)", icon = Icons.Outlined.Landscape) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToonCatalog.PLACES_BY_CATEGORY.keys.forEach { cat ->
                    FilterChip(
                        selected = cat == state.activePlaceCategory,
                        onClick = { vm.setPlaceCategory(cat) },
                        label = { Text(cat, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val places = ToonCatalog.PLACES_BY_CATEGORY[state.activePlaceCategory].orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                places.forEach { place ->
                    val active = (state.overrides.placeId.ifBlank { curScene?.placeId }) == place.id && ed.bg == null
                    val thumb = remember(place.id, activeTw, activeCrop) {
                        vm.renderer.getPlaceThumbnail(place.id, activeTw, activeCrop).asImageBitmap()
                    }
                    Surface(
                        onClick = {
                            vm.updateActiveSceneEditor(recordUndo = false) { it.copy(bg = null) }
                            vm.setSceneBackgroundInJson(place.id)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            if (active) 2.dp else 1.dp,
                            if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.width(124.dp)
                    ) {
                        Column {
                            Image(
                                bitmap = thumb,
                                contentDescription = place.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.6f)
                                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            )
                            Text(
                                text = place.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            if (state.overrides.placeId.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { vm.updateOverrides { it.copy(placeId = "") } }) {
                    Text("Ikut Lokasi Naskah")
                }
            }
        }

        // Weather, House & Crops
        StudioCard(title = "Cuaca, Rumah & Tanaman", icon = Icons.Outlined.WbSunny, accent = MaterialTheme.colorScheme.secondary) {
            val houseOpts = listOf("" to "Otomatis (Ikut Lokasi)") + ToonCatalog.HOUSES.entries.map { it.key to it.value }
            val twOpts = listOf("" to "Otomatis (Ikut Naskah)") + ToonCatalog.TIME_WEATHER.entries.map { it.key to it.value.name }
            val cropOpts = listOf("" to "Otomatis") + ToonCatalog.CROPS.entries.map { it.key to it.value.name }
            val stageOpts = listOf("" to "Otomatis", "bibit" to "Bibit", "muda" to "Muda / Hijau", "kuning" to "Panen / Kuning")

            StudioDropdown(
                label = "Waktu & Cuaca",
                selectedText = twOpts.find { it.first == state.overrides.timeWeatherId }?.second ?: "Otomatis",
                options = twOpts,
                selectedKey = state.overrides.timeWeatherId,
                onSelect = { v -> vm.updateOverrides { it.copy(timeWeatherId = v) } },
                testTag = "weather_dropdown"
            )
            Spacer(Modifier.height(8.dp))
            StudioDropdown(
                label = "Rumah / Bangunan",
                selectedText = houseOpts.find { it.first == state.overrides.houseId }?.second ?: "Otomatis",
                options = houseOpts,
                selectedKey = state.overrides.houseId,
                onSelect = { v -> vm.updateOverrides { it.copy(houseId = v) } }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioDropdown(
                    label = "Tanaman (55)",
                    selectedText = cropOpts.find { it.first == state.overrides.cropId }?.second ?: "Otomatis",
                    options = cropOpts,
                    selectedKey = state.overrides.cropId,
                    onSelect = { v -> vm.updateOverrides { it.copy(cropId = v) } },
                    modifier = Modifier.weight(1f)
                )
                StudioDropdown(
                    label = "Umur",
                    selectedText = stageOpts.find { it.first == state.overrides.cropStage }?.second ?: "Otomatis",
                    options = stageOpts,
                    selectedKey = state.overrides.cropStage,
                    onSelect = { v -> vm.updateOverrides { it.copy(cropStage = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            StudioToggleRow(
                label = "Efek bulu ayam melayang (Adegan ${scIdx + 1})",
                checked = ed.chickenFeathersOverride ?: (state.globalStyle.showChickenFeathers || "bulu_ayam" in (curScene?.effects ?: emptyList())),
                onCheckedChange = { c -> vm.setChickenFeathersOverride(c) }
            )
            StudioToggleRow(
                label = "Tampilkan bulu ayam di semua adegan",
                checked = state.globalStyle.showChickenFeathers,
                onCheckedChange = { vm.toggleGlobalChickenFeathers() }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun KameraTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val scIdx = state.activeSceneIndex
    val curScene = state.story.scenes.getOrNull(scIdx)
    val ed = state.activeSceneEditor
    val gs = state.globalStyle
    val sceneU = if (curScene != null) {
        ((state.currentTime - curScene.startTime) / curScene.duration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    } else 0f

    var camZoom by remember(scIdx) { mutableFloatStateOf(1.15f) }
    var camPanX by remember(scIdx) { mutableFloatStateOf(0f) }
    var camPanY by remember(scIdx) { mutableFloatStateOf(0f) }
    var camEasing by remember { mutableStateOf(KeyframeEasing.EASE_IN_OUT) }

    val chars = state.story.characters
    var selectedCharId by remember(chars) { mutableStateOf(chars.firstOrNull()?.id.orEmpty()) }
    if (chars.none { it.id == selectedCharId } && chars.isNotEmpty()) {
        selectedCharId = chars.first().id
    }
    var charOffX by remember(scIdx, selectedCharId) { mutableFloatStateOf(0f) }
    var charOffZ by remember(scIdx, selectedCharId) { mutableFloatStateOf(0f) }
    var charScale by remember(scIdx, selectedCharId) { mutableFloatStateOf(1f) }
    var charExpr by remember(scIdx, selectedCharId) { mutableStateOf("") }
    var charAction by remember(scIdx, selectedCharId) { mutableStateOf("") }
    var charEasing by remember { mutableStateOf(KeyframeEasing.EASE_IN_OUT) }

    val oneTapPresets = listOf(
        "auto" to "Otomatis",
        "dekati" to "Dekati",
        "jauhi" to "Jauhi",
        "geser" to "Geser",
        "naik" to "Naik",
        "fokus_wajah" to "Fokus Wajah"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // One-tap Camera Presets
        StudioCard(title = "Preset Kamera Sekali Ketuk (A${scIdx + 1})", icon = Icons.Outlined.Videocam) {
            Text(
                text = "Otomatis membuat keyframe awal–akhir halus di adegan ini.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                oneTapPresets.forEach { (id, label) ->
                    val mappedMove = when (id) {
                        "dekati" -> "in"
                        "jauhi" -> "out"
                        "geser" -> "kanan"
                        "naik" -> "tilt"
                        else -> ""
                    }
                    val active = (id == "fokus_wajah" && ed.shotOverride == "close") ||
                        (id == "auto" && ed.camMoveOverride.isBlank() && ed.camKeyframes.isEmpty()) ||
                        (mappedMove.isNotEmpty() && ed.camMoveOverride == mappedMove)
                    FilterChip(
                        selected = active,
                        onClick = { vm.applyCameraPresetWithKeyframes(id) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("cam_preset_$id")
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioDropdown(
                    label = "Angle Shot",
                    selectedText = ToonCatalog.CAM_SHOT_OPTIONS.find { it.first == ed.shotOverride }?.second ?: "Ikut naskah",
                    options = ToonCatalog.CAM_SHOT_OPTIONS,
                    selectedKey = ed.shotOverride,
                    onSelect = { v -> vm.updateActiveSceneEditor { it.copy(shotOverride = v) } },
                    modifier = Modifier.weight(1f)
                )
                StudioDropdown(
                    label = "Gerak Dasar",
                    selectedText = ToonCatalog.CAM_MOVE_OPTIONS.find { it.first == ed.camMoveOverride }?.second ?: "Ikut naskah",
                    options = ToonCatalog.CAM_MOVE_OPTIONS,
                    selectedKey = ed.camMoveOverride,
                    onSelect = { v -> vm.updateActiveSceneEditor { it.copy(camMoveOverride = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Camera Keyframe Editor
        StudioCard(
            title = "Keyframe Kamera (${ed.camKeyframes.size}) • ${(sceneU * 100).toInt()}%",
            icon = Icons.Outlined.CameraAlt,
            accent = MaterialTheme.colorScheme.primary,
            trailing = {
                if (ed.camKeyframes.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { vm.clearCameraKeyframes() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Reset") }
                }
            }
        ) {
            if (ed.camKeyframes.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ed.camKeyframes.forEach { kf ->
                        Surface(
                            onClick = {
                                vm.jumpToSceneRatio(kf.timeRatio)
                                camZoom = kf.zoom
                                camPanX = kf.panX
                                camPanY = kf.panY
                                camEasing = kf.easing
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp)
                            ) {
                                Text(
                                    text = "◆ ${(kf.timeRatio * 100).toInt()}% • ${"%.1f".format(kf.zoom)}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { vm.deleteCameraKeyframe(kf.id) }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Hapus keyframe", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Text("Easing Halus", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KeyframeEasing.entries.forEach { ez ->
                    FilterChip(
                        selected = camEasing == ez,
                        onClick = { camEasing = ez },
                        label = { Text(ez.label) }
                    )
                }
            }
            StudioSlider("Zoom", camZoom, 0.6f..2.2f, "${"%.2f".format(camZoom)}x", { camZoom = it })
            StudioSlider("Geser Kiri/Kanan (X)", camPanX, -3f..3f, "${"%.1f".format(camPanX)}", { camPanX = it })
            StudioSlider("Naik/Turun (Y)", camPanY, -1.2f..1.2f, "${"%.2f".format(camPanY)}", { camPanY = it })
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { vm.addCameraKeyframe(camZoom, camPanX, camPanY, camEasing) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_cam_kf_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Simpan Keyframe Kamera (${(sceneU * 100).toInt()}%)", fontWeight = FontWeight.Bold)
            }
        }

        // Character Animation & Keyframes
        if (chars.isNotEmpty()) {
            val activeChar = chars.find { it.id == selectedCharId } ?: chars.first()
            val cKfs = ed.charKeyframes[activeChar.id].orEmpty()
            val walkOv = ed.charWalkingOverrides[activeChar.id]
            val speakOv = ed.charSpeakingOverrides[activeChar.id]
            val exprOpts = listOf("" to "Tetap") + ToonCatalog.EXPRESSIONS.map { it to it.replaceFirstChar { c -> c.uppercase() } }

            StudioCard(
                title = "Animasi & Keyframe Tokoh (${cKfs.size})",
                icon = Icons.Outlined.DirectionsWalk,
                accent = MaterialTheme.colorScheme.secondary,
                trailing = {
                    if (cKfs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { vm.clearCharKeyframes(activeChar.id) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Reset") }
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chars.forEach { ch ->
                        FilterChip(
                            selected = ch.id == activeChar.id,
                            onClick = { selectedCharId = ch.id },
                            label = { Text(ToonCatalog.characterLabel(ch.type)) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = walkOv == true,
                        onClick = { vm.setCharWalkingOverride(activeChar.id, if (walkOv == true) null else true) },
                        leadingIcon = { Icon(Icons.Outlined.DirectionsWalk, null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Jalan") },
                        modifier = Modifier.weight(1f).testTag("toggle_char_walk")
                    )
                    FilterChip(
                        selected = speakOv == true,
                        onClick = { vm.setCharSpeakingOverride(activeChar.id, if (speakOv == true) null else true) },
                        leadingIcon = { Icon(Icons.Outlined.RecordVoiceOver, null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Bicara") },
                        modifier = Modifier.weight(1f).testTag("toggle_char_speak")
                    )
                }
                Spacer(Modifier.height(6.dp))
                val curActOverride = ed.charActionOverrides[activeChar.id].orEmpty()
                val quickActions = listOf(
                    "" to "Otomatis",
                    "ganti" to "Ganti-ganti",
                    "jalan" to "Jalan",
                    "lompat" to "Lompat",
                    "bicara" to "Bicara",
                    "goreng" to "Masak",
                    "duduk" to "Duduk",
                    "tidur" to "Tidur",
                    "melayang" to "Melayang"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickActions.forEach { (key, label) ->
                        FilterChip(
                            selected = curActOverride == key,
                            onClick = { vm.setCharActionOverride(activeChar.id, key.ifBlank { null }) },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("quick_action_${key.ifBlank { "auto" }}")
                        )
                    }
                }
                if (cKfs.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cKfs.forEach { kf ->
                            Surface(
                                onClick = {
                                    vm.jumpToSceneRatio(kf.timeRatio)
                                    charOffX = kf.x
                                    charOffZ = kf.z
                                    charScale = kf.scale
                                    charExpr = kf.expression
                                    charAction = kf.action
                                    charEasing = kf.easing
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp)
                                ) {
                                    val actSuffix = kf.action.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                                    Text(
                                        text = "◆ ${(kf.timeRatio * 100).toInt()}% • ${"%.1f".format(kf.scale)}x$actSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { vm.deleteCharKeyframe(activeChar.id, kf.id) }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Hapus keyframe tokoh", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyframeEasing.entries.forEach { ez ->
                        FilterChip(
                            selected = charEasing == ez,
                            onClick = { charEasing = ez },
                            label = { Text(ez.label) }
                        )
                    }
                }
                StudioSlider("Geser Posisi X", charOffX, -3.5f..3.5f, "${"%.1f".format(charOffX)}", { charOffX = it })
                StudioSlider("Maju/Mundur Z", charOffZ, -2.5f..2.5f, "${"%.1f".format(charOffZ)}", { charOffZ = it })
                StudioSlider("Ukuran Tokoh", charScale, 0.5f..1.8f, "${(charScale * 100).toInt()}%", { charScale = it })
                StudioDropdown(
                    label = "Ekspresi di Keyframe",
                    selectedText = exprOpts.find { it.first == charExpr }?.second ?: "Tetap",
                    options = exprOpts,
                    selectedKey = charExpr,
                    onSelect = { charExpr = it }
                )
                Spacer(Modifier.height(6.dp))
                StudioDropdown(
                    label = "Animasi / Aksi di Keyframe",
                    selectedText = ToonCatalog.CHARACTER_ACTIONS.find { it.first == charAction }?.second ?: "Otomatis",
                    options = ToonCatalog.CHARACTER_ACTIONS,
                    selectedKey = charAction,
                    onSelect = { charAction = it },
                    testTag = "char_kf_action_dropdown"
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { vm.addCharKeyframe(activeChar.id, charOffX, charOffZ, charScale, charExpr, charEasing, charAction) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_char_kf_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF1A1400))
                    Spacer(Modifier.width(6.dp))
                    Text("Simpan Keyframe Tokoh (${(sceneU * 100).toInt()}%)", fontWeight = FontWeight.Bold, color = Color(0xFF1A1400))
                }
            }
        }

        // Global Motion Presets (breathing, sway, walk speed & intensity)
        StudioCard(title = "Gaya Gerak Animasi", icon = Icons.Outlined.CameraAlt, accent = MaterialTheme.colorScheme.tertiary) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MotionPreset.entries.forEach { mp ->
                    FilterChip(
                        selected = gs.motionPreset == mp,
                        onClick = { vm.updateGlobalStyle { it.copy(motionPreset = mp) } },
                        label = { Text(mp.label) }
                    )
                }
            }
            StudioSlider("Kecepatan Gerak", gs.motionSpeed, 0.5f..1.8f, "${"%.1f".format(gs.motionSpeed)}x", { v ->
                vm.updateGlobalStyle { it.copy(motionSpeed = v) }
            })
            StudioSlider("Intensitas Napas & Gerak", gs.motionIntensity, 0.2f..1.6f, "${(gs.motionIntensity * 100).toInt()}%", { v ->
                vm.updateGlobalStyle { it.copy(motionIntensity = v) }
            })
            StudioToggleRow(
                label = "Efek bulu ayam melayang global",
                checked = gs.showChickenFeathers,
                onCheckedChange = { vm.toggleGlobalChickenFeathers() }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun AudioTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importAudio(uri)
    }
    val ed = state.activeSceneEditor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StudioCard(title = "Audio, Dubbing & Lip-Sync", icon = Icons.Outlined.AudioFile, accent = MaterialTheme.colorScheme.primary) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pick_audio_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (state.decodedAudio == null) "Pilih Audio / Dubbing" else "Ganti Audio",
                        fontWeight = FontWeight.Bold
                    )
                }
                if (state.decodedAudio != null) {
                    OutlinedButton(onClick = { vm.clearAudio() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus audio")
                    }
                }
            }
            state.decodedAudio?.let { aud ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Aktif: ${aud.displayName} (${"%.1f".format(aud.durationSec)} dtk)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                // Mini audio envelope waveform bar
                val waveColor = MaterialTheme.colorScheme.primary
                val progressFrac = (state.currentTime / aud.durationSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A1412),
                    border = BorderStroke(1.dp, waveColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                        val env = aud.envelope30fps
                        if (env.isNotEmpty()) {
                            val bars = 64.coerceAtMost(env.size)
                            val stepX = size.width / bars
                            val midY = size.height * 0.5f
                            for (i in 0 until bars) {
                                val srcIdx = (i * env.size) / bars
                                val amp = (env[srcIdx] * size.height * 0.45f).coerceAtLeast(2f)
                                val x = i * stepX + stepX * 0.5f
                                val active = (i.toFloat() / bars) <= progressFrac
                                drawLine(
                                    color = if (active) waveColor else waveColor.copy(alpha = 0.35f),
                                    start = Offset(x, midY - amp),
                                    end = Offset(x, midY + amp),
                                    strokeWidth = (stepX * 0.55f).coerceAtLeast(2f),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { vm.togglePlay() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("audio_preview_play_button")
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.isPlaying) "Jeda Pratinjau Audio" else "Putar Tes Audio")
                }
                Spacer(Modifier.height(6.dp))
                StudioSlider(
                    "Volume Suara / Dubbing",
                    state.ambient.voiceVolume,
                    0f..1.5f,
                    "${(state.ambient.voiceVolume * 100).toInt()}%",
                    { v -> vm.updateAmbient { it.copy(voiceVolume = v) } }
                )
            }
            Spacer(Modifier.height(6.dp))
            StudioToggleRow(
                label = "Sinkronisasi bibir (Lip-Sync otomatis)",
                checked = state.ambient.lipSyncEnabled,
                onCheckedChange = { c -> vm.updateAmbient { it.copy(lipSyncEnabled = c) } }
            )
            StudioToggleRow(
                label = "Efek suara pintu saat masuk adegan ${state.activeSceneIndex + 1}",
                checked = ed.doorSound,
                onCheckedChange = { c -> vm.updateActiveSceneEditor { it.copy(doorSound = c) } }
            )
        }

        StudioCard(title = "Efek Suara Alam & Musik Latar", icon = Icons.Outlined.AudioFile, accent = MaterialTheme.colorScheme.tertiary) {
            StudioSlider("Angin Sawah", state.ambient.wind, 0f..1f, "${(state.ambient.wind * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(wind = v) } })
            StudioSlider("Burung Pagi", state.ambient.birds, 0f..1f, "${(state.ambient.birds * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(birds = v) } })
            StudioSlider("Ayam Berkokok", state.ambient.rooster, 0f..1f, "${(state.ambient.rooster * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(rooster = v) } })
            StudioSlider("Sapi", state.ambient.cow, 0f..1f, "${(state.ambient.cow * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(cow = v) } })
            StudioSlider("Langkah Kaki", state.ambient.footsteps, 0f..1f, "${(state.ambient.footsteps * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(footsteps = v) } })
            StudioSlider("Musik Latar Lembut", state.ambient.music, 0f..1f, "${(state.ambient.music * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(music = v) } })
        }
        Spacer(Modifier.height(16.dp))
    }
}
