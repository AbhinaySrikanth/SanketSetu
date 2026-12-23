package com.abhinay.ISLEnglishGujaratiApp

import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.data.SignMedia
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CollegeMediaTest {
    @Test fun allSignsAndPhrasesHaveAClip() {
        assertEquals(140, SignCatalog.learnable.size)
        assertEquals(172, SignCatalog.all.count { SignMedia.of(it.id) != null })
    }

    @Test fun gitIgnoresTheCollegeMedia() {
        val ignored = File("../.gitignore").readLines()
        assertTrue("/app/src/college/res/raw/" in ignored && "/app/src/college/res/drawable*/" in ignored)
    }
}
