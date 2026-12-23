package com.abhinay.ISLEnglishGujaratiApp.ml

/** What the camera screen can say about the current frame. Each state has its own wording in the UI. */
sealed interface Recognition {
    data object Starting : Recognition
    data object NoHand : Recognition
    data object MultipleHands : Recognition
    data object TooFar : Recognition
    data object NotConfident : Recognition
    data class Match(val digit: Int) : Recognition
}

/**
 * Turns per-frame model output into a stable result: a frame only counts when the top score
 * reaches [threshold], and a digit is shown only when it wins [needed] of the last [window] frames.
 * The score is the model's softmax output, which is not calibrated, so it is never shown as a percentage.
 */
class RecognitionPolicy(private val threshold: Float = 0.85f, private val window: Int = 6, val needed: Int = 4) {
    private val recent = ArrayDeque<Int?>()

    /** How many of the recent frames agree on the same digit, up to [needed]. Fills the four-step bar on the screen. */
    var agreeing = 0
        private set

    fun reset() { recent.clear(); agreeing = 0 }

    /** [reach] is the hand's size in the picture, see [HandShape.reach]. */
    fun onFrame(hands: Int, scores: FloatArray?, reach: Float = 1f): Recognition {
        if (hands == 0) { reset(); return Recognition.NoHand }
        if (hands > 1) { reset(); return Recognition.MultipleHands }
        if (reach < MIN_REACH) { reset(); return Recognition.TooFar }
        val best = scores?.indices?.maxByOrNull { scores[it] }
        recent.addLast(if (best != null && scores[best] >= threshold) best else null)
        if (recent.size > window) recent.removeFirst()
        val winner = recent.filterNotNull().groupingBy { it }.eachCount().maxByOrNull { it.value }
        agreeing = winner?.value?.coerceAtMost(needed) ?: 0
        return if (winner != null && winner.value >= needed) Recognition.Match(winner.key) else Recognition.NotConfident
    }

    companion object {
        /** Below this the finger points are too close together to trust. */
        const val MIN_REACH = 0.25f
    }
}
