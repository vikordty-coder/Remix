package com.example.toon

import android.graphics.Bitmap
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
import kotlin.math.cos
import kotlin.math.sin

object ToonWorld {
    private val INK = ToonMath.INK
    private fun c(hex: String) = Color.parseColor(hex)
    private fun shaderFill(shader: Shader) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.shader = shader
    }

    // Simple bitmap sprite cache for static houses/trees to keep rendering silky smooth
    private val spriteCache = LinkedHashMap<String, Bitmap>(64, 0.75f, true)
    private const val MAX_CACHE = 48

    private fun cachedSprite(key: String, w: Int, h: Int, draw: (Canvas) -> Unit): Bitmap {
        spriteCache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        draw(Canvas(bmp))
        if (spriteCache.size >= MAX_CACHE) {
            val first = spriteCache.entries.firstOrNull()
            first?.let { spriteCache.remove(it.key) }
        }
        spriteCache[key] = bmp
        return bmp
    }

    fun clearCache() {
        spriteCache.clear()
    }

    fun drawSky(c: Canvas, w: Float, h: Float, hy: Float, tw: TimeWeatherSpec, t: Float) {
        ToonMath.drawVGradient(c, 0f, 0f, w, hy + 20f, tw.skyTop, tw.skyBottom)
        when (tw.effect) {
            "matahari" -> {
                val sx = w * 0.76f
                val sy = hy * 0.42f
                ToonMath.circ(c, sx, sy, 68f, ToonMath.withAlpha(c("#fff0a8"), 0.28f), null, 0f)
                ToonMath.circ(c, sx, sy, 42f, c("#ffdf6a"), null, 0f)
                ToonMath.circ(c, sx, sy, 34f, c("#fff6c8"), null, 0f)
            }
            "bulan", "bintang" -> {
                for (i in 0..38) {
                    val bx = ToonMath.rnd(i * 11 + 3) * w
                    val by = ToonMath.rnd(i * 7 + 5) * hy * 0.85f
                    val pulse = 0.45f + 0.55f * sin(t * 2.5f + i)
                    ToonMath.circ(c, bx, by, 1.5f + (i % 3) * 0.7f, ToonMath.withAlpha(Color.WHITE, pulse), null, 0f)
                }
                if (tw.effect == "bulan") {
                    ToonMath.circ(c, w * 0.78f, hy * 0.34f, 44f, ToonMath.withAlpha(c("#d8e8ff"), 0.22f), null, 0f)
                    ToonMath.circ(c, w * 0.78f, hy * 0.34f, 30f, c("#f4f6d8"), null, 0f)
                }
            }
            "pelangi" -> {
                val colors = listOf("#ff5449", "#ff9f2e", "#ffd21a", "#2fe08b", "#4fd1ff", "#8e6aff")
                val cx = w * 0.5f; val cy = hy * 1.02f
                colors.forEachIndexed { idx, hex ->
                    val r = w * 0.58f - idx * 14f
                    c.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), 180f, 180f, false,
                        ToonMath.makeStroke(ToonMath.withAlpha(c(hex), 0.55f), 12f, false))
                }
            }
        }
        // Soft drifting clouds
        if (tw.effect != "tengah_malam") {
            val cloudAlpha = if (tw.effect == "mendung" || tw.effect == "hujan") 0.72f else 0.82f
            val cloudColor = if (tw.effect == "mendung" || tw.effect == "hujan") c("#788692") else Color.WHITE
            for (i in 0..4) {
                val cx = ((ToonMath.rnd(i * 19 + 1) * (w + 260f) + t * (10f + i * 3f)) % (w + 260f)) - 130f
                val cy = hy * (0.18f + ToonMath.rnd(i * 23) * 0.45f)
                val sc = 0.7f + ToonMath.rnd(i * 13) * 0.7f
                ToonMath.oval(c, cx, cy, 52f * sc, 22f * sc, ToonMath.withAlpha(cloudColor, cloudAlpha), null, 0f)
                ToonMath.oval(c, cx - 28f * sc, cy + 6f * sc, 32f * sc, 16f * sc, ToonMath.withAlpha(cloudColor, cloudAlpha), null, 0f)
                ToonMath.oval(c, cx + 28f * sc, cy + 6f * sc, 36f * sc, 18f * sc, ToonMath.withAlpha(cloudColor, cloudAlpha), null, 0f)
            }
        }
    }

    fun drawHorizon(c: Canvas, w: Float, h: Float, hy: Float, kind: String, tw: TimeWeatherSpec, t: Float) {
        val isNight = tw.id in setOf("malam", "tengah_malam", "maghrib")
        fun tint(col: Int) = if (isNight) ToonMath.colorMix(col, c("#101c3a"), 0.58f) else col

        when (kind) {
            "dinding", "kelas" -> {
                val wall = tint(if (kind == "kelas") c("#f0ebd8") else c("#e4d6c2"))
                ToonMath.rect(c, 0f, 0f, w, hy + 10f, wall, null, 0f)
                ToonMath.rect(c, 0f, hy - 54f, w, 64f, tint(c("#a87848")), INK, 2f)
                if (kind == "kelas") {
                    ToonMath.rect(c, w * 0.14f, hy * 0.28f, w * 0.72f, hy * 0.46f, c("#22583a"), c("#7a4a24"), 8f, 4f)
                    val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = ToonMath.withAlpha(Color.WHITE, 0.85f)
                        textSize = 22f
                        textAlign = Paint.Align.CENTER
                    }
                    c.drawText("A B C   1 + 2 = 3", w * 0.5f, hy * 0.54f, tp)
                } else {
                    // Window
                    ToonMath.rect(c, w * 0.6f, hy * 0.26f, w * 0.22f, hy * 0.38f, if (isNight) c("#1c2d5c") else c("#a8e8ff"), c("#7a4a24"), 6f, 2f)
                    ToonMath.line(c, w * 0.71f, hy * 0.26f, w * 0.71f, hy * 0.64f, c("#7a4a24"), 4f)
                    ToonMath.line(c, w * 0.6f, hy * 0.45f, w * 0.82f, hy * 0.45f, c("#7a4a24"), 4f)
                }
            }
            "dapur" -> {
                // Warm homey kitchen wall with ceramic backsplash, wall shelves, hanging utensils, hood & window
                ToonMath.rect(c, 0f, 0f, w, hy + 10f, tint(c("#fff7e6")), null, 0f)
                val tileTop = hy - 122f
                ToonMath.rect(c, 0f, tileTop, w, 132f, tint(c("#e2f1ef")), INK, 1.8f)
                val tileW = (w / 14f).coerceAtLeast(24f)
                var tx = 0f
                while (tx < w) {
                    ToonMath.line(c, tx, tileTop, tx, hy + 8f, tint(c("#b5d6d2")), 1.4f)
                    tx += tileW
                }
                var ty = tileTop + 26f
                while (ty < hy + 6f) {
                    ToonMath.line(c, 0f, ty, w, ty, tint(c("#b5d6d2")), 1.4f)
                    ty += 26f
                }
                // Warm kitchen counter ledge
                ToonMath.rect(c, 0f, hy - 22f, w, 32f, tint(c("#a87544")), INK, 2f)
                // Wall shelf with colorful spice jars
                ToonMath.rect(c, w * 0.08f, hy * 0.42f, w * 0.28f, 12f, tint(c("#8b5a2b")), INK, 2f, 2f)
                val jarCols = listOf(c("#ef4444"), c("#f59e0b"), c("#22c55e"), c("#e2e8f0"))
                jarCols.forEachIndexed { i, jc ->
                    val jx = w * 0.11f + i * (w * 0.06f)
                    ToonMath.rect(c, jx, hy * 0.42f - 28f, 20f, 28f, tint(jc), INK, 1.6f, 4f)
                    ToonMath.rect(c, jx - 2f, hy * 0.42f - 34f, 24f, 7f, tint(c("#6b4423")), INK, 1.4f, 2f)
                }
                // Hanging pan & spatula rail
                ToonMath.line(c, w * 0.40f, hy * 0.56f, w * 0.64f, hy * 0.56f, c("#475569"), 4f)
                ToonMath.line(c, w * 0.45f, hy * 0.56f, w * 0.45f, hy * 0.56f + 22f, c("#334155"), 2.5f)
                ToonMath.circ(c, w * 0.45f, hy * 0.56f + 36f, 15f, c("#1f2937"), INK, 1.8f)
                ToonMath.line(c, w * 0.52f, hy * 0.56f, w * 0.52f, hy * 0.56f + 34f, c("#94a3b8"), 3.2f)
                ToonMath.rect(c, w * 0.52f - 7f, hy * 0.56f + 30f, 14f, 14f, c("#94a3b8"), INK, 1.4f, 2f)
                ToonMath.line(c, w * 0.59f, hy * 0.56f, w * 0.59f, hy * 0.56f + 20f, c("#334155"), 2.5f)
                ToonMath.circ(c, w * 0.59f, hy * 0.56f + 32f, 12f, c("#374151"), INK, 1.6f)
                // Bright window with curtain
                val wx = w * 0.70f; val wy = hy * 0.24f; val ww = w * 0.22f; val wh = hy * 0.36f
                ToonMath.rect(c, wx, wy, ww, wh, if (isNight) c("#1e2954") else c("#bae6fd"), c("#7c4a21"), 6f, 3f)
                ToonMath.line(c, wx + ww * 0.5f, wy, wx + ww * 0.5f, wy + wh, c("#7c4a21"), 4f)
                ToonMath.line(c, wx, wy + wh * 0.5f, wx + ww, wy + wh * 0.5f, c("#7c4a21"), 4f)
                ToonMath.shape(c, listOf(wx - 4f to wy - 2f, wx + 22f to wy - 2f, wx + 8f to wy + wh + 6f, wx - 4f to wy + wh + 6f), tint(c("#fef08a")), INK, 1.4f)
                ToonMath.shape(c, listOf(wx + ww + 4f to wy - 2f, wx + ww - 22f to wy - 2f, wx + ww - 8f to wy + wh + 6f, wx + ww + 4f to wy + wh + 6f), tint(c("#fef08a")), INK, 1.4f)
            }
            "masjid" -> {
                // Peaceful emerald & cream mosque interior with mihrab arch, lattice windows, and swaying brass lantern
                ToonMath.rect(c, 0f, 0f, w, hy + 10f, tint(c("#f0fdf4")), null, 0f)
                // Emerald lower dado wall with gold trim
                ToonMath.rect(c, 0f, hy - 84f, w, 94f, tint(c("#065f46")), INK, 2f)
                ToonMath.rect(c, 0f, hy - 90f, w, 8f, tint(c("#eab308")), INK, 1.4f)
                // Arched Mihrab centerpiece
                val mx = w * 0.5f
                val mw = (w * 0.28f).coerceIn(110f, 220f)
                val mh = (hy * 0.72f).coerceIn(130f, 260f)
                ToonMath.rect(c, mx - mw * 0.5f, hy - mh * 0.65f, mw, mh * 0.65f + 8f, tint(c("#047857")), c("#eab308"), 3.2f)
                c.drawArc(RectF(mx - mw * 0.5f, hy - mh, mx + mw * 0.5f, hy - mh * 0.30f), 180f, 180f, true, ToonMath.makeFill(tint(c("#047857"))))
                c.drawArc(RectF(mx - mw * 0.5f, hy - mh, mx + mw * 0.5f, hy - mh * 0.30f), 180f, 180f, false, ToonMath.makeStroke(c("#eab308"), 3.2f))
                // Inner mihrab niche
                ToonMath.rect(c, mx - mw * 0.32f, hy - mh * 0.52f, mw * 0.64f, mh * 0.52f + 8f, tint(c("#064e3b")), c("#fde047"), 2f)
                c.drawArc(RectF(mx - mw * 0.32f, hy - mh * 0.80f, mx + mw * 0.32f, hy - mh * 0.24f), 180f, 180f, true, ToonMath.makeFill(tint(c("#064e3b"))))
                // Crescent emblem above mihrab
                ToonMath.circ(c, mx, hy - mh + 18f, 14f, c("#fde047"), null, 0f)
                ToonMath.circ(c, mx + 5f, hy - mh + 16f, 12f, tint(c("#047857")), null, 0f)
                // Side arched windows
                listOf(w * 0.16f, w * 0.84f).forEach { wx ->
                    val ww = (w * 0.12f).coerceIn(48f, 84f)
                    val wh = hy * 0.44f
                    ToonMath.rect(c, wx - ww * 0.5f, hy - wh * 0.72f - 42f, ww, wh * 0.72f, if (isNight) c("#1e3a5f") else c("#bae6fd"), c("#065f46"), 3f)
                    c.drawArc(RectF(wx - ww * 0.5f, hy - wh - 42f, wx + ww * 0.5f, hy - wh * 0.44f - 42f), 180f, 180f, true, ToonMath.makeFill(if (isNight) c("#1e3a5f") else c("#bae6fd")))
                    ToonMath.line(c, wx, hy - wh - 40f, wx, hy - 42f, c("#065f46"), 2.4f)
                    ToonMath.line(c, wx - ww * 0.5f, hy - wh * 0.44f - 42f, wx + ww * 0.5f, hy - wh * 0.44f - 42f, c("#065f46"), 2.4f)
                }
                // Gently swaying brass lantern chandelier
                val sw = sin(t * 1.6f) * 6f
                ToonMath.line(c, mx, 0f, mx + sw, hy * 0.24f, c("#ca8a04"), 3f)
                ToonMath.oval(c, mx + sw, hy * 0.28f, 16f, 20f, c("#fde047"), c("#92400e"), 2.2f)
                ToonMath.circ(c, mx + sw, hy * 0.28f, 34f, ToonMath.withAlpha(c("#fef08a"), 0.22f), null, 0f)
            }
            "kuburan" -> {
                // Misty spooky graveyard horizon with distant dark trees, moon halo & fog
                drawMountainLayer(c, w, hy - 8f, 108f, tint(c("#1e293b")), 14)
                ToonMath.circ(c, w * 0.76f, hy * 0.28f, 68f, ToonMath.withAlpha(c("#e0f2fe"), 0.14f), null, 0f)
                ToonMath.circ(c, w * 0.76f, hy * 0.28f, 34f, c("#f8fafc"), null, 0f)
                // Crooked distant cemetery fence
                for (fx in 0..(w.toInt()) step 34) {
                    val tilt = sin(fx * 0.1f) * 6f
                    ToonMath.line(c, fx.toFloat(), hy + 6f, fx + tilt, hy - 46f, tint(c("#0f172a")), 4f)
                }
                ToonMath.line(c, 0f, hy - 30f, w, hy - 30f, tint(c("#0f172a")), 3.5f)
                ToonMath.drawVGradient(c, 0f, hy - 70f, w, 90f, ToonMath.withAlpha(c("#cbd5e1"), 0f), ToonMath.withAlpha(c("#cbd5e1"), 0.28f))
            }
            "jembatan" -> {
                // Distant green river hills + sparkling water under a steel arch bridge
                drawMountainLayer(c, w, hy - 26f, 92f, tint(c("#4b8e58")), 19)
                ToonMath.drawVGradient(c, 0f, hy - 34f, w, 46f, tint(c("#38bdf8")), tint(c("#0369a1")))
                // Bridge arch truss overhead & railings along horizon
                c.drawArc(RectF(-w * 0.08f, hy - 188f, w * 1.08f, hy + 110f), 185f, 170f, false, ToonMath.makeStroke(tint(c("#cbd5e1")), 12f))
                c.drawArc(RectF(-w * 0.08f, hy - 188f, w * 1.08f, hy + 110f), 185f, 170f, false, ToonMath.makeStroke(INK, 2.4f))
                for (i in 1..11) {
                    val fx = w * (i / 12f)
                    val norm = (fx - w * 0.5f) / (w * 0.58f)
                    val archY = hy - 38f - (1f - norm * norm).coerceAtLeast(0f) * 144f
                    ToonMath.line(c, fx, hy + 6f, fx, archY, tint(c("#94a3b8")), 3.5f)
                }
                ToonMath.rect(c, 0f, hy - 42f, w, 8f, tint(c("#e2e8f0")), INK, 1.6f)
                ToonMath.rect(c, 0f, hy - 18f, w, 6f, tint(c("#94a3b8")), INK, 1.4f)
            }
            "atap" -> {
                // High rooftop vista overlooking village tiled roofs, swaying treetops & hills
                drawMountainLayer(c, w, hy - 34f, 118f, tint(c("#529972")), 21)
                for (i in 0..6) {
                    val hx = i * (w / 6f)
                    ToonMath.rimbunDaun(c, hx + 28f, hy - 18f, 38f, 26f, tint(c("#2f8540")), i + 9)
                    ToonMath.rect(c, hx - 22f, hy - 36f, 66f, 44f, tint(c("#f1e4d0")), INK, 1.5f)
                    ToonMath.shape(c, listOf(hx - 32f to hy - 34f, hx + 54f to hy - 34f, hx + 11f to hy - 66f), tint(c("#c2410c")), INK, 1.6f)
                }
                // Warm rooftop ridge line right at the horizon
                ToonMath.rect(c, 0f, hy - 6f, w, 14f, tint(c("#9a3412")), INK, 2f)
            }
            "balkon" -> {
                // 2nd-floor balcony vista with city/village skyline & crisp glass/iron balustrade
                drawMountainLayer(c, w, hy - 28f, 84f, tint(c("#60a5fa")), 23)
                for (i in 0..7) {
                    val bx = i * (w / 7f) - 6f
                    val bw = w / 7f + 8f
                    val bh = 46f + ToonMath.rnd(i * 19 + 4) * 98f
                    ToonMath.rect(c, bx, hy - bh, bw, bh + 8f, tint(ToonMath.shade(c("#64748b"), 0.85f + ToonMath.rnd(i) * 0.3f)), INK, 1.4f)
                    if (isNight) {
                        ToonMath.rect(c, bx + 12f, hy - bh + 18f, 10f, 12f, c("#fde047"), null, 0f)
                    }
                }
                // Glass/iron balcony railing
                ToonMath.rect(c, 0f, hy - 58f, w, 58f, ToonMath.withAlpha(c("#bae6fd"), 0.25f), null, 0f)
                ToonMath.rect(c, 0f, hy - 64f, w, 10f, tint(c("#334155")), INK, 2f)
                for (rx in 0..(w.toInt()) step 44) {
                    ToonMath.line(c, rx.toFloat(), hy - 56f, rx.toFloat(), hy + 4f, tint(c("#334155")), 4f)
                }
            }
            "teras_rumah" -> {
                // Warm cream Indonesian home porch wall, wooden door, curtained window & pillar trim
                ToonMath.rect(c, 0f, 0f, w, hy + 10f, tint(c("#fef3c7")), null, 0f)
                // Terracotta veranda roof overhang at top
                ToonMath.shape(c, listOf(0f to 0f, w to 0f, w to 32f, 0f to 32f), tint(c("#b45309")), INK, 2f)
                // Stone/brick lower wall dado
                ToonMath.rect(c, 0f, hy - 52f, w, 62f, tint(c("#a8a29e")), INK, 2f)
                // Wooden front door
                val dx = w * 0.30f
                ToonMath.rect(c, dx - 38f, hy - 148f, 76f, 148f, tint(c("#78350f")), INK, 2.4f, 4f)
                ToonMath.rect(c, dx - 28f, hy - 134f, 56f, 54f, tint(c("#92400e")), INK, 1.4f, 2f)
                ToonMath.rect(c, dx - 28f, hy - 68f, 56f, 54f, tint(c("#92400e")), INK, 1.4f, 2f)
                ToonMath.circ(c, dx + 24f, hy - 74f, 5f, c("#facc15"), INK, 1.2f)
                // Front curtained window
                val wx = w * 0.68f
                ToonMath.rect(c, wx - 48f, hy - 122f, 96f, 66f, if (isNight) c("#1e2954") else c("#bae6fd"), tint(c("#78350f")), 5f, 3f)
                ToonMath.line(c, wx, hy - 122f, wx, hy - 56f, tint(c("#78350f")), 4f)
                ToonMath.line(c, wx - 48f, hy - 89f, wx + 48f, hy - 89f, tint(c("#78350f")), 4f)
                // Porch pillars
                listOf(w * 0.08f, w * 0.92f).forEach { px ->
                    ToonMath.rect(c, px - 14f, 26f, 28f, hy - 20f, tint(c("#f8fafc")), INK, 2.2f)
                }
            }
            "gua" -> {
                ToonMath.rect(c, 0f, 0f, w, hy + 30f, c("#242028"), null, 0f)
                for (i in 0..8) {
                    val x = i * (w / 8f)
                    val drop = 40f + ToonMath.rnd(i * 5) * 90f
                    ToonMath.shape(c, listOf(x - 36f to 0f, x + 36f to 0f, x to drop), c("#3c3640"), INK, 2f)
                }
            }
            "angkasa" -> {
                ToonMath.rect(c, 0f, 0f, w, hy + 20f, c("#070a1c"), null, 0f)
                for (i in 0..55) {
                    ToonMath.circ(c, ToonMath.rnd(i * 13) * w, ToonMath.rnd(i * 7) * hy, 1.5f + (i % 3), Color.WHITE, null, 0f)
                }
                ToonMath.circ(c, w * 0.26f, hy * 0.4f, 64f, c("#e89238"), null, 0f)
                c.drawOval(RectF(w * 0.26f - 104f, hy * 0.4f - 14f, w * 0.26f + 104f, hy * 0.4f + 14f),
                    ToonMath.makeStroke(c("#ffd88a"), 6f))
            }
            "laut" -> {
                val sea = tint(c("#1680b8"))
                ToonMath.drawVGradient(c, 0f, hy - 8f, w, h - hy + 20f, sea, tint(c("#094d78")))
                for (i in 0..10) {
                    val ry = hy + 18f + i * 24f
                    val rx = ((i * 97f + t * 28f) % (w + 100f)) - 50f
                    ToonMath.line(c, rx, ry, rx + 54f, ry, ToonMath.withAlpha(Color.WHITE, 0.28f), 2.5f)
                }
            }
            "kota" -> {
                for (i in 0..9) {
                    val bx = i * (w / 9f) - 10f
                    val bw = w / 9f + 12f
                    val bh = 70f + ToonMath.rnd(i * 17) * 160f
                    ToonMath.rect(c, bx, hy - bh, bw, bh + 12f, tint(ToonMath.shade(c("#4a6278"), 0.8f + ToonMath.rnd(i) * 0.4f)), INK, 1.6f)
                    if (isNight) {
                        for (wy in (hy - bh + 14f).toInt() until (hy - 12f).toInt() step 22) {
                            ToonMath.rect(c, bx + 10f, wy.toFloat(), 10f, 12f, c("#ffd86a"), null, 0f)
                            ToonMath.rect(c, bx + bw - 20f, wy.toFloat(), 10f, 12f, c("#ffd86a"), null, 0f)
                        }
                    }
                }
            }
            "gurun" -> {
                val p = Path().apply {
                    moveTo(0f, hy + 20f)
                    for (i in 0..6) {
                        val x = i * (w / 6f)
                        val y = hy - 32f - sin(i * 1.4f) * 38f
                        lineTo(x, y)
                    }
                    lineTo(w, hy + 20f)
                    close()
                }
                c.drawPath(p, ToonMath.makeFill(tint(c("#d8a654"))))
            }
            "desa" -> {
                // Distant gentle hills + village rooftops
                drawMountainLayer(c, w, hy, 78f, tint(c("#5fa85c")), 1)
                for (i in 0..4) {
                    val hx = w * (0.1f + i * 0.2f)
                    ToonMath.rect(c, hx - 26f, hy - 30f, 52f, 34f, tint(c("#e8dcc8")), INK, 1.4f)
                    ToonMath.shape(c, listOf(hx - 34f to hy - 28f, hx + 34f to hy - 28f, hx to hy - 54f), tint(c("#b84c2e")), INK, 1.4f)
                }
            }
            "hutan" -> {
                drawMountainLayer(c, w, hy, 95f, tint(c("#2f6e34")), 2)
                drawMountainLayer(c, w, hy + 6f, 56f, tint(c("#3f8e3c")), 5)
            }
            "teras" -> {
                drawMountainLayer(c, w, hy - 18f, 118f, tint(c("#3b8a62")), 3)
                for (i in 0..2) {
                    ToonMath.rect(c, 0f, hy - 30f + i * 14f, w, 14f, tint(ToonMath.shade(c("#5ec434"), 0.85f + i * 0.1f)), INK, 1f)
                }
            }
            "tebing" -> {
                drawMountainLayer(c, w, hy, 145f, tint(c("#6a645e")), 4)
            }
            "bukit" -> {
                drawMountainLayer(c, w, hy, 108f, tint(c("#4fa24c")), 6)
                drawMountainLayer(c, w, hy + 8f, 58f, tint(c("#6ac43e")), 7)
            }
            "stadion" -> {
                // Distant curved stadium roof + packed animated crowd stands
                ToonMath.rect(c, 0f, hy - 156f, w, 166f, tint(c("#1e2d40")), INK, 1.8f)
                ToonMath.rect(c, 0f, hy - 166f, w, 24f, tint(c("#e2e8f0")), INK, 2f)
                ToonMath.rect(c, 0f, hy - 142f, w, 14f, tint(c("#dc2626")), null, 0f)
                // Advertising boards along bottom touchline
                val adColors = listOf(c("#1d4ed8"), c("#16a34a"), c("#f59e0b"), c("#dc2626"))
                val boardW = w / 6f
                for (i in 0 until 6) {
                    ToonMath.rect(c, i * boardW, hy - 22f, boardW, 24f, tint(adColors[i % adColors.size]), INK, 1.4f)
                }
                // Colorful cheering crowd dots across tiers
                val crowdColors = listOf(c("#ef4444"), c("#3b82f6"), c("#facc15"), c("#ffffff"), c("#22c55e"), c("#f97316"))
                for (row in 0..4) {
                    val ry = hy - 36f - row * 21f
                    for (col in 0..24) {
                        val cx = col * (w / 24f) + (row % 2) * 8f
                        val bounce = sin(t * 5.2f + col * 0.9f + row * 1.4f) * 3.5f
                        val cc = crowdColors[(col * 3 + row * 5) % crowdColors.size]
                        ToonMath.circ(c, cx, ry + bounce, 5.5f, tint(cc), null, 0f)
                    }
                }
                // Subtle floodlight beams at evening/night
                if (isNight || tw.id == "senja" || tw.id == "sore") {
                    for (lx in listOf(w * 0.14f, w * 0.86f)) {
                        val beam = Path().apply {
                            moveTo(lx - 18f, 0f)
                            lineTo(lx + 18f, 0f)
                            lineTo(w * 0.5f + 160f, hy + 180f)
                            lineTo(w * 0.5f - 160f, hy + 180f)
                            close()
                        }
                        c.drawPath(beam, ToonMath.makeFill(ToonMath.withAlpha(c("#fff7cc"), if (isNight) 0.16f else 0.08f)))
                    }
                }
            }
            "medan_perang" -> {
                // Warm hazy smoky sky glow near horizon
                ToonMath.drawVGradient(
                    c, 0f, hy - 180f, w, 195f,
                    ToonMath.withAlpha(c("#ff6b1a"), 0f),
                    ToonMath.withAlpha(if (isNight) c("#d9480f") else c("#c96b2b"), 0.45f)
                )
                // Distant jagged hills + ruined city silhouettes
                drawMountainLayer(c, w, hy - 8f, 110f, tint(c("#3b3532")), 12)
                val ruinCount = 8
                for (i in 0 until ruinCount) {
                    val rx = i * (w / ruinCount) + 4f
                    val rw = w / ruinCount - 10f
                    val rh = 44f + ToonMath.rnd(i * 11 + 3) * 86f
                    val ruinPath = Path().apply {
                        moveTo(rx, hy + 6f)
                        lineTo(rx, hy - rh)
                        lineTo(rx + rw * 0.35f, hy - rh * 0.82f)
                        lineTo(rx + rw * 0.55f, hy - rh * 1.04f)
                        lineTo(rx + rw, hy - rh * 0.68f)
                        lineTo(rx + rw, hy + 6f)
                        close()
                    }
                    c.drawPath(ruinPath, ToonMath.makeFill(tint(c("#2c2624"))))
                    if (i % 3 == 1) {
                        ToonMath.circ(c, rx + rw * 0.45f, hy - rh * 0.65f, 8f + sin(t * 7f + i) * 3f, c("#ff8a20"), null, 0f)
                    }
                }
                // Drifting smoke plumes
                for (s in 0..4) {
                    val sx = ((s * (w / 4f) + t * 14f) % (w + 160f)) - 80f
                    val sy = hy - 54f - (s % 2) * 34f
                    ToonMath.oval(c, sx, sy, 68f, 24f, ToonMath.withAlpha(c("#2f2a2a"), 0.38f), null, 0f)
                    ToonMath.oval(c, sx + 28f, sy - 14f, 44f, 18f, ToonMath.withAlpha(c("#48403e"), 0.28f), null, 0f)
                }
            }
            else -> { // "gunung" default
                drawMountainLayer(c, w, hy, 175f, tint(c("#3c6e96")), 8)
                drawMountainLayer(c, w, hy + 6f, 92f, tint(c("#4a9a58")), 9)
            }
        }
    }

    private fun drawMountainLayer(c: Canvas, w: Float, baseY: Float, maxH: Float, color: Int, seed: Int) {
        val p = Path().apply {
            moveTo(0f, baseY + 14f)
            val steps = 10
            for (i in 0..steps) {
                val x = i * (w / steps)
                val peak = sin(i * 1.15f + seed) * 0.5f + 0.5f
                lineTo(x, baseY - peak * maxH * (0.65f + ToonMath.rnd(seed * 17 + i) * 0.35f))
            }
            lineTo(w, baseY + 14f)
            close()
        }
        c.drawPath(p, ToonMath.makeFill(color))
    }

    fun drawGround(c: Canvas, w: Float, h: Float, hy: Float, groundKey: String, tw: TimeWeatherSpec, cam: ToonCamera, t: Float, hasDitch: Boolean) {
        val isNight = tw.id in setOf("malam", "tengah_malam", "maghrib")
        fun tint(col: Int) = if (isNight) ToonMath.colorMix(col, c("#0d1a2e"), 0.55f) else col
        val pal = ToonCatalog.GROUND_PALETTES[groundKey] ?: listOf(c("#6cc032"), c("#80d040"))

        if (groundKey == "laut") {
            return // sea already rendered in horizon
        }
        ToonMath.drawVGradient(c, 0f, hy, w, h - hy + 20f, tint(pal[0]), tint(ToonMath.shade(pal.last(), 0.85f)))

        // Perspective dirt road / footpath for sawah and kampung
        if (groundKey == "sawah" || groundKey == "tanah" || groundKey == "aspal") {
            val roadColor = tint(if (groundKey == "aspal") c("#4c525a") else c("#c89858"))
            cam.drawFlat(c, 0f, 0.7f, 26f, 3.2f, 0.01f, roadColor, ToonMath.withAlpha(INK, 0.3f), 1.5f)
            if (groundKey == "aspal") {
                for (i in -6..6) {
                    cam.drawFlat(c, i * 2.2f, 0.7f, 1.1f, 0.16f, 0.02f, c("#f4f0e0"), null, 0f)
                }
            }
        }
        if (groundKey == "sungai" || groundKey == "pantai") {
            cam.drawFlat(c, 0f, -4.6f, 34f, 6.2f, 0.02f, tint(c("#2294cc")), ToonMath.withAlpha(Color.WHITE, 0.45f), 2f)
            for (i in 0..8) {
                val wx = -9f + ((i * 2.6f + t * 1.4f) % 18f)
                cam.drawFlat(c, wx, -3.5f - (i % 3) * 1.2f, 1.4f, 0.1f, 0.03f, ToonMath.withAlpha(Color.WHITE, 0.4f), null, 0f)
            }
        }
        if (groundKey == "dermaga") {
            cam.drawFlat(c, 0f, 0f, 12f, 10f, 0.02f, tint(c("#a86e3c")), INK, 2f)
            for (z in -4..4) {
                val p1 = cam.project(-6f, 0.02f, z.toFloat())
                val p2 = cam.project(6f, 0.02f, z.toFloat())
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], INK, 1.6f)
            }
        }
        if (groundKey == "lantai") {
            for (z in -6..6 step 2) {
                val p1 = cam.project(-14f, 0.01f, z.toFloat())
                val p2 = cam.project(14f, 0.01f, z.toFloat())
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], ToonMath.withAlpha(INK, 0.22f), 1.4f)
            }
        }
        if (groundKey == "atap") {
            // Sloped terracotta clay roof tile rows
            for (z in -5..5) {
                val p1 = cam.project(-16f, 0.01f, z.toFloat())
                val p2 = cam.project(16f, 0.01f, z.toFloat())
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], tint(c("#7c2d12")), 2.6f)
            }
            for (x in -10..10 step 2) {
                val p1 = cam.project(x.toFloat(), 0.01f, -5f)
                val p2 = cam.project(x.toFloat(), 0.01f, 5f)
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], ToonMath.withAlpha(c("#7c2d12"), 0.55f), 1.8f)
            }
        }
        if (groundKey == "jembatan") {
            cam.drawFlat(c, 0f, 0.7f, 28f, 4.4f, 0.01f, tint(c("#475569")), INK, 2f)
            cam.drawFlat(c, 0f, -1.6f, 28f, 0.35f, 0.02f, tint(c("#facc15")), INK, 1.5f)
            cam.drawFlat(c, 0f, 3.0f, 28f, 0.35f, 0.02f, tint(c("#facc15")), INK, 1.5f)
            for (i in -6..6) {
                cam.drawFlat(c, i * 2.2f, 0.7f, 1.1f, 0.16f, 0.02f, c("#f8fafc"), null, 0f)
            }
        }
        if (groundKey == "parkir") {
            // Crisp white painted parking lot bays
            val lineCol = ToonMath.withAlpha(Color.WHITE, 0.85f)
            for (bx in listOf(-6.2f, -3.1f, 0f, 3.1f, 6.2f)) {
                cam.drawFlat(c, bx, -0.5f, 0.16f, 4.8f, 0.015f, lineCol, null, 0f)
            }
            cam.drawFlat(c, 0f, -2.9f, 16f, 0.16f, 0.015f, lineCol, null, 0f)
            cam.drawFlat(c, 0f, 2.8f, 16f, 0.22f, 0.015f, tint(c("#facc15")), null, 0f)
        }
        if (groundKey == "teras_rumah") {
            for (z in -5..5 step 1) {
                val p1 = cam.project(-14f, 0.01f, z.toFloat())
                val p2 = cam.project(14f, 0.01f, z.toFloat())
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], ToonMath.withAlpha(c("#78350f"), 0.28f), 1.6f)
            }
            for (x in -10..10 step 2) {
                val p1 = cam.project(x.toFloat(), 0.01f, -5f)
                val p2 = cam.project(x.toFloat(), 0.01f, 5f)
                if (p1 != null && p2 != null) ToonMath.line(c, p1[0], p1[1], p2[0], p2[1], ToonMath.withAlpha(c("#78350f"), 0.25f), 1.4f)
            }
        }
        if (groundKey == "kandang") {
            // Straw-strewn farmyard ground
            for (i in 0..16) {
                val hx = -6f + ToonMath.rnd(i * 17) * 12f
                val hz = -2f + ToonMath.rnd(i * 23) * 4.5f
                cam.drawFlat(c, hx, hz, 0.65f, 0.09f, 0.01f, tint(c("#eab308")), null, 0f)
            }
        }
        if (groundKey == "stadion") {
            // Mowed alternating turf stripes
            for (z in -6..6) {
                if (z % 2 == 0) {
                    cam.drawFlat(c, 0f, z.toFloat() * 1.4f, 34f, 1.4f, 0.005f, tint(c("#289a42")), null, 0f)
                }
            }
            // Crisp white football pitch lines
            val lineCol = ToonMath.withAlpha(Color.WHITE, 0.85f)
            cam.drawFlat(c, 0f, -2.5f, 18f, 0.14f, 0.015f, lineCol, null, 0f)
            cam.drawFlat(c, 0f, 3.2f, 18f, 0.14f, 0.015f, lineCol, null, 0f)
            cam.drawFlat(c, -9f, 0.35f, 0.14f, 5.8f, 0.015f, lineCol, null, 0f)
            cam.drawFlat(c, 9f, 0.35f, 0.14f, 5.8f, 0.015f, lineCol, null, 0f)
            cam.drawFlat(c, 0f, 0.35f, 0.14f, 5.8f, 0.015f, lineCol, null, 0f)
            // Center spot & penalty arc hint
            cam.project(0f, 0.02f, 0.35f)?.let { p ->
                val r = (p[3] * 0.42f).coerceIn(18f, 92f)
                c.drawOval(RectF(p[0] - r, p[1] - r * 0.28f, p[0] + r, p[1] + r * 0.28f), ToonMath.makeStroke(lineCol, 3f))
                ToonMath.circ(c, p[0], p[1], 5f, lineCol, null, 0f)
            }
        }
        if (groundKey == "medan_perang") {
            // Muddy craters, trenches & dusty tracks
            cam.drawFlat(c, -3.4f, -0.8f, 3.2f, 1.4f, 0.01f, tint(c("#3a3026")), tint(c("#2a221a")), 2f)
            cam.drawFlat(c, 3.8f, 1.6f, 2.8f, 1.2f, 0.01f, tint(c("#362c22")), tint(c("#261f18")), 2f)
            cam.drawFlat(c, 0f, -2.2f, 22f, 0.7f, 0.01f, tint(c("#473a2c")), null, 0f)
            for (k in -4..4) {
                cam.drawFlat(c, k * 2.1f, 0.5f, 0.9f, 0.2f, 0.01f, tint(c("#382e24")), null, 0f)
            }
        }
        // Sawah irrigation ditch
        if (hasDitch && groundKey == "sawah") {
            cam.drawFlat(c, 0f, -1.55f, 22f, 1.2f, 0.02f, tint(c("#2a9ad8")), c("#5e4220"), 2.4f)
        }
    }

    fun drawHouse(canvas: Canvas, houseId: String, x: Float, y: Float, scale: Float = 1f) {
        if (houseId.isBlank()) return
        val bmp = cachedSprite("house_$houseId", 420, 320) { c ->
            c.translate(210f, 300f)
            drawHouseCore(c, houseId)
        }
        val dw = bmp.width * scale
        val dh = bmp.height * scale
        canvas.drawBitmap(bmp, null, RectF(x - dw * 0.5f, y - dh * (300f / 320f), x + dw * 0.5f, y + dh * (20f / 320f)), null)
    }

    private fun drawHouseCore(c: Canvas, id: String) {
        val (wall, roof, trim) = when (id) {
            "joglo" -> Triple(c("#9a6a38"), c("#8a3a22"), c("#5a3418"))
            "limasan" -> Triple(c("#e8dcc8"), c("#b84828"), c("#7a4a24"))
            "panggung" -> Triple(c("#b8844c"), c("#a04a2a"), c("#6a4220"))
            "gubuk" -> Triple(c("#c8a868"), c("#d0b050"), c("#8a6a38"))
            "bata" -> Triple(c("#c85a3a"), c("#9a3a22"), c("#6a2818"))
            "modern" -> Triple(c("#eef2f6"), c("#2c3a4a"), c("#4fd1ff"))
            "gadang" -> Triple(c("#6a3a1e"), c("#2a2a32"), c("#e8b838"))
            "honai" -> Triple(c("#a87848"), c("#d8b868"), c("#6a4220"))
            "warung" -> Triple(c("#e8c88a"), c("#d84a2a"), c("#7a4a24"))
            "nelayan" -> Triple(c("#4a9ad8"), c("#c85a2a"), c("#f4f4f4"))
            "kontrakan" -> Triple(c("#d8e0d8"), c("#5a6a78"), c("#444a55"))
            "mewah" -> Triple(c("#f8f4ea"), c("#3a4a68"), c("#d8b040"))
            "gedung" -> Triple(c("#f2ead8"), c("#b83c2a"), c("#2a6a9a"))
            "kastil" -> Triple(c("#e8e4ec"), c("#3a2a6a"), c("#d8b030"))
            "masjid" -> Triple(c("#f8fafc"), c("#059669"), c("#eab308"))
            "mushola" -> Triple(c("#f0fdf4"), c("#047857"), c("#facc15"))
            "spbu" -> Triple(c("#f8fafc"), c("#dc2626"), c("#0284c7"))
            "warkop" -> Triple(c("#fef3c7"), c("#15803d"), c("#78350f"))
            "kelontong" -> Triple(c("#e0f2fe"), c("#ea580c"), c("#0284c7"))
            "toilet_umum" -> Triple(c("#f1f5f9"), c("#0284c7"), c("#334155"))
            else -> Triple(c("#e8dcc8"), c("#b84828"), c("#7a4a24"))
        }
        if (id == "spbu") {
            // Iconic Indonesian SPBU canopy with red/white fascia & steel pillars
            ToonMath.rect(c, -162f, -158f, 18f, 158f, c("#e2e8f0"), INK, 2.2f)
            ToonMath.rect(c, 144f, -158f, 18f, 158f, c("#e2e8f0"), INK, 2.2f)
            ToonMath.rect(c, -196f, -214f, 392f, 58f, c("#dc2626"), INK, 2.8f, 6f)
            ToonMath.rect(c, -196f, -168f, 392f, 14f, Color.WHITE, INK, 1.8f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 30f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("SPBU", 0f, -177f, tp)
            return
        }
        if (id == "warkop") {
            // Cozy Indonesian Warung Kopi stall with awning & hanging coffee sachets
            ToonMath.rect(c, -138f, -136f, 276f, 136f, c("#fef3c7"), INK, 2.6f, 4f)
            ToonMath.rect(c, -138f, -52f, 276f, 52f, c("#78350f"), INK, 2.2f)
            // Counter opening
            ToonMath.rect(c, -112f, -116f, 224f, 64f, c("#451a03"), INK, 2f)
            // Hanging colorful coffee sachet strips
            listOf(-78f, -48f, 48f, 78f).forEachIndexed { i, sx ->
                val scCol = listOf(c("#ef4444"), c("#f59e0b"), c("#22c55e"), c("#3b82f6"))[i % 4]
                for (sy in -112..-76 step 12) {
                    ToonMath.rect(c, sx - 7f, sy.toFloat(), 14f, 10f, scCol, INK, 1f, 2f)
                }
            }
            // Awning canopy + sign
            ToonMath.shape(c, listOf(-158f to -130f, 158f to -130f, 138f to -176f, -138f to -176f), c("#15803d"), INK, 2.6f)
            ToonMath.rect(c, -118f, -206f, 236f, 32f, c("#facc15"), INK, 2.2f, 5f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c("#451a03"); textSize = 21f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("WARUNG KOPI", 0f, -183f, tp)
            return
        }
        if (id == "kelontong") {
            // Colorful neighborhood grocery shop ("TOKO KELONTONG")
            ToonMath.rect(c, -144f, -142f, 288f, 142f, c("#e0f2fe"), INK, 2.6f, 4f)
            // Shelves inside window
            ToonMath.rect(c, -120f, -120f, 240f, 76f, c("#fef9c3"), INK, 2f)
            for (sy in -102..-56 step 22) {
                ToonMath.line(c, -118f, sy.toFloat(), 118f, sy.toFloat(), c("#78350f"), 3f)
                for (ix in -96..96 step 26) {
                    val col = listOf(c("#ef4444"), c("#22c55e"), c("#3b82f6"), c("#f59e0b"))[(ix + 200) % 4]
                    ToonMath.rect(c, ix - 7f, sy - 16f, 14f, 16f, col, INK, 1.1f, 2f)
                }
            }
            // Striped awning + sign
            ToonMath.shape(c, listOf(-160f to -136f, 160f to -136f, 142f to -176f, -142f to -176f), c("#ea580c"), INK, 2.6f)
            ToonMath.rect(c, -132f, -210f, 264f, 34f, c("#0284c7"), INK, 2.2f, 5f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 19f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("TOKO KELONTONG", 0f, -187f, tp)
            return
        }
        if (id == "toilet_umum") {
            ToonMath.rect(c, -126f, -136f, 252f, 136f, c("#f1f5f9"), INK, 2.6f, 6f)
            ToonMath.rect(c, -138f, -156f, 276f, 22f, c("#0284c7"), INK, 2.4f, 4f)
            // Men & Women doors
            ToonMath.rect(c, -94f, -92f, 62f, 92f, c("#38bdf8"), INK, 2.2f, 3f)
            ToonMath.rect(c, 32f, -92f, 62f, 92f, c("#f472b6"), INK, 2.2f, 3f)
            ToonMath.circ(c, -42f, -46f, 4f, c("#facc15"), INK, 1f)
            ToonMath.circ(c, 42f, -46f, 4f, c("#facc15"), INK, 1f)
            ToonMath.rect(c, -96f, -190f, 192f, 32f, c("#0f172a"), c("#38bdf8"), 2f, 5f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 18f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD
            }
            c.drawText("TOILET UMUM", 0f, -168f, tp)
            return
        }
        if (id == "masjid" || id == "mushola") {
            val isBig = id == "masjid"
            val bw = if (isBig) 260f else 190f
            val bh = if (isBig) 130f else 110f
            // Side minaret for full mosque
            if (isBig) {
                ToonMath.rect(c, bw * 0.52f, -268f, 44f, 268f, wall, INK, 2.4f, 3f)
                ToonMath.rect(c, bw * 0.52f - 6f, -206f, 56f, 12f, trim, INK, 2f, 2f)
                c.drawArc(RectF(bw * 0.52f - 2f, -310f, bw * 0.52f + 46f, -230f), 180f, 180f, true, ToonMath.makeFill(roof))
                c.drawArc(RectF(bw * 0.52f - 2f, -310f, bw * 0.52f + 46f, -230f), 180f, 180f, false, ToonMath.makeStroke(INK, 2.4f))
                ToonMath.line(c, bw * 0.52f + 22f, -310f, bw * 0.52f + 22f, -330f, trim, 3.2f)
                ToonMath.circ(c, bw * 0.52f + 22f, -336f, 7f, trim, INK, 1.2f)
            }
            // Main prayer hall body + veranda plinth
            ToonMath.rect(c, -bw * 0.5f - 10f, -14f, bw + 20f, 14f, c("#cbd5e1"), INK, 2.2f, 2f)
            ToonMath.rect(c, -bw * 0.5f, -bh - 14f, bw, bh, wall, INK, 2.6f, 4f)
            // Emerald lower band & gold cornice trim
            ToonMath.rect(c, -bw * 0.5f, -44f, bw, 30f, roof, INK, 2f)
            ToonMath.rect(c, -bw * 0.52f, -bh - 26f, bw * 1.04f, 14f, trim, INK, 2.2f, 3f)
            // Big dome (kubah) + crescent moon finial
            val domeR = if (isBig) 84f else 62f
            c.drawArc(RectF(-domeR, -bh - 24f - domeR * 1.25f, domeR, -bh - 24f + domeR * 0.4f), 180f, 180f, true, ToonMath.makeFill(roof))
            c.drawArc(RectF(-domeR, -bh - 24f - domeR * 1.25f, domeR, -bh - 24f + domeR * 0.4f), 180f, 180f, false, ToonMath.makeStroke(INK, 2.8f))
            // Dome highlight arc
            c.drawArc(RectF(-domeR * 0.65f, -bh - 24f - domeR * 1.05f, -domeR * 0.05f, -bh - 24f - domeR * 0.1f), 195f, 80f, false, ToonMath.makeStroke(ToonMath.withAlpha(Color.WHITE, 0.45f), 5f))
            ToonMath.line(c, 0f, -bh - 24f - domeR * 1.25f, 0f, -bh - 52f - domeR * 1.25f, trim, 3.8f)
            val cyMoon = -bh - 60f - domeR * 1.25f
            ToonMath.circ(c, 0f, cyMoon, 11f, trim, INK, 1.4f)
            ToonMath.circ(c, 4f, cyMoon - 2f, 9f, c("#0ea5e9"), null, 0f)
            // Arched doorway
            ToonMath.rect(c, -28f, -72f, 56f, 58f, c("#064e3b"), trim, 2.4f)
            c.drawArc(RectF(-28f, -98f, 28f, -44f), 180f, 180f, true, ToonMath.makeFill(c("#064e3b")))
            c.drawArc(RectF(-28f, -98f, 28f, -44f), 180f, 180f, false, ToonMath.makeStroke(trim, 2.4f))
            // Arched side windows
            listOf(-bw * 0.34f, bw * 0.34f).forEach { wx ->
                ToonMath.rect(c, wx - 16f, -80f, 32f, 36f, c("#bae6fd"), roof, 2f)
                c.drawArc(RectF(wx - 16f, -96f, wx + 16f, -64f), 180f, 180f, true, ToonMath.makeFill(c("#bae6fd")))
            }
            return
        }
        if (id == "honai") {
            ToonMath.rect(c, -96f, -108f, 192f, 108f, wall, INK, 2.8f, 16f)
            c.drawArc(RectF(-126f, -242f, 126f, -54f), 180f, 180f, true, ToonMath.makeFill(roof))
            c.drawArc(RectF(-126f, -242f, 126f, -54f), 180f, 180f, true, ToonMath.makeStroke(INK, 2.8f))
            ToonMath.rect(c, -26f, -68f, 52f, 68f, trim, INK, 2.4f, 6f)
            return
        }
        if (id == "gadang") {
            ToonMath.shape(c, listOf(-130f to 0f, 130f to 0f, 146f to -130f, -146f to -130f), wall, INK, 2.8f)
            ToonMath.shape(c, listOf(-164f to -126f, -192f to -238f, -72f to -176f, 0f to -218f, 72f to -176f, 192f to -238f, 164f to -126f), roof, INK, 2.8f)
            ToonMath.rect(c, -28f, -84f, 56f, 84f, trim, INK, 2.4f, 4f)
            return
        }
        val lift = if (id == "panggung" || id == "nelayan") 40f else 0f
        if (lift > 0f) {
            listOf(-108f, -38f, 38f, 108f).forEach { px ->
                ToonMath.rect(c, px - 8f, -lift, 16f, lift, trim, INK, 2f)
            }
        }
        val baseW = if (id == "gedung" || id == "mewah" || id == "kastil") 280f else 220f
        val baseH = if (id == "kastil") 172f else 132f
        ToonMath.rect(c, -baseW * 0.5f, -lift - baseH, baseW, baseH, wall, INK, 2.8f, 4f)
        // Roof
        if (id == "joglo") {
            ToonMath.shape(c, listOf(-150f to -lift - baseH + 4f, 150f to -lift - baseH + 4f, 92f to -lift - baseH - 48f, -92f to -lift - baseH - 48f), roof, INK, 2.8f)
            ToonMath.shape(c, listOf(-98f to -lift - baseH - 46f, 98f to -lift - baseH - 46f, 0f to -lift - baseH - 118f), ToonMath.shade(roof, 0.88f), INK, 2.8f)
        } else if (id == "modern") {
            ToonMath.rect(c, -baseW * 0.54f, -lift - baseH - 22f, baseW * 1.08f, 26f, roof, INK, 2.6f, 4f)
        } else if (id == "kastil") {
            ToonMath.rect(c, -154f, -lift - baseH - 54f, 52f, baseH + 54f, wall, INK, 2.6f)
            ToonMath.rect(c, 102f, -lift - baseH - 54f, 52f, baseH + 54f, wall, INK, 2.6f)
            ToonMath.shape(c, listOf(-164f to -lift - baseH - 54f, -92f to -lift - baseH - 54f, -128f to -lift - baseH - 114f), roof, INK, 2.6f)
            ToonMath.shape(c, listOf(92f to -lift - baseH - 54f, 164f to -lift - baseH - 54f, 128f to -lift - baseH - 114f), roof, INK, 2.6f)
        } else {
            ToonMath.shape(c, listOf(-baseW * 0.62f to -lift - baseH + 4f, baseW * 0.62f to -lift - baseH + 4f, baseW * 0.42f to -lift - baseH - 72f, -baseW * 0.42f to -lift - baseH - 72f), roof, INK, 2.8f)
        }
        // Door & windows
        ToonMath.rect(c, -26f, -lift - 82f, 52f, 82f, trim, INK, 2.4f, 4f)
        ToonMath.circ(c, 16f, -lift - 40f, 4f, c("#ffd21a"), INK, 1f)
        ToonMath.rect(c, -baseW * 0.36f, -lift - 92f, 44f, 44f, c("#bfe9ff"), INK, 2.2f, 3f)
        ToonMath.rect(c, baseW * 0.36f - 44f, -lift - 92f, 44f, 44f, c("#bfe9ff"), INK, 2.2f, 3f)
    }

    fun drawWorldProp(canvas: Canvas, id: String, x: Float, y: Float, scale: Float = 1f, t: Float = 0f, seed: Int = 0) {
        if (id in ToonCatalog.ALAS) {
            ToonPropsAndItems.drawAlas(canvas, id, t, scale * 0.8f)
            return
        }
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)
        when (id) {
            "pohon" -> {
                val sway = (sin(t * 1.3f + seed) * 3.5f + sin(t * 2.1f + seed * 1.7f) * 1.6f)
                // Ground shadow
                ToonMath.oval(canvas, 0f, 3f, 52f, 11f, ToonMath.withAlpha(c("#1a1008"), 0.22f), null, 0f)
                // Tapered rooted trunk with bark highlight
                val trunk = Path().apply {
                    moveTo(-22f, 2f)
                    quadTo(-13f, -20f, -12f, -108f)
                    lineTo(12f, -108f)
                    quadTo(13f, -20f, 22f, 2f)
                    close()
                }
                canvas.drawPath(trunk, shaderFill(LinearGradient(-20f, 0f, 20f, 0f, c("#5c3518"), c("#9b6434"), Shader.TileMode.CLAMP)))
                canvas.drawPath(trunk, ToonMath.makeStroke(INK, 2.4f))
                // Small forks & bark grooves
                ToonMath.line(canvas, -6f, -92f, -28f, -118f, c("#5c3518"), 7f)
                ToonMath.line(canvas, 6f, -88f, 30f, -114f, c("#70411e"), 6.5f)
                ToonMath.line(canvas, -4f, -12f, -5f, -64f, ToonMath.withAlpha(INK, 0.35f), 1.8f)
                ToonMath.line(canvas, 5f, -28f, 4f, -80f, ToonMath.withAlpha(INK, 0.35f), 1.6f)
                // Multi-layered swaying canopy
                canvas.save()
                canvas.translate(sway * 0.45f, -138f)
                canvas.rotate(sway * 0.38f)
                ToonMath.rimbunDaun(canvas, 0f, 8f, 78f, 56f, c("#266e2c"), seed)
                ToonMath.rimbunDaun(canvas, -22f, -6f, 52f, 42f, c("#39963a"), seed + 3)
                ToonMath.rimbunDaun(canvas, 22f, -4f, 48f, 38f, c("#48ad42"), seed + 7)
                ToonMath.oval(canvas, -8f, -26f, 32f, 18f, ToonMath.withAlpha(c("#92e66a"), 0.55f), null, 0f)
                ToonMath.oval(canvas, 24f, -18f, 20f, 11f, ToonMath.withAlpha(c("#a8f078"), 0.45f), null, 0f)
                canvas.restore()
            }
            "kelapa" -> {
                val sway = sin(t * 1.45f + seed) * 11f + sin(t * 2.6f + seed * 0.9f) * 3f
                ToonMath.oval(canvas, 6f, 3f, 46f, 10f, ToonMath.withAlpha(c("#1a1008"), 0.2f), null, 0f)
                val trunk = Path().apply {
                    moveTo(-14f, 2f)
                    quadTo(-8f, -110f, sway, -212f)
                    lineTo(sway + 15f, -212f)
                    quadTo(12f, -110f, 15f, 2f)
                    close()
                }
                canvas.drawPath(trunk, shaderFill(LinearGradient(-14f, 0f, 20f, 0f, c("#684522"), c("#ab7d48"), Shader.TileMode.CLAMP)))
                canvas.drawPath(trunk, ToonMath.makeStroke(INK, 2.2f))
                // Trunk segments (rings)
                for (i in 1..9) {
                    val f = i / 10f
                    val rx = (1f - f) * (1f - f) * 0f + 2f * (1f - f) * f * 2f + f * f * (sway + 7.5f)
                    val ry = (1f - f) * 2f + f * (-212f)
                    val hw = 13f - f * 5f
                    ToonMath.line(canvas, rx - hw, ry, rx + hw, ry - 2f, ToonMath.withAlpha(c("#422a14"), 0.5f), 2f)
                }
                val fx = sway + 7.5f
                val fy = -212f
                // 8 arched fronds with central midribs
                listOf(-168f to 96f, -138f to 90f, -104f to 74f, -58f to 84f, -26f to 98f, 10f to 92f, 158f to 84f, 198f to 78f).forEachIndexed { idx, (ang, len) ->
                    val fSway = sin(t * 2.1f + seed + idx * 0.7f) * 5.5f
                    val col = if (idx % 2 == 0) c("#2f8e2e") else c("#49b338")
                    drawArchedFrond(canvas, fx, fy, len, 22f, ang + fSway, col)
                }
                // Shaded coconut cluster
                ToonMath.circ(canvas, fx - 10f, fy + 12f, 10f, c("#6f8d1e"), INK, 1.8f)
                ToonMath.circ(canvas, fx + 10f, fy + 13f, 10f, c("#6e4c20"), INK, 1.8f)
                ToonMath.circ(canvas, fx, fy + 18f, 9.5f, c("#84a324"), INK, 1.8f)
                ToonMath.circ(canvas, fx - 12f, fy + 8f, 3f, ToonMath.withAlpha(Color.WHITE, 0.4f), null, 0f)
                ToonMath.circ(canvas, fx - 2f, fy + 14f, 2.8f, ToonMath.withAlpha(Color.WHITE, 0.35f), null, 0f)
            }
            "pisang" -> {
                val sway = sin(t * 1.7f + seed) * 4f
                ToonMath.oval(canvas, 0f, 3f, 40f, 9f, ToonMath.withAlpha(c("#1a1008"), 0.2f), null, 0f)
                val stem = Path().apply {
                    moveTo(-13f, 2f)
                    quadTo(-9f, -50f, -8f + sway * 0.3f, -96f)
                    lineTo(8f + sway * 0.3f, -96f)
                    quadTo(10f, -50f, 13f, 2f)
                    close()
                }
                canvas.drawPath(stem, shaderFill(LinearGradient(-12f, 0f, 12f, 0f, c("#427b25"), c("#79be44"), Shader.TileMode.CLAMP)))
                canvas.drawPath(stem, ToonMath.makeStroke(INK, 2.1f))
                // Hanging banana bunch & jantung pisang
                val bx = 14f + sway * 0.3f
                ToonMath.oval(canvas, bx + 4f, -68f, 9f, 13f, c("#8a2846"), INK, 1.6f)
                for (i in 0..2) {
                    ToonMath.oval(canvas, bx + 2f + i * 3f, -84f + i * 5f, 10f, 4.5f, c("#f2c828"), INK, 1.2f)
                }
                // Broad arched banana leaves
                val topX = sway * 0.3f
                listOf(-160f to 80f, -125f to 82f, -82f to 68f, -40f to 84f, 6f to 76f).forEachIndexed { idx, (ang, len) ->
                    val ls = sin(t * 2.2f + seed + idx * 0.6f) * 4.5f
                    drawArchedFrond(canvas, topX, -95f, len, 24f, ang + ls, if (idx % 2 == 0) c("#3c9c2e") else c("#5cc43e"))
                }
            }
            "bambu" -> {
                ToonMath.oval(canvas, 0f, 3f, 38f, 8f, ToonMath.withAlpha(c("#1a1008"), 0.18f), null, 0f)
                listOf(-20f to 166f, 0f to 198f, 20f to 180f).forEachIndexed { idx, (bx, bh) ->
                    val sway = sin(t * 1.9f + seed + idx * 1.1f) * (7f + idx * 1.5f)
                    val stalk = Path().apply {
                        moveTo(bx - 5.5f, 2f)
                        quadTo(bx - 3f + sway * 0.35f, -bh * 0.5f, bx - 4f + sway, -bh)
                        lineTo(bx + 4f + sway, -bh)
                        quadTo(bx + 6f + sway * 0.35f, -bh * 0.5f, bx + 5.5f, 2f)
                        close()
                    }
                    canvas.drawPath(stalk, shaderFill(LinearGradient(bx - 6f, 0f, bx + 6f, 0f, c("#3f7e24"), c("#8ad252"), Shader.TileMode.CLAMP)))
                    canvas.drawPath(stalk, ToonMath.makeStroke(INK, 1.8f))
                    // Pale bamboo nodes
                    for (yy in 28 until bh.toInt() step 32) {
                        val f = yy / bh
                        val nx = bx + sway * f * f
                        ToonMath.line(canvas, nx - 6.5f, -yy.toFloat(), nx + 6.5f, -yy.toFloat(), c("#cceca0"), 3.2f)
                        ToonMath.line(canvas, nx - 6.5f, -yy.toFloat() + 1.5f, nx + 6.5f, -yy.toFloat() + 1.5f, c("#2d5a18"), 1.6f)
                        if (yy > bh * 0.45f) {
                            val dir = if ((yy / 32 + idx) % 2 == 0) 1f else -1f
                            val lAng = (if (dir > 0f) -26f else -154f) + sin(t * 3f + seed + yy) * 6f
                            ToonMath.leaf(canvas, nx, -yy.toFloat(), 36f, 10f, lAng, c("#4ba632"))
                            ToonMath.leaf(canvas, nx, -yy.toFloat(), 26f, 8f, lAng + dir * 24f, c("#68c442"))
                        }
                    }
                }
            }
            "pinus" -> {
                val sway = sin(t * 1.4f + seed) * 3f
                ToonMath.oval(canvas, 0f, 3f, 48f, 10f, ToonMath.withAlpha(c("#1a1008"), 0.22f), null, 0f)
                ToonMath.rect(canvas, -11f, -58f, 22f, 60f, c("#6a4220"), INK, 2.1f, 3f)
                ToonMath.line(canvas, -4f, -52f, -4f, 0f, c("#8a5a32"), 4f)
                listOf(-44f to 70f, -86f to 58f, -124f to 46f, -158f to 34f).forEachIndexed { idx, (py, hw) ->
                    val tierSway = sway * (0.3f + idx * 0.25f)
                    val col = when (idx) {
                        0 -> c("#1e5b32")
                        1 -> c("#256e3a")
                        2 -> c("#2f8444")
                        else -> c("#3f9c50")
                    }
                    val p = Path().apply {
                        moveTo(-hw + tierSway, py)
                        quadTo(-hw * 0.45f + tierSway, py + 12f, tierSway, py + 4f)
                        quadTo(hw * 0.45f + tierSway, py + 12f, hw + tierSway, py)
                        quadTo(hw * 0.35f + tierSway, py - 24f, tierSway, py - 58f)
                        quadTo(-hw * 0.35f + tierSway, py - 24f, -hw + tierSway, py)
                        close()
                    }
                    canvas.drawPath(p, ToonMath.makeFill(col))
                    canvas.drawPath(p, ToonMath.makeStroke(INK, 2.1f))
                    // Sunlit rim highlight
                    ToonMath.line(canvas, tierSway + 2f, py - 48f, hw * 0.5f + tierSway, py - 10f, ToonMath.withAlpha(c("#90e27c"), 0.5f), 2.8f)
                }
            }
            "kaktus" -> {
                ToonMath.oval(canvas, 0f, 3f, 34f, 8f, ToonMath.withAlpha(c("#1a1008"), 0.2f), null, 0f)
                ToonMath.rect(canvas, -15f, -122f, 30f, 124f, c("#328a3c"), INK, 2.3f, 14f)
                ToonMath.rect(canvas, -8f, -118f, 8f, 114f, c("#4fb24c"), null, 0f, 6f)
                // Curved arms
                ToonMath.rect(canvas, -44f, -78f, 30f, 19f, c("#328a3c"), INK, 2.1f, 9f)
                ToonMath.rect(canvas, -44f, -106f, 18f, 46f, c("#3c9e42"), INK, 2.1f, 9f)
                ToonMath.rect(canvas, 14f, -66f, 28f, 19f, c("#328a3c"), INK, 2.1f, 9f)
                ToonMath.rect(canvas, 24f, -96f, 18f, 48f, c("#3c9e42"), INK, 2.1f, 9f)
                // Ribs & spine dots
                ToonMath.line(canvas, 0f, -116f, 0f, -4f, c("#226228"), 1.6f)
                for (sy in -106..-18 step 22) {
                    ToonMath.line(canvas, -11f, sy.toFloat(), -18f, sy - 3f, c("#e8f0d8"), 1.5f)
                    ToonMath.line(canvas, 11f, sy.toFloat(), 18f, sy - 3f, c("#e8f0d8"), 1.5f)
                }
                // Blooming cactus flower on top
                val fBob = sin(t * 2.5f + seed) * 1.5f
                for (i in 0..4) {
                    val ang = i * 72f * (PI.toFloat() / 180f)
                    ToonMath.circ(canvas, cos(ang) * 7f, -124f + fBob + sin(ang) * 4f, 5.5f, c("#ff6fa8"), INK, 1.3f)
                }
                ToonMath.circ(canvas, 0f, -124f + fBob, 4f, c("#ffd82a"), null, 0f)
            }
            "semak" -> {
                val sway = sin(t * 2.1f + seed) * 2.5f
                ToonMath.oval(canvas, 0f, 3f, 42f, 9f, ToonMath.withAlpha(c("#1a1008"), 0.2f), null, 0f)
                canvas.save()
                canvas.translate(sway * 0.4f, 0f)
                canvas.rotate(sway * 0.35f)
                ToonMath.rimbunDaun(canvas, 0f, -20f, 46f, 26f, c("#297530"), seed)
                ToonMath.rimbunDaun(canvas, -8f, -28f, 36f, 22f, c("#42a43c"), seed + 2)
                ToonMath.oval(canvas, 8f, -34f, 18f, 9f, ToonMath.withAlpha(c("#98e86e"), 0.55f), null, 0f)
                // Little red berries
                listOf(-18f to -22f, 4f to -18f, 19f to -25f, -4f to -32f).forEach { (bx, by) ->
                    ToonMath.circ(canvas, bx, by, 3.6f, c("#ff5449"), INK, 1.1f)
                    ToonMath.circ(canvas, bx - 1f, by - 1f, 1.1f, Color.WHITE, null, 0f)
                }
                canvas.restore()
            }
            "bunga" -> {
                val sway = sin(t * 2.4f + seed) * 4.5f
                ToonMath.oval(canvas, 0f, 2f, 16f, 5f, ToonMath.withAlpha(c("#1a1008"), 0.16f), null, 0f)
                val stem = Path().apply {
                    moveTo(0f, 2f)
                    quadTo(sway * 0.3f, -18f, sway, -38f)
                }
                canvas.drawPath(stem, ToonMath.makeStroke(c("#2f8a32"), 3.6f))
                ToonMath.leaf(canvas, sway * 0.25f, -14f, 20f, 8f, -142f + sway * 1.2f, c("#42a438"))
                ToonMath.leaf(canvas, sway * 0.35f, -19f, 20f, 8f, -38f + sway * 1.2f, c("#52be42"))
                // Layered petals
                val fx = sway
                val fy = -40f
                for (i in 0..5) {
                    val ang = i * 60f * (PI.toFloat() / 180f) + sin(t * 1.8f + seed) * 0.08f
                    ToonMath.circ(canvas, fx + cos(ang) * 9.5f, fy + sin(ang) * 9.5f, 7f, c("#ff6fa8"), INK, 1.5f)
                }
                ToonMath.circ(canvas, fx, fy, 6.2f, c("#ffd82a"), INK, 1.3f)
                ToonMath.circ(canvas, fx - 1.5f, fy - 1.5f, 2f, ToonMath.withAlpha(Color.WHITE, 0.7f), null, 0f)
            }
            "batu" -> ToonMath.oval(canvas, 0f, -16f, 34f, 20f, c("#7a8088"), INK, 2f)
            "karang" -> ToonMath.shape(canvas, listOf(-44f to 0f, -22f to -72f, 16f to -54f, 48f to 0f), c("#6a645e"), INK, 2.2f)
            "pagar" -> {
                ToonMath.rect(canvas, -64f, -44f, 128f, 10f, c("#9a6a38"), INK, 1.6f)
                ToonMath.rect(canvas, -64f, -24f, 128f, 10f, c("#9a6a38"), INK, 1.6f)
                for (px in -54..54 step 27) ToonMath.rect(canvas, px - 5f, -58f, 10f, 58f, c("#7a4a24"), INK, 1.6f)
            }
            "lampu" -> {
                ToonMath.rect(canvas, -5f, -160f, 10f, 160f, c("#2c323c"), INK, 2f)
                ToonMath.circ(canvas, 0f, -168f, 18f, c("#fff4b0"), INK, 2f)
                ToonMath.circ(canvas, 0f, -168f, 36f, ToonMath.withAlpha(c("#fff0a8"), 0.25f), null, 0f)
            }
            "obor" -> {
                ToonMath.rect(canvas, -5f, -88f, 10f, 88f, c("#6a4220"), INK, 1.8f)
                ToonMath.oval(canvas, 0f, -98f + sin(t * 14f) * 3f, 11f, 18f, c("#ff8a20"), INK, 1.6f)
                ToonMath.oval(canvas, 0f, -96f, 6f, 10f, c("#ffd840"), null, 0f)
            }
            "orangsawah" -> {
                ToonMath.line(canvas, 0f, 0f, 0f, -110f, c("#7a4a24"), 7f)
                ToonMath.line(canvas, -42f, -82f, 42f, -82f, c("#7a4a24"), 6f)
                ToonMath.rect(canvas, -22f, -92f, 44f, 48f, c("#e05028"), INK, 2f)
                ToonMath.circ(canvas, 0f, -114f, 16f, c("#e8d098"), INK, 2f)
                ToonMath.shape(canvas, listOf(-32f to -122f, 32f to -122f, 0f to -148f), c("#e8c870"), INK, 2f)
            }
            "lumbung" -> {
                ToonMath.rect(canvas, -56f, -118f, 112f, 86f, c("#9a6432"), INK, 2.2f)
                ToonMath.rect(canvas, -48f, -32f, 12f, 32f, c("#5a3418"), INK, 1.8f)
                ToonMath.rect(canvas, 36f, -32f, 12f, 32f, c("#5a3418"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-72f to -114f, 72f to -114f, 0f to -184f), c("#c89a38"), INK, 2.4f)
            }
            "jerami" -> {
                ToonMath.oval(canvas, 0f, -26f, 42f, 28f, c("#e8c254"), INK, 2f)
            }
            "sumur" -> {
                ToonMath.rect(canvas, -44f, -48f, 88f, 48f, c("#8a8880"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -38f, -124f, 8f, 78f, c("#6a4220"), INK, 1.8f)
                ToonMath.rect(canvas, 30f, -124f, 8f, 78f, c("#6a4220"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-54f to -120f, 54f to -120f, 0f to -156f), c("#a84428"), INK, 2.2f)
            }
            "kincir" -> {
                ToonMath.shape(canvas, listOf(-32f to 0f, 32f to 0f, 16f to -156f, -16f to -156f), c("#e8dcc8"), INK, 2.4f)
                canvas.save()
                canvas.translate(0f, -148f)
                canvas.rotate((t * 48f) % 360f)
                repeat(4) {
                    canvas.rotate(90f)
                    ToonMath.rect(canvas, -6f, 0f, 12f, 78f, c("#9a6432"), INK, 1.8f)
                }
                canvas.restore()
            }
            "perahu" -> ToonPropsAndItems.drawBoat(canvas, 0f, 0f, 0.9f, t)
            "mercusuar" -> {
                ToonMath.shape(canvas, listOf(-38f to 0f, 38f to 0f, 22f to -210f, -22f to -210f), Color.WHITE, INK, 2.4f)
                ToonMath.rect(canvas, -30f, -120f, 60f, 34f, c("#e0302a"), INK, 1.6f)
                ToonMath.rect(canvas, -24f, -238f, 48f, 28f, c("#fff4a0"), INK, 2f)
                ToonMath.shape(canvas, listOf(-32f to -238f, 32f to -238f, 0f to -270f), c("#e0302a"), INK, 2.2f)
            }
            "payung" -> {
                ToonMath.line(canvas, 0f, 0f, 0f, -110f, c("#7a4a24"), 5f)
                canvas.drawArc(RectF(-68f, -148f, 68f, -68f), 180f, 180f, true, ToonMath.makeFill(c("#ff5449")))
                canvas.drawArc(RectF(-68f, -148f, 68f, -68f), 180f, 180f, true, ToonMath.makeStroke(INK, 2.2f))
            }
            "peti" -> {
                ToonMath.rect(canvas, -32f, -42f, 64f, 42f, c("#9a6432"), INK, 2.2f, 3f)
                ToonMath.planks(canvas, -32f, -42f, 64f, 42f, 14f)
            }
            "drum" -> {
                ToonMath.rect(canvas, -22f, -58f, 44f, 58f, c("#2a6ad8"), INK, 2.2f, 4f)
                ToonMath.line(canvas, -22f, -38f, 22f, -38f, INK, 2f)
                ToonMath.line(canvas, -22f, -18f, 22f, -18f, INK, 2f)
            }
            "kios" -> {
                ToonMath.rect(canvas, -58f, -72f, 116f, 72f, c("#b8823c"), INK, 2.2f)
                ToonMath.rect(canvas, -68f, -112f, 136f, 42f, c("#ff5449"), INK, 2.2f, 4f)
            }
            "bendera" -> {
                ToonMath.line(canvas, 0f, 0f, 0f, -180f, c("#e0e6ec"), 5f)
                ToonMath.rect(canvas, 2f, -176f, 58f, 18f, c("#e0302a"), INK, 1.6f)
                ToonMath.rect(canvas, 2f, -158f, 58f, 18f, Color.WHITE, INK, 1.6f)
            }
            "gapura" -> {
                ToonMath.rect(canvas, -96f, -160f, 28f, 160f, c("#c85a3a"), INK, 2.4f)
                ToonMath.rect(canvas, 68f, -160f, 28f, 160f, c("#c85a3a"), INK, 2.4f)
                ToonMath.rect(canvas, -112f, -182f, 224f, 34f, c("#e8dcc8"), INK, 2.4f, 4f)
            }
            "tenda" -> {
                ToonMath.shape(canvas, listOf(-72f to 0f, 72f to 0f, 0f to -110f), c("#e88a2a"), INK, 2.4f)
                ToonMath.shape(canvas, listOf(-24f to 0f, 24f to 0f, 0f to -54f), c("#3a2a1e"), INK, 2f)
            }
            "candi" -> {
                ToonMath.rect(canvas, -92f, -44f, 184f, 44f, c("#6a645e"), INK, 2.4f)
                ToonMath.rect(canvas, -68f, -94f, 136f, 50f, c("#7a746e"), INK, 2.4f)
                ToonMath.rect(canvas, -42f, -142f, 84f, 48f, c("#8a847e"), INK, 2.4f)
                ToonMath.shape(canvas, listOf(-26f to -142f, 26f to -142f, 0f to -192f), c("#6a645e"), INK, 2.4f)
            }
            "motor" -> ToonPropsAndItems.drawAlas(canvas, "motor_merah", t, 0.9f)
            "bangku" -> ToonPropsAndItems.drawAlas(canvas, "bangku", t, 0.9f)
            "saung" -> ToonPropsAndItems.drawAlas(canvas, "saung", t, 0.8f)
            "pos_ronda" -> ToonPropsAndItems.drawAlas(canvas, "pos_ronda", t, 0.85f)
            "kapalkaram" -> {
                canvas.rotate(-14f)
                ToonMath.shape(canvas, listOf(-92f to -16f, 92f to -16f, 64f to 22f, -64f to 22f), c("#5a3a22"), INK, 2.4f)
                ToonMath.line(canvas, -12f, -16f, -4f, -108f, c("#4a2e18"), 7f)
            }
            "pot" -> ToonPropsAndItems.drawItem(canvas, "pot_bunga", t, 1.8f)
            "meja" -> {
                ToonMath.rect(canvas, -58f, -54f, 116f, 12f, c("#9a6432"), INK, 2f)
                ToonMath.rect(canvas, -48f, -42f, 10f, 42f, c("#6a4220"), INK, 1.8f)
                ToonMath.rect(canvas, 38f, -42f, 10f, 42f, c("#6a4220"), INK, 1.8f)
            }
            "lemari", "rak" -> {
                ToonMath.rect(canvas, -44f, -138f, 88f, 138f, c("#8a5a2e"), INK, 2.2f, 3f)
                for (yy in -108..-30 step 36) ToonMath.line(canvas, -42f, yy.toFloat(), 42f, yy.toFloat(), INK, 2f)
            }
            "sofa" -> {
                ToonMath.rect(canvas, -76f, -72f, 152f, 52f, c("#3a7a6a"), INK, 2.2f, 12f)
                ToonMath.rect(canvas, -76f, -42f, 152f, 36f, c("#4fa28e"), INK, 2.2f, 8f)
            }
            "tv" -> ToonPropsAndItems.drawItem(canvas, "televisi", t, 1.8f)
            "kompor" -> {
                // Upgraded stove with flickering blue flames, simmering pot & rising steam
                ToonMath.rect(canvas, -52f, -58f, 104f, 58f, c("#dbe2e8"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -52f, -58f, 104f, 12f, c("#94a3b8"), INK, 1.8f, 2f)
                ToonMath.circ(canvas, -26f, -32f, 6f, c("#1e293b"), INK, 1.2f)
                ToonMath.circ(canvas, 26f, -32f, 6f, c("#1e293b"), INK, 1.2f)
                // Flickering gas flames
                val fl = sin(t * 18f) * 3f
                ToonMath.oval(canvas, -24f, -62f, 12f, 5f + abs(fl) * 0.6f, c("#38bdf8"), null, 0f)
                ToonMath.oval(canvas, 24f, -62f, 12f, 5f + abs(fl) * 0.6f, c("#38bdf8"), null, 0f)
                // Boiling pot (panci) on left burner
                ToonMath.rect(canvas, -42f, -90f, 36f, 26f, c("#cbd5e1"), INK, 2f, 3f)
                ToonMath.oval(canvas, -24f, -90f, 18f, 5f, c("#94a3b8"), INK, 1.6f)
                // Wajan (wok) on right burner
                canvas.drawArc(RectF(6f, -86f, 44f, -56f), 0f, 180f, true, ToonMath.makeFill(c("#334155")))
                canvas.drawArc(RectF(6f, -86f, 44f, -56f), 0f, 180f, true, ToonMath.makeStroke(INK, 2f))
                // Steam puffs
                for (si in 0..2) {
                    val sp = (t * 0.85f + si * 0.33f) % 1f
                    ToonMath.circ(canvas, -24f + sin(t * 4f + si) * 8f, -96f - sp * 34f, 6f + sp * 4f, ToonMath.withAlpha(Color.WHITE, (1f - sp) * 0.6f), null, 0f)
                }
            }
            "bedug" -> {
                // Iconic mosque wooden bedug drum on A-frame stand
                ToonMath.line(canvas, -42f, 0f, -26f, -68f, c("#78350f"), 7f)
                ToonMath.line(canvas, 42f, 0f, 26f, -68f, c("#78350f"), 7f)
                ToonMath.line(canvas, -36f, -20f, 36f, -20f, c("#78350f"), 5f)
                ToonMath.rect(canvas, -46f, -88f, 92f, 48f, c("#92400e"), INK, 2.4f, 10f)
                ToonMath.oval(canvas, -44f, -64f, 11f, 24f, c("#fef3c7"), INK, 2.2f)
                ToonMath.oval(canvas, 44f, -64f, 11f, 24f, c("#fef3c7"), INK, 2.2f)
                ToonMath.line(canvas, -26f, -88f, -26f, -40f, c("#ca8a04"), 3f)
                ToonMath.line(canvas, 26f, -88f, 26f, -40f, c("#ca8a04"), 3f)
                // Drum mallet hanging on top
                ToonMath.line(canvas, -8f, -98f, 24f, -92f, c("#78350f"), 4f)
                ToonMath.circ(canvas, 26f, -92f, 7f, c("#f8fafc"), INK, 1.8f)
            }
            "menara_masjid" -> {
                ToonMath.rect(canvas, -24f, -192f, 48f, 192f, c("#f8fafc"), INK, 2.4f, 3f)
                ToonMath.rect(canvas, -30f, -150f, 60f, 12f, c("#eab308"), INK, 2f, 2f)
                ToonMath.rect(canvas, -24f, -38f, 48f, 38f, c("#059669"), INK, 2f)
                canvas.drawArcCompat(-28f, -234f, 28f, -170f, 180f, 180f, c("#059669"), INK, 2.4f)
                ToonMath.line(canvas, 0f, -234f, 0f, -258f, c("#eab308"), 3.2f)
                ToonMath.circ(canvas, 0f, -262f, 6f, c("#eab308"), INK, 1.2f)
            }
            "tempat_wudhu" -> {
                ToonMath.rect(canvas, -68f, -72f, 136f, 72f, c("#e2e8f0"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -68f, -16f, 136f, 16f, c("#0284c7"), INK, 1.8f)
                listOf(-38f, 0f, 38f).forEachIndexed { idx, fx ->
                    ToonMath.line(canvas, fx, -48f, fx, -36f, c("#475569"), 5f)
                    ToonMath.line(canvas, fx, -36f, fx + 10f, -36f, c("#475569"), 5f)
                    val dropY = -32f + ((t * 2.2f + idx * 0.35f) % 1f) * 20f
                    ToonMath.line(canvas, fx + 10f, -34f, fx + 10f, dropY, c("#7dd3fc"), 3f)
                }
            }
            "mimbar" -> {
                ToonMath.rect(canvas, -34f, -112f, 68f, 112f, c("#78350f"), INK, 2.4f, 4f)
                ToonMath.rect(canvas, -38f, -118f, 76f, 14f, c("#ca8a04"), INK, 2f, 3f)
                ToonMath.rect(canvas, -22f, -88f, 44f, 52f, c("#92400e"), c("#fde047"), 1.8f, 4f)
                ToonMath.rect(canvas, -42f, -20f, 84f, 20f, c("#5c2808"), INK, 2f)
            }
            "kotak_amal" -> {
                ToonMath.rect(canvas, -22f, -52f, 44f, 52f, c("#059669"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -25f, -56f, 50f, 10f, c("#eab308"), INK, 1.8f, 2f)
                ToonMath.rect(canvas, -10f, -54f, 20f, 4f, INK, null, 0f)
                ToonMath.circ(canvas, 0f, -28f, 8f, c("#fde047"), null, 0f)
            }
            "sajadah" -> {
                ToonMath.shape(canvas, listOf(-38f to -14f, 38f to -14f, 48f to 10f, -48f to 10f), c("#059669"), INK, 2f)
                ToonMath.shape(canvas, listOf(-26f to -10f, 26f to -10f, 32f to 6f, -32f to 6f), c("#047857"), c("#fde047"), 1.5f)
            }
            "tikar_masjid" -> {
                ToonMath.shape(canvas, listOf(-86f to -16f, 86f to -16f, 102f to 12f, -102f to 12f), c("#065f46"), INK, 2.2f)
                ToonMath.line(canvas, -84f, -6f, 84f, -6f, c("#fbbf24"), 2.5f)
                ToonMath.line(canvas, -92f, 4f, 92f, 4f, c("#fbbf24"), 2.5f)
            }
            "lentera_masjid" -> {
                ToonMath.line(canvas, 0f, -120f, 0f, -66f, c("#ca8a04"), 3f)
                ToonMath.oval(canvas, 0f, -48f, 18f, 22f, c("#fde047"), c("#92400e"), 2.2f)
                ToonMath.circ(canvas, 0f, -48f, 34f, ToonMath.withAlpha(c("#fef08a"), 0.25f), null, 0f)
            }
            "rak_piring" -> {
                ToonMath.rect(canvas, -38f, -108f, 76f, 108f, c("#cbd5e1"), INK, 2.2f, 4f)
                listOf(-82f, -48f, -16f).forEach { ry ->
                    ToonMath.line(canvas, -34f, ry, 34f, ry, c("#475569"), 3.2f)
                    listOf(-20f, 0f, 20f).forEach { px ->
                        ToonMath.oval(canvas, px, ry - 10f, 8f, 11f, Color.WHITE, c("#0284c7"), 1.5f)
                    }
                }
            }
            "wajan" -> {
                canvas.drawArc(RectF(-34f, -34f, 34f, -2f), 0f, 180f, true, ToonMath.makeFill(c("#334155")))
                canvas.drawArc(RectF(-34f, -34f, 34f, -2f), 0f, 180f, true, ToonMath.makeStroke(INK, 2.4f))
                ToonMath.line(canvas, 32f, -20f, 58f, -32f, c("#1e293b"), 5f)
            }
            "panci" -> {
                ToonMath.rect(canvas, -28f, -42f, 56f, 40f, c("#e2e8f0"), INK, 2.2f, 4f)
                ToonMath.oval(canvas, 0f, -42f, 28f, 7f, c("#94a3b8"), INK, 1.8f)
                ToonMath.circ(canvas, 0f, -49f, 5f, c("#334155"), INK, 1.4f)
            }
            "magic_com" -> {
                ToonMath.rect(canvas, -24f, -44f, 48f, 44f, c("#f8fafc"), INK, 2.2f, 10f)
                ToonMath.rect(canvas, -24f, -44f, 48f, 14f, c("#ec4899"), INK, 1.8f, 6f)
                ToonMath.circ(canvas, 0f, -18f, 5f, c("#22c55e"), INK, 1.2f)
            }
            "galon", "dispenser" -> {
                ToonMath.rect(canvas, -20f, -46f, 40f, 46f, c("#f1f5f9"), INK, 2f, 4f)
                ToonMath.rect(canvas, -16f, -86f, 32f, 40f, c("#38bdf8"), INK, 2f, 8f)
                ToonMath.rect(canvas, -7f, -94f, 14f, 8f, c("#0284c7"), INK, 1.5f)
            }
            "tabung_gas" -> {
                ToonMath.oval(canvas, 0f, -26f, 20f, 26f, c("#22c55e"), INK, 2.2f)
                ToonMath.rect(canvas, -10f, -56f, 20f, 10f, c("#15803d"), INK, 1.8f, 3f)
            }
            "kulkas" -> {
                ToonMath.rect(canvas, -34f, -142f, 68f, 142f, c("#e0f2fe"), INK, 2.4f, 8f)
                ToonMath.line(canvas, -34f, -92f, 34f, -92f, INK, 2.4f)
                ToonMath.rect(canvas, 18f, -124f, 5f, 20f, c("#64748b"), INK, 1.2f, 2f)
                ToonMath.rect(canvas, 18f, -76f, 5f, 28f, c("#64748b"), INK, 1.2f, 2f)
            }
            "jemuran" -> {
                ToonMath.line(canvas, -68f, 0f, -68f, -92f, c("#64748b"), 5f)
                ToonMath.line(canvas, 68f, 0f, 68f, -92f, c("#64748b"), 5f)
                ToonMath.line(canvas, -68f, -86f, 68f, -86f, c("#334155"), 3f)
                val sw = sin(t * 2.4f) * 4f
                listOf(-38f to c("#ef4444"), 0f to c("#3b82f6"), 38f to c("#facc15")).forEach { (cx, col) ->
                    ToonMath.shape(canvas, listOf(cx - 14f to -86f, cx + 14f to -86f, cx + 16f + sw to -44f, cx - 16f + sw to -44f), col, INK, 1.8f)
                }
            }
            "kendi" -> {
                ToonMath.circ(canvas, 0f, -20f, 18f, c("#b45309"), INK, 2f)
                ToonMath.rect(canvas, -7f, -46f, 14f, 16f, c("#92400e"), INK, 1.8f, 3f)
                ToonMath.oval(canvas, 0f, -46f, 10f, 4f, c("#78350f"), INK, 1.6f)
            }
            "tampah" -> {
                ToonMath.oval(canvas, 0f, -12f, 36f, 14f, c("#d97706"), INK, 2.2f)
                ToonMath.oval(canvas, 0f, -14f, 28f, 9f, c("#fde68a"), null, 0f)
            }
            "pohon_beringin" -> {
                ToonMath.rect(canvas, -22f, -118f, 44f, 118f, c("#4a3728"), INK, 2.6f)
                listOf(-58f, -34f, 34f, 58f).forEach { rx ->
                    ToonMath.line(canvas, rx, -108f, rx + sin(t * 1.4f + rx) * 4f, -12f, c("#5c4033"), 3.4f)
                }
                ToonMath.rimbunDaun(canvas, 0f, -138f, 92f, 64f, c("#14532d"), seed)
                ToonMath.rimbunDaun(canvas, -22f, -158f, 64f, 44f, c("#166534"), seed + 3)
            }
            "nisan" -> {
                val tilt = (ToonMath.rnd(seed) - 0.5f) * 14f
                canvas.rotate(tilt)
                ToonMath.rect(canvas, -18f, -48f, 36f, 48f, c("#94a3b8"), INK, 2.2f, 14f)
                ToonMath.rect(canvas, -24f, -10f, 48f, 10f, c("#64748b"), INK, 1.8f, 2f)
                ToonMath.line(canvas, -8f, -34f, 8f, -34f, c("#475569"), 2.4f)
                ToonMath.line(canvas, -6f, -24f, 6f, -24f, c("#475569"), 2f)
            }
            "keranda" -> {
                ToonMath.line(canvas, -74f, -14f, 74f, -14f, c("#78350f"), 6f)
                ToonMath.rect(canvas, -54f, -44f, 108f, 32f, c("#15803d"), INK, 2.4f, 10f)
                ToonMath.line(canvas, -54f, -28f, 54f, -28f, c("#fde047"), 3f)
            }
            "bulu_ayam" -> {
                // Cluster of colorful chicken feathers resting / fluttering
                listOf(Triple(-22f, -14f, -25f), Triple(0f, -20f, 12f), Triple(22f, -12f, 38f)).forEachIndexed { idx, (fx, fy, ang) ->
                    canvas.save()
                    canvas.translate(fx, fy + sin(t * 2.8f + idx) * 4f)
                    canvas.rotate(ang + sin(t * 3.2f + idx) * 8f)
                    ToonPropsAndItems.drawItem(canvas, "bulu_ayam", t, 1.4f)
                    canvas.restore()
                }
            }
            "kemoceng" -> ToonPropsAndItems.drawItem(canvas, "kemoceng", t, 1.9f)
            "pompa_bensin" -> {
                ToonMath.rect(canvas, -28f, -118f, 56f, 118f, c("#dc2626"), INK, 2.4f, 6f)
                ToonMath.rect(canvas, -22f, -108f, 44f, 34f, c("#f8fafc"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -16f, -100f, 32f, 16f, c("#0f172a"), null, 0f, 2f)
                ToonMath.rect(canvas, -34f, -12f, 68f, 12f, c("#94a3b8"), INK, 1.8f, 2f)
                // Hose & nozzle
                val hose = Path().apply {
                    moveTo(28f, -82f)
                    quadTo(52f, -44f, 32f, -26f)
                    quadTo(18f, -16f, 30f, -52f)
                }
                canvas.drawPath(hose, ToonMath.makeStroke(c("#1e293b"), 4.2f))
                ToonMath.rect(canvas, 24f, -72f, 10f, 22f, c("#16a34a"), INK, 1.4f, 2f)
            }
            "papan_spbu" -> {
                ToonMath.rect(canvas, -28f, -168f, 56f, 168f, c("#f8fafc"), INK, 2.4f, 4f)
                ToonMath.rect(canvas, -28f, -168f, 56f, 30f, c("#dc2626"), INK, 2f, 4f)
                ToonMath.rect(canvas, -22f, -126f, 44f, 22f, c("#0284c7"), INK, 1.5f, 3f)
                ToonMath.rect(canvas, -22f, -96f, 44f, 22f, c("#16a34a"), INK, 1.5f, 3f)
                ToonMath.rect(canvas, -22f, -66f, 44f, 22f, c("#f59e0b"), INK, 1.5f, 3f)
            }
            "papan_parkir" -> {
                ToonMath.rect(canvas, -5f, -138f, 10f, 138f, c("#64748b"), INK, 2f)
                ToonMath.rect(canvas, -26f, -172f, 52f, 52f, c("#1d4ed8"), Color.WHITE, 3f, 8f)
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = 34f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD
                }
                canvas.drawText("P", 0f, -134f, tp)
            }
            "palang_parkir" -> {
                ToonMath.rect(canvas, -22f, -74f, 44f, 74f, c("#facc15"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -12f, -66f, 24f, 18f, c("#1e293b"), null, 0f, 2f)
                ToonMath.rect(canvas, 0f, -54f, 118f, 12f, Color.WHITE, INK, 1.8f, 3f)
                for (bx in 16..96 step 28) {
                    ToonMath.rect(canvas, bx.toFloat(), -54f, 14f, 12f, c("#dc2626"), null, 0f)
                }
            }
            "kerucut" -> {
                ToonMath.shape(canvas, listOf(-22f to 0f, 22f to 0f, 6f to -54f, -6f to -54f), c("#f97316"), INK, 2f)
                ToonMath.rect(canvas, -13f, -26f, 26f, 9f, Color.WHITE, null, 0f)
                ToonMath.rect(canvas, -26f, -6f, 52f, 6f, c("#ea580c"), INK, 1.8f, 2f)
            }
            "kandang_ayam" -> {
                // Raised wooden chicken coop with wire mesh, perch, hay & fluttering feathers
                ToonMath.rect(canvas, -68f, -22f, 10f, 22f, c("#78350f"), INK, 1.8f)
                ToonMath.rect(canvas, 58f, -22f, 10f, 22f, c("#78350f"), INK, 1.8f)
                ToonMath.rect(canvas, -74f, -92f, 148f, 74f, c("#b45309"), INK, 2.4f, 4f)
                // Wire-mesh front opening
                ToonMath.rect(canvas, -58f, -78f, 116f, 46f, c("#451a03"), INK, 1.8f, 2f)
                for (wx in -44..44 step 18) ToonMath.line(canvas, wx.toFloat(), -78f, wx.toFloat(), -32f, c("#cbd5e1"), 1.5f)
                ToonMath.line(canvas, -58f, -55f, 58f, -55f, c("#cbd5e1"), 1.5f)
                // Sloped zinc/wood roof
                ToonMath.shape(canvas, listOf(-88f to -86f, 88f to -86f, 64f to -124f, -64f to -124f), c("#dc2626"), INK, 2.4f)
                // Scattered feathers at coop foot
                ToonPropsAndItems.drawItem(canvas, "bulu_ayam", t, 0.9f)
            }
            "kandang_sapi" -> {
                ToonMath.rect(canvas, -96f, -108f, 14f, 108f, c("#78350f"), INK, 2.2f)
                ToonMath.rect(canvas, 82f, -108f, 14f, 108f, c("#78350f"), INK, 2.2f)
                ToonMath.rect(canvas, -92f, -72f, 184f, 12f, c("#92400e"), INK, 1.8f)
                ToonMath.rect(canvas, -92f, -42f, 184f, 12f, c("#92400e"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-116f to -102f, 116f to -102f, 82f to -156f, -82f to -156f), c("#d97706"), INK, 2.6f)
            }
            "palungan" -> {
                ToonMath.shape(canvas, listOf(-56f to -34f, 56f to -34f, 44f to 0f, -44f to 0f), c("#92400e"), INK, 2.2f)
                ToonMath.oval(canvas, 0f, -34f, 46f, 12f, c("#facc15"), INK, 1.6f)
            }
            "pancuran" -> {
                ToonMath.rect(canvas, -42f, -76f, 16f, 76f, c("#3f7e24"), INK, 2f, 4f)
                ToonMath.rect(canvas, -38f, -66f, 66f, 12f, c("#65a30d"), INK, 1.8f, 4f)
                val flow = (t * 3.5f) % 1f
                ToonMath.line(canvas, 28f, -56f, 38f, -4f + flow * 4f, c("#7dd3fc"), 5f)
                ToonMath.oval(canvas, 38f, 0f, 22f + sin(t * 6f) * 4f, 7f, ToonMath.withAlpha(Color.WHITE, 0.55f), null, 0f)
            }
            "antena_tv" -> {
                ToonMath.line(canvas, 0f, 0f, 0f, -158f, c("#64748b"), 4.5f)
                ToonMath.line(canvas, -48f, -138f, 48f, -148f, c("#94a3b8"), 3.5f)
                for (ax in listOf(-32f, -12f, 8f, 28f)) {
                    ToonMath.line(canvas, ax, -162f, ax, -122f, c("#cbd5e1"), 2.4f)
                }
            }
            "toren_air" -> {
                ToonMath.line(canvas, -28f, 0f, -20f, -46f, c("#334155"), 5f)
                ToonMath.line(canvas, 28f, 0f, 20f, -46f, c("#334155"), 5f)
                ToonMath.line(canvas, -24f, -24f, 24f, -24f, c("#334155"), 4f)
                ToonMath.rect(canvas, -34f, -118f, 68f, 74f, c("#f97316"), INK, 2.4f, 14f)
                ToonMath.rect(canvas, -14f, -128f, 28f, 12f, c("#1e293b"), INK, 1.8f, 3f)
                ToonMath.line(canvas, -32f, -92f, 32f, -92f, c("#c2410c"), 2.5f)
                ToonMath.line(canvas, -32f, -68f, 32f, -68f, c("#c2410c"), 2.5f)
            }
            "ban_bekas" -> {
                listOf(-12f, -32f, -52f).forEach { by ->
                    ToonMath.oval(canvas, 0f, by, 30f, 13f, c("#1e293b"), INK, 2.2f)
                    ToonMath.oval(canvas, 0f, by, 14f, 5f, c("#475569"), INK, 1.4f)
                }
            }
            "kompresor" -> {
                ToonMath.rect(canvas, -42f, -54f, 84f, 38f, c("#dc2626"), INK, 2.4f, 16f)
                ToonMath.circ(canvas, -26f, -10f, 10f, c("#1e293b"), INK, 2f)
                ToonMath.circ(canvas, 26f, -10f, 10f, c("#1e293b"), INK, 2f)
                ToonMath.rect(canvas, -16f, -84f, 32f, 30f, c("#475569"), INK, 2f, 4f)
                ToonMath.circ(canvas, 28f, -68f, 10f, Color.WHITE, INK, 1.8f)
            }
            "keran_air" -> {
                ToonMath.rect(canvas, -8f, -68f, 16f, 68f, c("#64748b"), INK, 2f, 3f)
                ToonMath.line(canvas, 0f, -56f, 22f, -56f, c("#94a3b8"), 6f)
                ToonMath.line(canvas, 22f, -56f, 22f, -44f, c("#94a3b8"), 5f)
                ToonMath.rect(canvas, 4f, -30f, 36f, 30f, c("#0284c7"), INK, 2f, 4f)
            }
            "rak_kelontong" -> {
                ToonMath.rect(canvas, -46f, -108f, 92f, 108f, c("#e2e8f0"), INK, 2.2f, 4f)
                for (ry in listOf(-82f, -52f, -22f)) {
                    ToonMath.line(canvas, -42f, ry, 42f, ry, c("#475569"), 3f)
                    listOf(-28f to c("#ef4444"), -8f to c("#facc15"), 12f to c("#22c55e"), 30f to c("#3b82f6")).forEach { (sx, col) ->
                        ToonMath.rect(canvas, sx - 7f, ry - 18f, 14f, 18f, col, INK, 1.3f, 2f)
                    }
                }
            }
            "ember_air" -> ToonPropsAndItems.drawItem(canvas, "ember_air", t, 1.6f)
            "gelas_teh" -> ToonPropsAndItems.drawItem(canvas, "gelas_teh", t, 1.5f)
            "kasur" -> ToonPropsAndItems.drawAlas(canvas, "kasur", t, 0.7f)
            "gawang" -> {
                // 3D netted football goal
                ToonMath.shape(
                    canvas,
                    listOf(-78f to -94f, 78f to -94f, 92f to -16f, -92f to -16f),
                    ToonMath.withAlpha(Color.WHITE, 0.16f),
                    Color.argb(140, 255, 255, 255),
                    1.6f
                )
                for (gx in -64..64 step 16) {
                    ToonMath.line(canvas, gx.toFloat(), -94f, gx * 1.12f, -10f, Color.argb(120, 255, 255, 255), 1.3f)
                }
                for (gy in -80..-16 step 16) {
                    ToonMath.line(canvas, -84f, gy.toFloat(), 84f, gy.toFloat(), Color.argb(120, 255, 255, 255), 1.3f)
                }
                ToonMath.line(canvas, -78f, 0f, -78f, -94f, Color.WHITE, 7f)
                ToonMath.line(canvas, 78f, 0f, 78f, -94f, Color.WHITE, 7f)
                ToonMath.line(canvas, -78f, -94f, 78f, -94f, Color.WHITE, 7f)
                ToonMath.line(canvas, -78f, -94f, -92f, -14f, Color.argb(200, 230, 238, 245), 3.5f)
                ToonMath.line(canvas, 78f, -94f, 92f, -14f, Color.argb(200, 230, 238, 245), 3.5f)
            }
            "papan_skor" -> {
                ToonMath.rect(canvas, -6f, -152f, 12f, 152f, c("#374151"), INK, 2f)
                ToonMath.rect(canvas, -68f, -166f, 136f, 68f, c("#0f172a"), c("#cbd5e1"), 3f, 6f)
                ToonMath.rect(canvas, -58f, -156f, 116f, 48f, c("#1e293b"), null, 0f, 4f)
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = c("#facc15")
                    textSize = 26f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.DEFAULT_BOLD
                }
                canvas.drawText("2 - 1", 0f, -124f, tp)
                tp.textSize = 11f; tp.color = c("#38bdf8")
                canvas.drawText("GARUDA   LAWAN", 0f, -144f, tp)
            }
            "lampu_stadion" -> {
                ToonMath.rect(canvas, -6f, -210f, 12f, 210f, c("#94a3b8"), INK, 2f)
                ToonMath.rect(canvas, -42f, -242f, 84f, 36f, c("#1e293b"), INK, 2.2f, 4f)
                for (r in 0..1) for (col in 0..3) {
                    ToonMath.circ(canvas, -28f + col * 19f, -232f + r * 14f, 5.5f, c("#fff9c4"), null, 0f)
                }
                ToonMath.circ(canvas, 0f, -224f, 52f, ToonMath.withAlpha(c("#fff7a8"), 0.22f), null, 0f)
            }
            "bangku_cadangan" -> {
                ToonMath.rect(canvas, -76f, -84f, 152f, 84f, ToonMath.withAlpha(c("#bae6fd"), 0.45f), c("#334155"), 2.4f, 6f)
                ToonMath.rect(canvas, -82f, -92f, 164f, 16f, c("#1e3a8a"), INK, 2f, 4f)
                ToonMath.rect(canvas, -68f, -34f, 136f, 12f, c("#dc2626"), INK, 1.8f, 2f)
            }
            "tank" -> {
                // Olive battle tank
                ToonMath.rect(canvas, -86f, -28f, 172f, 30f, c("#272c24"), INK, 2.6f, 14f)
                for (wx in -64..64 step 32) {
                    ToonMath.circ(canvas, wx.toFloat(), -13f, 11f, c("#4b5542"), INK, 2f)
                    ToonMath.circ(canvas, wx.toFloat(), -13f, 4f, c("#1f241c"), null, 0f)
                }
                ToonMath.shape(canvas, listOf(-78f to -28f, 78f to -28f, 64f to -58f, -64f to -58f), c("#4f613b"), INK, 2.4f)
                ToonMath.rect(canvas, -36f, -86f, 72f, 30f, c("#5c7046"), INK, 2.4f, 10f)
                // Cannon barrel
                ToonMath.rect(canvas, 34f, -78f, 78f, 11f, c("#3b4a2e"), INK, 2.2f, 3f)
                ToonMath.rect(canvas, 104f, -81f, 12f, 17f, c("#2e3824"), INK, 2f, 2f)
                // Emblem star
                ToonMath.circ(canvas, 0f, -71f, 7f, c("#facc15"), null, 0f)
            }
            "barikade" -> {
                // Stacked sandbags wall
                val bagCols = listOf(c("#bfa275"), c("#a88c60"), c("#c9ad82"))
                for (row in 0..2) {
                    val count = 4 - (row % 2)
                    val startX = -(count * 32f) * 0.5f + 16f
                    for (i in 0 until count) {
                        ToonMath.oval(canvas, startX + i * 32f, -10f - row * 17f, 20f, 10f, bagCols[(i + row) % bagCols.size], INK, 2f)
                    }
                }
            }
            "tenda_militer" -> {
                ToonMath.shape(canvas, listOf(-86f to 0f, 86f to 0f, 64f to -86f, -64f to -86f), c("#52633e"), INK, 2.4f)
                ToonMath.shape(canvas, listOf(-72f to -82f, 72f to -82f, 0f to -126f), c("#3f4f2e"), INK, 2.4f)
                ToonMath.shape(canvas, listOf(-26f to 0f, 26f to 0f, 20f to -64f, -20f to -64f), c("#22261c"), INK, 2f)
                ToonMath.line(canvas, 0f, -126f, 0f, -158f, c("#d6d3d1"), 3.5f)
                ToonMath.rect(canvas, 2f, -156f, 34f, 11f, c("#dc2626"), INK, 1.4f)
                ToonMath.rect(canvas, 2f, -145f, 34f, 11f, Color.WHITE, INK, 1.4f)
            }
            "meriam" -> {
                ToonMath.shape(canvas, listOf(-56f to -34f, 54f to -54f, 56f to -36f, -54f to -14f), c("#334155"), INK, 2.4f)
                ToonMath.rect(canvas, -62f, -38f, 14f, 28f, c("#1e293b"), INK, 2f, 4f)
                ToonMath.line(canvas, -6f, -22f, -48f, -2f, c("#6b4423"), 8f)
                ToonMath.circ(canvas, 0f, -22f, 22f, c("#784c26"), INK, 2.6f)
                ToonMath.circ(canvas, 0f, -22f, 12f, c("#4a2f16"), INK, 2f)
                ToonMath.circ(canvas, 0f, -22f, 5f, c("#cbd5e1"), null, 0f)
            }
            "kawat_duri" -> {
                ToonMath.line(canvas, -42f, 0f, -14f, -54f, c("#5a3e28"), 6f)
                ToonMath.line(canvas, -14f, 0f, -42f, -54f, c("#5a3e28"), 6f)
                ToonMath.line(canvas, 14f, 0f, 42f, -54f, c("#5a3e28"), 6f)
                ToonMath.line(canvas, 42f, 0f, 14f, -54f, c("#5a3e28"), 6f)
                for (yy in listOf(-40f, -24f)) {
                    ToonMath.line(canvas, -48f, yy, 48f, yy, c("#334155"), 2.4f)
                    for (xx in -36..36 step 18) {
                        ToonMath.circ(canvas, xx.toFloat(), yy, 4f, null, c("#1e293b"), 1.6f)
                    }
                }
            }
            "helikopter_parkir" -> {
                val bladeLen = 68f + sin(t * 28f) * 18f
                ToonMath.line(canvas, -bladeLen, -74f, bladeLen, -74f, c("#1f2937"), 5f)
                ToonMath.line(canvas, 0f, -56f, 0f, -74f, c("#374151"), 5f)
                ToonMath.line(canvas, -42f, -34f, -88f, -42f, c("#4b553e"), 9f)
                ToonMath.oval(canvas, 0f, -38f, 48f, 22f, c("#4b5d36"), INK, 2.4f)
                ToonMath.oval(canvas, 22f, -42f, 20f, 12f, c("#38bdf8"), INK, 1.8f)
                ToonMath.line(canvas, -32f, -6f, 38f, -6f, c("#1f2937"), 4.5f)
                ToonMath.line(canvas, -16f, -18f, -16f, -6f, c("#1f2937"), 3.5f)
                ToonMath.line(canvas, 16f, -18f, 16f, -6f, c("#1f2937"), 3.5f)
            }
            "ayunan" -> {
                ToonMath.line(canvas, -58f, 0f, -32f, -124f, c("#d84a2a"), 5f)
                ToonMath.line(canvas, 58f, 0f, 32f, -124f, c("#d84a2a"), 5f)
                ToonMath.line(canvas, -34f, -124f, 34f, -124f, c("#2a6ad8"), 6f)
                ToonMath.line(canvas, -12f, -124f, -12f, -44f, INK, 2f)
                ToonMath.line(canvas, 12f, -124f, 12f, -44f, INK, 2f)
                ToonMath.rect(canvas, -22f, -46f, 44f, 9f, c("#ffd21a"), INK, 1.6f)
            }
            "kandang" -> {
                ToonMath.rect(canvas, -68f, -74f, 136f, 74f, c("#9a6432"), INK, 2.2f)
                ToonMath.shape(canvas, listOf(-80f to -70f, 80f to -70f, 0f to -118f), c("#b84a2a"), INK, 2.2f)
            }
            "jaring" -> {
                ToonMath.line(canvas, -52f, 0f, -52f, -86f, c("#6a4220"), 4f)
                ToonMath.line(canvas, 52f, 0f, 52f, -86f, c("#6a4220"), 4f)
                ToonMath.shape(canvas, listOf(-52f to -82f, 52f to -82f, 46f to -28f, -46f to -28f),
                    ToonMath.withAlpha(c("#e8dcc8"), 0.5f), INK, 1.6f)
            }
            else -> ToonMath.rimbunDaun(canvas, 0f, -26f, 32f, 24f, c("#3c9e38"), seed)
        }
        canvas.restore()
    }

    private fun drawArchedFrond(canvas: Canvas, x: Float, y: Float, len: Float, wid: Float, angDeg: Float, col: Int) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angDeg)
        val p = Path().apply {
            moveTo(0f, 0f)
            quadTo(len * 0.45f, -wid * 0.9f, len, wid * 0.14f)
            quadTo(len * 0.48f, wid * 0.45f, 0f, 0f)
            close()
        }
        canvas.drawPath(p, ToonMath.makeFill(col))
        canvas.drawPath(p, ToonMath.makeStroke(INK, 1.7f))
        // Glowing leaf rib highlight
        val rib = Path().apply {
            moveTo(2f, -0.5f)
            quadTo(len * 0.48f, -wid * 0.25f, len * 0.9f, wid * 0.1f)
        }
        canvas.drawPath(rib, ToonMath.makeStroke(ToonMath.withAlpha(c("#d8ff96"), 0.65f), 1.8f))
        canvas.restore()
    }

    /** Draw crops across the background/foreground field strip using the 55-crop catalog & 3 stages. */
    fun drawCrop(c: Canvas, crop: CropSpec, stage: String, x: Float, y: Float, scale: Float, t: Float, seed: Int) {
        val stageMul = when (stage) {
            "bibit" -> 0.46f
            "kuning" -> 1.1f
            else -> 0.88f
        }
        val leafCol = if (stage == "kuning") ToonMath.colorMix(crop.leafColor, c("#e6b828"), 0.72f) else crop.leafColor
        val darkLeaf = ToonMath.colorMix(leafCol, INK, 0.25f)
        val hiLeaf = ToonMath.colorMix(leafCol, Color.WHITE, 0.28f)
        val breeze = sin(t * 2.1f + seed * 0.75f) + sin(t * 3.4f + seed * 1.3f) * 0.35f
        val sway = breeze * 4.5f * scale
        val h = 44f * crop.height * stageMul * scale

        c.save()
        c.translate(x, y)
        // Soft ground shadow
        ToonMath.oval(c, 0f, 2f * scale, 16f * scale, 4.2f * scale, ToonMath.withAlpha(c("#161008"), 0.18f), null, 0f)
        when (crop.form) {
            "padi" -> {
                for (i in -3..3) {
                    val bx = i * 3.8f * scale
                    val tipX = bx + sway + i * 3.4f * scale
                    val tipY = -h * (0.85f + (i and 1) * 0.15f)
                    val blade = Path().apply {
                        moveTo(bx, 0f)
                        quadTo(bx + sway * 0.4f + i * 1.5f * scale, -h * 0.52f, tipX, tipY)
                    }
                    c.drawPath(blade, ToonMath.makeStroke(if (i % 2 == 0) leafCol else hiLeaf, (2.6f * scale).coerceAtLeast(1.3f)))
                    if (stage == "kuning") {
                        // Drooping golden rice panicle
                        val droopX = tipX + (if (i >= 0) 6f else -6f) * scale + sway * 0.3f
                        val droopY = tipY + 8f * scale
                        val pan = Path().apply {
                            moveTo(tipX, tipY)
                            quadTo((tipX + droopX) * 0.5f, tipY - 2f * scale, droopX, droopY)
                        }
                        c.drawPath(pan, ToonMath.makeStroke(c("#f4c822"), (3.2f * scale).coerceAtLeast(1.6f)))
                        ToonMath.oval(c, droopX, droopY, 3.2f * scale, 5.2f * scale, c("#ffd83a"), c("#a67408"), 0.8f)
                    }
                }
            }
            "palem" -> {
                val tx = sway * 0.35f
                val trunk = Path().apply {
                    moveTo(-4.5f * scale, 0f)
                    quadTo(-2f * scale + tx * 0.4f, -h * 0.5f, -3f * scale + tx, -h)
                    lineTo(3f * scale + tx, -h)
                    quadTo(3f * scale + tx * 0.4f, -h * 0.5f, 4.5f * scale, 0f)
                    close()
                }
                c.drawPath(trunk, ToonMath.makeFill(c("#7a5830")))
                c.drawPath(trunk, ToonMath.makeStroke(INK, 1f))
                listOf(-155f, -125f, -92f, -56f, -24f, 12f, 172f).forEachIndexed { idx, ang ->
                    drawArchedFrond(c, tx, -h, 29f * scale, 8.5f * scale, ang + breeze * 3.8f, if (idx % 2 == 0) leafCol else hiLeaf)
                }
                if (crop.fruitColor != null && stage != "bibit") {
                    ToonMath.circ(c, tx - 3f * scale, -h + 5f * scale, 4.8f * scale, crop.fruitColor, INK, 1f)
                    ToonMath.circ(c, tx + 3.5f * scale, -h + 6f * scale, 4.6f * scale, crop.fruitColor, INK, 1f)
                    ToonMath.circ(c, tx - 4f * scale, -h + 3.5f * scale, 1.5f * scale, ToonMath.withAlpha(Color.WHITE, 0.6f), null, 0f)
                }
            }
            "pohon" -> {
                ToonMath.rect(c, -4.5f * scale, -h * 0.58f, 9f * scale, h * 0.58f, c("#7a4a24"), INK, 1.1f, 2f)
                c.save()
                c.translate(sway * 0.4f, -h * 0.78f)
                c.rotate(breeze * 2.2f)
                ToonMath.rimbunDaun(c, 0f, 2f * scale, 22f * scale, 17f * scale, darkLeaf, seed)
                ToonMath.rimbunDaun(c, -3f * scale, -2f * scale, 18f * scale, 13f * scale, leafCol, seed + 1)
                ToonMath.oval(c, -4f * scale, -8f * scale, 9f * scale, 4.5f * scale, ToonMath.withAlpha(hiLeaf, 0.7f), null, 0f)
                if (crop.fruitColor != null && stage != "bibit") {
                    listOf(-8f to 2f, 7f to -3f, 0f to 6f).forEach { (fx, fy) ->
                        ToonMath.circ(c, fx * scale, fy * scale, 4f * scale, crop.fruitColor, INK, 0.9f)
                        ToonMath.circ(c, (fx - 1.2f) * scale, (fy - 1.2f) * scale, 1.2f * scale, Color.WHITE, null, 0f)
                    }
                }
                c.restore()
            }
            "lebar" -> {
                val tx = sway * 0.25f
                ToonMath.rect(c, -3.5f * scale, -h * 0.64f, 7f * scale, h * 0.64f, c("#529632"), INK, 1f, 2f)
                drawArchedFrond(c, tx, -h * 0.6f, 26f * scale, 10f * scale, -148f + breeze * 3f, leafCol)
                drawArchedFrond(c, tx, -h * 0.6f, 26f * scale, 10f * scale, -32f + breeze * 3f, hiLeaf)
                drawArchedFrond(c, tx, -h * 0.72f, 18f * scale, 8f * scale, -92f + breeze * 4f, leafCol)
                if (crop.fruitColor != null && stage != "bibit") {
                    ToonMath.oval(c, tx, -h * 0.45f, 6.2f * scale, 9.5f * scale, crop.fruitColor, INK, 1.1f)
                    ToonMath.oval(c, tx - 2f * scale, -h * 0.48f, 1.6f * scale, 3.8f * scale, ToonMath.withAlpha(Color.WHITE, 0.55f), null, 0f)
                }
            }
            "roset" -> {
                c.save()
                c.rotate(breeze * 2f)
                listOf(-155f, -122f, -90f, -58f, -25f).forEachIndexed { idx, ang ->
                    ToonMath.leaf(c, 0f, -2f * scale, 22f * scale, 9.5f * scale, ang, if (idx % 2 == 0) leafCol else hiLeaf)
                }
                if (crop.fruitColor != null && stage != "bibit") {
                    ToonMath.circ(c, 0f, -10f * scale, 6f * scale, crop.fruitColor, INK, 1f)
                    ToonMath.circ(c, -2f * scale, -12f * scale, 1.8f * scale, ToonMath.withAlpha(Color.WHITE, 0.6f), null, 0f)
                }
                c.restore()
            }
            "rumpun" -> {
                for (i in -3..3) {
                    val bx = i * 3.5f * scale
                    val tipX = bx + sway * 0.9f + i * 2.8f * scale
                    val blade = Path().apply {
                        moveTo(bx, 0f)
                        quadTo(bx + sway * 0.3f, -h * 0.48f, tipX, -h * (0.7f + (abs(i) % 2) * 0.2f))
                    }
                    c.drawPath(blade, ToonMath.makeStroke(if (i % 2 == 0) leafCol else hiLeaf, (3f * scale).coerceAtLeast(1.4f)))
                }
                if (crop.fruitColor != null && stage != "bibit") {
                    ToonMath.circ(c, sway * 0.4f, -h * 0.55f, 4.2f * scale, crop.fruitColor, INK, 0.9f)
                }
            }
            else -> {
                c.save()
                c.translate(sway * 0.3f, 0f)
                c.rotate(breeze * 2.1f)
                ToonMath.rimbunDaun(c, 0f, -h * 0.46f, 16f * scale, (h * 0.5f).coerceAtLeast(7f), darkLeaf, seed)
                ToonMath.rimbunDaun(c, -2f * scale, -h * 0.52f, 13f * scale, (h * 0.42f).coerceAtLeast(6f), leafCol, seed + 2)
                ToonMath.oval(c, -3f * scale, -h * 0.68f, 6f * scale, 3.5f * scale, ToonMath.withAlpha(hiLeaf, 0.65f), null, 0f)
                if (crop.fruitColor != null && stage != "bibit") {
                    ToonMath.circ(c, -5f * scale, -h * 0.55f, 4.5f * scale, crop.fruitColor, INK, 1f)
                    ToonMath.circ(c, 5.5f * scale, -h * 0.42f, 4.5f * scale, crop.fruitColor, INK, 1f)
                    ToonMath.circ(c, -6.2f * scale, -h * 0.58f, 1.3f * scale, Color.WHITE, null, 0f)
                    ToonMath.circ(c, 4.2f * scale, -h * 0.45f, 1.3f * scale, Color.WHITE, null, 0f)
                }
                c.restore()
            }
        }
        c.restore()
    }

    private fun Canvas.drawArcCompat(l: Float, top: Float, r: Float, bot: Float, start: Float, sweep: Float, fillCol: Int, strokeCol: Int, sw: Float) {
        val rf = RectF(l, top, r, bot)
        drawArc(rf, start, sweep, true, ToonMath.makeFill(fillCol))
        drawArc(rf, start, sweep, false, ToonMath.makeStroke(strokeCol, sw))
    }

    fun drawWeather(c: Canvas, w: Float, h: Float, tw: TimeWeatherSpec, t: Float, hama: Boolean, showChickenFeathers: Boolean = false) {
        when (tw.effect) {
            "hujan" -> {
                val p = ToonMath.makeStroke(ToonMath.withAlpha(c("#c8e8ff"), 0.55f), 2f)
                for (i in 0..75) {
                    val rx = (ToonMath.rnd(i * 19 + 2) * w + t * 180f) % w
                    val ry = (ToonMath.rnd(i * 13 + 7) * h + t * 920f) % h
                    c.drawLine(rx, ry, rx - 8f, ry + 26f, p)
                }
            }
            "kabut" -> {
                ToonMath.drawVGradient(c, 0f, h * 0.25f, w, h * 0.45f,
                    ToonMath.withAlpha(Color.WHITE, 0f), ToonMath.withAlpha(Color.WHITE, 0.32f))
            }
        }
        if (tw.tintColor != null) {
            val alpha = when (tw.id) {
                "malam", "tengah_malam" -> 0.26f
                "maghrib", "senja" -> 0.14f
                else -> 0.06f
            }
            c.drawRect(0f, 0f, w, h, ToonMath.makeFill(ToonMath.withAlpha(tw.tintColor, alpha)))
        }
        if (hama) {
            for (i in 0..24) {
                val hx = w * (0.1f + ToonMath.rnd(i * 11) * 0.8f) + sin(t * 7f + i) * 26f
                val hy = h * (0.45f + ToonMath.rnd(i * 17) * 0.32f) + cos(t * 8f + i * 2) * 18f
                ToonMath.circ(c, hx, hy, 4.5f, c("#2a2218"), null, 0f)
                ToonMath.oval(c, hx - 5f, hy - 3f, 4f, 2f, ToonMath.withAlpha(Color.WHITE, 0.7f), null, 0f)
                ToonMath.oval(c, hx + 5f, hy - 3f, 4f, 2f, ToonMath.withAlpha(Color.WHITE, 0.7f), null, 0f)
            }
        }
        if (showChickenFeathers) {
            // Gently fluttering colorful chicken feathers ("bulu ayam") drifting through the scene
            val fCols = listOf(c("#f97316"), c("#fef3c7"), c("#dc2626"), c("#0f766e"), c("#f59e0b"))
            for (i in 0..17) {
                val seed = i * 13.7f
                val prog = (t * (0.09f + (i % 4) * 0.02f) + ToonMath.rnd(i * 23)) % 1f
                val fx = (ToonMath.rnd(i * 31 + 5) * w + sin(t * 1.9f + seed) * 46f + w) % w
                val fy = prog * (h + 60f) - 30f
                val rot = sin(t * 2.8f + seed) * 42f + (i % 3) * 18f
                val sc = 0.75f + (i % 3) * 0.25f
                c.save()
                c.translate(fx, fy)
                c.rotate(rot)
                c.scale(sc, sc)
                ToonMath.oval(c, 0f, 0f, 14f, 5.2f, fCols[i % fCols.size], INK, 1.3f)
                ToonMath.line(c, -16f, 0f, 13f, 0f, c("#fef9c3"), 1.6f)
                c.restore()
            }
        }
    }
}
