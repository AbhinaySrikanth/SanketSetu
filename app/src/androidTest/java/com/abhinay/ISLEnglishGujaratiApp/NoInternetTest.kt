package com.abhinay.ISLEnglishGujaratiApp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.abhinay.ISLEnglishGujaratiApp.ml.Contract
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import org.junit.Assert.assertEquals
import org.junit.Test

/** The app tells people it cannot use the internet, although its hand tracking library asks to. */
class NoInternetTest {
    @Test fun handTrackerRunsWithoutInternetPermission() {
        val context = ApplicationProvider.getApplicationContext<SanketSetuApp>()
        assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(Manifest.permission.INTERNET))
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(Contract.HAND_ASSET).build())
            .build()
        val blank = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        HandLandmarker.createFromOptions(context, options).use {
            assertEquals(0, it.detect(BitmapImageBuilder(blank).build()).landmarks().size)
        }
    }
}
