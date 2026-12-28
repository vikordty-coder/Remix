package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toon.AspectRatio
import com.example.toon.EditorScreen
import com.example.toon.StudioTab
import com.example.toon.StudioUiState
import com.example.toon.ToonCatalog
import com.example.toon.ToonStudioViewModel

private data class CapCutDockItem(
    val id: String,
    val label: String,
    val tab: StudioTab,
    val adeganSubMode: Int = 0,
    val icon: ImageVector,
    val activeIcon: ImageVector
)

private val CAPCUT_DOCK_ITEMS = listOf(
    CapCutDockItem("edit", "Edit", StudioTab.ADEGAN, 0, Icons.Outlined.ContentCut, Icons.Rounded.ContentCut),
    CapCutDockItem("audio", "Audio", StudioTab.AUDIO, 0, Icons.Outlined.MusicNote, Icons.Rounded.MusicNote),
    CapCutDockItem("teks", "Teks", StudioTab.TEKS, 0, Icons.Outlined.TextFields, Icons.Rounded.TextFields),
    CapCutDockItem("efek", "Efek", StudioTab.EFEK, 0, Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    CapCutDockItem("kamera", "Kamera", StudioTab.KAMERA, 0, Icons.Outlined.Videocam, Icons.Rounded.Videocam),
    CapCutDockItem("overlay", "Overlay", StudioTab.ADEGAN, 1, Icons.Outlined.Layers, Icons.Rounded.Layers),
    CapCutDockItem("tokoh", "Tokoh", StudioTab.TOKOH, 0, Icons.Outlined.Groups, Icons.Rounded.Groups),
    CapCutDockItem("latar", "Latar", StudioTab.LATAR, 0, Icons.Outlined.Landscape, Icons.Rounded.Landscape)
)

@Composable
fun ToonStudioScreen(vm: ToonStudioViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var showJsonMaster by remember { mutableStateOf(false) }
    var toolDrawerOpen by rememberSaveable { mutableStateOf(false) }
    var activeDockId by rememberSaveable { mutableStateOf("edit") }
    var adeganSubMode by rememberSaveable { mutableStateOf(0) }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    if (state.currentScreen == EditorScreen.HOME) {
        HomeScreen(state = state, vm = vm)
        return
    }

    BackHandler {
        when {
            isFullscreen -> isFullscreen = false
            toolDrawerOpen -> toolDrawerOpen = false
            else -> vm.backToHome()
        }
    }

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbar.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    fun openTool(dockId: String) {
        val item = CAPCUT_DOCK_ITEMS.find { it.id == dockId } ?: CAPCUT_DOCK_ITEMS.first()
        activeDockId = item.id
        adeganSubMode = item.adeganSubMode
        vm.setTab(item.tab)
        toolDrawerOpen = true
        isFullscreen = false
    }

    if (showJsonMaster) {
        JsonMasterDialog(
            state = state,
            vm = vm,
            onDismiss = { showJsonMaster = false }
        )
    }

    ExportDialog(
        state = state.exportState,
        onCancel = { vm.cancelExport() },
        onDismiss = { vm.dismissExportDialog() },
        onRetry = { vm.exportVideoMp4() }
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                if (!isFullscreen) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .statusBarsPadding()
                    ) {
                        StudioTopBar(
                            state = state,
                            vm = vm,
                            onOpenJsonMaster = { showJsonMaster = true }
                        )
                    }
                }
            },
            bottomBar = {
                if (!isWide && !isFullscreen) {
                    CapCutBottomDock(
                        activeDockId = if (toolDrawerOpen) activeDockId else "",
                        onSelectTool = { id ->
                            if (toolDrawerOpen && activeDockId == id) {
                                toolDrawerOpen = false
                            } else {
                                openTool(id)
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        CAPCUT_DOCK_ITEMS.forEach { item ->
                            val selected = state.activeTab == item.tab && (item.tab != StudioTab.ADEGAN || adeganSubMode == item.adeganSubMode)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { openTool(item.id) },
                                icon = { Icon(if (selected) item.activeIcon else item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                    StagePreview(
                        state = state,
                        renderer = vm.renderer,
                        onTogglePlay = { vm.togglePlay() },
                        onSeek = { vm.seekTo(it) },
                        onJumpScene = { vm.jumpToScene(it) },
                        onDragLayer = { dx, dy -> vm.moveSelectedLayerBy(dx, dy) },
                        onUndo = { vm.undo() },
                        onRedo = { vm.redo() },
                        onToggleMute = {
                            val muted = state.ambient.voiceVolume <= 0.01f
                            vm.updateAmbient { it.copy(voiceVolume = if (muted) 1f else 0f) }
                        },
                        onOpenJsonMaster = { showJsonMaster = true },
                        onOpenAudioTool = { openTool("audio") },
                        onOpenTextTool = { openTool("teks") },
                        onOpenCoverExport = { vm.exportPoster(cleanPoster = false) },
                        onOpenAddScene = { openTool("edit") },
                        isFullscreen = isFullscreen,
                        onToggleFullscreen = { isFullscreen = !isFullscreen },
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        ActiveTabBody(state, vm, adeganSubMode, onSubModeChange = { adeganSubMode = it })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    StagePreview(
                        state = state,
                        renderer = vm.renderer,
                        onTogglePlay = { vm.togglePlay() },
                        onSeek = { vm.seekTo(it) },
                        onJumpScene = { vm.jumpToScene(it) },
                        onDragLayer = { dx, dy -> vm.moveSelectedLayerBy(dx, dy) },
                        onUndo = { vm.undo() },
                        onRedo = { vm.redo() },
                        onToggleMute = {
                            val muted = state.ambient.voiceVolume <= 0.01f
                            vm.updateAmbient { it.copy(voiceVolume = if (muted) 1f else 0f) }
                        },
                        onOpenJsonMaster = { showJsonMaster = true },
                        onOpenAudioTool = { openTool("audio") },
                        onOpenTextTool = { openTool("teks") },
                        onOpenCoverExport = { vm.exportPoster(cleanPoster = false) },
                        onOpenAddScene = { openTool("edit") },
                        isFullscreen = isFullscreen,
                        onToggleFullscreen = { isFullscreen = !isFullscreen },
                        compactMode = toolDrawerOpen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (toolDrawerOpen) Modifier else Modifier.weight(1f))
                    )

                    AnimatedVisibility(
                        visible = toolDrawerOpen && !isFullscreen,
                        enter = expandVertically(expandFrom = Alignment.Bottom),
                        exit = shrinkVertically(shrinkTowards = Alignment.Bottom),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (toolDrawerOpen && !isFullscreen) Modifier.weight(1f) else Modifier)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            // Sleek Drawer Header
                            val currentLabel = CAPCUT_DOCK_ITEMS.find { it.id == activeDockId }?.label ?: "Edit"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = currentLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = { toolDrawerOpen = false },
                                    modifier = Modifier.testTag("close_tool_drawer_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Tutup panel",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), thickness = 0.5.dp)
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                ActiveTabBody(state, vm, adeganSubMode, onSubModeChange = { adeganSubMode = it })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTopBar(
    state: StudioUiState,
    vm: ToonStudioViewModel,
    onOpenJsonMaster: () -> Unit
) {
    var ratioOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { vm.backToHome() },
            modifier = Modifier.testTag("back_to_home_button")
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Kembali ke Beranda",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(25.dp)
            )
        }
        IconButton(
            onClick = onOpenJsonMaster,
            modifier = Modifier.testTag("topbar_search_json_button")
        ) {
            Icon(
                Icons.Outlined.Search,
                contentDescription = "Cari atau buka JSON",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(Modifier.weight(1f))

        // Quality / Ratio Pill Dropdown (CapCut style)
        Box {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { ratioOpen = true }
                    .testTag("ratio_chip")
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = state.aspect.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Icon(
                            Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Pilih rasio",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            DropdownMenu(expanded = ratioOpen, onDismissRequest = { ratioOpen = false }) {
                AspectRatio.entries.forEach { ar ->
                    DropdownMenuItem(
                        text = { Text(ar.label) },
                        onClick = {
                            vm.setAspect(ar)
                            ratioOpen = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // Bright Cyan CapCut "Ekspor" Pill Button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(end = 6.dp)
                .clickable { vm.exportVideoMp4() }
                .testTag("topbar_export_button")
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "Ekspor",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CapCutBottomDock(
    activeDockId: String,
    onSelectTool: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            thickness = 0.5.dp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CAPCUT_DOCK_ITEMS.forEach { item ->
                val selected = item.id == activeDockId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .width(64.dp)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTool(item.id) }
                        .padding(vertical = 6.dp)
                        .testTag("tab_${item.id}")
                ) {
                    Icon(
                        imageVector = if (selected) item.activeIcon else item.icon,
                        contentDescription = item.label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun JsonMasterDialog(
    state: StudioUiState,
    vm: ToonStudioViewModel,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val jsonOpenLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importJsonFromUri(uri)
    }
    val jsonSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.saveJsonToUri(uri)
    }
    val activeScene = state.story.scenes.getOrNull(state.activeSceneIndex)
    val phoneHolderId = activeScene?.heldItems?.entries?.firstOrNull { it.value.equals("hp", ignoreCase = true) }?.key
    val accent = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Code,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pusat Kendali JSON",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tokoh, pembawaan HP, objek, latar & kamera mengikuti JSON",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_json_master_button")) {
                        Icon(Icons.Outlined.Close, contentDescription = "Tutup", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Siapa yang Pegang HP?",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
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
                        modifier = Modifier.testTag("master_hp_none")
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
                                selectedContainerColor = accent.copy(alpha = 0.2f),
                                selectedLabelColor = accent
                            ),
                            modifier = Modifier.testTag("master_hp_${ch.id}")
                        )
                    }
                }

                Text(
                    text = "Kode JSON Aktif",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = state.scriptJson,
                    onValueChange = { vm.updateScriptJson(it) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp
                    ),
                    minLines = 8,
                    maxLines = 14,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("json_master_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            vm.applyScriptJson(resetOverrides = true)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("master_apply_json_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Terapkan JSON", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { clipboard.setText(AnnotatedString(vm.exportCompactJsonString())) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("master_copy_json_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin ringkas", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { jsonOpenLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Buka File", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val safeName = state.activeProjectName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "toon_sawah" }
                            jsonSaveLauncher.launch("${safeName}.json")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Simpan File", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTabBody(
    state: StudioUiState,
    vm: ToonStudioViewModel,
    adeganSubMode: Int,
    onSubModeChange: (Int) -> Unit
) {
    when (state.activeTab) {
        StudioTab.ADEGAN -> {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0 to "Cerita", 1 to "Overlay & Lapisan").forEach { (idx, title) ->
                            val selected = adeganSubMode == idx
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    )
                                    .clickable { onSubModeChange(idx) }
                                    .testTag(if (idx == 0) "adegan_sub_story" else "adegan_sub_layers")
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (adeganSubMode == 0) {
                        StoryTabContent(state, vm)
                    } else {
                        LayersTabContent(state, vm)
                    }
                }
            }
        }
        StudioTab.TOKOH -> CharactersTabContent(state, vm)
        StudioTab.LATAR -> LatarTabContent(state, vm)
        StudioTab.TEKS -> TextTabContent(state, vm)
        StudioTab.EFEK -> EfekTabContent(state, vm)
        StudioTab.KAMERA -> KameraTabContent(state, vm)
        StudioTab.AUDIO -> AudioTabContent(state, vm)
    }
}
