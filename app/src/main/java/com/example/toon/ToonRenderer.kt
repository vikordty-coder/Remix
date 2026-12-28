package com.example.toon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class ToonRenderer(context: Context) {
    private val cam = ToonCamera()
    private val bebasFont: Typeface = ResourcesCompat.getFont(context, R.font.bebas_neue) ?: Typeface.DEFAULT_BOLD
    private val openSansFont: Typeface = ResourcesCompat.getFont(context, R.font.open_sans) ?: Typeface.DEFAULT
    private val openSansBold: Typeface = Typeface.create(openSansFont, Typeface.BOLD)
    private val serifBold: Typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    private val antonFont: Typeface = ResourcesCompat.getFont(context, R.font.anton) ?: bebasFont
    private val bangersFont: Typeface = ResourcesCompat.getFont(context, R.font.bangers) ?: bebasFont
    private val fredokaFont: Typeface = ResourcesCompat.getFont(context, R.font.fredoka) ?: openSansBold
    private val oswaldFont: Typeface = ResourcesCompat.getFont(context, R.font.oswald) ?: bebasFont
    private val playfairFont: Typeface = ResourcesCompat.getFont(context, R.font.playfair_display) ?: serifBold
    private val creepsterFont: Typeface = ResourcesCompat.getFont(context, R.font.creepster) ?: bebasFont
    private val pacificoFont: Typeface = ResourcesCompat.getFont(context, R.font.pacifico) ?: serifBold
    private val jakartaFont: Typeface = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: openSansBold

    private val defaultYtIcon: Bitmap? = runCatching {
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_social_youtube)
    }.getOrNull()
    private val defaultIgIcon: Bitmap? = runCatching {
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_social_instagram)
    }.getOrNull()
    private val defaultTtIcon: Bitmap? = runCatching {
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_social_tiktok)
    }.getOrNull()
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private val customFonts = mutableMapOf<String, Typeface>()

    fun registerImportedFonts(fonts: Map<String, Typeface>) {
        customFonts.clear()
        customFonts.putAll(fonts)
    }

    private fun resolveFont(idx: Int): Typeface = when (idx) {
        1 -> bebasFont
        2 -> serifBold
        3 -> antonFont
        4 -> bangersFont
        5 -> fredokaFont
        6 -> oswaldFont
        7 -> playfairFont
        8 -> creepsterFont
        9 -> pacificoFont
        10 -> jakartaFont
        else -> openSansBold
    }

    private fun resolveFontKey(fontKey: String, fallbackIdx: Int = 0): Typeface {
        if (fontKey.isNotBlank()) {
            customFonts[fontKey]?.let { return it }
            fontKey.toIntOrNull()?.let { return resolveFont(it) }
        }
        return resolveFont(fallbackIdx)
    }

    private val thumbCache = LinkedHashMap<String, Bitmap>(128, 0.75f, true)

    fun sceneIndexAt(story: ParsedStory, timeSec: Float): Int {
        if (story.scenes.isEmpty()) return 0
        for (i in story.scenes.indices.reversed()) {
            if (timeSec >= story.scenes[i].startTime) return i
        }
        return 0
    }

    fun render(
        canvas: Canvas,
        width: Int,
        height: Int,
        story: ParsedStory,
        timeSec: Float,
        aspect: AspectRatio,
        style: GlobalStyleState,
        watermark: WatermarkState,
        overrides: StoryOverrides,
        sceneStates: Map<Int, SceneEditorState>,
        assets: Map<String, Bitmap>,
        audioEnvelope: FloatArray? = null,
        selectedLayerId: String? = null,
        isPosterClean: Boolean = false,
        showSelectionBox: Boolean = false,
        lipSyncEnabled: Boolean = true,
        selectedFreeTextId: String? = null
    ) {
        if (story.scenes.isEmpty()) return
        val w = width.toFloat()
        val h = height.toFloat()
        val rootClip = canvas.save()
        canvas.clipRect(0f, 0f, w, h)
        try {
        val sIdx = sceneIndexAt(story, timeSec)
        val sc = story.scenes[sIdx]
        val ed = sceneStates[sIdx] ?: SceneEditorState()
        val u = ToonMath.clamp((timeSec - sc.startTime) / max(0.1f, sc.duration), 0f, 1f)
        val animTime = timeSec * style.motionSpeed * style.motionPreset.speed
        val motionInt = style.motionIntensity * style.motionPreset.intensity
        val combinedEffects = ed.activeEffects + sc.effects
        val (shakeX, shakeY) = ToonEffects.shakeOffset(combinedEffects, animTime, w, h)
        if (shakeX != 0f || shakeY != 0f) {
            canvas.translate(shakeX, shakeY)
        }

        // Camera setup
        cam.configure(w, h, aspect)
        val activeShot = ed.shotOverride.ifBlank { sc.camera.shot }
        val activeMove = ed.camMoveOverride.ifBlank { sc.camera.move }
        val focusIds = sc.camera.focus.split(",").map { it.trim().lowercase() }.filter { it.isNotBlank() }
        var sumX = 0f; var sumZ = 0f; var cnt = 0
        focusIds.forEach { fid ->
            val fp = sc.fromPos[fid] ?: return@forEach
            val tp = sc.toPos[fid] ?: fp
            sumX += ToonMath.lerp(fp.first, tp.first, u)
            sumZ += ToonMath.lerp(fp.second, tp.second, u)
            cnt++
        }
        val targetX = if (cnt > 0) sumX / cnt else 0f
        val targetZ = if (cnt > 0) sumZ / cnt else 0f
        val curPose = cam.shotCam(activeShot, targetX, targetZ, activeMove, ToonMath.ease(u), motionInt)
        val prevSc = sc.prevScene
        val prevEd = if (sIdx > 0) sceneStates[sIdx - 1] else null
        val baseCamPose = if (prevSc != null && sc.camera.transition == "halus" && u < 0.2f) {
            val prevFocusIds = prevSc.camera.focus.split(",").map { it.trim().lowercase() }.filter { it.isNotBlank() }
            var pSumX = 0f; var pSumZ = 0f; var pCnt = 0
            prevFocusIds.forEach { fid ->
                val pTo = prevSc.toPos[fid] ?: prevSc.fromPos[fid] ?: return@forEach
                pSumX += pTo.first
                pSumZ += pTo.second
                pCnt++
            }
            val prevTx = if (pCnt > 0) pSumX / pCnt else 0f
            val prevTz = if (pCnt > 0) pSumZ / pCnt else 0f
            val prevShot = prevEd?.shotOverride?.ifBlank { null } ?: prevSc.camera.shot
            val prevMove = prevEd?.camMoveOverride?.ifBlank { null } ?: prevSc.camera.move
            val prevPose = cam.shotCam(prevShot, prevTx, prevTz, prevMove, 1f, motionInt)
            cam.lerpPose(prevPose, curPose, ToonMath.ease(u / 0.2f))
        } else curPose
        val camKf = ToonKeyframes.sampleCamera(ed.camKeyframes, u)
        val camPose = if (camKf != null) {
            baseCamPose.copy(
                tx = baseCamPose.tx + camKf.panX,
                ty = baseCamPose.ty + camKf.panY,
                r = (baseCamPose.r / camKf.zoom.coerceIn(0.45f, 2.5f)).coerceIn(2.2f, 22f)
            )
        } else baseCamPose
        cam.setPose(camPose)

        val placeId = overrides.placeId.ifBlank { sc.placeId }
        val place = ToonCatalog.ALL_PLACES[placeId] ?: ToonCatalog.ALL_PLACES["sawah"]!!
        val twId = overrides.timeWeatherId.ifBlank { sc.timeWeather }
        val tw = ToonCatalog.TIME_WEATHER[twId] ?: ToonCatalog.TIME_WEATHER["siang"]!!
        val cropId = overrides.cropId.ifBlank { sc.cropType }
        val crop = ToonCatalog.CROPS[cropId] ?: ToonCatalog.CROPS["padi"]!!
        val cropStage = overrides.cropStage.ifBlank { sc.cropStage }
        val houseId = if (overrides.houseId.isNotBlank()) overrides.houseId else sc.houseId

        val hy = cam.horizonY()

        // 1. Background layer (either custom uploaded photo or procedural sky/horizon/ground)
        val bgCfg = ed.bg
        val bgBmp = bgCfg?.let { assets[it.assetId] }
        if (bgBmp != null && bgCfg != null) {
            drawCustomBackground(canvas, w, h, bgBmp, bgCfg)
        } else {
            ToonWorld.drawSky(canvas, w, h, hy, tw, animTime)
            ToonWorld.drawHorizon(canvas, w, h, hy, place.horizon, tw, animTime)
            ToonWorld.drawGround(canvas, w, h, hy, place.ground, tw, cam, animTime, sc.hasDitch)
        }

        // 2. Behind-character overlay layers
        ed.layers.filter { !it.inFront }.forEach { layer ->
            if (timeSec in layer.startSec..layer.endSec) {
                drawOverlayLayer(canvas, w, h, layer, assets, animTime, u, showSelectionBox && layer.id == selectedLayerId)
            }
        }

        // 3. Field crops strip (for sawah / kebun / ladang / teh)
        if (bgBmp == null && place.ground in setOf("sawah", "kebun", "teh")) {
            drawFieldCrops(canvas, crop, cropStage, animTime, place.ground)
        }

        // 4. Depth-sorted draw list (world props, house, ALAS, side props, characters, effects)
        data class DrawItem(val zDepth: Float, val order: Int, val draw: () -> Unit)
        val drawList = mutableListOf<DrawItem>()
        var drawSeq = 0
        fun addDraw(zDepth: Float, draw: () -> Unit) {
            drawList.add(DrawItem(zDepth, drawSeq++, draw))
        }

        if (bgBmp == null) {
            // Back house
            if (houseId.isNotBlank()) {
                cam.project(-1.6f, 0f, -6.5f)?.let { p ->
                    addDraw(p[2]) {
                        ToonWorld.drawHouse(canvas, houseId, p[0], p[1], p[3] * 0.0085f)
                    }
                }
            }
            // Back props
            place.backProps.forEachIndexed { idx, pid ->
                val wx = -5.2f + idx * (10.4f / max(1, place.backProps.size - 1).coerceAtLeast(1))
                val wz = -5.8f - (idx % 2) * 1.4f
                cam.project(wx, 0f, wz)?.let { p ->
                    addDraw(p[2]) {
                        ToonWorld.drawWorldProp(canvas, pid, p[0], p[1], p[3] * 0.0095f, animTime, idx + 3)
                    }
                }
            }
            // Side props
            place.sideProps.forEachIndexed { idx, pid ->
                val side = if (idx % 2 == 0) -5.4f else 5.4f
                val wz = -2.8f + (idx / 2) * 1.8f
                cam.project(side, 0f, wz)?.let { p ->
                    addDraw(p[2]) {
                        ToonWorld.drawWorldProp(canvas, pid, p[0], p[1], p[3] * 0.009f, animTime, idx + 20)
                    }
                }
            }
            // User override Left / Right side props
            if (overrides.leftPropId.isNotBlank() && ToonCatalog.ALAS.containsKey(overrides.leftPropId)) {
                cam.project(-3.6f, 0f, -0.8f)?.let { p ->
                    addDraw(p[2]) {
                        canvas.save()
                        canvas.translate(p[0], p[1])
                        ToonPropsAndItems.drawAlas(canvas, overrides.leftPropId, animTime, p[3] * 0.0085f, sc.signText)
                        canvas.restore()
                    }
                }
            }
            if (overrides.rightPropId.isNotBlank() && ToonCatalog.ALAS.containsKey(overrides.rightPropId)) {
                cam.project(3.6f, 0f, -0.8f)?.let { p ->
                    addDraw(p[2]) {
                        canvas.save()
                        canvas.translate(p[0], p[1])
                        ToonPropsAndItems.drawAlas(canvas, overrides.rightPropId, animTime, p[3] * 0.0085f, sc.signText)
                        canvas.restore()
                    }
                }
            }
        }

        // Scene seating / vehicles (ALAS)
        sc.props.forEach { prop ->
            cam.project(prop.x, 0f, prop.z)?.let { p ->
                addDraw(p[2] + 0.04f) {
                    canvas.save()
                    canvas.translate(p[0], p[1])
                    ToonPropsAndItems.drawAlas(canvas, prop.type, animTime, p[3] * 0.009f, sc.signText)
                    canvas.restore()
                }
            }
        }

        // Characters
        val loudness = if (lipSyncEnabled) sampleEnvelope(audioEnvelope, timeSec) else 0f
        val hasAudioEnv = audioEnvelope != null && audioEnvelope.isNotEmpty()
        val presentSet = sc.presentIds.toSet()
        // Keep characters in canonical story.characters order so draw order never alternates
        val presentChars = story.characters.filter { it.id in presentSet }
        val speakerId = ed.charActionOverrides.entries.firstOrNull { it.key in presentSet && it.value == "bicara" }?.key
            ?: sc.actions.values.find { it.who in presentSet && it.act == "bicara" }?.who
            ?: focusIds.firstOrNull { it in presentSet }
            ?: presentChars.firstOrNull()?.id
            ?: ""
        val groupCenterX = if (presentChars.isNotEmpty()) {
            presentChars.map { (sc.fromPos[it.id] ?: (it.x to it.z)).first }.average().toFloat()
        } else 0f
        val speakerX = presentChars.find { it.id == speakerId }?.let {
            (sc.fromPos[it.id] ?: (it.x to it.z)).first
        } ?: groupCenterX

        presentChars.forEach { ch ->
            val from = sc.fromPos[ch.id] ?: (ch.x to ch.z)
            val to = sc.toPos[ch.id] ?: from
            val charKf = ToonKeyframes.sampleChar(ed.charKeyframes[ch.id].orEmpty(), u)
            val wx = ToonMath.lerp(from.first, to.first, ToonMath.ease(u)) + (charKf?.x ?: 0f)
            val wz = ToonMath.lerp(from.second, to.second, ToonMath.ease(u)) + (charKf?.z ?: 0f)
            val dxMove = to.first - from.first
            val autoWalk = hypot(dxMove, to.second - from.second) > 0.25f
            val walking = ed.charWalkingOverrides[ch.id] ?: autoWalk
            val facing = when {
                abs(dxMove) > 0.1f -> if (dxMove < 0f) -1f else 1f
                presentChars.size > 1 && ch.id != speakerId -> if (speakerX < from.first - 0.1f) -1f else 1f
                presentChars.size > 1 -> if (groupCenterX < from.first - 0.15f) -1f else 1f
                else -> 1f
            }
            val phaseSeed = ((ch.id.hashCode() and 0x7FFF) % 97) * 0.73f
            val rawOverrideAct = ed.charActionOverrides[ch.id]?.takeIf { it.isNotBlank() }
            val kfAct = charKf?.action?.takeIf { it.isNotBlank() }
            val baseAct = rawOverrideAct ?: kfAct ?: sc.actions[ch.id]?.act ?: "diam"
            // Smooth auto-cycling animation mode ("ganti") that alternates lively poses every ~1.35s
            val act = if (baseAct == "ganti") {
                val cycle = if (ToonGhosts.isGhost(ch.type)) {
                    listOf("melayang", "bicara", "tunjuk", "lompat", "jalan")
                } else {
                    listOf("diam", "bicara", "tunjuk", "senang", "jalan")
                }
                cycle[((animTime / 1.35f + phaseSeed).toInt() and 0x7FFF) % cycle.size]
            } else baseAct
            val kfExpr = charKf?.expression?.takeIf { it.isNotBlank() }
            val expr = kfExpr ?: ed.exprOverrides[ch.id]?.ifBlank { null } ?: sc.expressions[ch.id] ?: "datar"
            val poseState = sc.poses[ch.id]
            val effectivePose = when (act) {
                "duduk" -> "duduk"
                "jongkok" -> "jongkok"
                "tidur" -> "tidur"
                "jalan", "kabur", "lompat" -> "berdiri"
                else -> poseState?.pose ?: "berdiri"
            }
            val effectiveWalking = ed.charWalkingOverrides[ch.id] ?: (autoWalk || act == "jalan" || act == "kabur")
            val seatLift = if (effectivePose == "berdiri") 0f else (poseState?.onProp?.let { (ToonCatalog.ALAS[it]?.second ?: 0f) } ?: 0f)
            val autoSpeak = (ch.id == speakerId && loudness > 0.08f) || act == "bicara"
            val isSpeaking = ed.charSpeakingOverrides[ch.id] ?: autoSpeak
            val charLoudness = when {
                isSpeaking && ch.id == speakerId && hasAudioEnv -> loudness
                else -> 0f
            }
            val charScaleMul = (charKf?.scale ?: 1f).coerceIn(0.4f, 2.2f)
            val onGroundWater = ToonCatalog.FISH.containsKey(ch.type) && place.ground !in setOf("laut", "sungai", "pantai")

            cam.project(wx, 0f, wz)?.let { p ->
                val scPx = (p[3] / 100f) * charScaleMul
                val prevAct = prevEd?.charActionOverrides?.get(ch.id)?.takeIf { it.isNotBlank() }
                    ?: sc.prevScene?.actions?.get(ch.id)?.act ?: "diam"
                val isClose = activeShot == "close" || activeShot == "detail"
                addDraw(p[2]) {
                    canvas.save()
                    canvas.translate(p[0], p[1] - seatLift * scPx)
                    val activePoseName = when {
                        effectiveWalking -> if (((animTime * 4.5f).toInt() % 2) == 0) "jalan1" else "jalan2"
                        isSpeaking -> "bicara"
                        act == "tunjuk" -> "tunjuk"
                        effectivePose == "tidur" || expr == "tidur" -> "tidur"
                        expr in ToonZipImporter.VALID_POSES -> expr
                        else -> ""
                    }
                    val importedSprite = (if (activePoseName.isNotBlank()) assets["x_${ch.type}_$activePoseName"] else null)
                        ?: assets["t_${ch.type}"]
                        ?: assets["x_${ch.type}_senang"]
                    if (importedSprite != null) {
                        val spriteH = 220f * scPx
                        val spriteW = spriteH * (importedSprite.width.toFloat() / max(1, importedSprite.height))
                        val breath = 1f + sin(animTime * 2.4f + phaseSeed) * 0.018f * motionInt
                        val walkBob = if (effectiveWalking) -abs(sin(animTime * 6.4f + phaseSeed)) * 10f * scPx * motionInt else 0f
                        val talkBounce = if (isSpeaking) -abs(sin(animTime * 8.5f + phaseSeed)) * 4f * scPx * motionInt else 0f
                        val talkStretch = if (isSpeaking) 1f + abs(sin(animTime * 8.5f + phaseSeed)) * 0.025f * motionInt else 1f
                        canvas.translate(0f, walkBob + talkBounce)
                        if (facing < 0f) canvas.scale(-1f, 1f)
                        canvas.scale(2f - breath, breath * talkStretch)
                        canvas.drawBitmap(
                            importedSprite,
                            null,
                            RectF(-spriteW * 0.5f, -spriteH, spriteW * 0.5f, 0f),
                            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                        )
                    } else {
                        ToonCharacters.drawCharacter(
                            canvas = canvas,
                            type = ch.type,
                            t = animTime,
                            action = if (isSpeaking && act == "diam") "bicara" else act,
                            expression = expr,
                            speaking = isSpeaking,
                            loudness = charLoudness,
                            walking = effectiveWalking,
                            pose = effectivePose,
                            facing = facing,
                            heldItem = sc.heldItems[ch.id],
                            useState = sc.usingItems[ch.id],
                            onGroundWater = onGroundWater,
                            signText = sc.signText,
                            motionIntensity = motionInt,
                            scale = scPx,
                            charX = wx,
                            charZ = wz,
                            localTime = (timeSec - sc.startTime).coerceAtLeast(0f),
                            sceneDuration = sc.duration,
                            moveToX = sc.actions[ch.id]?.moveToX,
                            onProp = poseState?.onProp,
                            prevAction = prevAct,
                            isCloseOrDetail = isClose,
                            enableVolumeBuffer = true,
                            phaseSeed = phaseSeed
                        )
                    }
                    canvas.restore()
                }
            }
        }

        // Scene special effects (ikan, ember, perahu)
        if ("ikan" in sc.effects) {
            for (i in 0..5) {
                val fx = -3.8f + i * 1.5f + sin(animTime * 2f + i) * 0.4f
                val fz = -2.2f - (i % 2) * 1.4f
                cam.project(fx, 0f, fz)?.let { p ->
                    addDraw(p[2]) {
                        val fc = if (i % 2 == 0) Color.parseColor("#ff8a2a") else Color.parseColor("#4fd1ff")
                        ToonCharacters.drawMiniFish(canvas, p[0], p[1] - 10f, p[3] * 0.0085f, fc, animTime, i)
                        ToonCharacters.drawSplash(canvas, p[0], p[1], animTime + i * 0.3f, p[3] * 0.006f)
                    }
                }
            }
        }
        if ("ember" in sc.effects) {
            cam.project(-2.2f, 0f, 0.4f)?.let { p ->
                addDraw(p[2]) { ToonPropsAndItems.drawBucket(canvas, p[0], p[1], p[3] * 0.009f) }
            }
            cam.project(2.2f, 0f, 0.6f)?.let { p ->
                addDraw(p[2]) { ToonPropsAndItems.drawBucket(canvas, p[0], p[1], p[3] * 0.009f) }
            }
        }

        // Draw sorted back-to-front with deterministic tie-breaker
        drawList.sortWith(compareByDescending<DrawItem> { it.zDepth }.thenBy { it.order })
        drawList.forEach { it.draw() }

        // 5. Weather / tint / hama / fluttering chicken feathers ("bulu_ayam") overlay
        val showFeathers = ed.chickenFeathersOverride ?: (style.showChickenFeathers || "bulu_ayam" in sc.effects)
        ToonWorld.drawWeather(canvas, w, h, tw, animTime, "hama" in sc.effects, showFeathers)

        // 5b. Dedicated animated visual effects (Api & Cahaya, Cuaca, Ekspresi, Aksi, Perang Bola, Serem)
        if (combinedEffects.isNotEmpty()) {
            ToonEffects.drawEffects(canvas, w, h, combinedEffects, animTime, aspect.textScale * (w / 720f))
        }

        // 6. Front overlay layers
        ed.layers.filter { it.inFront }.forEach { layer ->
            if (timeSec in layer.startSec..layer.endSec) {
                drawOverlayLayer(canvas, w, h, layer, assets, animTime, u, showSelectionBox && layer.id == selectedLayerId)
            }
        }

        // 7. Subtle vignette for cinematic depth
        drawVignette(canvas, w, h)

        // 8. Opening Hook Title Poster & Part badge
        val hookText = overrides.hookText.ifBlank { story.hook.ifBlank { story.title } }
        val partText = ToonStories.formatPartLabel(overrides.partText.ifBlank { story.part })
        if (!isPosterClean && style.showOpeningHook && sIdx == 0 && timeSec < min(3.4f, sc.duration)) {
            drawOpeningHook(canvas, w, h, hookText, partText, story.category, aspect, ToonMath.clamp(timeSec / 0.35f, 0f, 1f), style)
        }

        // 9. Subtitles
        if (!isPosterClean && !ed.hideSubtitle && style.subtitleMode != SubtitleMode.OFF) {
            val subText = ed.customText.ifBlank { sc.text }
            val localT = timeSec - sc.startTime
            if (subText.isNotBlank() && localT >= style.subDelay && localT <= style.subDelay + style.subDuration) {
                drawSubtitle(canvas, w, h, subText, style, aspect, localT - style.subDelay)
            }
        }

        // 9b. Free Text Overlays
        if (!isPosterClean && ed.freeTexts.isNotEmpty()) {
            drawFreeTexts(canvas, w, h, ed.freeTexts, timeSec, aspect, selectedFreeTextId, showSelectionBox)
        }

        // 10. Watermark
        if (watermark.enabled) {
            drawWatermark(canvas, w, h, watermark, aspect)
        }
        } finally {
            canvas.restoreToCount(rootClip)
        }
    }

    private fun drawFieldCrops(canvas: Canvas, crop: CropSpec, stage: String, t: Float, ground: String) {
        val rows = listOf(-4.2f, -3.2f, -2.3f, 2.8f, 3.8f)
        rows.forEachIndexed { rIdx, z ->
            for (cIdx in -5..5) {
                val wx = cIdx * 1.35f + (rIdx % 2) * 0.45f
                if (ground == "sawah" && z in -0.8f..2.2f) continue
                cam.project(wx, 0f, z)?.let { p ->
                    ToonWorld.drawCrop(canvas, crop, stage, p[0], p[1], p[3] * 0.0085f, t, rIdx * 13 + cIdx)
                }
            }
        }
    }

    private fun drawCustomBackground(canvas: Canvas, w: Float, h: Float, bmp: Bitmap, cfg: BgLayerConfig) {
        canvas.save()
        val imgAspect = bmp.width.toFloat() / max(1, bmp.height)
        val viewAspect = w / h
        val baseW = if (imgAspect > viewAspect) h * imgAspect else w
        val baseH = if (imgAspect > viewAspect) h else w / imgAspect
        val drawW = baseW * cfg.zoom
        val drawH = baseH * cfg.zoom
        val left = (w - drawW) * 0.5f + cfg.offsetX * w
        val top = (h - drawH) * 0.5f + cfg.offsetY * h
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val bright = cfg.brightness / 100f
        if (abs(bright - 1f) > 0.02f) {
            paint.colorFilter = ColorMatrixColorFilter(ColorMatrix().apply {
                setScale(bright, bright, bright, 1f)
            })
        }
        canvas.drawBitmap(bmp, null, RectF(left, top, left + drawW, top + drawH), paint)
        canvas.restore()
    }

    private fun drawOverlayLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        layer: OverlayLayer,
        assets: Map<String, Bitmap>,
        t: Float,
        sceneU: Float,
        selected: Boolean
    ) {
        val catItem = ToonCatalog.LAYER_CATALOG.values.flatten().find { it.assetId == layer.assetId }
        val bmp = assets[layer.assetId] ?: catItem?.let { renderProceduralSticker(it, t) } ?: return
        val kf = ToonKeyframes.sampleLayer(layer.keyframes, sceneU)
        val baseX = kf?.x ?: layer.x
        val baseY = kf?.y ?: layer.y
        val baseWidthFrac = kf?.widthFrac ?: layer.widthFrac
        val baseRot = kf?.rotation ?: layer.rotation

        var animX = 0f; var animY = 0f; var animRot = 0f
        when (layer.anim) {
            "jalan" -> { animX = sin(t * 2f) * w * 0.06f; animY = -abs(sin(t * 6f)) * 10f }
            "lari" -> { animX = sin(t * 4.5f) * w * 0.1f; animY = -abs(sin(t * 12f)) * 18f }
            "lompat" -> { animY = -abs(sin(t * 4.5f)) * 42f }
            "makan" -> { animRot = sin(t * 8f) * 8f }
            "terbang" -> { animX = sin(t * 1.8f) * w * 0.08f; animY = sin(t * 3.6f) * 26f }
            "renang" -> { animX = sin(t * 2f) * w * 0.08f; animY = sin(t * 4f) * 8f; animRot = sin(t * 4f) * 4f }
        }

        val cx = baseX * w + animX
        val cy = baseY * h + animY
        val drawW = w * baseWidthFrac
        val drawH = drawW * (bmp.height.toFloat() / max(1, bmp.width))

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(baseRot + animRot)
        if (layer.flipX) canvas.scale(-1f, 1f)
        canvas.drawBitmap(bmp, null, RectF(-drawW * 0.5f, -drawH * 0.5f, drawW * 0.5f, drawH * 0.5f),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        if (selected) {
            val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.parseColor("#2FE08B")
                pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
            }
            canvas.drawRoundRect(RectF(-drawW * 0.5f - 6f, -drawH * 0.5f - 6f, drawW * 0.5f + 6f, drawH * 0.5f + 6f), 10f, 10f, dash)
        }
        canvas.restore()
    }

    private fun drawOpeningHook(
        canvas: Canvas,
        w: Float,
        h: Float,
        hook: String,
        part: String,
        category: String,
        aspect: AspectRatio,
        fadeIn: Float,
        style: GlobalStyleState
    ) {
        val tmpl = style.hookTemplate
        val sc = aspect.textScale * (w / 720f)
        val alpha = (fadeIn * 255).toInt()
        val topY = h * 0.14f
        val maxW = (w * 0.86f).toInt().coerceAtLeast(100)

        val defaultFont = when (tmpl) {
            HookTemplate.POSTER_3D -> bebasFont
            HookTemplate.VIRAL_FIRE -> antonFont
            HookTemplate.COMIC_POP -> bangersFont
            HookTemplate.HORROR -> creepsterFont
            HookTemplate.NEWS_BREAKING -> oswaldFont
            HookTemplate.CINEMA -> playfairFont
            HookTemplate.NEON_NIGHT -> oswaldFont
            HookTemplate.CUTE_PASTEL -> fredokaFont
            HookTemplate.AESTHETIC -> pacificoFont
            HookTemplate.FOLKLORE -> playfairFont
            HookTemplate.FOOTBALL_HYPE -> antonFont
            HookTemplate.WAR_ACTION -> oswaldFont
            HookTemplate.PLOT_TWIST -> bangersFont
            HookTemplate.STORY_DRAMA -> playfairFont
            HookTemplate.FACT_VIRAL -> jakartaFont
            HookTemplate.WARNING_RED -> antonFont
            HookTemplate.MANGA_SPEED -> bebasFont
            HookTemplate.RETRO_ARCADE -> oswaldFont
        }
        val titleTf = if (style.hookFontIndex >= 0) resolveFont(style.hookFontIndex) else defaultFont

        val (fillCol, strokeCol, ribBg, ribTextCol, upperMode) = when (tmpl) {
            HookTemplate.POSTER_3D -> HookColors(Color.parseColor("#FFC83D"), ToonMath.INK, Color.parseColor("#2FE08B"), ToonMath.INK, true)
            HookTemplate.VIRAL_FIRE -> HookColors(Color.parseColor("#FFE433"), Color.parseColor("#9C100C"), Color.parseColor("#E62820"), Color.WHITE, true)
            HookTemplate.COMIC_POP -> HookColors(Color.WHITE, ToonMath.INK, Color.parseColor("#00D4FF"), ToonMath.INK, true)
            HookTemplate.HORROR -> HookColors(Color.parseColor("#FF2E2E"), Color.parseColor("#0A0608"), Color.parseColor("#1A080C"), Color.parseColor("#FF5858"), true)
            HookTemplate.NEWS_BREAKING -> HookColors(Color.WHITE, Color.parseColor("#12161E"), Color.parseColor("#D61C1C"), Color.WHITE, true)
            HookTemplate.CINEMA -> HookColors(Color.parseColor("#F5DF98"), Color.parseColor("#1C140A"), Color.parseColor("#181A20"), Color.parseColor("#F5DF98"), false)
            HookTemplate.NEON_NIGHT -> HookColors(Color.parseColor("#7EF2FF"), Color.parseColor("#140B2E"), Color.parseColor("#FF2EB8"), Color.WHITE, true)
            HookTemplate.CUTE_PASTEL -> HookColors(Color.parseColor("#FFF9F0"), Color.parseColor("#543026"), Color.parseColor("#FF99B8"), Color.parseColor("#3B1C24"), false)
            HookTemplate.AESTHETIC -> HookColors(Color.parseColor("#FFF6E5"), Color.parseColor("#5A3E2B"), Color.parseColor("#2A221C"), Color.parseColor("#F5D8A0"), false)
            HookTemplate.FOLKLORE -> HookColors(Color.parseColor("#FFD768"), Color.parseColor("#3C1610"), Color.parseColor("#7C1E1A"), Color.parseColor("#FFE8A0"), true)
            HookTemplate.FOOTBALL_HYPE -> HookColors(Color.parseColor("#FFE85A"), Color.parseColor("#0A2B16"), Color.parseColor("#169B4A"), Color.WHITE, true)
            HookTemplate.WAR_ACTION -> HookColors(Color.parseColor("#F5E7B8"), Color.parseColor("#1B2118"), Color.parseColor("#B82520"), Color.parseColor("#FFF3C4"), true)
            HookTemplate.PLOT_TWIST -> HookColors(Color.parseColor("#FFF04A"), Color.parseColor("#2A0845"), Color.parseColor("#FF2E88"), Color.WHITE, true)
            HookTemplate.STORY_DRAMA -> HookColors(Color.parseColor("#FFF6E8"), Color.parseColor("#12192A"), Color.parseColor("#1A2742"), Color.parseColor("#F5D47A"), false)
            HookTemplate.FACT_VIRAL -> HookColors(Color.parseColor("#0A1D36"), Color.parseColor("#E6F8FF"), Color.parseColor("#00D4FF"), Color.parseColor("#071C30"), true)
            HookTemplate.WARNING_RED -> HookColors(Color.WHITE, Color.parseColor("#1A0808"), Color.parseColor("#FFD60A"), Color.parseColor("#1A1200"), true)
            HookTemplate.MANGA_SPEED -> HookColors(Color.parseColor("#141414"), Color.WHITE, Color.parseColor("#E61C2E"), Color.WHITE, true)
            HookTemplate.RETRO_ARCADE -> HookColors(Color.parseColor("#FFF5D1"), Color.parseColor("#1A1845"), Color.parseColor("#FF5E57"), Color.WHITE, true)
        }

        val displayText = if (upperMode) hook.uppercase() else hook
        val titleSize = when (tmpl) {
            HookTemplate.AESTHETIC, HookTemplate.CINEMA, HookTemplate.STORY_DRAMA -> (60f * sc).coerceIn(24f, 76f)
            HookTemplate.VIRAL_FIRE, HookTemplate.FOOTBALL_HYPE, HookTemplate.WARNING_RED -> (72f * sc).coerceIn(26f, 88f)
            HookTemplate.HORROR, HookTemplate.FACT_VIRAL -> (66f * sc).coerceIn(26f, 82f)
            HookTemplate.MANGA_SPEED -> (70f * sc).coerceIn(26f, 86f)
            else -> (74f * sc).coerceIn(26f, 92f)
        }

        canvas.save()
        if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.STORY_DRAMA) {
            val topCol = if (tmpl == HookTemplate.STORY_DRAMA) Color.parseColor("#0C1930") else Color.BLACK
            ToonMath.drawVGradient(canvas, 0f, 0f, w, h * 0.44f, ToonMath.withAlpha(topCol, 0.62f * fadeIn), Color.TRANSPARENT)
        }

        // Category ribbon / header
        val ribLabel = when (tmpl) {
            HookTemplate.NEWS_BREAKING -> "BREAKING NEWS"
            HookTemplate.FOOTBALL_HYPE -> "MATCH DAY"
            HookTemplate.WAR_ACTION -> "MISI DARURAT"
            HookTemplate.PLOT_TWIST -> "PLOT TWIST"
            HookTemplate.STORY_DRAMA -> if (category.isNotBlank()) category.uppercase() else "KISAH HARU"
            HookTemplate.FACT_VIRAL -> "TAHUKAH KAMU?"
            HookTemplate.WARNING_RED -> "PERINGATAN!"
            HookTemplate.MANGA_SPEED -> "MOMEN GILA"
            HookTemplate.RETRO_ARCADE -> "STAGE BARU"
            else -> category.uppercase()
        }
        if (ribLabel.isNotBlank()) {
            val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.FOLKLORE || tmpl == HookTemplate.STORY_DRAMA) playfairFont else openSansBold
                textSize = 19f * sc
                color = ToonMath.withAlpha(ribTextCol, fadeIn)
                textAlign = Paint.Align.CENTER
                letterSpacing = if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.STORY_DRAMA) 0.14f else 0.05f
            }
            val tw = rp.measureText(ribLabel) + 38f * sc
            val rect = RectF(w * 0.5f - tw * 0.5f, topY - 22f * sc, w * 0.5f + tw * 0.5f, topY + 13f * sc)
            val rad = when (tmpl) {
                HookTemplate.NEWS_BREAKING, HookTemplate.FOLKLORE, HookTemplate.WAR_ACTION,
                HookTemplate.WARNING_RED, HookTemplate.MANGA_SPEED, HookTemplate.RETRO_ARCADE -> 6f * sc
                else -> 99f
            }
            canvas.drawRoundRect(rect, rad, rad, ToonMath.makeFill(ToonMath.withAlpha(ribBg, 0.95f * fadeIn)))
            if (tmpl != HookTemplate.CINEMA && tmpl != HookTemplate.AESTHETIC && tmpl != HookTemplate.STORY_DRAMA) {
                val ribBorder = when (tmpl) {
                    HookTemplate.FOOTBALL_HYPE -> Color.parseColor("#FFE85A")
                    HookTemplate.RETRO_ARCADE -> Color.parseColor("#FFE066")
                    HookTemplate.WARNING_RED -> Color.parseColor("#1A1200")
                    HookTemplate.MANGA_SPEED -> Color.parseColor("#141414")
                    else -> strokeCol
                }
                canvas.drawRoundRect(rect, rad, rad, ToonMath.makeStroke(ToonMath.withAlpha(ribBorder, fadeIn), 3f * sc))
            }
            canvas.drawText(ribLabel, w * 0.5f, topY + 3f * sc, rp)
        }

        val strokePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = titleTf
            textSize = titleSize
            this.style = Paint.Style.STROKE
            strokeWidth = when (tmpl) {
                HookTemplate.CINEMA, HookTemplate.AESTHETIC, HookTemplate.STORY_DRAMA -> 5f * sc
                HookTemplate.FACT_VIRAL, HookTemplate.MANGA_SPEED -> 7f * sc
                else -> 14f * sc
            }
            strokeJoin = Paint.Join.ROUND
            color = ToonMath.withAlpha(strokeCol, fadeIn)
            letterSpacing = if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.STORY_DRAMA) 0.05f else 0.02f
        }
        val fillPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = titleTf
            textSize = titleSize
            color = ToonMath.withAlpha(fillCol, fadeIn)
            letterSpacing = if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.STORY_DRAMA) 0.05f else 0.02f
            when (tmpl) {
                HookTemplate.NEON_NIGHT -> setShadowLayer(18f * sc, 0f, 0f, ToonMath.withAlpha(Color.parseColor("#00D4FF"), fadeIn))
                HookTemplate.HORROR -> setShadowLayer(14f * sc, 0f, 4f * sc, ToonMath.withAlpha(Color.parseColor("#FF0020"), 0.85f * fadeIn))
                HookTemplate.PLOT_TWIST -> setShadowLayer(16f * sc, 0f, 3f * sc, ToonMath.withAlpha(Color.parseColor("#FF2E88"), 0.85f * fadeIn))
                HookTemplate.FACT_VIRAL, HookTemplate.MANGA_SPEED -> clearShadowLayer()
                else -> setShadowLayer(8f * sc, 0f, 4f * sc, ToonMath.withAlpha(Color.BLACK, 0.45f * fadeIn))
            }
        }
        val sLayout = StaticLayout.Builder.obtain(displayText, 0, displayText.length, strokePaint, maxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(0f, 0.94f).build()
        val fLayout = StaticLayout.Builder.obtain(displayText, 0, displayText.length, fillPaint, maxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(0f, 0.94f).build()

        val titleTop = topY + 26f * sc
        canvas.save()
        when (tmpl) {
            HookTemplate.VIRAL_FIRE -> canvas.rotate(-2.5f, w * 0.5f, titleTop + fLayout.height * 0.5f)
            HookTemplate.COMIC_POP -> {
                canvas.rotate(2f, w * 0.5f, titleTop + fLayout.height * 0.5f)
                val pad = 16f * sc
                val bg = RectF(w * 0.08f - pad, titleTop - 10f * sc, w * 0.92f + pad, titleTop + fLayout.height + 12f * sc)
                canvas.drawRoundRect(bg, 20f * sc, 20f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FFE033"), 0.94f * fadeIn)))
                canvas.drawRoundRect(bg, 20f * sc, 20f * sc, ToonMath.makeStroke(ToonMath.withAlpha(ToonMath.INK, fadeIn), 5f * sc))
            }
            HookTemplate.NEWS_BREAKING -> {
                val bg = RectF(w * 0.06f, titleTop - 8f * sc, w * 0.94f, titleTop + fLayout.height + 10f * sc)
                canvas.drawRoundRect(bg, 10f * sc, 10f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#101620"), 0.9f * fadeIn)))
                canvas.drawRect(RectF(w * 0.06f, titleTop - 8f * sc, w * 0.075f, titleTop + fLayout.height + 10f * sc),
                    ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FF2A24"), fadeIn)))
            }
            HookTemplate.NEON_NIGHT -> {
                val bg = RectF(w * 0.08f, titleTop - 8f * sc, w * 0.92f, titleTop + fLayout.height + 10f * sc)
                canvas.drawRoundRect(bg, 18f * sc, 18f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#0A0620"), 0.78f * fadeIn)))
                canvas.drawRoundRect(bg, 18f * sc, 18f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#00E5FF"), fadeIn), 3.5f * sc))
            }
            HookTemplate.FOLKLORE -> {
                val bg = RectF(w * 0.07f, titleTop - 8f * sc, w * 0.93f, titleTop + fLayout.height + 10f * sc)
                canvas.drawRoundRect(bg, 14f * sc, 14f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#5C1414"), 0.9f * fadeIn)))
                canvas.drawRoundRect(bg, 14f * sc, 14f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFD260"), fadeIn), 3.5f * sc))
            }
            HookTemplate.AESTHETIC -> {
                val ly = titleTop + fLayout.height + 8f * sc
                ToonMath.line(canvas, w * 0.30f, ly, w * 0.70f, ly, ToonMath.withAlpha(Color.parseColor("#F5D8A0"), fadeIn), 2.5f * sc)
            }
            HookTemplate.FOOTBALL_HYPE -> {
                val bg = RectF(w * 0.06f, titleTop - 10f * sc, w * 0.94f, titleTop + fLayout.height + 12f * sc)
                val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(bg.left, bg.top, bg.right, bg.bottom,
                        ToonMath.withAlpha(Color.parseColor("#0C4D27"), 0.94f * fadeIn),
                        ToonMath.withAlpha(Color.parseColor("#169B4A"), 0.92f * fadeIn),
                        Shader.TileMode.CLAMP)
                }
                canvas.drawRoundRect(bg, 12f * sc, 12f * sc, grad)
                canvas.drawRoundRect(bg, 12f * sc, 12f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFE85A"), fadeIn), 4f * sc))
                // Scoreboard side accent bars
                canvas.drawRect(RectF(bg.left, bg.top + 8f * sc, bg.left + 10f * sc, bg.bottom - 8f * sc),
                    ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FFE85A"), fadeIn)))
                canvas.drawRect(RectF(bg.right - 10f * sc, bg.top + 8f * sc, bg.right, bg.bottom - 8f * sc),
                    ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FFE85A"), fadeIn)))
            }
            HookTemplate.WAR_ACTION -> {
                val bg = RectF(w * 0.06f, titleTop - 10f * sc, w * 0.94f, titleTop + fLayout.height + 12f * sc)
                canvas.drawRoundRect(bg, 8f * sc, 8f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#2B3324"), 0.94f * fadeIn)))
                canvas.drawRoundRect(bg, 8f * sc, 8f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#D9A84E"), fadeIn), 3.5f * sc))
                // Top & bottom tactical warning bar
                canvas.drawRect(RectF(bg.left + 4f * sc, bg.top + 2f * sc, bg.right - 4f * sc, bg.top + 7f * sc),
                    ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#C9302C"), fadeIn)))
                canvas.drawRect(RectF(bg.left + 4f * sc, bg.bottom - 7f * sc, bg.right - 4f * sc, bg.bottom - 2f * sc),
                    ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#D9A84E"), fadeIn)))
            }
            HookTemplate.PLOT_TWIST -> {
                canvas.rotate(-2f, w * 0.5f, titleTop + fLayout.height * 0.5f)
                val bg = RectF(w * 0.07f, titleTop - 10f * sc, w * 0.93f, titleTop + fLayout.height + 12f * sc)
                val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(bg.left, bg.top, bg.right, bg.bottom,
                        ToonMath.withAlpha(Color.parseColor("#4B1275"), 0.94f * fadeIn),
                        ToonMath.withAlpha(Color.parseColor("#E02078"), 0.94f * fadeIn),
                        Shader.TileMode.CLAMP)
                }
                canvas.drawRoundRect(bg, 24f * sc, 24f * sc, grad)
                canvas.drawRoundRect(bg, 24f * sc, 24f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFF04A"), fadeIn), 4f * sc))
            }
            HookTemplate.STORY_DRAMA -> {
                val topLine = titleTop - 10f * sc
                val botLine = titleTop + fLayout.height + 10f * sc
                ToonMath.line(canvas, w * 0.22f, topLine, w * 0.78f, topLine, ToonMath.withAlpha(Color.parseColor("#F5D47A"), 0.85f * fadeIn), 2f * sc)
                ToonMath.line(canvas, w * 0.22f, botLine, w * 0.78f, botLine, ToonMath.withAlpha(Color.parseColor("#F5D47A"), 0.85f * fadeIn), 2f * sc)
            }
            HookTemplate.FACT_VIRAL -> {
                val bg = RectF(w * 0.06f, titleTop - 10f * sc, w * 0.94f, titleTop + fLayout.height + 12f * sc)
                val shadow = RectF(bg.left + 6f * sc, bg.top + 6f * sc, bg.right + 6f * sc, bg.bottom + 6f * sc)
                canvas.drawRoundRect(shadow, 18f * sc, 18f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#00A8CC"), 0.92f * fadeIn)))
                canvas.drawRoundRect(bg, 18f * sc, 18f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FFF7D1"), 0.96f * fadeIn)))
                canvas.drawRoundRect(bg, 18f * sc, 18f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#0A1D36"), fadeIn), 4f * sc))
            }
            HookTemplate.WARNING_RED -> {
                val bg = RectF(w * 0.06f, titleTop - 10f * sc, w * 0.94f, titleTop + fLayout.height + 12f * sc)
                canvas.drawRoundRect(bg, 10f * sc, 10f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#D61C1C"), 0.95f * fadeIn)))
                canvas.drawRoundRect(bg, 10f * sc, 10f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFD60A"), fadeIn), 5f * sc))
            }
            HookTemplate.MANGA_SPEED -> {
                canvas.skew(-0.14f, 0f)
                val bg = RectF(w * 0.09f, titleTop - 8f * sc, w * 0.93f, titleTop + fLayout.height + 10f * sc)
                val inkShadow = RectF(bg.left + 8f * sc, bg.top + 8f * sc, bg.right + 8f * sc, bg.bottom + 8f * sc)
                canvas.drawRect(inkShadow, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#E61C2E"), 0.95f * fadeIn)))
                canvas.drawRect(bg, ToonMath.makeFill(ToonMath.withAlpha(Color.WHITE, 0.97f * fadeIn)))
                canvas.drawRect(bg, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#141414"), fadeIn), 5f * sc))
            }
            HookTemplate.RETRO_ARCADE -> {
                val bg = RectF(w * 0.07f, titleTop - 10f * sc, w * 0.93f, titleTop + fLayout.height + 12f * sc)
                val off = RectF(bg.left + 7f * sc, bg.top + 7f * sc, bg.right + 7f * sc, bg.bottom + 7f * sc)
                canvas.drawRoundRect(off, 8f * sc, 8f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FF5E57"), 0.95f * fadeIn)))
                canvas.drawRoundRect(bg, 8f * sc, 8f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#2B2D7A"), 0.96f * fadeIn)))
                canvas.drawRoundRect(bg, 8f * sc, 8f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFE066"), fadeIn), 4.5f * sc))
            }
            else -> Unit
        }
        canvas.translate((w - maxW) * 0.5f, titleTop)
        sLayout.draw(canvas)
        fLayout.draw(canvas)
        canvas.restore()

        // Part badge
        if (part.isNotBlank()) {
            val py = titleTop + 18f * sc + fLayout.height
            val pp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = if (tmpl == HookTemplate.CINEMA || tmpl == HookTemplate.STORY_DRAMA) playfairFont else bebasFont
                textSize = 28f * sc
                color = ToonMath.withAlpha(ToonMath.INK, fadeIn)
                textAlign = Paint.Align.CENTER
            }
            val pw = pp.measureText(part.uppercase()) + 34f * sc
            val pr = RectF(w * 0.5f - pw * 0.5f, py, w * 0.5f + pw * 0.5f, py + 38f * sc)
            canvas.drawRoundRect(pr, 99f, 99f, ToonMath.makeFill(ToonMath.withAlpha(Color.WHITE, fadeIn)))
            canvas.drawRoundRect(pr, 99f, 99f, ToonMath.makeStroke(ToonMath.withAlpha(ToonMath.INK, fadeIn), 3f * sc))
            canvas.drawText(part.uppercase(), w * 0.5f, py + 27f * sc, pp)
        }
        canvas.restore()
    }

    private data class HookColors(
        val fill: Int,
        val stroke: Int,
        val ribBg: Int,
        val ribText: Int,
        val uppercase: Boolean
    )

    private fun drawSubtitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        text: String,
        style: GlobalStyleState,
        aspect: AspectRatio,
        elapsedInSub: Float
    ) {
        val sc = aspect.textScale * (w / 720f)
        val fade = when (style.subAnim) {
            "halus" -> ToonMath.clamp(elapsedInSub / 0.25f, 0f, 1f)
            "naik" -> ToonMath.clamp(elapsedInSub / 0.3f, 0f, 1f)
            else -> 1f
        }
        val liftY = if (style.subAnim == "naik") (1f - fade) * 28f * sc else 0f
        val maxW = (w * 0.86f).toInt().coerceAtLeast(100)

        if (style.subtitleMode == SubtitleMode.CUSTOM) {
            val tf = resolveFontKey(style.subFontKey, style.subFontIndex)
            val tSize = style.subSize * sc
            val centerX = w * (style.subXPercent.coerceIn(10f, 90f) / 100f)
            val baseY = h * (style.subYPercent / 100f) + liftY
            val tpStroke = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = tSize
                this.style = Paint.Style.STROKE
                strokeWidth = style.subOutline * sc
                strokeJoin = Paint.Join.ROUND
                color = ToonMath.withAlpha(style.subOutlineColor, fade)
            }
            val tpFill = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = tSize
                color = ToonMath.withAlpha(style.subColor, fade)
                if (style.subShadow) setShadowLayer(6f * sc, 2f * sc, 3f * sc, ToonMath.withAlpha(Color.BLACK, 0.7f * fade))
            }
            val sl = StaticLayout.Builder.obtain(text, 0, text.length, tpStroke, maxW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            val fl = StaticLayout.Builder.obtain(text, 0, text.length, tpFill, maxW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            val drawLeft = centerX - maxW * 0.5f
            val drawTop = baseY - fl.height * 0.5f
            if (style.subBgEnabled) {
                var maxLineW = 0f
                for (i in 0 until fl.lineCount) maxLineW = max(maxLineW, fl.getLineWidth(i))
                val padX = 20f * sc
                val padY = 12f * sc
                val bgRect = RectF(
                    centerX - maxLineW * 0.5f - padX,
                    drawTop - padY,
                    centerX + maxLineW * 0.5f + padX,
                    drawTop + fl.height + padY
                )
                canvas.drawRoundRect(bgRect, 14f * sc, 14f * sc, ToonMath.makeFill(ToonMath.withAlpha(style.subBgColor, fade)))
            }
            canvas.save()
            canvas.translate(drawLeft, drawTop)
            if (style.subOutline > 0.5f) sl.draw(canvas)
            fl.draw(canvas)
            canvas.restore()
            return
        }

        val st = style.subtitleStyle
        val yCenter = h * 0.76f + liftY
        val fontSize = (40f * sc).coerceIn(18f, 52f)
        val displayText = when (st) {
            SubtitleStyle.POSTER, SubtitleStyle.RIBBON, SubtitleStyle.TIKTOK_YELLOW,
            SubtitleStyle.FIRE_GOLD, SubtitleStyle.NEWS_BAR -> text.uppercase()
            else -> text
        }
        val tf = when (st) {
            SubtitleStyle.POSTER, SubtitleStyle.RIBBON -> bebasFont
            SubtitleStyle.TIKTOK_YELLOW, SubtitleStyle.FIRE_GOLD -> antonFont
            SubtitleStyle.COMIC -> bangersFont
            SubtitleStyle.PASTEL_CUTE -> fredokaFont
            SubtitleStyle.CINEMA_GOLD -> playfairFont
            SubtitleStyle.HORROR_BLOOD -> creepsterFont
            SubtitleStyle.CAPSULE_DARK, SubtitleStyle.MINT_FRESH,
            SubtitleStyle.SUNSET_POP, SubtitleStyle.NEWS_BAR,
            SubtitleStyle.RETRO_BOX -> jakartaFont
            else -> openSansBold
        }
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = when (st) {
                SubtitleStyle.POSTER, SubtitleStyle.TIKTOK_YELLOW, SubtitleStyle.FIRE_GOLD -> fontSize * 1.12f
                SubtitleStyle.COMIC, SubtitleStyle.HORROR_BLOOD -> fontSize * 1.05f
                SubtitleStyle.CINEMA_GOLD -> fontSize * 0.96f
                else -> fontSize * 0.90f
            }
            color = when (st) {
                SubtitleStyle.COMIC -> ToonMath.INK
                SubtitleStyle.NEON -> Color.parseColor("#7EF2FF")
                SubtitleStyle.TIKTOK_YELLOW -> Color.parseColor("#FFE033")
                SubtitleStyle.CINEMA_GOLD -> Color.parseColor("#F8D477")
                SubtitleStyle.MINT_FRESH -> Color.parseColor("#04281D")
                SubtitleStyle.NEON_PINK -> Color.parseColor("#FF85E4")
                SubtitleStyle.HORROR_BLOOD -> Color.parseColor("#FF2E43")
                SubtitleStyle.RETRO_BOX -> Color.parseColor("#FFF4D6")
                SubtitleStyle.PASTEL_CUTE -> Color.parseColor("#4A1E5A")
                SubtitleStyle.FIRE_GOLD -> Color.parseColor("#FFE24A")
                else -> Color.WHITE
            }
            when (st) {
                SubtitleStyle.NEON -> setShadowLayer(18f * sc, 0f, 0f, Color.parseColor("#00D4FF"))
                SubtitleStyle.NEON_PINK -> setShadowLayer(18f * sc, 0f, 0f, Color.parseColor("#FF2BD6"))
                SubtitleStyle.HORROR_BLOOD -> setShadowLayer(14f * sc, 0f, 4f * sc, Color.parseColor("#66000D"))
                SubtitleStyle.CINEMA_GOLD, SubtitleStyle.SUNSET_POP -> setShadowLayer(6f * sc, 0f, 3f * sc, Color.argb(170, 0, 0, 0))
                SubtitleStyle.POSTER, SubtitleStyle.TIKTOK_YELLOW, SubtitleStyle.FIRE_GOLD -> setShadowLayer(8f * sc, 2f * sc, 4f * sc, Color.argb(200, 0, 0, 0))
                else -> Unit
            }
        }
        val layout = StaticLayout.Builder.obtain(displayText, 0, displayText.length, tp, maxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(2f, 1.05f).build()
        var widest = 0f
        for (i in 0 until layout.lineCount) widest = max(widest, layout.getLineWidth(i))
        val boxTop = yCenter - layout.height * 0.5f
        val padX = 24f * sc
        val padY = 12f * sc
        val boxHalfW = max(widest * 0.5f + padX, w * 0.24f).coerceAtMost(w * 0.47f)
        val bgRect = RectF(w * 0.5f - boxHalfW, boxTop - padY, w * 0.5f + boxHalfW, boxTop + layout.height + padY)

        fun drawTextStroke(strokeColor: Int, strokeW: Float) {
            val sp = TextPaint(tp).apply {
                clearShadowLayer()
                this.style = Paint.Style.STROKE
                strokeWidth = strokeW * sc
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                color = ToonMath.withAlpha(strokeColor, fade)
            }
            val sLay = StaticLayout.Builder.obtain(displayText, 0, displayText.length, sp, maxW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(2f, 1.05f).build()
            canvas.save()
            canvas.translate((w - maxW) * 0.5f, boxTop)
            sLay.draw(canvas)
            canvas.restore()
        }

        when (st) {
            SubtitleStyle.RIBBON -> {
                canvas.drawRoundRect(bgRect, 14f * sc, 14f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#D92929"), 0.95f * fade)))
                canvas.drawRoundRect(bgRect, 14f * sc, 14f * sc, ToonMath.makeStroke(ToonMath.withAlpha(ToonMath.INK, fade), 3.5f * sc))
            }
            SubtitleStyle.COMIC -> {
                val shadowR = RectF(bgRect.left + 5f * sc, bgRect.top + 5f * sc, bgRect.right + 5f * sc, bgRect.bottom + 5f * sc)
                canvas.drawRoundRect(shadowR, 24f * sc, 24f * sc, ToonMath.makeFill(ToonMath.withAlpha(ToonMath.INK, 0.9f * fade)))
                canvas.drawRoundRect(bgRect, 24f * sc, 24f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.WHITE, 0.98f * fade)))
                canvas.drawRoundRect(bgRect, 24f * sc, 24f * sc, ToonMath.makeStroke(ToonMath.withAlpha(ToonMath.INK, fade), 4f * sc))
            }
            SubtitleStyle.NEON -> {
                canvas.drawRoundRect(bgRect, 16f * sc, 16f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#081420"), 0.84f * fade)))
                canvas.drawRoundRect(bgRect, 16f * sc, 16f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#4FD1FF"), fade), 3.2f * sc))
            }
            SubtitleStyle.POSTER -> drawTextStroke(ToonMath.INK, 10f)
            SubtitleStyle.TIKTOK_YELLOW -> drawTextStroke(Color.BLACK, 11f)
            SubtitleStyle.FIRE_GOLD -> drawTextStroke(Color.parseColor("#B81D00"), 11f)
            SubtitleStyle.HORROR_BLOOD -> drawTextStroke(Color.parseColor("#180005"), 10f)
            SubtitleStyle.CAPSULE_DARK -> {
                canvas.drawRoundRect(bgRect, 999f, 999f, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#0F1D17"), 0.90f * fade)))
                canvas.drawRoundRect(bgRect, 999f, 999f, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#2BE48E"), fade), 2.8f * sc))
            }
            SubtitleStyle.CINEMA_GOLD -> {
                val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bgRect.left, bgRect.top, bgRect.right, bgRect.top,
                        intArrayOf(
                            ToonMath.withAlpha(Color.BLACK, 0f),
                            ToonMath.withAlpha(Color.parseColor("#12100A"), 0.80f * fade),
                            ToonMath.withAlpha(Color.BLACK, 0f)
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(w * 0.04f, bgRect.top, w * 0.96f, bgRect.bottom, gradPaint)
                ToonMath.line(canvas, w * 0.28f, bgRect.top + 1f, w * 0.72f, bgRect.top + 1f, ToonMath.withAlpha(Color.parseColor("#F8D477"), 0.7f * fade), 2f * sc)
                ToonMath.line(canvas, w * 0.28f, bgRect.bottom - 1f, w * 0.72f, bgRect.bottom - 1f, ToonMath.withAlpha(Color.parseColor("#F8D477"), 0.7f * fade), 2f * sc)
            }
            SubtitleStyle.MINT_FRESH -> {
                canvas.drawRoundRect(bgRect, 18f * sc, 18f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#3AF09C"), 0.95f * fade)))
                canvas.drawRoundRect(bgRect, 18f * sc, 18f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#084A32"), fade), 3f * sc))
            }
            SubtitleStyle.SUNSET_POP -> {
                val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bgRect.left, bgRect.top, bgRect.right, bgRect.bottom,
                        ToonMath.withAlpha(Color.parseColor("#FF7A18"), 0.95f * fade),
                        ToonMath.withAlpha(Color.parseColor("#E52E71"), 0.95f * fade),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(bgRect, 18f * sc, 18f * sc, sunPaint)
                canvas.drawRoundRect(bgRect, 18f * sc, 18f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.WHITE, 0.75f * fade), 2.5f * sc))
            }
            SubtitleStyle.NEON_PINK -> {
                canvas.drawRoundRect(bgRect, 16f * sc, 16f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#1D0A22"), 0.86f * fade)))
                canvas.drawRoundRect(bgRect, 16f * sc, 16f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FF4CE2"), fade), 3.2f * sc))
            }
            SubtitleStyle.RETRO_BOX -> {
                val shadowR = RectF(bgRect.left + 6f * sc, bgRect.top + 6f * sc, bgRect.right + 6f * sc, bgRect.bottom + 6f * sc)
                canvas.drawRoundRect(shadowR, 8f * sc, 8f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FF5E57"), 0.95f * fade)))
                canvas.drawRoundRect(bgRect, 8f * sc, 8f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#2B2D7A"), 0.96f * fade)))
                canvas.drawRoundRect(bgRect, 8f * sc, 8f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#FFE066"), fade), 3.5f * sc))
            }
            SubtitleStyle.PASTEL_CUTE -> {
                canvas.drawRoundRect(bgRect, 26f * sc, 26f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#FFD6F5"), 0.96f * fade)))
                canvas.drawRoundRect(bgRect, 26f * sc, 26f * sc, ToonMath.makeStroke(ToonMath.withAlpha(Color.WHITE, fade), 3.5f * sc))
            }
            SubtitleStyle.NEWS_BAR -> {
                canvas.drawRoundRect(bgRect, 6f * sc, 6f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#121922"), 0.92f * fade)))
                val accent = RectF(bgRect.left, bgRect.top, bgRect.left + 10f * sc, bgRect.bottom)
                canvas.drawRoundRect(accent, 4f * sc, 4f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#EF233C"), fade)))
            }
            SubtitleStyle.PLAIN -> {
                canvas.drawRoundRect(bgRect, 12f * sc, 12f * sc, ToonMath.makeFill(ToonMath.withAlpha(Color.BLACK, 0.58f * fade)))
            }
        }
        canvas.save()
        canvas.translate((w - maxW) * 0.5f, boxTop)
        tp.alpha = (fade * 255).toInt()
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawFreeTexts(
        canvas: Canvas,
        w: Float,
        h: Float,
        items: List<FreeTextOverlay>,
        timeSec: Float,
        aspect: AspectRatio,
        selectedId: String?,
        showBox: Boolean
    ) {
        val sc = aspect.textScale * (w / 720f)
        val maxW = (w * 0.86f).toInt().coerceAtLeast(120)
        items.forEach { ft ->
            if (ft.text.isBlank() || timeSec !in ft.startSec..ft.endSec) return@forEach
            val tf = resolveFontKey(ft.fontKey)
            val tSize = (ft.sizePx * sc).coerceIn(14f, 120f)
            val tpStroke = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = tSize
                style = Paint.Style.STROKE
                strokeWidth = ft.outlineWidth * sc
                strokeJoin = Paint.Join.ROUND
                color = ft.outlineColor
            }
            val tpFill = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = tSize
                color = ft.color
                if (ft.shadow) setShadowLayer(6f * sc, 2f * sc, 3f * sc, Color.argb(180, 0, 0, 0))
            }
            val sl = StaticLayout.Builder.obtain(ft.text, 0, ft.text.length, tpStroke, maxW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            val fl = StaticLayout.Builder.obtain(ft.text, 0, ft.text.length, tpFill, maxW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            var maxLineW = 0f
            for (i in 0 until fl.lineCount) maxLineW = max(maxLineW, fl.getLineWidth(i))

            val cx = ft.x.coerceIn(0.05f, 0.95f) * w
            val cy = ft.y.coerceIn(0.05f, 0.95f) * h
            val drawLeft = cx - maxW * 0.5f
            val drawTop = cy - fl.height * 0.5f
            val padX = 18f * sc
            val padY = 10f * sc
            val rect = RectF(cx - maxLineW * 0.5f - padX, drawTop - padY, cx + maxLineW * 0.5f + padX, drawTop + fl.height + padY)

            if (ft.bgEnabled) {
                canvas.drawRoundRect(rect, 14f * sc, 14f * sc, ToonMath.makeFill(ft.bgColor))
            }
            canvas.save()
            canvas.translate(drawLeft, drawTop)
            if (ft.outlineWidth > 0.5f) sl.draw(canvas)
            fl.draw(canvas)
            canvas.restore()

            if (showBox && ft.id == selectedId) {
                val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                    color = Color.parseColor("#FFC83D")
                    pathEffect = DashPathEffect(floatArrayOf(10f, 7f), 0f)
                }
                canvas.drawRoundRect(rect, 14f * sc, 14f * sc, dash)
            }
        }
    }

    private fun drawWatermark(canvas: Canvas, w: Float, h: Float, wm: WatermarkState, aspect: AspectRatio) {
        val sc = aspect.textScale * (w / 720f)
        val padX = 24f * sc
        val padY = 26f * sc
        val badgeH = 54f * sc
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = openSansBold
            textSize = 18f * sc
            color = Color.WHITE
        }
        val userPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = openSansFont
            textSize = 14f * sc
            color = Color.parseColor("#D6F6E8")
        }
        val textW = max(namePaint.measureText(wm.accountName), userPaint.measureText(wm.username))
        val socialW = if (wm.showSocials) 84f * sc else 0f
        val logoW = if (wm.logoBitmap != null) 42f * sc else 32f * sc
        val totalW = logoW + 14f * sc + textW + socialW + 24f * sc

        val left = if (wm.position.isRight) w - totalW - padX else padX
        val top = if (wm.position.isTop) padY else h - badgeH - padY
        val rect = RectF(left, top, left + totalW, top + badgeH)

        canvas.drawRoundRect(rect, 99f, 99f, ToonMath.makeFill(ToonMath.withAlpha(Color.parseColor("#0B141A"), 0.78f)))
        canvas.drawRoundRect(rect, 99f, 99f, ToonMath.makeStroke(ToonMath.withAlpha(Color.parseColor("#25D366"), 0.55f), 2f * sc))

        val lx = left + 10f * sc + logoW * 0.5f
        val ly = top + badgeH * 0.5f
        val logo = wm.logoBitmap
        if (logo != null) {
            val lr = logoW * 0.44f
            canvas.save()
            canvas.clipPath(Path().apply { addCircle(lx, ly, lr, Path.Direction.CW) })
            canvas.drawBitmap(logo, null, RectF(lx - lr, ly - lr, lx + lr, ly + lr), bitmapPaint)
            canvas.restore()
        } else {
            ToonMath.circ(canvas, lx, ly, 15f * sc, Color.parseColor("#25D366"), ToonMath.INK, 2f * sc)
            val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = bebasFont
                textSize = 18f * sc
                color = ToonMath.INK
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("TS", lx, ly + 6f * sc, lp)
        }

        val tx = left + logoW + 18f * sc
        canvas.drawText(wm.accountName, tx, top + 24f * sc, namePaint)
        canvas.drawText(wm.username, tx, top + 42f * sc, userPaint)

        if (wm.showSocials) {
            val sx = left + logoW + 24f * sc + textW + 8f * sc
            val cr = 11.5f * sc
            val gap = 26f * sc
            drawSocialChip(canvas, sx, ly, cr, wm.ytIcon ?: defaultYtIcon, Color.parseColor("#FFFFFF"), "▶")
            drawSocialChip(canvas, sx + gap, ly, cr, wm.igIcon ?: defaultIgIcon, Color.parseColor("#E1306C"), "◎")
            drawSocialChip(canvas, sx + gap * 2f, ly, cr, wm.ttIcon ?: defaultTtIcon, Color.parseColor("#000000"), "♪")
        }
    }

    private fun drawSocialChip(canvas: Canvas, cx: Float, cy: Float, r: Float, bmp: Bitmap?, bg: Int, sym: String) {
        val dst = RectF(cx - r, cy - r, cx + r, cy + r)
        val corner = r * 0.56f
        if (bmp != null) {
            canvas.drawRoundRect(dst, corner, corner, ToonMath.makeFill(bg))
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(dst, corner, corner, Path.Direction.CW) })
            canvas.drawBitmap(bmp, null, dst, bitmapPaint)
            canvas.restore()
            canvas.drawRoundRect(dst, corner, corner, ToonMath.makeStroke(Color.argb(140, 255, 255, 255), 1.1f))
        } else {
            ToonMath.circ(canvas, cx, cy, r, bg, Color.WHITE, 1.2f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = r * 1.15f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(sym, cx, cy + r * 0.42f, tp)
        }
    }

    private fun drawVignette(canvas: Canvas, w: Float, h: Float) {
        ToonMath.drawVGradient(canvas, 0f, 0f, w, h * 0.14f, ToonMath.withAlpha(Color.BLACK, 0.22f), Color.TRANSPARENT)
        ToonMath.drawVGradient(canvas, 0f, h * 0.84f, w, h * 0.16f, Color.TRANSPARENT, ToonMath.withAlpha(Color.BLACK, 0.34f))
    }

    private fun sampleEnvelope(env: FloatArray?, timeSec: Float): Float {
        if (env == null || env.isEmpty()) return 0f
        val idx = (timeSec * 30f).toInt().coerceIn(0, env.lastIndex)
        return env[idx]
    }

    /** Cached thumbnail frame for a scene in the CapCut-style filmstrip timeline. */
    fun getSceneThumbnail(
        story: ParsedStory,
        sceneIndex: Int,
        aspect: AspectRatio,
        style: GlobalStyleState,
        overrides: StoryOverrides,
        sceneStates: Map<Int, SceneEditorState>,
        assets: Map<String, Bitmap>
    ): Bitmap {
        val scene = story.scenes.getOrNull(sceneIndex)
        val ed = sceneStates[sceneIndex]
        val tw = if (aspect.width >= aspect.height) 144 else 88
        val th = if (aspect.width >= aspect.height) 88 else 120
        val key = "sc_${story.title.hashCode()}_${sceneIndex}_${scene?.placeId}_${scene?.text?.hashCode()}_${scene?.heldItems?.hashCode()}_${ed?.hashCode()}_${overrides.hashCode()}_${style.subColor}_${aspect.id}"
        thumbCache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val sampleTime = if (scene != null) scene.startTime + scene.duration * 0.45f else 0f
        render(
            canvas = c,
            width = tw,
            height = th,
            story = story,
            timeSec = sampleTime,
            aspect = aspect,
            style = style.copy(showOpeningHook = false),
            watermark = WatermarkState(enabled = false),
            overrides = overrides,
            sceneStates = sceneStates,
            assets = assets,
            audioEnvelope = null,
            selectedLayerId = null,
            isPosterClean = true,
            showSelectionBox = false,
            lipSyncEnabled = false,
            selectedFreeTextId = null
        )
        if (thumbCache.size > 140) thumbCache.remove(thumbCache.keys.first())
        thumbCache[key] = bmp
        return bmp
    }

    /** Cached thumbnail for a place card in the Adegan tab. */
    fun getPlaceThumbnail(placeId: String, timeWeatherId: String = "siang", cropId: String = "padi"): Bitmap {
        val key = "place_${placeId}_${timeWeatherId}_$cropId"
        thumbCache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(240, 150, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val place = ToonCatalog.ALL_PLACES[placeId] ?: ToonCatalog.ALL_PLACES["sawah"]!!
        val tw = ToonCatalog.TIME_WEATHER[timeWeatherId] ?: ToonCatalog.TIME_WEATHER["siang"]!!
        val camLocal = ToonCamera(240f, 150f).apply {
            focal = 280f
            setPose(CamPose(0f, 1.3f, 0f, 9f, 0.1f, 0.2f))
        }
        val hy = 72f
        ToonWorld.drawSky(c, 240f, 150f, hy, tw, 1f)
        ToonWorld.drawHorizon(c, 240f, 150f, hy, place.horizon, tw, 1f)
        ToonWorld.drawGround(c, 240f, 150f, hy, place.ground, tw, camLocal, 1f, false)
        if (place.defaultHouse.isNotBlank()) {
            ToonWorld.drawHouse(c, place.defaultHouse, 120f, 96f, 0.22f)
        }
        place.backProps.take(3).forEachIndexed { i, pid ->
            ToonWorld.drawWorldProp(c, pid, 46f + i * 74f, 102f, 0.24f, 1f, i)
        }
        if (place.ground in setOf("sawah", "kebun", "teh")) {
            val crop = ToonCatalog.CROPS[cropId] ?: ToonCatalog.CROPS["padi"]!!
            for (i in 0..5) {
                ToonWorld.drawCrop(c, crop, "muda", 24f + i * 38f, 138f, 0.42f, 1f, i)
            }
        }
        if (thumbCache.size > 120) thumbCache.remove(thumbCache.keys.first())
        thumbCache[key] = bmp
        return bmp
    }

    /** Cached avatar thumbnail for a character in the Tokoh gallery & pickers. */
    fun getCharacterThumbnail(charId: String): Bitmap {
        val key = "char_$charId"
        thumbCache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#162828"))
        val isFish = ToonCatalog.FISH.containsKey(charId)
        val isWater = charId == "si_air"
        val isAnimal = ToonCatalog.ANIMALS.containsKey(charId)
        c.save()
        when {
            ToonGhosts.isGhost(charId) -> { c.translate(80f, 152f); c.scale(0.42f, 0.42f) }
            isFish -> { c.translate(80f, 146f); c.scale(0.82f, 0.82f) }
            isWater -> { c.translate(80f, 148f); c.scale(0.46f, 0.46f) }
            charId in setOf("hiu", "orca") -> { c.translate(80f, 128f); c.scale(0.48f, 0.48f) }
            charId == "gurita" -> { c.translate(80f, 136f); c.scale(0.76f, 0.76f) }
            isAnimal -> { c.translate(72f, 144f); c.scale(0.56f, 0.56f) }
            else -> { c.translate(80f, 150f); c.scale(0.46f, 0.46f) }
        }
        ToonCharacters.drawCharacter(c, charId, 0.4f, expression = "senang", enableVolumeBuffer = false)
        c.restore()
        if (thumbCache.size > 140) thumbCache.remove(thumbCache.keys.first())
        thumbCache[key] = bmp
        return bmp
    }

    /** Render a procedural overlay item (character / animal / fish / alas / prop) as a live animated sticker bitmap. */
    fun renderProceduralSticker(item: LayerCatalogItem, t: Float = 0.5f): Bitmap {
        val frameBucket = ((t * 12f).toInt() % 36 + 36) % 36
        val key = "stk_${item.assetId}_f$frameBucket"
        thumbCache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(260, 260, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.save()
        when (item.kind) {
            "h" -> {
                val isFish = ToonCatalog.FISH.containsKey(item.key)
                if (isFish) {
                    c.translate(130f, 224f)
                    c.scale(1.1f, 1.1f)
                } else if (item.key in setOf("hiu", "orca")) {
                    c.translate(130f, 200f)
                    c.scale(0.78f, 0.78f)
                } else {
                    c.translate(122f, 238f)
                    c.scale(0.78f, 0.78f)
                }
                ToonCharacters.drawCharacter(c, item.key, t, expression = "senang", enableVolumeBuffer = false)
            }
            "a" -> {
                val wide = item.key in setOf("mobil_putih", "mobil_biru", "pikap")
                c.translate(130f, if (wide) 190f else 236f)
                c.scale(0.76f, 0.76f)
                ToonPropsAndItems.drawAlas(c, item.key, t, 1f)
            }
            "b" -> {
                ToonWorld.drawWorldProp(c, item.key, 130f, 230f, 0.9f, t)
            }
            "t" -> {
                c.translate(130f, 130f)
                ToonPropsAndItems.drawItem(c, item.key, t, 3.6f)
            }
            else -> {
                ToonWorld.drawWorldProp(c, item.key, 130f, 230f, 0.9f, t)
            }
        }
        c.restore()
        if (thumbCache.size > 160) thumbCache.remove(thumbCache.keys.first())
        thumbCache[key] = bmp
        return bmp
    }
}
