package net.arturxdroid.frametestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaRepository

data class DetailUiState(
    val mediaContent: MediaContent? = null,
    val isLoading: Boolean = true
)

class DetailViewModel(
    private val mediaRepository: MediaRepository,
    private val mediaId: Int
) : ViewModel() {
    
    val uiState: StateFlow<DetailUiState> = mediaRepository
        .getMediaByIdWithFavorites(mediaId)
        .map { mediaContent ->
            DetailUiState(
                mediaContent = mediaContent,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailUiState()
        )
    
    fun toggleFavorite() {
        viewModelScope.launch {
            mediaRepository.toggleFavorite(mediaId)
        }
    }
}
