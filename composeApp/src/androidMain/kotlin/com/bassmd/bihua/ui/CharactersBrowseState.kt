package com.bassmd.bihua.ui

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * Browse state that must outlive the phone/wide shell swap. A phone turning
 * landscape crosses the 820 dp breakpoint and replaces the whole shell branch,
 * so remembering the search inside CharactersScreen would drop the query,
 * filters, and grid position. The holder lives in BihuaApp, above that branch.
 */
class CharactersBrowseState(
    val queryState: MutableState<String>,
    val filterState: MutableState<StatusFilter>,
    val levelFilterState: MutableState<String?>,
    val frequencyLimitState: MutableState<Int?>,
    val writingOnlyState: MutableState<Boolean>,
    val selectedIdState: MutableState<String?>,
    val selectedGlyphState: MutableState<String?>,
    val detailPushedState: MutableState<Boolean>,
    val gridState: LazyGridState,
)

@Composable
internal fun rememberCharactersBrowseState(resetKey: Any? = Unit): CharactersBrowseState {
    val query = rememberSaveable { mutableStateOf("") }
    val filter = rememberSaveable { mutableStateOf(StatusFilter.ALL) }
    val levelFilter = rememberSaveable { mutableStateOf<String?>(null) }
    val frequencyLimit = rememberSaveable { mutableStateOf<Int?>(null) }
    val writingOnly = rememberSaveable { mutableStateOf(false) }
    val selectedId = rememberSaveable { mutableStateOf<String?>(null) }
    val selectedGlyph = rememberSaveable { mutableStateOf<String?>(null) }
    val detailPushed = rememberSaveable { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    // Tap the active Characters tab to return to its root, as the other tabs do.
    // The state lives above the shell branch, so the reset has to be explicit.
    LaunchedEffect(resetKey) {
        query.value = ""
        filter.value = StatusFilter.ALL
        levelFilter.value = null
        frequencyLimit.value = null
        writingOnly.value = false
        selectedId.value = null
        selectedGlyph.value = null
        detailPushed.value = false
        // The first composition has no laid-out items yet; scrolling then can
        // throw. A real reset happens with the grid populated.
        if (gridState.layoutInfo.totalItemsCount > 0) {
            gridState.scrollToItem(0)
        }
    }
    return remember {
        CharactersBrowseState(
            queryState = query,
            filterState = filter,
            levelFilterState = levelFilter,
            frequencyLimitState = frequencyLimit,
            writingOnlyState = writingOnly,
            selectedIdState = selectedId,
            selectedGlyphState = selectedGlyph,
            detailPushedState = detailPushed,
            gridState = gridState,
        )
    }
}
