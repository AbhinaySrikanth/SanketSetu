package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import java.util.Locale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.data.Sign
import com.abhinay.ISLEnglishGujaratiApp.data.SignMedia
import com.abhinay.ISLEnglishGujaratiApp.data.Srs
import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.heroColors

@Composable
fun CommunicateScreen(vm: AppViewModel, onSituation: (String) -> Unit, onPhrase: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val saved = s.favorites.mapNotNull(SignCatalog::get).filter { it.category.phrase }
    // Two cards side by side get too narrow to read when the text is large.
    val fontScale = LocalDensity.current.fontScale
    val columns = if (fontScale > 1.3f) 1 else 2

    Page("Phrases") { pad ->
        val list = rememberLazyListState()
        LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp) + pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(
                    "Large cards to show or read aloud to someone. They are fixed phrases, not a translator.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item { SectionTitle("My board") }
            if (saved.isEmpty()) {
                item {
                    // Dashed, so it reads as an empty place to fill and not as something to press.
                    val line = MaterialTheme.colorScheme.outlineVariant
                    Column(
                        Modifier.fillMaxWidth().drawBehind {
                            val dashes = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
                            drawRoundRect(line, cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(2.dp.toPx(), pathEffect = dashes))
                        }.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Glyph(AppIcons.heart, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Tap the heart on a phrase in any situation below to pin it here for one-tap access.",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                items(saved.chunked(columns), key = { row -> "b" + row.first().id }) { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { sign ->
                            Tappable(onClick = { onPhrase(sign.id) }, modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Text(sign.english, style = MaterialTheme.typography.titleMedium)
                                if (s.showGujarati) Text(sign.gujarati, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (row.size < columns) Spacer(Modifier.weight(1f))
                    }
                }
            }
            item { SectionTitle("Situations") }
            items(SignCatalog.phraseCategories, key = { it.name }) { c ->
                Tappable(onClick = { onSituation(c.name) }) {
                    LessonHeader(c, c.title, "${SignCatalog.inCategory(c).size} phrases", tile = if (fontScale > 1.6f) 36.dp else 44.dp)
                }
            }
        }
    }
}

@Composable
fun PhraseListScreen(vm: AppViewModel, key: String, onBack: () -> Unit, onPhrase: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val category = runCatching { Category.valueOf(key) }.getOrNull()
    Page(category?.title ?: "Phrases", onBack) { pad ->
        if (category == null) {
            StateMessage("Situation not found", "This list is not available.", Modifier.padding(pad), icon = AppIcons.info)
            return@Page
        }
        val list = rememberLazyListState()
        LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp) + pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SignCatalog.inCategory(category), key = { it.id }) { SignRow(it, s.showGujarati, Srs.isMastered(s.cards[it.id]), favorite = it.id in s.favorites, onFavorite = { vm.toggleFavorite(it.id) }) { onPhrase(it.id) } }
        }
    }
}

/** Large text and video to show to another person. Swipe for the next phrase in the same situation. Keeps the screen awake. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhraseDisplayScreen(vm: AppViewModel, id: String, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val first = SignCatalog.get(id)
    val phrases = remember(id) { first?.let { SignCatalog.inCategory(it.category) }.orEmpty() }
    val pager = rememberPagerState(initialPage = phrases.indexOfFirst { it.id == id }.coerceAtLeast(0)) { phrases.size }
    val sign = phrases.getOrNull(pager.currentPage)
    val view = LocalView.current
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    var voiceNote by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false; speaker.shutdown() }
    }
    LaunchedEffect(sign?.id) { voiceNote = null }

    val large = LocalDensity.current.fontScale > 1.6f
    // With very large text or a short screen, pinned buttons would crowd out the phrase, so there they scroll with it.
    val pinned = !large && LocalConfiguration.current.screenHeightDp >= 480
    val speak: @Composable ColumnScope.() -> Unit = {
        if (sign != null) {
            Text("Speak aloud (spoken language, not a sign)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val buttons: @Composable (Modifier) -> Unit = { modifier ->
                SpeakButton("English", modifier) { voiceNote = if (speaker.speak(sign.english, Locale.ENGLISH)) null else "Could not read this aloud. Check that an English voice is installed in your text-to-speech settings." }
                if (s.showGujarati) SpeakButton("Gujarati", modifier) {
                    voiceNote = if (speaker.speak(sign.gujarati, Locale.forLanguageTag("gu-IN"))) null else "Could not read this aloud. Check that a Gujarati voice is installed in your text-to-speech settings."
                }
            }
            // Half the width each is too narrow for these words above about 1.3.
            if (LocalDensity.current.fontScale > 1.3f) buttons(Modifier.fillMaxWidth())
            else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { buttons(Modifier.weight(1f)) }
            voiceNote?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        }
    }

    Page("Show phrase", onBack, actions = {
        if (sign != null) {
            // Keyed, so the heart only bounces when you save, not when you swipe to a phrase already saved.
            key(sign.id) { FavoriteButton(sign.id in s.favorites, { vm.toggleFavorite(sign.id) }, "Add to board", "Remove from board") }
        }
    }, bottom = if (pinned && sign != null) speak else null) { pad ->
        if (sign == null) {
            StateMessage("Phrase not found", "This phrase is not available.", Modifier.padding(pad), icon = AppIcons.info)
            return@Page
        }
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // The pager runs edge to edge so the next phrase peeks in; everything else keeps the margin.
            val margin = Modifier.padding(horizontal = 16.dp)
            Text("${pager.currentPage + 1} of ${phrases.size}. Swipe sideways for the next phrase.", margin, style = MaterialTheme.typography.labelLarge)
            // Phrases without a clip in this build are shown as one large text card.
            val clips = phrases.any { SignMedia.of(it.id) != null }
            HorizontalPager(pager, Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 32.dp), pageSpacing = 8.dp, key = { phrases[it].id }) { page ->
                val phrase = phrases[page]
                // A screen reader hears only the phrase in the middle, not the edges of its neighbours.
                Box(if (page == pager.currentPage) Modifier else Modifier.clearAndSetSemantics {}) {
                    if (!clips) TextCard(phrase, s.showGujarati)
                    // A video keeps a steady height. The "no clip" message is all words, so it may grow.
                    else SignClip(phrase, true, Modifier.fillMaxWidth().then(if (SignMedia.of(phrase.id) != null) Modifier.height(280.dp) else Modifier.heightIn(min = 280.dp)))
                }
            }
            if (clips) Box(margin) { SignLabels(sign, s.showGujarati, big = true) }
            if (!pinned) Column(margin, verticalArrangement = Arrangement.spacedBy(8.dp), content = speak)
        }
    }
}

@Composable
private fun SpeakButton(language: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick, modifier.heightIn(min = 48.dp)) {
        Glyph(AppIcons.speak, null)
        Spacer(Modifier.width(8.dp))
        Text(language)
    }
}

@Composable
private fun TextCard(phrase: Sign, showGujarati: Boolean) {
    val (fill, ink) = heroColors()
    Surface(shape = MaterialTheme.shapes.extraLarge, color = fill, contentColor = ink, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.heightIn(min = 240.dp).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(phrase.english, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
            if (showGujarati) Text(phrase.gujarati, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        }
    }
}
