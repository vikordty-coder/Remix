package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.toon.StudioUiState
import com.example.toon.ToonCatalog
import com.example.toon.ToonStories
import com.example.toon.ToonStudioViewModel

@Composable
fun StoryTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val clipboard = LocalClipboardManager.current
    var showJson by remember { mutableStateOf(false) }
    val jsonOpenLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importJsonFromUri(uri)
    }
    val jsonSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.saveJsonToUri(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 13 Built-in stories carousel
        StudioCard(title = "Cerita Siap Pakai (${ToonStories.BUILT_IN.size})", icon = Icons.Rounded.MenuBook) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToonStories.BUILT_IN.forEach { entry ->
                    val selected = entry.id == state.selectedStoryId
                    Surface(
                        onClick = { vm.loadBuiltInStory(entry) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .width(156.dp)
                            .heightIn(min = 68.dp)
                            .testTag("story_card_${entry.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = entry.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Narration -> Animation builder + Random Story
        StudioCard(
            title = "Buat dari Narasi",
            icon = Icons.Rounded.RecordVoiceOver,
            accent = MaterialTheme.colorScheme.secondary
        ) {
            OutlinedTextField(
                value = state.narrationInput,
                onValueChange = { vm.updateNarration(it) },
                placeholder = { Text("Contoh: Pagi di sawah, Pak Tani menanam padi. Tiba-tiba kucing melompat ke parit!") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("narration_input")
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { vm.buildFromNarration() },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("build_narration_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Jadikan Animasi")
                }
                OutlinedButton(
                    onClick = { vm.generateRandomStory() },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("random_story_button")
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Acak")
                }
            }
        }

        // Collapsible JSON Script Editor (Import / Export Compact Format)
        StudioCard(
            title = "Impor & Ekspor JSON",
            icon = Icons.Rounded.Code,
            accent = MaterialTheme.colorScheme.tertiary,
            trailing = {
                OutlinedButton(
                    onClick = { showJson = !showJson },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (showJson) "Tutup" else "Edit")
                }
            }
        ) {
            Text(
                text = "Judul: ${state.story.title} • ${state.aspect.shortLabel} • ${state.story.scenes.size} adegan • ${"%.1f".format(state.story.totalDuration)} dtk",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { jsonOpenLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("import_json_file_button")
                ) {
                    Text("Buka JSON", maxLines = 1)
                }
                Button(
                    onClick = {
                        val safeName = state.activeProjectName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "toon_sawah" }
                        jsonSaveLauncher.launch("${safeName}.json")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_json_file_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Simpan JSON", color = Color(0xFF041C24), fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            if (showJson) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.scriptJson,
                    onValueChange = { vm.updateScriptJson(it) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier.fillMaxWidth().testTag("json_editor_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.applyScriptJson() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("apply_json_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Terapkan")
                    }
                    OutlinedButton(
                        onClick = { clipboard.setText(AnnotatedString(vm.exportCompactJsonString())) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("copy_compact_json_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin JSON ringkas", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SceneTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.importBgPhoto(uri)
    }
    val scIdx = state.activeSceneIndex
    val curScene = state.story.scenes.getOrNull(scIdx)
    val ed = state.activeSceneEditor
    val activeTw = state.overrides.timeWeatherId.ifBlank { curScene?.timeWeather ?: "siang" }
    val activeCrop = state.overrides.cropId.ifBlank { curScene?.cropType ?: "padi" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Visual Place Picker with real rendered thumbnails
        StudioCard(title = "Lokasi & Latar (Adegan ${scIdx + 1})", icon = Icons.Rounded.Landscape) {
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
                    val active = (state.overrides.placeId.ifBlank { curScene?.placeId }) == place.id
                    val thumb = remember(place.id, activeTw, activeCrop) {
                        vm.renderer.getPlaceThumbnail(place.id, activeTw, activeCrop).asImageBitmap()
                    }
                    Surface(
                        onClick = { vm.setSceneBackgroundInJson(place.id) },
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

        // Weather, House, Crops
        StudioCard(title = "Cuaca, Rumah & Tanaman", icon = Icons.Rounded.WbSunny, accent = MaterialTheme.colorScheme.secondary) {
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
        }

        // Camera override & Door sound
        StudioCard(title = "Kamera Adegan ${scIdx + 1}", icon = Icons.Rounded.CameraAlt, accent = MaterialTheme.colorScheme.tertiary) {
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
                    label = "Gerak Kamera",
                    selectedText = ToonCatalog.CAM_MOVE_OPTIONS.find { it.first == ed.camMoveOverride }?.second ?: "Ikut naskah",
                    options = ToonCatalog.CAM_MOVE_OPTIONS,
                    selectedKey = ed.camMoveOverride,
                    onSelect = { v -> vm.updateActiveSceneEditor { it.copy(camMoveOverride = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            StudioToggleRow(
                label = "Efek bulu ayam melayang di adegan ini",
                checked = ed.chickenFeathersOverride ?: (state.globalStyle.showChickenFeathers || "bulu_ayam" in (curScene?.effects ?: emptyList())),
                onCheckedChange = { c -> vm.setChickenFeathersOverride(c) }
            )
            StudioToggleRow(
                label = "Efek suara pintu saat masuk adegan",
                checked = ed.doorSound,
                onCheckedChange = { c -> vm.updateActiveSceneEditor { it.copy(doorSound = c) } }
            )
        }

        // Custom Background Photo for this scene
        StudioCard(title = "Foto Latar Sendiri", icon = Icons.Rounded.Image) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pick_bg_photo_button")
                ) {
                    Text(if (ed.bg == null) "Pilih Foto Latar" else "Ganti Foto Latar")
                }
                if (ed.bg != null) {
                    OutlinedButton(onClick = { vm.copyBgToAllScenes() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Semua")
                    }
                    OutlinedButton(
                        onClick = { vm.updateActiveSceneEditor { it.copy(bg = null) } },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus foto latar")
                    }
                }
            }
            ed.bg?.let { bg ->
                Spacer(Modifier.height(8.dp))
                StudioSlider("Zoom", bg.zoom, 0.7f..2.2f, "${(bg.zoom * 100).toInt()}%", { z ->
                    vm.updateActiveSceneEditor(recordUndo = false) { it.copy(bg = bg.copy(zoom = z)) }
                })
                StudioSlider("Kecerahan", bg.brightness, 50f..150f, "${bg.brightness.toInt()}%", { b ->
                    vm.updateActiveSceneEditor(recordUndo = false) { it.copy(bg = bg.copy(brightness = b)) }
                })
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun CharactersTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val allCharOpts = remember {
        listOf("" to "Otomatis (Ikut Naskah)") +
            ToonCatalog.CHARACTER_CATEGORIES.values.flatten().distinct().map { id -> id to ToonCatalog.characterLabel(id) }
    }
    val itemOpts = remember {
        listOf("" to "Otomatis") + ToonCatalog.ITEMS.entries.map { it.key to "${it.value.name} (${it.value.category})" }
    }
    val alasOpts = remember {
        listOf("" to "Tidak ada") + ToonCatalog.ALAS.entries.map { it.key to it.value.first }
    }
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importAssetZip(uri)
    }
    val importedSprites = remember(state.importedAssets) {
        state.importedAssets.filter { it.kind != "bg" }
    }
    val ed = state.activeSceneEditor
    val primaryChar = state.story.characters.firstOrNull()

    val activeScene = state.story.scenes.getOrNull(state.activeSceneIndex)
    val phoneHolderId = activeScene?.heldItems?.entries?.firstOrNull { it.value.equals("hp", ignoreCase = true) }?.key
    val jsonItemOpts = remember {
        listOf("" to "Tidak pegang barang") + ToonCatalog.ITEMS.entries.map { it.key to "${it.value.name} (${it.value.category})" }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Prominent Phone Holder ("Siapa yang Pegang HP?") & Per-Character JSON Held Item Card
        StudioCard(
            title = "Siapa yang Pegang HP? (JSON)",
            icon = Icons.Outlined.Smartphone,
            accent = Color(0xFF4FD1FF)
        ) {
            Text(
                text = "Pilihan ini langsung menulis \"pegang\": \"hp\" ke JSON sehingga tokoh mengikuti JSON.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = phoneHolderId == null,
                    onClick = { vm.setPhoneHolder(null) },
                    label = { Text("Tidak ada", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("phone_holder_none")
                )
                state.story.characters.forEach { ch ->
                    val selected = phoneHolderId == ch.id
                    FilterChip(
                        selected = selected,
                        onClick = { vm.setPhoneHolder(ch.id) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Outlined.Smartphone, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text("${ToonCatalog.characterLabel(ch.type)} (${ch.id})", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF4FD1FF).copy(alpha = 0.22f),
                            selectedLabelColor = Color(0xFF4FD1FF)
                        ),
                        modifier = Modifier.testTag("phone_holder_${ch.id}")
                    )
                }
            }
            if (state.story.characters.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Atur Barang per Tokoh (JSON • Adegan ${state.activeSceneIndex + 1})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                state.story.characters.forEach { ch ->
                    val heldKey = activeScene?.heldItems?.get(ch.id).orEmpty()
                    val heldLabel = jsonItemOpts.find { it.first == heldKey }?.second ?: "Tidak pegang barang"
                    StudioDropdown(
                        label = "${ToonCatalog.characterLabel(ch.type)} (${ch.id})",
                        selectedText = heldLabel,
                        options = jsonItemOpts,
                        selectedKey = heldKey,
                        onSelect = { v -> vm.setCharacterHeldItemJson(ch.id, v.ifBlank { null }) },
                        testTag = "json_held_item_${ch.id}"
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // Imported ZIP Characters, Poses & Objects
        StudioCard(
            title = "Sprite ZIP Tokoh & Objek (${importedSprites.size})",
            icon = Icons.Outlined.FolderZip,
            accent = MaterialTheme.colorScheme.primary,
            trailing = {
                OutlinedButton(
                    onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tokoh_import_zip_button")
                ) {
                    Text("Impor ZIP")
                }
            }
        ) {
            if (importedSprites.isEmpty()) {
                Text(
                    text = "Belum ada sprite impor. Impor ZIP berisi t_nama.png, x_nama_pose.png, atau o_nama.png. Saat ini memakai bentuk sementara bawaan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    importedSprites.forEach { entry ->
                        val bmp = state.assets[entry.key]
                        Surface(
                            onClick = { vm.addImportedSpriteLayer(entry) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.width(96.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(6.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = entry.baseName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(52.dp)
                                    )
                                }
                                Text(
                                    text = if (entry.pose.isNotBlank()) "${entry.baseName} (${entry.pose})" else entry.baseName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                androidx.compose.material3.IconButton(
                                    onClick = { vm.deleteImportedAsset(entry.key) },
                                    modifier = Modifier.testTag("delete_imported_${entry.key}")
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus aset ${entry.baseName}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cast Slots synced strictly with JSON (no character limit)
        StudioCard(
            title = "Pemeran dari JSON (${state.story.characters.size} tokoh)",
            icon = Icons.Rounded.Groups
        ) {
            val c1 = state.story.characters.getOrNull(0)
            val c2 = state.story.characters.getOrNull(1)
            val c3 = state.story.characters.getOrNull(2)
            StudioDropdown(
                label = if (c1 != null) "Tokoh 1 (${c1.id} • ${ToonCatalog.characterLabel(c1.type)})" else "Tokoh 1",
                selectedText = allCharOpts.find { it.first == state.overrides.char1 }?.second ?: "Ikut JSON (${c1?.let { ToonCatalog.characterLabel(it.type) } ?: "-"})",
                options = allCharOpts,
                selectedKey = state.overrides.char1,
                onSelect = { v -> vm.updateOverrides { it.copy(char1 = v) } }
            )
            if (c2 != null || state.overrides.char2.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                StudioDropdown(
                    label = if (c2 != null) "Tokoh 2 (${c2.id} • ${ToonCatalog.characterLabel(c2.type)})" else "Tokoh 2 (Tambahan)",
                    selectedText = allCharOpts.find { it.first == state.overrides.char2 }?.second ?: "Ikut JSON (${c2?.let { ToonCatalog.characterLabel(it.type) } ?: "-"})",
                    options = allCharOpts,
                    selectedKey = state.overrides.char2,
                    onSelect = { v -> vm.updateOverrides { it.copy(char2 = v) } }
                )
            }
            if (c3 != null || state.overrides.char3.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                StudioDropdown(
                    label = if (c3 != null) "Tokoh 3 (${c3.id} • ${ToonCatalog.characterLabel(c3.type)})" else "Tokoh 3 (Tambahan)",
                    selectedText = allCharOpts.find { it.first == state.overrides.char3 }?.second ?: "Ikut JSON (${c3?.let { ToonCatalog.characterLabel(it.type) } ?: "-"})",
                    options = allCharOpts,
                    selectedKey = state.overrides.char3,
                    onSelect = { v -> vm.updateOverrides { it.copy(char3 = v) } }
                )
            }
            if (state.story.characters.size > 3) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tokoh lainnya dari JSON (+${state.story.characters.size - 3}, tanpa batas):",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.story.characters.drop(3).forEachIndexed { idx, ch ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${idx + 4}. ${ch.id} (${ToonCatalog.characterLabel(ch.type)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Semua tokoh di video mengikuti JSON aktif (${state.story.characters.size} tokoh, tanpa batas).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Per-scene Expression Chips for ALL active actors (no 3-character cap)
        if (primaryChar != null) {
            StudioCard(
                title = "Ekspresi Adegan ${state.activeSceneIndex + 1} (${state.story.characters.size} tokoh)",
                icon = Icons.Rounded.Face,
                accent = MaterialTheme.colorScheme.secondary
            ) {
                state.story.characters.forEach { ch ->
                    val currentExpr = ed.exprOverrides[ch.id] ?: state.story.scenes.getOrNull(state.activeSceneIndex)?.expressions?.get(ch.id) ?: "datar"
                    Text(
                        text = "${ch.id} • ${ToonCatalog.characterLabel(ch.type)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ToonCatalog.EXPRESSIONS.forEach { expr ->
                            FilterChip(
                                selected = expr == currentExpr,
                                onClick = {
                                    vm.updateActiveSceneEditor { old ->
                                        old.copy(exprOverrides = old.exprOverrides + (ch.id to expr))
                                    }
                                },
                                label = { Text(expr.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        // Per-scene Action Switcher ("Ganti-ganti Animasi") for ALL active actors
        if (primaryChar != null) {
            StudioCard(
                title = "Animasi & Aksi Adegan ${state.activeSceneIndex + 1}",
                icon = Icons.Rounded.AutoAwesome,
                accent = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "Pilih \"Ganti-ganti\" supaya gerakan tokoh otomatis berganti hidup, atau pilih aksi tetap.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                state.story.characters.forEach { ch ->
                    val currentAct = ed.charActionOverrides[ch.id]
                        ?: activeScene?.actions?.get(ch.id)?.act
                        ?: ""
                    Text(
                        text = "${ch.id} • ${ToonCatalog.characterLabel(ch.type)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ToonCatalog.CHARACTER_ACTIONS.forEach { (actKey, actLabel) ->
                            val selected = if (actKey.isEmpty()) ed.charActionOverrides[ch.id].isNullOrBlank() else currentAct == actKey
                            FilterChip(
                                selected = selected,
                                onClick = { vm.setCharActionOverride(ch.id, actKey.ifBlank { null }) },
                                label = { Text(actLabel, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("char_action_${ch.id}_${actKey.ifBlank { "auto" }}")
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        // Held Items, Seating & Vehicles
        StudioCard(title = "Barang, Kendaraan & Properti", icon = Icons.Rounded.ShoppingBag, accent = MaterialTheme.colorScheme.tertiary) {
            StudioDropdown(
                label = "Barang Dipegang (${ToonCatalog.ITEMS.size})",
                selectedText = itemOpts.find { it.first == state.overrides.heldItemId }?.second ?: "Otomatis",
                options = itemOpts,
                selectedKey = state.overrides.heldItemId,
                onSelect = { v -> vm.updateOverrides { it.copy(heldItemId = v) } }
            )
            Spacer(Modifier.height(8.dp))
            StudioDropdown(
                label = "Tempat Duduk / Gerobak / Kendaraan",
                selectedText = alasOpts.find { it.first == state.overrides.propId }?.second ?: "Tidak ada",
                options = alasOpts,
                selectedKey = state.overrides.propId,
                onSelect = { v -> vm.updateOverrides { it.copy(propId = v) } }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioDropdown(
                    label = "Properti Kiri",
                    selectedText = alasOpts.find { it.first == state.overrides.leftPropId }?.second ?: "Tidak ada",
                    options = alasOpts,
                    selectedKey = state.overrides.leftPropId,
                    onSelect = { v -> vm.updateOverrides { it.copy(leftPropId = v) } },
                    modifier = Modifier.weight(1f)
                )
                StudioDropdown(
                    label = "Properti Kanan",
                    selectedText = alasOpts.find { it.first == state.overrides.rightPropId }?.second ?: "Tidak ada",
                    options = alasOpts,
                    selectedKey = state.overrides.rightPropId,
                    onSelect = { v -> vm.updateOverrides { it.copy(rightPropId = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Visual Character Gallery across all 13 categories
        StudioCard(title = "Galeri Karakter Lengkap", icon = Icons.Rounded.Face) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToonCatalog.CHARACTER_CATEGORIES.keys.forEach { cat ->
                    FilterChip(
                        selected = cat == state.activeCharCategory,
                        onClick = { vm.setCharCategory(cat) },
                        label = { Text(cat, maxLines = 1) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val chars = ToonCatalog.CHARACTER_CATEGORIES[state.activeCharCategory].orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chars.forEach { cid ->
                    val active = state.overrides.char1 == cid
                    val avatar = remember(cid) { vm.renderer.getCharacterThumbnail(cid).asImageBitmap() }
                    Surface(
                        onClick = { vm.updateOverrides { it.copy(char1 = cid) } },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            if (active) 2.dp else 1.dp,
                            if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.width(86.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Image(
                                bitmap = avatar,
                                contentDescription = ToonCatalog.characterLabel(cid),
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF162828))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ToonCatalog.characterLabel(cid),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
