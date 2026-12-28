package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BrandingWatermark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.toon.HookTemplate
import com.example.toon.KeyframeEasing
import com.example.toon.MotionPreset
import com.example.toon.StudioUiState
import com.example.toon.SubtitleMode
import com.example.toon.SubtitleStyle
import com.example.toon.ToonCatalog
import com.example.toon.ToonStudioViewModel
import com.example.toon.WmPosition

@Composable
fun TextTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.importWatermarkAsset(uri, "logo")
    }
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFont(uri)
    }
    val gs = state.globalStyle
    val wm = state.watermark
    val ed = state.activeSceneEditor
    var newFreeTextInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Opening Hook & Part
        val fontChoices = listOf(
            "0" to "Open Sans Bold",
            "1" to "Bebas Neue",
            "2" to "Serif Bold",
            "3" to "Anton (Viral)",
            "4" to "Bangers (Komik)",
            "5" to "Fredoka (Lucu)",
            "6" to "Oswald (Poster)",
            "7" to "Playfair Display (Klasik)",
            "8" to "Creepster (Horror)",
            "9" to "Pacifico (Script)",
            "10" to "Plus Jakarta Sans"
        )
        val allFontChoices = fontChoices + state.importedFonts.map { it.fontKey to "${it.displayName} (TTF/OTF)" }
        val hookFontChoices = listOf("-1" to "Ikut Template") + fontChoices
        StudioCard(title = "Template Judul Pembuka (Hook)", icon = Icons.Rounded.Title, accent = MaterialTheme.colorScheme.secondary) {
            StudioToggleRow(
                label = "Tampilkan Hook di awal video",
                checked = gs.showOpeningHook,
                onCheckedChange = { c -> vm.updateGlobalStyle { it.copy(showOpeningHook = c) } }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Pilih Template Hook (${HookTemplate.entries.size} gaya) — ketuk untuk pratinjau langsung",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            val hookChunks = remember { HookTemplate.entries.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                hookChunks.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { ht ->
                            HookTemplatePreviewCard(
                                template = ht,
                                active = gs.hookTemplate == ht,
                                onClick = {
                                    vm.updateGlobalStyle { it.copy(hookTemplate = ht, showOpeningHook = true) }
                                    vm.seekTo(0.4f)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            StudioDropdown(
                label = "Font Hook",
                selectedText = hookFontChoices.find { it.first == gs.hookFontIndex.toString() }?.second ?: "Ikut Template",
                options = hookFontChoices,
                selectedKey = gs.hookFontIndex.toString(),
                onSelect = { k -> vm.updateGlobalStyle { it.copy(hookFontIndex = k.toIntOrNull() ?: -1) } }
            )
            Spacer(Modifier.height(6.dp))
            Text("Kalimat Hook Cepat", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HookTemplate.entries.forEach { ht ->
                    FilterChip(
                        selected = state.overrides.hookText == ht.sampleText,
                        onClick = {
                            vm.updateOverrides { it.copy(hookText = ht.sampleText) }
                            vm.updateGlobalStyle { it.copy(hookTemplate = ht, showOpeningHook = true) }
                            vm.seekTo(0.4f)
                        },
                        label = { Text(ht.sampleText, maxLines = 1) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.overrides.hookText,
                onValueChange = { v -> vm.updateOverrides { it.copy(hookText = v) } },
                label = { Text("Teks Hook (kosong = judul cerita)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("hook_text_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.overrides.partText,
                onValueChange = { v -> vm.updateOverrides { it.copy(partText = v) } },
                label = { Text("Label Part (cth: 1, 2, TAMAT)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Subtitle Style & Customizer
        StudioCard(title = "Gaya Subtitle", icon = Icons.Rounded.Subtitles) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SubtitleMode.entries.forEach { mode ->
                    FilterChip(
                        selected = gs.subtitleMode == mode,
                        onClick = { vm.updateGlobalStyle { it.copy(subtitleMode = mode) } },
                        label = { Text(mode.label, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (gs.subtitleMode == SubtitleMode.POSTER) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Template Subtitle (${SubtitleStyle.entries.size} gaya) — ketuk untuk pratinjau langsung",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                val chunked = SubtitleStyle.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunked.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { st ->
                                SubtitleTemplatePreviewCard(
                                    style = st,
                                    active = gs.subtitleStyle == st,
                                    onClick = { vm.updateGlobalStyle { it.copy(subtitleStyle = st) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else if (gs.subtitleMode == SubtitleMode.CUSTOM) {
                Spacer(Modifier.height(8.dp))
                val activeFontKey = gs.subFontKey.ifBlank { gs.subFontIndex.toString() }
                StudioDropdown(
                    label = "Font Subtitle (Bawaan & TTF/OTF)",
                    selectedText = allFontChoices.find { it.first == activeFontKey }?.second ?: "Open Sans Bold",
                    options = allFontChoices,
                    selectedKey = activeFontKey,
                    onSelect = { k ->
                        val idx = k.toIntOrNull()
                        vm.updateGlobalStyle {
                            if (idx != null) it.copy(subFontIndex = idx, subFontKey = "")
                            else it.copy(subFontKey = k)
                        }
                    }
                )
                StudioSlider("Ukuran", gs.subSize, 26f..76f, "${gs.subSize.toInt()}px", { v ->
                    vm.updateGlobalStyle { it.copy(subSize = v) }
                })
                StudioSlider("Posisi X", gs.subXPercent, 15f..85f, "${gs.subXPercent.toInt()}%", { v ->
                    vm.updateGlobalStyle { it.copy(subXPercent = v) }
                })
                StudioSlider("Posisi Y", gs.subYPercent, 15f..90f, "${gs.subYPercent.toInt()}%", { v ->
                    vm.updateGlobalStyle { it.copy(subYPercent = v) }
                })
                StudioSlider("Tebal Garis Tepi", gs.subOutline, 0f..16f, "${gs.subOutline.toInt()}px", { v ->
                    vm.updateGlobalStyle { it.copy(subOutline = v) }
                })
                Text("Warna Teks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ColorSwatchRow(gs.subColor, onSelect = { col -> vm.updateGlobalStyle { it.copy(subColor = col) } })
                Text("Warna Garis Tepi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ColorSwatchRow(gs.subOutlineColor, onSelect = { col -> vm.updateGlobalStyle { it.copy(subOutlineColor = col) } })
                StudioToggleRow("Bayangan Teks", gs.subShadow, { c -> vm.updateGlobalStyle { it.copy(subShadow = c) } })
                StudioToggleRow("Latar Kotak Subtitle", gs.subBgEnabled, { c -> vm.updateGlobalStyle { it.copy(subBgEnabled = c) } })
                if (gs.subBgEnabled) {
                    ColorSwatchRow(gs.subBgColor, onSelect = { col ->
                        vm.updateGlobalStyle { it.copy(subBgColor = android.graphics.Color.argb(175, android.graphics.Color.red(col), android.graphics.Color.green(col), android.graphics.Color.blue(col))) }
                    })
                }
            }

            Spacer(Modifier.height(8.dp))
            StudioToggleRow(
                label = "Sembunyikan subtitle di adegan ${state.activeSceneIndex + 1}",
                checked = ed.hideSubtitle,
                onCheckedChange = { c -> vm.updateActiveSceneEditor { it.copy(hideSubtitle = c) } }
            )
            OutlinedTextField(
                value = ed.customText,
                onValueChange = { v -> vm.updateActiveSceneEditor(recordUndo = false) { it.copy(customText = v) } },
                label = { Text("Override teks adegan ini (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Font Importer (TTF/OTF)
        StudioCard(
            title = "Font Impor TTF / OTF (${state.importedFonts.size})",
            icon = Icons.Rounded.Title,
            accent = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = "Impor file .ttf atau .otf dari penyimpanan HP secara offline untuk dipakai di subtitle & teks bebas.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream")) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("import_font_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Impor Font TTF / OTF", fontWeight = FontWeight.Bold)
            }
            if (state.importedFonts.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.importedFonts.forEach { f ->
                        val active = gs.subFontKey == f.fontKey
                        Surface(
                            onClick = { vm.updateGlobalStyle { it.copy(subtitleMode = SubtitleMode.CUSTOM, subFontKey = f.fontKey) } },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.12f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp)
                            ) {
                                Text(f.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                IconButton(onClick = { vm.deleteImportedFont(f.id) }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Hapus font ${f.displayName}", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Free Text Overlays
        val selectedFt = ed.freeTexts.find { it.id == state.selectedFreeTextId }
        StudioCard(
            title = "Teks Bebas (${ed.freeTexts.size})",
            icon = Icons.Rounded.Subtitles,
            accent = MaterialTheme.colorScheme.secondary
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newFreeTextInput,
                    onValueChange = { newFreeTextInput = it },
                    label = { Text("Tulis teks bebas") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("free_text_input")
                )
                Button(
                    onClick = {
                        vm.addFreeText(newFreeTextInput)
                        newFreeTextInput = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("add_free_text_button")
                ) {
                    Text("Tambah")
                }
            }
            if (ed.freeTexts.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ed.freeTexts.forEach { ft ->
                        FilterChip(
                            selected = ft.id == state.selectedFreeTextId,
                            onClick = { vm.selectFreeText(ft.id) },
                            label = { Text(ft.text, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
            selectedFt?.let { ft ->
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ft.text,
                    onValueChange = { v -> vm.updateFreeText(ft.id) { it.copy(text = v) } },
                    label = { Text("Ubah Teks (bisa digeser langsung di layar!)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                StudioDropdown(
                    label = "Font Teks Bebas",
                    selectedText = allFontChoices.find { it.first == ft.fontKey }?.second ?: "Open Sans Bold",
                    options = allFontChoices,
                    selectedKey = ft.fontKey,
                    onSelect = { k -> vm.updateFreeText(ft.id, recordUndo = true) { it.copy(fontKey = k) } }
                )
                StudioSlider("Ukuran", ft.sizePx, 20f..96f, "${ft.sizePx.toInt()}px", { v ->
                    vm.updateFreeText(ft.id) { it.copy(sizePx = v) }
                })
                StudioSlider("Posisi X", ft.x * 100f, 10f..90f, "${(ft.x * 100).toInt()}%", { v ->
                    vm.updateFreeText(ft.id) { it.copy(x = v / 100f) }
                })
                StudioSlider("Posisi Y", ft.y * 100f, 10f..90f, "${(ft.y * 100).toInt()}%", { v ->
                    vm.updateFreeText(ft.id) { it.copy(y = v / 100f) }
                })
                StudioSlider("Tebal Garis Tepi", ft.outlineWidth, 0f..16f, "${ft.outlineWidth.toInt()}px", { v ->
                    vm.updateFreeText(ft.id) { it.copy(outlineWidth = v) }
                })
                Text("Warna Teks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ColorSwatchRow(ft.color, onSelect = { col -> vm.updateFreeText(ft.id) { it.copy(color = col) } })
                Text("Warna Garis Tepi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ColorSwatchRow(ft.outlineColor, onSelect = { col -> vm.updateFreeText(ft.id) { it.copy(outlineColor = col) } })
                StudioToggleRow("Bayangan", ft.shadow, { c -> vm.updateFreeText(ft.id) { it.copy(shadow = c) } })
                StudioToggleRow("Latar Teks", ft.bgEnabled, { c -> vm.updateFreeText(ft.id) { it.copy(bgEnabled = c) } })
                if (ft.bgEnabled) {
                    ColorSwatchRow(ft.bgColor, onSelect = { col ->
                        vm.updateFreeText(ft.id) { it.copy(bgColor = android.graphics.Color.argb(180, android.graphics.Color.red(col), android.graphics.Color.green(col), android.graphics.Color.blue(col))) }
                    })
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { vm.deleteFreeText(ft.id) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hapus Teks Bebas", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Motion Preset
        StudioCard(title = "Gaya Gerak Animasi", icon = Icons.Rounded.GraphicEq, accent = MaterialTheme.colorScheme.tertiary) {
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
            StudioSlider("Kecepatan", gs.motionSpeed, 0.5f..1.8f, "${"%.1f".format(gs.motionSpeed)}x", { v ->
                vm.updateGlobalStyle { it.copy(motionSpeed = v) }
            })
        }

        // Watermark Studio
        StudioCard(title = "Watermark Channel", icon = Icons.Rounded.BrandingWatermark) {
            StudioToggleRow("Tampilkan Watermark", wm.enabled, { c -> vm.updateWatermark { it.copy(enabled = c) } })
            OutlinedTextField(
                value = wm.accountName,
                onValueChange = { v -> vm.updateWatermark { it.copy(accountName = v) } },
                label = { Text("Nama Channel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = wm.username,
                onValueChange = { v -> vm.updateWatermark { it.copy(username = v) } },
                label = { Text("Username (@...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            StudioDropdown(
                label = "Posisi Sudut",
                selectedText = wm.position.label,
                options = WmPosition.entries.map { it.id to it.label },
                selectedKey = wm.position.id,
                onSelect = { k -> vm.updateWatermark { it.copy(position = WmPosition.fromId(k)) } }
            )
            StudioToggleRow("Tampilkan logo TikTok / IG / YouTube", wm.showSocials, { c -> vm.updateWatermark { it.copy(showSocials = c) } })
            if (wm.showSocials) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_social_youtube),
                            contentDescription = "Logo YouTube",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_social_instagram),
                            contentDescription = "Logo Instagram",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Image(
                            painter = painterResource(R.drawable.ic_social_tiktok),
                            contentDescription = "Logo TikTok",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Logo otomatis aktif — tanpa upload",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Logo Channel (Opsional)", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (wm.logoBitmap != null || wm.ytIcon != null || wm.igIcon != null || wm.ttIcon != null) {
                    OutlinedButton(
                        onClick = { vm.clearWatermarkAssets() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Reset", maxLines = 1) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun LayersTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    val stickerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.importOverlaySticker(uri)
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importAudio(uri)
    }

    val categories = remember { ToonCatalog.LAYER_CATALOG.keys.toList() }
    var activeCat by remember { mutableStateOf(categories.firstOrNull().orEmpty()) }
    val ed = state.activeSceneEditor
    val selectedLayer = ed.layers.find { it.id == state.selectedLayerId }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Export Action Card (right at top or easily accessible!)
        StudioCard(title = "Ekspor Video & Poster", icon = Icons.Rounded.MovieCreation) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { vm.exportVideoMp4() },
                    modifier = Modifier.weight(1.3f).heightIn(min = 50.dp).testTag("export_mp4_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ekspor MP4", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { vm.exportPoster(cleanPoster = false) },
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("export_poster_button")
                ) {
                    Text("Poster PNG")
                }
            }
            Text(
                text = "Resolusi ${state.aspect.width}×${state.aspect.height} • 30fps • Tersimpan otomatis ke Galeri",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Audio & Ambient Mixer
        StudioCard(title = "Audio, Lip-Sync & Efek Suara", icon = Icons.Rounded.AudioFile, accent = MaterialTheme.colorScheme.tertiary) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pick_audio_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text(if (state.decodedAudio == null) "Pilih Audio / Dubbing" else "Ganti Audio", color = Color(0xFF041C24))
                }
                if (state.decodedAudio != null) {
                    OutlinedButton(onClick = { vm.clearAudio() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus audio")
                    }
                }
            }
            state.decodedAudio?.let { aud ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Aktif: ${aud.displayName} (${"%.1f".format(aud.durationSec)} dtk)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            StudioSlider("Angin Sawah", state.ambient.wind, 0f..1f, "${(state.ambient.wind * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(wind = v) } })
            StudioSlider("Burung Pagi", state.ambient.birds, 0f..1f, "${(state.ambient.birds * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(birds = v) } })
            StudioSlider("Ayam Berkokok", state.ambient.rooster, 0f..1f, "${(state.ambient.rooster * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(rooster = v) } })
            StudioSlider("Sapi", state.ambient.cow, 0f..1f, "${(state.ambient.cow * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(cow = v) } })
            StudioSlider("Langkah Kaki", state.ambient.footsteps, 0f..1f, "${(state.ambient.footsteps * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(footsteps = v) } })
            StudioSlider("Musik Latar Lembut", state.ambient.music, 0f..1f, "${(state.ambient.music * 100).toInt()}%", { v -> vm.updateAmbient { it.copy(music = v) } })
        }

        // Overlay Layer Manager
        StudioCard(
            title = "Lapisan Stiker & Objek (${ed.layers.size})",
            icon = Icons.Rounded.Layers,
            accent = MaterialTheme.colorScheme.secondary
        ) {
            OutlinedButton(
                onClick = { stickerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_photo_sticker_button")
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah Stiker PNG / Foto")
            }
            Spacer(Modifier.height(8.dp))
            Text("Tambah Objek Bawaan:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = cat == activeCat,
                        onClick = { activeCat = cat },
                        label = { Text(cat, maxLines = 1) }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToonCatalog.LAYER_CATALOG[activeCat].orEmpty().take(24).forEach { item ->
                    Surface(
                        onClick = { vm.addProceduralLayer(item) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(item.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            if (ed.layers.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Daftar Lapisan Adegan Ini:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ed.layers.forEach { layer ->
                        val active = layer.id == state.selectedLayerId
                        Surface(
                            onClick = { vm.selectLayer(layer.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Text(layer.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                IconButton(onClick = { vm.moveLayerOrder(layer.id, moveForward = true) }) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Naikkan urutan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.moveLayerOrder(layer.id, moveForward = false) }) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Turunkan urutan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.updateActiveSceneEditor { e -> e.copy(layers = e.layers.map { if (it.id == layer.id) it.copy(flipX = !it.flipX) else it }) } }) {
                                    Icon(Icons.Rounded.Flip, contentDescription = "Balik horizontal", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.duplicateLayer(layer.id) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplikat", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.deleteLayer(layer.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            selectedLayer?.let { lay ->
                Spacer(Modifier.height(10.dp))
                Text(
                    "Atur: ${lay.label} (geser langsung di layar pratinjau!)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                StudioSlider("Ukuran", lay.widthFrac, 0.12f..0.95f, "${(lay.widthFrac * 100).toInt()}%", { v ->
                    vm.updateSelectedLayer { it.copy(widthFrac = v) }
                })
                StudioSlider("Rotasi", lay.rotation, -180f..180f, "${lay.rotation.toInt()}°", { v ->
                    vm.updateSelectedLayer { it.copy(rotation = v) }
                })
                StudioDropdown(
                    label = "Animasi Lapisan",
                    selectedText = ToonCatalog.OVERLAY_ANIMS.find { it.first == lay.anim }?.second ?: "Diam",
                    options = ToonCatalog.OVERLAY_ANIMS,
                    selectedKey = lay.anim,
                    onSelect = { k -> vm.updateSelectedLayer(recordUndo = true) { it.copy(anim = k) } }
                )
                StudioToggleRow("Tampil di depan karakter", lay.inFront, { c ->
                    vm.updateSelectedLayer(recordUndo = true) { it.copy(inFront = c) }
                })
                Spacer(Modifier.height(8.dp))
                var layerEasing by remember { mutableStateOf(KeyframeEasing.EASE_IN_OUT) }
                val curSc = state.story.scenes.getOrNull(state.activeSceneIndex)
                val curU = if (curSc != null) {
                    ((state.currentTime - curSc.startTime) / curSc.duration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
                } else 0f
                Text(
                    text = "Keyframe Objek (${lay.keyframes.size}) • ${(curU * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyframeEasing.entries.forEach { ez ->
                        FilterChip(
                            selected = layerEasing == ez,
                            onClick = { layerEasing = ez },
                            label = { Text(ez.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { vm.addLayerKeyframe(lay.id, layerEasing) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("add_layer_kf_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Simpan Keyframe")
                    }
                    if (lay.keyframes.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { vm.clearLayerKeyframes(lay.id) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Reset") }
                    }
                }
                if (lay.keyframes.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        lay.keyframes.forEach { kf ->
                            Surface(
                                onClick = { vm.jumpToSceneRatio(kf.timeRatio) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp)
                                ) {
                                    Text(
                                        text = "◆ ${(kf.timeRatio * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { vm.deleteLayerKeyframe(lay.id, kf.id) }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Hapus keyframe objek", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SubtitleTemplatePreviewCard(
    style: SubtitleStyle,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sampleText = when (style) {
        SubtitleStyle.POSTER, SubtitleStyle.RIBBON, SubtitleStyle.TIKTOK_YELLOW,
        SubtitleStyle.FIRE_GOLD, SubtitleStyle.NEWS_BAR -> "HALO SAWAH!"
        SubtitleStyle.HORROR_BLOOD -> "Malam Jumat..."
        SubtitleStyle.CINEMA_GOLD -> "Kisah Desa"
        SubtitleStyle.PASTEL_CUTE -> "Lucu banget~"
        else -> "Halo Sawah!"
    }
    val previewBg = Brush.verticalGradient(
        listOf(Color(0xFF1F423B), Color(0xFF102420))
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.10f)
        ),
        modifier = modifier
            .heightIn(min = 76.dp)
            .testTag("subtitle_template_${style.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(previewBg)
                    .padding(horizontal = 6.dp)
            ) {
                SubtitleMiniPreviewPill(style = style, text = sampleText)
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = style.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SubtitleMiniPreviewPill(style: SubtitleStyle, text: String) {
    when (style) {
        SubtitleStyle.POSTER -> StrokedPreviewText(text, Color.White, Color(0xFF1A100F), 13.5f, FontFamily.SansSerif)
        SubtitleStyle.TIKTOK_YELLOW -> StrokedPreviewText(text, Color(0xFFFFE033), Color.Black, 13.5f, FontFamily.SansSerif)
        SubtitleStyle.FIRE_GOLD -> StrokedPreviewText(text, Color(0xFFFFE24A), Color(0xFFB81D00), 13.5f, FontFamily.SansSerif)
        SubtitleStyle.HORROR_BLOOD -> StrokedPreviewText(text, Color(0xFFFF2E43), Color(0xFF180005), 13.5f, FontFamily.Serif)
        SubtitleStyle.RIBBON -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFD92929))
                .border(1.5.dp, Color(0xFF201010), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        SubtitleStyle.COMIC -> Box {
            Box(
                modifier = Modifier
                    .offset(x = 2.dp, y = 2.dp)
                    .matchParentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF1A1010))
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.White)
                    .border(1.5.dp, Color(0xFF1A1010), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text, color = Color(0xFF1A1010), fontSize = 11.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
        SubtitleStyle.NEON -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF081420))
                .border(1.5.dp, Color(0xFF4FD1FF), RoundedCornerShape(7.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text,
                color = Color(0xFF7EF2FF),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = TextStyle(shadow = Shadow(Color(0xFF00D4FF), Offset.Zero, 8f))
            )
        }
        SubtitleStyle.NEON_PINK -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF1D0A22))
                .border(1.5.dp, Color(0xFFFF4CE2), RoundedCornerShape(7.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text,
                color = Color(0xFFFF85E4),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = TextStyle(shadow = Shadow(Color(0xFFFF2BD6), Offset.Zero, 8f))
            )
        }
        SubtitleStyle.CAPSULE_DARK -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF0F1D17))
                .border(1.5.dp, Color(0xFF2BE48E), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        SubtitleStyle.CINEMA_GOLD -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xCC12100A), Color.Transparent)
                    )
                )
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(58.dp).height(1.dp).background(Color(0xAAF8D477)))
                Text(
                    text,
                    color = Color(0xFFF8D477),
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Box(Modifier.width(58.dp).height(1.dp).background(Color(0xAAF8D477)))
            }
        }
        SubtitleStyle.MINT_FRESH -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF3AF09C))
                .border(1.5.dp, Color(0xFF084A32), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color(0xFF04281D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        SubtitleStyle.SUNSET_POP -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFFF7A18), Color(0xFFE52E71))))
                .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        SubtitleStyle.RETRO_BOX -> Box {
            Box(
                modifier = Modifier
                    .offset(x = 2.dp, y = 2.dp)
                    .matchParentSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFFF5E57))
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF2B2D7A))
                    .border(1.5.dp, Color(0xFFFFE066), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text, color = Color(0xFFFFF4D6), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        SubtitleStyle.PASTEL_CUTE -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFFFD6F5))
                .border(1.5.dp, Color.White, RoundedCornerShape(50))
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color(0xFF4A1E5A), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        SubtitleStyle.NEWS_BAR -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xEB121922))
        ) {
            Box(Modifier.width(4.dp).height(20.dp).background(Color(0xFFEF233C)))
            Text(
                text,
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        SubtitleStyle.PLAIN -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(text, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun StrokedPreviewText(
    text: String,
    fillColor: Color,
    strokeColor: Color,
    fontSizeSp: Float,
    fontFamily: FontFamily
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = strokeColor,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            maxLines = 1,
            style = TextStyle(drawStyle = Stroke(width = 6f))
        )
        Text(
            text = text,
            color = fillColor,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Black,
            fontFamily = fontFamily,
            maxLines = 1,
            style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(1.5f, 2f), 3f))
        )
    }
}

@Composable
private fun HookTemplatePreviewCard(
    template: HookTemplate,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = when (template) {
        HookTemplate.FOOTBALL_HYPE -> Brush.verticalGradient(listOf(Color(0xFF103F25), Color(0xFF0A2416)))
        HookTemplate.WAR_ACTION -> Brush.verticalGradient(listOf(Color(0xFF2B2D20), Color(0xFF181A12)))
        HookTemplate.HORROR -> Brush.verticalGradient(listOf(Color(0xFF2A090F), Color(0xFF120407)))
        HookTemplate.NEON_NIGHT, HookTemplate.PLOT_TWIST -> Brush.verticalGradient(listOf(Color(0xFF210E3D), Color(0xFF0E0820)))
        HookTemplate.STORY_DRAMA, HookTemplate.CINEMA -> Brush.verticalGradient(listOf(Color(0xFF142138), Color(0xFF0B111E)))
        HookTemplate.RETRO_ARCADE -> Brush.verticalGradient(listOf(Color(0xFF1C1E52), Color(0xFF0E0F2D)))
        HookTemplate.CUTE_PASTEL -> Brush.verticalGradient(listOf(Color(0xFF422839), Color(0xFF241621)))
        HookTemplate.AESTHETIC -> Brush.verticalGradient(listOf(Color(0xFF3E3024), Color(0xFF211912)))
        else -> Brush.verticalGradient(listOf(Color(0xFF1E3C37), Color(0xFF0F211E)))
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) MaterialTheme.colorScheme.secondary else Color.White.copy(alpha = 0.10f)
        ),
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag("hook_template_${template.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgBrush)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                HookMiniPreview(template)
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = template.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HookMiniPreview(template: HookTemplate) {
    val shortTitle = when (template) {
        HookTemplate.POSTER_3D -> "GAK NYANGKA!"
        HookTemplate.VIRAL_FIRE -> "WAJIB TONTON!"
        HookTemplate.COMIC_POP -> "WADUH, KACAU!"
        HookTemplate.HORROR -> "MISTERI MALAM"
        HookTemplate.NEWS_BREAKING -> "HEBOH KAMPUNG!"
        HookTemplate.CINEMA -> "Kisah Abadi"
        HookTemplate.NEON_NIGHT -> "RAHASIA MALAM"
        HookTemplate.CUTE_PASTEL -> "Lucu Banget!"
        HookTemplate.AESTHETIC -> "Awalnya Biasa..."
        HookTemplate.FOLKLORE -> "ASAL USUL DESA"
        HookTemplate.FOOTBALL_HYPE -> "GOL TERAKHIR!"
        HookTemplate.WAR_ACTION -> "SERANGAN!"
        HookTemplate.PLOT_TWIST -> "TERNYATA DIA..."
        HookTemplate.STORY_DRAMA -> "Nyesek Banget..."
        HookTemplate.FACT_VIRAL -> "BARU TAHU KAN?"
        HookTemplate.WARNING_RED -> "HATI-HATI!"
        HookTemplate.MANGA_SPEED -> "TIDAK MUNGKIN!"
        HookTemplate.RETRO_ARCADE -> "LEVEL AKHIR!"
    }
    val ribbon = when (template) {
        HookTemplate.NEWS_BREAKING -> "BREAKING"
        HookTemplate.FOOTBALL_HYPE -> "MATCH DAY"
        HookTemplate.WAR_ACTION -> "DARURAT"
        HookTemplate.PLOT_TWIST -> "PLOT TWIST"
        HookTemplate.FACT_VIRAL -> "FAKTA"
        HookTemplate.WARNING_RED -> "AWAS!"
        HookTemplate.MANGA_SPEED -> "ANIME"
        HookTemplate.RETRO_ARCADE -> "STAGE"
        HookTemplate.HORROR -> "HOROR"
        else -> null
    }
    val (ribBg, ribFg) = when (template) {
        HookTemplate.POSTER_3D -> Color(0xFF2FE08B) to Color(0xFF1A100F)
        HookTemplate.NEWS_BREAKING -> Color(0xFFD61C1C) to Color.White
        HookTemplate.FOOTBALL_HYPE -> Color(0xFF169B4A) to Color.White
        HookTemplate.WAR_ACTION -> Color(0xFFB82520) to Color(0xFFFFF3C4)
        HookTemplate.PLOT_TWIST -> Color(0xFFFF2E88) to Color.White
        HookTemplate.FACT_VIRAL -> Color(0xFF00D4FF) to Color(0xFF071C30)
        HookTemplate.WARNING_RED -> Color(0xFFFFD60A) to Color(0xFF1A1200)
        HookTemplate.MANGA_SPEED -> Color(0xFFE61C2E) to Color.White
        HookTemplate.RETRO_ARCADE -> Color(0xFFFF5E57) to Color.White
        HookTemplate.HORROR -> Color(0xFF1A080C) to Color(0xFFFF5858)
        else -> Color(0xFF2FE08B) to Color.Black
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (ribbon != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ribBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(ribbon, color = ribFg, fontSize = 7.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
        when (template) {
            HookTemplate.POSTER_3D -> StrokedPreviewText(shortTitle, Color(0xFFFFC83D), Color(0xFF1A100F), 11.5f, FontFamily.SansSerif)
            HookTemplate.VIRAL_FIRE -> Box(Modifier.rotate(-2.5f)) {
                StrokedPreviewText(shortTitle, Color(0xFFFFE433), Color(0xFF9C100C), 11.5f, FontFamily.SansSerif)
            }
            HookTemplate.COMIC_POP -> Box(
                modifier = Modifier
                    .rotate(2f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFFE033))
                    .border(1.5.dp, Color(0xFF1A1010), RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFF1A1010), fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            HookTemplate.HORROR -> StrokedPreviewText(shortTitle, Color(0xFFFF2E2E), Color(0xFF0A0608), 11f, FontFamily.Serif)
            HookTemplate.NEWS_BREAKING -> Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xE6101620))
            ) {
                Box(Modifier.width(3.dp).height(16.dp).background(Color(0xFFFF2A24)))
                Text(shortTitle, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
            }
            HookTemplate.CINEMA -> Text(
                shortTitle,
                color = Color(0xFFF5DF98),
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            HookTemplate.NEON_NIGHT -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC0A0620))
                    .border(1.2.dp, Color(0xFF00E5FF), RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    shortTitle,
                    color = Color(0xFF7EF2FF),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    style = TextStyle(shadow = Shadow(Color(0xFF00D4FF), Offset.Zero, 6f))
                )
            }
            HookTemplate.CUTE_PASTEL -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFFF99B8))
                    .border(1.2.dp, Color.White, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFF3B1C24), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            HookTemplate.AESTHETIC -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(shortTitle, color = Color(0xFFFFF6E5), fontSize = 11.5.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, maxLines = 1)
                Box(Modifier.width(52.dp).height(1.dp).background(Color(0xFFF5D8A0)))
            }
            HookTemplate.FOLKLORE -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF5C1414))
                    .border(1.2.dp, Color(0xFFFFD260), RoundedCornerShape(5.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFFFFD768), fontSize = 9.5.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            HookTemplate.FOOTBALL_HYPE -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0C4D27), Color(0xFF169B4A))))
                    .border(1.5.dp, Color(0xFFFFE85A), RoundedCornerShape(5.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFFFFE85A), fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            HookTemplate.WAR_ACTION -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF2B3324))
                    .border(1.5.dp, Color(0xFFD9A84E), RoundedCornerShape(4.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFFF5E7B8), fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            HookTemplate.PLOT_TWIST -> Box(
                modifier = Modifier
                    .rotate(-2f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF4B1275), Color(0xFFE02078))))
                    .border(1.5.dp, Color(0xFFFFF04A), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color(0xFFFFF04A), fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            HookTemplate.STORY_DRAMA -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(58.dp).height(1.dp).background(Color(0xCCF5D47A)))
                Text(shortTitle, color = Color(0xFFFFF6E8), fontSize = 10.5.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, maxLines = 1)
                Box(Modifier.width(58.dp).height(1.dp).background(Color(0xCCF5D47A)))
            }
            HookTemplate.FACT_VIRAL -> Box {
                Box(
                    Modifier.offset(x = 2.dp, y = 2.dp).matchParentSize()
                        .clip(RoundedCornerShape(6.dp)).background(Color(0xFF00A8CC))
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFF7D1))
                        .border(1.2.dp, Color(0xFF0A1D36), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(shortTitle, color = Color(0xFF0A1D36), fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
                }
            }
            HookTemplate.WARNING_RED -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFD61C1C))
                    .border(1.5.dp, Color(0xFFFFD60A), RoundedCornerShape(4.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(shortTitle, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            HookTemplate.MANGA_SPEED -> Box {
                Box(
                    Modifier.offset(x = 2.dp, y = 2.dp).matchParentSize()
                        .background(Color(0xFFE61C2E))
                )
                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFF141414))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(shortTitle, color = Color(0xFF141414), fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1)
                }
            }
            HookTemplate.RETRO_ARCADE -> Box {
                Box(
                    Modifier.offset(x = 2.dp, y = 2.dp).matchParentSize()
                        .clip(RoundedCornerShape(4.dp)).background(Color(0xFFFF5E57))
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF2B2D7A))
                        .border(1.5.dp, Color(0xFFFFE066), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(shortTitle, color = Color(0xFFFFF5D1), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
