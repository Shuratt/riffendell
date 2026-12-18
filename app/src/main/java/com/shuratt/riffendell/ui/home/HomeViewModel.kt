package com.shuratt.riffendell.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shuratt.riffendell.data.local.llm.ModelManager
import com.shuratt.riffendell.data.local.llm.ModelState
import com.shuratt.riffendell.data.network.ConnectivityObserver
import com.shuratt.riffendell.data.remote.service.LrcLibService
import com.shuratt.riffendell.data.remote.service.YouTubeOEmbedService
import com.shuratt.riffendell.domain.model.SongSheet
import com.shuratt.riffendell.domain.parser.TitleNormalizer
import com.shuratt.riffendell.domain.parser.YouTubeUrlParser
import com.shuratt.riffendell.domain.repository.SheetGeneratorGateway
import com.shuratt.riffendell.domain.repository.SheetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface GenerationStatus {
    data object Idle : GenerationStatus
    data class Loading(val step: String) : GenerationStatus
    data class Error(val message: String) : GenerationStatus
}

data class HomeUiState(
    val urlInput: String = "",
    val generationStatus: GenerationStatus = GenerationStatus.Idle,
    val modelState: ModelState = ModelState.NotInstalled,
    val isOnline: Boolean = true,
    val favorites: List<SongSheet> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sheetRepository: SheetRepository,
    private val oEmbedService: YouTubeOEmbedService,
    private val lrcLibService: LrcLibService,
    private val sheetGeneratorGateway: SheetGeneratorGateway,
    private val modelManager: ModelManager,
    connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val urlInput = MutableStateFlow("")
    private val generationStatus = MutableStateFlow<GenerationStatus>(GenerationStatus.Idle)

    val uiState: StateFlow<HomeUiState> = combine(
        urlInput,
        generationStatus,
        modelManager.state,
        connectivityObserver.isOnline,
        sheetRepository.observeFavorites(),
    ) { url, status, model, online, favorites ->
        HomeUiState(
            urlInput = url,
            generationStatus = status,
            modelState = model,
            isOnline = online,
            favorites = favorites,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onUrlChanged(value: String) {
        urlInput.value = value
        if (generationStatus.value is GenerationStatus.Error) {
            generationStatus.value = GenerationStatus.Idle
        }
    }

    fun importModel(uri: Uri) {
        viewModelScope.launch {
            modelManager.importModelFromUri(uri)
        }
    }

    fun deleteModel() {
        modelManager.deleteModel()
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            sheetRepository.toggleFavorite(songId)
        }
    }

    fun generateSheet(onSheetReady: (Long) -> Unit) {
        val rawUrl = urlInput.value.trim()
        val videoId = YouTubeUrlParser.extractVideoId(rawUrl)
        if (videoId == null) {
            generationStatus.value = GenerationStatus.Error("Inserisci un URL YouTube valido.")
            return
        }

        viewModelScope.launch {
            // Se già presente in locale (e non è una bozza di fallback rigenerabile online), apri subito anche offline
            val cached = sheetRepository.getByVideoId(videoId)
            val isFallbackDraft = cached?.chordProContent?.contains("Bozza (LLM non disponibile", ignoreCase = true) == true
            if (cached != null && (!isFallbackDraft || !uiState.value.isOnline)) {
                generationStatus.value = GenerationStatus.Idle
                onSheetReady(cached.id)
                return@launch
            }

            if (!uiState.value.isOnline) {
                generationStatus.value = GenerationStatus.Error("Connessione assente: impossibile generare un nuovo spartito.")
                return@launch
            }

            generationStatus.value = GenerationStatus.Loading("Recupero metadati YouTube…")
            val oEmbed = oEmbedService.fetchMetadata(videoId).getOrElse { err ->
                generationStatus.value = GenerationStatus.Error("Errore YouTube oEmbed: ${err.message}")
                return@launch
            }

            val normalized = TitleNormalizer.normalize(oEmbed.title, oEmbed.authorName)

            generationStatus.value = GenerationStatus.Loading("Ricerca testo su LRCLIB…")
            val lyrics = lrcLibService.fetchLyrics(normalized.artist, normalized.title).getOrElse { err ->
                generationStatus.value = GenerationStatus.Error(err.message ?: "Testo non trovato su LRCLIB.")
                return@launch
            }

            generationStatus.value = GenerationStatus.Loading("Annotazione accordi on-device…")
            val chordPro = sheetGeneratorGateway.generateChordPro(
                title = normalized.title,
                artist = normalized.artist,
                lyrics = lyrics,
            ).getOrElse { err ->
                generationStatus.value = GenerationStatus.Error("Errore generazione accordi: ${err.message}")
                return@launch
            }

            val id = sheetRepository.saveSheet(
                SongSheet(
                    id = cached?.id ?: 0L,
                    videoId = videoId,
                    title = normalized.title.ifBlank { oEmbed.title },
                    artist = normalized.artist.ifBlank { oEmbed.authorName },
                    thumbnailUrl = oEmbed.thumbnailUrl,
                    chordProContent = chordPro,
                    isFavorite = true,
                ),
            )
            generationStatus.value = GenerationStatus.Idle
            urlInput.value = ""
            onSheetReady(id)
        }
    }
}
