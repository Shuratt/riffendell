package com.shuratt.riffendell.ui.sheet

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.shuratt.riffendell.data.network.ConnectivityObserver
import com.shuratt.riffendell.domain.model.ChordVoicing
import com.shuratt.riffendell.domain.model.SheetSection
import com.shuratt.riffendell.domain.model.SongSheet
import com.shuratt.riffendell.domain.parser.ChordProParser
import com.shuratt.riffendell.domain.repository.ChordDictionaryRepository
import com.shuratt.riffendell.domain.repository.SheetRepository
import com.shuratt.riffendell.ui.navigation.SheetRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SheetUiState(
    val isLoading: Boolean = true,
    val sheet: SongSheet? = null,
    val sections: List<SheetSection> = emptyList(),
    val uniqueChords: List<String> = emptyList(),
    val voicings: Map<String, ChordVoicing> = emptyMap(),
    val isOnline: Boolean = true,
)

@HiltViewModel
class SheetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sheetRepository: SheetRepository,
    private val chordDictionaryRepository: ChordDictionaryRepository,
    connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<SheetRoute>()

    val uiState: StateFlow<SheetUiState> = combine(
        sheetRepository.observeSheet(route.songId).map { sheet ->
            if (sheet == null) {
                Triple<SongSheet?, List<SheetSection>, Pair<List<String>, Map<String, ChordVoicing>>>(
                    null,
                    emptyList(),
                    emptyList<String>() to emptyMap(),
                )
            } else {
                val parsed = ChordProParser.parse(sheet.chordProContent)
                val voicings = chordDictionaryRepository.getVoicings(parsed.uniqueChords)
                Triple(sheet, parsed.sections, parsed.uniqueChords to voicings)
            }
        },
        connectivityObserver.isOnline,
    ) { (sheet, sections, chordsPair), online ->
        SheetUiState(
            isLoading = false,
            sheet = sheet,
            sections = sections,
            uniqueChords = chordsPair.first,
            voicings = chordsPair.second,
            isOnline = online,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SheetUiState(),
    )

    fun toggleFavorite() {
        viewModelScope.launch {
            sheetRepository.toggleFavorite(route.songId)
        }
    }
}
