package com.abhinay.ISLEnglishGujaratiApp.data

/**
 * Public build: only pictures and videos with a licence that lets anyone show them.
 * tools/fetch_open_clips.py downloads them and writes OpenClips.kt.
 */
object SignMedia {
    val include = Source(
        name = "INCLUDE",
        licence = "CC BY 4.0",
        credit = "Advaith Sridhar, Rohith Gandhi Ganesan, Pratyush Kumar and Mitesh Khapra. Signed by deaf students of St. Louis School for the Deaf, Adyar, Chennai.",
        link = "https://zenodo.org/records/4010759",
        changes = "Made smaller, sound removed.",
    )
    val numbers = IslNumberPictures.source
    val sources = listOf(include, numbers)

    fun of(id: String): Clip? = OpenClips.all[id]
}
