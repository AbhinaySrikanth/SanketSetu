package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.ml.EngineStatus
import com.abhinay.ISLEnglishGujaratiApp.ml.HandPoints
import com.abhinay.ISLEnglishGujaratiApp.ml.HandShape
import com.abhinay.ISLEnglishGujaratiApp.ml.Recognition
import com.abhinay.ISLEnglishGujaratiApp.ml.RecognizeViewModel
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.HeroGold
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.brass
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecognizeScreen(app: AppViewModel, onBack: () -> Unit, onSign: (String) -> Unit, onNumbers: () -> Unit) {
    val vm: RecognizeViewModel = viewModel()
    val context = LocalContext.current
    val status by vm.status.collectAsStateWithLifecycle()
    var started by rememberSaveable { mutableStateOf(false) }
    var practice by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.onSolved = { app.recordDigit(it) } }
    DisposableEffect(Unit) { onDispose { vm.onSolved = null } }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var denied by rememberSaveable { mutableStateOf(false) }
    // The permission can change in App settings while this screen waits behind it.
    LifecycleResumeEffect(Unit) {
        granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        onPauseOrDispose {}
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> granted = ok; denied = !ok }

    Page("Number sign check", onBack) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            when {
                status == EngineStatus.Unavailable ->
                    Info(AppIcons.info, "Not available in this build", "This version of the app has no recognition model, so the camera check is off. You can still learn the number signs.", onNumbers)
                status == EngineStatus.Failed ->
                    Info(AppIcons.info, "Recognition stopped", "The recognition model could not run on this device.", onNumbers) { Button(onClick = vm::retry) { Text("Try again") } }
                !started || (!granted && !denied) ->
                    Intro(
                        onStart = { p -> practice = p; if (p) vm.startGame() else vm.stopGame(); started = true; if (!granted) launcher.launch(Manifest.permission.CAMERA) },
                        onBrowse = onNumbers,
                    )
                !granted ->
                    Info(AppIcons.camera, "Camera permission is off", "The number sign check needs the camera. Images stay on your device. You can allow the camera or learn the number signs without it.", onNumbers) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text("Allow camera") }
                            OutlinedButton(onClick = {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
                            }) { Text("App settings") }
                        }
                    }
                else -> LiveCheck(vm, onSign, onNumbers, onEndPractice = { vm.stopGame(); practice = false; started = false })
            }
        }
    }
}

@Composable
private fun Info(icon: ImageVector, title: String, body: String, onBrowse: () -> Unit, extra: (@Composable () -> Unit)? = null) {
    val scroll = rememberScrollState()
    StateMessage(title, body, Modifier.fillMaxSize().fadeUnderTop(scroll).verticalScroll(scroll), icon) {
        extra?.invoke()
        OutlinedButton(onClick = onBrowse) { Text("Browse number signs", textAlign = TextAlign.Center) }
    }
}

@Composable
private fun Intro(onStart: (practice: Boolean) -> Unit, onBrowse: () -> Unit) {
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Check a number sign", style = MaterialTheme.typography.titleLarge)
        Text("Sign a number from 0 to 9 with one hand, shown as in the Numbers lesson: 0 and 7 from the side, the others palm to the camera. Either hand works.")
        SectionTitle("What to know")
        Panel {
            Text("Only the digits 0 to 9 are supported. It does not read words.")
            Text("Use good light and keep your whole hand in view.")
            Text("This is experimental and can be wrong.")
            Text("Pictures from the camera stay on your phone and are never saved.")
        }
        Button(onClick = { onStart(false) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Glyph(AppIcons.camera, null)
            Spacer(Modifier.width(8.dp))
            Text("Start camera")
        }
        OutlinedButton(onClick = { onStart(true) }, modifier = Modifier.fillMaxWidth()) { Text("Practice: sign the number shown") }
        OutlinedButton(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text("Browse number signs instead") }
    }
}

/** The camera picture with the hand's points drawn on top, and a button to change camera. */
@Composable
private fun HandCamera(hand: HandPoints?, analyzer: () -> ImageAnalysis.Analyzer?, modifier: Modifier = Modifier, onError: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var front by rememberSaveable { mutableStateOf(true) }
    var canSwitch by remember { mutableStateOf(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // Drawn with the rest of the page, so the picture moves with it in a transition.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val bound = remember { AtomicReference<ImageAnalysis?>() }
    DisposableEffect(Unit) {
        // Turning the phone from one side straight to the other keeps this screen, so the camera has to be told.
        val displays = context.getSystemService(DisplayManager::class.java)
        val turned = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(id: Int) = Unit
            override fun onDisplayRemoved(id: Int) = Unit
            override fun onDisplayChanged(id: Int) { previewView.display?.let { bound.get()?.targetRotation = it.rotation } }
        }
        displays.registerDisplayListener(turned, null)
        onDispose { displays.unregisterDisplayListener(turned); executor.shutdown() }
    }

    DisposableEffect(owner, front) {
        val reader = analyzer()
        val future = ProcessCameraProvider.getInstance(context)
        var left = false
        future.addListener({
            if (left) return@addListener
            try {
                val provider = future.get()
                // The same shape for both, so the points land on the hand.
                val shape = ResolutionSelector.Builder().setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY).build()
                val preview = Preview.Builder().setResolutionSelector(shape).build().also { it.surfaceProvider = previewView.surfaceProvider }
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(shape)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                if (reader != null) analysis.setAnalyzer(executor, reader)
                bound.set(analysis)
                val hasFront = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                val hasBack = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                canSwitch = hasFront && hasBack
                if (front && !hasFront) front = false
                provider.unbindAll()
                provider.bindToLifecycle(owner, if (front) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            } catch (e: Exception) {
                onError()
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            left = true
            if (future.isDone) runCatching { future.get().unbindAll() }
        }
    }

    Box(modifier.clipToBounds()) {
        AndroidView({ previewView }, Modifier.fillMaxSize())
        hand?.let { HandNet(it, mirrored = front, Modifier.fillMaxSize()) }
        if (canSwitch) FilledTonalIconButton(onClick = { front = !front }, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(48.dp)) {
            Glyph(AppIcons.flipCamera, if (front) "Use back camera" else "Use front camera")
        }
    }
}

/** The 21 points and their lines, placed the way PreviewView's FILL_CENTER places the picture. */
@Composable
private fun HandNet(hand: HandPoints, mirrored: Boolean, modifier: Modifier) {
    // The app's teal and gold, each with a dark edge so they show over a light picture as well as a dark one.
    val teal = Color(0xFF6FD8C9)
    val edge = Color.Black.copy(alpha = 0.6f)
    Canvas(modifier) {
        val w = maxOf(size.width, size.height * hand.aspect)
        val h = w / hand.aspect
        val at = List(HandShape.POINTS) {
            val x = hand.points[2 * it]
            Offset((size.width - w) / 2 + (if (mirrored) 1 - x else x) * w, (size.height - h) / 2 + hand.points[2 * it + 1] * h)
        }
        HandShape.lines.forEach { (a, b) -> drawLine(edge, at[a], at[b], 5.dp.toPx(), StrokeCap.Round) }
        HandShape.lines.forEach { (a, b) -> drawLine(teal, at[a], at[b], 3.dp.toPx(), StrokeCap.Round) }
        at.forEach {
            drawCircle(edge, 6.dp.toPx(), it)
            drawCircle(HeroGold, 5.dp.toPx(), it)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveCheck(vm: RecognizeViewModel, onSign: (String) -> Unit, onBrowse: () -> Unit, onEndPractice: () -> Unit) {
    val game by vm.game.collectAsStateWithLifecycle()
    val live by vm.live.collectAsStateWithLifecycle()
    var hint by remember { mutableStateOf(false) }
    var correct by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val digit = (live.result as? Recognition.Match)?.digit
    // Buzzes once for a number, not again while the same hand is still up.
    var buzzed by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(live.result) {
        if (digit != null && digit != buzzed) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            buzzed = digit
        }
        if (live.result == Recognition.NoHand) buzzed = -1
    }
    // Only for a point won while this is on screen, not for the score it opened with.
    val startScore = remember { game?.score ?: 0 }
    LaunchedEffect(game?.score) { if ((game?.score ?: 0) > startScore) { correct = true; delay(1500); correct = false } }

    val message = when (val r = live.result) {
        Recognition.Starting -> "Looking for a hand…"
        Recognition.NoHand -> "Show one hand"
        Recognition.MultipleHands -> "Show only one hand"
        Recognition.TooFar -> "Move closer"
        Recognition.NotConfident -> "Hold still"
        is Recognition.Match -> "Looks like ${r.digit}"
    }

    if (cameraError) {
        Info(AppIcons.camera, "Camera unavailable", "The camera could not be started.", onBrowse)
        return
    }
    val g = game
    val panel: @Composable (Modifier) -> Unit = { modifier ->
        val scroll = rememberScrollState()
        Column(modifier.fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (g != null) Text("Show the sign for ${g.target}", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            val line = when {
                g == null -> message
                correct -> "Correct! Next number."
                g.seen != null -> "That looks like ${g.seen}. Keep trying."
                else -> message
            }
            // New words fade in on the same node, so screen readers still hear the change. Never fully clear: that hides it from them.
            val fade = remember(line) { Animatable(0.2f) }
            LaunchedEffect(fade) { fade.animateTo(1f, tween(150, easing = Ease)) }
            Text(
                line,
                style = if (g == null) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge,
                modifier = Modifier.graphicsLayer { alpha = fade.value }.semantics { liveRegion = LiveRegionMode.Polite },
            )
            // Fills a step for each frame that agrees on the same number.
            ProgressBar(if (correct) vm.needed else live.agreeing, vm.needed, brass(), Modifier.width(112.dp), move = tween(120, easing = Ease))
            if (g != null) {
                Text("Score: ${g.score}", style = MaterialTheme.typography.labelLarge)
                if (hint) SignCatalog.all.firstOrNull { it.digit == g.target }?.let { SignClip(it, false, Modifier.fillMaxWidth().height(140.dp)) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { hint = !hint }) { Text(if (hint) "Hide hint" else "Show hint") }
                    OutlinedButton(onClick = vm::skip) { Text("Skip") }
                    Button(onClick = onEndPractice) { Text("Finish") }
                }
            } else if (digit != null) SignCatalog.all.firstOrNull { it.digit == digit }?.let { sign ->
                Button(onClick = { onSign(sign.id) }) { Text("View sign") }
            }
            Text("Experimental. Digits 0 to 9 only.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val half = maxHeight / 2
        // On its side the phone is too short to stack them: the picture keeps its shape, on the left.
        if (maxWidth > maxHeight) Row {
            HandCamera(live.hand, vm::analyzer, Modifier.fillMaxHeight().aspectRatio(4f / 3f, matchHeightConstraintsFirst = true)) { cameraError = true }
            panel(Modifier.weight(1f))
        } else Column {
            HandCamera(live.hand, vm::analyzer, Modifier.fillMaxWidth().weight(1f)) { cameraError = true }
            // Takes only what it needs, and scrolls rather than take more than half the screen from the camera.
            panel(Modifier.fillMaxWidth().heightIn(max = half))
        }
    }
}
