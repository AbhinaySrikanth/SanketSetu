package com.abhinay.ISLEnglishGujaratiApp.data

/** Where a picture or video comes from, and what may be done with it. Shown on the sign screen and in About. */
data class Source(
    val name: String,
    val licence: String,
    val credit: String,
    val link: String,
    val changes: String = "",
)

/**
 * The picture or video that shows a sign in this build. At least one of [image]/[video] is set. Both are
 * compile-time resource references, so a missing file fails the build instead of showing a blank screen.
 * [file] is the path inside the source, so anyone can find the original.
 */
data class Clip(val image: Int?, val video: Int?, val signer: String, val source: Source, val file: String = "")
