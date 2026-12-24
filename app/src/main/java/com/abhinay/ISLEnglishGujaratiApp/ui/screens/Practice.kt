package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinay.ISLEnglishGujaratiApp.data.*
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.brass

@Composable
fun PracticeScreen(vm: AppViewModel, onReview: () -> Unit, onWeak: () -> Unit, onQuiz: (String) -> Unit, onRecognize: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val learnable = SignCatalog.learnable
    val mastered = learnable.count { Srs.isMastered(s.cards[it.id]) }
    val queue = vm.reviewQueueSize()
    val due = vm.dueCount()
    val weak = vm.weakCount()
    val streak = vm.streak()
    val large = LocalDensity.current.fontScale > 1.6f

    Page("Practice") { pad ->
        val list = rememberLazyListState()
        LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp) + pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("$mastered of ${learnable.size} signs learned", style = MaterialTheme.typography.titleMedium)
                    ProgressBar(mastered, learnable.size, brass(), Modifier.padding(vertical = 4.dp))
                    val soft = MaterialTheme.colorScheme.onSurfaceVariant
                    Text("${vm.answeredToday()} of ${s.goal} answers today", style = MaterialTheme.typography.bodyMedium, color = soft)
                    if (streak > 0) Text(if (streak == 1) "1 day in a row" else "$streak days in a row", style = MaterialTheme.typography.bodyMedium, color = soft)
                }
            }
            item {
                HeroCard(onClick = onReview) {
                    Text("Flashcard review", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (queue == 0) "Nothing to review right now." else "$due due for review, ${queue - due} new",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            if (weak > 0) item {
                Tappable(onClick = onWeak) {
                    CardRow(AppIcons.missed, "Review missed signs", if (weak == 1) "1 sign you got wrong last time" else "$weak signs you got wrong last time")
                }
            }
            item { CameraCheckCard(onRecognize) }
            item { SectionTitle("Quizzes") }
            item {
                Tappable(onClick = { onQuiz("mixed") }, color = MaterialTheme.colorScheme.primaryContainer) {
                    val ink = MaterialTheme.colorScheme.onPrimaryContainer
                    CardRow(AppIcons.shuffle, "Mixed quiz", "10 questions picked from any lesson", accent = ink, quiet = ink)
                }
            }
            items(SignCatalog.learnCategories, key = { it.name }) { c ->
                Tappable(onClick = { onQuiz(c.name) }) {
                    if (large) {
                        LessonTile(c, 36.dp)
                        Text(c.title, style = MaterialTheme.typography.titleMedium)
                    } else LessonHeader(c, c.title, tile = 36.dp)
                }
            }
        }
    }
}

/** A card's icon, name and one line about it, with an arrow. With very large text the icon sits on top, so the words get the width. */
@Composable
private fun CardRow(
    icon: ImageVector,
    title: String,
    line: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    quiet: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val words: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = quiet)
        }
    }
    if (LocalDensity.current.fontScale > 1.6f) {
        Glyph(icon, null, tint = accent)
        words(Modifier)
    } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Glyph(icon, null, tint = accent)
        words(Modifier.weight(1f))
        Glyph(AppIcons.next, null, tint = accent)
    }
}

/** Opens the camera check. Shown on Practice and on the Numbers lesson. */
@Composable
fun CameraCheckCard(onClick: () -> Unit) {
    Tappable(onClick = onClick) {
        CardRow(AppIcons.camera, "Number sign check (experimental)", "Show a number from 0 to 9 to the camera.")
    }
}

@Composable
fun ReviewScreen(vm: AppViewModel, onBack: () -> Unit, onSign: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val r by vm.review.collectAsStateWithLifecycle()
    val state = r
    val actions: (@Composable ColumnScope.() -> Unit)? = when {
        state == null || state.queue.isEmpty() -> null
        state.finished -> { { WideButton("Done", onBack) } }
        !state.revealed -> { { WideButton("Show meaning", vm::revealCard) } }
        else -> { { RateButtons(vm::rateCard) } }
    }
    // On a short screen, such as a phone on its side, pinned buttons would crowd out the card, so they scroll with it.
    val short = LocalConfiguration.current.screenHeightDp < 480
    Page("Flashcard review", onBack, bottom = if (short) null else actions) { pad ->
        when {
            state == null || state.queue.isEmpty() -> {
                val scroll = rememberScrollState()
                StateMessage(
                    "Nothing to review", "You are all caught up. New signs will appear as you learn.",
                    Modifier.padding(pad).fadeUnderTop(scroll).verticalScroll(scroll), AppIcons.check,
                ) {
                    Button(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("Done") }
                }
            }
            state.finished -> Summary("Review complete", "You knew ${state.knew} of ${state.queue.size}.", state.knew, state.queue.size, state.missed, s.showGujarati, onSign, pad, if (short) actions else null)
            else -> {
                val scroll = key(state.index) { rememberScrollState() }
                Column(
                Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Card ${state.index + 1} of ${state.queue.size}", style = MaterialTheme.typography.labelLarge)
                ProgressBar(state.index, state.queue.size, MaterialTheme.colorScheme.primary)
                // Each copy draws from its own [card], so the one sliding out does not turn into the next one.
                AnimatedContent(state, transitionSpec = { nextCard() }, contentKey = { it.index }, label = "card") { card ->
                    val sign = card.current!!
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SignClip(sign, true, Modifier.fillMaxWidth().heightIn(max = 300.dp))
                        Text("What does this sign mean?", style = MaterialTheme.typography.titleMedium)
                        if (card.revealed) Meaning(sign, s.showGujarati)
                    }
                }
                if (short) actions?.invoke(this)
            }
            }
        }
    }
}

@Composable
fun QuizScreen(vm: AppViewModel, onBack: () -> Unit, onSign: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val q by vm.quiz.collectAsStateWithLifecycle()
    val state = q
    val actions: (@Composable ColumnScope.() -> Unit)? = when {
        state == null || state.questions.isEmpty() -> null
        state.finished -> { { WideButton("Done", onBack) } }
        // The bar keeps its place before an answer, so the answers never move when Next appears.
        state.chosen == null -> { { Spacer(Modifier.height(48.dp)) } }
        else -> { { WideButton(if (state.index == state.questions.lastIndex) "See results" else "Next question", vm::nextQuestion) } }
    }
    val short = LocalConfiguration.current.screenHeightDp < 480
    Page("Quiz", onBack, bottom = if (short) null else actions) { pad ->
        when {
            state == null || state.questions.isEmpty() -> {
                val scroll = rememberScrollState()
                StateMessage(
                    "No quiz available", "Pick a quiz from the Practice tab.",
                    Modifier.padding(pad).fadeUnderTop(scroll).verticalScroll(scroll), AppIcons.info,
                )
            }
            state.finished -> Summary("Quiz complete", "Score: ${state.score} of ${state.questions.size}.", state.score, state.questions.size, state.missed, s.showGujarati, onSign, pad, if (short) actions else null)
            else -> {
                val scroll = key(state.index) { rememberScrollState() }
                Column(
                Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Question ${state.index + 1} of ${state.questions.size}", style = MaterialTheme.typography.labelLarge)
                ProgressBar(state.index, state.questions.size, MaterialTheme.colorScheme.primary)
                AnimatedContent(state, transitionSpec = { nextCard() }, contentKey = { it.index }, label = "question") { shown ->
                    val question = shown.current!!
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SignClip(question.sign, true, Modifier.fillMaxWidth().heightIn(max = 260.dp))
                        Text("What does this sign mean?", style = MaterialTheme.typography.titleMedium)
                        question.options.forEach { option ->
                            AnswerOption(option.english, shown.chosen != null, option.id == question.sign.id, option.id == shown.chosen?.id) {
                                // A late tap on the question sliding out must not answer the next one.
                                if (shown.index == vm.quiz.value?.index) vm.answerQuiz(option)
                            }
                        }
                    }
                }
                if (short) actions?.invoke(this)
            }
            }
        }
    }
}

/** The next card or question slides in as the last one leaves. */
private fun nextCard() =
    (slideInHorizontally(tween(300, easing = Ease)) { it / 8 } + fadeIn(tween(300, easing = Ease))) togetherWith
        (slideOutHorizontally(tween(300, easing = Ease)) { -it / 8 } + fadeOut(tween(90)))

/** False for as long as a double tap takes, so its second tap cannot press the button that just took the last one's place. */
@Composable
private fun settled(key: Any = Unit): () -> Boolean {
    val wait = LocalViewConfiguration.current.doubleTapTimeoutMillis
    val since = remember(key) { SystemClock.uptimeMillis() }
    return { SystemClock.uptimeMillis() - since > wait }
}

@Composable
private fun WideButton(text: String, onClick: () -> Unit) {
    val ready = settled(text)
    Button(onClick = { if (ready()) onClick() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(text) }
}

/** Side by side, or one above the other with very large text. */
@Composable
private fun RateButtons(onRate: (Boolean) -> Unit) {
    val ready = settled()
    val missed: @Composable (Modifier) -> Unit = { modifier ->
        OutlinedButton(onClick = { if (ready()) onRate(false) }, modifier = modifier.heightIn(min = 48.dp)) {
            Glyph(AppIcons.close, null)
            Spacer(Modifier.width(8.dp))
            Text("Missed it")
        }
    }
    val got: @Composable (Modifier) -> Unit = { modifier ->
        Button(onClick = { if (ready()) onRate(true) }, modifier = modifier.heightIn(min = 48.dp)) {
            Glyph(AppIcons.check, null)
            Spacer(Modifier.width(8.dp))
            Text("Got it")
        }
    }
    // Half the width each is too narrow for these words above about 1.3.
    if (LocalDensity.current.fontScale > 1.3f) {
        missed(Modifier.fillMaxWidth())
        got(Modifier.fillMaxWidth())
    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        missed(Modifier.weight(1f))
        got(Modifier.weight(1f))
    }
}

/** The meaning fades and rises into place, then is scrolled to if the picture left no room for it. */
@Composable
private fun Meaning(sign: Sign, gujarati: Boolean) {
    val rise = remember { Animatable(0f) }
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, tween(250, easing = Ease))
        view.bringIntoView()
    }
    Box(Modifier.bringIntoViewRequester(view).graphicsLayer { alpha = rise.value; translationY = (1 - rise.value) * 16.dp.toPx() }) {
        SignLabels(sign, gujarati, big = true)
    }
}

/** One answer to a question. Once answered, colour, a tick or cross and words all say which was which. */
@Composable
private fun AnswerOption(text: String, answered: Boolean, right: Boolean, chosen: Boolean, onClick: () -> Unit) {
    val note = when {
        !answered -> null
        right -> "Correct answer"
        chosen -> "Your answer"
        else -> null
    }
    val colors = MaterialTheme.colorScheme
    val (fill, edge, ink) = when {
        note == null -> Triple(colors.surface, colors.outlineVariant, colors.onSurface)
        right -> Triple(colors.tertiaryContainer, colors.tertiary, colors.onTertiaryContainer)
        else -> Triple(colors.errorContainer, colors.error, colors.onErrorContainer)
    }
    val shownFill by animateColorAsState(fill, tween(200), label = "fill")
    val shownEdge by animateColorAsState(edge, tween(200), label = "edge")
    // The other answers are switched off but keep their full colour; the usual greyed out text almost vanished.
    Surface(
        onClick, Modifier.fillMaxWidth().semantics { role = Role.Button }, enabled = !answered || note != null,
        shape = MaterialTheme.shapes.medium, color = shownFill, contentColor = ink, border = BorderStroke(2.dp, shownEdge),
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.titleMedium)
                if (note != null) Text(note, style = MaterialTheme.typography.labelMedium)
            }
            if (note != null) {
                val pop = remember { Animatable(0.4f) }
                LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)) }
                Glyph(if (right) AppIcons.check else AppIcons.close, null, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
            }
        }
    }
}

/** [done] is the Done button when it is not pinned. */
@Composable
private fun Summary(
    title: String,
    line: String,
    knew: Int,
    total: Int,
    missed: List<Sign>,
    gujarati: Boolean,
    onSign: (String) -> Unit,
    pad: PaddingValues,
    done: (@Composable ColumnScope.() -> Unit)?,
) {
    val list = rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp) + pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BrandMark(brass(), Modifier.size(64.dp))
                Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(line, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                ProgressBar(knew, total, brass())
            }
        }
        if (missed.isNotEmpty()) {
            item { SectionTitle("To look at again") }
            items(missed.distinctBy { it.id }, key = { it.id }) { SignRow(it, gujarati, false) { onSign(it.id) } }
        }
        if (done != null) item { Column(content = done) }
    }
}
