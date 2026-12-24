package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.data.Srs
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.HeroGold
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.heroColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: AppViewModel, onLesson: (String) -> Unit, onSign: (String) -> Unit, onReview: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val next = SignCatalog.learnCategories.firstOrNull { c -> SignCatalog.inCategory(c).any { !Srs.isMastered(s.cards[it.id]) } }
    val reviewCount = vm.reviewQueueSize()
    val total = SignCatalog.learnable.size
    val saved = s.favorites.mapNotNull(SignCatalog::get).take(5)

    // No title bar here: the brand mark is the first thing on the page.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val list = rememberLazyListState()
        LazyColumn(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .fadeUnderTop(list),
            state = list, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                // With very large text the name moves under the arch instead of breaking in half.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BrandMark(MaterialTheme.colorScheme.primary, Modifier.align(Alignment.CenterVertically).size(32.dp))
                    Text(
                        "SanketSetu", Modifier.align(Alignment.CenterVertically).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
            item {
                val answered = vm.answeredToday()
                val streak = vm.streak()
                HeroCard(onClick = onReview) {
                    Text("Today", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (reviewCount == 0) "Nothing to review" else if (reviewCount == 1) "1 sign to review" else "$reviewCount signs to review",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProgressBar(answered.coerceAtMost(s.goal), s.goal, heroColors().second, Modifier.weight(1f), filled = HeroGold)
                        if (answered >= s.goal) Glyph(AppIcons.learned, "Goal met", tint = HeroGold)
                    }
                    Text("$answered of ${s.goal} answers today", style = MaterialTheme.typography.bodyMedium)
                    if (streak > 0) Text(if (streak == 1) "1 day in a row" else "$streak days in a row", style = MaterialTheme.typography.bodyMedium)
                }
            }
            // Keyed by the lesson, so a new lesson's bar does not start from where the old one's was.
            item(key = "lesson-${next?.name}") {
                if (next != null) {
                    val signs = SignCatalog.inCategory(next)
                    val done = signs.count { Srs.isMastered(s.cards[it.id]) }
                    LessonProgressCard(next, done, signs.size, label = if (done == 0) "Start learning" else "Continue learning") { onLesson(next.name) }
                } else if (total > 0) {
                    StateMessage("All lessons learned", "Keep them fresh with a review each day.", icon = AppIcons.learned)
                }
            }
            if (saved.isNotEmpty()) {
                item { SectionTitle("Saved signs") }
                items(saved, key = { it.id }) { SignRow(it, s.showGujarati, Srs.isMastered(s.cards[it.id])) { onSign(it.id) } }
            }
            item {
                Text(
                    "$total signs, no internet needed", Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
