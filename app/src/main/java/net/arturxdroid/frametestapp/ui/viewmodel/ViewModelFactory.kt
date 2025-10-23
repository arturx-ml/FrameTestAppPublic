package net.arturxdroid.frametestapp.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import net.arturxdroid.frametestapp.data.FavoritesDataSource
import net.arturxdroid.frametestapp.data.MediaRepository

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    
    private val favoritesDataSource by lazy { FavoritesDataSource(context) }
    private val mediaRepository by lazy { MediaRepository(favoritesDataSource) }
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            CatalogViewModel::class.java -> CatalogViewModel(mediaRepository) as T
            DetailViewModel::class.java -> throw IllegalArgumentException("DetailViewModel requires mediaId parameter")
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
    
    fun createDetailViewModel(mediaId: Int): DetailViewModel {
        return DetailViewModel(mediaRepository, mediaId)
    }
}
