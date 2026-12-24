package com.abhinay.ISLEnglishGujaratiApp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.data.Sign
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.brass
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.cardEdge
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.heroColors
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.lessonColor
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.onLessonColor

/** An icon from [AppIcons]. It grows a little with the text size, so it does not look lost beside large words. */
@Composable
fun Glyph(icon: ImageVector, description: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(icon, description, modifier.size(22.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.2f)), tint)
}

/** The mark of a sign you have learned. */
@Composable
fun LearnedMark(modifier: Modifier = Modifier) = Glyph(AppIcons.learned, "Learned", modifier, brass())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenTopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit) {
    TopAppBar(
        title = {
            // At very large text a long title gets smaller rather than being cut off.
            val smallest = with(LocalDensity.current) { 16.dp.toSp() }
            BasicText(
                title, Modifier.semantics { heading() }, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = LocalTextStyle.current.copy(color = LocalContentColor.current, lineHeight = TextUnit.Unspecified),
                autoSize = TextAutoSize.StepBased(minFontSize = smallest, maxFontSize = MaterialTheme.typography.titleLarge.fontSize),
            )
        },
        navigationIcon = { if (onBack != null) IconButton(onClick = onBack) { Glyph(AppIcons.back, "Back") } },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

/** True while the bottom bar is on screen; it already consumes the bottom (and keyboard) inset. */
val LocalBarShown = compositionLocalOf { false }

/** A screen: title bar, content, and optionally [bottom], the buttons that stay in reach however far you scroll. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Page(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val inTabs = LocalBarShown.current
    val insets = if (inTabs) WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal) else WindowInsets.safeDrawing
    Scaffold(
        topBar = { ScreenTopBar(title, onBack, actions) },
        bottomBar = {
            if (bottom != null) Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(insets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = bottom,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = insets,
    ) { padding ->
        // The title's room is taken here, so what scrolls stops at the title and can fade there.
        val side = LocalLayoutDirection.current
        val rest = PaddingValues(
            start = padding.calculateStartPadding(side), end = padding.calculateEndPadding(side), bottom = padding.calculateBottomPadding(),
        )
        Box(Modifier.padding(top = padding.calculateTopPadding())) { content(rest) }
    }
}

/**
 * What scrolls up fades away instead of being sliced off. Nothing fades until you have scrolled.
 * Goes before the scrolling modifier, with the same [state].
 */
fun Modifier.fadeUnderTop(state: ScrollableState): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        if (state.canScrollBackward) {
            val depth = 28.dp.toPx()
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black), endY = depth),
                size = Size(size.width, depth), blendMode = BlendMode.DstIn,
            )
        }
    }

/** Anything you can press sinks a little under the finger. */
@Composable
private fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "press")
    Surface(
        onClick, modifier.graphicsLayer { scaleX = scale; scaleY = scale }.semantics { role = Role.Button },
        shape = shape, color = color, contentColor = contentColor, border = border, interactionSource = touch, content = content,
    )
}

/** A card that opens something. */
@Composable
fun Tappable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Pressable(onClick, modifier.fillMaxWidth(), MaterialTheme.shapes.large, color, border = cardEdge()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

/** A card that only holds things. */
@Composable
fun Panel(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surface, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = color, border = cardEdge()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

/** The one card on a screen that says what to do now, with an arrow in a circle. */
@Composable
fun HeroCard(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val (fill, ink) = heroColors()
    Pressable(onClick, modifier.fillMaxWidth(), MaterialTheme.shapes.extraLarge, fill, ink) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
            Box(Modifier.size(32.dp).clip(CircleShape).background(ink), contentAlignment = Alignment.Center) {
                Glyph(AppIcons.next, null, tint = fill)
            }
        }
    }
}

/** A lesson's icon on its colour. */
@Composable
fun LessonTile(category: Category, size: Dp = 44.dp) {
    Box(Modifier.size(size).clip(MaterialTheme.shapes.medium).background(lessonColor(category)), contentAlignment = Alignment.Center) {
        Icon(AppIcons.of(category), contentDescription = null, Modifier.size(size / 2), tint = onLessonColor())
    }
}

/** A lesson's tile, name and one line about it, with an arrow. Goes inside a [Tappable]. */
@Composable
fun LessonHeader(category: Category, title: String, line: String? = null, label: String? = null, tile: Dp = 44.dp) {
    val words: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            if (label != null) Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (line != null) Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    // With very large text the words get the whole width, so a long one does not break in the middle.
    if (LocalDensity.current.fontScale > 1.6f) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LessonTile(category, tile)
        words(Modifier.fillMaxWidth())
    } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LessonTile(category, tile)
        words(Modifier.weight(1f))
        Glyph(AppIcons.next, null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) = Text(
    text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground,
    modifier = modifier.padding(top = 8.dp).semantics { heading() },
)

/** Says what is going on when there is nothing else to show. */
@Composable
fun StateMessage(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (icon != null) Box(
            Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        action?.invoke()
    }
}

/** English line plus (optionally) Gujarati with transliteration. */
@Composable
fun SignLabels(sign: Sign, showGujarati: Boolean, big: Boolean = false) {
    Column {
        Text(sign.english, style = if (big) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium)
        if (showGujarati) {
            Text(sign.gujarati, style = if (big) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
            if (sign.romanized.isNotBlank()) Text(sign.romanized, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A heart that bounces when you save. */
@Composable
fun FavoriteButton(favorite: Boolean, onToggle: () -> Unit, add: String, remove: String) {
    val size = remember { Animatable(1f) }
    var was by remember { mutableStateOf(favorite) }
    LaunchedEffect(favorite) {
        if (favorite && !was) {
            size.snapTo(0.6f)
            size.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
        }
        was = favorite
    }
    IconButton(onClick = onToggle) {
        Glyph(
            if (favorite) AppIcons.heartOn else AppIcons.heart, if (favorite) remove else add,
            Modifier.graphicsLayer { scaleX = size.value; scaleY = size.value },
            tint = if (favorite) MaterialTheme.colorScheme.primary else LocalContentColor.current,
        )
    }
}

@Composable
fun SignRow(sign: Sign, showGujarati: Boolean, mastered: Boolean, favorite: Boolean? = null, onFavorite: () -> Unit = {}, onClick: () -> Unit) {
    val words: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(sign.english, style = MaterialTheme.typography.titleMedium)
            if (showGujarati) Text(sign.gujarati, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    val marks: @Composable () -> Unit = {
        if (mastered) LearnedMark()
        if (favorite != null) FavoriteButton(favorite, onFavorite, "Add to board", "Remove from board")
    }
    Pressable(onClick, Modifier.fillMaxWidth(), MaterialTheme.shapes.medium, MaterialTheme.colorScheme.surface, border = cardEdge()) {
        // With very large text the words get the whole width, under the picture.
        if (LocalDensity.current.fontScale > 1.6f) Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SignStill(sign)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                words(Modifier.weight(1f))
                marks()
            }
        } else Row(
            Modifier.padding(horizontal = 8.dp, vertical = 6.dp).heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SignStill(sign)
            words(Modifier.weight(1f))
            marks()
        }
    }
}

operator fun PaddingValues.plus(o: PaddingValues): PaddingValues = object : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) =
        this@plus.calculateLeftPadding(layoutDirection) + o.calculateLeftPadding(layoutDirection)
    override fun calculateRightPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) =
        this@plus.calculateRightPadding(layoutDirection) + o.calculateRightPadding(layoutDirection)
    override fun calculateTopPadding() = this@plus.calculateTopPadding() + o.calculateTopPadding()
    override fun calculateBottomPadding() = this@plus.calculateBottomPadding() + o.calculateBottomPadding()
}
