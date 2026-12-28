package com.example.toon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

/**
 * Vector illustrations for the 17 new animals (from animal poster) and
 * 10 brackishwater fish (Molly, Figure Eight Puffer, Archerfish, Scat, Mono,
 * Green Chromide, Mudskipper, Four-eyed Butterflyfish, Bumblebee Goby, Toadfish).
 */
object ToonAnimalsAndBrackish {
    private val K = Color.parseColor("#24100f")
    private fun c(hex: String) = Color.parseColor(hex)

    val NEW_ANIMAL_IDS = setOf(
        "kuda", "keledai", "singa", "macan_tutul", "serigala", "rusa",
        "beruang_kutub", "panda", "burung_beo", "kalkun", "penguin",
        "buaya", "katak", "kura_kura", "hiu", "orca", "gurita"
    )

    val BRACKISH_FISH_IDS = setOf(
        "molly", "buntal_8", "sumpit", "kitang", "mono",
        "chromide", "tembakul", "kepe_empat", "gobi_lebah", "kodok_laut"
    )

    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private fun shaderFill(shader: Shader) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.shader = shader
    }

    private fun stroke(color: Int, w: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        this.color = color
        strokeWidth = w
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun oval(g: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, col: Int, rotDeg: Float = 0f, sw: Float = 4.5f) {
        g.save()
        g.translate(cx, cy)
        if (rotDeg != 0f) g.rotate(rotDeg)
        val rf = RectF(-rx, -ry, rx, ry)
        g.drawOval(rf, fill(col))
        if (sw >= 3.5f && rx >= 24f && ry >= 14f) {
            g.drawOval(
                RectF(-rx * 0.55f, -ry * 0.72f, rx * 0.45f, -ry * 0.28f),
                fill(Color.argb(54, 255, 252, 240))
            )
        }
        if (sw > 0f) g.drawOval(rf, stroke(K, sw))
        g.restore()
    }

    private fun circ(g: Canvas, cx: Float, cy: Float, r: Float, col: Int, sw: Float = 4.5f) {
        g.drawCircle(cx, cy, max(0f, r), fill(col))
        if (sw >= 3.5f && r >= 22f) {
            g.drawOval(
                RectF(cx - r * 0.48f, cy - r * 0.74f, cx + r * 0.24f, cy - r * 0.34f),
                fill(Color.argb(50, 255, 252, 240))
            )
        }
        if (sw > 0f) g.drawCircle(cx, cy, max(0f, r), stroke(K, sw))
    }

    private fun line(g: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, col: Int, w: Float) {
        g.drawLine(x1, y1, x2, y2, stroke(col, w))
    }

    private fun poly(g: Canvas, pts: List<Pair<Float, Float>>, fillCol: Int?, strokeCol: Int? = K, sw: Float = 4.5f) {
        if (pts.size < 2) return
        val p = Path()
        p.moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) p.lineTo(pts[i].first, pts[i].second)
        p.close()
        if (fillCol != null) g.drawPath(p, fill(fillCol))
        if (strokeCol != null && sw > 0f) g.drawPath(p, stroke(strokeCol, sw))
    }

    private fun drawEye(g: Canvas, x: Float, y: Float, r: Float, ex: String, t: Float, side: Int = 1, seed: Float = 0f) {
        val blink = ((t + seed * 0.41f) % 3.6f) < 0.13f || ex == "tidur"
        when {
            ex == "senang" || ex == "ketawa" -> {
                g.drawArc(RectF(x - r * 1.45f, y - r * 0.85f, x + r * 1.45f, y + r * 1.45f), 192f, 156f, false, stroke(K, 4.2f))
                // Cute rosy cheek blush
                g.drawOval(RectF(x - r * 1.35f, y + r * 0.9f, x + r * 1.35f, y + r * 2.1f), fill(Color.argb(120, 255, 118, 138)))
            }
            blink -> line(g, x - r * 1.25f, y + 0.5f, x + r * 1.25f, y + 0.5f, K, 4f)
            ex == "kaget" || ex == "takut" -> {
                val jit = if (ex == "takut") sin(t * 28f + seed) * 1.1f else 0f
                val rr = r * 1.45f
                circ(g, x, y, rr, Color.WHITE, 2.8f)
                circ(g, x + jit, y + jit * 0.5f, max(1.8f, r * (if (ex == "takut") 0.55f else 0.72f)), K, 0f)
                circ(g, x + r * 0.35f, y - r * 0.35f, max(1.2f, r * 0.25f), Color.WHITE, 0f)
            }
            ex == "marah" -> {
                circ(g, x, y, r * 1.12f, Color.WHITE, 2.5f)
                circ(g, x + side * 0.5f, y + 0.5f, r * 0.68f, K, 0f)
                circ(g, x + r * 0.3f, y - r * 0.3f, max(1.2f, r * 0.24f), Color.WHITE, 0f)
            }
            ex == "berpikir" -> {
                circ(g, x, y, r * 1.1f, Color.WHITE, 2.2f)
                circ(g, x + r * 0.25f, y - r * 0.35f, r * 0.65f, K, 0f)
            }
            else -> {
                circ(g, x, y, r, K, 0f)
                circ(g, x + r * 0.3f, y - r * 0.3f, max(1.5f, r * 0.35f), Color.WHITE, 0f)
            }
        }
        // Expressive eyebrows
        when (ex) {
            "marah" -> line(g, x - side * 9.5f, y - r - 6.5f, x + side * 7f, y - r - 0.5f, K, 4.4f)
            "sedih" -> {
                line(g, x - side * 8.5f, y - r - 0.5f, x + side * 8f, y - r - 6.5f, K, 4f)
                val drop = ((t * 0.85f + seed) % 1f) * 16f
                g.drawOval(RectF(x - 3.2f, y + r + 2f + drop, x + 3.2f, y + r + 11f + drop), fill(c("#5cc8ff")))
            }
            "takut" -> line(g, x - side * 8f, y - r - 3f, x + side * 8f, y - r - 8.5f, K, 3.8f)
            "kaget" -> g.drawArc(RectF(x - r * 1.2f, y - r * 2.6f, x + r * 1.2f, y - r * 1.1f), 195f, 150f, false, stroke(K, 3.4f))
            "bingung" -> {
                if (side >= 0) g.drawArc(RectF(x - r * 1.2f, y - r * 2.7f, x + r * 1.2f, y - r * 1.2f), 195f, 150f, false, stroke(K, 3.4f))
                else line(g, x - 7f, y - r - 3f, x + 7f, y - r - 2f, K, 3.6f)
            }
            "berpikir" -> {
                if (side >= 0) line(g, x - 7f, y - r - 6f, x + 7f, y - r - 7f, K, 3.6f)
                else line(g, x - 7f, y - r - 2f, x + 7f, y - r - 3f, K, 3.6f)
            }
            "datar" -> line(g, x - 8f, y - r - 3f, x + 8f, y - r - 3f, K, 3.8f)
        }
    }

    private fun drawAnimalExtras(g: Canvas, x: Float, y: Float, ex: String, t: Float, seed: Float) {
        if (ex == "tidur") {
            val zp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c("#d8ecff")
                textSize = 16f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val zpStroke = Paint(zp).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
                color = K
            }
            for (k in 0..1) {
                val u = ((t * 0.7f + k * 0.5f + seed) % 1f)
                val zx = x + u * 20f
                val zy = y - u * 28f
                zp.alpha = ((1f - u) * 255).toInt().coerceIn(0, 255)
                zpStroke.alpha = zp.alpha
                g.drawText("Z", zx, zy, zpStroke)
                g.drawText("Z", zx, zy, zp)
            }
        } else if (ex == "takut" || ex == "marah") {
            val drop = (t * 28f) % 14f
            g.drawOval(RectF(x - 4f, y + drop, x + 4f, y + 12f + drop), fill(c("#8fdcff")))
            g.drawOval(RectF(x - 4f, y + drop, x + 4f, y + 12f + drop), stroke(K, 1.5f))
        }
    }

    // =========================================================================
    // 17 NEW ANIMALS
    // =========================================================================
    fun drawNewAnimal(
        g: Canvas,
        jenis: String,
        spec: AnimalSpec,
        t: Float,
        charX: Float,
        act: String,
        ex: String,
        walking: Boolean
    ) {
        val pace = if (act == "kabur") 15f else 9.5f
        val sw = if (walking || act == "kabur") sin(t * pace + charX) * 14f else 0f
        val walkLift = if (walking || act == "kabur") -abs(sin(t * pace + charX)) * 8f else 0f
        val hop = when {
            act == "senang" || ex == "senang" || ex == "ketawa" -> -abs(sin(t * 7f + charX)) * 18f
            ex == "kaget" -> -abs(sin(t * 14f)) * 10f
            ex == "sedih" -> 5f + sin(t * 1.8f + charX) * 1.5f
            else -> sin(t * 2.8f + charX) * 2.5f
        } + walkLift
        val talk = if (act == "bicara" || ex == "ketawa") abs(sin(t * 11f)) * 7f else 0f
        val breath = sin(t * 2.4f + charX * 1.7f) * 0.025f
        val tilt = when (ex) {
            "marah" -> sin(t * 22f) * 2.2f
            "takut" -> sin(t * 28f) * 1.8f
            "bingung" -> 4.5f + sin(t * 2f) * 2f
            "sedih" -> -3f
            "senang", "ketawa" -> sin(t * 6f + charX) * 3.5f
            else -> sin(t * 1.7f + charX) * 1.8f
        }

        g.save()
        g.scale(spec.size, spec.size)
        g.scale(1f - breath * 0.6f, 1f + breath)
        g.rotate(tilt)
        when (jenis) {
            "kuda" -> drawEquine(g, c("#8b4a26"), c("#231814"), false, sw, hop, t, ex, talk)
            "keledai" -> drawEquine(g, c("#8c8378"), c("#463f38"), true, sw, hop, t, ex, talk)
            "singa" -> drawLion(g, sw, hop, t, ex, talk)
            "macan_tutul" -> drawLeopard(g, sw, hop, t, ex, talk)
            "serigala" -> drawWolf(g, sw, hop, t, ex, talk)
            "rusa" -> drawDeer(g, sw, hop, t, ex, talk)
            "beruang_kutub" -> drawBear(g, c("#f2f0ea"), c("#dcd8ce"), false, sw, hop, t, ex, talk)
            "panda" -> drawBear(g, c("#f4f4f2"), c("#1f2024"), true, sw, hop, t, ex, talk)
            "burung_beo" -> drawParrot(g, hop, t, ex, talk)
            "kalkun" -> drawTurkey(g, sw, hop, t, ex, talk)
            "penguin" -> drawPenguin(g, sw, hop, t, ex, talk)
            "buaya" -> drawCroc(g, sw, hop, t, ex, talk)
            "katak" -> drawFrog(g, hop, t, ex, talk)
            "kura_kura" -> drawTortoise(g, sw, hop, t, ex, talk)
            "hiu" -> drawShark(g, t, charX, ex, talk)
            "orca" -> drawOrca(g, t, charX, ex, talk)
            "gurita" -> drawOctopus(g, t, charX, ex, talk)
        }
        drawAnimalExtras(g, 56f, -138f, ex, t, charX)
        g.restore()
    }

    private fun drawFourLegs(g: Canvas, xs: FloatArray, yTop: Float, col: Int, sw: Float, hop: Float, hoofCol: Int? = null) {
        xs.forEachIndexed { i, x ->
            val dx = if (i % 2 == 1) sw else -sw
            val midX = x + dx * 0.45f + (if (dx > 0f) 4f else -3f)
            val midY = (yTop + hop - 4f) * 0.5f
            val liftY = -4f - max(0f, abs(dx) - 4f) * 0.6f
            val legP = Path().apply {
                moveTo(x, yTop + hop)
                lineTo(midX, midY)
                lineTo(x + dx, liftY)
            }
            g.drawPath(legP, stroke(K, 14f))
            g.drawPath(legP, stroke(col, 7f))
            if (hoofCol != null) {
                g.drawRect(RectF(x + dx - 5f, liftY - 5f, x + dx + 8f, liftY + 3f), fill(hoofCol))
            }
        }
    }

    private fun drawEquine(g: Canvas, body: Int, mane: Int, isDonkey: Boolean, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        drawFourLegs(g, floatArrayOf(-44f, -22f, 20f, 40f), -66f, body, sw, hop, c("#2a221c"))
        g.translate(0f, hop)
        // Flowing tail
        val tail = Path().apply {
            moveTo(-58f, -84f)
            quadTo(-88f, -72f, -86f + sin(t * 4f) * 6f, -34f)
            quadTo(-70f, -52f, -56f, -72f)
            close()
        }
        g.drawPath(tail, fill(mane))
        g.drawPath(tail, stroke(K, 3.8f))
        oval(g, 0f, -76f, 62f, 32f, body)
        // Neck & mane
        poly(g, listOf(30f to -88f, 64f to -146f, 84f to -134f, 54f to -70f), body, K, 4.5f)
        poly(g, listOf(28f to -94f, 58f to -148f, 44f to -150f, 18f to -102f), mane, K, 3.5f)
        // Ears
        if (isDonkey) {
            oval(g, 52f, -168f, 7f, 24f, body, -18f, 4f)
            oval(g, 66f, -170f, 7f, 24f, body, 8f, 4f)
        } else {
            poly(g, listOf(56f to -146f, 60f to -168f, 69f to -146f), body, K, 4f)
            poly(g, listOf(66f to -146f, 73f to -166f, 78f to -144f), body, K, 4f)
        }
        // Head & muzzle
        oval(g, 76f, -132f, 30f, 18f, body, 22f)
        oval(g, 96f, -121f, 13f, 11f, if (isDonkey) c("#e8e2d8") else c("#3a281e"), 10f, 3.5f)
        drawEye(g, 76f, -137f, 4.8f, ex, t)
        if (talk > 0.5f) oval(g, 96f, -114f, 6f, 2f + talk * 0.6f, c("#6a1018"), 0f, 0f)
    }

    private fun drawLion(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        drawFourLegs(g, floatArrayOf(-44f, -20f, 20f, 42f), -60f, c("#d69a3f"), sw, hop)
        g.translate(0f, hop)
        val tail = Path().apply {
            moveTo(-58f, -74f)
            quadTo(-90f, -66f, -92f, -92f + sin(t * 4f) * 8f)
        }
        g.drawPath(tail, stroke(K, 8f))
        g.drawPath(tail, stroke(c("#d69a3f"), 4f))
        oval(g, -92f, -94f + sin(t * 4f) * 8f, 9f, 6f, c("#6e3f1a"), 20f, 3f)
        oval(g, 0f, -72f, 60f, 32f, c("#d69a3f"))
        // Fluffy golden-brown mane
        g.translate(54f, -106f)
        circ(g, 0f, 0f, 46f, c("#7a441a"), 5f)
        circ(g, 2f, -4f, 32f, c("#e0a64c"), 4f)
        circ(g, -22f, -28f, 11f, c("#d69a3f"), 4f)
        circ(g, 22f, -28f, 11f, c("#d69a3f"), 4f)
        oval(g, 0f, 12f, 16f, 11f, c("#f8e0b8"), 0f, 2.5f)
        circ(g, 0f, 5f, 5.5f, c("#3a2216"), 0f)
        drawEye(g, -12f, -7f, 4.6f, ex, t, -1)
        drawEye(g, 12f, -7f, 4.6f, ex, t, 1)
        if (talk > 0.5f) oval(g, 0f, 19f, 7f, 2f + talk * 0.6f, c("#6a1018"), 0f, 0f)
    }

    private fun drawLeopard(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        val gold = c("#dfb058")
        drawFourLegs(g, floatArrayOf(-44f, -20f, 18f, 42f), -56f, gold, sw, hop)
        g.translate(0f, hop)
        val tail = Path().apply { moveTo(-56f, -68f); quadTo(-86f, -58f, -92f, -86f + sin(t * 5f) * 6f) }
        g.drawPath(tail, stroke(K, 9f))
        g.drawPath(tail, stroke(gold, 5f))
        oval(g, 0f, -68f, 60f, 29f, gold)
        // Rosette spots
        for ((sx, sy) in listOf(-32f to -72f, -10f to -82f, 10f to -64f, 28f to -78f, -18f to -54f, 24f to -56f)) {
            circ(g, sx, sy, 5.5f, c("#3a2614"), 0f)
            circ(g, sx + 1f, sy + 1f, 2.4f, c("#b5762e"), 0f)
        }
        g.translate(54f, -96f)
        circ(g, -22f, -24f, 10f, gold, 4f)
        circ(g, 20f, -24f, 10f, gold, 4f)
        circ(g, 0f, 0f, 30f, gold, 4.5f)
        oval(g, 2f, 10f, 14f, 9f, c("#f8ebd0"), 0f, 2f)
        circ(g, 2f, 4f, 4.5f, c("#2a1a12"), 0f)
        drawEye(g, -10f, -6f, 4.5f, ex, t, -1)
        drawEye(g, 13f, -6f, 4.5f, ex, t, 1)
        if (talk > 0.5f) oval(g, 2f, 17f, 6f, 2f + talk * 0.5f, c("#6a1018"), 0f, 0f)
    }

    private fun drawWolf(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        val grey = c("#80837f")
        drawFourLegs(g, floatArrayOf(-42f, -20f, 18f, 40f), -60f, grey, sw, hop)
        g.translate(0f, hop)
        oval(g, -74f, -72f + sin(t * 4f) * 4f, 22f, 10f, grey, -26f, 4f)
        oval(g, 0f, -70f, 58f, 30f, grey)
        oval(g, 6f, -54f, 40f, 14f, c("#e6e6e2"), 0f, 0f)
        g.translate(54f, -104f)
        poly(g, listOf(-22f to -14f, -16f to -46f, -2f to -24f), grey, K, 4f)
        poly(g, listOf(8f to -20f, 18f to -46f, 24f to -12f), grey, K, 4f)
        circ(g, 0f, 0f, 30f, grey, 4.5f)
        oval(g, 28f, 6f, 18f, 10f, c("#e6e6e2"), 4f, 3.8f)
        circ(g, 43f, 4f, 5f, K, 0f)
        drawEye(g, 12f, -8f, 4.6f, ex, t)
        if (talk > 0.5f) oval(g, 30f, 13f, 6f, 2f + talk * 0.5f, c("#6a1018"), 0f, 0f)
    }

    private fun drawDeer(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        val brown = c("#a27246")
        drawFourLegs(g, floatArrayOf(-40f, -20f, 16f, 36f), -66f, brown, sw, hop, c("#2c221c"))
        g.translate(0f, hop)
        oval(g, -54f, -84f, 10f, 8f, c("#f4f0e8"), -20f, 3f)
        oval(g, 0f, -76f, 54f, 28f, brown)
        // Neck & head
        poly(g, listOf(28f to -86f, 52f to -142f, 68f to -136f, 52f to -70f), brown, K, 4.2f)
        // Antlers
        val antlerP = stroke(c("#5e462e"), 4.2f)
        for (d in intArrayOf(-1, 1)) {
            val ax = 60f + d * 8f
            g.drawLine(ax, -152f, ax + d * 14f, -196f, antlerP)
            g.drawLine(ax + d * 6f, -172f, ax + d * 24f, -182f, antlerP)
            g.drawLine(ax + d * 9f, -184f, ax - d * 2f, -198f, antlerP)
        }
        oval(g, 72f, -138f, 26f, 15f, brown, 18f)
        circ(g, 94f, -131f, 5f, c("#241812"), 0f)
        drawEye(g, 72f, -142f, 4.5f, ex, t)
        if (talk > 0.5f) oval(g, 88f, -125f, 5f, 2f + talk * 0.5f, c("#6a1018"), 0f, 0f)
    }

    private fun drawBear(g: Canvas, body: Int, accent: Int, isPanda: Boolean, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        drawFourLegs(g, floatArrayOf(-44f, -18f, 18f, 42f), -56f, accent, sw, hop)
        g.translate(0f, hop)
        oval(g, 0f, -68f, 62f, 38f, body)
        if (isPanda) {
            // Black shoulder saddle band
            oval(g, 32f, -72f, 24f, 36f, accent, 8f, 3.5f)
        }
        g.translate(50f, -104f)
        circ(g, -22f, -28f, 11f, accent, 4f)
        circ(g, 20f, -28f, 11f, accent, 4f)
        circ(g, 0f, 0f, 34f, body, 4.5f)
        if (isPanda) {
            oval(g, -13f, -5f, 10f, 8f, accent, -18f, 0f)
            oval(g, 13f, -5f, 10f, 8f, accent, 18f, 0f)
            drawEye(g, -12f, -6f, 4f, ex, t, -1)
            drawEye(g, 12f, -6f, 4f, ex, t, 1)
            // Make panda eye highlights visible
            if (ex !in setOf("senang", "ketawa", "tidur")) {
                circ(g, -11f, -6f, 2.5f, Color.WHITE, 0f)
                circ(g, 13f, -6f, 2.5f, Color.WHITE, 0f)
            }
        } else {
            drawEye(g, -11f, -6f, 4.4f, ex, t, -1)
            drawEye(g, 12f, -6f, 4.4f, ex, t, 1)
        }
        oval(g, 0f, 12f, 14f, 10f, c("#f8f4ee"), 0f, 2.5f)
        circ(g, 0f, 7f, 5.5f, c("#221c1a"), 0f)
        if (talk > 0.5f) oval(g, 0f, 18f, 6f, 2f + talk * 0.5f, c("#6a1018"), 0f, 0f)
    }

    private fun drawParrot(g: Canvas, hop: Float, t: Float, ex: String, talk: Float) {
        g.translate(0f, hop)
        // Feet
        line(g, -8f, -12f, -12f, -2f, c("#4a4a4a"), 5f)
        line(g, 10f, -12f, 14f, -2f, c("#4a4a4a"), 5f)
        // Long red tail
        poly(g, listOf(-26f to -54f, -46f to 2f, -14f to -8f, -10f to -54f), c("#c82624"), K, 4f)
        // Body
        oval(g, 0f, -72f, 34f, 48f, c("#e02b2b"), 14f)
        // Colorful macaw wing (yellow + blue + green)
        oval(g, -6f, -66f, 20f, 32f, c("#26a04a"), 18f, 3.8f)
        oval(g, -12f, -52f, 14f, 22f, c("#2c68c8"), 18f, 3f)
        oval(g, 2f, -84f, 15f, 14f, c("#f4d028"), 14f, 3f)
        // Head & curved white/black beak
        circ(g, 12f, -126f, 24f, c("#e02b2b"), 4.2f)
        oval(g, 18f, -124f, 12f, 9f, Color.WHITE, 0f, 1.5f)
        poly(g, listOf(28f to -130f, 48f to -120f, 36f to -106f, 24f to -118f), c("#f4ece0"), K, 3.5f)
        poly(g, listOf(26f to -118f, 36f to -114f, 28f to -104f + talk), c("#222020"), K, 3f)
        drawEye(g, 18f, -126f, 4.2f, ex, t)
    }

    private fun drawTurkey(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        line(g, -10f, -34f + hop, -10f + sw, -2f, c("#8c6a4a"), 5.5f)
        line(g, 10f, -34f + hop, 10f - sw, -2f, c("#8c6a4a"), 5.5f)
        g.translate(0f, hop)
        // Big fanned tail feathers
        for (i in -4..4) {
            g.save()
            g.translate(-22f, -68f)
            g.rotate(i * 15f - 28f)
            oval(g, 0f, -54f, 13f, 38f, if (i % 2 == 0) c("#5e4230") else c("#9c6c40"), 0f, 3f)
            oval(g, 0f, -84f, 9f, 6f, c("#e8d4b0"), 0f, 0f)
            g.restore()
        }
        oval(g, 4f, -64f, 42f, 34f, c("#4a362a"))
        // Neck & red wattle head
        line(g, 32f, -78f, 44f, -118f, K, 16f)
        line(g, 32f, -78f, 44f, -118f, c("#c83830"), 9f)
        circ(g, 44f, -122f, 16f, c("#c83830"), 3.8f)
        oval(g, 52f, -108f, 5f, 12f, c("#e02820"), 12f, 2f)
        poly(g, listOf(56f to -124f, 72f to -118f + talk, 56f to -114f), c("#f2a820"), K, 3f)
        drawEye(g, 48f, -125f, 3.8f, ex, t)
    }

    private fun drawPenguin(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        oval(g, -14f + sw * 0.5f, -4f, 14f, 6f, c("#f08a20"), 0f, 3f)
        oval(g, 14f - sw * 0.5f, -4f, 14f, 6f, c("#f08a20"), 0f, 3f)
        g.translate(0f, hop)
        oval(g, 0f, -68f, 38f, 62f, c("#1e242e"))
        oval(g, 4f, -62f, 25f, 46f, c("#f4f6f8"), 0f, 0f)
        // Flippers
        oval(g, -38f, -64f, 11f, 34f, c("#1e242e"), 22f + sin(t * 5f) * 6f, 3.5f)
        oval(g, 38f, -64f, 11f, 34f, c("#1e242e"), -22f - sin(t * 5f) * 6f, 3.5f)
        circ(g, 0f, -122f, 26f, c("#1e242e"), 4.2f)
        oval(g, 4f, -118f, 16f, 15f, c("#f4f6f8"), 0f, 0f)
        poly(g, listOf(14f to -120f, 36f to -114f + talk, 14f to -110f), c("#f08a20"), K, 3f)
        drawEye(g, 6f, -124f, 4.2f, ex, t)
    }

    private fun drawCroc(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        drawFourLegs(g, floatArrayOf(-38f, -10f, 18f, 42f), -26f, c("#3b5a46"), sw * 0.6f, hop * 0.5f)
        g.translate(0f, hop * 0.5f)
        // Long ridged tail
        poly(g, listOf(-56f to -30f, -116f to -20f + sin(t * 3f) * 6f, -52f to -12f), c("#355240"), K, 4f)
        oval(g, 0f, -26f, 64f, 20f, c("#3f5a4a"))
        // Back scutes
        for (x in -38..36 step 16) {
            poly(g, listOf(x.toFloat() - 6f to -42f, x.toFloat() to -54f, x.toFloat() + 6f to -42f), c("#2c4234"), K, 2.5f)
        }
        // Long snout & teeth
        oval(g, 76f, -28f, 34f, 14f, c("#466452"), 0f, 4f)
        poly(g, listOf(84f to -22f, 114f to -16f + talk, 72f to -16f), c("#5d7d68"), K, 3.5f)
        for (tx in 76..104 step 10) {
            poly(g, listOf(tx.toFloat() to -20f, tx + 3f to -13f, tx + 6f to -20f), Color.WHITE, K, 1.4f)
        }
        circ(g, 56f, -42f, 9f, c("#466452"), 3.5f)
        drawEye(g, 58f, -43f, 4f, ex, t)
    }

    private fun drawFrog(g: Canvas, hop: Float, t: Float, ex: String, talk: Float) {
        g.translate(0f, hop)
        // Bent hind legs
        oval(g, -30f, -20f, 22f, 14f, c("#6a8c3c"), -28f, 4f)
        line(g, -34f, -12f, -48f, -2f, c("#5c7e32"), 8f)
        line(g, 18f, -16f, 28f, -2f, c("#5c7e32"), 8f)
        // Plump body
        oval(g, 0f, -34f, 42f, 28f, c("#7ba044"))
        oval(g, 8f, -22f, 28f, 13f, c("#d8d898"), 0f, 0f)
        // Bulging eyes on top
        circ(g, -10f, -64f, 14f, c("#7ba044"), 4f)
        circ(g, 18f, -64f, 14f, c("#7ba044"), 4f)
        circ(g, -10f, -64f, 8f, c("#f4d040"), 2f)
        circ(g, 18f, -64f, 8f, c("#f4d040"), 2f)
        drawEye(g, -9f, -64f, 4.2f, ex, t, -1)
        drawEye(g, 19f, -64f, 4.2f, ex, t, 1)
        if (talk > 0.5f) oval(g, 18f, -38f, 14f, 3f + talk * 0.6f, c("#a82c2c"), 0f, 0f)
        else line(g, 0f, -38f, 36f, -40f, K, 3.5f)
    }

    private fun drawTortoise(g: Canvas, sw: Float, hop: Float, t: Float, ex: String, talk: Float) {
        drawFourLegs(g, floatArrayOf(-38f, -14f, 14f, 38f), -22f, c("#a88c52"), sw * 0.4f, 0f)
        g.translate(0f, hop * 0.4f)
        // Domed patterned shell
        val shell = Path().apply {
            moveTo(-58f, -22f)
            cubicTo(-56f, -86f, 56f, -86f, 58f, -22f)
            close()
        }
        g.drawPath(shell, fill(c("#8c6b32")))
        g.save()
        g.clipPath(shell)
        for (px in -32..32 step 26) {
            oval(g, px.toFloat(), -48f, 14f, 12f, c("#4a381a"), 0f, 2f)
        }
        g.restore()
        g.drawPath(shell, stroke(K, 5f))
        oval(g, 0f, -20f, 60f, 9f, c("#c8a862"), 0f, 4f)
        // Head sticking out
        line(g, 52f, -28f, 76f, -44f, K, 20f)
        line(g, 52f, -28f, 76f, -44f, c("#a88c52"), 12f)
        oval(g, 80f, -48f, 16f, 13f, c("#a88c52"))
        drawEye(g, 83f, -51f, 3.8f, ex, t)
        if (talk > 0.5f) oval(g, 92f, -44f, 4f, 2f + talk * 0.4f, c("#6a1018"), 0f, 0f)
    }

    private fun drawShark(g: Canvas, t: Float, charX: Float, ex: String, talk: Float) {
        val w = sin(t * 5f + charX) * 10f
        g.translate(0f, -72f + sin(t * 2.5f + charX) * 6f)
        // Tail fin
        poly(g, listOf(-68f to 0f, -112f to -42f + w, -92f to 0f, -108f to 34f + w), c("#5d7484"), K, 4f)
        // Dorsal fin
        poly(g, listOf(-12f to -28f, -34f to -78f, 22f to -28f), c("#546a7a"), K, 4f)
        // Torpedo body
        val body = Path().apply {
            moveTo(96f, 4f)
            cubicTo(62f, -34f, -24f, -38f, -78f, -2f)
            cubicTo(-32f, 30f, 46f, 28f, 96f, 4f)
            close()
        }
        g.drawPath(body, shaderFill(LinearGradient(0f, -34f, 0f, 28f, c("#4a6272"), c("#f2f4f6"), Shader.TileMode.CLAMP)))
        g.drawPath(body, stroke(K, 4.5f))
        // Pectoral fin + gills
        poly(g, listOf(12f to 16f, -18f to 52f, 26f to 20f), c("#5d7484"), K, 4f)
        for (gx in 28..44 step 8) line(g, gx.toFloat(), -10f, gx - 2f, 10f, K, 2.5f)
        // Grinning teeth mouth
        poly(g, listOf(42f to 12f, 82f to 10f, 66f to 22f + talk * 0.5f), c("#9c2628"), K, 3f)
        for (tx in 48..74 step 7) line(g, tx.toFloat(), 12f, tx + 2f, 17f, Color.WHITE, 2.5f)
        drawEye(g, 62f, -8f, 4.5f, ex, t)
    }

    private fun drawOrca(g: Canvas, t: Float, charX: Float, ex: String, talk: Float) {
        val w = sin(t * 4.5f + charX) * 9f
        g.translate(0f, -76f + sin(t * 2.2f + charX) * 6f)
        val black = c("#181c22")
        // Tail flukes & tall dorsal
        poly(g, listOf(-68f to 0f, -112f to -30f + w, -94f to 0f, -110f to 30f + w), black, K, 4f)
        poly(g, listOf(-6f to -32f, -24f to -90f, 22f to -30f), black, K, 4f)
        // Body
        val body = Path().apply {
            moveTo(96f, 8f)
            cubicTo(72f, -44f, -28f, -42f, -82f, -2f)
            cubicTo(-34f, 36f, 52f, 38f, 96f, 8f)
            close()
        }
        g.drawPath(body, fill(black))
        g.drawPath(body, stroke(K, 4.5f))
        // Iconic white belly & eye patch
        oval(g, 18f, 22f, 56f, 13f, Color.WHITE, -4f, 0f)
        oval(g, 42f, -14f, 16f, 7f, Color.WHITE, -10f, 0f)
        // Flipper
        oval(g, 20f, 34f, 16f, 30f, black, -26f, 3.8f)
        drawEye(g, 66f, -6f, 4.5f, ex, t)
        if (talk > 0.5f) oval(g, 80f, 10f, 7f, 2f + talk * 0.5f, c("#9c2628"), 0f, 0f)
    }

    private fun drawOctopus(g: Canvas, t: Float, charX: Float, ex: String, talk: Float) {
        val bob = sin(t * 3f + charX) * 5f
        val red = c("#c43a30")
        g.translate(0f, bob)
        // 6 curling waving tentacles
        for (i in -2..3) {
            val bx = -38f + i * 15f
            val wave = sin(t * 4f + i * 0.9f) * 14f
            val p = Path().apply {
                moveTo(bx, -38f)
                cubicTo(bx + i * 10f, -18f, bx + wave + i * 14f, -2f, bx + wave * 0.8f + i * 18f, -14f)
            }
            g.drawPath(p, stroke(K, 17f))
            g.drawPath(p, stroke(red, 10f))
        }
        // Bulbous mantle head
        oval(g, 0f, -72f, 40f, 46f, red)
        oval(g, -12f, -90f, 9f, 16f, Color.argb(90, 255, 220, 210), 20f, 0f)
        drawEye(g, -14f, -54f, 5.5f, ex, t, -1)
        drawEye(g, 14f, -54f, 5.5f, ex, t, 1)
        if (talk > 0.5f) oval(g, 0f, -40f, 7f, 3f + talk * 0.6f, c("#6a1018"), 0f, 0f)
    }

    // =========================================================================
    // 10 NEW BRACKISHWATER FISH (Image 9)
    // =========================================================================
    fun drawBrackishFish(
        g: Canvas,
        id: String,
        spec: FishSpec,
        t: Float,
        charX: Float,
        act: String,
        ex: String,
        walking: Boolean
    ) {
        val L = spec.length
        val H = spec.height
        val speed = if (act == "kabur" || walking) 13f else 4.5f
        val wag = sin(t * speed + charX * 2f) * 8f

        g.save()
        g.translate(0f, -96f + sin(t * 2f + charX) * 6f)
        g.scale(if (charX > 0.3f) -0.82f else 0.82f, 0.82f)
        if (ex == "tidur") g.rotate(10f)

        // Tail fin
        val tailCol = spec.finColor
        poly(
            g,
            listOf(-L * 0.72f to -H * 0.25f, -L * 1.18f to -H * 0.75f + wag, -L * 1.05f to wag * 0.5f, -L * 1.18f to H * 0.75f + wag, -L * 0.72f to H * 0.25f),
            tailCol, K, 3.2f
        )

        // Special dorsal fins per species
        when (id) {
            "molly" -> poly(g, listOf(-L * 0.5f to -H * 0.72f, -L * 0.2f to -H * 1.75f, L * 0.32f to -H * 1.55f, L * 0.36f to -H * 0.75f), c("#ffa424"), K, 3f)
            "mono" -> {
                poly(g, listOf(-L * 0.4f to -H * 0.7f, 0f to -H * 1.55f, L * 0.3f to -H * 0.7f), c("#dce4e8"), K, 3f)
                poly(g, listOf(-L * 0.4f to H * 0.7f, 0f to H * 1.45f, L * 0.3f to H * 0.7f), c("#464e56"), K, 3f)
            }
            "tembakul" -> {
                oval(g, L * 0.1f, -H * 1.45f, 20f, 18f, c("#2a6c82"), -18f, 3f)
                oval(g, -L * 0.38f, -H * 1.1f, 36f, 10f, c("#2a6c82"), 0f, 3f)
            }
            "kitang", "chromide" -> poly(g, listOf(-L * 0.55f to -H * 0.65f, -L * 0.1f to -H * 1.25f, L * 0.32f to -H * 0.7f), spec.finColor, K, 3f)
            "gobi_lebah" -> oval(g, -L * 0.08f, -H * 0.95f, 22f, 10f, c("#222628"), 0f, 2.5f)
            else -> poly(g, listOf(-L * 0.35f to -H * 0.75f, 0f to -H * 1.22f, L * 0.25f to -H * 0.78f), spec.finColor, K, 2.8f)
        }

        // Body contour
        val bodyP = Path().apply {
            when (id) {
                "mono", "kepe_empat", "kitang" -> {
                    moveTo(L * 0.92f, 0f)
                    quadTo(L * 0.25f, -H * 1.22f, -L * 0.78f, 0f)
                    quadTo(L * 0.25f, H * 1.22f, L * 0.92f, 0f)
                }
                else -> {
                    moveTo(L * 0.95f, 0f)
                    cubicTo(L * 0.55f, -H * 1.05f, -L * 0.45f, -H * 0.95f, -L * 0.82f, -H * 0.2f)
                    lineTo(-L * 0.82f, H * 0.2f)
                    cubicTo(-L * 0.45f, H * 0.95f, L * 0.55f, H * 1.05f, L * 0.95f, 0f)
                }
            }
            close()
        }
        g.drawPath(bodyP, shaderFill(LinearGradient(0f, -H, 0f, H, spec.topColor, spec.bellyColor, Shader.TileMode.CLAMP)))

        // Distinctive species markings clipped to body
        g.save()
        g.clipPath(bodyP)
        when (id) {
            "molly" -> for (sx in -48..24 step 14) circ(g, sx.toFloat(), -18f + (sx % 3) * 4f, 2.5f, c("#fff4b0"), 0f)
            "buntal_8" -> {
                for ((x, y, rx, ry) in listOf(
                    floatArrayOf(-24f, -12f, 16f, 10f), floatArrayOf(8f, -18f, 18f, 11f),
                    floatArrayOf(34f, -10f, 14f, 9f), floatArrayOf(-6f, 4f, 14f, 8f)
                )) oval(g, x, y, rx, ry, c("#2a2c24"), 12f, 2.5f)
            }
            "sumpit" -> for (sx in floatArrayOf(-44f, -14f, 18f, 46f)) {
                oval(g, sx, -H * 0.48f, 10f, 15f, c("#1e2428"), 8f, 0f)
            }
            "kitang" -> for ((sx, sy) in listOf(
                -42f to -14f, -20f to -24f, 2f to -12f, 22f to -22f,
                -30f to 6f, -6f to 8f, 16f to 4f, 36f to -6f
            )) circ(g, sx, sy, 6.2f, c("#2c2418"), 0f)
            "mono" -> {
                g.drawRect(RectF(L * 0.35f, -H * 1.4f, L * 0.56f, H * 1.4f), fill(c("#1e2226")))
                g.drawRect(RectF(-L * 0.08f, -H * 1.4f, L * 0.14f, H * 1.4f), fill(c("#1e2226")))
            }
            "chromide" -> {
                oval(g, L * 0.1f, H * 0.6f, L * 0.55f, H * 0.55f, c("#d84438"), 0f, 0f)
                for (sx in -36..18 step 14) g.drawLine(sx.toFloat(), -H, sx.toFloat(), H * 0.3f, stroke(c("#486420"), 4f))
            }
            "tembakul" -> for (sx in -62..48 step 14) {
                circ(g, sx.toFloat(), -4f + ((sx * 7) % 10), 4.5f, c("#40c0d8"), 0f)
                circ(g, sx + 6f, 6f, 3.2f, c("#182c38"), 0f)
            }
            "kepe_empat" -> {
                g.drawRect(RectF(L * 0.42f, -H * 1.4f, L * 0.58f, H * 1.4f), fill(c("#222628")))
                circ(g, -L * 0.34f, -H * 0.25f, 14f, Color.WHITE, 0f)
                circ(g, -L * 0.34f, -H * 0.25f, 9.5f, c("#181c20"), 0f)
            }
            "gobi_lebah" -> for (bx in floatArrayOf(-38f, 0f, 34f)) {
                g.drawRect(RectF(bx - 12f, -H * 1.2f, bx + 12f, H * 1.2f), fill(c("#1a1e20")))
            }
            "kodok_laut" -> for ((sx, sy) in listOf(-40f to -8f, -12f to 4f, 16f to -10f, 38f to 6f, -24f to 10f)) {
                oval(g, sx, sy, 13f, 8f, c("#3c3224"), 15f, 0f)
            }
        }
        g.restore()
        g.drawPath(bodyP, stroke(K, 3.8f))

        // Pectoral fin
        oval(g, L * 0.14f, H * 0.22f, 14f, 8f, spec.finColor, 20f + wag * 0.8f, 2.4f)

        // Eye & expression
        val exX = L * 0.6f
        val exY = if (id == "tembakul") -H * 0.85f else -H * 0.22f
        if (id == "tembakul") circ(g, exX, exY, 10f, c("#4a6870"), 3f)
        if (ex == "tidur") {
            line(g, exX - 7f, exY, exX + 7f, exY, K, 3f)
        } else {
            circ(g, exX, exY, 7.2f, Color.WHITE, 2.4f)
            circ(g, exX + 2f, exY, 4f, K, 0f)
            circ(g, exX + 3.5f, exY - 2f, 1.5f, Color.WHITE, 0f)
        }

        // Mouth & whisker for toadfish
        val mouthOpen = if (act == "bicara" || ex == "ketawa") abs(sin(t * 9f)) * 6f else 0f
        if (mouthOpen > 0.5f) oval(g, L * 0.86f, 4f, 5f, 2f + mouthOpen * 0.7f, c("#8a2028"), 0f, 0f)
        else line(g, L * 0.76f, 4f, L * 0.94f, 2f, K, 2.8f)
        if (id == "kodok_laut") {
            line(g, L * 0.84f, 8f, L * 1.02f, 18f, K, 2.5f)
            line(g, L * 0.78f, 10f, L * 0.94f, 24f, K, 2.5f)
        }
        g.restore()
    }
}
