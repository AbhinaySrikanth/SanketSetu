package com.abhinay.ISLEnglishGujaratiApp

import com.abhinay.ISLEnglishGujaratiApp.ml.Contract
import com.abhinay.ISLEnglishGujaratiApp.ml.IslNumbers
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

/**
 * isl_hands.tsv: number, picture width / height, the 21 hand points, the model's 10 scores. The points come from the
 * ISL number photos (Sarthak Hambir and others, CC BY 4.0, https://data.mendeley.com/datasets/2tj6c7pzfk/1).
 */
class IslNumbersTest {
    private class Hand(val number: Int, val aspect: Float, val points: FloatArray, val scores: FloatArray)

    private val hands = javaClass.getResourceAsStream("/isl_hands.tsv")!!.bufferedReader().readLines().map { line ->
        val cell = line.split('\t')
        fun floats(text: String) = text.split(' ').map { it.toFloat() }.toFloatArray()
        Hand(cell[0].toInt(), cell[1].toFloat(), floats(cell[2]), floats(cell[3]))
    }

    private fun only(answer: Int) = FloatArray(Contract.CLASSES).also { it[answer] = 1f }

    @Test fun indianNumberHandsAreReadAsTheirNumber() {
        assertEquals((0..9).toSet(), hands.map { it.number }.toSet())
        hands.forEach {
            val out = IslNumbers.of(it.scores, it.points, it.aspect)
            val best = out.indices.maxBy { i -> out[i] }
            assertTrue("${it.number} read as $best (${out[best]})", best == it.number && out[best] >= 0.85f)
        }
    }

    @Test fun aNoughtTippedEitherWayIsNotNine() = hands.filter { it.number == 0 }.forEach {
        for (degrees in -60..60 step 15) {
            assertEquals("0 turned $degrees", 0f, IslNumbers.of(it.scores, turned(it, degrees), it.aspect)[9], 0f)
        }
    }

    @Test fun aThumbPointingUpIsNotNine() = hands.filter { it.number == 9 }.forEach {
        val upsideDown = FloatArray(it.points.size) { i -> if (i % 2 == 0) it.points[i] else 1f - it.points[i] }
        assertEquals(0f, IslNumbers.of(it.scores, upsideDown, it.aspect)[9], 0f)
    }

    private fun turned(hand: Hand, degrees: Int): FloatArray {
        val angle = Math.toRadians(degrees.toDouble())
        val c = cos(angle).toFloat()
        val s = sin(angle).toFloat()
        return FloatArray(hand.points.size) {
            val x = hand.points[it - it % 2] * hand.aspect
            val y = hand.points[it - it % 2 + 1]
            if (it % 2 == 0) (x * c - y * s) / hand.aspect else x * s + y * c
        }
    }

    @Test fun americanAnswersAreRenamedOrDropped() {
        val five = hands.first { it.number == 5 } // no finger rule applies to an open hand
        fun said(model: Int) = IslNumbers.of(only(model), five.points, five.aspect)
        assertArrayEquals(only(3), said(6), 0f)
        assertArrayEquals(only(8), said(3), 0f)
        for (american in 7..9) assertArrayEquals(FloatArray(Contract.CLASSES), said(american), 0f)
    }
}
