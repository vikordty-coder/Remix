package com.example.toon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object ToonPropsAndItems {
    private val INK = ToonMath.INK
    private fun c(hex: String) = Color.parseColor(hex)

    /** Draw any of the 44 BARANG items centered around (0, 0) in local coords. */
    fun drawItem(canvas: Canvas, id: String, t: Float = 0f, scale: Float = 1f) {
        canvas.save()
        canvas.scale(scale, scale)
        when (id) {
            "hp" -> {
                ToonMath.rect(canvas, -6f, -11f, 12f, 22f, c("#22262e"), INK, 1.6f, 2.5f)
                ToonMath.rect(canvas, -4.5f, -8.5f, 9f, 15f, c("#4fd1ff"), null, 0f, 1f)
                ToonMath.circ(canvas, 0f, 8.8f, 1.2f, Color.WHITE, null, 0f)
            }
            "laptop" -> {
                ToonMath.rect(canvas, -15f, -14f, 30f, 18f, c("#323a46"), INK, 1.6f, 2f)
                ToonMath.rect(canvas, -12.5f, -11.5f, 25f, 13f, c("#4fd1ff"), null, 0f, 1f)
                ToonMath.shape(canvas, listOf(-17f to 4f, 17f to 4f, 21f to 10f, -21f to 10f), c("#9aa4b0"), INK, 1.6f)
            }
            "kamera" -> {
                ToonMath.rect(canvas, -12f, -8f, 24f, 16f, c("#2c323c"), INK, 1.6f, 2.5f)
                ToonMath.rect(canvas, -5f, -12f, 10f, 5f, c("#444c58"), INK, 1.4f, 1f)
                ToonMath.circ(canvas, 1f, 0f, 5.5f, c("#141a22"), c("#d0d8e0"), 1.6f)
                ToonMath.circ(canvas, 0f, -1f, 2f, c("#4fd1ff"), null, 0f)
                ToonMath.circ(canvas, -8f, -4f, 1.6f, c("#ff5449"), null, 0f)
            }
            "radio" -> {
                ToonMath.rect(canvas, -14f, -8f, 28f, 16f, c("#8a4a2a"), INK, 1.6f, 2f)
                ToonMath.line(canvas, -10f, -8f, -2f, -20f, c("#c0c8d0"), 1.8f)
                ToonMath.circ(canvas, -6f, 0f, 5f, c("#2c2420"), c("#d0b080"), 1.3f)
                ToonMath.rect(canvas, 2f, -5f, 9f, 5f, c("#f4e8c0"), INK, 1.1f)
                ToonMath.circ(canvas, 6.5f, 4f, 2.5f, c("#d8a040"), INK, 1.1f)
            }
            "televisi" -> {
                ToonMath.rect(canvas, -22f, -18f, 44f, 28f, c("#323842"), INK, 2f, 3f)
                ToonMath.rect(canvas, -18f, -14f, 36f, 20f, c("#4a9ad8"), INK, 1.2f, 1.5f)
                ToonMath.line(canvas, -8f, -18f, -16f, -30f, c("#b0b8c0"), 2f)
                ToonMath.line(canvas, 8f, -18f, 16f, -30f, c("#b0b8c0"), 2f)
                ToonMath.rect(canvas, -8f, 10f, 16f, 4f, c("#22262e"), INK, 1.2f)
            }
            "kipas_angin" -> {
                ToonMath.rect(canvas, -8f, 8f, 16f, 6f, c("#2f8fd8"), INK, 1.5f, 2f)
                ToonMath.rect(canvas, -2.5f, -4f, 5f, 13f, c("#4faae8"), INK, 1.4f)
                ToonMath.circ(canvas, 0f, -10f, 12f, ToonMath.withAlpha(Color.WHITE, 0.45f), c("#2f8fd8"), 2f)
                canvas.save()
                canvas.translate(0f, -10f)
                canvas.rotate((t * 420f) % 360f)
                repeat(3) { i ->
                    canvas.rotate(120f)
                    ToonMath.oval(canvas, 0f, -5.5f, 3f, 5.5f, c("#4fd1ff"), INK, 1f)
                }
                canvas.restore()
                ToonMath.circ(canvas, 0f, -10f, 2.5f, c("#2f8fd8"), INK, 1f)
            }
            "setrika" -> {
                ToonMath.shape(canvas, listOf(-13f to 5f, 14f to 5f, 10f to -3f, -8f to -5f), c("#e8f0f4"), INK, 1.6f)
                ToonMath.shape(canvas, listOf(-7f to -5f, -4f to -11f, 6f to -11f, 7f to -4f), null, c("#2a7ad8"), 3f, false)
                ToonMath.rect(canvas, -13f, 4f, 27f, 3.5f, c("#9aa4b0"), INK, 1.2f)
            }
            "selimut" -> {
                ToonMath.oval(canvas, 0f, 0f, 18f, 11f, c("#e85a7a"), INK, 1.8f)
                ToonMath.oval(canvas, -4f, -2f, 10f, 6f, c("#ff9ab0"), null, 0f)
                ToonMath.line(canvas, -14f, 3f, 14f, 3f, c("#b82a4a"), 2f)
            }
            "pot_bunga" -> {
                ToonMath.shape(canvas, listOf(-10f to 2f, 10f to 2f, 7f to 16f, -7f to 16f), c("#c86a3a"), INK, 1.6f)
                ToonMath.rect(canvas, -12f, -1f, 24f, 5f, c("#d87a4a"), INK, 1.4f, 1f)
                ToonMath.line(canvas, 0f, -1f, 0f, -14f, c("#2f8a32"), 2.5f)
                ToonMath.leaf(canvas, 0f, -7f, 10f, 5f, -35f, c("#4caf2e"))
                ToonMath.leaf(canvas, 0f, -7f, 10f, 5f, -145f, c("#4caf2e"))
                ToonMath.circ(canvas, 0f, -17f, 6f, c("#ff5a8a"), INK, 1.3f)
                ToonMath.circ(canvas, 0f, -17f, 2.5f, c("#ffd21a"), null, 0f)
            }
            "tas_belanja" -> {
                ToonMath.shape(canvas, listOf(-11f to -4f, 11f to -4f, 13f to 14f, -13f to 14f), c("#ff6b57"), INK, 1.6f)
                canvas.drawArc(RectF(-6f, -13f, 6f, 1f), 180f, 180f, false, ToonMath.makeStroke(c("#ffd21a"), 2.5f))
            }
            "tas_tangan" -> {
                ToonMath.rect(canvas, -12f, -3f, 24f, 15f, c("#8a4a2a"), INK, 1.6f, 4f)
                canvas.drawArc(RectF(-6f, -11f, 6f, 2f), 180f, 180f, false, ToonMath.makeStroke(c("#5a2c14"), 2.5f))
                ToonMath.circ(canvas, 0f, 3f, 2.2f, c("#ffd21a"), INK, 1f)
            }
            "ransel" -> {
                ToonMath.rect(canvas, -11f, -10f, 22f, 24f, c("#2f8f5a"), INK, 1.6f, 6f)
                ToonMath.rect(canvas, -8f, 1f, 16f, 10f, c("#216a42"), INK, 1.3f, 3f)
                ToonMath.rect(canvas, -4f, -14f, 8f, 5f, null, INK, 2f, 2f)
            }
            "koper" -> {
                ToonMath.rect(canvas, -15f, -8f, 30f, 22f, c("#3a5a8a"), INK, 1.7f, 3f)
                ToonMath.rect(canvas, -6f, -15f, 12f, 7f, null, INK, 2.4f, 2f)
                ToonMath.rect(canvas, -11f, -8f, 3.5f, 22f, c("#ffd21a"), null, 0f)
                ToonMath.rect(canvas, 7.5f, -8f, 3.5f, 22f, c("#ffd21a"), null, 0f)
            }
            "gantungan_kunci" -> {
                ToonMath.circ(canvas, 0f, -8f, 5f, null, c("#c8d0d8"), 2f)
                ToonMath.rect(canvas, -1.8f, -3f, 3.6f, 14f, c("#ffd21a"), INK, 1.2f)
                ToonMath.rect(canvas, 1.8f, 5f, 5f, 2.5f, c("#ffd21a"), INK, 1f)
            }
            "mug" -> {
                ToonMath.rect(canvas, -8f, -8f, 16f, 18f, c("#f4f4f8"), INK, 1.6f, 2.5f)
                canvas.drawArc(RectF(6f, -4f, 14f, 6f), -90f, 180f, false, ToonMath.makeStroke(INK, 2.5f))
                ToonMath.rect(canvas, -8f, -4f, 16f, 4f, c("#2fe08b"), null, 0f)
            }
            "kaos" -> {
                ToonMath.shape(canvas, listOf(-6f to -11f, 6f to -11f, 15f to -4f, 11f to 3f, 7f to 0f, 7f to 13f, -7f to 13f, -7f to 0f, -11f to 3f, -15f to -4f), c("#3b9eff"), INK, 1.6f)
            }
            "boneka" -> {
                ToonMath.circ(canvas, -6f, -13f, 3.5f, c("#c88a4a"), INK, 1.3f)
                ToonMath.circ(canvas, 6f, -13f, 3.5f, c("#c88a4a"), INK, 1.3f)
                ToonMath.circ(canvas, 0f, -7f, 7.5f, c("#c88a4a"), INK, 1.5f)
                ToonMath.oval(canvas, 0f, 6f, 8f, 9f, c("#c88a4a"), INK, 1.5f)
                ToonMath.oval(canvas, 0f, -5.5f, 3f, 2.2f, c("#f2d8b4"), null, 0f)
                ToonMath.circ(canvas, -2.5f, -8f, 1f, INK, null, 0f)
                ToonMath.circ(canvas, 2.5f, -8f, 1f, INK, null, 0f)
            }
            "payung_lipat" -> {
                ToonMath.shape(canvas, listOf(0f to -18f, 14f to -4f, -14f to -4f), c("#ff5449"), INK, 1.6f)
                ToonMath.line(canvas, 0f, -4f, 0f, 13f, INK, 2.2f)
                canvas.drawArc(RectF(0f, 10f, 6f, 16f), 0f, 180f, false, ToonMath.makeStroke(INK, 2.2f))
            }
            "kado" -> {
                ToonMath.rect(canvas, -11f, -8f, 22f, 20f, c("#ff5449"), INK, 1.6f, 2f)
                ToonMath.rect(canvas, -2.5f, -8f, 5f, 20f, c("#ffd21a"), null, 0f)
                ToonMath.rect(canvas, -11f, -1f, 22f, 4.5f, c("#ffd21a"), null, 0f)
                ToonMath.oval(canvas, -4.5f, -11f, 4.5f, 3f, c("#ffd21a"), INK, 1.2f, -20f)
                ToonMath.oval(canvas, 4.5f, -11f, 4.5f, 3f, c("#ffd21a"), INK, 1.2f, 20f)
            }
            "bakso" -> {
                canvas.drawArc(RectF(-13f, -4f, 13f, 12f), 0f, 180f, true, ToonMath.makeFill(c("#f8f4ec")))
                canvas.drawArc(RectF(-13f, -4f, 13f, 12f), 0f, 180f, true, ToonMath.makeStroke(INK, 1.6f))
                ToonMath.oval(canvas, 0f, 4f, 13f, 4f, c("#d8b060"), INK, 1.2f)
                ToonMath.circ(canvas, -5f, 2f, 3.2f, c("#9a8070"), INK, 1f)
                ToonMath.circ(canvas, 0f, 1f, 3.4f, c("#9a8070"), INK, 1f)
                ToonMath.circ(canvas, 5f, 2f, 3.2f, c("#9a8070"), INK, 1f)
                ToonMath.line(canvas, -2f, -4f, -4f - sin(t * 4f) * 2f, -12f, ToonMath.withAlpha(Color.WHITE, 0.7f), 1.6f)
            }
            "es" -> {
                ToonMath.shape(canvas, listOf(-7f to -6f, 7f to -6f, 5f to 12f, -5f to 12f), c("#e8f8ff"), INK, 1.5f)
                ToonMath.rect(canvas, -6f, 0f, 12f, 11f, c("#ff6fa8"), null, 0f)
                ToonMath.line(canvas, 2f, 2f, 6f, -14f, c("#ffd21a"), 2.2f)
            }
            "gorengan" -> {
                ToonMath.shape(canvas, listOf(-12f to -4f, 12f to -4f, 9f to 10f, -9f to 10f), c("#d8b88a"), INK, 1.4f)
                ToonMath.oval(canvas, -4f, -3f, 6f, 4f, c("#d87a1c"), INK, 1.2f, -18f)
                ToonMath.oval(canvas, 4f, -2f, 6f, 4f, c("#e89a28"), INK, 1.2f, 20f)
                ToonMath.oval(canvas, 0f, -6f, 6f, 3.8f, c("#c86a14"), INK, 1.2f)
            }
            "buku" -> {
                ToonMath.rect(canvas, -11f, -13f, 22f, 26f, c("#2a6ad8"), INK, 1.6f, 2f)
                ToonMath.rect(canvas, -9f, -11f, 3.5f, 22f, c("#f4f0e4"), null, 0f)
                ToonMath.rect(canvas, -2f, -6f, 9f, 3f, c("#ffd21a"), null, 0f)
            }
            "uang" -> {
                ToonMath.rect(canvas, -13f, -7f, 26f, 14f, c("#2f9f52"), INK, 1.5f, 1.5f)
                ToonMath.circ(canvas, 0f, 0f, 4f, c("#7ae89a"), INK, 1f)
            }
            "bunga" -> {
                ToonMath.line(canvas, 0f, -2f, 0f, 16f, c("#2f8a32"), 2.6f)
                ToonMath.leaf(canvas, 0f, 8f, 9f, 4.5f, -30f, c("#4caf2e"))
                repeat(5) { i ->
                    val a = i * 72f * PI.toFloat() / 180f
                    ToonMath.circ(canvas, cos(a) * 5.5f, -6f + sin(a) * 5.5f, 4f, c("#ff6fa8"), INK, 1f)
                }
                ToonMath.circ(canvas, 0f, -6f, 3f, c("#ffd21a"), INK, 1f)
            }
            "balon" -> {
                ToonMath.line(canvas, 0f, -4f, sin(t * 2f) * 3f, 22f, INK, 1.4f)
                ToonMath.oval(canvas, 0f, -18f, 12f, 14f, c("#ff4a6a"), INK, 1.6f)
                ToonMath.oval(canvas, -4f, -23f, 3f, 5f, ToonMath.withAlpha(Color.WHITE, 0.55f), null, 0f, -20f)
            }
            "pensil" -> {
                canvas.rotate(-25f)
                ToonMath.rect(canvas, -3f, -14f, 6f, 24f, c("#ffd21a"), INK, 1.3f)
                ToonMath.shape(canvas, listOf(-3f to 10f, 3f to 10f, 0f to 17f), c("#f2d0a0"), INK, 1.2f)
                ToonMath.rect(canvas, -3f, -17f, 6f, 3.5f, c("#ff6fa8"), INK, 1.2f)
            }
            "penghapus" -> {
                ToonMath.rect(canvas, -11f, -6f, 22f, 12f, c("#f4f4f8"), INK, 1.5f, 2f)
                ToonMath.rect(canvas, -11f, -6f, 9f, 12f, c("#3b9eff"), INK, 1.2f, 1f)
            }
            "penggaris" -> {
                canvas.rotate(-20f)
                ToonMath.rect(canvas, -18f, -4f, 36f, 8f, c("#f6d04a"), INK, 1.4f, 1f)
                for (i in -14..14 step 4) ToonMath.line(canvas, i.toFloat(), -4f, i.toFloat(), 0f, INK, 1f)
            }
            "mainan" -> {
                ToonMath.rect(canvas, -13f, -2f, 26f, 9f, c("#ff5449"), INK, 1.4f, 2f)
                ToonMath.shape(canvas, listOf(-8f to -2f, -4f to -8f, 5f to -8f, 9f to -2f), c("#4fd1ff"), INK, 1.4f)
                ToonMath.circ(canvas, -7f, 7f, 3.5f, c("#22262e"), INK, 1.2f)
                ToonMath.circ(canvas, 7f, 7f, 3.5f, c("#22262e"), INK, 1.2f)
            }
            "sepatu" -> {
                ToonMath.shape(canvas, listOf(-12f to -4f, -4f to -4f, 4f to 2f, 14f to 4f, 13f to 9f, -12f to 9f), c("#2a6ad8"), INK, 1.5f)
                ToonMath.rect(canvas, -12f, 7f, 26f, 3f, Color.WHITE, INK, 1f)
            }
            "keranjang" -> {
                ToonMath.shape(canvas, listOf(-16f to -6f, 16f to -6f, 12f to 14f, -12f to 14f), c("#b8823c"), INK, 1.8f)
                ToonMath.line(canvas, -14f, 0f, 14f, 0f, c("#7a4e1e"), 1.5f)
                ToonMath.line(canvas, -13f, 7f, 13f, 7f, c("#7a4e1e"), 1.5f)
                canvas.drawArc(RectF(-12f, -18f, 12f, -2f), 180f, 180f, false, ToonMath.makeStroke(c("#7a4e1e"), 3f))
            }
            "karung" -> {
                ToonMath.oval(canvas, 0f, 4f, 16f, 18f, c("#c8a878"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-6f to -12f, -10f to -20f, 10f to -20f, 6f to -12f), c("#c8a878"), INK, 1.5f)
                ToonMath.line(canvas, -7f, -12f, 7f, -12f, c("#6a4a24"), 2.4f)
            }
            "cangkul" -> {
                ToonMath.line(canvas, -2f, 20f, -2f, -24f, c("#8a5a2a"), 4f)
                ToonMath.shape(canvas, listOf(-2f to -22f, 16f to -22f, 14f to -10f, 2f to -14f), c("#7a828c"), INK, 1.6f)
            }
            "sabit" -> {
                ToonMath.line(canvas, 0f, 12f, 0f, 0f, c("#8a5a2a"), 4f)
                canvas.drawArc(RectF(-10f, -18f, 12f, 4f), -160f, 200f, false, ToonMath.makeStroke(c("#c8d0d8"), 4f))
            }
            "parang" -> {
                ToonMath.rect(canvas, -2.5f, 4f, 5f, 11f, c("#5a3a1e"), INK, 1.3f, 1.5f)
                ToonMath.shape(canvas, listOf(-2.5f to 4f, 2.5f to 4f, 6f to -20f, -1f to -22f), c("#cfd6de"), INK, 1.5f)
            }
            "kayu_bakar" -> {
                listOf(-8f to 4f, 6f to 2f, -2f to -6f).forEach { (dx, dy) ->
                    ToonMath.rect(canvas, dx - 14f, dy - 3.5f, 28f, 7f, c("#7a4a24"), INK, 1.4f, 2f)
                    ToonMath.circ(canvas, dx + 14f, dy, 3.5f, c("#c89a64"), INK, 1.2f)
                }
            }
            "batu_bata" -> {
                ToonMath.rect(canvas, -12f, -5f, 24f, 10f, c("#b8442a"), INK, 1.6f, 1f)
                ToonMath.line(canvas, -10f, -2f, 10f, -2f, c("#d8644a"), 1.5f)
            }
            "genteng" -> {
                ToonMath.shape(canvas, listOf(-14f to 6f, -6f to -6f, 14f to -6f, 6f to 6f), c("#c8542a"), INK, 1.6f)
                ToonMath.line(canvas, -4f to -5f, -10f to 5f, c("#8a3418"), 1.4f)
            }
            "ban_bekas" -> {
                ToonMath.circ(canvas, 0f, 0f, 17f, c("#2a2e34"), INK, 2f)
                ToonMath.circ(canvas, 0f, 0f, 8f, c("#9aa4b0"), INK, 1.6f)
            }
            "botol_plastik" -> {
                ToonMath.rect(canvas, -5f, -8f, 10f, 20f, c("#a8e8ff"), INK, 1.4f, 3f)
                ToonMath.rect(canvas, -2.5f, -13f, 5f, 5f, c("#4fd1ff"), INK, 1.2f)
                ToonMath.rect(canvas, -5f, 0f, 10f, 5f, c("#3b9eff"), null, 0f)
            }
            "kaleng_bekas" -> {
                ToonMath.rect(canvas, -7f, -9f, 14f, 18f, c("#b8c0c8"), INK, 1.5f, 2f)
                ToonMath.rect(canvas, -7f, -3f, 14f, 6f, c("#ff5449"), null, 0f)
            }
            "kardus" -> {
                ToonMath.rect(canvas, -16f, -12f, 32f, 24f, c("#c89a64"), INK, 1.8f, 2f)
                ToonMath.line(canvas, -16f, -4f, 16f, -4f, c("#8a6434"), 1.6f)
                ToonMath.rect(canvas, -4f, -12f, 8f, 24f, ToonMath.withAlpha(c("#f0dca0"), 0.55f), null, 0f)
            }
            "tempurung_kelapa" -> {
                canvas.drawArc(RectF(-12f, -4f, 12f, 14f), 0f, 180f, true, ToonMath.makeFill(c("#5a3418")))
                canvas.drawArc(RectF(-12f, -4f, 12f, 14f), 0f, 180f, true, ToonMath.makeStroke(INK, 1.6f))
                ToonMath.oval(canvas, 0f, 5f, 12f, 3.5f, c("#f4f0e4"), INK, 1.2f)
            }
            // Sepak Bola
            "bola_sepak" -> {
                ToonMath.circ(canvas, 0f, 0f, 13f, Color.WHITE, INK, 2f)
                ToonMath.shape(canvas, listOf(0f to -6f, 5.5f to -2f, 3.5f to 4.5f, -3.5f to 4.5f, -5.5f to -2f), c("#18181b"), INK, 1.2f)
                ToonMath.line(canvas, 0f, -6f, 0f, -12f, c("#18181b"), 1.6f)
                ToonMath.line(canvas, 5.5f, -2f, 11f, -4f, c("#18181b"), 1.6f)
                ToonMath.line(canvas, -5.5f, -2f, -11f, -4f, c("#18181b"), 1.6f)
            }
            "piala" -> {
                ToonMath.shape(canvas, listOf(-10f to -14f, 10f to -14f, 6f to 2f, -6f to 2f), c("#facc15"), INK, 1.8f)
                ToonMath.rect(canvas, -3f, 2f, 6f, 8f, c("#eab308"), INK, 1.5f)
                ToonMath.rect(canvas, -9f, 9f, 18f, 6f, c("#854d0e"), INK, 1.6f, 2f)
                canvas.drawArc(RectF(-15f, -12f, -7f, -2f), 90f, 180f, false, ToonMath.makeStroke(c("#facc15"), 2.6f))
                canvas.drawArc(RectF(7f, -12f, 15f, -2f), -90f, 180f, false, ToonMath.makeStroke(c("#facc15"), 2.6f))
            }
            "peluit" -> {
                ToonMath.circ(canvas, -3f, 2f, 8f, c("#cbd5e1"), INK, 1.8f)
                ToonMath.rect(canvas, 2f, -6f, 12f, 7f, c("#94a3b8"), INK, 1.6f, 2f)
                ToonMath.circ(canvas, -3f, 2f, 3f, c("#1e293b"), null, 0f)
            }
            "kartu_merah" -> {
                ToonMath.rect(canvas, -8f, -12f, 16f, 24f, c("#ef4444"), INK, 1.8f, 2f)
            }
            "kartu_kuning" -> {
                ToonMath.rect(canvas, -8f, -12f, 16f, 24f, c("#facc15"), INK, 1.8f, 2f)
            }
            "bendera_sudut" -> {
                ToonMath.line(canvas, -6f, 16f, -6f, -18f, Color.WHITE, 3.2f)
                ToonMath.shape(canvas, listOf(-6f to -18f, 12f to -12f, -6f to -6f), c("#f97316"), INK, 1.5f)
            }
            // Perang
            "perisai" -> {
                ToonMath.shape(
                    canvas,
                    listOf(-15f to -16f, 15f to -16f, 14f to 2f, 0f to 18f, -14f to 2f),
                    c("#64748b"),
                    INK,
                    2.2f
                )
                ToonMath.shape(
                    canvas,
                    listOf(-9f to -10f, 9f to -10f, 8f to 0f, 0f to 11f, -8f to 0f),
                    c("#b91c1c"),
                    c("#facc15"),
                    1.6f
                )
            }
            "pedang" -> {
                ToonMath.shape(canvas, listOf(-3f to 4f, 3f to 4f, 2f to -22f, 0f to -28f, -2f to -22f), c("#e2e8f0"), INK, 1.6f)
                ToonMath.rect(canvas, -10f, 3f, 20f, 4f, c("#facc15"), INK, 1.5f, 2f)
                ToonMath.rect(canvas, -2.5f, 7f, 5f, 10f, c("#78350f"), INK, 1.5f, 2f)
            }
            "teropong" -> {
                ToonMath.rect(canvas, -12f, -7f, 10f, 14f, c("#334155"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, 2f, -7f, 10f, 14f, c("#334155"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -3f, -2f, 6f, 5f, c("#1e293b"), null, 0f)
                ToonMath.circ(canvas, -7f, 4f, 3.5f, c("#38bdf8"), null, 0f)
                ToonMath.circ(canvas, 7f, 4f, 3.5f, c("#38bdf8"), null, 0f)
            }
            "bendera_perang" -> {
                ToonMath.line(canvas, -8f, 18f, -8f, -20f, c("#92400e"), 3.6f)
                ToonMath.rect(canvas, -7f, -20f, 24f, 8f, c("#dc2626"), INK, 1.4f)
                ToonMath.rect(canvas, -7f, -12f, 24f, 8f, Color.WHITE, INK, 1.4f)
            }
            "kotak_p3k" -> {
                ToonMath.rect(canvas, -13f, -9f, 26f, 20f, Color.WHITE, INK, 2f, 3f)
                ToonMath.rect(canvas, -5f, -14f, 10f, 5f, c("#64748b"), INK, 1.4f, 1f)
                ToonMath.rect(canvas, -2.5f, -5f, 5f, 12f, c("#dc2626"), null, 0f)
                ToonMath.rect(canvas, -6f, -1.5f, 12f, 5f, c("#dc2626"), null, 0f)
            }
            "walkie_talkie" -> {
                ToonMath.line(canvas, 4f, -10f, 4f, -22f, c("#1e293b"), 2.4f)
                ToonMath.rect(canvas, -7f, -10f, 14f, 22f, c("#3f4f2e"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -4f, -6f, 8f, 6f, c("#a3e635"), INK, 1f, 1f)
            }
            // Bulu ayam & Kemoceng
            "bulu_ayam" -> {
                canvas.rotate(-22f)
                ToonMath.oval(canvas, 0f, -6f, 8f, 19f, c("#f97316"), INK, 1.7f)
                ToonMath.oval(canvas, 0f, -12f, 5.5f, 11f, c("#facc15"), null, 0f)
                ToonMath.oval(canvas, 0f, -18f, 3.8f, 6f, c("#0f766e"), null, 0f)
                ToonMath.line(canvas, 0f, 20f, 0f, -20f, c("#fef9c3"), 2.2f)
            }
            "kemoceng" -> {
                // Red/bamboo handle + fluffy colorful rooster feather duster head
                ToonMath.line(canvas, 0f, 22f, 0f, 2f, c("#dc2626"), 5.5f)
                ToonMath.line(canvas, 0f, 22f, 0f, 2f, c("#fca5a5"), 1.6f)
                val cols = listOf(c("#0f766e"), c("#f59e0b"), c("#9a3412"), c("#fef3c7"), c("#dc2626"))
                for (fi in -2..2) {
                    canvas.save()
                    canvas.rotate(fi * 16f + sin(t * 6f + fi) * 3f)
                    ToonMath.oval(canvas, 0f, -12f, 6.2f, 14f, cols[(fi + 2) % cols.size], INK, 1.4f)
                    canvas.restore()
                }
            }
            // Masjid & Ibadah
            "sajadah" -> {
                ToonMath.rect(canvas, -11f, -13f, 22f, 26f, c("#059669"), INK, 1.9f, 3f)
                ToonMath.rect(canvas, -7f, -9f, 14f, 18f, c("#047857"), c("#fde047"), 1.2f, 2f)
                ToonMath.line(canvas, -9f, 13f, -9f, 17f, c("#fde047"), 1.6f)
                ToonMath.line(canvas, -3f, 13f, -3f, 17f, c("#fde047"), 1.6f)
                ToonMath.line(canvas, 3f, 13f, 3f, 17f, c("#fde047"), 1.6f)
                ToonMath.line(canvas, 9f, 13f, 9f, 17f, c("#fde047"), 1.6f)
            }
            "tasbih" -> {
                for (bi in 0..9) {
                    val ang = bi * 36f * Math.PI.toFloat() / 180f
                    ToonMath.circ(canvas, kotlin.math.cos(ang) * 10f, kotlin.math.sin(ang) * 12f - 2f, 3.3f, if (bi % 2 == 0) c("#d97706") else c("#92400e"), INK, 1.1f)
                }
                ToonMath.line(canvas, 0f, 10f, 0f, 19f, c("#f59e0b"), 2.4f)
                ToonMath.circ(canvas, 0f, 20f, 3.2f, c("#facc15"), INK, 1f)
            }
            "kitab" -> {
                ToonMath.rect(canvas, -12f, -14f, 24f, 28f, c("#065f46"), INK, 2f, 3f)
                ToonMath.rect(canvas, -8f, -10f, 16f, 20f, c("#047857"), c("#fde047"), 1.3f, 2f)
                ToonMath.circ(canvas, 0f, 0f, 4.5f, c("#fde047"), null, 0f)
                ToonMath.circ(canvas, 1.8f, -0.8f, 3.8f, c("#047857"), null, 0f)
            }
            // Dapur & Kehidupan Sehari-hari
            "wajan" -> {
                ToonMath.line(canvas, 6f, 4f, 22f, -8f, c("#1e293b"), 4.2f)
                canvas.drawArc(RectF(-16f, -8f, 14f, 14f), 0f, 180f, true, ToonMath.makeFill(c("#334155")))
                canvas.drawArc(RectF(-16f, -8f, 14f, 14f), 0f, 180f, false, ToonMath.makeStroke(INK, 2f))
                ToonMath.oval(canvas, -1f, 3f, 7f, 3.5f, c("#facc15"), null, 0f)
            }
            "panci" -> {
                ToonMath.rect(canvas, -12f, -6f, 24f, 18f, c("#cbd5e1"), INK, 1.9f, 3f)
                ToonMath.oval(canvas, 0f, -6f, 12f, 4.2f, c("#94a3b8"), INK, 1.6f)
                ToonMath.circ(canvas, 0f, -11f, 3f, c("#334155"), INK, 1.1f)
            }
            "spatula" -> {
                ToonMath.line(canvas, 0f, 18f, 0f, -8f, c("#92400e"), 3.6f)
                ToonMath.rect(canvas, -7f, -19f, 14f, 12f, c("#cbd5e1"), INK, 1.7f, 2f)
                ToonMath.line(canvas, -3f, -16f, -3f, -10f, INK, 1.1f)
                ToonMath.line(canvas, 3f, -16f, 3f, -10f, INK, 1.1f)
            }
            "piring" -> {
                ToonMath.oval(canvas, 0f, 4f, 16f, 8f, Color.WHITE, c("#0284c7"), 1.8f)
                ToonMath.oval(canvas, 0f, 1f, 9f, 5.5f, c("#fefce8"), INK, 1.2f)
                ToonMath.oval(canvas, 4f, 2f, 4.5f, 3f, c("#f59e0b"), null, 0f)
            }
            "gelas_teh" -> {
                ToonMath.rect(canvas, -8f, -10f, 16f, 22f, c("#e0f2fe"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -6.5f, -3f, 13f, 13.5f, c("#b45309"), null, 0f, 2f)
                ToonMath.circ(canvas, sin(t * 3f) * 2f, -16f - (t * 14f % 10f), 3f, ToonMath.withAlpha(Color.WHITE, 0.55f), null, 0f)
            }
            "sapu" -> {
                ToonMath.line(canvas, 0f, -20f, 0f, 6f, c("#a16207"), 3.8f)
                ToonMath.shape(canvas, listOf(-6f to 4f, 6f to 4f, 13f to 22f, -13f to 22f), c("#ca8a04"), INK, 1.8f)
                ToonMath.line(canvas, -7f, 8f, 7f, 8f, c("#dc2626"), 2.8f)
            }
            "ember_air" -> {
                ToonMath.shape(canvas, listOf(-12f to -8f, 12f to -8f, 9f to 14f, -9f to 14f), c("#0284c7"), INK, 1.9f)
                ToonMath.oval(canvas, 0f, -8f, 12f, 4f, c("#7dd3fc"), INK, 1.6f)
                canvas.drawArc(RectF(-11f, -20f, 11f, 0f), 180f, 180f, false, ToonMath.makeStroke(INK, 2f))
            }
            "kendi" -> {
                ToonMath.circ(canvas, 0f, 5f, 11f, c("#b45309"), INK, 1.8f)
                ToonMath.rect(canvas, -4f, -12f, 8f, 10f, c("#92400e"), INK, 1.6f, 2f)
                ToonMath.oval(canvas, 0f, -12f, 6.5f, 2.5f, c("#78350f"), INK, 1.3f)
            }
            "tampah" -> {
                ToonMath.oval(canvas, 0f, 2f, 18f, 9f, c("#d97706"), INK, 1.9f)
                ToonMath.oval(canvas, 0f, 1f, 13f, 6f, c("#fde68a"), null, 0f)
            }
            // Misteri & Malam
            "senter" -> {
                ToonMath.shape(canvas, listOf(6f to -5f, 34f to -18f, 34f to 14f, 6f to 5f), ToonMath.withAlpha(c("#fef08a"), 0.42f), null, 0f)
                ToonMath.rect(canvas, -14f, -5f, 18f, 10f, c("#334155"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, 2f, -7f, 6f, 14f, c("#fef08a"), INK, 1.6f, 2f)
            }
            "lilin" -> {
                val fl = sin(t * 16f) * 1.8f
                ToonMath.circ(canvas, fl, -15f, 11f, ToonMath.withAlpha(c("#fef08a"), 0.32f), null, 0f)
                ToonMath.rect(canvas, -5.5f, -6f, 11f, 22f, c("#fef9c3"), INK, 1.7f, 2f)
                ToonMath.oval(canvas, fl, -14f, 4f, 7f, c("#f97316"), null, 0f)
                ToonMath.oval(canvas, fl, -13f, 2f, 4.2f, c("#fef08a"), null, 0f)
            }
            // === Barang sehari-hari ===
            "dompet" -> {
                ToonMath.rect(canvas, -13f, -8f, 26f, 16f, c("#7c3f1d"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -11f, -6f, 22f, 12f, c("#9a5228"), null, 0f, 2f)
                ToonMath.rect(canvas, 3f, -3f, 11f, 6f, c("#5c2d12"), INK, 1.3f, 1.5f)
                ToonMath.circ(canvas, 7f, 0f, 1.7f, c("#facc15"), null, 0f)
            }
            "jam_tangan" -> {
                ToonMath.rect(canvas, -4.5f, -18f, 9f, 36f, c("#334155"), INK, 1.6f, 2f)
                ToonMath.circ(canvas, 0f, 0f, 9f, c("#e2e8f0"), INK, 1.9f)
                ToonMath.circ(canvas, 0f, 0f, 6.8f, Color.WHITE, null, 0f)
                ToonMath.line(canvas, 0f, 0f, 0f, -4.5f, INK, 1.7f)
                ToonMath.line(canvas, 0f, 0f, 4f, 1.5f, c("#dc2626"), 1.5f)
            }
            "kunci" -> {
                canvas.rotate(-25f)
                ToonMath.circ(canvas, -8f, 0f, 6.5f, c("#eab308"), INK, 1.8f)
                ToonMath.circ(canvas, -9f, 0f, 2.4f, c("#78350f"), INK, 1f)
                ToonMath.rect(canvas, -2f, -2.3f, 18f, 4.6f, c("#facc15"), INK, 1.5f, 1f)
                ToonMath.rect(canvas, 8f, 2.3f, 3f, 5f, c("#facc15"), INK, 1.3f)
                ToonMath.rect(canvas, 13f, 2.3f, 2.6f, 3.6f, c("#facc15"), INK, 1.3f)
            }
            "kacamata" -> {
                ToonMath.circ(canvas, -8.5f, 0f, 6.5f, ToonMath.withAlpha(c("#bae6fd"), 0.72f), INK, 2f)
                ToonMath.circ(canvas, 8.5f, 0f, 6.5f, ToonMath.withAlpha(c("#bae6fd"), 0.72f), INK, 2f)
                ToonMath.line(canvas, -2f, -1f, 2f, -1f, INK, 2.2f)
                ToonMath.line(canvas, -15f, -1f, -19f, -6f, INK, 1.8f)
                ToonMath.line(canvas, 15f, -1f, 19f, -6f, INK, 1.8f)
            }
            "pulpen" -> {
                canvas.rotate(-30f)
                ToonMath.rect(canvas, -2.6f, -15f, 5.2f, 25f, c("#2563eb"), INK, 1.4f, 1.5f)
                ToonMath.shape(canvas, listOf(-2.6f to 10f, 2.6f to 10f, 0f to 17f), c("#e2e8f0"), INK, 1.2f)
                ToonMath.rect(canvas, -3f, -15f, 6f, 7f, c("#1d4ed8"), INK, 1.2f, 1f)
                ToonMath.line(canvas, 3.2f, -14f, 3.2f, -6f, c("#cbd5e1"), 1.6f)
            }
            "botol_minum" -> {
                ToonMath.rect(canvas, -6.5f, -9f, 13f, 24f, c("#0ea5e9"), INK, 1.8f, 4f)
                ToonMath.rect(canvas, -5f, -4f, 10f, 14f, c("#7dd3fc"), null, 0f, 2f)
                ToonMath.rect(canvas, -4f, -14f, 8f, 6f, c("#0369a1"), INK, 1.5f, 1.5f)
                ToonMath.rect(canvas, -6.5f, 2f, 13f, 4.5f, c("#facc15"), null, 0f)
            }
            "gelas" -> {
                ToonMath.shape(canvas, listOf(-8f to -11f, 8f to -11f, 6f to 12f, -6f to 12f), c("#e0f2fe"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-6.8f to -2f, 6.8f to -2f, 5.4f to 10.5f, -5.4f to 10.5f), c("#38bdf8"), null, 0f)
                ToonMath.line(canvas, -4.5f, -8f, -3.5f, 7f, ToonMath.withAlpha(Color.WHITE, 0.7f), 1.8f)
            }
            "sendok" -> {
                canvas.rotate(-18f)
                ToonMath.line(canvas, 0f, 18f, 0f, -5f, c("#cbd5e1"), 4.2f)
                ToonMath.line(canvas, 0f, 18f, 0f, -5f, INK, 1.2f)
                ToonMath.oval(canvas, 0f, -11f, 5.5f, 8.5f, c("#e2e8f0"), INK, 1.7f)
                ToonMath.oval(canvas, -1.5f, -12.5f, 1.8f, 3.6f, Color.WHITE, null, 0f)
            }
            "garpu" -> {
                canvas.rotate(-18f)
                ToonMath.line(canvas, 0f, 18f, 0f, -4f, c("#cbd5e1"), 4f)
                ToonMath.rect(canvas, -5.5f, -9f, 11f, 5.5f, c("#e2e8f0"), INK, 1.5f, 2f)
                ToonMath.line(canvas, -4f, -9f, -4f, -19f, c("#94a3b8"), 2.1f)
                ToonMath.line(canvas, 0f, -9f, 0f, -20f, c("#94a3b8"), 2.1f)
                ToonMath.line(canvas, 4f, -9f, 4f, -19f, c("#94a3b8"), 2.1f)
            }
            "kipas_tangan" -> {
                ToonMath.line(canvas, 0f, 17f, 0f, 3f, c("#92400e"), 3.6f)
                canvas.drawArc(RectF(-16f, -17f, 16f, 15f), 205f, 130f, true, ToonMath.makeFill(c("#fb7185")))
                canvas.drawArc(RectF(-16f, -17f, 16f, 15f), 205f, 130f, true, ToonMath.makeStroke(INK, 1.8f))
                for (a in -40..40 step 20) {
                    val rad = (a - 90) * PI.toFloat() / 180f
                    ToonMath.line(canvas, 0f, 0f, cos(rad) * 14f, sin(rad) * 14f, c("#fde68a"), 1.3f)
                }
            }
            "handuk" -> {
                ToonMath.rect(canvas, -11f, -12f, 22f, 24f, c("#38bdf8"), INK, 1.8f, 3f)
                ToonMath.rect(canvas, -11f, 4f, 22f, 4.5f, Color.WHITE, null, 0f)
                ToonMath.rect(canvas, -11f, -7f, 22f, 4.5f, c("#0284c7"), null, 0f)
                ToonMath.line(canvas, -9f, 12f, -9f, 15f, c("#0284c7"), 1.6f)
                ToonMath.line(canvas, -3f, 12f, -3f, 15f, c("#0284c7"), 1.6f)
                ToonMath.line(canvas, 3f, 12f, 3f, 15f, c("#0284c7"), 1.6f)
                ToonMath.line(canvas, 9f, 12f, 9f, 15f, c("#0284c7"), 1.6f)
            }
            "cermin" -> {
                ToonMath.rect(canvas, -2.5f, 4f, 5f, 15f, c("#d97706"), INK, 1.6f, 2f)
                ToonMath.oval(canvas, 0f, -6f, 10f, 12f, c("#f59e0b"), INK, 1.9f)
                ToonMath.oval(canvas, 0f, -6f, 7.2f, 9.2f, c("#e0f2fe"), null, 0f)
                ToonMath.line(canvas, -3.5f, -11f, 2.5f, -1f, Color.WHITE, 2.2f)
            }
            // === Peralatan rumah ===
            "gayung" -> {
                ToonMath.rect(canvas, 5f, -2f, 16f, 5f, c("#ec4899"), INK, 1.5f, 2f)
                ToonMath.shape(canvas, listOf(-13f to -7f, 8f to -7f, 5f to 10f, -10f to 10f), c("#f472b6"), INK, 1.8f)
                ToonMath.oval(canvas, -2.5f, -7f, 10.5f, 3.2f, c("#7dd3fc"), INK, 1.4f)
            }
            "lap" -> {
                ToonMath.shape(canvas, listOf(-12f to -9f, 12f to -6f, 14f to 10f, -9f to 12f), c("#fde047"), INK, 1.7f)
                ToonMath.line(canvas, -7f, -4f, 9f, -1f, c("#ca8a04"), 1.5f)
                ToonMath.line(canvas, -6f, 4f, 9f, 6f, c("#ca8a04"), 1.5f)
            }
            "pel" -> {
                ToonMath.line(canvas, 0f, -22f, 0f, 8f, c("#2563eb"), 3.8f)
                ToonMath.rect(canvas, -11f, 6f, 22f, 5f, c("#475569"), INK, 1.5f, 2f)
                for (mx in -9..9 step 4) {
                    ToonMath.line(canvas, mx.toFloat(), 11f, (mx * 1.25f), 22f, c("#e2e8f0"), 2.8f)
                }
            }
            "gunting" -> {
                canvas.rotate(-25f)
                ToonMath.circ(canvas, -5f, 10f, 4.5f, null, c("#ef4444"), 2.4f)
                ToonMath.circ(canvas, 5f, 10f, 4.5f, null, c("#ef4444"), 2.4f)
                ToonMath.line(canvas, -3f, 6f, 5f, -16f, c("#cbd5e1"), 3.2f)
                ToonMath.line(canvas, 3f, 6f, -5f, -16f, c("#94a3b8"), 3.2f)
                ToonMath.circ(canvas, 0f, 0f, 2f, INK, null, 0f)
            }
            "obeng" -> {
                canvas.rotate(-25f)
                ToonMath.rect(canvas, -4.5f, -17f, 9f, 14f, c("#f97316"), INK, 1.6f, 3f)
                ToonMath.rect(canvas, -1.6f, -3f, 3.2f, 18f, c("#cbd5e1"), INK, 1.2f)
                ToonMath.shape(canvas, listOf(-2.8f to 15f, 2.8f to 15f, 1.6f to 20f, -1.6f to 20f), c("#64748b"), INK, 1.2f)
            }
            "palu" -> {
                ToonMath.line(canvas, 0f, 19f, 0f, -10f, c("#b45309"), 4.6f)
                ToonMath.rect(canvas, -12f, -18f, 24f, 9f, c("#64748b"), INK, 1.9f, 2f)
                ToonMath.rect(canvas, -13f, -17f, 5f, 7f, c("#94a3b8"), INK, 1.2f, 1f)
            }
            "tang" -> {
                ToonMath.line(canvas, -5f, 16f, -1f, -3f, c("#dc2626"), 3.8f)
                ToonMath.line(canvas, 5f, 16f, 1f, -3f, c("#dc2626"), 3.8f)
                ToonMath.shape(canvas, listOf(-3.5f to -3f, -1f to -3f, -3f to -16f, -6f to -14f), c("#94a3b8"), INK, 1.4f)
                ToonMath.shape(canvas, listOf(1f to -3f, 3.5f to -3f, 6f to -14f, 3f to -16f), c("#94a3b8"), INK, 1.4f)
                ToonMath.circ(canvas, 0f, -3f, 2.5f, INK, null, 0f)
            }
            "gergaji" -> {
                ToonMath.rect(canvas, -18f, -8f, 10f, 14f, c("#a16207"), INK, 1.7f, 2.5f)
                ToonMath.rect(canvas, -15f, -4f, 4f, 6f, c("#fef3c7"), INK, 1f, 1f)
                ToonMath.shape(canvas, listOf(-8f to -7f, 18f to -4f, 16f to 5f, -8f to 4f), c("#cbd5e1"), INK, 1.6f)
                for (sx in -5..13 step 4) {
                    ToonMath.shape(canvas, listOf(sx.toFloat() to 4f, (sx + 2).toFloat() to 8f, (sx + 4).toFloat() to 4.2f), c("#cbd5e1"), INK, 0.9f)
                }
            }
            // === Peralatan pekerjaan ===
            "sekop" -> {
                ToonMath.line(canvas, 0f, -21f, 0f, 4f, c("#92400e"), 4f)
                ToonMath.rect(canvas, -5.5f, -23f, 11f, 4f, c("#78350f"), INK, 1.4f, 1.5f)
                ToonMath.shape(canvas, listOf(-8f to 2f, 8f to 2f, 7f to 14f, 0f to 22f, -7f to 14f), c("#64748b"), INK, 1.8f)
            }
            "arit" -> {
                ToonMath.rect(canvas, -2.5f, 3f, 5f, 13f, c("#78350f"), INK, 1.4f, 2f)
                canvas.drawArc(RectF(-12f, -20f, 13f, 6f), -170f, 215f, false, ToonMath.makeStroke(INK, 6.2f))
                canvas.drawArc(RectF(-12f, -20f, 13f, 6f), -170f, 215f, false, ToonMath.makeStroke(c("#e2e8f0"), 3.6f))
            }
            "garpu_taman" -> {
                ToonMath.line(canvas, 0f, -20f, 0f, 4f, c("#92400e"), 3.8f)
                ToonMath.rect(canvas, -8f, 3f, 16f, 4f, c("#475569"), INK, 1.5f, 1f)
                for (gx in listOf(-6.5f, -2.2f, 2.2f, 6.5f)) {
                    ToonMath.line(canvas, gx, 6f, gx, 20f, c("#94a3b8"), 2.4f)
                }
            }
            "penyiram_tanaman" -> {
                ToonMath.rect(canvas, -11f, -5f, 18f, 16f, c("#22c55e"), INK, 1.8f, 3f)
                ToonMath.line(canvas, 7f, 3f, 17f, -7f, c("#16a34a"), 4.2f)
                ToonMath.oval(canvas, 18f, -8f, 3.5f, 5f, c("#15803d"), INK, 1.3f, 35f)
                canvas.drawArc(RectF(-16f, -13f, 2f, 4f), 170f, 180f, false, ToonMath.makeStroke(c("#16a34a"), 3f))
            }
            "pancing" -> {
                ToonMath.line(canvas, -14f, 18f, 16f, -22f, c("#78350f"), 3.2f)
                ToonMath.line(canvas, 16f, -22f, 16f, 8f, Color.WHITE, 1.4f)
                ToonMath.circ(canvas, -8f, 11f, 4f, c("#facc15"), INK, 1.4f)
                ToonMath.circ(canvas, 16f, 10f, 2.5f, c("#ef4444"), INK, 1f)
            }
            "jaring_ikan" -> {
                ToonMath.line(canvas, -12f, 18f, 2f, 0f, c("#92400e"), 3.6f)
                ToonMath.oval(canvas, 8f, -9f, 10f, 11f, ToonMath.withAlpha(c("#e2e8f0"), 0.52f), INK, 2f)
                ToonMath.line(canvas, 1f, -12f, 15f, -6f, c("#94a3b8"), 1.2f)
                ToonMath.line(canvas, 1f, -5f, 15f, -12f, c("#94a3b8"), 1.2f)
                ToonMath.line(canvas, 8f, -19f, 8f, 2f, c("#94a3b8"), 1.2f)
            }
            // === Makanan dan minuman ===
            "nasi_bungkus" -> {
                ToonMath.shape(canvas, listOf(-14f to 7f, -4f to -11f, 10f to -8f, 14f to 8f, 0f to 13f), c("#d4a373"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-8f to 4f, -1f to -6f, 8f to 3f, 0f to 8f), c("#65a30d"), null, 0f)
                ToonMath.line(canvas, -9f, 2f, 9f, 2f, c("#dc2626"), 2.2f)
            }
            "roti" -> {
                ToonMath.rect(canvas, -13f, -6f, 26f, 16f, c("#eab308"), INK, 1.8f, 6f)
                ToonMath.rect(canvas, -10f, -3f, 20f, 10f, c("#fef9c3"), null, 0f, 4f)
                ToonMath.oval(canvas, -4f, -8f, 6f, 4f, c("#ca8a04"), INK, 1.4f)
                ToonMath.oval(canvas, 4f, -8f, 6f, 4f, c("#ca8a04"), INK, 1.4f)
            }
            "pisang" -> {
                canvas.drawArc(RectF(-13f, -13f, 14f, 14f), 115f, 175f, false, ToonMath.makeStroke(INK, 10.5f))
                canvas.drawArc(RectF(-13f, -13f, 14f, 14f), 115f, 175f, false, ToonMath.makeStroke(c("#facc15"), 6.8f))
                ToonMath.circ(canvas, 6f, -10f, 2.2f, c("#78350f"), null, 0f)
            }
            "apel" -> {
                ToonMath.circ(canvas, -3.5f, 2f, 8.5f, c("#ef4444"), INK, 1.6f)
                ToonMath.circ(canvas, 3.5f, 2f, 8.5f, c("#ef4444"), INK, 1.6f)
                ToonMath.circ(canvas, 0f, 2f, 7f, c("#ef4444"), null, 0f)
                ToonMath.line(canvas, 0f, -6f, 1f, -13f, c("#78350f"), 2.4f)
                ToonMath.leaf(canvas, 2f, -10f, 8f, 4f, -25f, c("#22c55e"))
            }
            "mangga" -> {
                ToonMath.oval(canvas, 0f, 2f, 10f, 13f, c("#f59e0b"), INK, 1.8f, 22f)
                ToonMath.oval(canvas, -3f, -2f, 5f, 8f, c("#fbbf24"), null, 0f, 22f)
                ToonMath.line(canvas, 3f, -10f, 4f, -15f, c("#78350f"), 2.2f)
                ToonMath.leaf(canvas, 5f, -12f, 8f, 3.5f, -20f, c("#16a34a"))
            }
            "es_teh" -> {
                ToonMath.shape(canvas, listOf(-8f to -10f, 8f to -10f, 6f to 13f, -6f to 13f), c("#e0f2fe"), INK, 1.8f)
                ToonMath.shape(canvas, listOf(-6.8f to -4f, 6.8f to -4f, 5.2f to 11.5f, -5.2f to 11.5f), c("#b45309"), null, 0f)
                ToonMath.rect(canvas, -4.5f, -6f, 4.5f, 4.5f, ToonMath.withAlpha(Color.WHITE, 0.85f), null, 0f, 1f)
                ToonMath.rect(canvas, 0.5f, -2f, 4.5f, 4.5f, ToonMath.withAlpha(Color.WHITE, 0.85f), null, 0f, 1f)
                ToonMath.line(canvas, 2f, 4f, 6f, -17f, c("#ef4444"), 2.4f)
            }
            "kopi" -> {
                ToonMath.rect(canvas, -9f, -7f, 18f, 18f, c("#f8fafc"), INK, 1.8f, 3f)
                ToonMath.oval(canvas, 0f, -7f, 9f, 3.2f, c("#451a03"), INK, 1.3f)
                canvas.drawArc(RectF(7f, -4f, 15f, 6f), -90f, 180f, false, ToonMath.makeStroke(INK, 2.4f))
                ToonMath.circ(canvas, sin(t * 3.5f) * 2f, -14f - (t * 10f % 8f), 2.8f, ToonMath.withAlpha(Color.WHITE, 0.6f), null, 0f)
            }
            "susu" -> {
                ToonMath.rect(canvas, -9f, -8f, 18f, 22f, Color.WHITE, INK, 1.8f, 2f)
                ToonMath.shape(canvas, listOf(-9f to -8f, 9f to -8f, 5f to -16f, -5f to -16f), c("#38bdf8"), INK, 1.6f)
                ToonMath.rect(canvas, -9f, -1f, 18f, 7f, c("#0284c7"), null, 0f)
            }
            "mie_instan" -> {
                ToonMath.rect(canvas, -13f, -10f, 26f, 20f, c("#f97316"), INK, 1.8f, 2f)
                ToonMath.rect(canvas, -10f, -6f, 20f, 8f, c("#fde047"), null, 0f, 1.5f)
                ToonMath.line(canvas, -7f, 5f, 7f, 5f, c("#dc2626"), 2.4f)
            }
            // === Barang lainnya ===
            "bola" -> {
                ToonMath.circ(canvas, 0f, 0f, 12.5f, c("#f97316"), INK, 2f)
                ToonMath.line(canvas, -12f, 0f, 12f, 0f, INK, 1.4f)
                ToonMath.line(canvas, 0f, -12f, 0f, 12f, INK, 1.4f)
                canvas.drawArc(RectF(-16f, -8f, -4f, 8f), -65f, 130f, false, ToonMath.makeStroke(INK, 1.4f))
                canvas.drawArc(RectF(4f, -8f, 16f, 8f), 115f, 130f, false, ToonMath.makeStroke(INK, 1.4f))
            }
            "mikrofon" -> {
                ToonMath.line(canvas, -5f, 16f, 5f, -3f, c("#1e293b"), 5.5f)
                ToonMath.circ(canvas, 7f, -8f, 7.5f, c("#64748b"), INK, 1.8f)
                ToonMath.line(canvas, 1f, -10f, 13f, -6f, c("#cbd5e1"), 1.3f)
                ToonMath.line(canvas, 2f, -5f, 12f, -12f, c("#cbd5e1"), 1.3f)
            }
            "helm" -> {
                ToonMath.circ(canvas, 0f, 0f, 13f, c("#ef4444"), INK, 2f)
                ToonMath.shape(canvas, listOf(-2f to -4f, 13f to -4f, 12f to 6f, -1f to 6f), c("#38bdf8"), INK, 1.6f)
                ToonMath.rect(canvas, -11f, 8f, 22f, 4f, c("#1e293b"), INK, 1.2f, 2f)
            }
            "topi" -> {
                canvas.drawArc(RectF(-12f, -11f, 12f, 9f), 180f, 180f, true, ToonMath.makeFill(c("#2563eb")))
                canvas.drawArc(RectF(-12f, -11f, 12f, 9f), 180f, 180f, true, ToonMath.makeStroke(INK, 1.8f))
                ToonMath.rect(canvas, -12f, -1f, 28f, 4.5f, c("#1d4ed8"), INK, 1.6f, 2f)
                ToonMath.circ(canvas, 0f, -11f, 2.2f, c("#facc15"), INK, 1f)
            }
            "jaket" -> {
                ToonMath.shape(canvas, listOf(-7f to -13f, 7f to -13f, 16f to -5f, 13f to 5f, 8f to 2f, 8f to 14f, -8f to 14f, -8f to 2f, -13f to 5f, -16f to -5f), c("#0f766e"), INK, 1.8f)
                ToonMath.line(canvas, 0f, -13f, 0f, 14f, c("#fde047"), 2f)
                ToonMath.rect(canvas, -5.5f, 4f, 3.8f, 4f, c("#115e59"), INK, 1f, 1f)
                ToonMath.rect(canvas, 1.8f, 4f, 3.8f, 4f, c("#115e59"), INK, 1f, 1f)
            }
            else -> {
                ToonMath.circ(canvas, 0f, 0f, 9f, c("#ffd21a"), INK, 1.6f)
            }
        }
        canvas.restore()
    }

    private fun ToonMath.line(c: Canvas, p1: Pair<Float, Float>, p2: Pair<Float, Float>, color: Int, sw: Float) {
        line(c, p1.first, p1.second, p2.first, p2.second, color, sw)
    }

    /** Draw any of the 27 ALAS props / seating / carts / vehicles anchored at bottom-center (0, 0). */
    fun drawAlas(canvas: Canvas, id: String, t: Float = 0f, scale: Float = 1f, signText: String = "WARUNG") {
        canvas.save()
        canvas.scale(scale, scale)
        when (id) {
            "pos_ronda", "pos_bambu", "pos_tembok", "pos_biru", "gardu" -> drawPosRonda(canvas, id)
            "gazebo" -> ToonVectors.drawGazebo(canvas)
            "saung" -> drawSaung(canvas)
            "bangku" -> {
                ToonMath.rect(canvas, -68f, -52f, 136f, 16f, c("#9a6432"), INK, 2.2f, 3f)
                ToonMath.rect(canvas, -58f, -36f, 12f, 36f, c("#6a4220"), INK, 2f)
                ToonMath.rect(canvas, 46f, -36f, 12f, 36f, c("#6a4220"), INK, 2f)
            }
            "kursi" -> {
                ToonMath.rect(canvas, -28f, -88f, 56f, 42f, c("#9a6432"), INK, 2f, 4f)
                ToonMath.rect(canvas, -30f, -48f, 60f, 12f, c("#b07640"), INK, 2f, 3f)
                ToonMath.rect(canvas, -24f, -36f, 8f, 36f, c("#6a4220"), INK, 1.8f)
                ToonMath.rect(canvas, 16f, -36f, 8f, 36f, c("#6a4220"), INK, 1.8f)
            }
            "tikar" -> {
                ToonMath.shape(canvas, listOf(-105f to -18f, 105f to -18f, 125f to 16f, -125f to 16f), c("#c8a858"), INK, 2f)
                var x = -90f
                while (x <= 90f) {
                    ToonMath.line(canvas, x, -18f, x * 1.18f, 16f, c("#a88238"), 1.6f)
                    x += 22f
                }
                ToonMath.line(canvas, -112f, -4f, 112f, -4f, c("#d83838"), 3f)
                ToonMath.line(canvas, -118f, 6f, 118f, 6f, c("#2a8a48"), 3f)
            }
            "sajadah", "tikar_masjid" -> {
                val wHalf = if (id == "tikar_masjid") 145f else 66f
                ToonMath.shape(canvas, listOf(-wHalf to -18f, wHalf to -18f, wHalf + 18f to 16f, -wHalf - 18f to 16f), c("#059669"), INK, 2.2f)
                ToonMath.shape(canvas, listOf(-wHalf + 12f to -12f, wHalf - 12f to -12f, wHalf + 6f to 10f, -wHalf - 6f to 10f), c("#047857"), c("#fde047"), 1.6f)
                if (id == "tikar_masjid") {
                    for (sx in -90..90 step 60) {
                        ToonMath.line(canvas, sx.toFloat(), -18f, sx.toFloat(), 16f, c("#fde047"), 2f)
                    }
                }
            }
            "meja_makan" -> {
                ToonMath.rect(canvas, -92f, -66f, 184f, 16f, c("#92400e"), INK, 2.2f, 3f)
                ToonMath.rect(canvas, -78f, -50f, 12f, 50f, c("#78350f"), INK, 2f)
                ToonMath.rect(canvas, 66f, -50f, 12f, 50f, c("#78350f"), INK, 2f)
                // Plates & tea cup on top
                ToonMath.oval(canvas, -38f, -70f, 16f, 5f, Color.WHITE, c("#0284c7"), 1.4f)
                ToonMath.oval(canvas, 34f, -70f, 16f, 5f, Color.WHITE, c("#0284c7"), 1.4f)
                ToonMath.rect(canvas, -6f, -84f, 12f, 18f, c("#e0f2fe"), INK, 1.4f, 2f)
            }
            "batu" -> {
                ToonMath.oval(canvas, 0f, -24f, 58f, 32f, c("#7a8086"), INK, 2.2f)
                ToonMath.oval(canvas, -14f, -36f, 26f, 12f, c("#9aa0a8"), null, 0f)
            }
            "kasur" -> {
                ToonMath.rect(canvas, -96f, -42f, 192f, 42f, c("#6a4220"), INK, 2.2f, 4f)
                ToonMath.rect(canvas, -92f, -68f, 184f, 32f, c("#f4f6fa"), INK, 2f, 6f)
                ToonMath.rect(canvas, -84f, -84f, 48f, 20f, c("#ffd8e4"), INK, 1.8f, 8f)
                ToonMath.rect(canvas, -28f, -68f, 120f, 30f, c("#4a9ad8"), INK, 1.8f, 5f)
            }
            "warung" -> {
                ToonMath.rect(canvas, -86f, -72f, 172f, 72f, c("#9a6432"), INK, 2.2f, 3f)
                ToonMath.planks(canvas, -86f, -72f, 172f, 72f, 18f)
                ToonMath.rect(canvas, -94f, -82f, 188f, 14f, c("#c88a4a"), INK, 2.2f, 2f)
            }
            "toko_utama" -> drawTokoUtama(canvas)
            "gerobak_bakso" -> ToonVectors.drawGerobakBakso(canvas, t)
            "gerobak_siomay" -> ToonVectors.drawGerobakSiomay(canvas, t)
            "warung_jajan" -> ToonVectors.drawWarungJajan(canvas)
            "gerobak_kayu" -> ToonVectors.drawGerobakKayu(canvas, t)
            "gerobak_ketoprak", "gerobak_es", "gerobak_gorengan" ->
                drawGerobak(canvas, id, t, signText)
            "pikap" -> ToonVectors.drawPikap(canvas)
            "mobil_putih" -> ToonVectors.drawMobilPutih(canvas)
            "mobil_biru" -> ToonVectors.drawMobilBiru(canvas)
            "motor_merah" -> ToonVectors.drawMotorSport(canvas, c("#d42422"))
            "motor_biru" -> ToonVectors.drawMotorSport(canvas, c("#1456d4"))
            "motor_matic" -> ToonVectors.drawMotorMatic(canvas)
        }
        canvas.restore()
    }

    private fun drawPosRonda(c: Canvas, id: String) {
        val wood = when (id) {
            "pos_bambu" -> c("#b89a58")
            "pos_tembok" -> c("#d8d0c4")
            "pos_biru" -> c("#8a6a42")
            else -> c("#8a5a2e")
        }
        val roof = when (id) {
            "pos_biru" -> c("#2a68b0")
            "pos_bambu" -> c("#c8a84a")
            else -> c("#a8422a")
        }
        // Raised platform
        ToonMath.rect(c, -124f, -48f, 248f, 16f, c("#7a4a24"), INK, 2.4f, 2f)
        ToonMath.rect(c, -110f, -32f, 18f, 32f, c("#5a3418"), INK, 2f)
        ToonMath.rect(c, 92f, -32f, 18f, 32f, c("#5a3418"), INK, 2f)
        // Back wall
        ToonMath.rect(c, -110f, -158f, 220f, 110f, wood, INK, 2.2f)
        ToonMath.planks(c, -110f, -158f, 220f, 110f, 18f)
        // Pillars
        ToonMath.rect(c, -114f, -168f, 14f, 120f, c("#6a4220"), INK, 2f)
        ToonMath.rect(c, 100f, -168f, 14f, 120f, c("#6a4220"), INK, 2f)
        // Rail
        ToonMath.rect(c, -108f, -86f, 216f, 9f, c("#9a6a38"), INK, 1.8f)
        // Kentongan
        ToonMath.rect(c, 74f, -142f, 14f, 44f, c("#5a3a18"), INK, 1.8f, 4f)
        ToonMath.line(c, 81f, -168f, 81f, -142f, INK, 2f)
        // Roof
        ToonMath.shape(c, listOf(-142f to -162f, 142f to -162f, 98f to -216f, -98f to -216f), roof, INK, 2.6f)
        ToonMath.line(c, -120f, -182f, 120f, -182f, ToonMath.shade(roof, 0.8f), 2f)
    }

    private fun drawGazebo(c: Canvas) {
        ToonMath.rect(c, -120f, -48f, 240f, 16f, c("#9a6432"), INK, 2.4f)
        ToonMath.rect(c, -106f, -32f, 16f, 32f, c("#6a4220"), INK, 2f)
        ToonMath.rect(c, 90f, -32f, 16f, 32f, c("#6a4220"), INK, 2f)
        ToonMath.rect(c, -108f, -168f, 12f, 120f, c("#7a4a24"), INK, 2f)
        ToonMath.rect(c, 96f, -168f, 12f, 120f, c("#7a4a24"), INK, 2f)
        ToonMath.rect(c, -108f, -84f, 216f, 8f, c("#b07640"), INK, 1.6f)
        ToonMath.shape(c, listOf(-148f to -162f, 148f to -162f, 0f to -234f), c("#b85a2a"), INK, 2.6f)
    }

    private fun drawSaung(c: Canvas) {
        ToonMath.rect(c, -110f, -40f, 220f, 12f, c("#b89a58"), INK, 2.2f)
        ToonMath.rect(c, -96f, -28f, 12f, 28f, c("#8a6a38"), INK, 2f)
        ToonMath.rect(c, 84f, -28f, 12f, 28f, c("#8a6a38"), INK, 2f)
        ToonMath.rect(c, -96f, -150f, 10f, 110f, c("#8a6a38"), INK, 2f)
        ToonMath.rect(c, 86f, -150f, 10f, 110f, c("#8a6a38"), INK, 2f)
        ToonMath.shape(c, listOf(-138f to -146f, 138f to -146f, 0f to -212f), c("#d0a84a"), INK, 2.4f)
    }

    private fun drawTokoUtama(c: Canvas) {
        ToonMath.rect(c, -170f, -220f, 340f, 220f, c("#f4ece0"), INK, 2.8f, 6f)
        ToonMath.rect(c, -182f, -238f, 364f, 38f, c("#2a7ad8"), INK, 2.6f, 6f)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText("TOKO UTAMA", 0f, -210f, tp)
        // Awning stripes
        for (i in 0 until 8) {
            val ax = -176f + i * 44f
            ToonMath.shape(c, listOf(ax to -198f, ax + 44f to -198f, ax + 44f to -168f, ax to -168f),
                if (i % 2 == 0) c("#ff5449") else Color.WHITE, INK, 1.5f)
        }
        // Display window + door
        ToonMath.rect(c, -142f, -138f, 150f, 92f, c("#bfe9ff"), INK, 2.4f, 4f)
        ToonMath.rect(c, 42f, -138f, 92f, 138f, c("#8a5a2e"), INK, 2.4f, 4f)
        ToonMath.rect(c, 58f, -122f, 60f, 62f, c("#bfe9ff"), INK, 1.8f, 2f)
        ToonMath.circ(c, 122f, -64f, 5f, c("#ffd21a"), INK, 1.4f)
    }

    private fun drawGerobak(c: Canvas, id: String, t: Float, customSign: String) {
        val bodyColor = when (id) {
            "gerobak_bakso" -> c("#2a7ad8")
            "gerobak_siomay" -> c("#2f9f6a")
            "gerobak_ketoprak" -> c("#d87a2a")
            "gerobak_es" -> c("#30b8d8")
            "gerobak_gorengan" -> c("#c86a1a")
            "warung_jajan" -> c("#e84a7a")
            else -> c("#9a6432")
        }
        val label = when (id) {
            "gerobak_bakso" -> "MIE BAKSO"
            "gerobak_siomay" -> "SIOMAY"
            "gerobak_ketoprak" -> "KETOPRAK"
            "gerobak_es" -> "ES SEGAR"
            "gerobak_gorengan" -> customSign.ifBlank { "GORENGAN" }
            "warung_jajan" -> "JAJANAN"
            else -> customSign.ifBlank { "WARUNG" }
        }
        // Wheels
        ToonMath.circ(c, -54f, -24f, 24f, c("#2a2e34"), INK, 2.2f)
        ToonMath.circ(c, -54f, -24f, 11f, c("#c8a878"), INK, 1.6f)
        ToonMath.circ(c, 54f, -24f, 24f, c("#2a2e34"), INK, 2.2f)
        ToonMath.circ(c, 54f, -24f, 11f, c("#c8a878"), INK, 1.6f)
        // Push handles
        ToonMath.line(c, -86f, -92f, -124f, -92f, c("#6a4220"), 5f)
        // Main box
        ToonMath.rect(c, -88f, -108f, 176f, 80f, bodyColor, INK, 2.6f, 4f)
        ToonMath.rect(c, -88f, -108f, 176f, 26f, c("#ffd21a"), INK, 2f, 2f)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText(label, 0f, -89f, tp)
        // Glass display
        ToonMath.rect(c, -74f, -162f, 148f, 54f, ToonMath.withAlpha(c("#d8f4ff"), 0.85f), INK, 2.2f, 3f)
        // Canopy posts & roof
        ToonMath.rect(c, -86f, -196f, 8f, 88f, c("#5a3a1e"), INK, 1.6f)
        ToonMath.rect(c, 78f, -196f, 8f, 88f, c("#5a3a1e"), INK, 1.6f)
        ToonMath.shape(c, listOf(-106f to -192f, 106f to -192f, 92f to -216f, -92f to -216f), ToonMath.shade(bodyColor, 0.82f), INK, 2.4f)
        // Steam puff
        val sy = -170f - (t * 28f % 24f)
        ToonMath.circ(c, -24f, sy, 6f, ToonMath.withAlpha(Color.WHITE, 0.55f), null, 0f)
    }

    private fun drawPikap(c: Canvas) {
        // Cargo bed
        ToonMath.rect(c, -138f, -90f, 146f, 44f, c("#2a6ad8"), INK, 2.6f, 4f)
        // Cab
        ToonMath.shape(c, listOf(8f to -46f, 134f to -46f, 134f to -88f, 82f to -96f, 64f to -138f, 8f to -138f), c("#2a6ad8"), INK, 2.6f)
        // Window
        ToonMath.shape(c, listOf(22f to -98f, 70f to -98f, 58f to -128f, 22f to -128f), c("#a8e4ff"), INK, 2f)
        // Headlight
        ToonMath.rect(c, 122f, -82f, 12f, 14f, c("#fff2a0"), INK, 1.6f, 2f)
        // Wheels
        listOf(-82f, 78f).forEach { wx ->
            ToonMath.circ(c, wx, -30f, 30f, c("#22262e"), INK, 2.6f)
            ToonMath.circ(c, wx, -30f, 14f, c("#c8d0d8"), INK, 1.8f)
        }
    }

    private fun drawSportCar(c: Canvas, body: Int, dark: Int) {
        ToonMath.shape(c, listOf(
            -138f to -42f, 142f to -42f, 134f to -76f, 72f to -88f,
            26f to -126f, -54f to -126f, -102f to -84f, -142f to -74f
        ), body, INK, 2.6f)
        ToonMath.shape(c, listOf(-86f to -84f, -46f to -116f, 18f to -116f, 56f to -84f), c("#1a2e44"), INK, 2f)
        ToonMath.line(c, -120f, -60f, 120f, -60f, dark, 3f)
        ToonMath.rect(c, 118f, -72f, 18f, 10f, c("#fff2a0"), INK, 1.4f, 2f)
        listOf(-84f, 82f).forEach { wx ->
            ToonMath.circ(c, wx, -28f, 28f, c("#1e2228"), INK, 2.4f)
            ToonMath.circ(c, wx, -28f, 13f, c("#d8dfe6"), INK, 1.6f)
        }
    }

    private fun drawSportMotor(c: Canvas, body: Int) {
        listOf(-58f, 58f).forEach { wx ->
            ToonMath.circ(c, wx, -26f, 26f, c("#1e2228"), INK, 2.4f)
            ToonMath.circ(c, wx, -26f, 12f, c("#c8d0d8"), INK, 1.6f)
        }
        ToonMath.shape(c, listOf(-68f to -54f, -10f to -68f, 38f to -84f, 64f to -62f, 26f to -42f, -36f to -40f), body, INK, 2.4f)
        ToonMath.rect(c, -46f, -72f, 44f, 12f, c("#22262e"), INK, 1.8f, 5f)
        ToonMath.line(c, 48f, -26f, 34f, -102f, c("#9aa4b0"), 5f)
        ToonMath.line(c, 22f, -102f, 48f, -102f, INK, 4.5f)
        ToonMath.circ(c, 60f, -72f, 8f, c("#fff2a0"), INK, 1.6f)
    }

    private fun drawMaticMotor(c: Canvas) {
        listOf(-52f, 52f).forEach { wx ->
            ToonMath.circ(c, wx, -22f, 22f, c("#1e2228"), INK, 2.4f)
            ToonMath.circ(c, wx, -22f, 10f, c("#c8d0d8"), INK, 1.6f)
        }
        ToonMath.shape(c, listOf(-62f to -46f, -16f to -62f, 26f to -38f, 46f to -88f, 58f to -84f, 38f to -28f, -36f to -30f), c("#2fe08b"), INK, 2.4f)
        ToonMath.rect(c, -52f, -68f, 46f, 12f, c("#22262e"), INK, 1.8f, 5f)
        ToonMath.line(c, 32f, -100f, 54f, -100f, INK, 4.5f)
        ToonMath.circ(c, 58f, -86f, 8f, c("#fff2a0"), INK, 1.6f)
    }

    fun drawBucket(c: Canvas, x: Float, y: Float, scale: Float = 1f) {
        c.save()
        c.translate(x, y)
        c.scale(scale, scale)
        ToonMath.shape(c, listOf(-18f to -26f, 18f to -26f, 14f to 0f, -14f to 0f), c("#e8422c"), INK, 2.2f)
        ToonMath.oval(c, 0f, -26f, 18f, 5f, c("#2a8ae0"), INK, 2f)
        c.drawArc(RectF(-18f, -44f, 18f, -12f), 180f, 180f, false, ToonMath.makeStroke(INK, 2.4f))
        c.restore()
    }

    fun drawBoat(c: Canvas, x: Float, y: Float, scale: Float = 1f, t: Float = 0f) {
        c.save()
        c.translate(x, y + sin(t * 2.2f) * 3f)
        c.scale(scale, scale)
        ToonMath.shape(c, listOf(-86f to -14f, 86f to -14f, 64f to 16f, -64f to 16f), c("#8a4a24"), INK, 2.6f)
        ToonMath.line(c, -74f, -2f, 74f, -2f, c("#e8c870"), 3f)
        ToonMath.line(c, 0f, -14f, 0f, -108f, c("#6a3a18"), 5f)
        ToonMath.shape(c, listOf(2f to -102f, 56f to -46f, 2f to -30f), c("#f8f4e8"), INK, 2f)
        c.restore()
    }
}
