package com.abhinay.ISLEnglishGujaratiApp

import com.abhinay.ISLEnglishGujaratiApp.data.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Rules for the public build. They fail until tools/fetch_open_clips.py has been run. */
class OpenMediaTest {
    private fun mediaIn(folder: String) = File(folder).walk().filter { it.extension in setOf("mp4", "png", "jpg", "jpeg", "webp") }.toList()

    @Test fun everyClipHasASourceALicenceAndASigner() = SignCatalog.learnable.forEach {
        val clip = SignMedia.of(it.id)!!
        assertTrue(it.id, clip.signer.isNotBlank() && clip.file.isNotBlank())
        assertTrue(it.id, clip.source in SignMedia.sources && clip.source.credit.isNotBlank() && clip.source.link.startsWith("https://"))
        assertEquals(it.id, "CC BY 4.0", clip.source.licence)
    }

    @Test fun everyMediaFileIsListedAndFromAnOpenSet() {
        val files = mediaIn("src/open/res") + mediaIn("src/main/res")
        val stray = files.filterNot { it.name.matches(Regex("(inc|isl)_[a-z0-9_]+\\.(mp4|jpg)")) }
        assertTrue("not from an open set: $stray", stray.isEmpty())
        assertEquals(files.map { it.nameWithoutExtension.substringAfter('_') }.toSet(), OpenClips.all.keys)
    }

    @Test fun noCollegeFileIsInThePublicBuild() {
        val code = File("src/college/java").walk().first { it.name == "SignMedia.kt" }.readText()
        val college = Regex("R\\.(?:raw|drawable)\\.(\\w+)").findAll(code).map { it.groupValues[1] }.toSet()
        assertTrue(college.size > 150)
        val here = (mediaIn("src/open/res") + mediaIn("src/main/res")).map { it.nameWithoutExtension }
        assertEquals(emptyList<String>(), here.filter { it in college })
    }

    @Test fun everyLessonHasItsPlannedNumberOfSigns() {
        val planned = mapOf(
            Category.GREETINGS to 9, Category.NUMBERS to 10, Category.DAYS to 20, Category.PEOPLE to 29, Category.FEELINGS to 14,
            Category.PLACES to 23, Category.WORK to 15, Category.DESCRIBING to 29, Category.ANIMALS to 8, Category.CLOTHES to 10, Category.HOME to 15,
        )
        assertEquals(planned, SignCatalog.learnCategories.associateWith { SignCatalog.inCategory(it).size })
        assertEquals(182, SignCatalog.learnable.size)
    }

    @Test fun readmeGivesTheSameNumbers() {
        val readme = File("../README.md").readText()
        assertTrue("signs", "| Signs in the public build | ${SignCatalog.learnable.size} |" in readme)
        assertTrue("lessons", "| Lessons in the public build | ${SignCatalog.learnCategories.size} |" in readme)
        assertTrue("phrases", "| Phrase cards | ${SignCatalog.all.count { it.category.phrase }} |" in readme)
        assertTrue("not checked", "The Gujarati text and the signs have not been checked by a Gujarati reader or an ISL user." in readme)
    }
}
