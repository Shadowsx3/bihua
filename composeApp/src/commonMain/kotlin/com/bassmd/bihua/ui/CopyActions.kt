package com.bassmd.bihua.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.Pinyin
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.ui.theme.InkSoft
import kotlinx.coroutines.delay

/** The exact text a copy action puts on the clipboard. Pure and tested. */
object ClipboardText {
    fun character(entry: CharacterEntry): String = entry.character

    fun reading(entry: CharacterEntry, numbers: Boolean): String =
        Pinyin.display(entry.reading, entry.mode, numbers)

    fun meaning(entry: CharacterEntry): String = entry.meaning

    /** A three-line card, for the "Copy all" choice. */
    fun card(entry: CharacterEntry, numbers: Boolean): String = buildList {
        add(entry.character)
        add(reading(entry, numbers))
        add(entry.meaning)
    }.filter { it.isNotBlank() }.joinToString("\n")

    fun word(word: WordContext): String = word.word

    fun wordReading(word: WordContext, mode: StudyMode, numbers: Boolean): String =
        Pinyin.display(word.reading, mode, numbers)

    fun wordMeaning(word: WordContext): String = word.meaning

    fun wordCard(word: WordContext, mode: StudyMode, numbers: Boolean): String = buildList {
        add(word.word)
        add(wordReading(word, mode, numbers))
        add(wordMeaning(word))
    }.filter { it.isNotBlank() }.joinToString("\n")
}

/** One choice in a copy menu. [label] is also the spoken label. */
data class CopyChoice(val label: String, val text: String)

/**
 * A small copy button with an accessible menu and a quiet inline confirmation.
 * It is only shown when the caller can really write to the clipboard.
 */
@Composable
fun CopyMenuButton(
    choices: List<CopyChoice>,
    onCopy: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
    copiedLabel: String = "Copied",
) {
    if (onCopy == null || choices.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1_600)
            copied = false
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        androidx.compose.foundation.layout.Box {
            IconButton(onClick = { open = true }) {
                Icon(
                    Icons.Rounded.ContentCopy,
                    contentDescription = "Copy",
                    tint = InkSoft,
                    modifier = Modifier.size(20.dp),
                )
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                choices.forEach { choice ->
                    DropdownMenuItem(
                        text = { Text(choice.label) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        onClick = {
                            open = false
                            onCopy(choice.text)
                            copied = true
                        },
                    )
                }
            }
        }
        if (copied) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = copiedLabel
                },
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    copiedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(2.dp))
            }
        }
    }
}
