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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Detailed vector illustrations for carts, stalls, gazebo, and vehicles
 * drawn cleanly with Android Canvas primitives and Bezier paths.
 * All objects are anchored at bottom-center (0, 0).
 */
object ToonVectors {
    private val INK = Color.parseColor("#24150e")
    private fun c(hex: String) = Color.parseColor(hex)

    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private fun stroke(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        this.color = color
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun rect(g: Canvas, x: Float, y: Float, w: Float, h: Float, fillCol: Int?, strokeCol: Int? = INK, sw: Float = 2.4f, r: Float = 0f) {
        val rf = RectF(x, y, x + w, y + h)
        if (fillCol != null) g.drawRoundRect(rf, r, r, fill(fillCol))
        if (strokeCol != null && sw > 0f) g.drawRoundRect(rf, r, r, stroke(strokeCol, sw))
    }

    private fun poly(g: Canvas, pts: List<Pair<Float, Float>>, fillCol: Int?, strokeCol: Int? = INK, sw: Float = 2.4f, close: Boolean = true) {
        if (pts.size < 2) return
        val p = Path()
        p.moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) p.lineTo(pts[i].first, pts[i].second)
        if (close) p.close()
        if (fillCol != null) g.drawPath(p, fill(fillCol))
        if (strokeCol != null && sw > 0f) g.drawPath(p, stroke(strokeCol, sw))
    }

    private fun spokedWheel(g: Canvas, cx: Float, cy: Float, r: Float, rimCol: Int = c("#d8dce0"), tireCol: Int = c("#3b3532"), spokes: Int = 10) {
        g.drawCircle(cx, cy, r, fill(tireCol))
        g.drawCircle(cx, cy, r, stroke(INK, 2.6f))
        g.drawCircle(cx, cy, r * 0.80f, fill(rimCol))
        g.drawCircle(cx, cy, r * 0.80f, stroke(INK, 2f))
        val sp = stroke(c("#4e423a"), maxOf(1.6f, r * 0.055f))
        for (i in 0 until spokes) {
            val a = i * (2f * PI.toFloat() / spokes)
            g.drawLine(cx, cy, cx + cos(a) * r * 0.78f, cy + sin(a) * r * 0.78f, sp)
        }
        g.drawCircle(cx, cy, r * 0.2f, fill(c("#8c7c70")))
        g.drawCircle(cx, cy, r * 0.2f, stroke(INK, 1.8f))
    }

    private fun stripedAwning(
        g: Canvas,
        xLeft: Float,
        xRight: Float,
        yTop: Float,
        yBot: Float,
        insetTop: Float = 16f,
        stripes: Int = 8,
        colA: Int = c("#c83d2e"),
        colB: Int = c("#f5e8c8")
    ) {
        val scallopH = 12f
        val topW = (xRight - xLeft) - insetTop * 2f
        val botW = xRight - xLeft
        for (i in 0 until stripes) {
            val u0 = i.toFloat() / stripes
            val u1 = (i + 1).toFloat() / stripes
            val tx0 = xLeft + insetTop + topW * u0
            val tx1 = xLeft + insetTop + topW * u1
            val bx0 = xLeft + botW * u0
            val bx1 = xLeft + botW * u1
            val col = if (i % 2 == 0) colA else colB
            val p = Path().apply {
                moveTo(tx0, yTop)
                lineTo(tx1, yTop)
                lineTo(bx1, yBot)
                quadTo((bx0 + bx1) * 0.5f, yBot + scallopH * 1.4f, bx0, yBot)
                close()
            }
            g.drawPath(p, fill(col))
            // Subtle bottom shade on scallop
            g.drawPath(p, stroke(INK, 2.2f))
        }
        // Top ridge beam
        rect(g, xLeft + insetTop - 4f, yTop - 6f, topW + 8f, 8f, c("#8c5630"), INK, 2f, 3f)
    }

    private fun shadow(g: Canvas, rx: Float, ry: Float, y: Float = 0f, alpha: Int = 78) {
        g.drawOval(RectF(-rx, y - ry, rx, y + ry), fill(Color.argb(alpha, 10, 14, 18)))
    }

    // -------------------------------------------------------------------------
    // 1. GEROBAK MIE BAKSO (Image 1)
    // -------------------------------------------------------------------------
    fun drawGerobakBakso(g: Canvas, t: Float) {
        shadow(g, 118f, 9f)
        val wood = c("#8a5426")
        val woodDark = c("#613918")
        val glass = c("#c7ced4")

        // Push handle on left
        rect(g, -138f, -110f, 32f, 10f, woodDark, INK, 2.2f, 2f)
        // Front caster leg & wheel
        rect(g, -96f, -54f, 10f, 34f, c("#4a4c50"), INK, 2f, 2f)
        poly(g, listOf(-102f to -30f, -84f to -30f, -80f to -14f, -94f to -14f), c("#c2b8aa"), INK, 2f)
        g.drawCircle(-91f, -15f, 14f, fill(c("#3a3634")))
        g.drawCircle(-91f, -15f, 14f, stroke(INK, 2.2f))
        g.drawCircle(-91f, -15f, 6f, fill(c("#a09a92")))

        // Lower body frame + 3 grey panels
        rect(g, -100f, -114f, 198f, 74f, wood, INK, 2.8f, 2f)
        for (i in 0..2) {
            val px = -92f + i * 64f
            rect(g, px, -105f, 54f, 56f, glass, woodDark, 3f, 2f)
            // Soft diagonal reflection
            poly(g, listOf((px + 8f) to -102f, (px + 20f) to -102f, (px + 6f) to -53f, (px + 2f) to -53f), Color.argb(65, 255, 255, 255), null, 0f)
        }

        // Counter ledge (extends slightly right for sauce bottle)
        rect(g, -112f, -120f, 240f, 9f, woodDark, INK, 2.6f, 2f)

        // Upper frame posts & open background
        rect(g, -98f, -226f, 9f, 106f, wood, INK, 2.4f)
        rect(g, 89f, -226f, 9f, 106f, wood, INK, 2.4f)
        rect(g, -16f, -226f, 9f, 106f, wood, INK, 2.4f)

        // Top signboxes: MIE | BAKSO
        rect(g, -89f, -220f, 73f, 28f, c("#a5a9ad"), woodDark, 3.2f, 2f)
        rect(g, -7f, -220f, 96f, 28f, c("#a5a9ad"), woodDark, 3.2f, 2f)
        val signP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c("#d45122")
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        g.drawText("MIE", -52.5f, -200f, signP)
        g.drawText("BAKSO", 41f, -200f, signP)

        // Left glass meatball showcase
        rect(g, -89f, -186f, 73f, 46f, c("#ede8de"), woodDark, 3f)
        rect(g, -89f, -138f, 73f, 18f, c("#b5babf"), woodDark, 2.6f)
        // Pile of meatballs inside
        for (row in 0..1) {
            for (i in 0..4 - row) {
                val mx = -79f + i * 13f + row * 6f
                val my = -146f - row * 9f
                g.drawCircle(mx, my, 6.5f, fill(c("#8b837d")))
                g.drawCircle(mx - 1.5f, my - 2f, 2f, fill(c("#b8b2ac")))
            }
        }
        val miniSign = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c("#c84620")
            textSize = 11.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        g.drawText("BAKSO", -52.5f, -168f, miniSign)

        // Stacked bowls
        for (i in 0..2) {
            val by = -124f - i * 8f
            poly(g, listOf(-1f to by - 7f, 21f to by - 7f, 17f to by, 3f to by), c("#faf8f2"), INK, 1.8f)
            g.drawCircle(10f, by - 3.5f, 2f, fill(c("#d93829")))
        }
        // Aluminum steamer pot
        rect(g, 28f, -134f, 52f, 14f, c("#dfe4e8"), INK, 2f, 3f)
        g.drawArc(RectF(32f, -142f, 76f, -126f), 180f, 180f, true, fill(c("#c8cfd4")))
        g.drawArc(RectF(32f, -142f, 76f, -126f), 180f, 180f, true, stroke(INK, 1.8f))
        g.drawArc(RectF(48f, -146f, 60f, -138f), 180f, 180f, false, stroke(INK, 2.2f))

        // Steam puff
        val sy = -148f - (t * 24f % 20f)
        g.drawCircle(54f, sy, 5f, fill(Color.argb(120, 255, 255, 255)))

        // Red sauce bottle on right ledge
        rect(g, 108f, -146f, 13f, 26f, c("#b52e2a"), INK, 1.8f, 3f)
        rect(g, 111.5f, -160f, 6f, 15f, c("#d8c8be"), INK, 1.6f, 1.5f)
        rect(g, 110.5f, -162f, 8f, 3.5f, c("#b52e2a"), INK, 1.4f, 1f)

        // Flat overhanging roof
        rect(g, -156f, -236f, 266f, 12f, woodDark, INK, 2.8f, 2f)
        g.drawLine(-150f, -231f, 104f, -231f, stroke(c("#a86e3b"), 2f))

        // Main spoked wheel in foreground
        spokedWheel(g, 28f, -44f, 44f, c("#f2eee8"), c("#463f3b"), 10)
    }

    // -------------------------------------------------------------------------
    // 2. GEROBAK SIOMAY / JAJANAN (Image 2)
    // -------------------------------------------------------------------------
    fun drawGerobakSiomay(g: Canvas, t: Float) {
        shadow(g, 116f, 8f)
        val wood = c("#b06e3a")
        val greenPanel = c("#567452")
        val redPanel = c("#d44e3c")

        // Support leg on left + diagonal brace
        rect(g, -86f, -48f, 9f, 48f, wood, INK, 2.2f, 1f)
        poly(g, listOf(-77f to -28f, -52f to -48f, -45f to -48f, -77f to -20f), wood, INK, 2f)

        // Handle on left & hanging towel on right
        poly(g, listOf(-102f to -114f, -132f to -114f, -136f to -109f, -102f to -107f), wood, INK, 2f)
        rect(g, 98f, -110f, 14f, 6f, greenPanel, INK, 1.8f, 2f)
        poly(g, listOf(102f to -104f, 111f to -104f, 115f to -68f, 105f to -72f, 98f to -69f), c("#f2e4ce"), INK, 1.8f)

        // Main body with green panel, red panel, drawer
        rect(g, -102f, -118f, 204f, 74f, wood, INK, 2.6f, 2f)
        rect(g, -102f, -118f, 204f, 10f, greenPanel, INK, 2f)
        rect(g, -94f, -108f, 60f, 56f, greenPanel, INK, 2f)
        rect(g, -26f, -108f, 64f, 56f, redPanel, INK, 2f)
        // Drawer + lower red panel
        rect(g, 46f, -108f, 48f, 19f, wood, INK, 2f)
        g.drawLine(63f, -99f, 77f, -99f, stroke(INK, 2.2f))
        rect(g, 46f, -86f, 48f, 34f, redPanel, INK, 2f)

        // Countertop
        rect(g, -112f, -126f, 224f, 9f, c("#9e6032"), INK, 2.4f, 2f)

        // Side canopy poles
        rect(g, -98f, -214f, 8f, 88f, greenPanel, INK, 2f)
        rect(g, 90f, -214f, 8f, 88f, greenPanel, INK, 2f)

        // 2-tier aluminum steamer
        rect(g, -84f, -138f, 48f, 12f, c("#cfd5d8"), INK, 1.8f, 2f)
        rect(g, -84f, -150f, 48f, 12f, c("#e2e6e8"), INK, 1.8f, 2f)
        g.drawArc(RectF(-82f, -162f, -38f, -140f), 180f, 180f, true, fill(c("#cfd5d8")))
        g.drawArc(RectF(-82f, -162f, -38f, -140f), 180f, 180f, true, stroke(INK, 1.8f))
        rect(g, -65f, -166f, 10f, 5f, c("#8f969a"), INK, 1.5f, 1.5f)
        // Handles
        rect(g, -90f, -148f, 6f, 4f, INK, null, 0f, 1f)
        rect(g, -36f, -148f, 6f, 4f, INK, null, 0f, 1f)
        // Steam
        val sy = -170f - (t * 22f % 16f)
        g.drawCircle(-60f, sy, 4.5f, fill(Color.argb(120, 255, 255, 255)))

        // Skewer plate
        poly(g, listOf(-26f to -134f, 6f to -134f, 1f to -126f, -21f to -126f), c("#e8e4dc"), INK, 1.6f)
        for (i in 0..3) {
            val sx = -20f + i * 7f
            g.drawLine(sx, -134f, sx + 2f, -146f, stroke(INK, 1.6f))
            g.drawCircle(sx + 1f, -139f, 3f, fill(c("#8c4a26")))
        }

        // Glass showcase on right
        rect(g, 12f, -184f, 76f, 58f, c("#d4e7e2"), wood, 3.6f, 2f)
        g.drawLine(14f, -155f, 86f, -155f, stroke(wood, 2.8f))
        // Dimsum / siomay inside showcase
        g.drawCircle(30f, -160f, 8f, fill(c("#f0dca8")))
        g.drawCircle(42f, -160f, 7f, fill(c("#e2c890")))
        g.drawCircle(66f, -160f, 6.5f, fill(c("#e8d4b0")))
        g.drawCircle(34f, -131f, 7f, fill(c("#b8845a")))
        g.drawCircle(66f, -131f, 6.5f, fill(c("#7cb06c")))
        // Reflection
        poly(g, listOf(22f to -182f, 38f to -182f, 18f to -130f, 14f to -130f), Color.argb(80, 255, 255, 255), null, 0f)

        // Condiment bottles & bowl on top of showcase
        g.drawArc(RectF(18f, -201f, 36f, -184f), 0f, 180f, true, fill(c("#e89a64")))
        g.drawArc(RectF(18f, -201f, 36f, -184f), 0f, 180f, true, stroke(INK, 1.5f))
        rect(g, 42f, -204f, 8f, 20f, c("#2a2626"), INK, 1.5f, 2f)
        rect(g, 54f, -206f, 8f, 22f, c("#d8462c"), INK, 1.5f, 2f)
        rect(g, 66f, -205f, 16f, 21f, c("#c8a880"), INK, 1.6f, 2f)
        rect(g, 64f, -208f, 20f, 5f, c("#7094a0"), INK, 1.4f, 2f)

        // Stacked bowls
        for (i in 0..2) {
            rect(g, 64f, -131f - i * 5.5f, 20f, 6f, c("#e6c4aa"), INK, 1.4f, 2f)
            rect(g, 88f, -131f - i * 5.5f, 18f, 6f, c("#e6c4aa"), INK, 1.4f, 2f)
        }

        // Red/cream striped scalloped awning
        stripedAwning(g, -118f, 118f, -252f, -214f, insetTop = 18f, stripes = 9, colA = c("#c83d2e"), colB = c("#f5e8c8"))

        // Wooden spoked wheel
        spokedWheel(g, 24f, -42f, 42f, c("#9e6234"), c("#463830"), 10)
    }

    // -------------------------------------------------------------------------
    // 3. STAN BURGER / FAST FOOD KIOSK (Image 3)
    // -------------------------------------------------------------------------
    fun drawWarungJajan(g: Canvas) {
        shadow(g, 118f, 8f)
        val teal = c("#569bb0")
        val tealLight = c("#d4f4f8")

        // Feet
        rect(g, -94f, -7f, 18f, 7f, c("#3f4c54"), INK, 2f, 1f)
        rect(g, 76f, -7f, 18f, 7f, c("#3f4c54"), INK, 2f, 1f)

        // Base counter box
        rect(g, -104f, -96f, 208f, 89f, teal, INK, 2.6f, 2f)
        rect(g, -94f, -86f, 188f, 68f, tealLight, INK, 2f, 2f)

        // Back wall inside stall
        rect(g, -96f, -214f, 192f, 118f, c("#ead9ba"), INK, 2.4f)
        rect(g, -104f, -214f, 10f, 118f, teal, INK, 2.2f)
        rect(g, 94f, -214f, 10f, 118f, teal, INK, 2.2f)

        // Awning struts
        g.drawLine(-104f, -158f, -124f, -210f, stroke(INK, 3f))
        g.drawLine(104f, -158f, 124f, -210f, stroke(INK, 3f))

        // Countertop wooden slab
        rect(g, -112f, -105f, 224f, 10f, c("#d48b3b"), INK, 2.4f, 2f)

        // Left fries box + milkshake + soda cup
        rect(g, -90f, -138f, 22f, 33f, c("#f0b428"), INK, 1.8f, 2f)
        rect(g, -90f, -138f, 22f, 8f, c("#d4382c"), INK, 1.5f)
        for (i in 0..4) {
            rect(g, -88f + i * 4f, -154f + (i % 2) * 3f, 3f, 16f, c("#f2cb58"), INK, 1f, 1f)
        }
        // Milkshake
        poly(g, listOf(-60f to -138f, -38f to -138f, -42f to -105f, -56f to -105f), c("#f5b838"), INK, 1.8f)
        g.drawCircle(-49f, -142f, 11f, fill(Color.WHITE))
        g.drawCircle(-49f, -142f, 11f, stroke(INK, 1.6f))
        g.drawLine(-45f, -142f, -38f, -158f, stroke(c("#2f7fb8"), 2.8f))
        // Soda cup
        poly(g, listOf(-34f to -132f, -18f to -132f, -20f to -105f, -32f to -105f), c("#eb6a38"), INK, 1.8f)
        g.drawLine(-24f, -132f, -20f, -146f, stroke(INK, 2f))

        // Burger 1
        rect(g, -10f, -110f, 32f, 5f, c("#e6c080"), INK, 1.4f, 2f)
        rect(g, -11f, -116f, 34f, 6f, c("#6e381e"), INK, 1.4f, 2f)
        rect(g, -10f, -120f, 32f, 4f, c("#66a83a"), INK, 1.2f, 2f)
        g.drawArc(RectF(-10f, -134f, 22f, -114f), 180f, 180f, true, fill(c("#e8a43a")))
        g.drawArc(RectF(-10f, -134f, 22f, -114f), 180f, 180f, true, stroke(INK, 1.6f))

        // Bowl + Burger 2
        g.drawArc(RectF(26f, -126f, 58f, -104f), 0f, 180f, true, fill(c("#e06848")))
        g.drawArc(RectF(26f, -126f, 58f, -104f), 0f, 180f, true, stroke(INK, 1.6f))
        g.drawCircle(42f, -122f, 13f, fill(c("#e6a040")))
        g.drawCircle(42f, -122f, 13f, stroke(INK, 1.6f))

        g.drawArc(RectF(60f, -126f, 92f, -104f), 0f, 180f, true, fill(c("#6ab0c4")))
        g.drawArc(RectF(60f, -126f, 92f, -104f), 0f, 180f, true, stroke(INK, 1.6f))
        g.drawArc(RectF(62f, -134f, 90f, -114f), 180f, 180f, true, fill(c("#e8a43a")))
        g.drawArc(RectF(62f, -134f, 90f, -114f), 180f, 180f, true, stroke(INK, 1.6f))

        // Right fries cup + nugget bucket
        poly(g, listOf(80f to -138f, 100f to -138f, 96f to -105f, 84f to -105f), c("#6cb8b0"), INK, 1.8f)
        for (i in 0..3) rect(g, 82f + i * 4f, -152f + (i % 2) * 3f, 3f, 14f, c("#f2cb58"), INK, 1f, 1f)

        // Striped scalloped awning
        stripedAwning(g, -132f, 132f, -248f, -206f, insetTop = 26f, stripes = 11, colA = c("#bd2e2a"), colB = c("#f8ebd0"))

        // Top red header frame board
        rect(g, -108f, -278f, 216f, 30f, c("#bd2e2a"), INK, 2.6f, 2f)
        rect(g, -101f, -272f, 202f, 18f, null, c("#f2d8a8"), 1.6f, 2f)
    }

    // -------------------------------------------------------------------------
    // 4. GEROBAK KAYU MINUMAN (Image 5)
    // -------------------------------------------------------------------------
    fun drawGerobakKayu(g: Canvas, t: Float) {
        shadow(g, 120f, 9f)
        val wood = c("#9c7040")
        val woodLight = c("#b48652")
        val woodDark = c("#6c4824")

        // Right support legs
        rect(g, 92f, -46f, 9f, 46f, woodDark, INK, 2f)
        rect(g, 74f, -46f, 9f, 28f, woodDark, INK, 2f)

        // Small wire trash bin on left
        poly(g, listOf(-122f to -44f, -96f to -44f, -100f to -2f, -118f to -2f), Color.argb(140, 220, 224, 228), c("#6e747a"), 1.8f)
        for (i in 0..3) {
            val bx = -118f + i * 5.5f
            g.drawLine(bx, -42f, bx + 1.5f, -4f, stroke(c("#8c9298"), 1f))
        }

        // Left push handles
        rect(g, -138f, -116f, 44f, 8f, woodDark, INK, 2f, 2f)
        // Main wooden plank counter
        rect(g, -96f, -98f, 196f, 52f, wood, INK, 2.4f)
        for (i in 1..6) {
            val px = -96f + i * 28f
            g.drawLine(px, -98f, px, -46f, stroke(woodDark, 1.8f))
        }
        // Angled front shelf skirt
        poly(g, listOf(-114f to -98f, 118f to -98f, 102f to -118f, -98f to -118f), woodLight, INK, 2.4f)
        rect(g, -102f, -124f, 224f, 8f, wood, INK, 2.2f, 2f)

        // Upper posts & wooden fascia roof
        rect(g, -94f, -214f, 10f, 92f, wood, INK, 2.2f)
        rect(g, 88f, -214f, 10f, 92f, wood, INK, 2.2f)
        rect(g, -96f, -242f, 196f, 30f, wood, INK, 2.4f)
        for (i in 1..6) {
            val px = -96f + i * 28f
            g.drawLine(px, -242f, px, -212f, stroke(woodDark, 1.6f))
        }
        // Dark flat roof trapezoid
        poly(g, listOf(-114f to -242f, 118f to -242f, 96f to -258f, -92f to -258f), c("#1c2026"), INK, 2.6f)

        // 3 hanging glowing light bulbs
        val glowAlpha = (140 + (sin(t * 2.5f) * 30f).toInt()).coerceIn(90, 190)
        for (bx in floatArrayOf(-38f, 2f, 42f)) {
            g.drawLine(bx, -212f, bx, -198f, stroke(c("#3a3a3a"), 2f))
            g.drawCircle(bx, -193f, 11f, fill(Color.argb(glowAlpha / 3, 255, 240, 160)))
            g.drawCircle(bx, -193f, 5f, fill(c("#fff8d0")))
            g.drawCircle(bx, -193f, 5f, stroke(c("#7a7a7a"), 1.2f))
        }

        // Yellow cups, juice glasses, snack plates, green & white bottles
        rect(g, -74f, -142f, 12f, 18f, c("#f4b62c"), INK, 1.4f, 2f)
        rect(g, -58f, -142f, 12f, 18f, c("#f4b62c"), INK, 1.4f, 2f)
        rect(g, -40f, -140f, 10f, 16f, c("#ffca28"), INK, 1.3f, 1f)
        rect(g, -26f, -140f, 10f, 16f, c("#ffca28"), INK, 1.3f, 1f)
        // Snack plates
        g.drawOval(RectF(-12f, -129f, 20f, -121f), fill(c("#f4f4f4")))
        g.drawOval(RectF(-10f, -133f, 18f, -125f), fill(c("#e86c3a")))
        g.drawOval(RectF(24f, -129f, 52f, -121f), fill(c("#f4f4f4")))
        g.drawOval(RectF(26f, -133f, 50f, -125f), fill(c("#c8782c")))
        // Green, purple & white bottles
        rect(g, 48f, -162f, 11f, 38f, c("#5c9838"), INK, 1.4f, 3f)
        rect(g, 60f, -152f, 9f, 28f, c("#88284e"), INK, 1.4f, 2f)
        rect(g, 71f, -160f, 12f, 36f, c("#f2f4f6"), INK, 1.4f, 3f)
        rect(g, 85f, -162f, 12f, 38f, c("#e8eef2"), INK, 1.4f, 3f)

        // Spoked wooden wheel
        spokedWheel(g, -4f, -44f, 44f, c("#dcd4cc"), c("#1a1c20"), 12)
    }

    // -------------------------------------------------------------------------
    // 5. GAZEBO KAYU (Image 7)
    // -------------------------------------------------------------------------
    fun drawGazebo(g: Canvas) {
        shadow(g, 134f, 10f)
        val wood = c("#a86a40")
        val woodLight = c("#be7f52")
        val woodDark = c("#724226")
        val stone = c("#c8c6be")
        val roof = c("#c86e48")
        val roofDark = c("#9e4e2e")

        // Stone base plinths
        for (px in floatArrayOf(-102f, 84f)) {
            rect(g, px, -16f, 26f, 16f, stone, INK, 2.2f, 2f)
            rect(g, px + 3f, -52f, 20f, 36f, wood, INK, 2.2f, 1f)
        }

        // Floor deck & underside beams
        rect(g, -112f, -58f, 232f, 12f, woodLight, INK, 2.4f, 2f)
        for (i in 0..4) {
            val ly = -60f - i * 4.5f
            g.drawLine(-92f, ly, 100f, ly, stroke(woodDark, 1.6f))
        }
        // Perspective wooden floor trapezoid
        poly(g, listOf(-98f to -58f, 106f to -58f, 84f to -84f, -76f to -84f), woodLight, INK, 2.2f)

        // Back railing slats
        rect(g, -76f, -104f, 160f, 6f, wood, INK, 1.8f)
        rect(g, -76f, -94f, 160f, 5f, wood, INK, 1.6f)
        for (i in 0..7) {
            val bx = -66f + i * 20f
            g.drawLine(bx, -104f, bx, -84f, stroke(woodDark, 2.6f))
        }
        // Side perspective rails
        poly(g, listOf(-92f to -108f, -74f to -104f, -74f to -97f, -92f to -99f), wood, INK, 1.8f)
        poly(g, listOf(100f to -108f, 82f to -104f, 82f to -97f, 100f to -99f), wood, INK, 1.8f)

        // 4 sturdy pillars
        rect(g, -100f, -196f, 18f, 144f, wood, INK, 2.4f)
        rect(g, 90f, -196f, 18f, 144f, wood, INK, 2.4f)
        // Small armrests sticking out
        rect(g, -108f, -112f, 30f, 5f, woodLight, INK, 1.8f, 1f)
        rect(g, 86f, -112f, 30f, 5f, woodLight, INK, 1.8f, 1f)

        // Dark eaves overhang underside
        poly(g, listOf(-148f to -204f, 156f to -204f, 118f to -178f, -110f to -178f), woodDark, INK, 2.4f)
        for (i in -4..4) {
            g.drawLine(i * 22f + 4f, -178f, i * 32f + 4f, -204f, stroke(wood, 1.8f))
        }

        // Terracotta scalloped tiled pyramid roof
        val roofP = Path().apply {
            moveTo(4f, -264f)
            lineTo(160f, -204f)
            lineTo(-152f, -204f)
            close()
        }
        g.drawPath(roofP, fill(roof))
        g.save()
        g.clipPath(roofP)
        // Tile scallops row by row
        val tilePaint = stroke(roofDark, 1.8f)
        for (row in 1..6) {
            val ry = -260f + row * 9.5f
            val halfW = row * 26f
            val cols = maxOf(2, row * 2 + 1)
            for (k in 0 until cols) {
                val tx0 = 4f - halfW + k * (halfW * 2f / cols)
                val tw = halfW * 2f / cols
                g.drawArc(RectF(tx0, ry - 4f, tx0 + tw, ry + 6f), 0f, 180f, false, tilePaint)
            }
        }
        g.restore()
        g.drawPath(roofP, stroke(INK, 2.6f))

        // Finial ornament on peak
        poly(g, listOf(-8f to -260f, 16f to -260f, 4f to -276f), roof, INK, 2f)
        g.drawCircle(4f, -274f, 3.5f, fill(roofDark))
    }

    // -------------------------------------------------------------------------
    // 6. MOBIL PIKAP ABU-ABU (Image 11)
    // -------------------------------------------------------------------------
    fun drawPikap(g: Canvas) {
        shadow(g, 134f, 8f)
        val body = c("#7d838a")
        val bodyLight = c("#a2a8b0")
        val bodyDark = c("#4a4f54")
        val trim = c("#b0744e")

        // Wooden side skirts & front splitter trim
        poly(g, listOf(-58f to -22f, 26f to -22f, 22f to -30f, -54f to -30f), trim, INK, 2f)
        poly(g, listOf(88f to -22f, 136f to -22f, 130f to -30f, 92f to -30f), trim, INK, 2f)
        // Rear bumper flap
        poly(g, listOf(-140f to -46f, -126f to -46f, -122f to -36f, -140f to -39f), trim, INK, 2f)

        // Rear cargo bed + wooden top rails & rack
        rect(g, -134f, -92f, 152f, 62f, body, INK, 2.6f, 3f)
        rect(g, -134f, -96f, 152f, 6f, trim, INK, 2f, 1f)
        // Wooden headache rack behind cab
        poly(g, listOf(14f to -96f, 20f to -96f, 24f to -156f, 18f to -156f), trim, INK, 2.2f)
        // Bed side creases + lower black panel
        poly(g, listOf(-134f to -64f, 18f to -64f, 18f to -30f, -134f to -30f), c("#1d2024"), null, 0f)
        g.drawLine(-132f, -79f, 16f, -79f, stroke(INK, 2f))
        g.drawLine(-132f, -54f, 16f, -54f, stroke(bodyDark, 2.4f))

        // Cab-over front cabin
        val cab = Path().apply {
            moveTo(22f, -30f)
            lineTo(126f, -30f)
            lineTo(136f, -58f)
            lineTo(126f, -96f)
            cubicTo(116f, -132f, 94f, -148f, 66f, -148f)
            lineTo(26f, -148f)
            close()
        }
        g.drawPath(cab, fill(body))
        g.drawPath(cab, stroke(INK, 2.6f))
        // Highlight along roof edge
        g.drawLine(32f, -142f, 78f, -142f, stroke(bodyLight, 3f))

        // Blue tinted glass windshield + glare stripes
        val win = Path().apply {
            moveTo(38f, -104f)
            lineTo(106f, -104f)
            cubicTo(100f, -124f, 84f, -135f, 66f, -135f)
            lineTo(38f, -135f)
            close()
        }
        g.drawPath(win, shaderPaint(LinearGradient(38f, -135f, 106f, -104f, c("#70c4f0"), c("#c8ecff"), Shader.TileMode.CLAMP)))
        g.save()
        g.clipPath(win)
        g.drawLine(50f, -102f, 72f, -136f, stroke(Color.argb(170, 255, 255, 255), 5f))
        g.drawLine(64f, -102f, 86f, -136f, stroke(Color.argb(130, 255, 255, 255), 2.5f))
        g.restore()
        g.drawPath(win, stroke(INK, 2.2f))

        // Door handle, mirror, headlight
        g.drawLine(36f, -94f, 48f, -94f, stroke(INK, 3f))
        rect(g, 98f, -109f, 12f, 14f, c("#303438"), INK, 1.8f, 4f)
        rect(g, 118f, -72f, 14f, 16f, c("#eef6fc"), INK, 1.8f, 2f)

        // Multi-spoke silver alloy wheels
        for (wx in floatArrayOf(-88f, 58f)) {
            spokedWheel(g, wx, -30f, 30f, c("#e6eaee"), c("#14161a"), 12)
        }
    }

    private fun shaderPaint(shader: Shader) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.shader = shader
    }

    // -------------------------------------------------------------------------
    // 7. MOBIL SPORT PUTIH — GT COUPE (Image 4)
    // -------------------------------------------------------------------------
    fun drawMobilPutih(g: Canvas) {
        shadow(g, 152f, 7f)
        val white = c("#f5f7f9")
        val shade = c("#cfd6dc")

        // Rear spoiler wing
        poly(g, listOf(-142f to -86f, -116f to -86f, -120f to -96f, -148f to -93f), c("#22262b"), INK, 2f)

        // Sleek sculpted coupe body
        val body = Path().apply {
            moveTo(-148f, -34f)
            lineTo(-146f, -58f)
            lineTo(-132f, -78f)
            lineTo(-68f, -92f)
            cubicTo(-26f, -110f, 18f, -110f, 56f, -90f)
            cubicTo(98f, -78f, 134f, -72f, 144f, -56f)
            lineTo(148f, -32f)
            lineTo(-148f, -32f)
            close()
        }
        g.drawPath(body, shaderPaint(LinearGradient(0f, -108f, 0f, -30f, white, shade, Shader.TileMode.CLAMP)))
        g.drawPath(body, stroke(INK, 2.4f))

        // Black side skirt + red racing pinstripe accent
        rect(g, -138f, -38f, 276f, 8f, c("#1b1f24"), null, 0f, 2f)
        g.drawLine(-68f, -33f, 68f, -33f, stroke(c("#cf2a24"), 2.8f))

        // Dark tinted windows & pillars
        val glass = Path().apply {
            moveTo(-58f, -84f)
            cubicTo(-22f, -102f, 16f, -102f, 48f, -84f)
            lineTo(42f, -74f)
            lineTo(-56f, -74f)
            close()
        }
        g.drawPath(glass, shaderPaint(LinearGradient(-50f, -102f, 40f, -74f, c("#2a323a"), c("#7e8a94"), Shader.TileMode.CLAMP)))
        g.drawPath(glass, stroke(INK, 2f))
        g.drawLine(0f, -98f, 6f, -74f, stroke(c("#161a1f"), 4.5f))

        // Door line, side fender vent, mirror, headlights & taillight
        g.drawLine(52f, -72f, 44f, -40f, stroke(shade, 2f))
        poly(g, listOf(62f to -70f, 68f to -70f, 76f to -48f, 71f to -48f), c("#22262b"), INK, 1.4f)
        g.drawOval(RectF(28f, -80f, 42f, -71f), fill(c("#1c2026")))
        // Taillight & headlight
        poly(g, listOf(-142f to -64f, -130f to -66f, -128f to -58f, -140f to -56f), c("#d92b24"), INK, 1.4f)
        poly(g, listOf(114f to -68f, 140f to -58f, 134f to -54f, 110f to -63f), c("#b8e4ff"), INK, 1.4f)

        // 6-spoke gunmetal wheels with orange brake calipers
        for (wx in floatArrayOf(-92f, 92f)) {
            g.drawCircle(wx, -30f, 29f, fill(c("#16191d")))
            g.drawCircle(wx, -30f, 29f, stroke(INK, 2f))
            g.drawCircle(wx, -30f, 22f, fill(c("#60676e")))
            // Orange brake caliper
            g.drawArc(RectF(wx - 16f, -46f, wx + 16f, -14f), 140f, 70f, false, stroke(c("#e07c20"), 5.5f))
            spokedWheel(g, wx, -30f, 21f, c("#484e54"), c("#16191d"), 6)
        }
    }

    // -------------------------------------------------------------------------
    // 8. SUPERCAR BIRU — METALLIC COBALT (Image 10)
    // -------------------------------------------------------------------------
    fun drawMobilBiru(g: Canvas) {
        shadow(g, 154f, 7f)
        val blueTop = c("#4a5ae0")
        val blueMid = c("#252d9c")
        val blueDark = c("#12174f")

        // Black rear GT wing
        poly(g, listOf(-148f to -82f, -116f to -88f, -120f to -78f, -144f to -72f), c("#1a1e24"), INK, 2f)
        g.drawLine(-130f, -80f, -126f, -64f, stroke(c("#16191f"), 5f))

        // Ultra-low sculpted supercar profile
        val body = Path().apply {
            moveTo(-148f, -34f)
            lineTo(-146f, -54f)
            cubicTo(-124f, -72f, -86f, -78f, -46f, -88f)
            cubicTo(-10f, -104f, 36f, -104f, 74f, -82f)
            cubicTo(114f, -70f, 140f, -62f, 148f, -42f)
            lineTo(148f, -30f)
            lineTo(-148f, -30f)
            close()
        }
        g.drawPath(body, shaderPaint(LinearGradient(0f, -102f, 0f, -30f, blueTop, blueDark, Shader.TileMode.CLAMP)))
        g.drawPath(body, stroke(INK, 2.4f))

        // Black carbon canopy + side window
        val canopy = Path().apply {
            moveTo(-42f, -84f)
            cubicTo(-6f, -100f, 36f, -100f, 68f, -80f)
            lineTo(54f, -72f)
            lineTo(-28f, -72f)
            close()
        }
        g.drawPath(canopy, fill(c("#1c2028")))
        g.drawPath(canopy, stroke(INK, 1.8f))

        // Carbon lower skirt + dramatic side air scoop
        rect(g, -138f, -36f, 278f, 6f, c("#14181e"), null, 0f, 2f)
        poly(g, listOf(-28f to -64f, 26f to -66f, 44f to -40f, -10f to -42f), blueDark, blueMid, 1.6f)
        g.drawLine(-58f, -56f, 46f, -52f, stroke(c("#7584ff"), 2f))

        // Sharp LED headlight + glowing orange-red taillight
        poly(g, listOf(116f to -60f, 142f to -51f, 136f to -47f, 112f to -55f), c("#e8f6ff"), c("#80c4ff"), 1.2f)
        poly(g, listOf(-142f to -59f, -124f to -62f, -126f to -56f, -142f to -54f), c("#ff682c"), null, 0f)

        // Black multi-spoke wheels with red brake calipers
        for (wx in floatArrayOf(-92f, 92f)) {
            g.drawCircle(wx, -30f, 29f, fill(c("#12151a")))
            g.drawArc(RectF(wx - 17f, -47f, wx + 17f, -13f), 130f, 80f, false, stroke(c("#e02820"), 5.5f))
            spokedWheel(g, wx, -30f, 22f, c("#2a2f38"), c("#12151a"), 10)
        }
    }

    // -------------------------------------------------------------------------
    // 9. MOTOR MATIC (Image 6)
    // -------------------------------------------------------------------------
    fun drawMotorMatic(g: Canvas) {
        shadow(g, 82f, 7f)
        val white = c("#e8ecef")
        val dark = c("#3b3f44")
        val drl = c("#30b8f0")

        // Wheels (white 5-spoke alloys)
        for (wx in floatArrayOf(-54f, 56f)) {
            spokedWheel(g, wx, -27f, 27f, c("#f4f6f8"), c("#1c2024"), 5)
        }
        // Front brake disc
        g.drawCircle(56f, -27f, 11f, stroke(c("#a0a6ac"), 2.6f))
        // Front suspension fork
        g.drawLine(46f, -66f, 56f, -27f, stroke(c("#2a2e34"), 5f))
        // Front fender
        poly(g, listOf(38f to -56f, 72f to -62f, 82f to -46f, 66f to -48f), dark, INK, 2f)

        // Rear fender & shock spring
        poly(g, listOf(-70f to -66f, -92f to -36f, -86f to -34f, -62f to -58f), dark, INK, 2f)
        // Rear exhaust muffler
        poly(g, listOf(-78f to -38f, -34f to -28f, -28f to -40f, -72f to -50f), c("#22262b"), INK, 2.2f)

        // White rear fairing body + footboard + dark front legshield
        val rear = Path().apply {
            moveTo(-76f, -74f)
            lineTo(-22f, -66f)
            lineTo(0f, -36f)
            lineTo(-32f, -32f)
            lineTo(-76f, -54f)
            close()
        }
        g.drawPath(rear, fill(white))
        g.drawPath(rear, stroke(INK, 2.2f))
        // Dark lower floorboard
        poly(g, listOf(-26f to -32f, 34f to -32f, 32f to -42f, -14f to -42f), dark, INK, 2f)
        // Front white fairing + dark inner panel
        poly(g, listOf(22f to -38f, 38f to -86f, 66f to -70f, 50f to -42f), white, INK, 2.2f)
        poly(g, listOf(18f to -38f, 22f to -82f, 38f to -82f, 30f to -38f), dark, INK, 2f)
        // Sharp blue DRL accent on front fairing
        g.drawLine(46f, -74f, 64f, -64f, stroke(drl, 3.2f))

        // Black seat & rear pillion grab rail
        poly(g, listOf(-64f to -78f, -12f to -74f, -6f to -64f, -56f to -64f), c("#282c32"), INK, 2.2f)
        g.drawLine(-72f, -80f, -46f, -76f, stroke(c("#484c52"), 4.2f))
        // Red taillight
        poly(g, listOf(-78f to -72f, -68f to -74f, -66f to -68f, -76f to -66f), c("#cf2a2a"), INK, 1.5f)

        // Handlebar cowl & mirrors
        poly(g, listOf(18f to -98f, 44f to -108f, 52f to -92f, 26f to -84f), dark, INK, 2.2f)
        poly(g, listOf(30f to -106f, 36f to -118f, 46f to -112f), dark, INK, 1.8f)
    }

    // -------------------------------------------------------------------------
    // 10. MOTOR SPORT FAIRING MERAH / BIRU (Image 12 — clean generic decals!)
    // -------------------------------------------------------------------------
    fun drawMotorSport(g: Canvas, primaryColor: Int) {
        shadow(g, 88f, 7f)
        val gold = c("#e0c028")
        val silver = c("#c8cfd6")
        val greenAccent = c("#56d82e")

        // Wheels (gold alloy rims with red/dark brake discs)
        for (wx in floatArrayOf(-58f, 60f)) {
            spokedWheel(g, wx, -30f, 30f, gold, c("#1c1f24"), 8)
            g.drawCircle(wx, -30f, 13f, stroke(silver, 3f))
            g.drawArc(RectF(wx - 15f, -45f, wx + 15f, -15f), 195f, 45f, false, stroke(c("#d92b24"), 4.5f))
        }

        // Gold inverted front fork
        g.drawLine(40f, -84f, 60f, -30f, stroke(gold, 5.5f))
        // Swingarm & stubby exhaust
        poly(g, listOf(-60f to -30f, -18f to -44f, -20f to -54f, -58f to -38f), silver, INK, 2f)
        poly(g, listOf(-46f to -34f, -14f to -40f, -12f to -50f, -44f to -42f), c("#cfd4d8"), INK, 2f)

        // Sharp full-fairing side body
        val fairing = Path().apply {
            moveTo(-28f, -34f)
            lineTo(36f, -34f)
            lineTo(56f, -68f)
            lineTo(30f, -88f)
            lineTo(-10f, -72f)
            lineTo(-28f, -42f)
            close()
        }
        g.drawPath(fairing, fill(primaryColor))
        g.drawPath(fairing, stroke(INK, 2.2f))

        // Sculpted fuel tank & sharp raised tail
        val tank = Path().apply {
            moveTo(-26f, -74f)
            cubicTo(-8f, -98f, 18f, -100f, 30f, -84f)
            lineTo(2f, -68f)
            close()
        }
        g.drawPath(tank, fill(primaryColor))
        g.drawPath(tank, stroke(INK, 2.2f))
        // Sharp sporty white racing stripe + generic neon green claw slash decals (no brand text!)
        g.drawLine(-8f, -88f, 16f, -78f, stroke(Color.WHITE, 2.8f))
        for (i in 0..2) {
            val sx = 18f + i * 7f
            g.drawLine(sx, -70f + i * 2f, sx - 6f, -48f, stroke(greenAccent, 3.2f))
        }

        // Front nose cowling + clear windscreen + sharp LED headlight
        val nose = Path().apply {
            moveTo(28f, -88f)
            lineTo(68f, -76f)
            lineTo(58f, -66f)
            lineTo(32f, -74f)
            close()
        }
        g.drawPath(nose, fill(primaryColor))
        g.drawPath(nose, stroke(INK, 2f))
        poly(g, listOf(28f to -90f, 44f to -110f, 58f to -86f, 40f to -84f), Color.argb(175, 224, 240, 250), INK, 1.8f)
        poly(g, listOf(56f to -76f, 67f to -72f, 60f to -69f), c("#fff8d0"), null, 0f)
        // Front fender
        poly(g, listOf(42f to -54f, 68f to -60f, 76f to -46f, 60f to -48f), primaryColor, INK, 1.8f)

        // Seat & raised racing tail
        poly(g, listOf(-46f to -76f, -14f to -70f, -18f to -64f, -48f to -68f), c("#22262b"), INK, 2f)
        poly(g, listOf(-86f to -96f, -48f to -80f, -42f to -68f, -78f to -84f), primaryColor, INK, 2.2f)
        // Engine clutch cover detail
        g.drawCircle(-4f, -48f, 10f, fill(c("#c8a868")))
        g.drawCircle(-4f, -48f, 10f, stroke(INK, 1.8f))
    }
}
