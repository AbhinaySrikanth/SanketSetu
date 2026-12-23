package com.abhinay.ISLEnglishGujaratiApp.data

import com.abhinay.ISLEnglishGujaratiApp.R

/** The ten Indian Sign Language number photos. Both builds show these, so the lesson and the camera check agree. */
object IslNumberPictures {
    val source = Source(
        name = "ISL number photos",
        licence = "CC BY 4.0",
        credit = "Sarthak Hambir, Atharva Khandagale, Joel Santosh, Varad Gaikwad, Rutuja Kadam, Ved Mishra, Gagandeep Kaur, Grishma Y. Bobhate, Ghanshyam Tejani and David Bassir.",
        link = "https://data.mendeley.com/datasets/2tj6c7pzfk/1",
        changes = "Made smaller.",
    )

    /** From 0 to 9. */
    val all = listOf(
        R.drawable.isl_zero, R.drawable.isl_one, R.drawable.isl_two, R.drawable.isl_three, R.drawable.isl_four,
        R.drawable.isl_five, R.drawable.isl_six, R.drawable.isl_seven, R.drawable.isl_eight, R.drawable.isl_nine,
    )
}
