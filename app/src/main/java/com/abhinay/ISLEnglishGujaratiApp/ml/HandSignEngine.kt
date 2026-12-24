package com.abhinay.ISLEnglishGujaratiApp.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.channels.FileChannel

class DigitClassifier(context: Context) : AutoCloseable {
    private val interpreter: Interpreter

    init {
        val buffer = context.assets.openFd(Contract.MODEL_ASSET).use { fd ->
            FileInputStream(fd.fileDescriptor).use { it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength) }
        }
        interpreter = Interpreter(buffer)
        val inShape = interpreter.getInputTensor(0).shape()
        val outShape = interpreter.getOutputTensor(0).shape()
        check(inShape.last() == Contract.INPUTS && outShape.last() == Contract.CLASSES) { "Model does not match the app contract" }
    }

    fun scores(shape: FloatArray): FloatArray {
        require(shape.size == Contract.INPUTS)
        val out = Array(1) { FloatArray(Contract.CLASSES) }
        interpreter.run(arrayOf(shape), out)
        return out[0]
    }

    override fun close() = interpreter.close()
}

/** A hand as the camera sees it: 21 points as x0,y0,x1,y1,... from 0 to 1 in the upright picture, and that picture's width / height. */
class HandPoints(val points: FloatArray, val aspect: Float)

/** Camera frame -> hand points -> hand shape -> model -> Indian number scores. Owns the native models; call [close] when done. */
class HandSignEngine private constructor(private val landmarker: HandLandmarker, private val classifier: DigitClassifier) : AutoCloseable {
    private var closed = false
    private var lastTime = 0L

    /** [hand] and [scores] are null unless exactly one hand is visible. */
    class Frame(val hands: Int, val hand: HandPoints? = null, val scores: FloatArray? = null)

    /** Null once the engine is closed. The picture is turned upright first, because the shape of a hand lying on its side is a different shape. */
    @Synchronized
    fun analyze(image: ImageProxy): Frame? {
        if (closed) return null
        return read(image.toBitmap().turned(image.imageInfo.rotationDegrees))
    }

    /** The same for a picture that is already upright. */
    internal fun read(upright: Bitmap): Frame {
        // Video mode follows the hand from frame to frame and needs times that always go up.
        lastTime = maxOf(lastTime + 1, SystemClock.uptimeMillis())
        val found = landmarker.detectForVideo(BitmapImageBuilder(upright).build(), lastTime)
        val hands = found.landmarks()
        if (hands.size != 1) return Frame(hands.size)
        val points = FloatArray(Contract.INPUTS)
        hands[0].forEachIndexed { i, p -> points[2 * i] = p.x(); points[2 * i + 1] = p.y() }
        val hand = HandPoints(points, upright.width.toFloat() / upright.height)
        val other = found.handedness()[0][0].categoryName() != HandShape.PHOTO_HAND
        val model = classifier.scores(HandShape.of(points, hand.aspect, other))
        return Frame(1, hand, IslNumbers.of(model, points, hand.aspect))
    }

    private fun Bitmap.turned(degrees: Int): Bitmap =
        if (degrees == 0) this else Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees.toFloat()) }, true)

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        runCatching { landmarker.close() } // a hand tracker that has failed throws again when closed
        classifier.close()
    }

    companion object {
        /** Both model files must be bundled; otherwise the feature is reported as unavailable instead of faking a result. */
        fun isAvailable(context: Context): Boolean {
            val names = context.assets.list("").orEmpty()
            return Contract.MODEL_ASSET in names && Contract.HAND_ASSET in names
        }

        fun create(context: Context): HandSignEngine {
            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath(Contract.HAND_ASSET).build())
                .setRunningMode(RunningMode.VIDEO)
                .setNumHands(2)
                // MediaPipe's own default. Higher misses the hooked finger of 7 about half the time.
                .setMinHandDetectionConfidence(0.5f)
                .build()
            return HandSignEngine(HandLandmarker.createFromOptions(context, options), DigitClassifier(context))
        }
    }
}

/** What the camera screen draws for one frame. */
class LiveFrame(val result: Recognition, val hand: HandPoints? = null, val agreeing: Int = 0)

/** Runs on the analysis executor, keeps only the latest frame, and always closes the frame. */
class HandSignAnalyzer(
    private val engine: HandSignEngine,
    private val policy: RecognitionPolicy,
    private val onFrame: (LiveFrame) -> Unit,
    private val onFailure: (Throwable) -> Unit,
) : ImageAnalysis.Analyzer {
    override fun analyze(image: ImageProxy) {
        try {
            val f = engine.analyze(image) ?: return
            val reach = f.hand?.let { HandShape.reach(it.points, it.aspect) } ?: 0f
            val result = synchronized(policy) { policy.onFrame(f.hands, f.scores, reach) }
            onFrame(LiveFrame(result, f.hand, policy.agreeing))
        } catch (t: Throwable) {
            onFailure(t)
        } finally {
            image.close()
        }
    }
}
