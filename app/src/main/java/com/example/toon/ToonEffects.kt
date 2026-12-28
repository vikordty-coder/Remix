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

data class EffectSpec(
    val id: String,
    val name: String,
    val category: String,
    val color: Int,
    val iconName: String
)

/**
 * Katalog & renderer prosedural untuk 41 efek animasi visual Studio Toon Sawah
 * (Api & Cahaya, Cuaca, Ekspresi, Aksi, Perang Bola, Serem).
 */
object ToonEffects {
    const val CAT_FIRE = "Api & Cahaya"
    const val CAT_WEATHER = "Cuaca"
    const val CAT_EXPR = "Ekspresi"
    const val CAT_ACTION = "Aksi"
    const val CAT_SOCCER = "Perang Bola"
    const val CAT_HORROR = "Serem"

    val CATEGORIES = listOf(CAT_FIRE, CAT_WEATHER, CAT_EXPR, CAT_ACTION, CAT_SOCCER, CAT_HORROR)

    val ALL_EFFECTS: List<EffectSpec> = listOf(
        // Api dan cahaya (8)
        EffectSpec("api_unggun", "Api Unggun", CAT_FIRE, Color.parseColor("#FF6B2B"), "flame"),
        EffectSpec("obor", "Obor", CAT_FIRE, Color.parseColor("#FF8C32"), "torch"),
        EffectSpec("lilin", "Lilin", CAT_FIRE, Color.parseColor("#FFD166"), "candle"),
        EffectSpec("asap", "Asap", CAT_FIRE, Color.parseColor("#9AA5B1"), "smoke"),
        EffectSpec("percikan_api", "Percikan Api", CAT_FIRE, Color.parseColor("#FFB703"), "sparks"),
        EffectSpec("kunang_kunang", "Kunang-kunang", CAT_FIRE, Color.parseColor("#D9FF5B"), "firefly"),
        EffectSpec("lampu_kedip", "Lampu Kedip", CAT_FIRE, Color.parseColor("#FFF07C"), "flicker"),
        EffectSpec("sinar_matahari", "Sinar Matahari", CAT_FIRE, Color.parseColor("#FFE066"), "sunrays"),

        // Cuaca (8)
        EffectSpec("hujan", "Hujan", CAT_WEATHER, Color.parseColor("#4FC3F7"), "rain"),
        EffectSpec("petir", "Petir", CAT_WEATHER, Color.parseColor("#FFF59D"), "bolt"),
        EffectSpec("angin", "Angin", CAT_WEATHER, Color.parseColor("#80DEEA"), "wind"),
        EffectSpec("kabut", "Kabut", CAT_WEATHER, Color.parseColor("#CFD8DC"), "fog"),
        EffectSpec("salju", "Salju", CAT_WEATHER, Color.parseColor("#E3F2FD"), "snow"),
        EffectSpec("pelangi", "Pelangi", CAT_WEATHER, Color.parseColor("#FF80AB"), "rainbow"),
        EffectSpec("daun_jatuh", "Daun Jatuh", CAT_WEATHER, Color.parseColor("#81C784"), "leaf"),
        EffectSpec("banjir", "Banjir", CAT_WEATHER, Color.parseColor("#29B6F6"), "flood"),

        // Ekspresi (9)
        EffectSpec("hati", "Hati", CAT_EXPR, Color.parseColor("#FF4D8D"), "heart"),
        EffectSpec("marah", "Marah", CAT_EXPR, Color.parseColor("#FF3B30"), "angry"),
        EffectSpec("keringat", "Keringat", CAT_EXPR, Color.parseColor("#4DD0E1"), "sweat"),
        EffectSpec("pusing", "Pusing", CAT_EXPR, Color.parseColor("#FFD54F"), "dizzy"),
        EffectSpec("ide_muncul", "Ide Muncul", CAT_EXPR, Color.parseColor("#FFEE58"), "bulb"),
        EffectSpec("tanda_tanya", "Tanda Tanya", CAT_EXPR, Color.parseColor("#64B5F6"), "question"),
        EffectSpec("tanda_seru", "Tanda Seru", CAT_EXPR, Color.parseColor("#FF5252"), "exclaim"),
        EffectSpec("air_mata", "Air Mata", CAT_EXPR, Color.parseColor("#40C4FF"), "tear"),
        EffectSpec("tidur_zzz", "Tidur (Zzz)", CAT_EXPR, Color.parseColor("#B39DDB"), "zzz"),

        // Aksi (6)
        EffectSpec("debu_lari", "Debu Lari", CAT_ACTION, Color.parseColor("#D7CCC8"), "dust"),
        EffectSpec("garis_kecepatan", "Garis Kecepatan", CAT_ACTION, Color.parseColor("#E0F7FA"), "speed"),
        EffectSpec("ledakan_komik", "Ledakan Komik", CAT_ACTION, Color.parseColor("#FF7043"), "boom"),
        EffectSpec("pukulan_bintang", "Pukulan Bintang", CAT_ACTION, Color.parseColor("#FFEB3B"), "star"),
        EffectSpec("layar_goyang", "Layar Goyang", CAT_ACTION, Color.parseColor("#0AD8E6"), "shake"),
        EffectSpec("uang_berjatuhan", "Uang Jatuh", CAT_ACTION, Color.parseColor("#66BB6A"), "money"),

        // Perang Bola (4)
        EffectSpec("konfeti_gol", "Konfeti Gol", CAT_SOCCER, Color.parseColor("#FFCA28"), "confetti"),
        EffectSpec("jaring_bergetar", "Jaring Bergetar", CAT_SOCCER, Color.parseColor("#ECEFF1"), "net"),
        EffectSpec("kembang_api", "Kembang Api", CAT_SOCCER, Color.parseColor("#FF4081"), "firework"),
        EffectSpec("sorakan", "Sorakan", CAT_SOCCER, Color.parseColor("#00E5FF"), "cheer"),

        // Serem (6)
        EffectSpec("hantu", "Hantu", CAT_HORROR, Color.parseColor("#E0E7FF"), "ghost"),
        EffectSpec("mata_menyala", "Mata Menyala", CAT_HORROR, Color.parseColor("#FF1744"), "eyes"),
        EffectSpec("kelelawar", "Kelelawar", CAT_HORROR, Color.parseColor("#9575CD"), "bat"),
        EffectSpec("sarang_laba_laba", "Sarang Laba-laba", CAT_HORROR, Color.parseColor("#B0BEC5"), "web"),
        EffectSpec("layar_gelap_berkedip", "Gelap Berkedip", CAT_HORROR, Color.parseColor("#78909C"), "dark"),
        EffectSpec("kabut_hijau", "Kabut Hijau", CAT_HORROR, Color.parseColor("#00E676"), "gfog")
    )

    fun shakeOffset(activeEffects: Set<String>, t: Float, w: Float, h: Float): Pair<Float, Float> {
        if ("layar_goyang" !in activeEffects) return 0f to 0f
        val mag = minOf(w, h) * 0.018f
        val dx = (sin(t * 53f) * 0.65f + sin(t * 31f) * 0.35f) * mag
        val dy = (cos(t * 47f) * 0.65f + sin(t * 29f) * 0.35f) * mag
        return dx to dy
    }

    fun drawEffects(canvas: Canvas, w: Float, h: Float, effects: Set<String>, t: Float, sc: Float) {
        if (effects.isEmpty()) return
        val s = sc.coerceAtLeast(0.4f)

        // Back / atmosphere effects
        if ("pelangi" in effects) drawRainbow(canvas, w, h, t)
        if ("sinar_matahari" in effects) drawSunRays(canvas, w, h, t)
        if ("kabut" in effects) drawFog(canvas, w, h, t, Color.rgb(225, 232, 238), 0.38f)
        if ("kabut_hijau" in effects) drawFog(canvas, w, h, t, Color.rgb(28, 220, 120), 0.34f)
        if ("garis_kecepatan" in effects) drawSpeedLines(canvas, w, h, t, s)
        if ("jaring_bergetar" in effects) drawGoalNet(canvas, w, h, t, s)
        if ("sarang_laba_laba" in effects) drawCobwebs(canvas, w, h, s)

        // Mid particles & props
        if ("hujan" in effects) drawRain(canvas, w, h, t, s)
        if ("angin" in effects) drawWind(canvas, w, h, t, s)
        if ("salju" in effects) drawSnow(canvas, w, h, t, s)
        if ("daun_jatuh" in effects) drawLeaves(canvas, w, h, t, s)
        if ("banjir" in effects) drawFlood(canvas, w, h, t)
        if ("asap" in effects) drawSmoke(canvas, w, h, t, s)
        if ("api_unggun" in effects) drawCampfire(canvas, w * 0.5f, h * 0.78f, t, s)
        if ("obor" in effects) {
            drawTorch(canvas, w * 0.14f, h * 0.72f, t, s)
            drawTorch(canvas, w * 0.86f, h * 0.72f, t + 0.7f, s)
        }
        if ("lilin" in effects) drawCandle(canvas, w * 0.22f, h * 0.79f, t, s)
        if ("percikan_api" in effects) drawSparks(canvas, w, h, t, s)
        if ("kunang_kunang" in effects) drawFireflies(canvas, w, h, t, s)
        if ("debu_lari" in effects) drawRunDust(canvas, w, h, t, s)
        if ("uang_berjatuhan" in effects) drawMoney(canvas, w, h, t, s)
        if ("konfeti_gol" in effects) drawConfetti(canvas, w, h, t, s)
        if ("kembang_api" in effects) drawFireworks(canvas, w, h, t, s)
        if ("sorakan" in effects) drawCheer(canvas, w, h, t, s)

        // Expression badges (upper center/side around characters)
        if ("hati" in effects) drawHearts(canvas, w, h, t, s)
        if ("marah" in effects) drawAngerVein(canvas, w * 0.62f, h * 0.34f, t, s)
        if ("keringat" in effects) drawSweat(canvas, w * 0.36f, h * 0.36f, t, s)
        if ("pusing" in effects) drawDizzy(canvas, w * 0.5f, h * 0.30f, t, s)
        if ("ide_muncul" in effects) drawIdeaBulb(canvas, w * 0.5f, h * 0.26f, t, s)
        if ("tanda_tanya" in effects) drawFloatSymbol(canvas, w * 0.64f, h * 0.32f, "?", Color.parseColor("#64B5F6"), t, s)
        if ("tanda_seru" in effects) drawFloatSymbol(canvas, w * 0.36f, h * 0.31f, "!", Color.parseColor("#FF5252"), t, s)
        if ("air_mata" in effects) drawTears(canvas, w * 0.5f, h * 0.44f, t, s)
        if ("tidur_zzz" in effects) drawZzz(canvas, w * 0.56f, h * 0.34f, t, s)

        // Action comic overlays
        if ("ledakan_komik" in effects) drawComicBoom(canvas, w * 0.5f, h * 0.46f, t, s)
        if ("pukulan_bintang" in effects) drawPunchStars(canvas, w * 0.5f, h * 0.48f, t, s)

        // Horror overlays
        if ("kelelawar" in effects) drawBats(canvas, w, h, t, s)
        if ("hantu" in effects) drawGhostFloat(canvas, w, h, t, s)
        if ("mata_menyala" in effects) drawGlowingEyes(canvas, w, h, t, s)

        // Full-screen flashes/flickers last
        if ("lampu_kedip" in effects) drawLampFlicker(canvas, w, h, t)
        if ("petir" in effects) drawLightning(canvas, w, h, t, s)
        if ("layar_gelap_berkedip" in effects) drawDarkBlink(canvas, w, h, t)
    }

    private fun drawFlameCluster(c: Canvas, cx: Float, cy: Float, r: Float, t: Float, glowMul: Float = 2.6f) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy - r * 0.4f, r * glowMul, Color.argb(115, 255, 160, 40), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        c.drawCircle(cx, cy - r * 0.4f, r * glowMul, glow)

        val flicker = sin(t * 14f) * r * 0.14f
        val outer = Path().apply {
            moveTo(cx - r * 0.72f, cy)
            quadTo(cx - r * 0.9f, cy - r * 0.8f, cx + flicker * 0.6f, cy - r * 1.95f - abs(flicker))
            quadTo(cx + r * 0.9f, cy - r * 0.8f, cx + r * 0.72f, cy)
            close()
        }
        c.drawPath(outer, ToonMath.makeFill(Color.parseColor("#FF5722")))
        val mid = Path().apply {
            moveTo(cx - r * 0.45f, cy)
            quadTo(cx - r * 0.55f, cy - r * 0.55f, cx - flicker * 0.4f, cy - r * 1.35f)
            quadTo(cx + r * 0.55f, cy - r * 0.55f, cx + r * 0.45f, cy)
            close()
        }
        c.drawPath(mid, ToonMath.makeFill(Color.parseColor("#FFC107")))
        c.drawCircle(cx, cy - r * 0.28f, r * 0.25f, ToonMath.makeFill(Color.parseColor("#FFF9C4")))
    }

    private fun drawCampfire(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val logPaint = ToonMath.makeFill(Color.parseColor("#5D4037"))
        val stroke = ToonMath.makeStroke(ToonMath.INK, 2.5f * s)
        c.save(); c.translate(cx, cy); c.rotate(-16f)
        val r1 = RectF(-42f * s, -7f * s, 42f * s, 7f * s)
        c.drawRoundRect(r1, 5f * s, 5f * s, logPaint); c.drawRoundRect(r1, 5f * s, 5f * s, stroke)
        c.restore()
        c.save(); c.translate(cx, cy); c.rotate(16f)
        val r2 = RectF(-42f * s, -7f * s, 42f * s, 7f * s)
        c.drawRoundRect(r2, 5f * s, 5f * s, logPaint); c.drawRoundRect(r2, 5f * s, 5f * s, stroke)
        c.restore()
        drawFlameCluster(c, cx, cy - 2f * s, 26f * s, t)
    }

    private fun drawTorch(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val pole = RectF(cx - 5f * s, cy - 22f * s, cx + 5f * s, cy + 56f * s)
        c.drawRoundRect(pole, 3f * s, 3f * s, ToonMath.makeFill(Color.parseColor("#6D4C41")))
        c.drawRoundRect(pole, 3f * s, 3f * s, ToonMath.makeStroke(ToonMath.INK, 2f * s))
        drawFlameCluster(c, cx, cy - 18f * s, 15f * s, t, 2.2f)
    }

    private fun drawCandle(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val body = RectF(cx - 10f * s, cy - 24f * s, cx + 10f * s, cy + 16f * s)
        c.drawRoundRect(body, 4f * s, 4f * s, ToonMath.makeFill(Color.parseColor("#FFF8E1")))
        c.drawRoundRect(body, 4f * s, 4f * s, ToonMath.makeStroke(ToonMath.INK, 2f * s))
        drawFlameCluster(c, cx, cy - 26f * s, 9f * s, t, 3.0f)
    }

    private fun drawSmoke(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..11) {
            val p = ((t * 0.25f + i * 0.083f) % 1f)
            val x = w * 0.5f + sin(t * 1.4f + i * 1.9f) * 38f * s * (0.4f + p)
            val y = h * 0.78f - p * h * 0.62f
            val r = (18f + p * 44f) * s
            val alpha = ((1f - p) * 110f).toInt().coerceIn(0, 120)
            c.drawCircle(x, y, r, ToonMath.makeFill(Color.argb(alpha, 195, 202, 210)))
        }
    }

    private fun drawSparks(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..24) {
            val p = ((t * 0.75f + i * 0.041f) % 1f)
            val x = ((i * 73f + sin(t * 3f + i) * 30f) % w + w) % w
            val y = h * (0.95f - p * 0.9f)
            val a = ((1f - p) * 255f).toInt().coerceIn(0, 255)
            val col = if (i % 2 == 0) Color.argb(a, 255, 210, 60) else Color.argb(a, 255, 110, 30)
            c.drawCircle(x, y, (2.2f + (i % 3) * 1.4f) * s, ToonMath.makeFill(col))
        }
    }

    private fun drawFireflies(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..18) {
            val px = (0.08f + ((i * 37) % 84) / 100f) * w + sin(t * 1.2f + i * 1.7f) * 26f * s
            val py = (0.18f + ((i * 53) % 68) / 100f) * h + cos(t * 1.5f + i * 2.1f) * 20f * s
            val pulse = 0.4f + 0.6f * abs(sin(t * 2.8f + i * 1.1f))
            val pGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(px, py, 16f * s * pulse, Color.argb((190 * pulse).toInt(), 217, 255, 91), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
            c.drawCircle(px, py, 16f * s * pulse, pGlow)
            c.drawCircle(px, py, 3.2f * s, ToonMath.makeFill(Color.argb(240, 255, 255, 190)))
        }
    }

    private fun drawLampFlicker(c: Canvas, w: Float, h: Float, t: Float) {
        val wave = sin(t * 29f) * sin(t * 13f)
        if (wave > 0.35f) {
            c.drawRect(0f, 0f, w, h, ToonMath.makeFill(Color.argb(72, 255, 240, 140)))
        } else if (wave < -0.55f) {
            c.drawRect(0f, 0f, w, h, ToonMath.makeFill(Color.argb(95, 10, 10, 16)))
        }
    }

    private fun drawSunRays(c: Canvas, w: Float, h: Float, t: Float) {
        val ox = w * 0.82f; val oy = -h * 0.05f
        val p = ToonMath.makeFill(Color.argb(46, 255, 232, 120))
        for (i in 0..5) {
            val baseAng = Math.toRadians(115.0 + i * 16.0 + sin(t * 0.6f + i) * 3.0)
            val spread = 0.09
            val len = maxOf(w, h) * 1.4f
            val path = Path().apply {
                moveTo(ox, oy)
                lineTo(ox + (cos(baseAng - spread) * len).toFloat(), oy + (sin(baseAng - spread) * len).toFloat())
                lineTo(ox + (cos(baseAng + spread) * len).toFloat(), oy + (sin(baseAng + spread) * len).toFloat())
                close()
            }
            c.drawPath(path, p)
        }
    }

    private fun drawRain(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 180, 230, 255)
            strokeWidth = 2.2f * s
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0..48) {
            val rx = (((i * 61.3f - t * 240f) % (w + 80f)) + (w + 80f)) % (w + 80f) - 40f
            val ry = (((i * 97.7f + t * 880f) % (h + 80f)) + (h + 80f)) % (h + 80f) - 40f
            c.drawLine(rx, ry, rx - 8f * s, ry + 26f * s, p)
        }
    }

    private fun drawLightning(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val cycle = (t % 2.4f)
        if (cycle < 0.22f) {
            val flashAlpha = ((1f - cycle / 0.22f) * 190f).toInt()
            c.drawRect(0f, 0f, w, h, ToonMath.makeFill(Color.argb(flashAlpha, 240, 248, 255)))
            val bx = w * (0.28f + ((t / 2.4f).toInt() % 3) * 0.22f)
            val path = Path().apply {
                moveTo(bx, 0f)
                lineTo(bx - 22f * s, h * 0.18f)
                lineTo(bx + 14f * s, h * 0.22f)
                lineTo(bx - 16f * s, h * 0.44f)
                lineTo(bx + 20f * s, h * 0.48f)
                lineTo(bx - 26f * s, h * 0.72f)
            }
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 10f * s; color = Color.argb(140, 120, 210, 255)
                strokeJoin = Paint.Join.ROUND
            }
            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 4f * s; color = Color.WHITE
                strokeJoin = Paint.Join.ROUND
            }
            c.drawPath(path, glow)
            c.drawPath(path, core)
        }
    }

    private fun drawWind(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(150, 210, 245, 255)
            strokeWidth = 3f * s
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0..8) {
            val y = h * (0.14f + i * 0.09f)
            val x = (((t * 420f + i * 190f) % (w + 220f)) - 140f)
            val path = Path().apply {
                moveTo(x, y)
                quadTo(x + 48f * s, y - 14f * s, x + 98f * s, y)
                quadTo(x + 124f * s, y + 10f * s, x + 136f * s, y - 4f * s)
            }
            c.drawPath(path, p)
        }
    }

    private fun drawFog(c: Canvas, w: Float, h: Float, t: Float, baseColor: Int, strength: Float) {
        val r = Color.red(baseColor); val g = Color.green(baseColor); val b = Color.blue(baseColor)
        val drift = sin(t * 0.45f) * w * 0.08f
        val shader = LinearGradient(
            0f, h * 0.25f, 0f, h,
            intArrayOf(Color.TRANSPARENT, Color.argb((255 * strength * 0.65f).toInt(), r, g, b), Color.argb((255 * strength).toInt(), r, g, b)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, h * 0.25f, w, h, Paint().apply { this.shader = shader })
        val puff = ToonMath.makeFill(Color.argb((255 * strength * 0.45f).toInt(), r, g, b))
        for (i in 0..4) {
            val px = w * (0.1f + i * 0.22f) + drift * if (i % 2 == 0) 1f else -1f
            c.drawOval(RectF(px - w * 0.26f, h * 0.62f + (i % 2) * 24f, px + w * 0.26f, h * 0.92f), puff)
        }
    }

    private fun drawSnow(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val p = ToonMath.makeFill(Color.argb(225, 250, 252, 255))
        for (i in 0..38) {
            val sx = ((i * 53.7f + sin(t * 1.6f + i) * 24f * s) % w + w) % w
            val sy = ((i * 81.1f + t * (90f + (i % 4) * 25f)) % h + h) % h
            c.drawCircle(sx, sy, (2.6f + (i % 3) * 1.5f) * s, p)
        }
    }

    private fun drawRainbow(c: Canvas, w: Float, h: Float, t: Float) {
        val cols = listOf("#FF5252", "#FFAB40", "#FFEE58", "#69F0AE", "#40C4FF", "#7C4DFF")
        val cx = w * 0.5f; val cy = h * 0.56f
        val baseR = minOf(w, h) * 0.58f
        val alpha = (95 + sin(t * 0.8f) * 15f).toInt()
        cols.forEachIndexed { idx, hex ->
            val col = Color.parseColor(hex)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = baseR * 0.055f
                color = Color.argb(alpha, Color.red(col), Color.green(col), Color.blue(col))
            }
            val rr = baseR - idx * baseR * 0.052f
            c.drawArc(RectF(cx - rr, cy - rr, cx + rr, cy + rr), 180f, 180f, false, p)
        }
    }

    private fun drawLeaves(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val colors = listOf("#66BB6A", "#FFB74D", "#A5D6A7", "#EF6C00")
        for (i in 0..16) {
            val lx = ((i * 67f + t * 55f + sin(t * 2.2f + i) * 32f * s) % (w + 40f)) - 20f
            val ly = ((i * 93f + t * (95f + (i % 3) * 22f)) % (h + 40f)) - 20f
            c.save(); c.translate(lx, ly); c.rotate((t * 90f + i * 47f) % 360f)
            c.drawOval(RectF(-9f * s, -4.5f * s, 9f * s, 4.5f * s), ToonMath.makeFill(Color.parseColor(colors[i % colors.size])))
            c.restore()
        }
    }

    private fun drawFlood(c: Canvas, w: Float, h: Float, t: Float) {
        val topY = h * 0.72f
        val path = Path().apply {
            moveTo(0f, h)
            var x = 0f
            while (x <= w + 24f) {
                val y = topY + sin(x * 0.03f + t * 3.5f) * 8f
                if (x == 0f) moveTo(0f, y) else lineTo(x, y)
                x += 24f
            }
            lineTo(w, h); lineTo(0f, h); close()
        }
        val grad = LinearGradient(0f, topY, 0f, h, Color.argb(170, 38, 166, 218), Color.argb(215, 16, 98, 145), Shader.TileMode.CLAMP)
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad })
        val foam = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.argb(165, 220, 248, 255) }
        c.drawPath(path, foam)
    }

    private fun drawHearts(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..7) {
            val p = ((t * 0.45f + i * 0.125f) % 1f)
            val hx = w * (0.28f + (i % 5) * 0.11f) + sin(t * 2.5f + i) * 14f * s
            val hy = h * (0.62f - p * 0.48f)
            val hs = (10f + (i % 3) * 4f) * s * (0.75f + p * 0.35f)
            val a = ((1f - p) * 255f).toInt().coerceIn(0, 255)
            val path = Path().apply {
                moveTo(hx, hy + hs * 0.6f)
                cubicTo(hx - hs * 1.4f, hy - hs * 0.2f, hx - hs * 0.7f, hy - hs * 1.3f, hx, hy - hs * 0.35f)
                cubicTo(hx + hs * 0.7f, hy - hs * 1.3f, hx + hs * 1.4f, hy - hs * 0.2f, hx, hy + hs * 0.6f)
                close()
            }
            c.drawPath(path, ToonMath.makeFill(Color.argb(a, 255, 70, 128)))
        }
    }

    private fun drawAngerVein(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val pulse = 1f + sin(t * 14f) * 0.16f
        val r = 18f * s * pulse
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 4.5f * s; color = Color.parseColor("#FF2D2D")
            strokeCap = Paint.Cap.ROUND
        }
        c.save(); c.translate(cx, cy)
        for (a in listOf(0f, 90f, 180f, 270f)) {
            c.save(); c.rotate(a)
            val path = Path().apply { moveTo(r * 0.35f, -r); quadTo(r * 0.35f, -r * 0.35f, r, -r * 0.35f) }
            c.drawPath(path, p)
            c.restore()
        }
        c.restore()
    }

    private fun drawSweat(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val dropY = cy + ((t * 42f) % (34f * s))
        val r = 11f * s
        val path = Path().apply {
            moveTo(cx, dropY - r * 1.4f)
            quadTo(cx + r, dropY, cx, dropY + r * 0.9f)
            quadTo(cx - r, dropY, cx, dropY - r * 1.4f)
            close()
        }
        c.drawPath(path, ToonMath.makeFill(Color.parseColor("#4FC3F7")))
        c.drawPath(path, ToonMath.makeStroke(Color.WHITE, 2f * s))
    }

    private fun drawDizzy(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        for (i in 0..3) {
            val ang = t * 4f + i * (PI.toFloat() * 0.5f)
            val sx = cx + cos(ang) * 48f * s
            val sy = cy + sin(ang) * 14f * s
            drawStarShape(c, sx, sy, 10f * s, Color.parseColor("#FFD54F"))
        }
    }

    private fun drawIdeaBulb(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val pulse = 1f + sin(t * 7f) * 0.08f
        val r = 18f * s * pulse
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r * 2.5f, Color.argb(145, 255, 238, 88), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        c.drawCircle(cx, cy, r * 2.5f, glow)
        c.drawCircle(cx, cy, r, ToonMath.makeFill(Color.parseColor("#FFEE58")))
        c.drawCircle(cx, cy, r, ToonMath.makeStroke(ToonMath.INK, 2.2f * s))
        c.drawRoundRect(RectF(cx - r * 0.45f, cy + r * 0.7f, cx + r * 0.45f, cy + r * 1.25f), 3f * s, 3f * s, ToonMath.makeFill(Color.parseColor("#90A4AE")))
    }

    private fun drawFloatSymbol(c: Canvas, cx: Float, cy: Float, sym: String, col: Int, t: Float, s: Float) {
        val dy = sin(t * 6f) * 8f * s
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD; textSize = 54f * s; textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE; strokeWidth = 8f * s; color = ToonMath.INK
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD; textSize = 54f * s; textAlign = Paint.Align.CENTER; color = col
        }
        c.drawText(sym, cx, cy + dy, tp)
        c.drawText(sym, cx, cy + dy, fill)
    }

    private fun drawTears(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        for (side in listOf(-1f, 1f)) {
            for (i in 0..2) {
                val p = ((t * 1.4f + i * 0.33f) % 1f)
                val tx = cx + side * (22f * s + p * 34f * s)
                val ty = cy + p * 68f * s
                c.drawCircle(tx, ty, (5.5f - p * 2f) * s, ToonMath.makeFill(Color.argb(((1f - p) * 240).toInt(), 64, 196, 255)))
            }
        }
    }

    private fun drawZzz(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        for (i in 0..2) {
            val p = ((t * 0.55f + i * 0.33f) % 1f)
            val zx = cx + p * 36f * s + sin(t * 2f + i) * 6f * s
            val zy = cy - p * 68f * s
            val sz = (18f + p * 24f) * s
            val a = ((1f - p) * 255f).toInt().coerceIn(0, 255)
            val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD; textSize = sz; color = Color.argb(a, 190, 170, 255) }
            c.drawText("Z", zx, zy, fp)
        }
    }

    private fun drawRunDust(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..6) {
            val p = ((t * 1.3f + i * 0.14f) % 1f)
            val dx = w * (0.28f + i * 0.08f) - p * 54f * s
            val dy = h * 0.78f - p * 22f * s
            val r = (12f + p * 26f) * s
            c.drawCircle(dx, dy, r, ToonMath.makeFill(Color.argb(((1f - p) * 165).toInt(), 220, 205, 185)))
        }
    }

    private fun drawSpeedLines(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val cx = w * 0.5f; val cy = h * 0.5f
        val maxR = maxOf(w, h) * 0.78f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(135, 255, 255, 255); strokeWidth = 3f * s; strokeCap = Paint.Cap.ROUND }
        for (i in 0..27) {
            val ang = (i * 13.3 + ((t * 18f).toInt() * 7)) * PI / 180.0
            val r1 = maxR * (0.50f + (i % 3) * 0.09f)
            c.drawLine(
                cx + (cos(ang) * r1).toFloat(), cy + (sin(ang) * r1).toFloat(),
                cx + (cos(ang) * maxR).toFloat(), cy + (sin(ang) * maxR).toFloat(), p
            )
        }
    }

    private fun drawComicBoom(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        val pulse = 0.92f + abs(sin(t * 7f)) * 0.18f
        val outerR = 88f * s * pulse; val innerR = 46f * s * pulse
        val path = Path()
        val spikes = 12
        for (i in 0 until spikes * 2) {
            val r = if (i % 2 == 0) outerR else innerR
            val ang = (i * PI / spikes).toFloat()
            val px = cx + cos(ang) * r; val py = cy + sin(ang) * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        c.drawPath(path, ToonMath.makeFill(Color.parseColor("#FF5722")))
        c.drawPath(path, ToonMath.makeStroke(ToonMath.INK, 4f * s))
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD; textSize = 36f * s * pulse; textAlign = Paint.Align.CENTER; color = Color.parseColor("#FFEB3B") }
        c.drawText("BOOM!", cx, cy + 12f * s, tp)
    }

    private fun drawPunchStars(c: Canvas, cx: Float, cy: Float, t: Float, s: Float) {
        for (i in 0..5) {
            val p = ((t * 2.2f + i * 0.16f) % 1f)
            val ang = i * 60f * PI.toFloat() / 180f + t
            val sx = cx + cos(ang) * (20f + p * 75f) * s
            val sy = cy + sin(ang) * (20f + p * 75f) * s
            drawStarShape(c, sx, sy, (16f - p * 8f) * s, if (i % 2 == 0) Color.parseColor("#FFEB3B") else Color.parseColor("#FF9800"))
        }
    }

    private fun drawMoney(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        for (i in 0..16) {
            val mx = ((i * 59f + sin(t * 2.6f + i) * 32f * s) % w + w) % w
            val my = ((i * 87f + t * (130f + (i % 3) * 30f)) % (h + 40f)) - 20f
            c.save(); c.translate(mx, my); c.rotate((t * 80f + i * 35f) % 360f)
            val rect = RectF(-14f * s, -7f * s, 14f * s, 7f * s)
            c.drawRoundRect(rect, 2f * s, 2f * s, ToonMath.makeFill(Color.parseColor("#4CAF50")))
            c.drawRoundRect(rect, 2f * s, 2f * s, ToonMath.makeStroke(Color.parseColor("#1B5E20"), 1.5f * s))
            c.drawCircle(0f, 0f, 3.5f * s, ToonMath.makeFill(Color.parseColor("#C8E6C9")))
            c.restore()
        }
    }

    private fun drawConfetti(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val cols = listOf("#FF5252", "#FFCA28", "#00E5FF", "#69F0AE", "#FF4081", "#7C4DFF")
        for (i in 0..38) {
            val cx = ((i * 51f + sin(t * 3.1f + i) * 24f * s) % w + w) % w
            val cy = ((i * 73f + t * (160f + (i % 4) * 30f)) % (h + 30f)) - 15f
            c.save(); c.translate(cx, cy); c.rotate((t * 180f + i * 29f) % 360f)
            c.drawRect(-6f * s, -3f * s, 6f * s, 3f * s, ToonMath.makeFill(Color.parseColor(cols[i % cols.size])))
            c.restore()
        }
    }

    private fun drawGoalNet(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f * s; color = Color.argb(120, 240, 244, 248) }
        val step = 28f * s
        val shake = sin(t * 24f) * 6f * s
        var x = 0f
        while (x <= w) { c.drawLine(x + shake * 0.4f, 0f, x - shake, h * 0.36f, p); x += step }
        var y = 0f
        while (y <= h * 0.36f) { c.drawLine(0f, y, w, y + shake * 0.3f, p); y += step }
    }

    private fun drawFireworks(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val cols = listOf("#FF4081", "#FFD740", "#00E5FF")
        for (b in 0..2) {
            val p = ((t * 0.65f + b * 0.33f) % 1f)
            val fx = w * (0.22f + b * 0.28f)
            val fy = h * (0.22f + (b % 2) * 0.14f)
            val col = Color.parseColor(cols[b])
            val a = ((1f - p) * 255f).toInt().coerceIn(0, 255)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(a, Color.red(col), Color.green(col), Color.blue(col)); strokeWidth = 3f * s; strokeCap = Paint.Cap.ROUND }
            for (k in 0..11) {
                val ang = k * (PI.toFloat() * 2f / 12f)
                val r1 = p * 52f * s; val r2 = p * 82f * s
                c.drawLine(fx + cos(ang) * r1, fy + sin(ang) * r1, fx + cos(ang) * r2, fy + sin(ang) * r2, paint)
            }
        }
    }

    private fun drawCheer(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD; textSize = (40f + sin(t * 10f) * 4f) * s; textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE; strokeWidth = 8f * s; color = ToonMath.INK
        }
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD; textSize = (40f + sin(t * 10f) * 4f) * s; textAlign = Paint.Align.CENTER
            color = Color.parseColor("#00E5FF")
        }
        val y = h * 0.23f + sin(t * 8f) * 6f * s
        c.drawText("GOL!!", w * 0.5f, y, tp)
        c.drawText("GOL!!", w * 0.5f, y, fp)
    }

    private fun drawGhostFloat(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val gx = w * 0.80f + sin(t * 1.4f) * 18f * s
        val gy = h * 0.34f + cos(t * 2.1f) * 14f * s
        val r = 24f * s
        val path = Path().apply {
            addArc(RectF(gx - r, gy - r, gx + r, gy + r), 180f, 180f)
            lineTo(gx + r, gy + r * 1.4f)
            lineTo(gx + r * 0.4f, gy + r * 1.05f)
            lineTo(gx, gy + r * 1.4f)
            lineTo(gx - r * 0.4f, gy + r * 1.05f)
            lineTo(gx - r, gy + r * 1.4f)
            close()
        }
        c.drawPath(path, ToonMath.makeFill(Color.argb(175, 232, 240, 255)))
        c.drawCircle(gx - r * 0.32f, gy - r * 0.1f, 3.5f * s, ToonMath.makeFill(Color.BLACK))
        c.drawCircle(gx + r * 0.32f, gy - r * 0.1f, 3.5f * s, ToonMath.makeFill(Color.BLACK))
    }

    private fun drawGlowingEyes(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val pulse = 0.5f + 0.5f * sin(t * 3.2f)
        val alpha = (180 * pulse).toInt()
        val pairs = listOf(0.16f to 0.28f, 0.84f to 0.32f, 0.18f to 0.54f)
        pairs.forEach { (fx, fy) ->
            val ex = w * fx; val ey = h * fy
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(ex, ey, 18f * s, Color.argb(alpha, 255, 20, 50), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
            c.drawCircle(ex - 9f * s, ey, 14f * s, glow); c.drawCircle(ex + 9f * s, ey, 14f * s, glow)
            c.drawOval(RectF(ex - 13f * s, ey - 4f * s, ex - 4f * s, ey + 4f * s), ToonMath.makeFill(Color.argb(alpha + 40, 255, 60, 60)))
            c.drawOval(RectF(ex + 4f * s, ey - 4f * s, ex + 13f * s, ey + 4f * s), ToonMath.makeFill(Color.argb(alpha + 40, 255, 60, 60)))
        }
    }

    private fun drawBats(c: Canvas, w: Float, h: Float, t: Float, s: Float) {
        val p = ToonMath.makeFill(Color.parseColor("#1B1426"))
        for (i in 0..6) {
            val bx = (((t * (95f + i * 18f) + i * 120f) % (w + 100f)) - 50f)
            val by = h * (0.14f + (i % 4) * 0.08f) + sin(t * 5f + i) * 16f * s
            val flap = sin(t * 16f + i * 1.4f) * 12f * s
            val path = Path().apply {
                moveTo(bx, by)
                quadTo(bx - 14f * s, by - 14f * s + flap, bx - 24f * s, by + flap * 0.6f)
                quadTo(bx - 10f * s, by + 6f * s, bx, by + 4f * s)
                quadTo(bx + 10f * s, by + 6f * s, bx + 24f * s, by + flap * 0.6f)
                quadTo(bx + 14f * s, by - 14f * s + flap, bx, by)
                close()
            }
            c.drawPath(path, p)
        }
    }

    private fun drawCobwebs(c: Canvas, w: Float, h: Float, s: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * s; color = Color.argb(145, 220, 228, 236) }
        val rMax = minOf(w, h) * 0.28f
        for (side in listOf(0f, w)) {
            val dir = if (side == 0f) 1f else -1f
            for (i in 0..4) {
                val ang = i * 22.5f * PI.toFloat() / 180f
                c.drawLine(side, 0f, side + dir * cos(ang) * rMax, sin(ang) * rMax, p)
            }
            for (ring in 1..4) {
                val rr = rMax * ring / 4f
                c.drawArc(RectF(side - rr, -rr, side + rr, rr), if (dir > 0) 0f else 90f, 90f, false, p)
            }
        }
    }

    private fun drawDarkBlink(c: Canvas, w: Float, h: Float, t: Float) {
        val wave = sin(t * 9f) * sin(t * 21f)
        if (wave > 0.25f) {
            c.drawRect(0f, 0f, w, h, ToonMath.makeFill(Color.argb(155, 0, 0, 0)))
        }
    }

    private fun drawStarShape(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val path = Path()
        for (i in 0 until 10) {
            val rr = if (i % 2 == 0) r else r * 0.45f
            val ang = (-90f + i * 36f) * PI.toFloat() / 180f
            val px = cx + cos(ang) * rr; val py = cy + sin(ang) * rr
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        c.drawPath(path, ToonMath.makeFill(color))
        c.drawPath(path, ToonMath.makeStroke(ToonMath.INK, 1.5f))
    }
}
