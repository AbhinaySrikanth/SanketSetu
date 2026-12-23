package com.abhinay.ISLEnglishGujaratiApp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.time.LocalDate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.ui.screens.*

/**
 * Route map
 *  Level 0  onboarding (first run only; removed from the back stack when finished)
 *  Level 1  home
 *  Level 2  learn | practice | communicate | settings   (bottom bar tabs, each keeps its own stack)
 *  Level 3+ category/{c}, sign/{id}, phrases/{c}, display/{id}, review, quiz/{key}, recognize, about
 * Back: child -> parent; tab root -> Home; Home -> exit.
 */
object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LEARN = "learn"
    const val PRACTICE = "practice"
    const val COMMUNICATE = "communicate"
    const val SETTINGS = "settings"
    const val CATEGORY = "category/{c}"
    const val SIGN = "sign/{id}"
    const val PHRASES = "phrases/{c}"
    const val DISPLAY = "display/{id}"
    const val REVIEW = "review"
    const val QUIZ = "quiz/{key}"
    const val RECOGNIZE = "recognize"
    const val ABOUT = "about"

    fun category(c: String) = "category/$c"
    fun sign(id: String) = "sign/$id"
    fun phrases(c: String) = "phrases/$c"
    fun display(id: String) = "display/$id"
    fun quiz(key: String) = "quiz/$key"
}

private class Tab(val route: String, val label: String, val icon: ImageVector, val on: ImageVector)

private val tabs by lazy {
    listOf(
        Tab(Routes.HOME, "Home", AppIcons.home, AppIcons.homeOn),
        Tab(Routes.LEARN, "Learn", AppIcons.learn, AppIcons.learnOn),
        Tab(Routes.PRACTICE, "Practice", AppIcons.practice, AppIcons.practiceOn),
        Tab(Routes.COMMUNICATE, "Phrases", AppIcons.communicate, AppIcons.communicateOn),
        Tab(Routes.SETTINGS, "Settings", AppIcons.settings, AppIcons.settingsOn),
    )
}

/** Which tab a route belongs to, or null when the route is a focused flow without the bottom bar. */
private fun tabOf(route: String?): String? = when (route) {
    Routes.HOME, Routes.LEARN, Routes.PRACTICE, Routes.COMMUNICATE, Routes.SETTINGS -> route
    Routes.CATEGORY -> Routes.LEARN
    Routes.PHRASES -> Routes.COMMUNICATE
    else -> null
}

private typealias Move = AnimatedContentTransitionScope<NavBackStackEntry>

private fun isTabRoot(entry: NavBackStackEntry) = entry.destination.route.let { it != null && tabOf(it) == it }

// Tabs are side by side, so one fades through to the next. Going deeper moves forward, and back moves back.
private fun Move.enter(): EnterTransition =
    if (isTabRoot(targetState)) fadeIn(tween(210, delayMillis = 90, easing = Ease))
    else slideInHorizontally(tween(300, easing = Ease)) { it / 8 } + fadeIn(tween(300, easing = Ease))

private fun Move.exit(): ExitTransition =
    if (isTabRoot(targetState)) fadeOut(tween(90))
    else slideOutHorizontally(tween(300, easing = Ease)) { -it / 8 } + fadeOut(tween(90))

private fun Move.popEnter(): EnterTransition =
    if (isTabRoot(initialState)) fadeIn(tween(210, delayMillis = 90, easing = Ease))
    else slideInHorizontally(tween(300, easing = Ease)) { -it / 8 } + fadeIn(tween(300, easing = Ease))

private fun Move.popExit(): ExitTransition =
    if (isTabRoot(initialState)) fadeOut(tween(90))
    else slideOutHorizontally(tween(300, easing = Ease)) { it / 8 } + fadeOut(tween(90))

private fun NavController.goToTab(route: String) {
    navigate(route) {
        // Home is at the bottom whenever the bar is shown. The graph's own start is not: after the first run that is
        // the onboarding screen, which is gone.
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = route != Routes.HOME // for Home it would put back the screens just left
    }
}

/** Ignores a tap when the screen is already leaving, so fast double taps cannot stack screens. */
private fun NavController.go(route: String) {
    if (currentBackStackEntry?.lifecycle?.currentState == androidx.lifecycle.Lifecycle.State.RESUMED) navigate(route) { launchSingleTop = true }
}

private fun NavController.up() {
    if (currentBackStackEntry?.lifecycle?.currentState == androidx.lifecycle.Lifecycle.State.RESUMED) popBackStack()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SanketSetuNav(vm: AppViewModel) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    val startOnboarding = remember { !state.onboarded }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val currentTab = tabOf(route)
    val showBar = currentTab != null && !WindowInsets.isImeVisible
    var barHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    // Back from a non-home tab root returns to Home rather than leaving the app.
    BackHandler(enabled = currentTab != null && route == currentTab && route != Routes.HOME) { nav.goToTab(Routes.HOME) }

    // Each screen makes its own room for the bar, so nothing jumps while the bar slides in or out.
    @Composable
    fun Screen(of: String, content: @Composable () -> Unit) {
        val bar = tabOf(of) != null && !WindowInsets.isImeVisible
        CompositionLocalProvider(LocalBarShown provides bar) {
            Box(Modifier.fillMaxSize().padding(bottom = if (bar) barHeight else 0.dp)) { content() }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(
            nav,
            startDestination = if (startOnboarding) Routes.ONBOARDING else Routes.HOME,
            enterTransition = { enter() }, exitTransition = { exit() },
            popEnterTransition = { popEnter() }, popExitTransition = { popExit() },
        ) {
            fun screen(of: String, content: @Composable (NavBackStackEntry) -> Unit) = composable(of) { Screen(of) { content(it) } }
            screen(Routes.ONBOARDING) {
                OnboardingScreen { gu ->
                    vm.finishOnboarding(gu)
                    nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                }
            }
            screen(Routes.HOME) {
                Daily { HomeScreen(vm, onLesson = { nav.go(Routes.category(it)) }, onSign = { nav.go(Routes.sign(it)) }, onReview = { vm.startReview(); nav.go(Routes.REVIEW) }) }
            }
            screen(Routes.LEARN) { LearnScreen(vm, { nav.go(Routes.category(it)) }, { nav.go(Routes.sign(it)) }) }
            screen(Routes.CATEGORY) { CategoryScreen(vm, it.arg("c"), { nav.up() }, { id -> nav.go(Routes.sign(id)) }, { nav.go(Routes.RECOGNIZE) }) }
            screen(Routes.SIGN) {
                // A related sign replaces this one in place: fade to it, and start it fresh at the top.
                Crossfade(it.arg("id"), animationSpec = tween(200), label = "sign") { sign ->
                    SignDetailScreen(vm, sign, { nav.up() }, { id -> nav.go(Routes.sign(id)) })
                }
            }
            screen(Routes.PRACTICE) {
                Daily { PracticeScreen(vm, onReview = { vm.startReview(); nav.go(Routes.REVIEW) }, onWeak = { vm.startWeakReview(); nav.go(Routes.REVIEW) }, onQuiz = { vm.startQuiz(it); nav.go(Routes.quiz(it)) }, onRecognize = { nav.go(Routes.RECOGNIZE) }) }
            }
            // If Android closed the app meanwhile, the screen comes back but its cards do not, so deal them again.
            screen(Routes.REVIEW) {
                LaunchedEffect(Unit) { if (vm.review.value == null) vm.startReview() }
                ReviewScreen(vm, { nav.up() }, { id -> nav.go(Routes.sign(id)) })
            }
            screen(Routes.QUIZ) {
                val quiz = it.arg("key")
                LaunchedEffect(Unit) { if (vm.quiz.value == null) vm.startQuiz(quiz) }
                QuizScreen(vm, { nav.up() }, { id -> nav.go(Routes.sign(id)) })
            }
            screen(Routes.COMMUNICATE) { CommunicateScreen(vm, { nav.go(Routes.phrases(it)) }, { nav.go(Routes.display(it)) }) }
            screen(Routes.PHRASES) { PhraseListScreen(vm, it.arg("c"), { nav.up() }, { id -> nav.go(Routes.display(id)) }) }
            screen(Routes.DISPLAY) { PhraseDisplayScreen(vm, it.arg("id")) { nav.up() } }
            screen(Routes.RECOGNIZE) { RecognizeScreen(vm, { nav.up() }, { id -> nav.go(Routes.sign(id)) }, { nav.go(Routes.category(Category.NUMBERS.name)) }) }
            screen(Routes.SETTINGS) { SettingsScreen(vm) { nav.go(Routes.ABOUT) } }
            screen(Routes.ABOUT) { AboutScreen { nav.up() } }
        }
        AnimatedVisibility(
            showBar, Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(300, easing = Ease)) { it }, exit = slideOutVertically(tween(200)) { it },
        ) {
            NavigationBar(Modifier.onSizeChanged { barHeight = with(density) { it.height.toDp() } }) {
                tabs.forEach { t ->
                    val selected = currentTab == t.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            // Goes back to the tab's first screen if it is underneath, otherwise switches to the tab.
                            if (route != t.route && !(t.route != Routes.HOME && nav.popBackStack(t.route, inclusive = false))) nav.goToTab(t.route)
                        },
                        icon = { TabIcon(t, selected) },
                        label = { TabLabel(t.label) },
                    )
                }
            }
        }
    }
}

/** The tab you are on has a filled icon, which pops as you arrive. */
@Composable
private fun TabIcon(tab: Tab, selected: Boolean) {
    val size = remember { Animatable(1f) }
    var was by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected && !was) {
            size.snapTo(0.85f)
            size.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
        }
        was = selected
    }
    val grow = LocalDensity.current.fontScale.coerceIn(1f, 1.17f) // 28 dp at most, the height of the pill behind it
    Icon(
        if (selected) tab.on else tab.icon, contentDescription = null,
        Modifier.size(24.dp * grow).graphicsLayer { scaleX = size.value; scaleY = size.value },
    )
}

/** A tab name. All five grow with the text size setting only as far as the longest, "Practice", still fits. */
@Composable
private fun TabLabel(text: String) {
    val tab = (LocalConfiguration.current.screenWidthDp - 32) / 5 // the bar leaves 8 dp between tabs
    val size = with(LocalDensity.current) { minOf(12.sp.toDp(), (tab / 5.2f).dp).toSp() }
    BasicText(
        text, maxLines = 1, softWrap = false,
        style = LocalTextStyle.current.copy(color = LocalContentColor.current, fontSize = size, lineHeight = size * 1.3f, letterSpacing = 0.sp),
    )
}

/** Draws [content] again when the app comes back on a new day, so counts and streaks are today's. */
@Composable
private fun Daily(content: @Composable () -> Unit) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose {}
    }
    key(today) { content() }
}

private fun androidx.navigation.NavBackStackEntry.arg(name: String) = arguments?.getString(name).orEmpty()
