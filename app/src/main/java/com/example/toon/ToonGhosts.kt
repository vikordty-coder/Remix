package com.example.toon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom cartoon-style procedural renderer for Indonesian & classic ghosts ("Hantu & Mistis").
 * Supports all 10 Toon Sawah expressions, lip-sync, floating/hopping animations, and held items.
 */
object ToonGhosts {

    val GHOST_IDS: Set<String> = setOf(
        "pocong",
        "hantu_pocong_lucu",
        "kuntilanak",
        "tuyul",
        "genderuwo",
        "sundel_bolong",
        "hantu_putih",
        "wewe_gombel",
        "jalangkung"
    )

    private val INK = Color.parseColor("#18101c")
    private fun c(hex: String): Int = Color.parseColor(hex)

    fun isGhost(id: String): Boolean = id in GHOST_IDS

    private fun fill(col: Int, alpha: Int = 255) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = col
        this.alpha = alpha.coerceIn(0, 255)
        style = Paint.Style.FILL
    }

    private fun stroke(col: Int, sw: Float, alpha: Int = 255) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = col
        this.alpha = alpha.coerceIn(0, 255)
        style = Paint.Style.STROKE
        strokeWidth = sw
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun drawAura(g: Canvas, cx: Float, cy: Float, r: Float, colorHex: String, alpha: Int) {
        val grad = RadialGradient(
            cx, cy, r,
            intArrayOf(
                Color.argb(alpha, Color.red(c(colorHex)), Color.green(c(colorHex)), Color.blue(c(colorHex))),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        g.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad })
    }

    private fun drawWisps(g: Canvas, t: Float, seed: Float, baseY: Float, color: Int, count: Int = 4) {
        for (i in 0 until count) {
            val ph = (t * 0.9f + i / count.toFloat() + seed * 0.17f) % 1f
            val wx = sin(t * 2.2f + i * 1.9f + seed) * (28f + i * 6f)
            val wy = baseY - ph * 58f
            val r = (1f - ph) * 11f + 3f
            g.drawCircle(wx, wy, r, fill(color, ((1f - ph) * 120).toInt()))
        }
    }

    private fun drawGhostFace(
        g: Canvas,
        cx: Float,
        cy: Float,
        t: Float,
        seed: Float,
        ex: String,
        speaking: Boolean,
        loudness: Float,
        act: String,
        eyeColor: Int = Color.parseColor("#18101c"),
        eyeGlow: Boolean = false,
        cheekColor: Int = Color.argb(80, 140, 180, 255),
        wideScale: Float = 1f
    ) {
        val blink = ((t + seed * 0.53f) % 3.8f) < 0.13f || ex == "tidur"
        val talk = speaking || act == "bicara" || act == "tunjuk" || ex == "ketawa"

        // Rosy / spooky cheeks
        for (d in intArrayOf(-1, 1)) {
            val rx = cx + d * 21f * wideScale
            g.drawOval(RectF(rx - 7f, cy + 5f, rx + 7f, cy + 13f), fill(cheekColor, Color.alpha(cheekColor)))
        }

        // Eyes
        for (d in intArrayOf(-1, 1)) {
            val exX = cx + d * 13f * wideScale
            val exY = cy - 6f
            if (eyeGlow && !blink && ex != "senang" && ex != "ketawa") {
                g.drawCircle(exX, exY, 12f, fill(eyeColor, 85))
            }
            when {
                ex == "senang" || ex == "ketawa" -> {
                    g.drawArc(RectF(exX - 8f, exY - 6f, exX + 8f, exY + 8f), 190f, 160f, false, stroke(if (eyeGlow) eyeColor else INK, 4f))
                }
                blink -> {
                    g.drawLine(exX - 7f, exY, exX + 7f, exY, stroke(if (eyeGlow) eyeColor else INK, 3.8f))
                }
                ex == "kaget" || ex == "takut" -> {
                    val jit = if (ex == "takut") sin(t * 26f + d) * 1.4f else 0f
                    g.drawCircle(exX, exY, 9f, fill(Color.WHITE))
                    g.drawCircle(exX, exY, 9f, stroke(INK, 2.5f))
                    g.drawCircle(exX + jit, exY + jit * 0.5f, if (ex == "takut") 3f else 4f, fill(INK))
                }
                else -> {
                    val eyR = if (eyeGlow) 6.8f else 7.2f
                    if (eyeGlow) {
                        g.drawCircle(exX, exY, eyR, fill(eyeColor))
                        g.drawCircle(exX - 1.5f, exY - 2f, 2.2f, fill(Color.WHITE, 210))
                    } else {
                        g.drawCircle(exX, exY, eyR, fill(Color.WHITE))
                        g.drawCircle(exX, exY, eyR, stroke(INK, 2.3f))
                        val lookY = if (ex == "berpikir") -2.2f else 0f
                        val lookX = if (ex == "berpikir") 1.8f else 0f
                        g.drawCircle(exX + lookX, exY + lookY, 3.8f, fill(eyeColor))
                        g.drawCircle(exX + lookX - 1.3f, exY + lookY - 1.5f, 1.5f, fill(Color.WHITE))
                    }
                }
            }

            // Brows
            val bCol = if (eyeGlow) Color.argb(180, 20, 12, 24) else INK
            when (ex) {
                "marah" -> g.drawLine(exX - d * 9f, exY - 12f, exX + d * 9f, exY - 18f, stroke(bCol, 4.2f))
                "sedih" -> {
                    g.drawLine(exX - d * 9f, exY - 16f, exX + d * 9f, exY - 11f, stroke(bCol, 3.8f))
                    if (d < 0) {
                        val ty = cy + 6f + ((t * 0.9f) % 1f) * 20f
                        g.drawOval(RectF(exX - 3.5f, ty - 5f, exX + 3.5f, ty + 5f), fill(c("#7dd3fc"), 230))
                    }
                }
                "takut" -> g.drawLine(exX - d * 9f, exY - 17f, exX + d * 9f, exY - 12f, stroke(bCol, 3.5f))
                "bingung" -> {
                    if (d > 0) g.drawArc(RectF(exX - 7f, exY - 21f, exX + 7f, exY - 10f), 195f, 150f, false, stroke(bCol, 3.5f))
                    else g.drawLine(exX - 7f, exY - 14f, exX + 7f, exY - 13f, stroke(bCol, 3.5f))
                }
                "datar" -> g.drawLine(exX - 7f, exY - 14f, exX + 7f, exY - 14f, stroke(bCol, 3.5f))
            }
        }

        // Mouth
        val mY = cy + 12f
        val openAmp = when {
            loudness > 0.04f -> 5f + loudness * 13f
            talk -> 4.5f + abs(sin(t * 11f + seed)) * 7f
            else -> 0f
        }
        when {
            ex == "kaget" || ex == "takut" -> {
                g.drawOval(RectF(cx - 8f, mY - 7f, cx + 8f, mY + 9f), fill(c("#2a1228")))
                g.drawOval(RectF(cx - 8f, mY - 7f, cx + 8f, mY + 9f), stroke(INK, 2.4f))
            }
            openAmp > 1f -> {
                val mh = openAmp.coerceIn(4f, 13f)
                g.drawOval(RectF(cx - 9f, mY - mh * 0.45f, cx + 9f, mY + mh * 0.65f), fill(c("#3a122a")))
                g.drawOval(RectF(cx - 9f, mY - mh * 0.45f, cx + 9f, mY + mh * 0.65f), stroke(INK, 2.2f))
                if (ex == "ketawa") {
                    g.drawArc(RectF(cx - 6f, mY - mh * 0.1f, cx + 6f, mY + mh * 0.55f), 0f, 180f, true, fill(c("#ff6b81")))
                }
            }
            ex == "senang" -> {
                g.drawArc(RectF(cx - 10f, mY - 6f, cx + 10f, mY + 7f), 10f, 160f, false, stroke(INK, 3.4f))
            }
            ex == "marah" || ex == "sedih" -> {
                g.drawArc(RectF(cx - 9f, mY - 1f, cx + 9f, mY + 11f), 195f, 150f, false, stroke(INK, 3.4f))
            }
            else -> {
                // Cute spooky wavy mouth
                val mp = Path().apply {
                    moveTo(cx - 9f, mY + 1f)
                    quadTo(cx - 4.5f, mY - 3f, cx, mY + 1f)
                    quadTo(cx + 4.5f, mY + 5f, cx + 9f, mY + 1f)
                }
                g.drawPath(mp, stroke(INK, 3f))
            }
        }

        // Sleep Zzz
        if (ex == "tidur") {
            val zp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c("#dbeafe")
                textSize = 18f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val zs = Paint(zp).apply { style = Paint.Style.STROKE; strokeWidth = 3.5f; color = INK }
            for (k in 0..1) {
                val u = (t * 0.65f + k * 0.5f + seed * 0.2f) % 1f
                val zx = cx + 32f + u * 22f
                val zy = cy - 26f - u * 30f
                val a = ((1f - u) * 255).toInt().coerceIn(0, 255)
                zp.alpha = a; zs.alpha = a
                g.drawText("Z", zx, zy, zs)
                g.drawText("Z", zx, zy, zp)
            }
        }
    }

    /** Soft ground glow / eerie mist shadow instead of heavy solid human shadow. */
    fun drawGhostShadow(canvas: Canvas, type: String, t: Float, scale: Float, phaseSeed: Float) {
        val hover = when (type) {
            "pocong", "hantu_pocong_lucu" -> abs(sin(t * 5.2f + phaseSeed))
            else -> 0.5f + sin(t * 2.6f + phaseSeed) * 0.35f
        }
        val rx = (if (type == "genderuwo") 58f else if (type == "tuyul") 32f else 42f) * scale * (1f - hover * 0.18f)
        val ry = 10f * scale * (1f - hover * 0.15f)
        val col = when (type) {
            "tuyul" -> Color.argb((75 - hover * 22).toInt(), 94, 234, 212)
            "genderuwo" -> Color.argb((95 - hover * 20).toInt(), 20, 12, 24)
            "jalangkung" -> Color.argb((75 - hover * 18).toInt(), 120, 60, 20)
            else -> Color.argb((80 - hover * 24).toInt(), 125, 211, 252)
        }
        val grad = RadialGradient(0f, 0f, rx.coerceAtLeast(8f), intArrayOf(col, Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.save()
        canvas.scale(1f, (ry / rx).coerceAtLeast(0.1f))
        canvas.drawCircle(0f, 0f, rx.coerceAtLeast(8f), Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad })
        canvas.restore()
    }

    fun drawGhost(
        g: Canvas,
        type: String,
        t: Float,
        lt: Float,
        act: String,
        ex: String,
        speaking: Boolean,
        loudness: Float,
        walking: Boolean,
        heldItem: String?,
        phaseSeed: Float,
        motionInt: Float
    ) {
        val moving = walking || act == "jalan" || act == "kabur"
        val sway = sin(t * (if (moving) 5.2f else 2.2f) + phaseSeed) * (if (moving) 8f else 4f) * motionInt
        val hover = if (type == "pocong" || type == "hantu_pocong_lucu") {
            val pace = if (act == "kabur") 8.6f else if (moving) 6.2f else 4.4f
            -abs(sin(t * pace + phaseSeed)) * (if (act == "kabur") 56f else if (moving) 44f else 22f) * motionInt
        } else {
            -26f - sin(t * 2.7f + phaseSeed) * 14f * motionInt - (if (act == "melayang" || act == "lompat") abs(sin(t * 4.5f)) * 24f else 0f)
        }

        g.save()
        g.translate(0f, hover)
        if (act == "kabur") g.rotate(10f)
        else g.rotate(sway * 0.65f)

        when (type) {
            "pocong", "hantu_pocong_lucu" -> drawPocong(g, t, phaseSeed, act, ex, speaking, loudness, moving)
            "kuntilanak" -> drawKuntilanak(g, t, phaseSeed, act, ex, speaking, loudness)
            "tuyul" -> drawTuyul(g, t, phaseSeed, act, ex, speaking, loudness, moving)
            "genderuwo" -> drawGenderuwo(g, t, phaseSeed, act, ex, speaking, loudness, moving)
            "sundel_bolong" -> drawSundelBolong(g, t, phaseSeed, act, ex, speaking, loudness)
            "wewe_gombel" -> drawWeweGombel(g, t, phaseSeed, act, ex, speaking, loudness)
            "jalangkung" -> drawJalangkung(g, t, phaseSeed, act, ex, speaking, loudness)
            else -> drawHantuPutih(g, t, phaseSeed, act, ex, speaking, loudness)
        }

        // Optional held item floating neatly near the ghost's hand side
        if (!heldItem.isNullOrBlank() && ToonCatalog.ITEMS.containsKey(heldItem)) {
            g.save()
            val itemX = if (type == "genderuwo") 76f else if (type == "tuyul") 38f else 54f
            val itemY = if (type == "tuyul") -82f else -128f + sin(t * 4f + phaseSeed) * 5f
            g.translate(itemX, itemY)
            ToonPropsAndItems.drawItem(g, heldItem, t, 1.35f)
            g.restore()
        }

        g.restore()
    }

    private fun drawPocong(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float, moving: Boolean) {
        drawAura(g, 0f, -120f, 110f, "#bae6fd", 48)
        drawWisps(g, t, seed, -18f, c("#e0f2fe"), 4)

        val sq = if (moving) sin(t * 6.2f + seed) * 0.06f else 0f
        g.scale(1f + sq, 1f - sq)

        // Bottom tied knot
        val botKnot = Path().apply {
            moveTo(-18f, -16f)
            lineTo(-24f, 0f)
            lineTo(0f, -6f)
            lineTo(24f, 0f)
            lineTo(18f, -16f)
            close()
        }
        g.drawPath(botKnot, fill(c("#e2e8f0")))
        g.drawPath(botKnot, stroke(INK, 4.2f))

        // Main wrapped white shroud body
        val body = Path().apply {
            moveTo(-26f, -16f)
            cubicTo(-44f, -64f, -46f, -148f, -38f, -206f)
            cubicTo(-34f, -236f, 34f, -236f, 38f, -206f)
            cubicTo(46f, -148f, 44f, -64f, 26f, -16f)
            close()
        }
        val shroudGrad = LinearGradient(-42f, 0f, 42f, 0f, intArrayOf(c("#f8fafc"), c("#e2e8f0"), c("#cbd5e1")), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        g.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = shroudGrad })
        g.drawPath(body, stroke(INK, 4.8f))

        // Shroud tie straps (classic pocong bindings)
        listOf(-18f, -74f, -138f, -228f).forEach { ty ->
            val halfW = if (ty < -200f) 24f else if (ty > -30f) 24f else 41f
            g.drawLine(-halfW, ty, halfW, ty, stroke(c("#94a3b8"), 6f))
            g.drawLine(-halfW, ty, halfW, ty, stroke(INK, 2.2f))
        }
        // Subtle fold creases
        g.drawLine(-16f, -124f, 12f, -112f, stroke(c("#94a3b8"), 2.4f))
        g.drawLine(-14f, -54f, 18f, -44f, stroke(c("#94a3b8"), 2.4f))

        // Top knot (tali pocong)
        val topKnot = Path().apply {
            moveTo(-20f, -228f)
            cubicTo(-32f, -252f, -18f, -278f, -6f, -284f)
            quadTo(0f, -264f, 6f, -284f)
            cubicTo(18f, -278f, 32f, -252f, 20f, -228f)
            close()
        }
        g.drawPath(topKnot, fill(c("#f1f5f9")))
        g.drawPath(topKnot, stroke(INK, 4.4f))

        // Face opening
        g.drawOval(RectF(-30f, -214f, 30f, -152f), fill(c("#cfe3ea")))
        g.drawOval(RectF(-30f, -214f, 30f, -152f), stroke(INK, 3.6f))
        drawGhostFace(g, 0f, -182f, t, seed, ex, speaking, loudness, act, cheekColor = Color.argb(85, 100, 160, 220))
    }

    private fun drawKuntilanak(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float) {
        drawAura(g, 0f, -145f, 126f, "#e0f2fe", 55)
        drawWisps(g, t, seed, -20f, c("#f1f5f9"), 5)

        val wave = sin(t * 3.6f + seed) * 10f

        // Flowing long black back hair
        val backHair = Path().apply {
            moveTo(-36f, -210f)
            cubicTo(-64f, -156f, -72f + wave, -88f, -54f - wave * 0.5f, -34f)
            lineTo(-26f, -44f)
            lineTo(0f, -32f)
            lineTo(26f, -44f)
            lineTo(54f + wave * 0.5f, -34f)
            cubicTo(72f + wave, -88f, 64f, -156f, 36f, -210f)
            close()
        }
        g.drawPath(backHair, fill(c("#11131a")))
        g.drawPath(backHair, stroke(INK, 4.2f))

        // Translucent white floating gown with wavy scalloped hem
        val gown = Path().apply {
            moveTo(-26f, -158f)
            cubicTo(-46f, -110f, -60f, -46f, -52f + wave * 0.4f, -6f)
            quadTo(-32f, -24f + wave * 0.3f, -16f, -4f)
            quadTo(0f, -22f - wave * 0.3f, 16f, -4f)
            quadTo(32f, -24f + wave * 0.3f, 52f + wave * 0.4f, -6f)
            cubicTo(60f, -46f, 46f, -110f, 26f, -158f)
            close()
        }
        val gownGrad = LinearGradient(0f, -160f, 0f, 0f, intArrayOf(Color.argb(245, 248, 250, 252), Color.argb(215, 226, 232, 240), Color.argb(120, 186, 230, 253)), floatArrayOf(0f, 0.7f, 1f), Shader.TileMode.CLAMP)
        g.drawPath(gown, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = gownGrad })
        g.drawPath(gown, stroke(INK, 4.2f))

        // Reaching cute spooky sleeves/hands
        for (d in intArrayOf(-1, 1)) {
            val lift = if (act == "senang") -162f else if (act == "tunjuk" && d > 0) -152f else -120f + sin(t * 3.2f + d + seed) * 8f
            val arm = Path().apply {
                moveTo(d * 24f, -146f)
                quadTo(d * 52f, lift - 10f, d * 68f, lift)
            }
            g.drawPath(arm, stroke(INK, 14f))
            g.drawPath(arm, stroke(c("#f1f5f9"), 8.5f))
            g.drawCircle(d * 70f, lift, 7.5f, fill(c("#e2edf2")))
            g.drawCircle(d * 70f, lift, 7.5f, stroke(INK, 2.6f))
        }

        // Pale face
        g.drawCircle(0f, -196f, 38f, fill(c("#eaf4f8")))
        g.drawCircle(0f, -196f, 38f, stroke(INK, 4.4f))

        // Hair bangs framing the face
        val bangs = Path().apply {
            moveTo(-39f, -194f)
            cubicTo(-42f, -242f, 42f, -242f, 39f, -194f)
            lineTo(28f, -206f)
            lineTo(14f, -194f)
            lineTo(0f, -214f)
            lineTo(-16f, -192f)
            lineTo(-28f, -208f)
            close()
        }
        g.drawPath(bangs, fill(c("#11131a")))
        g.drawPath(bangs, stroke(INK, 3.6f))

        drawGhostFace(g, 0f, -192f, t, seed, ex, speaking, loudness, act, eyeColor = c("#1e1b4b"), cheekColor = Color.argb(95, 196, 181, 253))
    }

    private fun drawSundelBolong(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float) {
        // Similar elegance to kuntilanak with eerie teal-moonlight ribbon & subtle crescent aura
        drawAura(g, 0f, -140f, 130f, "#5eead4", 46)
        drawWisps(g, t, seed, -24f, c("#ccfbf1"), 5)

        val wave = sin(t * 3.1f + seed + 0.8f) * 11f

        val hair = Path().apply {
            moveTo(-38f, -214f)
            cubicTo(-70f, -150f, -66f - wave, -72f, -46f + wave, -28f)
            lineTo(46f + wave, -28f)
            cubicTo(66f - wave, -72f, 70f, -150f, 38f, -214f)
            close()
        }
        g.drawPath(hair, fill(c("#0f172a")))
        g.drawPath(hair, stroke(INK, 4.2f))

        val gown = Path().apply {
            moveTo(-26f, -158f)
            cubicTo(-48f, -104f, -64f, -42f, -50f + wave * 0.4f, -4f)
            quadTo(-20f, -26f, 0f, -2f)
            quadTo(20f, -26f, 50f + wave * 0.4f, -4f)
            cubicTo(64f, -42f, 48f, -104f, 26f, -158f)
            close()
        }
        g.drawPath(gown, fill(c("#ecfdf5"), 232))
        g.drawPath(gown, stroke(INK, 4.2f))

        // Spooky swirl emblem on gown suggesting the legendary hollow back playfully (kid-friendly cartoon!)
        g.drawCircle(0f, -86f, 18f, fill(c("#134e4a"), 180))
        g.drawCircle(0f, -86f, 11f, fill(c("#042f2e"), 210))
        g.drawCircle(0f, -86f, 18f, stroke(c("#5eead4"), 2.4f, 200))

        // Arms
        for (d in intArrayOf(-1, 1)) {
            val hy = -126f + sin(t * 3.5f + d * 1.4f + seed) * 9f
            g.drawLine(d * 24f, -148f, d * 64f, hy, stroke(INK, 12f))
            g.drawLine(d * 24f, -148f, d * 64f, hy, stroke(c("#ecfdf5"), 7.5f))
            g.drawCircle(d * 66f, hy, 7f, fill(c("#d1fae5")))
            g.drawCircle(d * 66f, hy, 7f, stroke(INK, 2.4f))
        }

        // Face
        g.drawCircle(0f, -196f, 38f, fill(c("#e6f4f1")))
        g.drawCircle(0f, -196f, 38f, stroke(INK, 4.4f))
        val bangs = Path().apply {
            moveTo(-39f, -196f)
            cubicTo(-42f, -242f, 42f, -242f, 39f, -196f)
            lineTo(24f, -206f)
            lineTo(8f, -190f)
            lineTo(-10f, -210f)
            lineTo(-26f, -192f)
            close()
        }
        g.drawPath(bangs, fill(c("#0f172a")))
        // Cute flower hairclip
        g.drawCircle(24f, -218f, 7f, fill(c("#fb7185")))
        g.drawCircle(24f, -218f, 3f, fill(c("#fde047")))

        drawGhostFace(g, 0f, -192f, t, seed, ex, speaking, loudness, act, eyeColor = c("#0f766e"), cheekColor = Color.argb(90, 94, 234, 212))
    }

    private fun drawTuyul(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float, moving: Boolean) {
        drawAura(g, 0f, -80f, 82f, "#99f6e4", 55)
        drawWisps(g, t, seed, -14f, c("#ccfbf1"), 3)

        g.save()
        g.scale(0.84f, 0.84f)
        val stride = if (moving) sin(t * 10f + seed) * 14f else 0f

        // Little legs
        for (d in intArrayOf(-1, 1)) {
            g.drawLine(d * 14f, -48f, d * 18f + (if (d > 0) stride else -stride), -6f, stroke(INK, 9f))
            g.drawLine(d * 14f, -48f, d * 18f + (if (d > 0) stride else -stride), -6f, stroke(c("#b8e6d5"), 5.2f))
        }

        // White shorts
        val shorts = RectF(-28f, -72f, 28f, -42f)
        g.drawRoundRect(shorts, 10f, 10f, fill(c("#f8fafc")))
        g.drawRoundRect(shorts, 10f, 10f, stroke(INK, 3.8f))
        g.drawLine(0f, -54f, 0f, -42f, stroke(INK, 2.6f))

        // Torso
        g.drawOval(RectF(-28f, -118f, 28f, -64f), fill(c("#b8e6d5")))
        g.drawOval(RectF(-28f, -118f, 28f, -64f), stroke(INK, 4f))

        // Mischievous arms
        for (d in intArrayOf(-1, 1)) {
            val hy = if (act == "senang") -144f else -86f + sin(t * 5f + d + seed) * 8f
            g.drawLine(d * 24f, -106f, d * 48f, hy, stroke(INK, 8.5f))
            g.drawLine(d * 24f, -106f, d * 48f, hy, stroke(c("#b8e6d5"), 5f))
            g.drawCircle(d * 50f, hy, 6.5f, fill(c("#b8e6d5")))
            g.drawCircle(d * 50f, hy, 6.5f, stroke(INK, 2.4f))
        }

        // Pointed cute goblin ears
        for (d in intArrayOf(-1, 1)) {
            val ear = Path().apply {
                moveTo(d * 34f, -158f)
                lineTo(d * 54f, -168f)
                lineTo(d * 38f, -142f)
                close()
            }
            g.drawPath(ear, fill(c("#a0d8c4")))
            g.drawPath(ear, stroke(INK, 3.4f))
        }

        // Big shiny bald head
        g.drawCircle(0f, -154f, 40f, fill(c("#c6f0df")))
        g.drawCircle(0f, -154f, 40f, stroke(INK, 4.4f))
        // Shiny bald highlight
        g.drawOval(RectF(-22f, -186f, 2f, -172f), fill(Color.argb(175, 255, 255, 255)))

        drawGhostFace(g, 0f, -148f, t, seed, ex, speaking, loudness, act, eyeColor = c("#0f766e"), cheekColor = Color.argb(115, 255, 130, 160), wideScale = 1.08f)
        g.restore()
    }

    private fun drawGenderuwo(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float, moving: Boolean) {
        drawAura(g, 0f, -145f, 152f, "#7c2d12", 45)
        drawWisps(g, t, seed, -18f, c("#78350f"), 4)

        val stride = if (moving) sin(t * 5.2f + seed) * 16f else 0f
        // Big shaggy legs
        for (d in intArrayOf(-1, 1)) {
            g.drawLine(d * 28f, -72f, d * 34f + (if (d > 0) stride else -stride), -6f, stroke(INK, 26f))
            g.drawLine(d * 28f, -72f, d * 34f + (if (d > 0) stride else -stride), -6f, stroke(c("#2d2224"), 18f))
        }

        // Fluffy massive silhouette torso
        val body = Path().apply {
            moveTo(-64f, -72f)
            lineTo(-78f, -110f)
            lineTo(-68f, -138f)
            lineTo(-82f, -174f)
            lineTo(-54f, -210f)
            lineTo(0f, -226f)
            lineTo(54f, -210f)
            lineTo(82f, -174f)
            lineTo(68f, -138f)
            lineTo(78f, -110f)
            lineTo(64f, -72f)
            lineTo(30f, -58f)
            lineTo(0f, -68f)
            lineTo(-30f, -58f)
            close()
        }
        g.drawPath(body, fill(c("#2c2023")))
        g.drawPath(body, stroke(INK, 5.2f))

        // Big fluffy arms
        for (d in intArrayOf(-1, 1)) {
            val lift = if (act == "senang") -212f else if (act == "tunjuk" && d > 0) -172f else -102f + sin(t * 3.1f + d) * 10f
            g.drawLine(d * 58f, -168f, d * 88f, lift, stroke(INK, 28f))
            g.drawLine(d * 58f, -168f, d * 88f, lift, stroke(c("#3a2a2e"), 19f))
            g.drawCircle(d * 90f, lift, 14f, fill(c("#473438")))
            g.drawCircle(d * 90f, lift, 14f, stroke(INK, 3.6f))
        }

        // Curved horns
        for (d in intArrayOf(-1, 1)) {
            val horn = Path().apply {
                moveTo(d * 24f, -226f)
                quadTo(d * 48f, -258f, d * 36f, -282f)
                quadTo(d * 20f, -256f, d * 12f, -228f)
                close()
            }
            g.drawPath(horn, fill(c("#d6b98c")))
            g.drawPath(horn, stroke(INK, 3.8f))
        }

        // Head fur crown
        g.drawOval(RectF(-52f, -242f, 52f, -162f), fill(c("#332428")))
        g.drawOval(RectF(-52f, -242f, 52f, -162f), stroke(INK, 4.8f))

        // Glowing amber eyes + fangs
        drawGhostFace(
            g, 0f, -198f, t, seed, ex, speaking, loudness, act,
            eyeColor = c("#fbbf24"), eyeGlow = true,
            cheekColor = Color.argb(60, 251, 146, 60),
            wideScale = 1.25f
        )
        // Two cute fangs when not shouting
        if (ex != "kaget" && ex != "takut") {
            g.drawPath(Path().apply { moveTo(-9f, -184f); lineTo(-6f, -174f); lineTo(-3f, -184f); close() }, fill(Color.WHITE))
            g.drawPath(Path().apply { moveTo(3f, -184f); lineTo(6f, -174f); lineTo(9f, -184f); close() }, fill(Color.WHITE))
        }
    }

    private fun drawWeweGombel(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float) {
        drawAura(g, 0f, -145f, 128f, "#c084fc", 48)
        drawWisps(g, t, seed, -22f, c("#e9d5ff"), 5)

        val wave = sin(t * 3.4f + seed) * 10f

        // Flowing dark purple shawl & hair
        val cloak = Path().apply {
            moveTo(-34f, -206f)
            cubicTo(-76f, -144f, -84f + wave, -68f, -60f, -12f)
            quadTo(-26f, -28f + wave * 0.3f, 0f, -6f)
            quadTo(26f, -28f - wave * 0.3f, 60f, -12f)
            cubicTo(84f - wave, -68f, 76f, -144f, 34f, -206f)
            close()
        }
        g.drawPath(cloak, fill(c("#3b0764"), 238))
        g.drawPath(cloak, stroke(INK, 4.4f))

        // Inner batik-inspired purple sash
        val inner = Path().apply {
            moveTo(-24f, -160f)
            lineTo(-34f, -34f)
            lineTo(34f, -34f)
            lineTo(24f, -160f)
            close()
        }
        g.drawPath(inner, fill(c("#6b21a8"), 230))
        g.drawLine(-24f, -110f, 24f, -110f, stroke(c("#f0abfc"), 4f))

        // Long spooky waving arms
        for (d in intArrayOf(-1, 1)) {
            val hy = -128f + sin(t * 4f + d * 1.2f + seed) * 12f
            g.drawLine(d * 28f, -152f, d * 70f, hy, stroke(INK, 12f))
            g.drawLine(d * 28f, -152f, d * 70f, hy, stroke(c("#581c87"), 7f))
            g.drawCircle(d * 72f, hy, 7.5f, fill(c("#ede9fe")))
            g.drawCircle(d * 72f, hy, 7.5f, stroke(INK, 2.4f))
        }

        // Face
        g.drawCircle(0f, -198f, 38f, fill(c("#f3e8ff")))
        g.drawCircle(0f, -198f, 38f, stroke(INK, 4.4f))
        val hair = Path().apply {
            moveTo(-40f, -196f)
            cubicTo(-42f, -244f, 42f, -244f, 40f, -196f)
            lineTo(24f, -206f)
            lineTo(6f, -192f)
            lineTo(-10f, -208f)
            lineTo(-28f, -192f)
            close()
        }
        g.drawPath(hair, fill(c("#1e1b4b")))
        drawGhostFace(g, 0f, -194f, t, seed, ex, speaking, loudness, act, eyeColor = c("#a855f7"), eyeGlow = true, cheekColor = Color.argb(90, 216, 180, 254))
    }

    private fun drawJalangkung(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float) {
        drawAura(g, 0f, -120f, 100f, "#fde68a", 36)
        drawWisps(g, t, seed, -22f, c("#fef3c7"), 3)

        val tilt = sin(t * 2.5f + seed) * 6f
        g.rotate(tilt)

        // Vertical & horizontal bamboo poles
        g.drawLine(0f, -18f, 0f, -190f, stroke(INK, 15f))
        g.drawLine(0f, -18f, 0f, -190f, stroke(c("#ca8a04"), 9f))
        g.drawLine(-68f, -138f, 68f, -138f, stroke(INK, 14f))
        g.drawLine(-68f, -138f, 68f, -138f, stroke(c("#d97706"), 8f))

        // Cloth shirt / batik tunic hanging from bamboo
        val shirt = Path().apply {
            moveTo(-42f, -142f)
            lineTo(42f, -142f)
            lineTo(48f, -66f)
            lineTo(-48f, -66f)
            close()
        }
        g.drawPath(shirt, fill(c("#7f1d1d")))
        g.drawPath(shirt, stroke(INK, 4f))
        // Red waist ribbon
        g.drawLine(-32f, -92f, 32f, -92f, stroke(c("#ef4444"), 7f))
        g.drawLine(-6f, -92f, -16f, -62f, stroke(c("#ef4444"), 5f))
        g.drawLine(6f, -92f, 18f, -62f, stroke(c("#ef4444"), 5f))

        // Coconut shell dipper (gayung batok) head
        g.drawOval(RectF(-34f, -214f, 34f, -148f), fill(c("#92400e")))
        g.drawOval(RectF(-34f, -214f, 34f, -148f), stroke(INK, 4.4f))
        // White chalk painted face
        g.drawOval(RectF(-26f, -206f, 26f, -158f), fill(c("#fef3c7")))
        drawGhostFace(g, 0f, -180f, t, seed, ex, speaking, loudness, act, eyeColor = INK, cheekColor = Color.argb(95, 248, 113, 113), wideScale = 0.9f)
    }

    private fun drawHantuPutih(g: Canvas, t: Float, seed: Float, act: String, ex: String, speaking: Boolean, loudness: Float) {
        drawAura(g, 0f, -125f, 128f, "#bae6fd", 62)
        drawWisps(g, t, seed, -18f, c("#e0f2fe"), 5)

        val wv = sin(t * 4.2f + seed) * 10f
        val sheet = Path().apply {
            moveTo(-62f, -138f)
            cubicTo(-64f, -226f, 64f, -226f, 62f, -138f)
            cubicTo(62f, -88f, 70f + wv * 0.3f, -44f, 64f, -12f)
            quadTo(44f, -34f + wv * 0.5f, 24f, -10f)
            quadTo(0f, -34f - wv * 0.5f, -24f, -10f)
            quadTo(-44f, -34f + wv * 0.5f, -64f, -12f)
            cubicTo(-70f + wv * 0.3f, -44f, -62f, -88f, -62f, -138f)
            close()
        }
        val grad = LinearGradient(
            0f, -210f, 0f, -10f,
            intArrayOf(Color.argb(250, 255, 255, 255), Color.argb(230, 224, 242, 254), Color.argb(150, 186, 230, 253)),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        g.drawPath(sheet, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad })
        g.drawPath(sheet, stroke(INK, 4.6f))

        // Cute stubby waving sheet arms
        for (d in intArrayOf(-1, 1)) {
            val lift = if (act == "senang") -162f else -120f + sin(t * 4.5f + d + seed) * 12f
            val arm = Path().apply {
                moveTo(d * 54f, -132f)
                quadTo(d * 86f, lift, d * 78f, lift + 18f)
                quadTo(d * 68f, lift + 26f, d * 54f, -106f)
            }
            g.drawPath(arm, fill(c("#f0f9ff"), 238))
            g.drawPath(arm, stroke(INK, 4f))
        }

        // Subtle shine on head
        g.drawOval(RectF(-30f, -196f, -6f, -180f), fill(Color.argb(190, 255, 255, 255)))
        drawGhostFace(g, 0f, -140f, t, seed, ex, speaking, loudness, act, cheekColor = Color.argb(115, 251, 182, 206), wideScale = 1.15f)
    }
}
