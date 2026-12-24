package com.abhinay.ISLEnglishGujaratiApp.ml

import kotlin.math.max

/**
 * Turns 21 hand points into the 42 numbers the digit model reads. The model reads screen positions, so it only
 * knows a hand where the photos it was checked on have it: filling about three quarters of a square picture, near
 * the middle, and always the same hand. Any hand is put there first, so where it is in the camera picture, how
 * near it is and which hand it is do not matter.
 *
 * model/hand_shape.py does the same sums. HandShapeTest checks that the two agree.
 */
object HandShape {
    const val POINTS = 21
    /** Where the hand sits in the model's photos: the middle of the box around it, and that box's longer side. */
    const val CENTRE_X = 0.487f
    const val CENTRE_Y = 0.535f
    const val SIZE = 0.736f

    /** What the hand tracker calls the hand in those photos. The other one is mirrored to match. */
    const val PHOTO_HAND = "Right"

    /**
     * [points] are x0,y0,x1,y1,... of the upright picture. [aspect] is its width divided by its height.
     * [other] says the tracker did not call this [PHOTO_HAND].
     */
    fun of(points: FloatArray, aspect: Float, other: Boolean = false): FloatArray {
        require(points.size == POINTS * 2)
        val x = FloatArray(POINTS) { points[2 * it] * aspect }
        val y = FloatArray(POINTS) { points[2 * it + 1] }
        val left = x.min()
        val right = x.max()
        val top = y.min()
        val bottom = y.max()
        val scale = SIZE / max(1e-6f, max(right - left, bottom - top))
        val across = if (other) -scale else scale
        return FloatArray(POINTS * 2) {
            if (it % 2 == 0) CENTRE_X + (x[it / 2] - (left + right) / 2) * across
            else CENTRE_Y + (y[it / 2] - (top + bottom) / 2) * scale
        }
    }

    /** How much of the picture's shorter side the hand takes up, 0 to 1. */
    fun reach(points: FloatArray, aspect: Float): Float {
        val xs = (0 until POINTS).map { points[2 * it] * aspect }
        val ys = (0 until POINTS).map { points[2 * it + 1] }
        return max(xs.max() - xs.min(), ys.max() - ys.min()) / minOf(aspect, 1f)
    }

    /** Pairs of points that are joined by a line when the hand is drawn. */
    val lines: List<Pair<Int, Int>> = listOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 4, 0 to 5, 5 to 6, 6 to 7, 7 to 8, 5 to 9, 9 to 10, 10 to 11, 11 to 12,
        9 to 13, 13 to 14, 14 to 15, 15 to 16, 13 to 17, 0 to 17, 17 to 18, 18 to 19, 19 to 20,
    )
}
