package com.example.toon

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.UUID
import kotlin.math.min

enum class EditorScreen {
    HOME,
    EDITOR
}

enum class StudioTab(val label: String) {
    ADEGAN("Adegan"),
    TOKOH("Tokoh"),
    LATAR("Latar"),
    TEKS("Teks"),
    EFEK("Efek"),
    KAMERA("Kamera"),
    AUDIO("Audio")
}

data class StudioUiState(
    val currentScreen: EditorScreen = EditorScreen.HOME,
    val projects: List<ToonProjectMeta> = emptyList(),
    val activeProjectId: String = "",
    val activeProjectName: String = "Cerita Sawah",
    val activeTab: StudioTab = StudioTab.ADEGAN,
    val selectedStoryId: String = "contoh",
    val scriptJson: String = ToonStories.BUILT_IN.first().json,
    val narrationInput: String = "",
    val story: ParsedStory = ToonStories.parseScript(ToonStories.BUILT_IN.first().json),
    val currentTime: Float = 0.6f,
    val isPlaying: Boolean = false,
    val aspect: AspectRatio = AspectRatio.PORTRAIT_9_16,
    val overrides: StoryOverrides = StoryOverrides(),
    val globalStyle: GlobalStyleState = GlobalStyleState(),
    val watermark: WatermarkState = WatermarkState(),
    val sceneStates: Map<Int, SceneEditorState> = emptyMap(),
    val ambient: AmbientMix = AmbientMix(),
    val selectedLayerId: String? = null,
    val selectedFreeTextId: String? = null,
    val assets: Map<String, Bitmap> = emptyMap(),
    val importedAssets: List<ImportedAssetEntry> = emptyList(),
    val importedFonts: List<ImportedFontEntry> = emptyList(),
    val fontTypefaces: Map<String, Typeface> = emptyMap(),
    val decodedAudio: DecodedAudio? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val exportState: ExportUiState = ExportUiState.Idle,
    val statusMessage: String? = null,
    val activePlaceCategory: String = ToonCatalog.PLACES_BY_CATEGORY.keys.first(),
    val activeCharCategory: String = ToonCatalog.CHARACTER_CATEGORIES.keys.first(),
    val renderTick: Long = 0L
) {
    val activeSceneIndex: Int
        get() {
            val sc = story.scenes
            if (sc.isEmpty()) return 0
            for (i in sc.indices.reversed()) {
                if (currentTime >= sc[i].startTime) return i
            }
            return 0
        }

    val activeSceneEditor: SceneEditorState
        get() = sceneStates[activeSceneIndex] ?: SceneEditorState()
}

class ToonStudioViewModel(app: Application) : AndroidViewModel(app) {
    val renderer = ToonRenderer(app.applicationContext)
    private val audioPlayer = ToonAudioPlayer()
    private val prefs = app.getSharedPreferences("toon_sawah_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(StudioUiState())
    val state: StateFlow<StudioUiState> = _state.asStateFlow()

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()
    private var playJob: Job? = null
    private var exportJob: Job? = null
    @Volatile private var cancelExportFlag = false

    init {
        restorePrefs()
        loadInitialProjectsAndAssets()
        startPlayLoop()
    }

    private fun loadInitialProjectsAndAssets() {
        val ctx = getApplication<Application>()
        val list = ToonProjectManager.loadProjects(ctx)
        val first = list.first()
        val parsed = try { ToonStories.parseScript(first.scriptJson) } catch (_: Exception) { _state.value.story }
        _state.update { s ->
            s.copy(
                projects = list,
                activeProjectId = first.id,
                activeProjectName = first.name,
                aspect = AspectRatio.fromId(first.aspectId),
                scriptJson = first.scriptJson,
                story = parsed
            )
        }
        viewModelScope.launch {
            val (entries, bmps) = ToonZipImporter.loadSavedAssets(ctx)
            val (fontEntries, typefaces) = ToonFontImporter.loadSavedFonts(ctx)
            if (typefaces.isNotEmpty()) renderer.registerImportedFonts(typefaces)
            if (entries.isNotEmpty() || fontEntries.isNotEmpty()) {
                _state.update { s ->
                    s.copy(
                        importedAssets = entries,
                        assets = s.assets + bmps,
                        importedFonts = fontEntries,
                        fontTypefaces = typefaces,
                        renderTick = s.renderTick + 1
                    )
                }
            }
        }
    }

    private fun restorePrefs() {
        val ratioId = prefs.getString("ratio", AspectRatio.PORTRAIT_9_16.id) ?: AspectRatio.PORTRAIT_9_16.id
        val wmName = prefs.getString("wm_name", "Ada Aja Cerita") ?: "Ada Aja Cerita"
        val wmUser = prefs.getString("wm_user", "@adaaja.cerita") ?: "@adaaja.cerita"
        val wmPos = WmPosition.fromId(prefs.getString("wm_pos", WmPosition.TOP_LEFT.id) ?: "ka")
        val wmOn = prefs.getBoolean("wm_on", true)
        val savedJson = prefs.getString("last_json", null)
        val parsed = savedJson?.let { try { ToonStories.parseScript(it) } catch (_: Exception) { null } }

        _state.update { s ->
            s.copy(
                aspect = AspectRatio.fromId(ratioId),
                watermark = s.watermark.copy(enabled = wmOn, accountName = wmName, username = wmUser, position = wmPos),
                scriptJson = if (parsed != null) savedJson else s.scriptJson,
                story = parsed ?: s.story
            )
        }
    }

    private fun savePrefs() {
        val s = _state.value
        prefs.edit()
            .putString("ratio", s.aspect.id)
            .putString("wm_name", s.watermark.accountName)
            .putString("wm_user", s.watermark.username)
            .putString("wm_pos", s.watermark.position.id)
            .putBoolean("wm_on", s.watermark.enabled)
            .putString("last_json", s.scriptJson)
            .apply()
        persistActiveProject()
    }

    private fun persistActiveProject() {
        val s = _state.value
        if (s.activeProjectId.isBlank()) return
        val updatedMeta = ToonProjectManager.buildMetaFromStory(
            id = s.activeProjectId,
            name = s.activeProjectName,
            aspect = s.aspect,
            scriptJson = s.scriptJson,
            story = s.story
        )
        val newList = s.projects
            .map { if (it.id == s.activeProjectId) updatedMeta else it }
            .let { if (it.any { p -> p.id == s.activeProjectId }) it else listOf(updatedMeta) + it }
            .sortedByDescending { it.updatedAt }
        _state.update { it.copy(projects = newList) }
        ToonProjectManager.saveProjects(getApplication(), newList)
    }

    fun openProject(meta: ToonProjectMeta) {
        val parsed = try {
            ToonStories.parseScript(meta.scriptJson, StoryOverrides(), null)
        } catch (_: Exception) {
            ToonStories.parseScript(ToonStories.BUILT_IN.first().json)
        }
        undoStack.clear()
        redoStack.clear()
        _state.update {
            it.copy(
                currentScreen = EditorScreen.EDITOR,
                activeProjectId = meta.id,
                activeProjectName = meta.name,
                aspect = AspectRatio.fromId(meta.aspectId),
                scriptJson = meta.scriptJson,
                story = parsed,
                overrides = StoryOverrides(),
                sceneStates = emptyMap(),
                selectedLayerId = null,
                currentTime = 0.2f,
                isPlaying = true,
                canUndo = false,
                canRedo = false,
                activeTab = StudioTab.ADEGAN,
                renderTick = it.renderTick + 1
            )
        }
        savePrefs()
    }

    fun createProject(name: String, aspect: AspectRatio) {
        val cleanName = name.trim().ifBlank { "Proyek ${_state.value.projects.size + 1}" }
        val json = ToonProjectManager.newProjectTemplateJson(cleanName)
        val parsed = ToonStories.parseScript(json)
        val id = "proj_${UUID.randomUUID().toString().take(8)}"
        val meta = ToonProjectManager.buildMetaFromStory(id, cleanName, aspect, json, parsed)
        val newList = (listOf(meta) + _state.value.projects).sortedByDescending { it.updatedAt }
        ToonProjectManager.saveProjects(getApplication(), newList)
        undoStack.clear()
        redoStack.clear()
        _state.update {
            it.copy(
                projects = newList,
                currentScreen = EditorScreen.EDITOR,
                activeProjectId = id,
                activeProjectName = cleanName,
                aspect = aspect,
                scriptJson = json,
                story = parsed,
                overrides = StoryOverrides(),
                sceneStates = emptyMap(),
                selectedLayerId = null,
                currentTime = 0.2f,
                isPlaying = true,
                canUndo = false,
                canRedo = false,
                activeTab = StudioTab.ADEGAN,
                statusMessage = "Proyek \"$cleanName\" (${aspect.shortLabel}) siap diedit!",
                renderTick = it.renderTick + 1
            )
        }
    }

    fun renameProject(id: String, newName: String) {
        val clean = newName.trim().ifBlank { return }
        val newList = _state.value.projects.map {
            if (it.id == id) it.copy(name = clean, updatedAt = System.currentTimeMillis()) else it
        }.sortedByDescending { it.updatedAt }
        ToonProjectManager.saveProjects(getApplication(), newList)
        _state.update { s ->
            s.copy(
                projects = newList,
                activeProjectName = if (s.activeProjectId == id) clean else s.activeProjectName,
                statusMessage = "Nama diubah menjadi \"$clean\""
            )
        }
    }

    fun duplicateProject(meta: ToonProjectMeta) {
        val copyId = "proj_${UUID.randomUUID().toString().take(8)}"
        val copy = meta.copy(
            id = copyId,
            name = "${meta.name} (Salinan)",
            updatedAt = System.currentTimeMillis()
        )
        val newList = (listOf(copy) + _state.value.projects).sortedByDescending { it.updatedAt }
        ToonProjectManager.saveProjects(getApplication(), newList)
        _state.update { it.copy(projects = newList, statusMessage = "Proyek digandakan!") }
    }

    fun deleteProject(id: String) {
        val remaining = _state.value.projects.filterNot { it.id == id }
        val finalList = if (remaining.isEmpty()) {
            val fresh = ToonProjectManager.loadProjects(getApplication())
            fresh
        } else remaining
        ToonProjectManager.saveProjects(getApplication(), finalList)
        _state.update { it.copy(projects = finalList, statusMessage = "Proyek dihapus") }
    }

    fun backToHome() {
        pause()
        persistActiveProject()
        _state.update { it.copy(currentScreen = EditorScreen.HOME, selectedLayerId = null) }
    }

    private fun pushUndoSnapshot() {
        val s = _state.value
        if (undoStack.size >= 50) undoStack.removeFirst()
        undoStack.addLast(EditorSnapshot(s.sceneStates, s.globalStyle, s.ambient))
        redoStack.clear()
        _state.update { it.copy(canUndo = undoStack.isNotEmpty(), canRedo = false) }
    }

    fun undo() {
        val snap = undoStack.removeLastOrNull() ?: return
        val s = _state.value
        redoStack.addLast(EditorSnapshot(s.sceneStates, s.globalStyle, s.ambient))
        _state.update {
            it.copy(
                sceneStates = snap.sceneStates,
                globalStyle = snap.globalStyle,
                ambient = snap.ambient,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                renderTick = it.renderTick + 1
            )
        }
    }

    fun redo() {
        val snap = redoStack.removeLastOrNull() ?: return
        val s = _state.value
        undoStack.addLast(EditorSnapshot(s.sceneStates, s.globalStyle, s.ambient))
        _state.update {
            it.copy(
                sceneStates = snap.sceneStates,
                globalStyle = snap.globalStyle,
                ambient = snap.ambient,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                renderTick = it.renderTick + 1
            )
        }
    }

    private fun startPlayLoop() {
        playJob?.cancel()
        playJob = viewModelScope.launch {
            var lastMs = System.currentTimeMillis()
            while (true) {
                delay(33L)
                val now = System.currentTimeMillis()
                val dt = ((now - lastMs) / 1000f).coerceIn(0f, 0.1f)
                lastMs = now
                val cur = _state.value
                if (cur.currentScreen == EditorScreen.EDITOR && cur.isPlaying && cur.exportState !is ExportUiState.Running) {
                    val dur = cur.story.totalDuration.coerceAtLeast(1f)
                    val wrapped = cur.currentTime + dt >= dur
                    val next = if (wrapped) (cur.currentTime + dt) % dur else cur.currentTime + dt
                    _state.update { it.copy(currentTime = next, renderTick = it.renderTick + 1) }
                    val audio = cur.decodedAudio
                    if (wrapped && audio != null) {
                        audioPlayer.playFrom(audio.pcmMono, audio.sampleRate, next, cur.ambient.voiceVolume)
                    }
                }
            }
        }
    }

    fun setTab(tab: StudioTab) = _state.update { it.copy(activeTab = tab) }

    fun togglePlay() {
        val cur = _state.value
        val nextPlay = !cur.isPlaying
        _state.update { it.copy(isPlaying = nextPlay) }
        val audio = cur.decodedAudio
        if (nextPlay && audio != null) {
            val dur = cur.story.totalDuration.coerceAtLeast(1f)
            val startAt = if (cur.currentTime >= dur - 0.1f) 0f else cur.currentTime
            if (startAt == 0f) _state.update { it.copy(currentTime = 0f, renderTick = it.renderTick + 1) }
            audioPlayer.playFrom(audio.pcmMono, audio.sampleRate, startAt, cur.ambient.voiceVolume)
        } else {
            audioPlayer.stop()
        }
    }

    fun pause() {
        _state.update { it.copy(isPlaying = false) }
        audioPlayer.stop()
    }

    fun seekTo(sec: Float) {
        val cur = _state.value
        val dur = cur.story.totalDuration.coerceAtLeast(1f)
        val clamped = sec.coerceIn(0f, dur)
        val jumped = kotlin.math.abs(clamped - cur.currentTime) > 0.15f
        _state.update { it.copy(currentTime = clamped, renderTick = it.renderTick + 1) }
        val audio = cur.decodedAudio
        if (cur.isPlaying && audio != null && jumped) {
            audioPlayer.playFrom(audio.pcmMono, audio.sampleRate, clamped, cur.ambient.voiceVolume)
        }
    }

    fun jumpToScene(index: Int) {
        val sc = _state.value.story.scenes.getOrNull(index) ?: return
        seekTo(sc.startTime + 0.05f)
    }

    fun nextScene() = jumpToScene((_state.value.activeSceneIndex + 1).coerceAtMost(_state.value.story.scenes.lastIndex))
    fun prevScene() = jumpToScene((_state.value.activeSceneIndex - 1).coerceAtLeast(0))

    fun setAspect(aspect: AspectRatio) {
        _state.update { it.copy(aspect = aspect, renderTick = it.renderTick + 1) }
        savePrefs()
    }

    fun loadBuiltInStory(entry: BuiltInStoryEntry) {
        val parsed = try { ToonStories.parseScript(entry.json, _state.value.overrides, _state.value.decodedAudio?.durationSec) } catch (_: Exception) { return }
        _state.update {
            it.copy(
                selectedStoryId = entry.id,
                scriptJson = entry.json,
                story = parsed,
                currentTime = 0.2f,
                sceneStates = emptyMap(),
                selectedLayerId = null,
                statusMessage = "Cerita \"${entry.title}\" dimuat!",
                renderTick = it.renderTick + 1
            )
        }
        savePrefs()
    }

    fun updateNarration(text: String) = _state.update { it.copy(narrationInput = text) }

    fun buildFromNarration() {
        val txt = _state.value.narrationInput.trim()
        if (txt.isEmpty()) {
            _state.update { it.copy(statusMessage = "Tulis narasi dulu ya!") }
            return
        }
        val json = ToonStories.fromNarrationToJson("", txt)
        applyScriptJson(json, "Animasi dari narasi berhasil dibuat!")
    }

    fun generateRandomStory() {
        val (title, narr) = ToonStories.randomStory()
        val json = ToonStories.fromNarrationToJson(title, narr)
        applyScriptJson(json, "Cerita \"$title\" siap diputar!")
    }

    fun updateScriptJson(json: String) = _state.update { it.copy(scriptJson = json) }

    fun applyScriptJson(
        json: String = _state.value.scriptJson,
        okMsg: String = "Naskah JSON diterapkan!",
        resetOverrides: Boolean = true,
        preserveTime: Boolean = false
    ) {
        try {
            val normalized = ToonJsonCodec.normalizeForParser(json)
            val effectiveOverrides = if (resetOverrides) StoryOverrides() else _state.value.overrides
            val parsed = ToonStories.parseScript(normalized.internalJson, effectiveOverrides, _state.value.decodedAudio?.durationSec)
            val nextAspect = normalized.aspect ?: _state.value.aspect
            _state.update {
                it.copy(
                    aspect = nextAspect,
                    scriptJson = normalized.internalJson,
                    story = parsed,
                    overrides = effectiveOverrides,
                    currentTime = if (preserveTime) it.currentTime.coerceIn(0f, parsed.totalDuration.coerceAtLeast(1f)) else 0.2f,
                    statusMessage = if (normalized.isCompactInput) {
                        "$okMsg (rasio ${nextAspect.shortLabel})"
                    } else okMsg,
                    renderTick = it.renderTick + 1
                )
            }
            savePrefs()
        } catch (e: Exception) {
            _state.update { it.copy(statusMessage = "JSON belum valid: ${e.message}") }
        }
    }

    fun currentPhoneHolderId(): String? {
        val sc = _state.value.story.scenes.getOrNull(_state.value.activeSceneIndex) ?: return null
        return sc.heldItems.entries.firstOrNull { it.value.equals("hp", ignoreCase = true) }?.key
    }

    /** Writes who holds the smartphone ("pegang": "hp") straight into the live JSON. */
    fun setPhoneHolder(charId: String?) {
        val s = _state.value
        try {
            val updatedJson = ToonJsonCodec.updateHeldItemInJson(
                scriptJson = s.scriptJson,
                targetCharId = charId,
                itemKey = "hp",
                sceneIndex = null
            )
            val nextOv = s.overrides.copy(heldItemId = "")
            val parsed = ToonStories.parseScript(updatedJson, nextOv, s.decodedAudio?.durationSec)
            val label = if (charId == null) {
                "Tidak ada yang pegang HP (diatur di JSON)"
            } else {
                val ch = parsed.characters.find { it.id == charId }
                val nm = ch?.let { ToonCatalog.characterLabel(it.type) } ?: charId
                "$nm sekarang pegang HP (JSON)"
            }
            _state.update {
                it.copy(
                    scriptJson = updatedJson,
                    overrides = nextOv,
                    story = parsed,
                    statusMessage = label,
                    renderTick = it.renderTick + 1
                )
            }
            savePrefs()
        } catch (e: Exception) {
            _state.update { it.copy(statusMessage = "Gagal ubah pemegang HP di JSON: ${e.message}") }
        }
    }

    /** Writes or clears a character's held item ("pegang") directly inside the live JSON. */
    fun setCharacterHeldItemJson(charId: String, itemId: String?) {
        val s = _state.value
        try {
            val clean = itemId?.trim()?.takeIf { it.isNotBlank() }
            val updatedJson = ToonJsonCodec.setCharacterHeldItemInJson(
                scriptJson = s.scriptJson,
                charId = charId,
                itemKey = clean,
                sceneIndex = s.activeSceneIndex
            )
            val nextOv = s.overrides.copy(heldItemId = "")
            val parsed = ToonStories.parseScript(updatedJson, nextOv, s.decodedAudio?.durationSec)
            val chName = parsed.characters.find { it.id == charId }?.let { ToonCatalog.characterLabel(it.type) } ?: charId
            val itemName = if (clean == null) "Kosong" else (ToonCatalog.ITEMS[clean]?.name ?: clean)
            _state.update {
                it.copy(
                    scriptJson = updatedJson,
                    overrides = nextOv,
                    story = parsed,
                    statusMessage = "$chName pegang: $itemName (JSON)",
                    renderTick = it.renderTick + 1
                )
            }
            savePrefs()
        } catch (e: Exception) {
            _state.update { it.copy(statusMessage = "Gagal ubah barang di JSON: ${e.message}") }
        }
    }

    /** Writes the active scene's Canvas background ("latar") directly inside the live JSON. */
    fun setSceneBackgroundInJson(placeId: String) {
        val s = _state.value
        try {
            val updatedJson = ToonJsonCodec.updateSceneBackgroundInJson(
                scriptJson = s.scriptJson,
                sceneIndex = s.activeSceneIndex,
                placeId = placeId
            )
            val nextOv = s.overrides.copy(placeId = "")
            val parsed = ToonStories.parseScript(updatedJson, nextOv, s.decodedAudio?.durationSec)
            val placeName = ToonCatalog.ALL_PLACES[placeId]?.name ?: placeId
            _state.update {
                it.copy(
                    scriptJson = updatedJson,
                    overrides = nextOv,
                    story = parsed,
                    statusMessage = "Latar A${s.activeSceneIndex + 1}: $placeName (JSON)",
                    renderTick = it.renderTick + 1
                )
            }
            savePrefs()
        } catch (e: Exception) {
            _state.update { it.copy(statusMessage = "Gagal ubah latar di JSON: ${e.message}") }
        }
    }

    fun exportCompactJsonString(): String {
        val s = _state.value
        return ToonJsonCodec.exportCompactJson(s.story, s.aspect, s.sceneStates)
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Tidak bisa membaca berkas JSON")
                }
                applyScriptJson(raw, "Berkas JSON berhasil diimpor!")
            } catch (e: Exception) {
                _state.update { it.copy(statusMessage = "Gagal impor JSON: ${e.message}") }
            }
        }
    }

    fun saveJsonToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val jsonOut = exportCompactJsonString()
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonOut.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak bisa menulis berkas JSON")
                }
                _state.update { it.copy(statusMessage = "Proyek JSON berhasil disimpan!") }
            } catch (e: Exception) {
                _state.update { it.copy(statusMessage = "Gagal simpan JSON: ${e.message}") }
            }
        }
    }

    fun updateOverrides(transform: (StoryOverrides) -> StoryOverrides) {
        val newOv = transform(_state.value.overrides)
        val reparsed = try {
            ToonStories.parseScript(_state.value.scriptJson, newOv, _state.value.decodedAudio?.durationSec)
        } catch (_: Exception) {
            _state.value.story
        }
        _state.update { it.copy(overrides = newOv, story = reparsed, renderTick = it.renderTick + 1) }
    }

    fun setPlaceCategory(cat: String) = _state.update { it.copy(activePlaceCategory = cat) }
    fun setCharCategory(cat: String) = _state.update { it.copy(activeCharCategory = cat) }

    fun updateGlobalStyle(transform: (GlobalStyleState) -> GlobalStyleState) {
        pushUndoSnapshot()
        _state.update { it.copy(globalStyle = transform(it.globalStyle), renderTick = it.renderTick + 1) }
    }

    fun updateWatermark(transform: (WatermarkState) -> WatermarkState) {
        _state.update { it.copy(watermark = transform(it.watermark), renderTick = it.renderTick + 1) }
        savePrefs()
    }

    fun updateAmbient(transform: (AmbientMix) -> AmbientMix) {
        pushUndoSnapshot()
        val next = transform(_state.value.ambient)
        audioPlayer.setVolume(next.voiceVolume)
        _state.update { it.copy(ambient = next) }
    }

    fun updateActiveSceneEditor(recordUndo: Boolean = true, transform: (SceneEditorState) -> SceneEditorState) {
        if (recordUndo) pushUndoSnapshot()
        val idx = _state.value.activeSceneIndex
        val map = _state.value.sceneStates.toMutableMap()
        map[idx] = transform(map[idx] ?: SceneEditorState())
        _state.update { it.copy(sceneStates = map, renderTick = it.renderTick + 1) }
    }

    fun copyBgToAllScenes() {
        val bg = _state.value.activeSceneEditor.bg ?: return
        pushUndoSnapshot()
        val map = _state.value.sceneStates.toMutableMap()
        _state.value.story.scenes.indices.forEach { i ->
            map[i] = (map[i] ?: SceneEditorState()).copy(bg = bg)
        }
        _state.update { it.copy(sceneStates = map, statusMessage = "Latar foto disalin ke semua adegan", renderTick = it.renderTick + 1) }
    }

    fun toggleEffect(effectId: String) {
        updateActiveSceneEditor(recordUndo = true) { ed ->
            val next = ed.activeEffects.toMutableSet()
            if (!next.add(effectId)) next.remove(effectId)
            ed.copy(activeEffects = next)
        }
    }

    fun clearActiveSceneEffects() {
        updateActiveSceneEditor(recordUndo = true) { it.copy(activeEffects = emptySet()) }
        _state.update { it.copy(statusMessage = "Efek adegan dibersihkan") }
    }

    fun applyEffectsToAllScenes() {
        val currentEffects = _state.value.activeSceneEditor.activeEffects
        pushUndoSnapshot()
        val map = _state.value.sceneStates.toMutableMap()
        _state.value.story.scenes.indices.forEach { i ->
            map[i] = (map[i] ?: SceneEditorState()).copy(activeEffects = currentEffects)
        }
        _state.update {
            it.copy(
                sceneStates = map,
                statusMessage = "${currentEffects.size} efek diterapkan ke semua adegan",
                renderTick = it.renderTick + 1
            )
        }
    }

    fun addProceduralLayer(item: LayerCatalogItem) {
        val layer = OverlayLayer(
            id = "lay_${UUID.randomUUID().toString().take(6)}",
            assetId = item.assetId,
            label = item.label,
            x = 0.5f,
            y = 0.62f,
            widthFrac = if (item.kind == "b") 0.54f else 0.34f
        )
        updateActiveSceneEditor { ed -> ed.copy(layers = ed.layers + layer) }
        _state.update { it.copy(selectedLayerId = layer.id, statusMessage = "\"${item.label}\" ditambahkan") }
    }

    fun selectLayer(id: String?) = _state.update { it.copy(selectedLayerId = id, renderTick = it.renderTick + 1) }

    fun updateSelectedLayer(recordUndo: Boolean = false, transform: (OverlayLayer) -> OverlayLayer) {
        val lid = _state.value.selectedLayerId ?: return
        updateActiveSceneEditor(recordUndo = recordUndo) { ed ->
            ed.copy(layers = ed.layers.map { if (it.id == lid) transform(it) else it })
        }
    }

    fun deleteLayer(id: String) {
        updateActiveSceneEditor { ed -> ed.copy(layers = ed.layers.filterNot { it.id == id }) }
        if (_state.value.selectedLayerId == id) _state.update { it.copy(selectedLayerId = null) }
    }

    fun duplicateLayer(id: String) {
        val src = _state.value.activeSceneEditor.layers.find { it.id == id } ?: return
        val copy = src.copy(
            id = "lay_${UUID.randomUUID().toString().take(6)}",
            x = (src.x + 0.08f).coerceAtMost(0.92f),
            y = (src.y + 0.04f).coerceAtMost(0.92f)
        )
        updateActiveSceneEditor { ed -> ed.copy(layers = ed.layers + copy) }
        _state.update { it.copy(selectedLayerId = copy.id) }
    }

    fun moveLayerOrder(id: String, moveForward: Boolean) {
        updateActiveSceneEditor { ed ->
            val list = ed.layers.toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            if (idx < 0) return@updateActiveSceneEditor ed
            val target = if (moveForward) idx + 1 else idx - 1
            if (target !in list.indices) return@updateActiveSceneEditor ed
            val item = list.removeAt(idx)
            list.add(target, item)
            ed.copy(layers = list)
        }
    }

    fun trimActiveSceneDuration(deltaSec: Float) {
        val idx = _state.value.activeSceneIndex
        val story = _state.value.story
        if (story.scenes.isEmpty() || idx !in story.scenes.indices) return
        val newScenes = story.scenes.toMutableList()
        val old = newScenes[idx]
        val newDur = (old.duration + deltaSec).coerceIn(0.5f, 120f)
        newScenes[idx] = old.copy(duration = newDur)
        var acc = 0f
        val rebuilt = newScenes.mapIndexed { i, sc ->
            val updated = sc.copy(index = i, startTime = acc, prevScene = null)
            acc += updated.duration
            updated
        }
        val withPrev = rebuilt.mapIndexed { i, sc ->
            sc.copy(prevScene = if (i > 0) rebuilt[i - 1] else null)
        }
        val updatedStory = story.copy(scenes = withPrev, totalDuration = acc)
        _state.update {
            it.copy(
                story = updatedStory,
                statusMessage = "Durasi Adegan ${idx + 1}: ${"%.1f".format(newDur)} dtk",
                renderTick = it.renderTick + 1
            )
        }
        persistActiveProject()
    }

    fun importAssetZip(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(statusMessage = "Mengimpor aset ZIP...") }
            try {
                val res = ToonZipImporter.importZip(getApplication(), uri)
                _state.update { s ->
                    s.copy(
                        importedAssets = res.entries,
                        assets = s.assets + res.bitmaps,
                        statusMessage = if (res.bitmaps.isNotEmpty()) {
                            "Berhasil impor ${res.bitmaps.size} aset!" + (if (res.skippedCount > 0) " (${res.skippedCount} dilewati)" else "")
                        } else {
                            "Tidak ada gambar cocok di ZIP. Cek format b_/t_/x_/o_."
                        },
                        renderTick = s.renderTick + 1
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(statusMessage = "Gagal impor ZIP: ${e.message}") }
            }
        }
    }

    fun applyImportedBg(entry: ImportedAssetEntry) {
        updateActiveSceneEditor { it.copy(bg = BgLayerConfig(assetId = entry.key)) }
        _state.update { it.copy(statusMessage = "Latar \"${entry.baseName}\" dipasang!") }
    }

    fun addImportedSpriteLayer(entry: ImportedAssetEntry) {
        val layer = OverlayLayer(
            id = "lay_${UUID.randomUUID().toString().take(6)}",
            assetId = entry.key,
            label = entry.baseName.replace('_', ' ').replaceFirstChar { it.uppercase() },
            x = 0.5f,
            y = 0.62f,
            widthFrac = if (entry.kind == "tokoh" || entry.kind == "pose") 0.36f else 0.3f
        )
        updateActiveSceneEditor { ed -> ed.copy(layers = ed.layers + layer) }
        _state.update { it.copy(selectedLayerId = layer.id, statusMessage = "\"${layer.label}\" ditambahkan!") }
    }

    fun deleteImportedAsset(key: String) {
        val updated = ToonZipImporter.deleteAsset(getApplication(), key)
        _state.update { s ->
            s.copy(
                importedAssets = updated,
                assets = s.assets - key,
                statusMessage = "Aset dihapus",
                renderTick = s.renderTick + 1
            )
        }
    }

    fun activeSceneRatio(): Float {
        val sc = _state.value.story.scenes.getOrNull(_state.value.activeSceneIndex) ?: return 0f
        return ((_state.value.currentTime - sc.startTime) / sc.duration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    }

    fun jumpToSceneRatio(ratio: Float) {
        val sc = _state.value.story.scenes.getOrNull(_state.value.activeSceneIndex) ?: return
        val target = sc.startTime + sc.duration * ratio.coerceIn(0f, 0.99f)
        seekTo(target)
    }

    fun applyCameraPresetWithKeyframes(presetId: String) {
        val presetName = when (presetId) {
            "dekati" -> "Dekati"
            "jauhi" -> "Jauhi"
            "geser" -> "Geser"
            "naik" -> "Naik"
            "fokus_wajah" -> "Fokus Wajah"
            else -> "Otomatis"
        }
        val kfs = when (presetId) {
            "dekati" -> listOf(
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0f, zoom = 0.92f, panX = 0f, panY = 0f, easing = KeyframeEasing.EASE_IN_OUT),
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 1f, zoom = 1.48f, panX = 0f, panY = 0.12f, easing = KeyframeEasing.EASE_IN_OUT)
            )
            "jauhi" -> listOf(
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0f, zoom = 1.5f, panX = 0f, panY = 0.1f, easing = KeyframeEasing.EASE_IN_OUT),
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 1f, zoom = 0.85f, panX = 0f, panY = 0f, easing = KeyframeEasing.EASE_IN_OUT)
            )
            "geser" -> listOf(
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0f, zoom = 1.15f, panX = -1.6f, panY = 0f, easing = KeyframeEasing.EASE_IN_OUT),
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 1f, zoom = 1.15f, panX = 1.6f, panY = 0f, easing = KeyframeEasing.EASE_IN_OUT)
            )
            "naik" -> listOf(
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0f, zoom = 1.08f, panX = 0f, panY = -0.55f, easing = KeyframeEasing.EASE_IN_OUT),
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 1f, zoom = 1.18f, panX = 0f, panY = 0.65f, easing = KeyframeEasing.EASE_IN_OUT)
            )
            "fokus_wajah" -> listOf(
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0f, zoom = 1.0f, panX = 0f, panY = 0f, easing = KeyframeEasing.EASE_OUT),
                CameraKeyframe("ck_${UUID.randomUUID().toString().take(5)}", 0.7f, zoom = 1.75f, panX = 0f, panY = 0.28f, easing = KeyframeEasing.EASE_OUT)
            )
            else -> emptyList()
        }
        val moveOv = when (presetId) {
            "dekati" -> "in"
            "jauhi" -> "out"
            "geser" -> "kanan"
            "naik" -> "tilt"
            else -> ""
        }
        val shotOv = if (presetId == "fokus_wajah") "close" else ""
        updateActiveSceneEditor { ed ->
            ed.copy(
                camMoveOverride = moveOv,
                shotOverride = if (shotOv.isNotBlank()) shotOv else ed.shotOverride,
                camKeyframes = kfs
            )
        }
        _state.update { it.copy(statusMessage = "Preset kamera \"$presetName\" diterapkan!") }
    }

    fun addCameraKeyframe(zoom: Float, panX: Float, panY: Float, easing: KeyframeEasing) {
        val u = activeSceneRatio()
        val kf = CameraKeyframe(
            id = "ck_${UUID.randomUUID().toString().take(6)}",
            timeRatio = u,
            zoom = zoom.coerceIn(0.5f, 2.4f),
            panX = panX.coerceIn(-3.5f, 3.5f),
            panY = panY.coerceIn(-1.5f, 1.5f),
            easing = easing
        )
        updateActiveSceneEditor { ed ->
            val kept = ed.camKeyframes.filterNot { kotlin.math.abs(it.timeRatio - u) < 0.03f }
            ed.copy(camKeyframes = (kept + kf).sortedBy { it.timeRatio })
        }
        _state.update { it.copy(statusMessage = "Keyframe kamera di ${(u * 100).toInt()}% disimpan") }
    }

    fun deleteCameraKeyframe(id: String) {
        updateActiveSceneEditor { ed -> ed.copy(camKeyframes = ed.camKeyframes.filterNot { it.id == id }) }
    }

    fun clearCameraKeyframes() {
        updateActiveSceneEditor { ed -> ed.copy(camKeyframes = emptyList()) }
        _state.update { it.copy(statusMessage = "Keyframe kamera dibersihkan") }
    }

    fun addCharKeyframe(
        charId: String,
        xOffset: Float,
        zOffset: Float,
        scale: Float,
        expression: String,
        easing: KeyframeEasing,
        action: String = ""
    ) {
        val u = activeSceneRatio()
        val kf = CharKeyframe(
            id = "chk_${UUID.randomUUID().toString().take(6)}",
            timeRatio = u,
            x = xOffset.coerceIn(-4f, 4f),
            z = zOffset.coerceIn(-3f, 3f),
            scale = scale.coerceIn(0.45f, 2.0f),
            expression = expression,
            action = action,
            easing = easing
        )
        updateActiveSceneEditor { ed ->
            val old = ed.charKeyframes[charId].orEmpty().filterNot { kotlin.math.abs(it.timeRatio - u) < 0.03f }
            val updated = (old + kf).sortedBy { it.timeRatio }
            ed.copy(charKeyframes = ed.charKeyframes + (charId to updated))
        }
        _state.update { it.copy(statusMessage = "Keyframe tokoh di ${(u * 100).toInt()}% disimpan") }
    }

    fun deleteCharKeyframe(charId: String, id: String) {
        updateActiveSceneEditor { ed ->
            val updated = ed.charKeyframes[charId].orEmpty().filterNot { it.id == id }
            ed.copy(charKeyframes = ed.charKeyframes + (charId to updated))
        }
    }

    fun clearCharKeyframes(charId: String) {
        updateActiveSceneEditor { ed -> ed.copy(charKeyframes = ed.charKeyframes - charId) }
        _state.update { it.copy(statusMessage = "Keyframe tokoh dibersihkan") }
    }

    fun setCharWalkingOverride(charId: String, walking: Boolean?) {
        updateActiveSceneEditor { ed ->
            val map = ed.charWalkingOverrides.toMutableMap()
            if (walking == null) map.remove(charId) else map[charId] = walking
            ed.copy(charWalkingOverrides = map)
        }
    }

    fun setCharSpeakingOverride(charId: String, speaking: Boolean?) {
        updateActiveSceneEditor { ed ->
            val map = ed.charSpeakingOverrides.toMutableMap()
            if (speaking == null) map.remove(charId) else map[charId] = speaking
            ed.copy(charSpeakingOverrides = map)
        }
    }

    fun setCharActionOverride(charId: String, action: String?) {
        updateActiveSceneEditor { ed ->
            val map = ed.charActionOverrides.toMutableMap()
            val clean = action?.trim().orEmpty()
            if (clean.isEmpty()) map.remove(charId) else map[charId] = clean
            ed.copy(charActionOverrides = map)
        }
    }

    fun setChickenFeathersOverride(enabled: Boolean?) {
        updateActiveSceneEditor { ed ->
            ed.copy(chickenFeathersOverride = enabled)
        }
    }

    fun toggleGlobalChickenFeathers() {
        updateGlobalStyle { it.copy(showChickenFeathers = !it.showChickenFeathers) }
    }

    fun addLayerKeyframe(layerId: String, easing: KeyframeEasing) {
        val u = activeSceneRatio()
        updateActiveSceneEditor { ed ->
            ed.copy(layers = ed.layers.map { lay ->
                if (lay.id != layerId) lay else {
                    val kf = LayerKeyframe(
                        id = "lk_${UUID.randomUUID().toString().take(6)}",
                        timeRatio = u,
                        x = lay.x,
                        y = lay.y,
                        widthFrac = lay.widthFrac,
                        rotation = lay.rotation,
                        easing = easing
                    )
                    val kept = lay.keyframes.filterNot { kotlin.math.abs(it.timeRatio - u) < 0.03f }
                    lay.copy(keyframes = (kept + kf).sortedBy { it.timeRatio })
                }
            })
        }
        _state.update { it.copy(statusMessage = "Keyframe objek di ${(u * 100).toInt()}% disimpan") }
    }

    fun deleteLayerKeyframe(layerId: String, kfId: String) {
        updateActiveSceneEditor { ed ->
            ed.copy(layers = ed.layers.map { lay ->
                if (lay.id != layerId) lay else lay.copy(keyframes = lay.keyframes.filterNot { it.id == kfId })
            })
        }
    }

    fun clearLayerKeyframes(layerId: String) {
        updateActiveSceneEditor { ed ->
            ed.copy(layers = ed.layers.map { lay ->
                if (lay.id != layerId) lay else lay.copy(keyframes = emptyList())
            })
        }
    }

    fun importFont(uri: Uri) {
        viewModelScope.launch {
            val name = queryDisplayName(uri) ?: "font.ttf"
            try {
                val res = ToonFontImporter.importFont(getApplication(), uri, name)
                val newMap = _state.value.fontTypefaces + (res.entry.fontKey to res.typeface)
                renderer.registerImportedFonts(newMap)
                _state.update { s ->
                    s.copy(
                        importedFonts = res.allEntries,
                        fontTypefaces = newMap,
                        globalStyle = s.globalStyle.copy(
                            subtitleMode = SubtitleMode.CUSTOM,
                            subFontKey = res.entry.fontKey
                        ),
                        statusMessage = "Font \"${res.entry.displayName}\" berhasil diimpor!",
                        renderTick = s.renderTick + 1
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(statusMessage = "Gagal impor font: ${e.message}") }
            }
        }
    }

    fun deleteImportedFont(id: String) {
        val remaining = ToonFontImporter.deleteFont(getApplication(), id)
        val key = "imp_$id"
        val newMap = _state.value.fontTypefaces - key
        renderer.registerImportedFonts(newMap)
        _state.update { s ->
            s.copy(
                importedFonts = remaining,
                fontTypefaces = newMap,
                globalStyle = if (s.globalStyle.subFontKey == key) s.globalStyle.copy(subFontKey = "") else s.globalStyle,
                statusMessage = "Font dihapus",
                renderTick = s.renderTick + 1
            )
        }
    }

    fun addFreeText(text: String) {
        val clean = text.trim().ifBlank { "Teks Baru" }
        val ft = FreeTextOverlay(
            id = "ft_${UUID.randomUUID().toString().take(6)}",
            text = clean,
            fontKey = _state.value.globalStyle.subFontKey.ifBlank { _state.value.globalStyle.subFontIndex.toString() }
        )
        updateActiveSceneEditor { ed -> ed.copy(freeTexts = ed.freeTexts + ft) }
        _state.update { it.copy(selectedFreeTextId = ft.id, selectedLayerId = null, statusMessage = "Teks bebas ditambahkan!") }
    }

    fun selectFreeText(id: String?) {
        _state.update { it.copy(selectedFreeTextId = id, selectedLayerId = if (id != null) null else it.selectedLayerId, renderTick = it.renderTick + 1) }
    }

    fun updateFreeText(id: String, recordUndo: Boolean = false, transform: (FreeTextOverlay) -> FreeTextOverlay) {
        updateActiveSceneEditor(recordUndo = recordUndo) { ed ->
            ed.copy(freeTexts = ed.freeTexts.map { if (it.id == id) transform(it) else it })
        }
    }

    fun deleteFreeText(id: String) {
        updateActiveSceneEditor { ed -> ed.copy(freeTexts = ed.freeTexts.filterNot { it.id == id }) }
        if (_state.value.selectedFreeTextId == id) _state.update { it.copy(selectedFreeTextId = null) }
    }

    fun moveSelectedLayerBy(dxFrac: Float, dyFrac: Float) {
        val selText = _state.value.selectedFreeTextId
        if (selText != null) {
            updateFreeText(selText, recordUndo = false) { ft ->
                ft.copy(
                    x = (ft.x + dxFrac).coerceIn(0.08f, 0.92f),
                    y = (ft.y + dyFrac).coerceIn(0.08f, 0.92f)
                )
            }
            return
        }
        val sel = _state.value.selectedLayerId
        if (sel != null) {
            updateSelectedLayer(recordUndo = false) { l ->
                l.copy(
                    x = (l.x + dxFrac).coerceIn(0.05f, 0.95f),
                    y = (l.y + dyFrac).coerceIn(0.05f, 0.95f)
                )
            }
        } else if (_state.value.activeSceneEditor.bg != null) {
            updateActiveSceneEditor(recordUndo = false) { ed ->
                val bg = ed.bg ?: return@updateActiveSceneEditor ed
                ed.copy(bg = bg.copy(offsetX = (bg.offsetX + dxFrac).coerceIn(-0.6f, 0.6f), offsetY = (bg.offsetY + dyFrac).coerceIn(-0.6f, 0.6f)))
            }
        }
    }

    fun importBgPhoto(uri: Uri) {
        viewModelScope.launch {
            val bmp = decodeScaledBitmap(uri, 1080) ?: return@launch
            val id = "bg_${UUID.randomUUID().toString().take(6)}"
            _state.update { it.copy(assets = it.assets + (id to bmp)) }
            updateActiveSceneEditor { it.copy(bg = BgLayerConfig(assetId = id)) }
            _state.update { it.copy(statusMessage = "Foto latar adegan terpasang!") }
        }
    }

    fun importOverlaySticker(uri: Uri) {
        viewModelScope.launch {
            val bmp = decodeScaledBitmap(uri, 720) ?: return@launch
            val id = "img_${UUID.randomUUID().toString().take(6)}"
            val layer = OverlayLayer(id = "lay_${UUID.randomUUID().toString().take(6)}", assetId = id, label = "Stiker Foto", widthFrac = 0.4f)
            _state.update { it.copy(assets = it.assets + (id to bmp), selectedLayerId = layer.id) }
            updateActiveSceneEditor { ed -> ed.copy(layers = ed.layers + layer) }
            _state.update { it.copy(statusMessage = "Stiker foto ditambahkan!") }
        }
    }

    fun importWatermarkAsset(uri: Uri, target: String) {
        viewModelScope.launch {
            val bmp = decodeScaledBitmap(uri, 256) ?: return@launch
            updateWatermark { wm ->
                when (target) {
                    "logo" -> wm.copy(logoBitmap = bmp)
                    "yt" -> wm.copy(ytIcon = bmp)
                    "ig" -> wm.copy(igIcon = bmp)
                    "tt" -> wm.copy(ttIcon = bmp)
                    else -> wm
                }
            }
            _state.update { it.copy(statusMessage = "Ikon watermark diperbarui!") }
        }
    }

    fun clearWatermarkAssets() {
        updateWatermark { it.copy(logoBitmap = null, ytIcon = null, igIcon = null, ttIcon = null) }
        _state.update { it.copy(statusMessage = "Ikon watermark dikembalikan ke bawaan") }
    }

    fun importAudio(uri: Uri) {
        viewModelScope.launch {
            val name = queryDisplayName(uri) ?: "audio.mp3"
            _state.update { it.copy(statusMessage = "Memproses audio $name...") }
            try {
                val decoded = ToonAudio.decodeAudioUri(getApplication(), uri, name)
                val reparsed = ToonStories.parseScript(_state.value.scriptJson, _state.value.overrides, decoded.durationSec)
                _state.update {
                    it.copy(
                        decodedAudio = decoded,
                        story = reparsed,
                        currentTime = 0f,
                        statusMessage = "Audio siap (${"%.1f".format(decoded.durationSec)} dtk) • Lip-sync aktif!",
                        renderTick = it.renderTick + 1
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(statusMessage = "Gagal membaca audio: ${e.message}") }
            }
        }
    }

    fun clearAudio() {
        audioPlayer.stop()
        val reparsed = try { ToonStories.parseScript(_state.value.scriptJson, _state.value.overrides, null) } catch (_: Exception) { _state.value.story }
        _state.update { it.copy(decodedAudio = null, story = reparsed, statusMessage = "Audio dihapus") }
    }

    fun exportPoster(cleanPoster: Boolean = false) {
        if (_state.value.exportState is ExportUiState.Running) return
        val s = _state.value
        _state.update { it.copy(exportState = ExportUiState.Running(0.4f, "Merender Poster PNG...", isPoster = true)) }
        exportJob = viewModelScope.launch {
            try {
                val res = ToonExporter.exportPosterPng(
                    context = getApplication(),
                    renderer = renderer,
                    story = s.story,
                    timeSec = s.currentTime,
                    aspect = s.aspect,
                    style = s.globalStyle,
                    watermark = s.watermark,
                    overrides = s.overrides,
                    sceneStates = s.sceneStates,
                    assets = s.assets,
                    cleanPoster = cleanPoster
                )
                _state.update { it.copy(exportState = res) }
            } catch (e: Exception) {
                _state.update { it.copy(exportState = ExportUiState.Error("Gagal membuat poster: ${e.message}")) }
            }
        }
    }

    fun exportVideoMp4() {
        if (_state.value.exportState is ExportUiState.Running) return
        pause()
        cancelExportFlag = false
        val s = _state.value
        _state.update { it.copy(exportState = ExportUiState.Running(0.02f, "Menyiapkan encoder MP4...")) }
        exportJob = viewModelScope.launch {
            val res = ToonExporter.exportVideoMp4(
                context = getApplication(),
                renderer = renderer,
                story = s.story,
                aspect = s.aspect,
                style = s.globalStyle,
                watermark = s.watermark,
                overrides = s.overrides,
                sceneStates = s.sceneStates,
                assets = s.assets,
                decodedAudio = s.decodedAudio,
                ambient = s.ambient,
                isCancelled = { cancelExportFlag },
                onProgress = { p, msg ->
                    _state.update { it.copy(exportState = ExportUiState.Running(p, msg)) }
                }
            )
            _state.update { it.copy(exportState = res) }
        }
    }

    fun cancelExport() {
        cancelExportFlag = true
        _state.update { it.copy(exportState = ExportUiState.Idle) }
    }

    fun dismissExportDialog() = _state.update { it.copy(exportState = ExportUiState.Idle) }
    fun clearStatusMessage() = _state.update { it.copy(statusMessage = null) }

    private suspend fun decodeScaledBitmap(uri: Uri, maxDim: Int): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val cr = getApplication<Application>().contentResolver
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            var sample = 1
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) sample *= 2
            val realOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            cr.openInputStream(uri)?.use { input: InputStream -> BitmapFactory.decodeStream(input, null, realOpts) }
        } catch (_: Exception) {
            null
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            getApplication<Application>().contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun onCleared() {
        playJob?.cancel()
        exportJob?.cancel()
        audioPlayer.stop()
        super.onCleared()
    }
}
