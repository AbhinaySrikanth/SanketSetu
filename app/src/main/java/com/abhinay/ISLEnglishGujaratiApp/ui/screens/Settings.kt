package com.abhinay.ISLEnglishGujaratiApp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.role
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhinay.ISLEnglishGujaratiApp.data.SignCatalog
import com.abhinay.ISLEnglishGujaratiApp.data.SignMedia
import com.abhinay.ISLEnglishGujaratiApp.ml.HandSignEngine
import com.abhinay.ISLEnglishGujaratiApp.ui.*
import com.abhinay.ISLEnglishGujaratiApp.ui.theme.cardEdge

/** One subject, on its own card, under a heading. */
@Composable
private fun Section(title: String, icon: ImageVector? = null, content: @Composable ColumnScope.() -> Unit) = Panel {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (icon != null) Glyph(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    }
    content()
}

// The whole row is the switch, so pressing the words works too.
@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
}

// Chips move to a second line when the text is large. A row of joined buttons cut the names off.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun Choices(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, label ->
            FilterChip(
                selected = selected == i, onClick = { onSelect(i) }, label = { Text(label) },
                leadingIcon = if (selected == i) { { Glyph(AppIcons.check, null) } } else null,
                modifier = Modifier.semantics { role = Role.RadioButton }, // one of a set, not a checkbox
            )
        }
    }
}

@Composable
private fun ActionRow(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) = Row(
    Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), content = content,
)

@Composable
fun SettingsScreen(vm: AppViewModel, onAbout: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirmReset by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> vm.setReminder(ok) }
    val sizes = listOf("Normal", "Large", "Extra large")
    val goals = listOf(5, 10, 20)

    Page("Settings") { pad ->
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Section("Display", AppIcons.contrast) {
                SwitchRow("Show Gujarati with signs", s.showGujarati, vm::setShowGujarati)
                SwitchRow("High contrast text", s.highContrast, vm::setHighContrast)
                Text("Text size", style = MaterialTheme.typography.bodyLarge)
                Choices(sizes, s.textScale) { vm.setTextScale(it) }
            }

            Section("Practice", AppIcons.practice) {
                Text("Daily goal (answers per day)", style = MaterialTheme.typography.bodyLarge)
                Choices(goals.map { "$it" }, goals.indexOf(s.goal)) { vm.setGoal(goals[it]) }
                SwitchRow("Daily reminder at 6 pm", s.reminder) { on ->
                    if (!on) vm.setReminder(false)
                    else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                        notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else vm.setReminder(true)
                }
                Text(
                    "Sent only on days you have not practised yet and have signs to review.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Section("Privacy", AppIcons.lock) {
                Text(
                    "Your progress and saved signs are kept on this phone. If Android backup is on, it can copy them to your Google account or a new phone. Camera images are analysed on the phone and are never stored or uploaded. The app has no account, no analytics and no permission to use the internet.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Section("Data", AppIcons.trash) {
                ActionRow({ confirmReset = true }) {
                    Glyph(AppIcons.trash, null, tint = MaterialTheme.colorScheme.error)
                    Text("Reset learning progress", color = MaterialTheme.colorScheme.error)
                }
            }

            Section("About", AppIcons.info) {
                ActionRow(onAbout) {
                    Text("About and sources", Modifier.weight(1f))
                    Glyph(AppIcons.next, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
    if (confirmReset) {
        // A dialog is its own window and would drop the app's text size.
        val density = LocalDensity.current
        val sized: @Composable (@Composable () -> Unit) -> Unit = { CompositionLocalProvider(LocalDensity provides density, content = it) }
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            // In high contrast the dialog and the page are both black, so it needs an edge.
            modifier = Modifier.border(cardEdge(), MaterialTheme.shapes.extraLarge),
            title = { sized { Text("Reset progress?", style = MaterialTheme.typography.titleLarge) } },
            text = { sized { Text("This clears what you have learned and your review schedule. Saved signs and settings are kept.", Modifier.verticalScroll(rememberScrollState())) } },
            confirmButton = {
                sized {
                    TextButton(
                        onClick = { vm.resetProgress(); confirmReset = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Glyph(AppIcons.trash, null, Modifier.padding(end = 8.dp))
                        Text("Reset")
                    }
                }
            },
            dismissButton = { sized { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } } },
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }
    val links = LocalUriHandler.current
    val recognition = if (HandSignEngine.isAvailable(context)) "installed" else "not included in this build"
    Page("About", onBack) { pad ->
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().padding(pad).fadeUnderTop(scroll).verticalScroll(scroll).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Panel {
                Text("SanketSetu $version", style = MaterialTheme.typography.titleLarge)
                Text("SanketSetu means a bridge made of signs. It helps you learn ${SignCatalog.learnable.size} Indian Sign Language signs and show ${SignCatalog.all.count { it.category.phrase }} phrase cards to other people.")
                Text("Final year college project, 2025.")
            }
            Section("What the camera can do") {
                Text("It can check the ten Indian Sign Language numbers, 0 to 9, made with one hand as the Numbers lesson shows them: 0 and 7 from the side, the others palm to the camera. Either hand works. Recognition: $recognition.")
            }
            Section("What the camera cannot do") {
                Text("It cannot read words, sentences or two handed signs. It only knows the ten numbers, so it can show one for a hand that is not signing a number. It is experimental and can be wrong.")
            }
            Section("What the app is not") {
                Text("It is not a translator and does not replace an interpreter. Do not use it for medical, legal or emergency communication.")
            }
            Section("Pictures and videos") {
                SignMedia.sources.forEach { source ->
                    Column {
                        Text(source.name, style = MaterialTheme.typography.titleSmall)
                        Text("Licence: ${source.licence}. ${source.credit} ${source.changes}".trim())
                        if (source.link.isNotEmpty()) TextButton(
                            onClick = { runCatching { links.openUri(source.link) } }, contentPadding = PaddingValues(0.dp),
                            shape = RectangleShape, // a rounded button cut letters off a link that wraps
                        ) { Text(source.link) }
                    }
                }
            }
            Section("Words") {
                Text("The Gujarati text and the signs have not been checked by a Gujarati reader or an ISL user.")
            }
        }
    }
}
