package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.data.SignMedia
import com.abhinay.ISLEnglishGujaratiApp.data.Srs
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.lessonColor

@Composable
fun LearnScreen(vm: AppViewModel, onCategory: (String) -> Unit, onSign: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val results = SignCatalog.search(query)
    val list = rememberLazyListState()

    Page("Learn") { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it; list.requestScrollToItem(0) }, singleLine = true,
                placeholder = { Text("Search signs in English or Gujarati") },
                leadingIcon = { Glyph(AppIcons.search, "Search signs") },
                trailingIcon = if (query.isEmpty()) null else {
                    { IconButton(onClick = { query = ""; list.requestScrollToItem(0) }) { Glyph(AppIcons.close, "Clear search") } }
                },
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (query.isBlank()) {
                    items(SignCatalog.learnCategories, key = { it.name }) { c ->
                        val signs = SignCatalog.inCategory(c)
                        val done = signs.count { Srs.isMastered(s.cards[it.id]) }
                        LessonProgressCard(c, done, signs.size) { onCategory(c.name) }
                    }
                } else if (results.isEmpty()) {
                    item { StateMessage("No signs found", "Nothing matches \"${query.trim()}\". Try another word or check the spelling.", icon = AppIcons.search) }
                } else {
                    items(results, key = { it.id }) {
                        Box(Modifier.animateItem()) { SignRow(it, s.showGujarati, Srs.isMastered(s.cards[it.id])) { onSign(it.id) } }
                    }
                }
            }
        }
    }
}

/** A lesson on Home and Learn: what it is and how far you are. */
@Composable
internal fun LessonProgressCard(category: Category, done: Int, total: Int, label: String? = null, onClick: () -> Unit) {
    val count = "$done of $total learned"
    Tappable(onClick) {
        // With very large text the words get the whole width, under the tile.
        if (LocalDensity.current.fontScale > 1.6f) {
            LessonTile(category)
            if (label != null) Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(category.title, style = MaterialTheme.typography.titleMedium)
            Text(count, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else LessonHeader(category, category.title, count, label)
        ProgressBar(done, total, lessonColor(category))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryScreen(vm: AppViewModel, key: String, onBack: () -> Unit, onSign: (String) -> Unit, onRecognize: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val category = runCatching { Category.valueOf(key) }.getOrNull()
    Page(category?.title ?: "Lesson", onBack) { pad ->
        if (category == null) {
            StateMessage("Lesson not found", "This lesson is not available.", Modifier.padding(pad), AppIcons.info)
            return@Page
        }
        val signs = SignCatalog.inCategory(category)
        val list = rememberLazyListState()
        LazyColumn(Modifier.fillMaxSize().fadeUnderTop(list), state = list, contentPadding = PaddingValues(16.dp) + pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                val done = signs.count { Srs.isMastered(s.cards[it.id]) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LessonTile(category)
                        Text("$done of ${signs.size} learned", Modifier.align(Alignment.CenterVertically), style = MaterialTheme.typography.titleMedium)
                    }
                    ProgressBar(done, signs.size, lessonColor(category))
                }
            }
            if (category == Category.NUMBERS) item { CameraCheckCard(onRecognize) }
            items(signs, key = { it.id }) { SignRow(it, s.showGujarati, Srs.isMastered(s.cards[it.id])) { onSign(it.id) } }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SignDetailScreen(vm: AppViewModel, id: String, onBack: () -> Unit, onSign: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val sign = SignCatalog.get(id)
    val clip = sign?.let { SignMedia.of(it.id) }
    val mastered = sign != null && Srs.isMastered(s.cards[sign.id])
    // Starts as the screen opens, so the panel only grows in when the sign becomes learned here.
    val learned = remember(id) { MutableTransitionState(mastered) }
    learned.targetState = mastered
    // A tap while this screen is still coming in was meant for the one it is replacing.
    val owner = LocalLifecycleOwner.current
    val mark = { if (owner.lifecycle.currentState == Lifecycle.State.RESUMED) vm.markLearned(id) }
    // On a short screen the button scrolls with the page, to leave room for the sign.
    val height = LocalConfiguration.current.screenHeightDp
    val short = height < 480
    val pinned: @Composable ColumnScope.() -> Unit = {
        if (!mastered) Button(onClick = mark, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Mark as learned") }
        AnimatedVisibility(learned, enter = fadeIn(tween(300, easing = Ease)) + scaleIn(tween(300, easing = Ease), initialScale = 0.85f)) {
            val tick = Modifier.animateEnterExit(scaleIn(spring(dampingRatio = 0.4f), initialScale = 0.4f), ExitTransition.None)
            Surface(Modifier.fillMaxWidth(), shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Row(
                    Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
                ) {
                    LearnedMark(tick.clearAndSetSemantics {}) // the word beside it already says so
                    Text("Learned", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    Page(
        sign?.category?.title ?: "Sign", onBack,
        actions = { if (sign != null) FavoriteButton(sign.id in s.favorites, { vm.toggleFavorite(sign.id) }, "Save sign", "Remove from saved") },
        // A card without a clip would later ask the meaning of nothing, so it cannot be marked.
        bottom = if (short || sign == null || (!mastered && clip == null)) null else pinned,
    ) { pad ->
        if (sign == null) {
            StateMessage("Sign not found", "This sign is not available.", Modifier.padding(pad), AppIcons.info)
            return@Page
        }
        val both = clip?.image != null && clip.video != null
        var video by rememberSaveable(sign.id) { mutableStateOf(clip?.video != null) }
        var slow by rememberSaveable(sign.id) { mutableStateOf(false) }
        val related = SignCatalog.inCategory(sign.category).filter { it.id != sign.id }.take(4)
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // The height limit is for the media only: the "no clip" message has to grow with the text.
            SignClip(sign, video, Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = if (clip != null) (height - 160).coerceIn(180, 300).dp else Dp.Unspecified), speed = if (slow) 0.5f else 1f)
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (both || video) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (both) {
                            SignChip("Picture", !video) { video = false }
                            SignChip("Video", video) { video = true }
                        }
                        if (video) {
                            SignChip("Normal speed", !slow) { slow = false }
                            SignChip("Half speed", slow) { slow = true }
                        }
                    }
                }
                SignLabels(sign, s.showGujarati, big = true)
                if (clip != null) Text(
                    "Signer: ${clip.signer}. ${clip.source.name}, ${clip.source.licence}.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (short && (mastered || clip != null)) pinned()
                if (related.isNotEmpty()) {
                    SectionTitle("More in ${sign.category.title}")
                    related.forEach { SignRow(it, s.showGujarati, Srs.isMastered(s.cards[it.id])) { onSign(it.id) } }
                }
            }
        }
    }
}

/** The chosen chip has a tick, so colour is not the only sign of it. */
@Composable
private fun SignChip(label: String, selected: Boolean, onClick: () -> Unit) = FilterChip(
    selected, onClick, label = { Text(label) },
    leadingIcon = if (selected) {
        { Glyph(AppIcons.check, null, Modifier.size(FilterChipDefaults.IconSize)) }
    } else null,
)
