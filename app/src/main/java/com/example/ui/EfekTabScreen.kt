package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toon.EffectSpec
import com.example.toon.StudioUiState
import com.example.toon.ToonEffects
import com.example.toon.ToonStudioViewModel

private fun effectIcon(iconName: String): ImageVector = when (iconName) {
    "flame", "torch", "candle" -> Icons.Rounded.LocalFireDepartment
    "smoke", "fog", "gfog" -> Icons.Rounded.Cloud
    "sparks", "boom" -> Icons.Rounded.Whatshot
    "firefly", "firework" -> Icons.Rounded.AutoAwesome
    "flicker", "bulb" -> Icons.Rounded.Lightbulb
    "sunrays", "rainbow" -> Icons.Rounded.WbSunny
    "rain", "sweat", "tear" -> Icons.Rounded.WaterDrop
    "bolt" -> Icons.Rounded.Bolt
    "wind" -> Icons.Rounded.Air
    "snow" -> Icons.Rounded.AcUnit
    "leaf" -> Icons.Rounded.Eco
    "flood" -> Icons.Rounded.Waves
    "heart" -> Icons.Rounded.Favorite
    "angry" -> Icons.Rounded.FlashOn
    "dizzy", "star" -> Icons.Rounded.Star
    "question" -> Icons.Rounded.QuestionMark
    "exclaim" -> Icons.Rounded.PriorityHigh
    "zzz", "ghost" -> Icons.Rounded.Nightlight
    "dust" -> Icons.Rounded.Grain
    "speed" -> Icons.Rounded.Speed
    "shake" -> Icons.Rounded.Vibration
    "money" -> Icons.Rounded.AttachMoney
    "confetti" -> Icons.Rounded.Celebration
    "net" -> Icons.Rounded.GridOn
    "cheer" -> Icons.Rounded.SportsSoccer
    "eyes" -> Icons.Rounded.Visibility
    "bat" -> Icons.Rounded.Pets
    "web" -> Icons.Rounded.GridOn
    "dark" -> Icons.Rounded.Help
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun EfekTabContent(state: StudioUiState, vm: ToonStudioViewModel) {
    var selectedCat by remember { mutableStateOf("Semua") }
    val activeEffects = state.activeSceneEditor.activeEffects
    val categories = remember { listOf("Semua") + ToonEffects.CATEGORIES }
    val filtered = remember(selectedCat) {
        if (selectedCat == "Semua") ToonEffects.ALL_EFFECTS
        else ToonEffects.ALL_EFFECTS.filter { it.category == selectedCat }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active status & bulk action bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (activeEffects.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = if (activeEffects.isEmpty()) "0 efek aktif" else "${activeEffects.size} efek aktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeEffects.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = { vm.applyEffectsToAllScenes() },
                    enabled = activeEffects.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("efek_apply_all_button")
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Semua", fontSize = 11.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { vm.clearActiveSceneEffects() },
                    enabled = activeEffects.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("efek_clear_all_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Hapus semua efek", modifier = Modifier.size(16.dp))
                }
            }
        }

        // Category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val selected = cat == selectedCat
                FilterChip(
                    selected = selected,
                    onClick = { selectedCat = cat },
                    label = { Text(cat, maxLines = 1, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("efek_cat_${cat.lowercase().replace(" ", "_")}")
                )
            }
        }

        // 3-Column CapCut-style effect tile grid
        val rows = remember(filtered) { filtered.chunked(3) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { spec ->
                        EffectTileCard(
                            spec = spec,
                            selected = spec.id in activeEffects,
                            onClick = { vm.toggleEffect(spec.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun EffectTileCard(
    spec: EffectSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(spec.color)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .heightIn(min = 86.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("efek_item_${spec.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 10.dp)) {
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = "Aktif",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = effectIcon(spec.iconName),
                        contentDescription = spec.name,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = spec.name,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
