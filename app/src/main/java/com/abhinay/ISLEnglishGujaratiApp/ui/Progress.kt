package com.abhinay.ISLEnglishGujaratiApp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abhinay.ISLEnglishGujaratiApp.R
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.LocalHighContrast

/** The curve every move in the app follows: quick to start, slow to settle. */
val Ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/**
 * A progress bar. With a dozen steps or fewer each step is its own piece, so they can be counted; above that it is
 * one bar. It carries no words, so say the numbers beside it.
 */
@Composable
fun ProgressBar(
    done: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier,
    filled: Color = color,
    height: Dp = 8.dp,
    move: AnimationSpec<Float> = tween(450, delayMillis = 200, easing = Ease),
) {
    // Remembered, so coming back to a screen only animates what has changed since.
    var seen by rememberSaveable { mutableFloatStateOf(0f) }
    val shown = remember { Animatable(seen) }
    LaunchedEffect(done) {
        shown.animateTo(done.toFloat(), move)
        seen = done.toFloat()
    }
    // The faint empty part is not enough in high contrast, so there each piece also gets a line round it.
    val edged = LocalHighContrast.current
    Canvas(modifier.fillMaxWidth().height(height)) {
        val pieces = if (total in 1..12) total else 1
        val gap = if (pieces > 1) 3.dp.toPx() else 0f
        val width = (size.width - gap * (pieces - 1)) / pieces
        val round = CornerRadius(size.height / 2)
        repeat(pieces) { i ->
            val at = Offset(i * (width + gap), 0f)
            drawRoundRect(color.copy(alpha = 0.2f), at, Size(width, size.height), round)
            if (edged) drawRoundRect(color, at, Size(width, size.height), round, style = Stroke(1.dp.toPx()))
            val full = if (pieces > 1) shown.value - i else shown.value / total.coerceAtLeast(1)
            // Never narrower than it is tall, so the first step is a dot and not a sliver.
            if (full > 0f) drawRoundRect(filled, at, Size((width * full.coerceAtMost(1f)).coerceAtLeast(size.height), size.height), round)
        }
    }
}

/** The app's mark, a signing hand over a bridge, in one colour. */
@Composable
fun BrandMark(color: Color, modifier: Modifier = Modifier) = Icon(painterResource(R.drawable.ic_mark), contentDescription = null, modifier, color)
