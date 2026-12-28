package com.example.toon

import android.graphics.Bitmap

enum class AspectRatio(
    val id: String,
    val label: String,
    val shortLabel: String,
    val width: Int,
    val height: Int,
    val worldScale: Float,
    val textScale: Float
) {
    PORTRAIT_9_16("9:16", "9:16 TikTok / Reels / Shorts", "9:16", 720, 1280, 1.0f, 1.0f),
    FEED_4_5("4:5", "4:5 Feed IG / Facebook", "4:5", 720, 900, 0.85f, 1.0f),
    SQUARE_1_1("1:1", "1:1 Persegi", "1:1", 720, 720, 0.75f, 0.95f),
    LANDSCAPE_16_9("16:9", "16:9 YouTube", "16:9", 1280, 720, 0.65f, 0.85f);

    companion object {
        fun fromId(id: String): AspectRatio = entries.find { it.id == id } ?: PORTRAIT_9_16
    }
}

enum class SubtitleStyle(val id: String, val label: String) {
    POSTER("poster", "Poster 3D"),
    RIBBON("pita", "Pita Merah"),
    COMIC("komik", "Balon Komik"),
    NEON("neon", "Neon Cyan"),
    PLAIN("polos", "Polos"),
    TIKTOK_YELLOW("tiktok_kuning", "TikTok Kuning"),
    CAPSULE_DARK("kapsul_gelap", "Kapsul Gelap"),
    CINEMA_GOLD("sinema_emas", "Sinema Emas"),
    MINT_FRESH("mint_segar", "Segar Mint"),
    SUNSET_POP("senja_pop", "Senja Pop"),
    NEON_PINK("neon_pink", "Neon Pink"),
    HORROR_BLOOD("horor_merah", "Horor Merah"),
    RETRO_BOX("retro_tv", "Retro TV"),
    PASTEL_CUTE("pastel_imut", "Pastel Imut"),
    NEWS_BAR("berita_live", "Berita Live"),
    FIRE_GOLD("api_viral", "Api Viral");

    companion object {
        fun fromId(id: String): SubtitleStyle = entries.find { it.id == id } ?: POSTER
    }
}

enum class SubtitleMode(val id: String, val label: String) {
    POSTER("lama", "Gaya Poster"),
    CUSTOM("atur", "Atur Sendiri"),
    OFF("mati", "Mati");

    companion object {
        fun fromId(id: String): SubtitleMode = entries.find { it.id == id } ?: POSTER
    }
}

enum class WmPosition(val id: String, val label: String, val isRight: Boolean, val isTop: Boolean) {
    TOP_LEFT("ka", "Kiri Atas", false, true),
    TOP_RIGHT("na", "Kanan Atas", true, true),
    BOTTOM_LEFT("kb", "Kiri Bawah", false, false),
    BOTTOM_RIGHT("nb", "Kanan Bawah", true, false);

    companion object {
        fun fromId(id: String): WmPosition = entries.find { it.id == id } ?: TOP_LEFT
    }
}

enum class MotionPreset(val id: String, val label: String, val intensity: Float, val speed: Float) {
    NATURAL("natural", "Natural", 1.0f, 1.0f),
    CINEMATIC("cinematic", "Cinematic", 0.7f, 0.8f),
    REALISTIC("realistic", "Realistis", 0.55f, 0.9f),
    CARTOON("cartoon", "Kartun", 1.35f, 1.0f),
    MINIMAL("minimal", "Minimal", 0.2f, 0.7f);

    companion object {
        fun fromId(id: String): MotionPreset = entries.find { it.id == id } ?: NATURAL
    }
}

enum class HookTemplate(val id: String, val label: String, val sampleText: String) {
    POSTER_3D("poster", "Poster 3D", "GAK NYANGKA BANGET!"),
    VIRAL_FIRE("viral", "Viral Api", "WAJIB TONTON SAMPAI HABIS!"),
    COMIC_POP("komik", "Komik Pop", "WADUH, KACAU PARAH!"),
    HORROR("horror", "Misteri", "JANGAN TONTON SENDIRIAN"),
    NEWS_BREAKING("berita", "Breaking News", "HEBOH SATU KAMPUNG!"),
    CINEMA("sinematik", "Sinematik", "Kisah yang Tak Terlupakan"),
    NEON_NIGHT("neon", "Neon Malam", "RAHASIA TENGAH MALAM"),
    CUTE_PASTEL("lucu", "Kartun Lucu", "Lucunya Bikin Ngakak!"),
    AESTHETIC("aestetik", "Aestetik", "Awalnya Biasa Saja..."),
    FOLKLORE("legenda", "Legenda", "ASAL USUL DESA INI"),
    FOOTBALL_HYPE("bola", "Sepak Bola", "GOL MENIT TERAKHIR!"),
    WAR_ACTION("perang", "Aksi Perang", "SERANGAN DIMULAI!"),
    PLOT_TWIST("twist", "Plot Twist", "TERNYATA DIA..."),
    STORY_DRAMA("drama", "Drama Haru", "Nyesek Banget..."),
    FACT_VIRAL("fakta", "Fakta Unik", "BARU TAHU KAN?"),
    WARNING_RED("peringatan", "Peringatan", "HATI-HATI KALAU..."),
    MANGA_SPEED("anime", "Gaya Anime", "TIDAK MUNGKIN!"),
    RETRO_ARCADE("retro", "Retro Game", "LEVEL TERAKHIR!");

    companion object {
        fun fromId(id: String): HookTemplate = entries.find { it.id == id } ?: POSTER_3D
    }
}

data class PersonSpec(
    val color: Int,
    val pattern: String,
    val hat: String,
    val hair: String,
    val acc: String
)

data class AnimalSpec(
    val color: Int,
    val shape: String,
    val legs: Int,
    val size: Float
)

data class FishSpec(
    val name: String,
    val topColor: Int,
    val bellyColor: Int,
    val finColor: Int,
    val length: Float,
    val height: Float,
    val pattern: String,
    val trait: String
)

data class CropSpec(
    val name: String,
    val form: String,
    val leafColor: Int,
    val fruitColor: Int?,
    val height: Float
)

data class PlaceSpec(
    val id: String,
    val name: String,
    val category: String,
    val ground: String,
    val horizon: String,
    val defaultHouse: String,
    val backProps: List<String>,
    val sideProps: List<String>,
    val isSafe: Boolean = false
)

data class TimeWeatherSpec(
    val id: String,
    val name: String,
    val skyTop: Int,
    val skyBottom: Int,
    val tintColor: Int?,
    val effect: String
)

data class ShotPreset(
    val side: Float,
    val height: Float,
    val dist: Float,
    val targetY: Float,
    val targetZ: Float
)

data class CamPose(
    val tx: Float,
    val ty: Float,
    val tz: Float,
    val r: Float,
    val yaw: Float,
    val pit: Float
)

data class CharacterSpec(
    val id: String,
    val type: String,
    val x: Float,
    val z: Float,
    val sign: String = ""
)

data class ActionSpec(
    val who: String,
    val act: String = "diam",
    val expression: String? = null,
    val moveToX: Float? = null,
    val moveToZ: Float? = null,
    val onProp: String? = null,
    val holdItem: String? = null,
    val hasHoldOverride: Boolean = false,
    val vehicle: String? = null
)

data class PropPlacement(
    val type: String,
    val x: Float,
    val z: Float
)

data class PoseState(
    val pose: String,
    val onProp: String? = null,
    val x: Float? = null,
    val z: Float? = null
)

data class UseState(
    val mode: String, // "naik", "dorong", "jualan"
    val item: String  // vehicle or cart key in ALAS
)

data class CameraSpec(
    val shot: String = "medium",
    val focus: String = "",
    val move: String = "",
    val transition: String = "halus"
)

data class SceneSpec(
    val index: Int,
    val startTime: Float,
    val duration: Float,
    val explicitStart: Float? = null,
    val text: String,
    val camera: CameraSpec,
    val actions: Map<String, ActionSpec>,
    val fromPos: Map<String, Pair<Float, Float>>,
    val toPos: Map<String, Pair<Float, Float>>,
    val expressions: Map<String, String>,
    val poses: Map<String, PoseState>,
    val props: List<PropPlacement>,
    val effects: List<String>,
    val timeWeather: String,
    val cropStage: String,
    val cropType: String,
    val hasDitch: Boolean,
    val placeId: String,
    val houseId: String,
    val signText: String,
    val presentIds: List<String>,
    val heldItems: Map<String, String>,
    val usingItems: Map<String, UseState>,
    val prevScene: SceneSpec? = null
)

data class ParsedStory(
    val title: String,
    val hook: String,
    val part: String,
    val category: String,
    val characters: List<CharacterSpec>,
    val scenes: List<SceneSpec>,
    val totalDuration: Float
)

data class StoryOverrides(
    val placeId: String = "",
    val houseId: String = "",
    val timeWeatherId: String = "",
    val cropId: String = "",
    val cropStage: String = "",
    val propId: String = "",
    val heldItemId: String = "",
    val leftPropId: String = "",
    val rightPropId: String = "",
    val char1: String = "",
    val char2: String = "",
    val char3: String = "",
    val hookText: String = "",
    val partText: String = ""
)

data class BgLayerConfig(
    val assetId: String,
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val blur: Float = 0f,
    val brightness: Float = 100f
)

enum class KeyframeEasing(val id: String, val label: String) {
    EASE_IN_OUT("halus", "Halus"),
    LINEAR("lurus", "Lurus"),
    EASE_OUT("rem", "Mengerem"),
    EASE_IN("gas", "Mempercepat"),
    BOUNCE("pantul", "Memantul");

    companion object {
        fun fromId(id: String): KeyframeEasing = entries.find { it.id == id } ?: EASE_IN_OUT
    }
}

data class CameraKeyframe(
    val id: String,
    val timeRatio: Float, // 0f..1f within scene
    val zoom: Float = 1f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val easing: KeyframeEasing = KeyframeEasing.EASE_IN_OUT
)

data class CharKeyframe(
    val id: String,
    val timeRatio: Float, // 0f..1f within scene
    val x: Float = 0f,    // offset X in world units
    val z: Float = 0f,    // offset Z in world units
    val scale: Float = 1f,
    val expression: String = "",
    val action: String = "",
    val easing: KeyframeEasing = KeyframeEasing.EASE_IN_OUT
)

data class LayerKeyframe(
    val id: String,
    val timeRatio: Float, // 0f..1f within scene
    val x: Float,
    val y: Float,
    val widthFrac: Float,
    val rotation: Float,
    val easing: KeyframeEasing = KeyframeEasing.EASE_IN_OUT
)

data class OverlayLayer(
    val id: String,
    val assetId: String,
    val label: String,
    val x: Float = 0.5f,
    val y: Float = 0.62f,
    val widthFrac: Float = 0.38f,
    val rotation: Float = 0f,
    val flipX: Boolean = false,
    val inFront: Boolean = true,
    val anim: String = "", // "", "jalan", "lari", "lompat", "makan", "terbang", "renang"
    val startSec: Float = 0f,
    val endSec: Float = 999f,
    val keyframes: List<LayerKeyframe> = emptyList()
)

data class FreeTextOverlay(
    val id: String,
    val text: String,
    val x: Float = 0.5f,
    val y: Float = 0.28f,
    val sizePx: Float = 44f,
    val color: Int = 0xFFFFFFFF.toInt(),
    val outlineColor: Int = 0xFF101820.toInt(),
    val outlineWidth: Float = 6f,
    val shadow: Boolean = true,
    val bgEnabled: Boolean = false,
    val bgColor: Int = 0xAA000000.toInt(),
    val fontKey: String = "0",
    val startSec: Float = 0f,
    val endSec: Float = 999f
)

data class SceneEditorState(
    val bg: BgLayerConfig? = null,
    val layers: List<OverlayLayer> = emptyList(),
    val freeTexts: List<FreeTextOverlay> = emptyList(),
    val hideSubtitle: Boolean = false,
    val customText: String = "",
    val exprOverrides: Map<String, String> = emptyMap(),
    val shotOverride: String = "",
    val camMoveOverride: String = "",
    val doorSound: Boolean = false,
    val camKeyframes: List<CameraKeyframe> = emptyList(),
    val charKeyframes: Map<String, List<CharKeyframe>> = emptyMap(),
    val charWalkingOverrides: Map<String, Boolean> = emptyMap(),
    val charSpeakingOverrides: Map<String, Boolean> = emptyMap(),
    val charActionOverrides: Map<String, String> = emptyMap(),
    val chickenFeathersOverride: Boolean? = null,
    val activeEffects: Set<String> = emptySet()
)

data class GlobalStyleState(
    val showOpeningHook: Boolean = true,
    val hookTemplate: HookTemplate = HookTemplate.POSTER_3D,
    val hookFontIndex: Int = -1, // -1 = ikut template, 0..10 = font pilihan
    val subtitleStyle: SubtitleStyle = SubtitleStyle.POSTER,
    val subtitleMode: SubtitleMode = SubtitleMode.POSTER,
    val subSize: Float = 52f,
    val subColor: Int = 0xFFFFFFFF.toInt(),
    val subXPercent: Float = 50f,
    val subYPercent: Float = 74f,
    val subFontIndex: Int = 0, // 0..10 bundled fonts
    val subFontKey: String = "", // optional "imp_<id>" or "0".."10"
    val subOutline: Float = 8f,
    val subOutlineColor: Int = 0xFF101820.toInt(),
    val subShadow: Boolean = true,
    val subBgEnabled: Boolean = false,
    val subBgColor: Int = 0x99000000.toInt(),
    val subAnim: String = "halus", // "halus", "naik", ""
    val subDelay: Float = 0f,
    val subDuration: Float = 999f,
    val motionPreset: MotionPreset = MotionPreset.NATURAL,
    val motionSpeed: Float = 1f,
    val motionIntensity: Float = 1f,
    val showChickenFeathers: Boolean = false
)

data class WatermarkState(
    val enabled: Boolean = true,
    val accountName: String = "Ada Aja Cerita",
    val username: String = "@adaaja.cerita",
    val position: WmPosition = WmPosition.TOP_LEFT,
    val showSocials: Boolean = true,
    val logoBitmap: Bitmap? = null,
    val ytIcon: Bitmap? = null,
    val igIcon: Bitmap? = null,
    val ttIcon: Bitmap? = null
)

data class AmbientMix(
    val voiceVolume: Float = 1f,
    val lipSyncEnabled: Boolean = true,
    val wind: Float = 0f,
    val birds: Float = 0f,
    val rooster: Float = 0f,
    val cow: Float = 0f,
    val footsteps: Float = 0f,
    val music: Float = 0f
)

data class EditorSnapshot(
    val sceneStates: Map<Int, SceneEditorState> = emptyMap(),
    val globalStyle: GlobalStyleState = GlobalStyleState(),
    val ambient: AmbientMix = AmbientMix()
)

data class BuiltInStoryEntry(
    val id: String,
    val category: String,
    val title: String,
    val json: String
)

data class ItemSpec(
    val id: String,
    val category: String,
    val name: String,
    val isLarge: Boolean = false
)

data class LayerCatalogItem(
    val assetId: String,
    val category: String,
    val kind: String, // "h", "a", "b", "t"
    val key: String,
    val label: String
)

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Running(val progress: Float, val statusText: String, val isPoster: Boolean = false) : ExportUiState
    data class Done(
        val filePath: String,
        val fileName: String,
        val isVideo: Boolean,
        val fileSizeMb: Float,
        val durationSec: Float,
        val audioDurationSec: Float? = null,
        val savedToGallery: Boolean = false,
        val message: String = ""
    ) : ExportUiState
    data class Error(val message: String) : ExportUiState
}
