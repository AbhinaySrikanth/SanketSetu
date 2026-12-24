package com.abhinay.ISLEnglishGujaratiApp

import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.abhinay.ISLEnglishGujaratiApp.data.IslNumberPictures
import com.abhinay.ISLEnglishGujaratiApp.ml.HandSignEngine
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** The whole camera check, on the device: each number picture in the lesson must be read as its number. */
@RunWith(AndroidJUnit4::class)
class NumberPicturesTest {
    @Test fun theCameraCheckReadsTheTenLessonPictures() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val read = IslNumberPictures.all.map { picture ->
            HandSignEngine.create(context).use { engine ->
                val scores = engine.read(BitmapFactory.decodeResource(context.resources, picture)).scores ?: return@use -1
                scores.indices.maxBy { scores[it] }.takeIf { scores[it] >= 0.85f } ?: -1
            }
        }
        assertEquals((0..9).toList(), read)
    }
}
