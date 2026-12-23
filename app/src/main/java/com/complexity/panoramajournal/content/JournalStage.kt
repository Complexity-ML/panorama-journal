package com.complexity.panoramajournal.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.complexity.panoramajournal.data.Entry
import com.complexity.panoramajournal.data.Journal
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val JOURNAL_PANEL = "journal"

/**
 * Le journal : un panneau avec la liste des lieux. Choisir un lieu ouvre son panorama 360°
 * autour de l'utilisateur ; le panneau montre alors la note du lieu et permet de passer
 * au lieu suivant ou de revenir dans la pièce.
 */
@Composable
fun JournalStage() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sphere = remember { PanoramaSphere() }
    var entries by remember { mutableStateOf<List<Entry>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var open by remember { mutableStateOf<Int?>(null) }

    val panelSize = panelSize(520.dp, Dp.Unspecified)

    DisposableEffect(sphere) { onDispose { sphere.close() } }

    fun openEntry(index: Int) {
        val list = entries ?: return
        open = index
        sphere.show(list[index].id, scope)
    }

    fun backToRoom() {
        open = null
        sphere.hide(scope)
    }

    SpatialView(
        attachments = {
            AttachmentPanel(
                id = JOURNAL_PANEL,
                size = panelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) {
                Panel {
                    val list = entries
                    val index = open
                    when {
                        error != null -> Text(error!!, style = PicoTheme.typography.bodyMedium)
                        list == null -> Text("Opening your journal…", style = PicoTheme.typography.bodyMedium)
                        index != null -> EntryView(
                            entry = list[index],
                            position = "${index + 1} / ${list.size}",
                            onPrevious = { openEntry((index - 1 + list.size) % list.size) },
                            onNext = { openEntry((index + 1) % list.size) },
                            onBack = ::backToRoom,
                        )
                        else -> {
                            Text("Panorama Journal", style = PicoTheme.typography.titleLarge)
                            Text("Step back into the places you have been.", style = PicoTheme.typography.bodyMedium)
                            list.forEachIndexed { i, entry ->
                                Button(onClick = { openEntry(i) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("${entry.title}  ·  ${entry.date}")
                                }
                            }
                        }
                    }
                }
            }
        },
        initial = { content, attachments ->
            val root = Entity()
            content.addEntity(root)
            sphere.attach(root)
            attachments.entity(JOURNAL_PANEL)?.let { panel ->
                panel.components[TransformComponent::class.java]
                    ?.setPosition(Vector3(0f, EYE_HEIGHT - 0.05f, -1.25f))
                root.addChild(panel)
            }
            scope.launch {
                try {
                    entries = withContext(Dispatchers.IO) { Journal.load(context) }
                } catch (failure: Exception) {
                    error = "Could not open the journal: ${failure.message}"
                }
            }
        },
    )
}

@Composable
private fun EntryView(
    entry: Entry,
    position: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    Text(entry.title, style = PicoTheme.typography.titleLarge)
    Text("${entry.date}  ·  $position", style = PicoTheme.typography.bodySmall)
    Text(entry.note, style = PicoTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = onPrevious) { Text("Previous") }
        Button(onClick = onNext) { Text("Next place") }
    }
    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to the room") }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .backgroundMaterial(enable = true, style = Material.Regular)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}
