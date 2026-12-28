package com.example.toon

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.graphics.PathParser
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object ToonCharacters {
    private val K = Color.parseColor("#24100f")
    private val K_PATH = Color.parseColor("#20140f")
    private val K_SHAPE = Color.parseColor("#1b1010")
    private val K_AIR = Color.parseColor("#0b3b66")

    private fun c(hex: String): Int = Color.parseColor(hex)

    private fun mixHexColor(color: Int, v: Float): Int {
        val r0 = Color.red(color)
        val g0 = Color.green(color)
        val b0 = Color.blue(color)
        fun ch(x: Int): Int {
            val out = if (v < 0f) x * (1f + v) else x + (255f - x) * v
            return out.toInt().coerceIn(0, 255)
        }
        return Color.rgb(ch(r0), ch(g0), ch(b0))
    }

    private fun withA(color: Int, alpha: Float): Int =
        Color.argb((alpha * 255f).toInt().coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private fun shaderPaint(shader: Shader) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.shader = shader
    }

    private fun strokePaint(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        this.color = color
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun circ(g: Canvas, x: Float, y: Float, r: Float, fill: Int? = null, stroke: Int? = null, lw: Float = 5f) {
        val rr = max(0f, r)
        if (fill != null) g.drawCircle(x, y, rr, fillPaint(fill))
        if (stroke != null) g.drawCircle(x, y, rr, strokePaint(stroke, lw))
    }

    private fun circShader(g: Canvas, x: Float, y: Float, r: Float, shader: Shader) {
        g.drawCircle(x, y, max(0f, r), shaderPaint(shader))
    }

    private fun oval(g: Canvas, x: Float, y: Float, rx: Float, ry: Float, fill: Int, rotRad: Float = 0f) {
        g.save()
        g.translate(x, y)
        if (rotRad != 0f) g.rotate(rotRad * 180f / PI.toFloat())
        g.drawOval(RectF(-rx, -ry, rx, ry), fillPaint(fill))
        g.restore()
    }

    private fun line(g: Canvas, pts: List<Pair<Float, Float>>, col: Int, w: Float) {
        if (pts.size < 2) return
        val p = Path()
        p.moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) p.lineTo(pts[i].first, pts[i].second)
        g.drawPath(p, strokePaint(col, w))
    }

    private fun shape(g: Canvas, pts: List<Pair<Float, Float>>, fill: Int, lw: Float = 6f, strokeColor: Int = K_SHAPE) {
        if (pts.size < 2) return
        val p = Path()
        p.moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) p.lineTo(pts[i].first, pts[i].second)
        p.close()
        g.drawPath(p, fillPaint(fill))
        if (lw > 0f) g.drawPath(p, strokePaint(strokeColor, lw))
    }

    private fun svgPath(d: String): Path = PathParser.createPathFromPathData(d) ?: Path()

    private fun drawSvgPath(g: Canvas, d: String, fill: Int, lw: Float = 3f): Path {
        val p = svgPath(d)
        g.drawPath(p, fillPaint(fill))
        if (lw != 0f) {
            g.drawPath(p, strokePaint(K_PATH, if (lw > 0f) lw else 3f))
        }
        return p
    }

    private fun drawSvgPathShader(g: Canvas, d: String, shader: Shader, lw: Float = 3f): Path {
        val p = svgPath(d)
        g.drawPath(p, shaderPaint(shader))
        if (lw != 0f) g.drawPath(p, strokePaint(K_PATH, lw))
        return p
    }

    private val pathCache = HashMap<String, Path>()
    private fun cachedSvg(d: String): Path = pathCache.getOrPut(d) { svgPath(d) }

    private fun createVolumePaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
    }

    /**
     * Exact 1-to-1 port of HTML `character()` + `body()` + `animal()` + `ikan()` + `air()`.
     * Anchored at ground feet (0, 0). `scale` corresponds to `p.s / 100`.
     */
    fun drawCharacter(
        canvas: Canvas,
        type: String,
        t: Float,
        action: String = "diam",
        expression: String = "datar",
        speaking: Boolean = false,
        loudness: Float = 0f,
        walking: Boolean = false,
        pose: String = "berdiri",
        facing: Float = 1f,
        heldItem: String? = null,
        useState: UseState? = null,
        onGroundWater: Boolean = false,
        signText: String = "",
        motionIntensity: Float = 1f,
        scale: Float = 1f,
        charX: Float = 0f,
        charZ: Float = 0f,
        localTime: Float = 0f,
        sceneDuration: Float = 3.5f,
        moveToX: Float? = null,
        onProp: String? = null,
        prevAction: String = "diam",
        isCloseOrDetail: Boolean = false,
        enableVolumeBuffer: Boolean = true,
        phaseSeed: Float = charX
    ) {
        val isAnimal = ToonCatalog.ANIMALS.containsKey(type)
        val isFish = ToonCatalog.FISH.containsKey(type)
        val isWater = type == "si_air"
        val isSmallHuman = !isAnimal && !isFish && !isWater && (
            ToonCatalog.PEOPLE[type]?.hair == "a" ||
                type.startsWith("anak") ||
                type.startsWith("murid") ||
                type == "bayi"
            )

        // Vehicle riding / pushing support
        if (useState != null && ToonCatalog.VEHICLES.containsKey(useState.item)) {
            val vKind = ToonCatalog.VEHICLES[useState.item]
            canvas.save()
            canvas.scale(scale, scale)
            when (vKind) {
                "mobil" -> {
                    ToonPropsAndItems.drawAlas(canvas, useState.item, t, 1f, signText)
                    canvas.save()
                    canvas.translate(if (useState.item == "pikap") 42f else -12f, -92f)
                    canvas.scale(0.45f * facing, 0.45f)
                    drawBodyWrapped(
                        canvas, type, t, localTime, sceneDuration, action, expression, speaking, loudness,
                        false, "duduk", heldItem, useState, onGroundWater, motionIntensity,
                        phaseSeed, charZ, null, null, prevAction, isCloseOrDetail
                    )
                    canvas.restore()
                    canvas.restore()
                    return
                }
                "motor" -> {
                    ToonPropsAndItems.drawAlas(canvas, useState.item, t, 1f, signText)
                    canvas.save()
                    canvas.translate(-12f, -54f)
                    canvas.scale(0.68f * facing, 0.68f)
                    drawBodyWrapped(
                        canvas, type, t, localTime, sceneDuration, action, expression, speaking, loudness,
                        false, "duduk", heldItem, useState, onGroundWater, motionIntensity,
                        phaseSeed, charZ, null, null, prevAction, isCloseOrDetail
                    )
                    canvas.restore()
                    canvas.restore()
                    return
                }
                "gerobak" -> {
                    val pushOffset = if (useState.mode == "dorong") -116f else -42f
                    if (useState.mode == "jualan") {
                        canvas.save()
                        canvas.translate(pushOffset, -16f)
                        canvas.scale(0.82f * facing, 0.82f)
                        drawBodyWrapped(
                            canvas, type, t, localTime, sceneDuration, action, expression, speaking, loudness,
                            false, "berdiri", heldItem, useState, onGroundWater, motionIntensity,
                            phaseSeed, charZ, null, null, prevAction, isCloseOrDetail
                        )
                        canvas.restore()
                        ToonPropsAndItems.drawAlas(canvas, useState.item, t, 1f, signText)
                    } else {
                        canvas.save()
                        canvas.translate(pushOffset, 0f)
                        canvas.scale(0.82f * facing, 0.82f)
                        drawBodyWrapped(
                            canvas, type, t, localTime, sceneDuration, "dorong", expression, speaking, loudness,
                            walking, "berdiri", heldItem, useState, onGroundWater, motionIntensity,
                            phaseSeed, charZ, moveToX, null, prevAction, isCloseOrDetail
                        )
                        canvas.restore()
                        canvas.save()
                        canvas.translate(22f, 0f)
                        ToonPropsAndItems.drawAlas(canvas, useState.item, t, 1f, signText)
                        canvas.restore()
                    }
                    canvas.restore()
                    return
                }
            }
            canvas.restore()
        }

        // Smooth feathered ground & contact shadows (skip fish, water sprite, aquatic animals, and thumbnails)
        val isGhost = ToonGhosts.isGhost(type)
        val isAquaticAnimal = type in setOf("hiu", "orca", "gurita")
        val pS = scale * 100f
        if (enableVolumeBuffer && isGhost) {
            ToonGhosts.drawGhostShadow(canvas, type, t, scale, phaseSeed)
        } else if (enableVolumeBuffer && !isFish && !isWater && !isAquaticAnimal && pose != "tidur") {
            val um = ToonCatalog.ANIMALS[type]?.size ?: 1f
            val footMul = when {
                type == "bayi" -> 0.6f
                isSmallHuman -> 0.8f
                else -> 1f
            }
            val sRx = max(6f, 0.44f * um * footMul * pS)
            val sRy = max(2f, 0.095f * um * footMul * pS)
            val shadowGrad = RadialGradient(
                0f, 0f, sRx,
                intArrayOf(
                    Color.argb(if (onProp != null) 45 else 82, 0, 18, 22),
                    Color.argb(if (onProp != null) 22 else 40, 0, 18, 22),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.save()
            canvas.scale(1f, sRy / sRx)
            canvas.drawCircle(0f, 0f, sRx, shaderPaint(shadowGrad))
            canvas.restore()

            // Crisp soft foot contact shadows only when standing still on ground
            if (!isAnimal && pose == "berdiri" && onProp == null && !walking && action != "kabur" && action != "jalan") {
                val fx = 0.20f * pS * footMul
                val frx = max(2f, 0.095f * pS * footMul)
                val fry = max(1f, 0.028f * pS * footMul)
                for (d in intArrayOf(-1, 1)) {
                    oval(canvas, d * fx, -1f * scale, frx, fry, Color.argb(72, 0, 16, 20))
                }
            }
        }

        if (enableVolumeBuffer && !isGhost && pS > 12f) {
            // Use an isolated saveLayer per character instead of a shared Bitmap.
            // Hardware-accelerated Canvas defers drawBitmap() until after onDraw(),
            // so reusing one Bitmap caused all characters in a frame to clone the last drawn one.
            val layerBounds = RectF(-320f, -360f, 320f, 60f)
            canvas.save()
            canvas.scale(scale, scale)
            val layerCount = canvas.saveLayer(layerBounds, null)
            canvas.save()
            if (facing < 0f && !isFish) canvas.scale(-1f, 1f)
            drawBodyWrapped(
                canvas, type, t, localTime, sceneDuration, action, expression, speaking, loudness,
                walking, pose, heldItem, useState, onGroundWater, motionIntensity,
                phaseSeed, charZ, moveToX, onProp, prevAction, isCloseOrDetail
            )
            canvas.restore()
            // Soft clean SRC_ATOP volume shading (warm highlight left, subtle cool shadow right)
            val vp = createVolumePaint()
            vp.shader = LinearGradient(
                -56f, 0f, 56f, 0f,
                intArrayOf(
                    Color.argb(24, 255, 240, 210),
                    Color.argb(0, 255, 240, 210),
                    Color.argb(12, 40, 25, 35),
                    Color.argb(38, 35, 20, 30)
                ),
                floatArrayOf(0f, 0.46f, 0.62f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(layerBounds, vp)
            canvas.restoreToCount(layerCount)
            canvas.restore()
        } else {
            canvas.save()
            canvas.scale(scale, scale)
            if (facing < 0f && !isFish) canvas.scale(-1f, 1f)
            drawBodyWrapped(
                canvas, type, t, localTime, sceneDuration, action, expression, speaking, loudness,
                walking, pose, heldItem, useState, onGroundWater, motionIntensity,
                phaseSeed, charZ, moveToX, onProp, prevAction, isCloseOrDetail
            )
            canvas.restore()
        }

        // Exact small floating thought/question bubble only for thinking/confused (keeps HTML clean look)
        if (!isFish && !isWater && (expression == "bingung" || expression == "berpikir")) {
            val by = (if (isSmallHuman) -220f else -270f) * scale + sin(t * 4f) * 4f * scale
            val sym = if (expression == "bingung") "?" else "..."
            circ(canvas, 56f * scale, by, 18f * scale, Color.WHITE, K, 2.5f * scale)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = K
                textSize = (if (sym.length > 1) 14f else 22f) * scale
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(sym, 56f * scale, by + 7f * scale, tp)
        }
    }

    /** Exact HTML squash/stretch wrapper around body() (lines 2969-2980). */
    private fun drawBodyWrapped(
        g: Canvas,
        type: String,
        t: Float,
        lt: Float,
        dur: Float,
        act: String,
        ex: String,
        speaking: Boolean,
        loudness: Float,
        walking: Boolean,
        pose: String,
        heldItem: String?,
        useState: UseState?,
        onGroundWater: Boolean,
        motionInt: Float,
        charX: Float,
        charZ: Float,
        moveToX: Float?,
        onProp: String?,
        prevAction: String,
        isCloseOrDetail: Boolean
    ) {
        // Use stable phaseSeed only (never live charZ) so movement never accelerates walk frequency
        val f = charX * 2.3f
        val jalan = act == "kabur" || act == "jalan" || (walking && lt < dur - 0.1f)
        val bicara = act == "bicara" || act == "tunjuk" || speaking
        val diam = pose != "berdiri" || onProp != null

        var y = sin(t * 2.2f + f) * 2.2f * motionInt
        var r = (sin(t * 1.6f + f) * 0.022f + sin(t * 2.7f + f * 1.3f) * 0.008f) * motionInt
        var q = sin(t * 2.4f + f) * 0.02f * motionInt
        var skew = sin(t * 1.15f + f) * 0.014f * motionInt

        if (bicara) {
            val w = sin(t * 6.5f + f)
            q += w * 0.026f * motionInt
            r += sin(t * 3.4f + f) * 0.042f * motionInt
            y -= abs(w) * 6f * motionInt
        }
        when (ex) {
            "senang", "ketawa" -> {
                val speed = if (ex == "ketawa") 7.8f else 6.0f
                val h = abs(sin(t * speed + f))
                y -= h * (if (diam) 6f else 17f) * motionInt
                q += (h - 0.45f) * 0.085f * motionInt
                r += sin(t * speed * 0.5f + f) * 0.04f * motionInt
            }
            "kaget" -> {
                val kk = kotlin.math.exp(-lt * 3.5f) * sin(lt * 19f)
                y -= abs(kk) * 46f * motionInt
                q += kk * 0.2f * motionInt
            }
            "takut" -> {
                r += sin(t * 16f + f) * 0.022f * motionInt
                y += 4f + abs(sin(t * 13f)) * 2f * motionInt
                q -= 0.04f
            }
            "marah" -> {
                r += sin(t * 14f + f) * 0.02f * motionInt
                skew += 0.035f
                y -= abs(sin(t * 8f)) * 3.5f * motionInt
            }
            "sedih" -> {
                q -= 0.038f
                r *= 0.4f
                skew += 0.045f
                y += 4f + sin(t * 1.6f + f) * 2f
            }
            "bingung" -> {
                r += 0.05f + sin(t * 2.1f + f) * 0.025f * motionInt
            }
            "berpikir" -> {
                r -= 0.025f + sin(t * 1.4f + f) * 0.015f * motionInt
            }
            "tidur" -> {
                val sl = sin(t * 1.3f + f)
                q = sl * 0.032f
                r *= 0.2f
            }
        }
        if (act == "lompat") {
            val jp = abs(sin(t * 7.2f + f))
            y -= jp * 48f * motionInt
            q += (jp - 0.45f) * 0.12f * motionInt
        }
        if (jalan) {
            val pace = if (act == "kabur") 10.5f else 6.4f
            val l = abs(sin(t * pace + f))
            y -= l * (if (act == "kabur") 16f else 11f) * motionInt
            q += (l - 0.5f) * 0.075f * motionInt
            // Always lean forward in local space because facing < 0 already mirrors X
            r += (0.07f + sin(t * pace * 0.5f + f) * 0.025f) * motionInt
        }
        if (diam) {
            y *= 0.35f
            r *= 0.55f
        }

        g.save()
        g.translate(0f, y)
        g.rotate(r * 180f / PI.toFloat())
        g.skew(skew, 0f)
        g.scale(1f - q * 0.7f, 1f + q)

        when {
            ToonCatalog.FISH.containsKey(type) -> {
                val fScale = if (isCloseOrDetail) 0.9f else 1.35f
                g.save()
                g.scale(fScale, fScale)
                if (onGroundWater) {
                    // Exact puddle under fish on dry land (line 2963)
                    oval(g, 0f, -6f, 125f, 34f, c("#c89a60"))
                    oval(g, 0f, -8f, 112f, 27f, c("#1a90c0"))
                    for (k in 0..1) {
                        val ff = (t * 0.5f + k / 2f) % 1f
                        g.drawOval(
                            RectF(-(30f + ff * 75f), -8f - (7f + ff * 18f), 30f + ff * 75f, -8f + (7f + ff * 18f)),
                            strokePaint(withA(Color.WHITE, 1f - ff), 3f)
                        )
                    }
                }
                drawFish(g, type, ToonCatalog.FISH[type]!!, t, charX, act, ex, walking)
                g.restore()
            }
            type == "si_air" -> {
                g.save()
                g.scale(1.2f, 1.2f)
                drawWaterSprite(g, t, charX, act, ex, speaking, loudness)
                g.restore()
            }
            ToonGhosts.isGhost(type) -> {
                ToonGhosts.drawGhost(g, type, t, lt, act, ex, speaking, loudness, jalan, heldItem, charX, motionInt)
            }
            ToonCatalog.ANIMALS.containsKey(type) -> {
                drawAnimal(g, type, ToonCatalog.ANIMALS[type]!!, t, charX, act, ex, jalan)
            }
            else -> {
                val spec = ToonCatalog.PEOPLE[type] ?: ToonCatalog.PEOPLE["warga"]!!
                drawHumanBody(
                    g, type, spec, t, lt, dur, act, ex, speaking, loudness,
                    walking, pose, heldItem, useState, motionInt, charX, charZ, onProp, prevAction
                )
            }
        }
        g.restore()
    }

    /** Exact 1-to-1 port of HTML `body()` lines 2144-2252. */
    private fun drawHumanBody(
        g: Canvas,
        jenis: String,
        spec: PersonSpec,
        t: Float,
        lt: Float,
        dur: Float,
        act: String,
        ex: String,
        speaking: Boolean,
        loudness: Float,
        walking: Boolean,
        pose: String,
        heldItem: String?,
        useState: UseState?,
        GI: Float,
        charX: Float,
        charZ: Float,
        onProp: String?,
        prevAction: String
    ) {
        val col = spec.color
        val pola = spec.pattern
        val topi = spec.hat
        val rambut = spec.hair
        val acc = spec.acc
        val rok = pola == "r" || pola == "h"
        val kecil = rambut == "a" || jenis.startsWith("anak") || jenis.startsWith("murid") || jenis == "bayi"
        val moving = act == "kabur" || act == "jalan" || (walking && lt < dur - 0.1f)
        val talk = act == "bicara" || act == "tunjuk" || ex == "ketawa" || speaking
        val sw = if (moving) sin(t * (if (act == "kabur") 10.5f else 6.4f)) * (if (act == "kabur") 24f else 16f) else 0f
        val bob = sin(t * 2.4f + charX) * 2f + (if (act == "senang") -abs(sin(t * 5.2f)) * 12f else 0f)

        g.save()
        val kecilScale = if (kecil) (if (jenis == "bayi") 0.6f else 0.8f) else 1f
        if (kecil) g.scale(kecilScale, kecilScale)

        val P = if (!moving) pose else "berdiri"
        val turun = when (P) {
            "duduk" -> 28f
            "jongkok" -> 34f
            else -> 0f
        }
        // Seat height lift is already applied in ToonRenderer before calling drawCharacter.
        if (P == "tidur") {
            g.translate(120f, -50f)
            g.rotate(-90f)
            g.scale(0.85f, 0.85f)
        }

        // Articulated bent-knee legs for smooth non-stiff walking/running
        if (turun > 0f) {
            val h = -62f + turun
            for (d in intArrayOf(-1, 1)) {
                line(g, listOf(d * 13f to h, d * 38f to (h - if (P == "jongkok") 16f else 0f), d * 32f to -4f), K, 6.5f)
                line(g, listOf(d * 32f to -4f, d * 45f to -4f), K, 8f)
            }
        } else {
            val pace = if (act == "kabur") 10.5f else 6.4f
            for (d in intArrayOf(-1, 1)) {
                val phase = t * pace + charX + (if (d > 0) 0f else PI.toFloat())
                val stride = if (moving) sin(phase) * (if (act == "kabur") 26f else 17f) else 0f
                val lift = if (moving) max(0f, cos(phase)) * (if (act == "kabur") 12f else 7f) else 0f
                val fx = d * 15f + stride
                val fy = -4f - lift
                val hipX = d * 12f
                val hipY = -62f + bob
                val kneeX = (hipX + fx) * 0.5f + (if (moving) (if (stride >= 0f) 7f else 3f) else d * 2f)
                val kneeY = (hipY + fy) * 0.5f - lift * 0.25f
                line(g, listOf(hipX to hipY, kneeX to kneeY, fx to fy), K, 6.5f)
                line(g, listOf(fx to fy, (fx + d * 12f) to (fy + (if (lift > 2f) 2f else 0f))), K, 8f)
            }
        }

        // Torso pivot
        g.translate(0f, bob - 18f + turun)
        val napas = sin(t * 2.4f + charX * 3f) * 0.014f
        val bodyRotRad = when {
            moving -> sin(t * (if (act == "kabur") 10.5f else 6.4f) + charX) * 0.028f
            talk -> sin(t * 3.1f + charX) * 0.022f
            else -> sin(t * 1.1f + charX) * 0.008f
        }
        g.rotate(bodyRotRad * 180f / PI.toFloat())
        g.scale(1f - napas * 0.6f, 1f + napas)

        // Maling sack behind back (line 2161)
        if (acc == "maling" || "maling" in acc) {
            drawSvgPath(g, "M-20 -96 C-92 -120 -100 -30 -52 -34 C-18 -38 -8 -76 -20 -96 Z", c("#b8925a"), 4.5f)
            line(g, listOf(-38f to -100f, -20f to -94f), c("#5a3418"), 7f)
        }

        // Exact HTML Torso / Skirt path (line 2162)
        val torsoD = if (rok) {
            "M-22 -106 Q0 -114 22 -106 L40 -34 Q0 -24 -40 -34 Z"
        } else {
            "M-25 -106 Q0 -115 25 -106 C38 -88 38 -56 32 -42 Q0 -32 -32 -42 C-38 -56 -38 -88 -25 -106 Z"
        }
        val kain = drawSvgPath(g, torsoD, col, 5f)
        g.save()
        g.clipPath(kain)
        if (pola == "g") {
            var y = -96f
            while (y < -30f) {
                line(g, listOf(-44f to y, 44f to y), Color.argb(204, 255, 255, 255), 5f)
                y += 14f
            }
        }
        if (pola == "b") {
            for (i in 0 until 20) {
                circ(g, (i % 5 - 2) * 15f + (i % 2) * 5f, -100f + (i / 5) * 19f, 2.8f, Color.argb(221, 255, 255, 255))
            }
        }
        if (pola == "k") {
            var x = -36f
            while (x <= 36f) {
                line(g, listOf(x to -116f, x to -24f), Color.argb(102, 255, 255, 255), 3f)
                x += 18f
            }
            var y = -96f
            while (y < -30f) {
                line(g, listOf(-44f to y, 44f to y), Color.argb(102, 255, 255, 255), 3f)
                y += 18f
            }
        }
        g.restore()

        // Re-draw crisp outer stroke over clipped pattern
        g.drawPath(kain, strokePaint(K_PATH, 5f))

        // Clothing overlays (lines 2168-2173)
        if (pola == "o") {
            drawSvgPath(g, "M-21 -88 L21 -88 L24 -66 L34 -58 Q36 -48 32 -42 Q0 -32 -32 -42 Q-36 -48 -34 -58 L-24 -66 Z", c("#11915a"), 4f)
            line(g, listOf(-21f to -88f, -17f to -108f), c("#11915a"), 6f)
            line(g, listOf(21f to -88f, 17f to -108f), c("#11915a"), 6f)
        }
        if (pola == "c") {
            drawSvgPath(g, "M-21 -84 L21 -84 L27 -40 Q0 -33 -27 -40 Z", c("#fff6e6"), 4f)
            line(g, listOf(-21f to -84f, -13f to -108f), c("#fff6e6"), 4f)
            line(g, listOf(21f to -84f, 13f to -108f), c("#fff6e6"), 4f)
        }
        if (pola == "j") {
            drawSvgPath(g, "M-14 -108 L14 -108 L0 -68 Z", Color.WHITE, 3f)
            drawSvgPath(g, "M-4 -102 h8 l3 24 l-7 8 l-7 -8 Z", c("#a81c2c"), 2f)
        }
        if (pola == "s") {
            drawSvgPath(g, "M-5 -104 h10 l3 30 l-8 9 l-8 -9 Z", c("#c8202c"), 2.5f)
            line(g, listOf(-32f to -48f, 32f to -48f), c("#1c2e5a"), 9f)
        }
        if (pola == "p" || pola == "h") {
            line(g, listOf(0f to -106f, 0f to -44f), Color.argb(85, 0, 0, 0), 2.5f)
            for (i in 0..2) circ(g, 0f, -92f + i * 14f, 2.6f, Color.WHITE)
        }
        if ("tas" in acc) {
            line(g, listOf(-22f to -106f, 24f to -52f), c("#5a3418"), 7f)
            drawSvgPath(g, "M16 -62 h26 v26 h-26 Z", c("#8a5a2e"), 4f)
        }

        // Fluid expressive arm solver with counter-phase walk swing & emotion poses
        fun lengan(aName: String): Pair<Pair<Float, Float>, Pair<Float, Float>> {
            val walkArm = if (moving) sin(t * (if (act == "kabur") 10.5f else 6.4f) + charX) * (if (act == "kabur") 22f else 14f) else 0f
            var l = (-54f - walkArm * 0.85f) to (-42f + sin(t * 2.2f + charX) * 3.5f * GI - abs(walkArm) * 0.35f)
            var r = (54f - walkArm * 0.85f) to (-42f + sin(t * 2.2f + charX + 1.3f) * 3.5f - abs(walkArm) * 0.35f)
            val w = sin(t * 5.2f) * GI * ToonMath.clamp(sin(t * 1.4f + charX) * 2f + 0.65f, 0f, 1f)
            when (aName) {
                "tunjuk" -> r = (88f + w * 4f) to (-102f + w * 4f)
                "bicara" -> {
                    l = (-58f - w * 5f) to (-56f + w * 6f)
                    r = (68f + w * 6f) to (-86f + w * 13f)
                }
                "senang" -> {
                    l = -74f to (-138f + w * 10f)
                    r = 74f to (-138f - w * 10f)
                }
                "kabur" -> {
                    val runW = sin(t * 10.5f + charX) * 16f
                    l = (-66f - runW) to (-96f - abs(runW) * 0.4f)
                    r = (66f - runW) to (-96f - abs(runW) * 0.4f)
                }
                "tuang" -> {
                    l = 30f to -66f
                    r = 64f to -78f
                }
                "cangkul" -> {
                    val k = (sin(t * 4f) + 1f) * 0.5f
                    l = 24f to ToonMath.lerp(-104f, -52f, k)
                    r = 54f to ToonMath.lerp(-122f, -46f, k)
                }
                "semprot" -> r = 72f to (-74f + w * 2f)
                "goreng" -> {
                    l = -38f to -68f
                    r = (50f + w * 8f) to (-84f + w * 6f)
                }
                "bisik" -> l = -40f to -128f
                "tarik" -> {
                    val k = sin(t * 4f)
                    l = (40f + k * 10f) to (-74f - k * 12f)
                    r = (68f + k * 10f) to (-62f - k * 12f)
                }
            }
            // Subtle emotion-based arm language when idle/talking
            if (aName == "diam" && !moving && heldItem == null && useState == null) {
                when (ex) {
                    "takut" -> {
                        val jit = sin(t * 26f) * 2.5f
                        l = (-34f + jit) to -118f
                        r = (34f - jit) to -118f
                    }
                    "kaget" -> {
                        l = -72f to -108f
                        r = 72f to -108f
                    }
                    "senang", "ketawa" -> {
                        val b = abs(sin(t * 6f + charX)) * 10f
                        l = -62f to (-72f - b)
                        r = 62f to (-72f - b)
                    }
                    "marah" -> {
                        l = -58f to -68f
                        r = 58f to -68f
                    }
                    "berpikir" -> {
                        l = -38f to -54f
                        r = 22f to -124f
                    }
                    "bingung" -> {
                        l = -62f to -66f
                        r = 64f to (-102f + sin(t * 3f) * 4f)
                    }
                    "sedih" -> {
                        l = -42f to -34f
                        r = 42f to -34f
                    }
                }
            }
            if ("pelit" in acc && (aName == "diam" || aName == "bicara")) {
                l = -14f to -62f
                if (aName == "diam") r = 18f to -62f
            }
            if ("julid" in acc && aName == "bicara") l = -34f to -118f
            val pk = useState
            if (pk != null && (pk.mode == "dorong" || pk.mode == "naik")) {
                l = 60f to -86f
                r = 84f to -88f
            } else if (heldItem != null && (aName == "diam" || aName == "bicara")) {
                r = (62f + if (aName == "bicara") w * 3f else 0f) to -88f
            }
            if (heldItem != null && pk == null) {
                val dua = heldItem in ToonCatalog.LARGE_ITEMS
                val pegL = if (dua) -34f to -70f else l
                val pegR = if (dua) 34f to -70f else 62f to -88f
                if (aName == "ambil") {
                    val t1 = (dur * 0.3f).coerceIn(0.4f, 1.2f)
                    if (lt < t1) {
                        val k = ToonMath.ease(min(1f, lt / t1))
                        r = ToonMath.lerp(54f, 76f, k) to ToonMath.lerp(-42f, -40f, k)
                    } else {
                        val k = ToonMath.ease(min(1f, (lt - t1) / 0.5f))
                        l = ToonMath.lerp(l.first, pegL.first, k) to ToonMath.lerp(l.second, pegL.second, k)
                        r = ToonMath.lerp(76f, pegR.first, k) to ToonMath.lerp(-40f, pegR.second, k)
                    }
                } else if (dua && (aName == "diam" || aName == "bicara")) {
                    l = pegL
                    r = pegR
                }
            }
            return l to r
        }

        var (lArm, rArm) = lengan(act)
        if (prevAction != act && lt < 0.5f) {
            val (pl, pr) = lengan(prevAction)
            val k = ToonMath.ease(lt / 0.5f)
            lArm = ToonMath.lerp(pl.first, lArm.first, k) to ToonMath.lerp(pl.second, lArm.second, k)
            rArm = ToonMath.lerp(pr.first, rArm.first, k) to ToonMath.lerp(pr.second, rArm.second, k)
        }

        // Draw stick arms + round hands
        for ((d, h) in listOf(-1 to lArm, 1 to rArm)) {
            val sh = (d * 28f) to -92f
            val mid = ((sh.first + h.first) * 0.5f + d * 9f) to ((sh.second + h.second) * 0.5f + 5f)
            line(g, listOf(sh, mid, h), K, 6.5f)
            circ(g, h.first, h.second, 6.5f, K)
        }

        // Held item
        if (heldItem != null && useState?.mode != "naik") {
            val dua = heldItem in ToonCatalog.LARGE_ITEMS && act in setOf("diam", "bicara", "ambil")
            val t1 = (dur * 0.3f).coerceIn(0.4f, 1.2f)
            if (act == "ambil" && lt < t1) {
                g.save(); g.translate(84f, -42f); ToonPropsAndItems.drawItem(g, heldItem, t, 1.2f); g.restore()
            } else if (!(act == "cangkul" && heldItem == "cangkul")) {
                val ix = if (dua) (lArm.first + rArm.first) * 0.5f else rArm.first
                val iy = rArm.second
                g.save(); g.translate(ix, iy); ToonPropsAndItems.drawItem(g, heldItem, t, 1.2f); g.restore()
            }
        }

        // Special action props (lines 2198-2203)
        if (act == "goreng") {
            line(g, listOf(rArm, (rArm.first + 30f) to (rArm.second + 26f)), K, 5f)
            oval(g, rArm.first + 38f, rArm.second + 30f, 15f, 6f, c("#8a909a"))
        }
        if (act == "tarik") {
            val rp = strokePaint(c("#e8e2c8"), 2f).apply { alpha = 216 }
            for (i in 0..6) g.drawLine(rArm.first, rArm.second, 75f + i * 17f, 18f, rp)
            val rp2 = strokePaint(c("#e8e2c8"), 1.5f).apply { alpha = 216 }
            for (i in 1..5) {
                val k = i / 6f
                g.drawLine(
                    ToonMath.lerp(rArm.first, 75f, k), ToonMath.lerp(rArm.second, 18f, k),
                    ToonMath.lerp(rArm.first, 177f, k), ToonMath.lerp(rArm.second, 18f, k), rp2
                )
            }
        }
        if (act == "tuang") {
            g.save()
            g.translate(62f, -82f)
            g.rotate(1f * 180f / PI.toFloat())
            drawBucket(g, 0f, 10f, 1.1f)
            g.restore()
            drawCurahan(g, t)
        }
        if (act == "cangkul") {
            val dx = rArm.first - lArm.first
            val dy = rArm.second - lArm.second
            val n = max(1f, hypot(dx, dy))
            val ex0 = lArm.first + dx / n * 100f
            val ey0 = lArm.second + dy / n * 100f
            line(g, listOf(lArm, ex0 to ey0), K, 10f)
            line(g, listOf(lArm, ex0 to ey0), c("#d0601c"), 5f)
            drawSvgPath(g, "M${ex0 - 3} $ey0 l24 4 l-8 30 l-20 -6 Z", c("#7d8794"), 4f)
        }
        if (act == "semprot") {
            drawSvgPath(g, "M-28 -98 h52 v54 h-52 Z", c("#f2b01e"), 4f)
            circ(g, -2f, -66f, 10f, c("#fff6d8"), K, 3f)
            line(g, listOf(rArm, 145f to -62f), c("#555555"), 5f)
            for (i in 0 until 28) {
                val u = (t * 2f + i / 28f) % 1f
                circ(g, 145f + u * 75f, -62f + (ToonMath.rnd(i) - 0.5f) * u * 70f, 4f + u * 9f, withA(c("#eafff2"), 1f - u))
            }
        }
        if ("pelit" in acc) {
            val bx = if (act == "diam" || act == "bicara") 2f else lArm.first
            val by = if (act == "diam" || act == "bicara") -58f else lArm.second + 8f
            drawSvgPath(g, "M${bx - 10} ${by - 16} L${bx + 10} ${by - 16} C${bx + 34} ${by + 22} ${bx - 34} ${by + 22} ${bx - 10} ${by - 16} Z", c("#e8b830"), 4f)
            line(g, listOf((bx - 12f) to (by - 16f), (bx + 12f) to (by - 16f)), c("#5a3418"), 5f)
            val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = K
                textSize = 17f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            g.drawText("Rp", bx, by + 6f, rp)
        }

        // === KEPALA (expressive tilt, lag & nod) ===
        val headBob = (if (talk) sin(t * 6.5f + charX) * 2.8f else 0f) +
            (if (ex == "sedih") 6f else if (ex == "takut") sin(t * 26f) * 1.6f else 0f)
        g.translate(0f, -160f + headBob)
        val headRotRad = sin(t * 1.8f + charZ - 0.5f) * 0.045f +
            (if (talk) sin(t * 4.5f) * 0.045f else 0f) +
            (if (act == "cangkul") 0.12f else 0f) +
            when (ex) {
                "bingung" -> 0.16f + sin(t * 2.1f) * 0.03f
                "berpikir" -> -0.09f + sin(t * 1.6f) * 0.02f
                "sedih" -> 0.1f
                "marah" -> sin(t * 20f) * 0.025f
                "takut" -> sin(t * 26f) * 0.03f
                "ketawa" -> sin(t * 9f) * 0.04f
                else -> 0f
            }
        g.rotate(headRotRad * 180f / PI.toFloat())

        val HC = if (rambut == "u") c("#c8c8cc") else c("#2b1614")
        val wanita = rambut == "w" || rambut == "k"
        if (rambut == "w" && topi != "kerudung") {
            drawSvgPath(g, "M-60 -20 C-66 -82 66 -82 60 -20 L66 36 Q46 46 40 24 L-40 24 Q-46 46 -66 36 Z", HC, 4f)
        }
        if (rambut == "k") {
            for (d in intArrayOf(-1, 1)) circ(g, d * 62f, 4f, 18f, HC, K, 4f)
        }
        if (topi == "kerudung") {
            drawSvgPath(
                g,
                "M-64 -10 C-70 -92 70 -92 64 -10 L74 58 Q0 82 -74 58 Z",
                if (jenis == "wanita_misterius") c("#1a0c22") else c("#d8d0e8"),
                5f
            )
        }
        // Warm cream face contour
        drawSvgPath(g, "M-54 -14 C-54 -74 54 -74 54 -14 C66 34 44 54 0 54 C-44 54 -66 34 -54 -14 Z", c("#f8f1ea"), 5.5f)
        if (topi != "kerudung") {
            if (wanita) {
                drawSvgPath(g, "M-55 -10 C-58 -74 58 -74 55 -10 Q34 -42 4 -44 Q-12 -20 -55 -10 Z", HC, 3f)
            } else if (rambut != "b") {
                drawSvgPath(g, "M-54 -8 C-60 -72 56 -74 55 -16 Q30 -38 -4 -38 Q-32 -30 -42 6 Q-54 10 -54 -8 Z", HC, 3f)
                if (rambut == "a") {
                    var x = -30
                    while (x <= 30) {
                        drawSvgPath(g, "M${x - 9} -52 L${x + 3} -76 L${x + 11} -52 Z", HC, 2f)
                        x += 20
                    }
                }
            }
            if (!wanita) {
                // Iconic Studio Toon Sawah orange ear
                oval(g, -49f, 12f, 9f, 12f, c("#f0913c"))
                circ(g, -49f, 12f, 4f, null, K, 2.5f)
            }
        }
        if (acc == "topeng" || acc == "maling" || "topeng" in acc || "maling" in acc) {
            drawSvgPath(g, "M-54 -12 Q0 -24 54 -12 L52 18 Q0 8 -52 18 Z", c("#14141c"), 3f)
        }

        // Rich expressive eyes, blush cheeks & brows for all 10 emotions
        val blink = ((t + charX * 0.37f) % 3.4f) < 0.12f || ex == "tidur"
        val masked = "topeng" in acc || "maling" in acc
        val mata = if (masked) Color.WHITE else K
        // Soft rosy cheek blush on happy/laughing/thinking
        if (!masked && (ex == "senang" || ex == "ketawa")) {
            for (d in intArrayOf(-1, 1)) {
                oval(g, d * 28f, 20f, 10f, 6f, Color.argb(if (ex == "ketawa") 140 else 105, 255, 110, 130))
            }
        }
        // Subtle blue gloom tint forehead on takut
        if (!masked && ex == "takut") {
            g.drawOval(RectF(-44f, -44f, 44f, -6f), fillPaint(Color.argb(52, 85, 100, 180)))
        }
        for (d in intArrayOf(-1, 1)) {
            val x = d * 18f
            when {
                ex == "ketawa" || ex == "senang" -> {
                    g.drawArc(
                        RectF(x - 10f, 6f - 9f, x + 10f, 6f + 9f),
                        192f, 156f, false, strokePaint(mata, 5.2f)
                    )
                }
                blink -> {
                    val by = if (ex == "tidur") 4f else 2f
                    g.drawArc(
                        RectF(x - 9f, by - 4f, x + 9f, by + 5f),
                        10f, 160f, false, strokePaint(mata, 4.5f)
                    )
                }
                ex == "kaget" || ex == "takut" -> {
                    val jit = if (ex == "takut") sin(t * 28f + d) * 1.4f else 0f
                    oval(g, x, 2f, 12f, 12.5f, Color.WHITE)
                    circ(g, x, 2f, 11.5f, null, K, 3f)
                    circ(g, x + jit, 3f + jit * 0.6f, if (ex == "takut") 3.2f else 4.2f, K)
                    circ(g, x + 2.5f, -0.5f, 1.8f, Color.WHITE)
                }
                ex == "marah" -> {
                    oval(g, x, 2f, 11f, 8.2f, Color.WHITE)
                    circ(g, x, 2f, 9f, null, K, 3f)
                    circ(g, x, 3f, 4.2f, K)
                    circ(g, x + 2f, 1f, 1.4f, Color.WHITE)
                }
                ex == "berpikir" -> {
                    oval(g, x, 3f, 9f, 8.5f, Color.WHITE)
                    circ(g, x, 3f, 8.2f, null, K, 2.5f)
                    circ(g, x + 3f, -1f, 4.2f, K)
                }
                ex == "bingung" -> {
                    oval(g, x, 3f, 9f, if (d > 0) 9.5f else 6.8f, Color.WHITE)
                    circ(g, x + 1f, 3f, 4f, K)
                    circ(g, x + 3f, 1f, 1.5f, Color.WHITE)
                }
                ex == "datar" -> {
                    oval(g, x, 5f, 9f, 5.5f, Color.WHITE)
                    circ(g, x, 5f, 3.8f, K)
                    line(g, listOf((x - 10f) to 0f, (x + 10f) to 0f), K, 4.2f)
                }
                "julid" in acc -> {
                    oval(g, x, 3f, 11f, 8f, Color.WHITE)
                    circ(g, x + 6f, 3f, 4.5f, K)
                    line(g, listOf((x - 11f) to -3f, (x + 11f) to -3f), K, 4f)
                }
                else -> {
                    oval(g, x, 3f, 6f, 7.6f, mata)
                    if (!masked) circ(g, x + 1.8f, 0.2f, 2f, Color.WHITE)
                }
            }
            // Expressive eyebrows
            when (ex) {
                "bingung" -> {
                    if (d > 0) g.drawArc(RectF(x - 11f, -25f, x + 11f, -10f), 195f, 150f, false, strokePaint(K, 4.8f))
                    else line(g, listOf((x - 11f) to -12f, (x + 11f) to -14f), K, 4.8f)
                }
                "berpikir" -> {
                    if (d > 0) line(g, listOf((x - 11f) to -19f, (x + 11f) to -21f), K, 4.8f)
                    else line(g, listOf((x - 11f) to -13f, (x + 11f) to -14f), K, 4.8f)
                }
                "takut" -> line(g, listOf((x - d * 11f) to -15f, (x + d * 11f) to -23f), K, 4.6f)
                else -> {
                    val m = when (ex) {
                        "sedih" -> -9.5f
                        "marah" -> 9f
                        "kaget" -> -4f
                        "datar" -> 1.5f
                        else -> -1f
                    }
                    val up = if (ex == "kaget") 8f else if (ex == "senang" || ex == "ketawa") 3f else 0f
                    line(g, listOf((x - d * 11f) to (-13f - up + m * 0.6f), (x + d * 11f) to (-15f - up - m * 0.5f)), K, 5f)
                }
            }
            if ("kacamata" in acc) {
                circ(g, x, 3f, 14f, Color.argb(68, 207, 239, 255), K, 3.5f)
            }
        }
        if ("kacamata" in acc) line(g, listOf(-4f to 2f, 4f to 2f), K, 3f)
        if (ex == "sedih") {
            val u = (t * 0.85f) % 1f
            oval(g, -27f, 14f + u * 26f, 4.8f, 7.5f, c("#5cc8ff"))
            circ(g, -28.5f, 12f + u * 26f, 1.5f, Color.WHITE)
        }

        // Beard, mustache & lip-sync mouth
        val open = when {
            talk && loudness > 0.04f -> loudness * 11f
            talk -> abs(sin(t * 11f) * (0.65f + 0.35f * sin(t * 3.7f + 1f))) * 9f + 1.5f
            else -> 0f
        }
        if ("jenggot" in acc) {
            drawSvgPath(g, "M-34 26 Q0 46 34 26 Q28 74 0 80 Q-28 74 -34 26 Z", if (rambut == "u") c("#e4e4e8") else c("#2b1614"), 4f)
        }
        if ("kumis" in acc) {
            drawSvgPath(g, "M0 19 Q14 14 28 27 Q12 28 0 24 Q-12 28 -28 27 Q-14 14 0 19 Z", HC, 0f)
        }
        when {
            ex == "kaget" -> {
                oval(g, 0f, 35f, 8.8f, 11.8f, K)
                oval(g, 0f, 35f, 6.4f, 9.2f, c("#7d1820"))
            }
            ex == "takut" -> {
                val wp = Path().apply {
                    moveTo(-14f, 36f)
                    quadTo(-7f, 30f, 0f, 36f)
                    quadTo(7f, 42f, 14f, 36f)
                }
                g.drawPath(wp, strokePaint(K, 4f))
            }
            ex == "ketawa" -> {
                drawSvgPath(g, "M-19 28 Q0 31 19 28 Q15 ${44f + open * 0.7f} 0 ${46f + open * 0.7f} Q-15 ${44f + open * 0.7f} -19 28 Z", c("#8a1420"), 4f)
                oval(g, 0f, 41f + open * 0.35f, 9f, 4.5f, c("#ff7c8a"))
            }
            talk -> oval(g, 0f, 34f, 9.5f, 2.5f + open * 0.65f, c("#6a1018"))
            ex == "sedih" -> {
                val mp = Path().apply { moveTo(-13f, 40f); quadTo(0f, 26f, 13f, 40f) }
                g.drawPath(mp, strokePaint(K, 4.2f))
            }
            ex == "bingung" -> {
                val mp = Path().apply {
                    moveTo(-11f, 36f)
                    quadTo(-2f, 31f, 6f, 36f)
                    quadTo(12f, 39f, 15f, 33f)
                }
                g.drawPath(mp, strokePaint(K, 4f))
            }
            ex == "berpikir" -> {
                line(g, listOf(-6f to 35f, 10f to 33f), K, 4f)
            }
            ex == "tidur" -> {
                oval(g, 2f, 35f, 4.5f, 3.5f + sin(t * 2f) * 1.2f, c("#7a282c"))
            }
            else -> {
                val mp = Path().apply {
                    moveTo(-12f, if (ex == "marah") 39f else 33f)
                    quadTo(
                        2f,
                        when (ex) {
                            "senang" -> 46f
                            "marah" -> 27f
                            "datar" -> 33f
                            else -> 40f
                        },
                        14f,
                        if (ex == "marah") 37f else 29f
                    )
                }
                g.drawPath(mp, strokePaint(K, 4.2f))
            }
        }

        // Exact HTML hats (lines 2236-2249)
        fun T(d: String, fill: Int) = drawSvgPath(g, d, fill, 4.5f)
        when (topi) {
            "caping" -> {
                T("M-86 -30 L0 -92 L86 -30 Q0 -48 -86 -30 Z", c("#f6a81c"))
                for (i in -4..4) line(g, listOf(0f to -90f, (i * 17f) to -39f), c("#c9790c"), 1.8f)
            }
            "peci" -> T("M-48 -30 C-48 -88 48 -88 48 -30 Q0 -44 -48 -30 Z", c("#2a1230"))
            "topi" -> T("M-56 -34 C-54 -84 54 -84 56 -34 L82 -26 Q0 -52 -56 -34 Z", c("#d8332a"))
            "pet" -> T("M-56 -32 C-56 -84 50 -84 52 -38 L68 -30 Q0 -48 -56 -32 Z", c("#17805c"))
            "ikat" -> {
                T("M-55 -34 Q0 -56 55 -34 L53 -18 Q0 -40 -53 -18 Z", c("#c8321e"))
                T("M-52 -26 l-24 -6 l10 20 Z", c("#c8321e"))
            }
            "koki" -> {
                for (x in intArrayOf(-26, 0, 26)) circ(g, x.toFloat(), -88f, 23f, Color.WHITE, K, 4f)
                T("M-36 -84 h72 v40 Q0 -58 -36 -44 Z", Color.WHITE)
            }
            "helm" -> {
                T("M-62 -24 C-62 -92 62 -92 62 -24 Q0 -46 -62 -24 Z", if (jenis == "astronot") c("#e8eef4") else c("#f2b81c"))
                if (jenis == "astronot") circ(g, 0f, -4f, 74f, Color.argb(51, 174, 228, 255), c("#cfd8e0"), 8f)
            }
            "sulap" -> {
                T("M-36 -46 L-30 -112 L30 -112 L36 -46 Z", c("#1c1026"))
                oval(g, 0f, -46f, 66f, 10f, c("#1c1026"))
                line(g, listOf(-33f to -60f, 33f to -60f), c("#e8c020"), 9f)
            }
            "bajak" -> {
                T("M-78 -32 Q-40 -46 -34 -84 Q0 -66 34 -84 Q40 -46 78 -32 Q0 -54 -78 -32 Z", c("#1c1c22"))
                circ(g, 0f, -60f, 8f, Color.WHITE)
            }
            "koboi" -> {
                T("M-36 -46 Q-38 -96 0 -82 Q38 -96 36 -46 Z", c("#8a5a2e"))
                T("M-84 -40 Q0 -68 84 -40 Q0 -22 -84 -40 Z", c("#8a5a2e"))
            }
            "mahkota" -> T("M-40 -48 L-46 -92 L-20 -68 L0 -100 L20 -68 L46 -92 L40 -48 Q0 -62 -40 -48 Z", c("#f8cc22"))
            "detektif" -> {
                T("M-48 -40 C-46 -94 46 -94 48 -40 Q0 -56 -48 -40 Z", c("#7a5a34"))
                T("M-74 -32 Q0 -62 74 -32 Q0 -40 -74 -32 Z", c("#6a4a28"))
            }
            "pelaut" -> {
                T("M-46 -48 Q0 -100 46 -48 Z", Color.WHITE)
                T("M-50 -52 Q0 -66 50 -52 L48 -38 Q0 -52 -48 -38 Z", c("#1c2e5a"))
            }
            "helm_baja" -> {
                val hCol = when (jenis) {
                    "prajurit_musuh" -> c("#3f3a40")
                    "medis_perang" -> Color.WHITE
                    "ahli_bom" -> c("#5c4028")
                    else -> c("#4e6138")
                }
                T("M-64 -20 C-64 -92 64 -92 64 -20 L70 -16 Q0 -42 -70 -16 Z", hCol)
                line(g, listOf(-56f to -28f, 56f to -28f), c("#2a341e"), 4.5f)
                if (jenis == "medis_perang") {
                    line(g, listOf(0f to -64f, 0f to -40f), c("#dc2626"), 8f)
                    line(g, listOf(-12f to -52f, 12f to -52f), c("#dc2626"), 8f)
                }
            }
            "baret" -> {
                val bCol = if (jenis == "jenderal") c("#1f3a24") else c("#991b1b")
                T("M-56 -32 Q-64 -82 14 -88 Q74 -84 62 -36 Q0 -54 -56 -32 Z", bCol)
                circ(g, 20f, -56f, 6f, c("#facc15"), K, 2f)
            }
            "ikat_garuda" -> {
                T("M-56 -36 Q0 -56 56 -36 L54 -25 Q0 -45 -54 -25 Z", c("#dc2626"))
                T("M-54 -25 Q0 -45 54 -25 L53 -16 Q0 -36 -53 -16 Z", Color.WHITE)
                T("M-52 -28 l-24 -8 l10 18 Z", c("#dc2626"))
            }
            "helm_tempur" -> {
                T("M-62 -16 C-64 -90 64 -90 62 -16 Q0 -44 -62 -16 Z", c("#2b3648"))
                T("M-46 -22 Q0 -38 46 -22 L42 -2 Q0 -16 -42 -2 Z", Color.argb(185, 30, 58, 95))
            }
        }
        if (ex == "marah" || ex == "takut" || act == "cangkul") {
            oval(g, 62f, -6f + (t * 30f) % 14f, 5f, 9f, c("#8fdcff"))
        }
        if (ex == "tidur") {
            val zp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c("#d8ecff")
                textSize = 24f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val zStroke = Paint(zp).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = K
            }
            for (k in 0..1) {
                val u = (t * 0.65f + k * 0.5f + charX * 0.2f) % 1f
                val zx = 54f + u * 30f
                val zy = -34f - u * 44f
                zp.alpha = ((1f - u) * 255).toInt().coerceIn(0, 255)
                zStroke.alpha = zp.alpha
                g.drawText("Z", zx, zy, zStroke)
                g.drawText("Z", zx, zy, zp)
            }
        }

        g.restore()
    }

    /** Exact 1-to-1 port of HTML `animal()` lines 2117-2143. */
    private fun drawAnimal(
        g: Canvas,
        jenis: String,
        spec: AnimalSpec,
        t: Float,
        charX: Float,
        act: String,
        ex: String,
        walking: Boolean
    ) {
        if (jenis in ToonAnimalsAndBrackish.NEW_ANIMAL_IDS) {
            ToonAnimalsAndBrackish.drawNewAnimal(g, jenis, spec, t, charX, act, ex, walking)
            return
        }
        val col = spec.color
        val shp = spec.shape
        val legs = spec.legs
        val size = spec.size
        val pace = if (act == "kabur") 15f else 9.8f
        val moving = walking || act == "kabur"
        val sw = if (moving) sin(t * pace + charX) * 14f else 0f
        val walkLift = if (moving) -abs(sin(t * pace + charX)) * 8f else 0f
        val hop = when {
            act == "senang" || ex == "senang" || ex == "ketawa" -> -abs(sin(t * 7f + charX)) * 20f
            ex == "kaget" -> -abs(sin(t * 14f)) * 11f
            ex == "sedih" -> 5f + sin(t * 1.8f + charX) * 1.5f
            else -> sin(t * 2.8f + charX) * 2.5f
        } + walkLift
        val breath = sin(t * 2.4f + charX * 1.7f) * 0.025f
        val tilt = when (ex) {
            "marah" -> sin(t * 22f) * 2.2f
            "takut" -> sin(t * 28f) * 2f
            "bingung" -> 4.5f + sin(t * 2f) * 2f
            "sedih" -> -3f
            "senang", "ketawa" -> sin(t * 6f + charX) * 3.5f
            else -> sin(t * 1.7f + charX) * 1.8f
        }

        g.save()
        g.scale(size, size)
        g.scale(1f - breath * 0.6f, 1f + breath)
        g.rotate(tilt)
        val legXs = if (legs == 4) floatArrayOf(-44f, -20f, 18f, 42f) else floatArrayOf(-14f, 14f)
        legXs.forEachIndexed { i, x ->
            val dx = if (i % 2 == 1) sw else -sw
            val lift = if (moving) max(0f, abs(dx) - 4f) * 0.6f else 0f
            val footX = x + dx
            val footY = -3f - lift
            val midX = (x + footX) * 0.5f + (if (moving) 4f else 0f)
            val midY = (-60f + hop + footY) * 0.5f
            line(g, listOf(x to (-60f + hop), midX to midY, footX to footY), K, 7f)
            line(g, listOf(footX to footY, (footX + 11f) to footY), K, 7.5f)
        }
        g.translate(0f, hop)
        if (shp == "jengger") {
            // Fluffy colorful rooster tail feathers ("bulu ayam")
            val wag = sin(t * (if (moving || ex == "senang" || ex == "ketawa") 11f else 4.5f) + charX) * 7f
            val plumeCols = listOf(c("#0f766e"), c("#dc2626"), c("#f59e0b"), c("#16a34a"))
            for (fi in 0..3) {
                val ang = -155f + fi * 18f + wag * 0.7f
                g.save()
                g.translate(-52f, -86f)
                g.rotate(ang)
                oval(g, 28f, 0f, 34f, 10f, K)
                oval(g, 28f, 0f, 30f, 7.5f, plumeCols[fi % plumeCols.size])
                line(g, listOf(-2f to 0f, 52f to 0f), Color.argb(140, 255, 245, 200), 1.8f)
                g.restore()
            }
        } else if (shp != "paruh" && shp != "hantu") {
            val wag = sin(t * (if (ex == "senang" || ex == "ketawa") 11f else 5f) + charX) * (if (ex == "senang" || ex == "ketawa") 14f else 8f)
            line(g, listOf(-55f to -82f, -80f to (-100f + wag), -86f to (-122f + wag * 0.7f)), K, 8.5f)
        }
        oval(g, 0f, -74f, 66f, 38f, K)
        oval(g, 0f, -74f, 61f, 33f, col)
        // Soft top sheen highlight
        oval(g, -6f, -92f, 36f, 11f, Color.argb(58, 255, 252, 240))
        if (shp == "jengger") {
            // Layered scalloped wing feathers + tiny floating chicken feather puff when active
            val wingFlap = if (moving || act == "bicara" || act == "lompat" || ex == "kaget") sin(t * 16f + charX) * 14f else sin(t * 3f + charX) * 3f
            g.save()
            g.translate(-6f, -76f)
            g.rotate(-12f + wingFlap)
            oval(g, -4f, 6f, 36f, 20f, K)
            oval(g, -4f, 6f, 32f, 16f, c("#ea580c"))
            oval(g, -12f, 9f, 22f, 10f, c("#fbbf24"))
            oval(g, -18f, 10f, 12f, 6f, c("#fef3c7"))
            g.restore()
            // Drifting mini feathers around moving/excited chicken
            if (moving || act == "lompat" || ex == "kaget" || ex == "ketawa") {
                for (df in 0..1) {
                    val fp = (t * 0.9f + df * 0.5f + charX * 0.2f) % 1f
                    val fx = -34f - fp * 42f + sin(t * 8f + df) * 8f
                    val fy = -98f - fp * 46f + fp * fp * 36f
                    g.save()
                    g.translate(fx, fy)
                    g.rotate(sin(t * 9f + df) * 35f)
                    oval(g, 0f, 0f, 10f, 4f, if (df == 0) c("#f59e0b") else c("#fef3c7"))
                    g.restore()
                }
            }
        }
        if (shp == "sapi") {
            oval(g, -18f, -84f, 22f, 14f, c("#222222"))
            oval(g, 24f, -64f, 16f, 11f, c("#222222"))
        }
        if (jenis == "harimau") {
            var x = -30
            while (x <= 20) {
                line(g, listOf(x.toFloat() to -104f, (x + 6f) to -82f), K, 6f)
                x += 16
            }
        }
        g.translate(48f, -122f)
        // Subtle head tilt lag
        g.rotate(sin(t * 2.1f + charX) * 3f + (if (ex == "bingung") 9f else if (ex == "berpikir") -6f else 0f))
        if (shp == "runcing") {
            val tw = sin(t * 5f + charX) * 3f
            shape(g, listOf(-36f to -18f, (-32f + tw) to -64f, -6f to -34f), col, 5f)
            shape(g, listOf(36f to -18f, (32f - tw) to -64f, 6f to -34f), col, 5f)
        }
        if (shp == "panjang") {
            for (d in intArrayOf(-1, 1)) {
                val tw = sin(t * 4.5f + charX) * 0.06f
                oval(g, d * 16f, -58f, 12f, 36f, K, d * 0.15f + tw)
                oval(g, d * 16f, -58f, 8f, 31f, c("#f8b8c8"), d * 0.15f + tw)
            }
        }
        if (shp == "bulat" || shp == "belalai") {
            for (d in intArrayOf(-1, 1)) {
                val r = if (shp == "belalai") 30f else 16f
                circ(g, d * (if (shp == "belalai") 44f else 30f), if (shp == "belalai") -6f else -32f, r, col, K, 5f)
            }
        }
        if (shp == "tanduk" || shp == "sapi") {
            for (d in intArrayOf(-1, 1)) {
                val pts = listOf((d * 20f) to -34f, (d * 34f) to -52f, (d * 28f) to -66f)
                line(g, pts, K, 11f)
                line(g, pts, c("#e8dcc0"), 5f)
            }
        }
        circ(g, 0f, 0f, 42f, col, K, 5f)
        oval(g, -10f, -24f, 18f, 8f, Color.argb(54, 255, 252, 240))
        if (shp == "jatuh") {
            for (d in intArrayOf(-1, 1)) oval(g, d * 40f, 0f, 13f, 28f, c("#6a4426"), -d * 0.3f)
        }
        if (shp == "jengger") {
            for (x in intArrayOf(-12, 0, 12)) circ(g, x.toFloat(), -44f, 9f, c("#e8392b"), K, 3f)
            oval(g, 20f, 28f, 7f, 11f, c("#e8392b"))
        }
        if (shp == "hantu") {
            shape(g, listOf(-38f to -20f, -34f to -54f, -12f to -36f), col, 4f)
            shape(g, listOf(38f to -20f, 34f to -54f, 12f to -36f), col, 4f)
            circ(g, -15f, -6f, 17f, Color.WHITE, K, 3f)
            circ(g, 15f, -6f, 17f, Color.WHITE, K, 3f)
        }
        // Natural blink + rosy cheeks + all 10 expressions
        val blink = ((t + charX * 0.43f) % 3.6f) < 0.12f || ex == "tidur"
        if (ex == "senang" || ex == "ketawa") {
            for (d in intArrayOf(-1, 1)) oval(g, d * 24f, 10f, 8f, 4.8f, Color.argb(120, 255, 112, 132))
        }
        for (d in intArrayOf(-1, 1)) {
            val exX = d * 15f
            when {
                ex == "senang" || ex == "ketawa" -> g.drawArc(
                    RectF(exX - 8.5f, -4f - 8f, exX + 8.5f, -4f + 8f),
                    192f, 156f, false, strokePaint(K, 4.5f)
                )
                blink -> line(g, listOf((exX - 7.5f) to -6f, (exX + 7.5f) to -6f), K, 4f)
                ex == "kaget" || ex == "takut" -> {
                    val jit = if (ex == "takut") sin(t * 28f + d) * 1.2f else 0f
                    circ(g, exX, -6f, 9f, Color.WHITE, K, 2.8f)
                    circ(g, exX + jit, -6f + jit * 0.5f, if (ex == "takut") 3f else 4.2f, K)
                }
                ex == "marah" -> {
                    circ(g, exX, -6f, 7f, Color.WHITE, K, 2.4f)
                    circ(g, exX, -6f, 3.8f, K)
                }
                ex == "berpikir" -> {
                    circ(g, exX, -6f, 6.8f, Color.WHITE, K, 2.2f)
                    circ(g, exX + 2f, -8.5f, 3.6f, K)
                }
                else -> {
                    circ(g, exX, -6f, 5.2f, K)
                    circ(g, exX + 1.5f, -7.8f, 1.8f, Color.WHITE)
                }
            }
            when (ex) {
                "marah" -> line(g, listOf((d * 25f) to -24f, (d * 6f) to -15f), K, 5f)
                "sedih" -> {
                    line(g, listOf((d * 25f) to -14f, (d * 7f) to -23f), K, 4.5f)
                    if (d < 0) oval(g, -20f, 6f + ((t * 0.85f) % 1f) * 20f, 4f, 6.5f, c("#5cc8ff"))
                }
                "takut" -> line(g, listOf((d * 24f) to -16f, (d * 6f) to -23f), K, 4f)
                "bingung" -> {
                    if (d > 0) g.drawArc(RectF(exX - 8f, -26f, exX + 8f, -13f), 195f, 150f, false, strokePaint(K, 4f))
                    else line(g, listOf((exX - 7f) to -16f, (exX + 7f) to -15f), K, 4f)
                }
                "datar" -> line(g, listOf((exX - 7f) to -16f, (exX + 7f) to -16f), K, 4f)
            }
        }
        val o = if (act == "bicara" || ex == "ketawa") abs(sin(t * 11f)) * 8f else 0f
        when (shp) {
            "paruh", "jengger", "hantu" -> shape(g, listOf(-15f to 10f, 15f to 10f, 0f to (26f + o)), c("#f08a20"), 4f)
            "belalai" -> {
                val q = listOf(0f to 8f, 6f to 40f, 22f to (56f + sin(t * 4f) * 8f), 36f to 46f)
                line(g, q, K, 22f)
                line(g, q, col, 13f)
            }
            else -> {
                oval(g, 0f, 16f, 19f, 13f, c("#fbe4cc"))
                circ(g, 0f, 9f, 5f, K)
                oval(g, 0f, 23f, 7f, 2f + o * 0.6f, c("#6a1018"))
            }
        }
        if (ex == "takut" || ex == "marah") {
            oval(g, 40f, -18f + (t * 28f) % 14f, 4f, 8f, c("#8fdcff"))
        }
        if (ex == "tidur") {
            val zp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c("#d8ecff")
                textSize = 18f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val zStroke = Paint(zp).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
                color = K
            }
            for (k in 0..1) {
                val u = (t * 0.7f + k * 0.5f + charX * 0.2f) % 1f
                val zx = 34f + u * 22f
                val zy = -32f - u * 30f
                zp.alpha = ((1f - u) * 255).toInt().coerceIn(0, 255)
                zStroke.alpha = zp.alpha
                g.drawText("Z", zx, zy, zStroke)
                g.drawText("Z", zx, zy, zp)
            }
        }
        g.restore()
    }

    private val FORKED_FISH = setOf(
        "teri", "herring", "tuna", "kembung", "marlin", "makerel_biru",
        "barakuda", "tawes", "patin", "medaka", "koi", "ikan_mas", "botia", "haddock"
    )
    private val SCALE_FISH = setOf("koi", "nila", "mujair", "sepat", "haddock")

    /** Exact 1-to-1 port of HTML `ikan()` lines 2795-2872 (all 32 detailed fish!). */
    private fun drawFish(
        g: Canvas,
        n: String,
        fSpec: FishSpec,
        t: Float,
        charX: Float,
        act: String,
        ex: String,
        walking: Boolean
    ) {
        if (n in ToonAnimalsAndBrackish.BRACKISH_FISH_IDS) {
            ToonAnimalsAndBrackish.drawBrackishFish(g, n, fSpec, t, charX, act, ex, walking)
            return
        }
        val atas = fSpec.topColor
        val bawah = fSpec.bellyColor
        val sirip = fSpec.finColor
        val L = fSpec.length
        val H = fSpec.height * 1.08f
        val corak = fSpec.pattern
        fun has(v: String) = v in fSpec.trait
        val belut = has("belut")
        val f = if (act == "kabur" || walking) 13f else 4f
        val w = sin(t * f + charX * 2f)
        val tepi = mixHexColor(atas, -0.55f)

        g.save()
        g.translate(0f, -105f + sin(t * 2f + charX) * 6f)
        g.scale(if (charX > 0.3f) -0.74f else 0.74f, 0.74f)
        if (ex == "tidur") g.rotate(0.18f * 180f / PI.toFloat())

        fun fin(pangkal: Pair<Pair<Float, Float>, Pair<Float, Float>>, ujung: List<Pair<Float, Float>>, col: Int) {
            if (ujung.size < 2) return
            val p = Path()
            p.moveTo(pangkal.first.first, pangkal.first.second)
            p.quadTo(ujung[0].first, ujung[0].second, ujung[1].first, ujung[1].second)
            var idx = 2
            while (idx + 1 < ujung.size) {
                p.quadTo(ujung[idx].first, ujung[idx].second, ujung[idx + 1].first, ujung[idx + 1].second)
                idx += 2
            }
            p.lineTo(pangkal.second.first, pangkal.second.second)
            p.close()
            val grad = LinearGradient(
                pangkal.first.first, pangkal.first.second,
                ujung[1].first, ujung[1].second,
                intArrayOf(mixHexColor(col, -0.25f), col, withA(mixHexColor(col, 0.35f), 0.8f)),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
            g.drawPath(p, shaderPaint(grad))
            g.save()
            g.clipPath(p)
            val mx = (pangkal.first.first + pangkal.second.first) * 0.5f
            val my = (pangkal.first.second + pangkal.second.second) * 0.5f
            val rayP = strokePaint(withA(mixHexColor(col, -0.4f), 0.53f), 1.2f)
            for (i in 0..14) {
                val u = i / 14f * max(0, ujung.size - 2)
                val k = min(u.toInt(), max(0, ujung.size - 3))
                val v = u - k
                val ux = ToonMath.lerp(ujung[k].first, ujung[min(k + 1, ujung.lastIndex)].first, v)
                val uy = ToonMath.lerp(ujung[k].second, ujung[min(k + 1, ujung.lastIndex)].second, v)
                val px0 = ToonMath.lerp(pangkal.first.first, pangkal.second.first, i / 14f)
                val py0 = ToonMath.lerp(pangkal.first.second, pangkal.second.second, i / 14f)
                g.drawLine(px0, py0, ux + (ux - mx) * 0.3f, uy + (uy - my) * 0.3f, rayP)
            }
            g.restore()
            g.drawPath(p, strokePaint(mixHexColor(col, -0.45f), 1.6f))
        }

        val flat = n == "sebelah"
        val ph = when {
            belut -> 5f
            flat -> 11f
            else -> max(6f, H * 0.24f)
        }
        val px = -L * 0.82f
        fun gel(x: Float) = if (belut) sin(x * 0.045f - t * f) * 11f else 0f
        val hump = when (n) {
            "gurami", "ikan_mas" -> 0.05f
            "nila", "mujair", "koi" -> 0.2f
            "mas_koki" -> -0.1f
            "kakap_merah" -> 0.15f
            "lele" -> 0.55f
            "patin", "sapu_sapu" -> 0.3f
            else -> 0.1f
        }
        val lancip = when (n) {
            "barakuda", "marlin" -> 1f
            "arwana" -> 0.4f
            "teri", "herring" -> 0.6f
            "tuna" -> 0.8f
            "kembung", "makerel_biru" -> 0.7f
            else -> 0f
        }
        val nx = L * (1f + lancip * 0.06f)
        val ny = when {
            n == "arwana" -> -H * 0.4f
            lancip > 0f -> 0f
            else -> H * 0.12f
        }

        // Tail
        val e = w * 8f
        val E = L * (if (has("jumbai")) 0.8f else 0.38f)
        val th = if (has("jumbai")) H * 1.5f + 14f else H * (if (flat) 0.7f else 1.05f) + 4f
        if (!belut) {
            val bx = px + 8f
            val uj = if (n in FORKED_FISH) listOf(
                (px - E * 0.3f) to (-ph - th * 0.45f),
                (px - E) to (-th + e),
                (px - E * 0.45f) to (-th * 0.3f + e),
                (px - E * 0.42f) to e,
                (px - E * 0.45f) to (th * 0.3f + e),
                (px - E) to (th + e),
                (px - E * 0.3f) to (ph + th * 0.45f),
                bx to ph
            ) else listOf(
                (px - E * 0.45f) to (-ph - th * 0.55f),
                (px - E * 0.9f) to (-th * 0.75f + e),
                (px - E * 1.25f) to e,
                (px - E * 0.9f) to (th * 0.75f + e),
                (px - E * 0.45f) to (ph + th * 0.55f),
                bx to ph
            )
            fin((bx to -ph) to (bx to ph), uj, sirip)
        }

        // Dorsal, pelvic, anal fins
        if (!belut) {
            if (flat) {
                for (d in intArrayOf(-1, 1)) {
                    fin(
                        (-L * 0.7f to d * H * 0.45f) to (L * 0.45f to d * H * 0.55f),
                        listOf(-L * 0.6f to d * (H + 20f), -L * 0.1f to d * (H + 18f), L * 0.4f to d * (H + 16f), L * 0.55f to d * H * 0.6f),
                        sirip
                    )
                }
            } else {
                when {
                    n == "marlin" -> fin(
                        (-L * 0.25f to -H * 0.75f) to (L * 0.5f to -H * 0.7f),
                        listOf(-L * 0.1f to -H - 6f, L * 0.1f to -H - 14f, L * 0.3f to -H - 18f, L * 0.52f to -H - 58f, L * 0.6f to -H * 0.9f, L * 0.52f to -H * 0.7f),
                        sirip
                    )
                    has("duri") -> {
                        val u = mutableListOf<Pair<Float, Float>>()
                        for (i in 0..7) {
                            val x = -L * 0.45f + i * L * 0.11f
                            u.add(x to (-H * 0.9f))
                            u.add((x + L * 0.04f) to (-H - 20f + abs(i - 4) * 1.5f))
                        }
                        fin((-L * 0.55f to -H * 0.6f) to (L * 0.4f to -H * 0.7f), u, sirip)
                    }
                    has("layar") -> fin(
                        (-L * 0.4f to -H * 0.7f) to (L * 0.3f to -H * 0.8f),
                        listOf(-L * 0.5f to -H - 42f, -L * 0.12f to -H - 48f, L * 0.2f to -H - 30f, L * 0.3f to -H * 0.8f),
                        sirip
                    )
                    has("sirippanjang") -> fin(
                        (-L * 0.75f to -H * 0.4f) to (L * 0.1f to -H * 0.8f),
                        listOf(-L * 0.75f to -H - 20f, -L * 0.3f to -H - 18f, L * 0.05f to -H - 12f, L * 0.1f to -H * 0.8f),
                        sirip
                    )
                    else -> fin(
                        (-L * 0.25f to -H * 0.8f) to (L * 0.22f to -H * 0.85f),
                        listOf(-L * 0.25f to -H - 30f, -L * 0.1f to -H - 28f, L * 0.1f to -H - 10f, L * 0.22f to -H * 0.85f),
                        sirip
                    )
                }
                if (has("jumbai")) {
                    fin(
                        (-L * 0.55f to H * 0.5f) to (L * 0.2f to H * 0.7f),
                        listOf(-L * 0.95f to H + 40f, -L * 0.45f to H + 54f + e, L * 0.05f to H + 50f, L * 0.2f to H * 0.7f),
                        sirip
                    )
                } else {
                    val pj = has("sirippanjang")
                    fin(
                        (-L * 0.65f to H * 0.45f) to ((if (pj) L * 0.15f else -L * 0.22f) to H * 0.75f),
                        listOf(-L * 0.65f to H + 20f, -L * 0.45f to H + 18f, -L * 0.2f to H + 6f, (if (pj) L * 0.15f else -L * 0.22f) to H * 0.75f),
                        sirip
                    )
                    fin(
                        (L * 0.1f to H * 0.75f) to (L * 0.32f to H * 0.7f),
                        listOf(-L * 0.05f to H + 22f, L * 0.08f to H + 22f, L * 0.22f to H + 8f, L * 0.32f to H * 0.7f),
                        sirip
                    )
                }
            }
        }
        if (has("paruh")) {
            shape(g, listOf((nx - 14f) to -7f, (nx + 80f) to -1f, (nx - 14f) to 5f), mixHexColor(atas, -0.3f), 2f)
        }

        // Body contour
        val bodyP = Path()
        if (belut) {
            for (i in 0..30) {
                val x = -L + i / 15f * L
                val y = gel(x) - H * (i / 30f).pow(0.35f) * (if (i > 27) 0.9f else 1f)
                if (i == 0) bodyP.moveTo(x, y) else bodyP.lineTo(x, y)
            }
            bodyP.quadTo(L + 16f, gel(L), L, gel(L) + H * 0.6f)
            for (i in 30 downTo 0) {
                val x = -L + i / 15f * L
                bodyP.lineTo(x, gel(x) + H * (i / 30f).pow(0.35f))
            }
        } else {
            val hx0 = L * hump
            bodyP.moveTo(nx, ny)
            bodyP.cubicTo(L * 0.82f, ny - H * (if (lancip > 0f) 0.4f else 0.62f), hx0 + L * 0.4f, -H, hx0, -H)
            bodyP.cubicTo(hx0 - L * 0.4f, -H, px + L * 0.3f, -ph, px, -ph)
            bodyP.lineTo(px, ph)
            bodyP.cubicTo(px + L * 0.35f, ph, -L * 0.35f, H * 0.98f, L * 0.1f, H * 0.95f)
            bodyP.cubicTo(L * 0.55f, H * 0.9f, L * 0.88f, ny + H * (if (lancip > 0f) 0.3f else 0.5f), nx, ny)
        }
        bodyP.close()

        val bodyGrad = LinearGradient(
            0f, -H, 0f, H,
            intArrayOf(
                mixHexColor(atas, -0.45f), atas, mixHexColor(atas, 0.28f),
                bawah, mixHexColor(bawah, 0.3f), mixHexColor(bawah, -0.25f)
            ),
            floatArrayOf(0f, 0.2f, 0.45f, 0.62f, 0.86f, 1f),
            Shader.TileMode.CLAMP
        )
        g.drawPath(bodyP, shaderPaint(bodyGrad))

        g.save()
        g.clipPath(bodyP)
        if (corak == "koi") {
            val spots = listOf(
                floatArrayOf(0.62f, -0.75f, 0.2f, 0.5f) to c("#e2401a"),
                floatArrayOf(0.05f, -0.65f, 0.3f, 0.75f) to c("#e2401a"),
                floatArrayOf(-0.55f, -0.2f, 0.2f, 0.6f) to c("#e2401a"),
                floatArrayOf(0.18f, -0.95f, 0.12f, 0.3f) to c("#231d1c"),
                floatArrayOf(-0.3f, -0.4f, 0.09f, 0.28f) to c("#231d1c")
            )
            spots.forEach { (arr, col) ->
                for (i in 0..4) {
                    oval(
                        g,
                        arr[0] * L + (ToonMath.rnd((i + arr[0] * 9f).toInt()) - 0.5f) * arr[2] * L,
                        arr[1] * H + (ToonMath.rnd(i + 3) - 0.5f) * arr[3] * H,
                        arr[2] * L * 0.7f, arr[3] * H * 0.6f, col, ToonMath.rnd(i)
                    )
                }
            }
        }
        val sisik = corak == "sisik" || n in SCALE_FISH
        if (sisik) {
            val r = max(5f, H * 0.17f)
            val spDark = strokePaint(Color.argb(64, 0, 0, 0), 1.3f)
            val spLight = strokePaint(Color.argb(56, 255, 255, 255), 1.1f)
            var i = -kotlin.math.ceil(L / r).toInt()
            while (i * r < L * 0.45f) {
                for (j in -6..6) {
                    val x = i * r * 1.05f
                    val y = j * r * 0.9f + (if (i % 2 != 0) r * 0.45f else 0f)
                    if (abs(y) > H) continue
                    g.drawArc(RectF(x - r * 0.62f, y - r * 0.62f, x + r * 0.62f, y + r * 0.62f), 108.9f, 143.2f, false, spDark)
                    g.drawArc(RectF(x + 2f - r * 0.62f, y - r * 0.62f, x + 2f + r * 0.62f, y + r * 0.62f), 126f, 108.9f, false, spLight)
                }
                i++
            }
        }
        if (corak == "tegak") {
            val bc = withA(mixHexColor(atas, -0.6f), 0.3f)
            for (i in -4..2) {
                val x = i * L * 0.19f
                drawSvgPath(g, "M$x ${-H} q${L * 0.09f} $H ${-L * 0.03f} ${H * 1.5f} q${-L * 0.01f} ${-H} ${-L * 0.06f} ${-H * 1.5f} Z", bc, 0f)
            }
        }
        if (corak == "zigzag") {
            for (i in -8..5) {
                val x = i * L * 0.11f
                line(g, listOf(x to -H, (x + 8f) to (-H * 0.65f), (x - 2f) to (-H * 0.4f), (x + 6f) to (-H * 0.08f)), Color.argb(204, 6, 34, 60), 4f)
            }
        }
        if (corak == "bintik") {
            val dc = withA(mixHexColor(atas, -0.55f), 0.73f)
            for (i in 0 until 70) {
                val x = (ToonMath.rnd(i) - 0.62f) * L * 1.6f
                val y = (ToonMath.rnd(i + 9) - 0.62f) * H * 1.6f
                val r = 1.2f + ToonMath.rnd(i + 4) * 2.4f
                circ(g, x, y, r, dc)
                if (flat && i % 7 == 0) circ(g, x, y, 2f, c("#f08a30"))
            }
        }
        if (corak == "titik") {
            for (i in 0..7) oval(g, -L * 0.7f + i * L * 0.17f, H * 0.25f + (i % 2) * 4f, 4.5f, 3f, Color.argb(187, 28, 40, 48))
        }
        if (corak == "belang") {
            for (i in 0..9) {
                oval(g, -L * 0.8f + i * L * 0.16f, (if (i % 2 == 1) -0.15f else 0.15f) * H, L * 0.075f, H * 0.32f, Color.argb(191, 34, 22, 8), 0.6f)
            }
        }
        if (corak == "botia") {
            for (x in floatArrayOf(-0.66f, -0.14f, 0.52f)) {
                drawSvgPath(g, "M${x * L - 12f} ${-H} q28 $H 8 ${H * 2f} h-22 q14 ${-H} -10 ${-H * 2f} Z", c("#17100c"), 0f)
            }
        }
        if (corak == "garis") {
            line(g, listOf(px to 0f, 0f to -4f, L * 0.55f to -5f), Color.argb(221, 232, 246, 255), 7f)
            line(g, listOf(px to -8f, 0f to -13f, L * 0.55f to -13f), withA(mixHexColor(atas, -0.35f), 0.67f), 3f)
        }
        if (corak == "noda") circ(g, L * 0.3f, -H * 0.42f, 9f, Color.argb(153, 28, 20, 16))

        // Radial vignette + top specular sheen
        val vig = RadialGradient(
            L * 0.2f, -H * 0.3f, max(H * 0.2f, L * 1.15f),
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(85, 0, 0, 0)),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        g.drawRect(-L - 20f, -H - 20f, L + 40f, H + 20f, shaderPaint(vig))
        val sheen = LinearGradient(
            0f, -H * 0.8f, 0f, -H * 0.15f,
            intArrayOf(Color.TRANSPARENT, Color.argb(119, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        g.drawOval(RectF(L * 0.05f - L * 0.68f, -H * 0.45f - H * 0.26f, L * 0.05f + L * 0.68f, -H * 0.45f + H * 0.26f), shaderPaint(sheen))
        line(g, listOf((px + 4f) to gel(px), (-L * 0.2f) to (-H * 0.08f + gel(0f)), (L * 0.42f) to (-H * 0.14f + gel(L * 0.4f))), Color.argb(85, 255, 255, 255), 1.6f)
        g.restore()
        g.drawPath(bodyP, strokePaint(tepi, 2f))

        if (has("sirip2")) {
            for (i in 0..4) for (d in intArrayOf(-1, 1)) {
                val x = px + 6f + i * 11f
                val y = d * (ph + i * H * 0.07f)
                shape(g, listOf(x to y, (x + 2f) to (y + d * 10f), (x + 10f) to y), if (n == "tuna") c("#e8c030") else sirip, 1.2f)
            }
        }

        // Gill cover, eye, mouth, whiskers
        val gx = L * 0.45f
        val gy = gel(gx)
        g.drawPath(Path().apply { moveTo(gx + 4f, gy - H * 0.62f); quadTo(gx - H * 0.42f, gy, gx + 4f, gy + H * 0.62f) }, strokePaint(withA(tepi, 0.73f), 2.2f))
        g.drawPath(Path().apply { moveTo(gx + 8f, gy - H * 0.56f); quadTo(gx - H * 0.3f, gy, gx + 8f, gy + H * 0.56f) }, strokePaint(Color.argb(85, 255, 255, 255), 2f))

        val hx = L * 0.7f
        val hy = gel(hx) - H * (if (n == "arwana") 0.38f else 0.2f)
        val r = (H * 0.23f).coerceIn(5.5f, 11f)
        val my = gel(L) + ny + H * 0.04f
        val buka = if (act == "bicara" || act == "tunjuk" || ex == "ketawa") abs(sin(t * 9f)) * 8f else if (ex == "kaget") 8f else 0f
        if (ex == "tidur") {
            line(g, listOf((hx - r) to hy, hx to (hy + 3f), (hx + r) to hy), tepi, 3f)
        } else {
            val R = if (ex == "kaget") r * 1.25f else r
            circ(g, hx, hy, R + 2f, mixHexColor(atas, -0.3f))
            circShader(g, hx, hy, R, RadialGradient(hx - 2f, hy - 3f, max(1f, R), Color.WHITE, mixHexColor(bawah, -0.05f), Shader.TileMode.CLAMP))
            circ(g, hx + R * 0.18f, hy, R * 0.62f, c("#120c0a"))
            circ(g, hx + R * 0.38f, hy - R * 0.3f, R * 0.22f, Color.WHITE)
            circ(g, hx - R * 0.05f, hy + R * 0.28f, R * 0.09f, Color.WHITE)
            if (ex == "marah") line(g, listOf((hx - R - 4f) to (hy - R - 6f), (hx + R + 2f) to (hy - R + 1f)), tepi, 3.5f)
            if (ex == "sedih") {
                line(g, listOf((hx - R - 3f) to (hy - R + 1f), (hx + R + 2f) to (hy - R - 6f)), tepi, 3f)
                oval(g, hx - 2f, hy + R + 4f + ((t * 0.8f) % 1f) * 14f, 3f, 5f, c("#5cc8ff"))
            }
        }
        if (buka > 0.2f) {
            drawSvgPath(g, "M${nx + 2} ${my - buka * 0.7f} Q${nx - 12} ${my - 2} ${nx - 19} $my Q${nx - 10} ${my + 4} ${nx - 1} ${my + buka} Q${nx + 3} $my ${nx + 2} ${my - buka * 0.7f} Z", c("#8a2028"), 0f)
            line(g, listOf((nx + 1f) to (my - buka * 0.7f), (nx - 19f) to my, (nx - 1f) to (my + buka)), tepi, 2.2f)
        } else {
            val mp = Path().apply {
                moveTo(nx, my)
                quadTo(nx - 9f, my + (if (ex == "marah" || ex == "sedih") -2f else 4f), nx - 18f, my + (if (ex == "senang") -3f else if (ex == "marah" || ex == "sedih") 6f else 2f))
            }
            g.drawPath(mp, strokePaint(tepi, 2.2f))
        }
        if (has("kumis")) {
            for (d in 0..1) {
                val wp = Path().apply {
                    moveTo(nx - 8f - d * 5f, my + 3f)
                    quadTo(nx + 18f, my + 6f + w * 3f + d * 6f, nx + 8f - d * 14f, my + 22f + d * 12f)
                }
                g.drawPath(wp, strokePaint(if (d == 1) mixHexColor(atas, -0.3f) else mixHexColor(atas, 0.1f), 2.4f))
            }
        }
        // Pectoral fin
        val d0 = L * 0.3f
        val dy = H * 0.18f + gel(d0)
        fin(
            (d0 to (dy - 7f)) to (d0 to (dy + 8f)),
            listOf((d0 - L * 0.2f) to (dy - 6f + w * 4f), (d0 - L * 0.28f) to (dy + 12f + w * 9f), (d0 - L * 0.14f) to (dy + 22f + w * 6f), d0 to (dy + 8f)),
            mixHexColor(sirip, 0.12f)
        )
        g.restore()
    }

    /** Exact 1-to-1 port of HTML `air()` + expanding ripples/splashes (lines 2875-2888 & 2961-2962). */
    private fun drawWaterSprite(
        g: Canvas,
        t: Float,
        charX: Float,
        act: String,
        ex: String,
        speaking: Boolean,
        loudness: Float
    ) {
        // Expanding water ripples beneath
        for (k in 0..2) {
            val f = (t * 0.6f + k / 3f) % 1f
            val rx = 40f + f * 80f
            val ry = 9f + f * 16f
            g.drawOval(RectF(-rx, -2f - ry, rx, -2f + ry), strokePaint(withA(c("#5cc8ff"), 1f - f), 5f))
        }
        val b = sin(t * 3f + charX)
        val talk = act == "bicara" || ex == "ketawa" || speaking
        g.save()
        for (d in intArrayOf(-1, 1)) {
            line(g, listOf((d * 20f) to -40f, (d * 26f) to -4f, (d * 40f) to -4f), K_AIR, 8f)
            val up = act == "senang" || (act == "tunjuk" && d > 0)
            val hy = if (up) -150f + b * 8f else -70f + b * 5f
            line(g, listOf((d * 56f) to -98f, (d * 84f) to hy), K_AIR, 8f)
            circ(g, d * 84f, hy, 9f, c("#5cc8ff"), K_AIR, 3f)
        }
        g.translate(0f, -30f)
        g.scale(1f - b * 0.025f, 1f + b * 0.035f)
        val dropGrad = RadialGradient(
            -22f, -90f, 100f,
            intArrayOf(c("#e8fbff"), c("#5cc8ff"), c("#1478d0")),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        val dropPath = drawSvgPathShader(
            g,
            "M0 -215 C${20 + b * 6} -165 72 -120 70 -68 C68 -24 38 0 0 0 C-38 0 -68 -24 -70 -68 C-72 -120 -20 -165 0 -215 Z",
            dropGrad, 5f
        )
        g.drawPath(dropPath, strokePaint(K_AIR, 5f))
        oval(g, -34f, -96f, 10f, 24f, Color.argb(170, 255, 255, 255), 0.4f)
        for (d in intArrayOf(-1, 1)) {
            val x = d * 25f
            if (ex == "senang" || ex == "ketawa") {
                line(g, listOf((x - 11f) to -70f, x to -81f, (x + 11f) to -70f), K_AIR, 5f)
            } else {
                circ(g, x, -74f, if (ex == "kaget") 15f else 12f, Color.WHITE, K_AIR, 3f)
                circ(g, x, -73f, 6f, K_AIR)
            }
            if (ex == "marah") line(g, listOf((x - d * 14f) to -90f, (x + d * 13f) to -102f), K_AIR, 6f)
            if (ex == "sedih") {
                line(g, listOf((x - d * 14f) to -100f, (x + d * 13f) to -90f), K_AIR, 5f)
                oval(g, x, -52f + ((t * 0.8f + d * 0.2f) % 1f) * 26f, 4f, 7f, Color.WHITE)
            }
        }
        if (talk || ex == "kaget") {
            val openH = if (loudness > 0.04f) 4f + loudness * 12f else 4f + abs(sin(t * 10f)) * 10f
            oval(g, 0f, -40f, 13f, openH, K_AIR)
        } else {
            val sad = ex == "marah" || ex == "sedih"
            line(g, listOf(-15f to (if (sad) -34f else -44f), 0f to (if (sad) -45f else -33f), 15f to (if (sad) -34f else -44f)), K_AIR, 5f)
        }
        g.restore()
        // Splash droplets flying off sides
        for (k in 0..4) {
            val f = (t * 0.8f + k * 0.2f) % 1f
            val d = if (k % 2 == 1) 1f else -1f
            oval(g, d * (75f + f * 35f + k * 4f), -60f - sin(f * 3f) * 90f, 6f, 9f, withA(c("#8fdcff"), 1f - f))
        }
    }

    /** Exact HTML `bucket()` line 2112. */
    fun drawBucket(g: Canvas, x: Float, y: Float, k: Float) {
        g.save()
        g.translate(x, y)
        g.scale(k, k)
        oval(g, 0f, -32f, 24f, 8f, c("#06304a"))
        shape(g, listOf(-25f to -32f, 25f to -32f, 18f to 12f, -18f to 12f), c("#19a4e8"), 4f)
        g.drawArc(RectF(-23f, -55f, 23f, -9f), 180f, 180f, false, strokePaint(c("#111111"), 3f))
        for (i in 0..4) oval(g, -14f + i * 7f, -34f - (i % 2) * 4f, 8f, 4f, if (i % 2 == 1) c("#ff8800") else c("#eeeeee"), i.toFloat())
        g.restore()
    }

    /** Exact HTML `ikanMini()` lines 2982-2988. */
    fun drawMiniFish(g: Canvas, x: Float, y: Float, scale: Float, color: Int, t: Float, seed: Int, angleRad: Float = 0f) {
        g.save()
        g.translate(x, y + sin(t * 4f + seed) * 5f)
        g.rotate(angleRad * 180f / PI.toFloat())
        if (cos(angleRad) < 0f) g.scale(1f, -1f)
        g.scale(scale * 0.45f, scale * 0.45f)
        val e = sin(t * 14f + seed) * 10f
        drawSvgPath(g, "M-30 0 Q-52 ${-8 + e} -68 ${-24 + e} Q-56 $e -68 ${24 + e} Q-52 ${8 + e} -30 0 Z", color, 4f)
        drawSvgPath(g, "M-12 -19 Q4 -42 24 -21 Z", color, 3f)
        drawSvgPath(g, "M52 0 Q28 -27 -8 -20 Q-28 -12 -36 0 Q-28 12 -8 20 Q28 27 52 0 Z", color, 4f)
        drawSvgPath(g, "M-30 3 Q-4 20 30 13 Q4 25 -12 17 Z", Color.argb(153, 255, 255, 255), 0f)
        line(g, listOf(22f to -15f, 16f to 0f, 22f to 15f), Color.argb(85, 0, 0, 0), 3f)
        drawSvgPath(g, "M10 6 Q-2 26 -14 22 Q-6 10 10 6 Z", color, 2.5f)
        circ(g, 34f, -5f, 6f, Color.WHITE, c("#111111"), 2f)
        circ(g, 35f, -5f, 3f, c("#111111"))
        g.restore()
    }

    /** Exact HTML `curahan()` pouring water stream + mini jumping fish (lines 2989-2994). */
    private fun drawCurahan(g: Canvas, t: Float) {
        fun pt(u: Float) = (80f + u * 46f) to (-72f + u * u * 96f)
        for ((w, col, d) in listOf(Triple(24f, c("#1478d0"), 0f), Triple(16f, c("#4fc3f7"), 0f), Triple(5f, c("#e8fbff"), -4f))) {
            val a = (0..14).map { i ->
                val u = i / 14f
                val (x, y) = pt(u)
                (x + d + sin(t * 14f - u * 12f) * 3f * u) to y
            }
            line(g, a, col, w * (1f + 0.15f * sin(t * 9f)))
        }
        for (i in 0..13) {
            val u = (t * 1.8f + i / 14f) % 1f
            circ(g, 126f + (ToonMath.rnd(i) - 0.5f) * 90f * u, 24f - sin(u * 3.14f) * 34f * ToonMath.rnd(i + 2), 4.5f, withA(c("#8fdcff"), 1f - u), withA(c("#1478d0"), 1f - u), 1.5f)
        }
        for (k in 0..1) {
            val f = (t + k / 2f) % 1f
            val rx = 18f + f * 55f
            val ry = 5f + f * 13f
            g.drawOval(RectF(126f - rx, 26f - ry, 126f + rx, 26f + ry), strokePaint(withA(Color.rgb(150, 225, 255), 1f - f), 4f))
        }
        val cols = intArrayOf(c("#ff7a1a"), c("#e83c50"), c("#ffc21a"))
        for (i in 0..2) {
            val u = (t * 0.9f + i / 3f) % 1f
            val (x, y) = pt(u)
            drawMiniFish(g, x + 8f, y, 0.7f, cols[i], t, i, atan2(192f * u, 46f))
        }
    }

    fun drawSplash(g: Canvas, x: Float, y: Float, t: Float, scale: Float = 1f) {
        g.save()
        g.translate(x, y)
        g.scale(scale, scale)
        for (i in 0..7) {
            val phase = (t * 2.2f + i * 0.13f) % 1f
            val ang = -PI.toFloat() * 0.18f - (i / 7f) * PI.toFloat() * 0.64f
            val dist = 16f + phase * 64f
            circ(g, cos(ang) * dist, sin(ang) * dist + phase * phase * 48f, (1f - phase) * 8f + 2f, withA(c("#b8f2ff"), 1f - phase * 0.7f))
        }
        g.restore()
    }
}
