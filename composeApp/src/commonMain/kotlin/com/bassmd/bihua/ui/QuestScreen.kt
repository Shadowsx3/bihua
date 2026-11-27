package com.bassmd.bihua.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.spellbook.CastResult
import com.bassmd.bihua.spellbook.QuestData
import com.bassmd.bihua.spellbook.QuestGenerator
import com.bassmd.bihua.spellbook.QuestScene
import com.bassmd.bihua.spellbook.QuestSolver
import com.bassmd.bihua.spellbook.Spell
import com.bassmd.bihua.spellbook.SpellCategories
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Sky
import kotlin.random.Random

/**
 * A calm, endless spell quest using the authored spellbook and puzzle parts.
 * Nothing here is graded or scheduled; a wrong cast costs nothing.
 */
@Composable
fun QuestScreen(
    data: QuestData,
    onCastSound: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var seed by remember { mutableIntStateOf(Random.nextInt()) }
    val scenes = remember(data, seed) {
        QuestGenerator.chapter(
            count = 6,
            chapter = 1,
            random = Random(seed),
            spells = data.spells,
            byGlyph = data.byGlyph,
            known = emptySet(),
            parts = data.parts,
        )
    }
    var index by remember(scenes) { mutableIntStateOf(0) }
    var solved by remember(scenes) { mutableStateOf<String?>(null) }
    var hint by remember(scenes) { mutableStateOf<String?>(null) }
    var grimoire by remember { mutableStateOf(false) }

    if (grimoire) {
        Grimoire(data = data, onBack = { grimoire = false }, modifier = modifier)
        return
    }

    val scene = scenes.getOrNull(index)
    val choices = remember(scene, data) {
        if (scene == null) emptyList() else {
            val pool = data.spells.shuffled(Random(scene.hashCode()))
            (listOfNotNull(data.spells.firstOrNull { it.character == scene.spell.character }) + pool)
                .distinctBy { it.character }
                .take(4)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Spell quest", style = MaterialTheme.typography.headlineMedium, color = InkDark)
                    Text(
                        "A small story, a real character, and no grades.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                TextButtonSmall("Grimoire") { grimoire = true }
            }
        }
        if (scenes.isEmpty()) {
            item {
                Text(
                    "The spellbook is not available in this build.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            }
            return@LazyColumn
        }
        if (index >= scenes.size) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Chapter complete", style = MaterialTheme.typography.headlineMedium, color = InkDark)
                        Text(
                            "Every scene found a way through. The desk is unchanged.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                seed = Random.nextInt()
                                index = 0
                                solved = null
                                hint = null
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        ) { Text("Walk again") }
                    }
                }
            }
            return@LazyColumn
        }
        if (scene != null) {
            item { SceneCard(scene = scene, number = index + 1, total = scenes.size) }
        }
        if (solved == null) {
            item {
                Text(
                    "Choose a spell that fits. Any honest answer works.",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                )
            }
            items(choices, key = { it.character }) { spell ->
                val active = scene ?: return@items
                SpellChoice(spell = spell, onClick = {
                    when (val result = QuestSolver.solve(active.puzzle, spell.family, spell.character)) {
                        is CastResult.Solved -> {
                            solved = result.solution.text
                            hint = null
                            onCastSound(true)
                        }
                        is CastResult.Hint -> {
                            hint = result.message
                            onCastSound(false)
                        }
                    }
                })
            }
            hint?.let { message ->
                item {
                    SoftCard(Modifier.fillMaxWidth(), color = Butter.copy(alpha = 0.28f)) {
                        Text(message, style = MaterialTheme.typography.bodySmall, color = InkDark)
                    }
                }
            }
        } else {
            item {
                SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.20f)) {
                    Column {
                        Text(solved.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = InkDark)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                index += 1
                                solved = null
                                hint = null
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                        ) { Text(if (index == scenes.lastIndex) "Finish chapter" else "Next scene") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneCard(scene: QuestScene, number: Int, total: Int) {
    SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.18f)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Scene $number of $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                scene.place,
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
            )
            Spacer(Modifier.height(8.dp))
            scene.lines.forEach { line ->
                Text(line, style = MaterialTheme.typography.bodyMedium, color = InkDark)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                scene.castPrompt,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Your spell: ${scene.spell.character} · ${scene.spell.reading} · ${scene.spell.meaning}",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun SpellChoice(spell: Spell, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = com.bassmd.bihua.ui.theme.PaperWarm,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            InkSoft.copy(alpha = 0.16f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(spell.character, fontSize = 30.sp, color = InkDark)
            Spacer(Modifier.padding(horizontal = 6.dp))
            Column(Modifier.weight(1f)) {
                Text(spell.family.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleSmall, color = InkDark)
                Text(spell.category, style = MaterialTheme.typography.labelSmall, color = InkSoft)
            }
            Text("Cast", style = MaterialTheme.typography.labelLarge, color = InkSoft)
        }
    }
}

@Composable
private fun Grimoire(data: QuestData, onBack: () -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Grimoire", style = MaterialTheme.typography.headlineMedium, color = InkDark)
                    Text(
                        "The characters that can answer a scene.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                TextButtonSmall("Back") { onBack() }
            }
        }
        SpellCategories.forEach { category ->
            val spells = data.spells.filter { it.category == category }
            if (spells.isNotEmpty()) {
                item {
                    SoftCard(Modifier.fillMaxWidth()) {
                        Column {
                            Text(category, style = MaterialTheme.typography.titleMedium, color = InkDark)
                            Spacer(Modifier.height(6.dp))
                            spells.chunked(6).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { spell ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(spell.character, fontSize = 26.sp, color = InkDark)
                                            Text(
                                                spell.family,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSoft,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextButtonSmall(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, shape = RoundedCornerShape(50)) { Text(label) }
}
