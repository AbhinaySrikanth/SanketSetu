package com.abhinay.ISLEnglishGujaratiApp.ml

/**
 * What the digit model reads and answers (see MODEL_CARD.md): 42 numbers from [HandShape] in, 10 scores out,
 * one for each digit. It has no answer for "not a digit". It learned American signs, so [IslNumbers] translates.
 */
object Contract {
    const val MODEL_ASSET = "digit_landmarks_v1.tflite"
    const val HAND_ASSET = "hand_landmarker.task"
    const val INPUTS = HandShape.POINTS * 2
    const val CLASSES = 10
}
