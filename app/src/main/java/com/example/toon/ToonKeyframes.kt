package com.example.toon

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object ToonKeyframes {

    data class CameraSample(val zoom: Float, val panX: Float, val panY: Float)
    data class CharSample(val x: Float, val z: Float, val scale: Float, val expression: String, val action: String = "")
    data class LayerSample(val x: Float, val y: Float, val widthFrac: Float, val rotation: Float)

    fun applyEasing(t: Float, easing: KeyframeEasing): Float {
        val x = t.coerceIn(0f, 1f)
        return when (easing) {
            KeyframeEasing.LINEAR -> x
            KeyframeEasing.EASE_IN_OUT -> if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
            KeyframeEasing.EASE_OUT -> 1f - (1f - x).pow(3)
            KeyframeEasing.EASE_IN -> x * x * x
            KeyframeEasing.BOUNCE -> bounceOut(x)
        }
    }

    private fun bounceOut(x: Float): Float {
        val n1 = 7.5625f
        val d1 = 2.75f
        return when {
            x < 1f / d1 -> n1 * x * x
            x < 2f / d1 -> {
                val t = x - 1.5f / d1
                n1 * t * t + 0.75f
            }
            x < 2.5f / d1 -> {
                val t = x - 2.25f / d1
                n1 * t * t + 0.9375f
            }
            else -> {
                val t = x - 2.625f / d1
                n1 * t * t + 0.984375f
            }
        }
    }

    fun easeSine(t: Float): Float = (0.5f - 0.5f * cos(PI * t.coerceIn(0f, 1f))).toFloat()

    fun sampleCamera(keyframes: List<CameraKeyframe>, u: Float): CameraSample? {
        if (keyframes.isEmpty()) return null
        val sorted = keyframes.sortedBy { it.timeRatio }
        if (sorted.size == 1 || u <= sorted.first().timeRatio) {
            val k = sorted.first()
            return CameraSample(k.zoom, k.panX, k.panY)
        }
        if (u >= sorted.last().timeRatio) {
            val k = sorted.last()
            return CameraSample(k.zoom, k.panX, k.panY)
        }
        val idx = sorted.indexOfLast { it.timeRatio <= u }.coerceIn(0, sorted.lastIndex - 1)
        val a = sorted[idx]
        val b = sorted[idx + 1]
        val span = (b.timeRatio - a.timeRatio).coerceAtLeast(0.0001f)
        val e = applyEasing((u - a.timeRatio) / span, b.easing)
        return CameraSample(
            zoom = ToonMath.lerp(a.zoom, b.zoom, e),
            panX = ToonMath.lerp(a.panX, b.panX, e),
            panY = ToonMath.lerp(a.panY, b.panY, e)
        )
    }

    fun sampleChar(keyframes: List<CharKeyframe>, u: Float): CharSample? {
        if (keyframes.isEmpty()) return null
        val sorted = keyframes.sortedBy { it.timeRatio }
        if (sorted.size == 1 || u <= sorted.first().timeRatio) {
            val k = sorted.first()
            return CharSample(k.x, k.z, k.scale, k.expression, k.action)
        }
        if (u >= sorted.last().timeRatio) {
            val k = sorted.last()
            return CharSample(k.x, k.z, k.scale, k.expression, k.action)
        }
        val idx = sorted.indexOfLast { it.timeRatio <= u }.coerceIn(0, sorted.lastIndex - 1)
        val a = sorted[idx]
        val b = sorted[idx + 1]
        val span = (b.timeRatio - a.timeRatio).coerceAtLeast(0.0001f)
        val local = (u - a.timeRatio) / span
        val e = applyEasing(local, b.easing)
        val activeExpr = if (local >= 0.5f && b.expression.isNotBlank()) b.expression else a.expression
        val activeAct = if (local >= 0.5f && b.action.isNotBlank()) b.action else a.action
        return CharSample(
            x = ToonMath.lerp(a.x, b.x, e),
            z = ToonMath.lerp(a.z, b.z, e),
            scale = ToonMath.lerp(a.scale, b.scale, e),
            expression = activeExpr,
            action = activeAct
        )
    }

    fun sampleLayer(keyframes: List<LayerKeyframe>, u: Float): LayerSample? {
        if (keyframes.isEmpty()) return null
        val sorted = keyframes.sortedBy { it.timeRatio }
        if (sorted.size == 1 || u <= sorted.first().timeRatio) {
            val k = sorted.first()
            return LayerSample(k.x, k.y, k.widthFrac, k.rotation)
        }
        if (u >= sorted.last().timeRatio) {
            val k = sorted.last()
            return LayerSample(k.x, k.y, k.widthFrac, k.rotation)
        }
        val idx = sorted.indexOfLast { it.timeRatio <= u }.coerceIn(0, sorted.lastIndex - 1)
        val a = sorted[idx]
        val b = sorted[idx + 1]
        val span = (b.timeRatio - a.timeRatio).coerceAtLeast(0.0001f)
        val e = applyEasing((u - a.timeRatio) / span, b.easing)
        return LayerSample(
            x = ToonMath.lerp(a.x, b.x, e),
            y = ToonMath.lerp(a.y, b.y, e),
            widthFrac = ToonMath.lerp(a.widthFrac, b.widthFrac, e),
            rotation = ToonMath.lerp(a.rotation, b.rotation, e)
        )
    }

    fun smoothWave(t: Float, freq: Float): Float = sin(t * freq)
}
