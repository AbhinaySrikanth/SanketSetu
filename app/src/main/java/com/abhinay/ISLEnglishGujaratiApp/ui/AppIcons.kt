package com.abhinay.ISLEnglishGujaratiApp.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.abhinay.ISLEnglishGujaratiApp.data.Category

/** Every icon in the app, named for what it means: one family on a 24 grid with a round 2 unit line. */
object AppIcons {
    // Tabs. The second of each pair is the filled form, shown on the tab you are on.
    val home by lazy { icon(stroke = "M3.5 11L12 4L20.5 11M5.5 9.5V20H18.5V9.5M10 20V14.5H14V20") }
    val homeOn by lazy { icon(fill = "M5.5 9.5L12 4L18.5 9.5V20H14V14.5H10V20H5.5Z", stroke = "M3.5 11L12 4L20.5 11M5.5 9.5V20H10V14.5H14V20H18.5V9.5") }
    val learn by lazy { icon(stroke = "M12 6.5C10 5 7 4.5 3.5 5V18.5C7 18 10 18.5 12 20C14 18.5 17 18 20.5 18.5V5C17 4.5 14 5 12 6.5ZM12 6.5V20") }
    val learnOn by lazy { icon(fill = "M10.8 6.2C9 5 6.5 4.7 3.5 5V18.5C6.5 18.2 9 18.5 10.8 19.5ZM13.2 6.2C15 5 17.5 4.7 20.5 5V18.5C17.5 18.2 15 18.5 13.2 19.5Z", stroke = "M10.8 6.2C9 5 6.5 4.7 3.5 5V18.5C6.5 18.2 9 18.5 10.8 19.5ZM13.2 6.2C15 5 17.5 4.7 20.5 5V18.5C17.5 18.2 15 18.5 13.2 19.5Z") }
    val practice by lazy { icon(stroke = "M8 4.5H18A2 2 0 0 1 20 6.5V16M4 9.5A2 2 0 0 1 6 7.5H14A2 2 0 0 1 16 9.5V18A2 2 0 0 1 14 20H6A2 2 0 0 1 4 18Z") }
    val practiceOn by lazy { icon(fill = "M4 9.5A2 2 0 0 1 6 7.5H14A2 2 0 0 1 16 9.5V18A2 2 0 0 1 14 20H6A2 2 0 0 1 4 18Z", stroke = "M8 4.5H18A2 2 0 0 1 20 6.5V16M4 9.5A2 2 0 0 1 6 7.5H14A2 2 0 0 1 16 9.5V18A2 2 0 0 1 14 20H6A2 2 0 0 1 4 18Z") }
    val communicate by lazy { icon(stroke = "M4 5H20A1.5 1.5 0 0 1 21.5 6.5V15A1.5 1.5 0 0 1 20 16.5H10L5.5 20V16.5H4A1.5 1.5 0 0 1 2.5 15V6.5A1.5 1.5 0 0 1 4 5ZM7 9H17M7 12.5H13") }
    val communicateOn by lazy { icon(fill = "M4 5H20A1.5 1.5 0 0 1 21.5 6.5V15A1.5 1.5 0 0 1 20 16.5H10L5.5 20V16.5H4A1.5 1.5 0 0 1 2.5 15V6.5A1.5 1.5 0 0 1 4 5ZM7 8.2H17V9.8H7ZM7 11.7H13V13.3H7Z", stroke = "M4 5H20A1.5 1.5 0 0 1 21.5 6.5V15A1.5 1.5 0 0 1 20 16.5H10L5.5 20V16.5H4A1.5 1.5 0 0 1 2.5 15V6.5A1.5 1.5 0 0 1 4 5Z") }
    val settings by lazy { icon(stroke = "M4 7H12M18 7H20M4 17H6M12 17H20" + ring(15f, 7f, 2.6f) + ring(9f, 17f, 2.6f)) }
    val settingsOn by lazy { icon(fill = ring(15f, 7f, 2.6f) + ring(9f, 17f, 2.6f), stroke = "M4 7H12M18 7H20M4 17H6M12 17H20" + ring(15f, 7f, 2.6f) + ring(9f, 17f, 2.6f)) }

    // Actions and states
    val back by lazy { icon(stroke = "M19 12H5M11 6L5 12L11 18", mirror = true) }
    val next by lazy { icon(stroke = "M9.5 5.5L16 12L9.5 18.5", mirror = true) }
    val heart by lazy { icon(stroke = HEART) }
    val heartOn by lazy { icon(fill = HEART, stroke = HEART) }
    val check by lazy { icon(stroke = "M4.5 12.5L9.5 17.5L19.5 6.5") }
    val close by lazy { icon(stroke = "M6 6L18 18M18 6L6 18") }
    val search by lazy { icon(stroke = ring(10.5f, 10.5f, 6f) + "M15 15L20 20") }
    val camera by lazy { icon(stroke = "M4 7.5H7.5L9 5H15L16.5 7.5H20A1.5 1.5 0 0 1 21.5 9V18A1.5 1.5 0 0 1 20 19.5H4A1.5 1.5 0 0 1 2.5 18V9A1.5 1.5 0 0 1 4 7.5Z" + ring(12f, 13.3f, 3.4f)) }
    val flipCamera by lazy { icon(stroke = "M4.5 10A7.8 7.8 0 0 1 18.5 7.5M18.5 3.5V7.5H14.5M19.5 14A7.8 7.8 0 0 1 5.5 16.5M5.5 20.5V16.5H9.5") }
    val speak by lazy { icon(stroke = "M4 9.5H7.5L12.5 5V19L7.5 14.5H4ZM15.5 9A4 4 0 0 1 15.5 15M18 6.5A7.5 7.5 0 0 1 18 17.5") }
    val play by lazy { icon(fill = "M8 5.5L19 12L8 18.5Z", stroke = "M8 5.5L19 12L8 18.5Z") }
    val missed by lazy { icon(stroke = "M5 12A7 7 0 1 0 7.2 6.9M7 3.5V7.5H11") }
    val shuffle by lazy { icon(stroke = "M3 7H6.5L15 17H20.5M3 17H6.5L8.8 14.3M12.7 9.7L15 7H20.5M18 4.5L20.5 7L18 9.5M18 14.5L20.5 17L18 19.5") }
    val info by lazy { icon(stroke = ring(12f, 12f, 8.5f) + "M12 11V16.5M12 7.8V8") }
    val learned by lazy { icon(fill = ring(12f, 12f, 9.5f) + "M6.8 12.4L8.2 11L10.6 13.4L15.8 8.2L17.2 9.6L10.6 16.2Z") }
    val lock by lazy { icon(stroke = "M6.5 10.5H17.5A1.5 1.5 0 0 1 19 12V19A1.5 1.5 0 0 1 17.5 20.5H6.5A1.5 1.5 0 0 1 5 19V12A1.5 1.5 0 0 1 6.5 10.5ZM8 10.5V7.5A4 4 0 0 1 16 7.5V10.5M12 14.5V16.5") }
    val trash by lazy { icon(stroke = "M4 7H20M9 7V5.5A1.5 1.5 0 0 1 10.5 4H13.5A1.5 1.5 0 0 1 15 5.5V7M6 7L7 19A1.5 1.5 0 0 0 8.5 20.5H15.5A1.5 1.5 0 0 0 17 19L18 7M10 11V16.5M14 11V16.5") }
    val contrast by lazy { icon(fill = "M12 3.5A8.5 8.5 0 0 1 12 20.5Z", stroke = ring(12f, 12f, 8.5f)) }

    // Lessons and situations
    private val greetings by lazy { icon(stroke = "M8 13V6.5A1.5 1.5 0 0 1 11 6.5V11M11 6V4.8A1.5 1.5 0 0 1 14 4.8V11M14 6.2A1.5 1.5 0 0 1 17 6.2V12M17 9A1.5 1.5 0 0 1 20 9V14C20 18.5 17 21 13.5 21C10.5 21 9 19.8 7.3 17.3L4.6 13.2C3.8 12 5.5 10.5 6.6 11.6L8 13") }
    private val numbers by lazy { icon(stroke = "M9.5 4L7.5 20M16.5 4L14.5 20M5 9H20M4 15H19") }
    private val days by lazy { icon(stroke = "M5 5.5H19A1.5 1.5 0 0 1 20.5 7V19A1.5 1.5 0 0 1 19 20.5H5A1.5 1.5 0 0 1 3.5 19V7A1.5 1.5 0 0 1 5 5.5ZM3.5 10H20.5M8 3.5V7M16 3.5V7M8 14H8.01M12 14H12.01M16 14H16.01M8 17H8.01M12 17H12.01") }
    private val questions by lazy { icon(stroke = ring(12f, 12f, 8.5f) + "M9.4 9.4C9.7 7.9 10.7 7.2 12.1 7.2C13.7 7.2 14.7 8.1 14.7 9.5C14.7 11.4 12.1 11.5 12.1 13.6M12.1 16.7V16.8") }
    private val people by lazy { icon(stroke = ring(9f, 8.5f, 3.2f) + "M3 19.5C3 15.8 5.6 14 9 14C12.4 14 15 15.8 15 19.5" + ring(16.8f, 9.5f, 2.4f) + "M17.3 14.3C19.7 14.6 21.2 16.2 21.2 19") }
    private val food by lazy { icon(stroke = "M3.5 11.5H20.5C20.5 16.5 16.7 19.5 12 19.5C7.3 19.5 3.5 16.5 3.5 11.5ZM8 8C7 7 9 5.5 8 4M12 8C11 7 13 5.5 12 4M16 8C15 7 17 5.5 16 4") }
    private val actions by lazy { icon(stroke = ring(14.5f, 4.8f, 1.6f) + "M13 8.5L9.5 14L13 16L12 21M9.5 14L7 19M13 8.5L9 9L7.5 12M13 8.5L15.5 12L19 12.5") }
    private val places by lazy { icon(stroke = "M12 21C12 21 5 15.3 5 10A7 7 0 0 1 19 10C19 15.3 12 21 12 21Z" + ring(12f, 10f, 2.4f)) }
    private val work by lazy { icon(stroke = "M4.5 8H19.5A1.5 1.5 0 0 1 21 9.5V18.5A1.5 1.5 0 0 1 19.5 20H4.5A1.5 1.5 0 0 1 3 18.5V9.5A1.5 1.5 0 0 1 4.5 8ZM9 8V5.5A1.5 1.5 0 0 1 10.5 4H13.5A1.5 1.5 0 0 1 15 5.5V8M3 13H21") }
    private val describing by lazy { icon(stroke = "M12 3.5L16 10.5H8ZM4 14H10V20H4Z" + ring(17f, 17f, 3.2f)) }
    private val animals by lazy { icon(stroke = ring(5.6f, 10.6f, 1.4f) + ring(9.4f, 6f, 1.4f) + ring(14.6f, 6f, 1.4f) + ring(18.4f, 10.6f, 1.4f) + "M12 11.5C14.8 11.5 17.5 15.5 17 17.8C16.5 20 14 19.2 12 19.2C10 19.2 7.5 20 7 17.8C6.5 15.5 9.2 11.5 12 11.5Z") }
    private val clothes by lazy { icon(stroke = "M8.5 4L3.5 7L5.5 11L7.5 10V20H16.5V10L18.5 11L20.5 7L15.5 4C14.8 5.5 13.5 6.3 12 6.3C10.5 6.3 9.2 5.5 8.5 4Z") }
    private val house by lazy { icon(stroke = "M5 11V8A2 2 0 0 1 7 6H17A2 2 0 0 1 19 8V11M3 13A2 2 0 0 1 7 13V15H17V13A2 2 0 0 1 21 13V18H3ZM5.5 18V20.5M18.5 18V20.5") }
    private val meet by lazy { icon(stroke = "M2.5 7L6.5 6L10 8L14 6.2L17.5 6L21.5 7V15H18.5L13.2 19.3C12.3 20 11.5 19.8 10.8 19.2L5.5 15H2.5ZM10 8L7.8 11.6C8.5 13.2 10.5 13.2 12.2 11L13.5 10.5L18.5 15") }
    private val health by lazy { icon(stroke = "M6 3.5H18A2.5 2.5 0 0 1 20.5 6V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V6A2.5 2.5 0 0 1 6 3.5ZM12 7.5V16.5M7.5 12H16.5") }
    private val feel by lazy { icon(stroke = ring(12f, 12f, 8.5f) + "M8.5 14C9.5 15.7 10.7 16.4 12 16.4C13.3 16.4 14.5 15.7 15.5 14M9 9.3V10M15 9.3V10") }
    private val daily by lazy { icon(stroke = ring(12f, 12f, 4f) + "M12 2.5V5M12 19V21.5M2.5 12H5M19 12H21.5M5.3 5.3L7 7M17 17L18.7 18.7M18.7 5.3L17 7M7 17L5.3 18.7") }

    fun of(category: Category): ImageVector = when (category) {
        Category.GREETINGS -> greetings
        Category.NUMBERS -> numbers
        Category.DAYS -> days
        Category.QUESTIONS -> questions
        Category.PEOPLE -> people
        Category.FEELINGS -> feel
        Category.FOOD -> food
        Category.ACTIONS -> actions
        Category.PLACES -> places
        Category.WORK -> work
        Category.DESCRIBING -> describing
        Category.ANIMALS -> animals
        Category.CLOTHES -> clothes
        Category.HOME -> house
        Category.MEET -> meet
        Category.HEALTH -> health
        Category.FEEL -> feel
        Category.DAILY -> daily
    }
}

private const val HEART = "M12 20C12 20 3.5 15 3.5 9.2C3.5 6.6 5.5 4.8 7.8 4.8C9.6 4.8 11.2 5.8 12 7.4C12.8 5.8 14.4 4.8 16.2 4.8C18.5 4.8 20.5 6.6 20.5 9.2C20.5 15 12 20 12 20Z"

/** A circle as path data. */
private fun ring(x: Float, y: Float, r: Float) = "M${x - r} ${y}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0Z"

/** [fill] is solid, with even-odd holes; [stroke] is the line. Both take the tint of wherever the icon is used. */
private fun icon(stroke: String = "", fill: String = "", mirror: Boolean = false): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror).apply {
        val ink = SolidColor(Color.Black)
        if (fill.isNotEmpty()) addPath(addPathNodes(fill), pathFillType = PathFillType.EvenOdd, fill = ink)
        if (stroke.isNotEmpty()) addPath(addPathNodes(stroke), stroke = ink, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }.build()
