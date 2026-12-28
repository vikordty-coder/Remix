package com.example.toon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object ToonMath {
    const val BASE_W = 720f
    const val BASE_H = 1280f
    const val NEAR_CLIP = 0.3f
    const val FOCAL_BASE = 640f / 0.41421356f // tan(22.5°)

    val INK = Color.parseColor("#1a1410")

    fun clamp(v: Float, a: Float, b: Float): Float = v.coerceIn(a, b)
    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    fun ease(t: Float): Float {
        val c = clamp(t, 0f, 1f)
        return c * c * (3f - 2f * c)
    }

    fun rnd(i: Int): Float {
        val x = sin(i * 127.1 + 311.7) * 43758.5453
        return (x - kotlin.math.floor(x)).toFloat()
    }

    fun shade(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = clamp(Color.red(color) * factor, 0f, 255f).toInt()
        val g = clamp(Color.green(color) * factor, 0f, 255f).toInt()
        val b = clamp(Color.blue(color) * factor, 0f, 255f).toInt()
        return Color.argb(a, r, g, b)
    }

    fun colorMix(c1: Int, c2: Int, t: Float): Int {
        val k = clamp(t, 0f, 1f)
        val r = lerp(Color.red(c1).toFloat(), Color.red(c2).toFloat(), k).toInt()
        val g = lerp(Color.green(c1).toFloat(), Color.green(c2).toFloat(), k).toInt()
        val b = lerp(Color.blue(c1).toFloat(), Color.blue(c2).toFloat(), k).toInt()
        return Color.rgb(r, g, b)
    }

    fun withAlpha(color: Int, alpha: Float): Int {
        val a = clamp(alpha * 255f, 0f, 255f).toInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun parseHex(hex: String, fallback: Int = Color.WHITE): Int = try {
        Color.parseColor(hex)
    } catch (_: Exception) {
        fallback
    }

    fun worldScaleFor(aspect: AspectRatio): Float = aspect.worldScale
    fun textScaleFor(aspect: AspectRatio): Float = aspect.textScale

    fun makeFill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    fun makeStroke(color: Int, width: Float, round: Boolean = true): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        this.color = color
        strokeWidth = width
        strokeCap = if (round) Paint.Cap.ROUND else Paint.Cap.BUTT
        strokeJoin = if (round) Paint.Join.ROUND else Paint.Join.MITER
    }

    fun circ(c: Canvas, x: Float, y: Float, r: Float, fill: Int?, stroke: Int? = INK, sw: Float = 2f) {
        if (fill != null) c.drawCircle(x, y, max(0.5f, r), makeFill(fill))
        if (stroke != null && sw > 0f) c.drawCircle(x, y, max(0.5f, r), makeStroke(stroke, sw))
    }

    fun oval(c: Canvas, x: Float, y: Float, rx: Float, ry: Float, fill: Int?, stroke: Int? = INK, sw: Float = 2f, rotDeg: Float = 0f) {
        c.save()
        c.translate(x, y)
        if (rotDeg != 0f) c.rotate(rotDeg)
        val rect = RectF(-rx, -ry, rx, ry)
        if (fill != null) c.drawOval(rect, makeFill(fill))
        if (stroke != null && sw > 0f) c.drawOval(rect, makeStroke(stroke, sw))
        c.restore()
    }

    fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int = INK, sw: Float = 2f) {
        c.drawLine(x1, y1, x2, y2, makeStroke(color, sw))
    }

    fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, fill: Int?, stroke: Int? = null, sw: Float = 2f, rx: Float = 0f) {
        val r = RectF(x, y, x + w, y + h)
        if (rx > 0f) {
            if (fill != null) c.drawRoundRect(r, rx, rx, makeFill(fill))
            if (stroke != null && sw > 0f) c.drawRoundRect(r, rx, rx, makeStroke(stroke, sw))
        } else {
            if (fill != null) c.drawRect(r, makeFill(fill))
            if (stroke != null && sw > 0f) c.drawRect(r, makeStroke(stroke, sw))
        }
    }

    fun polyPath(pts: List<Pair<Float, Float>>, close: Boolean = true): Path {
        val p = Path()
        if (pts.isEmpty()) return p
        p.moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) p.lineTo(pts[i].first, pts[i].second)
        if (close) p.close()
        return p
    }

    fun shape(c: Canvas, pts: List<Pair<Float, Float>>, fill: Int?, stroke: Int? = INK, sw: Float = 2f, close: Boolean = true) {
        if (pts.size < 2) return
        val p = polyPath(pts, close)
        if (fill != null) c.drawPath(p, makeFill(fill))
        if (stroke != null && sw > 0f) c.drawPath(p, makeStroke(stroke, sw))
    }

    fun planks(c: Canvas, x: Float, y: Float, w: Float, h: Float, step: Float = 14f, alpha: Float = 0.25f) {
        val p = makeStroke(withAlpha(Color.BLACK, alpha), 1.4f)
        var yy = y + step
        while (yy < y + h - 2f) {
            c.drawLine(x + 1f, yy, x + w - 1f, yy, p)
            yy += step
        }
    }

    fun rimbunDaun(c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, color: Int, seed: Int = 0) {
        val light = shade(color, 1.24f)
        val dark = shade(color, 0.72f)
        val n = 9
        for (i in 0 until n) {
            val a = i.toFloat() / n * (2f * PI.toFloat()) + seed * 0.7f
            val rr = 0.72f + rnd(seed * 13 + i) * 0.34f
            val px = cx + cos(a) * rx * 0.56f * rr
            val py = cy + sin(a) * ry * 0.52f * rr
            val lr = (rx + ry) * 0.28f * (0.85f + rnd(seed * 7 + i) * 0.3f)
            circ(c, px, py, lr, if (sin(a) > 0.2f) dark else color, INK, 1.8f)
        }
        oval(c, cx, cy, rx * 0.78f, ry * 0.74f, color, null, 0f)
        oval(c, cx - rx * 0.22f, cy - ry * 0.28f, rx * 0.42f, ry * 0.34f, light, null, 0f)
    }

    fun leaf(c: Canvas, x: Float, y: Float, w: Float, h: Float, angleDeg: Float, color: Int) {
        c.save()
        c.translate(x, y)
        c.rotate(angleDeg)
        val p = Path().apply {
            moveTo(0f, 0f)
            quadTo(w * 0.5f, -h, w, 0f)
            quadTo(w * 0.5f, h, 0f, 0f)
            close()
        }
        c.drawPath(p, makeFill(color))
        c.drawPath(p, makeStroke(INK, 1.5f))
        c.drawLine(0f, 0f, w * 0.85f, 0f, makeStroke(shade(color, 0.7f), 1.2f))
        c.restore()
    }

    fun drawVGradient(c: Canvas, x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(x, y, x, y + h, top, bottom, Shader.TileMode.CLAMP)
        }
        c.drawRect(x, y, x + w, y + h, p)
    }
}

data class Vec3(val x: Float, val y: Float, val z: Float)

class ToonCamera(
    var canvasW: Float = 720f,
    var canvasH: Float = 1280f
) {
    var focal: Float = ToonMath.FOCAL_BASE
    private var cx = 0f
    private var cy = 2f
    private var cz = 7f
    private var fx = 0f; private var fy = 0f; private var fz = -1f
    private var rx = 1f; private var ry = 0f; private var rz = 0f
    private var ux = 0f; private var uy = 1f; private var uz = 0f

    var yawRad: Float = 0f
        private set
    var pitchRad: Float = 0f
        private set
    var tx: Float = 0f
        private set
    var ty: Float = 0f
        private set
    var tz: Float = 0f
        private set

    fun configure(w: Float, h: Float, aspect: AspectRatio) {
        canvasW = w
        canvasH = h
        val baseScale = min(w / aspect.width.toFloat(), h / aspect.height.toFloat())
        focal = ToonMath.FOCAL_BASE * aspect.worldScale * (aspect.height / ToonMath.BASE_H) * baseScale *
            (if (aspect == AspectRatio.LANDSCAPE_16_9) 1.45f else 1.0f)
    }

    fun setPose(pose: CamPose) {
        tx = pose.tx; ty = pose.ty; tz = pose.tz
        yawRad = pose.yaw
        pitchRad = pose.pit
        val cp = cos(pose.pit)
        cx = pose.tx + sin(pose.yaw) * cp * pose.r
        cy = pose.ty + sin(pose.pit) * pose.r
        cz = pose.tz + cos(pose.yaw) * cp * pose.r

        var dfx = pose.tx - cx
        var dfy = pose.ty - cy
        var dfz = pose.tz - cz
        val fl = max(0.0001f, sqrt(dfx * dfx + dfy * dfy + dfz * dfz))
        fx = dfx / fl; fy = dfy / fl; fz = dfz / fl

        // right = normalize(cross(f, (0,1,0))) = (-fz, 0, fx)
        val rl = max(0.0001f, hypot(fx, fz))
        rx = -fz / rl; ry = 0f; rz = fx / rl

        // up = cross(r, f)
        ux = ry * fz - rz * fy
        uy = rz * fx - rx * fz
        uz = rx * fy - ry * fx
    }

    fun toCam(wx: Float, wy: Float, wz: Float): Vec3 {
        val dx = wx - cx; val dy = wy - cy; val dz = wz - cz
        return Vec3(
            dx * rx + dy * ry + dz * rz,
            dx * ux + dy * uy + dz * uz,
            dx * fx + dy * fy + dz * fz
        )
    }

    fun screen(v: Vec3): Pair<Float, Float> {
        val inv = focal / max(0.001f, v.z)
        return (canvasW * 0.5f + v.x * inv) to (canvasH * 0.5f - v.y * inv)
    }

    /** Returns (screenX, screenY, camDepth, pixelScale) or null if behind camera. */
    fun project(wx: Float, wy: Float, wz: Float): FloatArray? {
        val v = toCam(wx, wy, wz)
        if (v.z < ToonMath.NEAR_CLIP) return null
        val inv = focal / v.z
        return floatArrayOf(canvasW * 0.5f + v.x * inv, canvasH * 0.5f - v.y * inv, v.z, inv)
    }

    fun clipNear(pts: List<Vec3>): List<Vec3> {
        if (pts.isEmpty()) return emptyList()
        val out = mutableListOf<Vec3>()
        for (i in pts.indices) {
            val a = pts[i]
            val b = pts[(i + 1) % pts.size]
            val aIn = a.z >= ToonMath.NEAR_CLIP
            val bIn = b.z >= ToonMath.NEAR_CLIP
            if (aIn) out.add(a)
            if (aIn != bIn) {
                val t = (ToonMath.NEAR_CLIP - a.z) / (b.z - a.z)
                out.add(Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, ToonMath.NEAR_CLIP))
            }
        }
        return out
    }

    fun drawPoly(c: Canvas, worldPts: List<Vec3>, fill: Int?, stroke: Int? = null, sw: Float = 1.5f) {
        val clipped = clipNear(worldPts.map { toCam(it.x, it.y, it.z) })
        if (clipped.size < 3) return
        val p = Path()
        val s0 = screen(clipped[0])
        p.moveTo(s0.first, s0.second)
        for (i in 1 until clipped.size) {
            val si = screen(clipped[i])
            p.lineTo(si.first, si.second)
        }
        p.close()
        if (fill != null) c.drawPath(p, ToonMath.makeFill(fill))
        if (stroke != null && sw > 0f) c.drawPath(p, ToonMath.makeStroke(stroke, sw))
    }

    fun drawFlat(c: Canvas, x: Float, z: Float, w: Float, d: Float, y: Float, fill: Int?, stroke: Int? = null, sw: Float = 1.2f) {
        val hw = w * 0.5f; val hd = d * 0.5f
        drawPoly(c, listOf(
            Vec3(x - hw, y, z - hd),
            Vec3(x + hw, y, z - hd),
            Vec3(x + hw, y, z + hd),
            Vec3(x - hw, y, z + hd)
        ), fill, stroke, sw)
    }

    fun horizonY(): Float {
        val far = Vec3(0f, -cy, 0f)
        val dotF = fx * 0f + fy * 0f + fz * 1f
        val d = toCam(tx + sin(yawRad + PI.toFloat()) * 80f, 0f, tz + cos(yawRad + PI.toFloat()) * 80f)
        val y = if (d.z > 1f) canvasH * 0.5f - (d.y / d.z) * focal else canvasH * 0.42f + (sin(pitchRad) * focal * 0.8f)
        return ToonMath.clamp(y, canvasH * 0.14f, canvasH * 0.68f) + (dotF * 0f + far.x * 0f)
    }

    fun lerpPose(a: CamPose, b: CamPose, t: Float): CamPose = CamPose(
        tx = ToonMath.lerp(a.tx, b.tx, t),
        ty = ToonMath.lerp(a.ty, b.ty, t),
        tz = ToonMath.lerp(a.tz, b.tz, t),
        r = ToonMath.lerp(a.r, b.r, t),
        yaw = ToonMath.lerp(a.yaw, b.yaw, t),
        pit = ToonMath.lerp(a.pit, b.pit, t)
    )

    fun shotCam(
        shotName: String,
        targetX: Float,
        targetZ: Float,
        moveName: String,
        u: Float,
        intensity: Float = 1f
    ): CamPose {
        val s = ToonCatalog.SHOTS[shotName] ?: ToonCatalog.SHOTS["medium"]!!
        var yaw = atan2(s.side, s.dist)
        var r = hypot(s.side, hypot(s.height - s.targetY, s.dist))
        var pit = atan2(s.height - s.targetY, hypot(s.side, s.dist))
        val uu = (u - 0.5f) * intensity
        when (moveName) {
            "in", "push_in" -> r *= (1.12f - u * 0.24f * intensity)
            "out", "pull_out" -> r *= (0.90f + u * 0.26f * intensity)
            "kiri" -> yaw -= uu * 0.42f
            "kanan" -> yaw += uu * 0.42f
            "orbit" -> yaw += uu * 0.65f
            "tilt" -> pit = ToonMath.clamp(pit + uu * 0.24f, 0.04f, 1.35f)
            "statis" -> Unit
            else -> {
                yaw += sin(u * PI.toFloat()) * 0.06f * intensity
                r *= (1f - 0.03f * sin(u * PI.toFloat()) * intensity)
            }
        }
        return CamPose(
            tx = targetX,
            ty = s.targetY,
            tz = targetZ + s.targetZ,
            r = max(2.8f, r),
            yaw = yaw,
            pit = ToonMath.clamp(pit, 0.05f, 1.42f)
        )
    }
}
