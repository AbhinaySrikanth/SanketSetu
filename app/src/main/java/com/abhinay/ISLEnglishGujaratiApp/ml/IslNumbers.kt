package com.abhinay.ISLEnglishGujaratiApp.ml

import kotlin.math.hypot

/**
 * The camera model learned American number signs. This turns what it says into Indian Sign Language numbers.
 *
 * 0, 1, 2, 4 and 5 look the same in both. Indian 3 is the hand the model calls 6, and Indian 8 is the hand it calls
 * 3. Indian 6, 7 and 9 are hands it never learned, so they are told apart by where the fingers are.
 * Everything else the model says is an American sign, and counts for nothing.
 */
object IslNumbers {
    /** [scores] from the model, [points] and [aspect] as in [HandShape.of]. Returns one score for each number. */
    fun of(scores: FloatArray, points: FloatArray, aspect: Float): FloatArray {
        val out = FloatArray(Contract.CLASSES)
        val byShape = shape(points, aspect)
        if (byShape != null) out[byShape] = 1f
        else {
            for (same in intArrayOf(0, 1, 2, 4, 5)) out[same] = scores[same]
            out[3] = scores[6]
            out[8] = scores[3]
        }
        return out
    }

    /** 6, 7 or 9 if the fingers say so, otherwise null. */
    private fun shape(points: FloatArray, aspect: Float): Int? {
        fun gap(a: Int, b: Int) = hypot((points[2 * a] - points[2 * b]) * aspect, points[2 * a + 1] - points[2 * b + 1])
        /** How much further from the wrist a finger's tip is than its middle joint: above 1 it sticks out. */
        fun reach(base: Int) = gap(0, base + 3) / gap(0, base + 1)
        /** 1 for a straight finger, lower the more it bends. */
        fun straight(base: Int) = gap(base, base + 3) / (gap(base, base + 1) + gap(base + 1, base + 2) + gap(base + 2, base + 3))

        val index = reach(5)
        val middle = reach(9)
        val ring = reach(13)
        val little = reach(17)
        val palm = gap(0, 9)
        val thumbDown = (points[2 * 4 + 1] - points[2 * 2 + 1]) / palm
        return when {
            // Little finger up, the others closed.
            little > 1.15f && index < 1f && middle < 1f && ring < 1f -> 6
            // Index finger hooked, the others closed.
            index > 1f && straight(5) < 0.95f && middle < 0.82f && ring < 0.82f && little < 0.82f -> 7
            // Thumb pointing down and away from the index finger, all the fingers closed. A 0 tipped over has them touching.
            thumbDown > 0.15f && gap(4, 8) > 0.5f * palm && index < 1f && middle < 1f && ring < 1f && little < 1f -> 9
            else -> null
        }
    }
}
