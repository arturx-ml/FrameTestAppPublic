package net.arturxdroid.frametestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.data.MediaType

data class CatalogUiState(
    val allContent: List<MediaContent> = emptyList(),
    val filteredContent: List<MediaContent> = emptyList(),
    val selectedType: MediaType? = null,
    val selectedYear: Int? = null,
    val showFavoritesOnly: Boolean = false,
    val availableYears: List<Int> = emptyList(),
    val isLoading: Boolean = true
)

class CatalogViewModel(
    private val mediaRepository: MediaRepository
) : ViewModel() {
    
    private val _selectedType = MutableStateFlow<MediaType?>(null)
    private val _selectedYear = MutableStateFlow<Int?>(null)
    private val _showFavoritesOnly = MutableStateFlow(false)
    
    val uiState: StateFlow<CatalogUiState> = combine(
        mediaRepository.getContentWithFavorites(100),
        _selectedType,
        _selectedYear,
        _showFavoritesOnly
    ) { allContent, selectedType, selectedYear, showFavoritesOnly ->
        
        val availableYears = allContent.map { it.year }.distinct().sorted().reversed()
        
        val filteredContent = allContent.filter { content ->
            val typeMatch = selectedType?.let { content.type == it } ?: true
            val yearMatch = selectedYear?.let { content.year == it } ?: true
            val favoriteMatch = if (showFavoritesOnly) content.isFavorite else true
            
            typeMatch && yearMatch && favoriteMatch
        }
        
        CatalogUiState(
            allContent = allContent,
            filteredContent = filteredContent,
            selectedType = selectedType,
            selectedYear = selectedYear,
            showFavoritesOnly = showFavoritesOnly,
            availableYears = availableYears,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState()
    )
    
    fun setTypeFilter(type: MediaType?) {
        _selectedType.value = type
    }
    
    fun setYearFilter(year: Int?) {
        _selectedYear.value = year
    }
    
    fun setFavoritesFilter(showFavoritesOnly: Boolean) {
        _showFavoritesOnly.value = showFavoritesOnly
    }
    
    fun toggleFavorite(mediaId: Int) {
        viewModelScope.launch {
            mediaRepository.toggleFavorite(mediaId)
        }
    }
    
    fun clearAllFilters() {
        _selectedType.value = null
        _selectedYear.value = null
        _showFavoritesOnly.value = false
    }
}
