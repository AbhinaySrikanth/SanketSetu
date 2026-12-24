package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.ml.HandShape
import com.abhinay.ISLEnglishGujaratiApp.ui.BrandMark
import com.abhinay.ISLEnglishGujaratiApp.ui.LessonTile
import com.abhinay.ISLEnglishGujaratiApp.ui.ProgressBar
import com.abhinay.ISLEnglishGujaratiApp.ui.Ease
import com.abhinay.ISLEnglishGujaratiApp.ui.Panel
import com.abhinay.ISLEnglishGujaratiApp.ui.fadeUnderTop
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.brass
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.lessonColor

private class Step(val title: String, val body: String, val picture: @Composable () -> Unit)

private val steps = listOf(
    Step("Learn Indian Sign Language", "Signs are grouped into lessons. Watch one, then mark it learned.") { LessonsPicture() },
    Step("Practise a little each day", "The signs you miss come back sooner.") { DayPicture() },
    Step("Check your numbers", "The camera reads the numbers 0 to 9. It is experimental, and it is not a translator.") { HandPicture() },
)

private val picture = Modifier.fillMaxSize().clearAndSetSemantics { }

@Composable
private fun LessonsPicture() = Column(picture, verticalArrangement = Arrangement.SpaceEvenly) {
    listOf(Category.GREETINGS to 9, Category.NUMBERS to 7, Category.DAYS to 5, Category.PEOPLE to 2).forEach { (lesson, done) ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LessonTile(lesson, 36.dp)
            ProgressBar(done, 10, lessonColor(lesson), Modifier.weight(1f))
        }
    }
}

@Composable
private fun DayPicture() = Column(picture, verticalArrangement = Arrangement.Center) {
    ProgressBar(7, 10, brass(), height = 16.dp)
}

@Composable
private fun HandPicture() {
    val line = MaterialTheme.colorScheme.primary
    val joint = MaterialTheme.colorScheme.tertiary
    Canvas(picture) {
        val left = (size.width - size.height * HAND_WIDTH) / 2
        val at = List(HandShape.POINTS) { Offset(left + openHand[2 * it] * size.height * 0.94f, (0.03f + openHand[2 * it + 1] * 0.94f) * size.height) }
        HandShape.lines.forEach { (a, b) -> drawLine(line, at[a], at[b], 3.dp.toPx(), StrokeCap.Round) }
        at.forEach { drawCircle(joint, 5.dp.toPx(), it) }
    }
}

/** The 21 points of an open hand, as the hand tracker found them in a photo. Height is 1. */
private const val HAND_WIDTH = 0.800f
private val openHand = floatArrayOf(
    0.274f, 1.000f, 0.466f, 0.919f, 0.617f, 0.775f, 0.718f, 0.644f, 0.800f, 0.545f, 0.466f, 0.492f,
    0.547f, 0.306f, 0.586f, 0.193f, 0.615f, 0.089f, 0.346f, 0.457f, 0.352f, 0.241f, 0.356f, 0.110f,
    0.353f, 0.000f, 0.235f, 0.481f, 0.208f, 0.284f, 0.201f, 0.170f, 0.195f, 0.067f, 0.133f, 0.547f,
    0.068f, 0.418f, 0.027f, 0.335f, 0.000f, 0.255f,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(onDone: (showGujarati: Boolean) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var gujarati by rememberSaveable { mutableStateOf(true) }
    val last = step == steps.lastIndex
    // About a third of the screen, within what the drawings can use.
    val art = (LocalConfiguration.current.screenHeightDp * 0.35f).coerceIn(220f, 320f).dp
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BrandMark(MaterialTheme.colorScheme.primary, Modifier.size(32.dp))
                Text("SanketSetu", style = MaterialTheme.typography.titleMedium)
            }
            AnimatedContent(
                step, Modifier.weight(1f),
                transitionSpec = {
                    val way = if (targetState > initialState) 1 else -1 // Back comes in from the other side
                    (slideInHorizontally(tween(300, easing = Ease)) { way * it / 8 } + fadeIn(tween(300, easing = Ease))) togetherWith
                        (slideOutHorizontally(tween(300, easing = Ease)) { -way * it / 8 } + fadeOut(tween(90)))
                },
                label = "step",
            ) { page ->
                val scroll = rememberScrollState()
                Column(
                    Modifier.fillMaxSize().fadeUnderTop(scroll).verticalScroll(scroll).padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // The last page has the most to read, so its picture is the smallest.
                    Panel(Modifier.height(if (page == steps.lastIndex) 220.dp else art)) { steps[page].picture() }
                    Text(steps[page].title, style = MaterialTheme.typography.headlineMedium)
                    Text(steps[page].body, style = MaterialTheme.typography.bodyLarge)
                    if (page == steps.lastIndex) {
                        Text("Show signs with", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf(true to "English and Gujarati", false to "English only").forEach { (value, label) ->
                                val chosen = gujarati == value
                                Surface(
                                    Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(2.dp, if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Row(
                                        // A page on its way out must not take taps.
                                        Modifier.selectable(chosen, role = Role.RadioButton, onClick = { if (page == step) gujarati = value })
                                            .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(chosen, onClick = null)
                                        Text(label, Modifier.padding(start = 12.dp))
                                    }
                                }
                            }
                        }
                        Text("You can change this later in Settings.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${step + 1} of ${steps.size}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.CenterVertically))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (step > 0) TextButton(onClick = { step-- }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
                    Button(onClick = { if (last) onDone(gujarati) else step++ }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(if (last) "Get started" else "Next")
                    }
                }
            }
        }
    }
}
