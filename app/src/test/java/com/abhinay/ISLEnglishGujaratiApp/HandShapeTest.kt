package com.abhinay.ISLEnglishGujaratiApp

import com.abhinay.ISLEnglishGujaratiApp.ml.Contract
import com.abhinay.ISLEnglishGujaratiApp.ml.HandShape
import com.abhinay.ISLEnglishGujaratiApp.ml.Recognition
import com.abhinay.ISLEnglishGujaratiApp.ml.RecognitionPolicy
import org.junit.Assert.*
import org.junit.Test

class HandShapeTest {
    private class Hand(val name: String, val aspect: Float, val points: FloatArray, val expected: FloatArray)

    private val hands = javaClass.getResource("/hands.tsv")!!.readText().lines().filter { it.isNotBlank() && !it.startsWith("#") }.map { line ->
        val (name, aspect, points, shape) = line.split('\t')
        fun floats(s: String) = s.split(',').map { it.toFloat() }.toFloatArray()
        Hand(name, aspect.toFloat(), floats(points), floats(shape))
    }

    private fun assertSame(what: String, expected: FloatArray, actual: FloatArray, limit: Float) =
        expected.indices.forEach { assertEquals("$what, number $it", expected[it], actual[it], limit) }

    @Test fun kotlinAndPythonMakeTheSameNumbers() {
        assertEquals(10, hands.size)
        hands.forEach { assertSame(it.name, it.expected, HandShape.of(it.points, it.aspect, it.name.endsWith(" other")), 1e-4f) }
    }

    @Test fun movingResizingOrFlippingAHandDoesNotChangeTheNumbers() = hands.forEach { h ->
        val shape = HandShape.of(h.points, h.aspect)
        fun change(f: (Int, Float) -> Float) = HandShape.of(FloatArray(h.points.size) { f(it, h.points[it]) }, h.aspect)
        assertSame("${h.name} moved", shape, change { i, v -> v + if (i % 2 == 0) 0.2f else -0.1f }, 1e-3f)
        assertSame("${h.name} smaller", shape, change { _, v -> v * 0.4f }, 1e-3f)
        val mirrored = FloatArray(h.points.size) { if (it % 2 == 0) 1 - h.points[it] else h.points[it] }
        assertSame("${h.name} other hand", shape, HandShape.of(mirrored, h.aspect, other = true), 1e-3f)
    }

    @Test fun theHandIsPutWhereTheModelExpectsIt() = hands.forEach { h ->
        val shape = HandShape.of(h.points, h.aspect)
        val x = shape.filterIndexed { i, _ -> i % 2 == 0 }
        val y = shape.filterIndexed { i, _ -> i % 2 == 1 }
        assertEquals(h.name, HandShape.CENTRE_X, (x.min() + x.max()) / 2, 1e-4f)
        assertEquals(h.name, HandShape.CENTRE_Y, (y.min() + y.max()) / 2, 1e-4f)
        assertEquals(h.name, HandShape.SIZE, maxOf(x.max() - x.min(), y.max() - y.min()), 1e-4f)
    }

    @Test fun pictureShapeDoesNotStretchTheHand() = hands.forEach { h ->
        val wide = FloatArray(h.points.size) { if (it % 2 == 0) h.points[it] / 2 else h.points[it] }
        assertSame(h.name, HandShape.of(h.points, h.aspect), HandShape.of(wide, h.aspect * 2), 1e-3f)
    }

    @Test fun aSmallHandIsAskedToMoveCloser() {
        val h = hands.first()
        val far = FloatArray(h.points.size) { h.points[it] * 0.1f }
        assertTrue(HandShape.reach(h.points, h.aspect) >= RecognitionPolicy.MIN_REACH)
        assertEquals(Recognition.TooFar, RecognitionPolicy().onFrame(1, null, HandShape.reach(far, h.aspect)))
    }
}

class AgreeingBarTest {
    @Test fun agreeingFramesFillTheBarStepByStep() {
        val policy = RecognitionPolicy()
        val five = FloatArray(Contract.CLASSES) { if (it == 5) 0.95f else 0.005f }
        assertEquals(listOf(1, 2, 3, 4, 4), List(5) { policy.onFrame(1, five); policy.agreeing })
    }
}
