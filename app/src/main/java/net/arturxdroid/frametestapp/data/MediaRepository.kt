package net.arturxdroid.frametestapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

class MediaRepository(
    private val favoritesDataSource: FavoritesDataSource,
    private val localDataSource: LocalDataSource
) {
    
    private var nextId = 1
    private val generatedContent = mutableMapOf<Int, MediaContent>()
    
    fun generateRandomContent(count: Int): List<MediaContent> {
        val allMovies = localDataSource.getAllContent()
        return (1..count).map { index ->
            val id = nextId++
            val movieData = allMovies[(id - 1) % allMovies.size]
            val type = when {
                movieData in localDataSource.getAllMovies() -> MediaType.Movie
                movieData in localDataSource.getAllCartoons() -> MediaType.Cartoon
                else -> MediaType.Documentary
            }
            
            val content = MediaContent(
                id = id,
                title = movieData.title,
                description = movieData.description,
                imageUrl = movieData.imageUrl,
                type = type,
                year = movieData.year,
                rating = movieData.rating,
                isFavorite = false // Will be set by favorites flow
            )
            
            // Store the generated content for later retrieval
            generatedContent[id] = content
            content
        }
    }
    
    fun getListTitles(): List<String> {
        return localDataSource.getListTitles()
    }
    
    fun getMediaById(id: Int): MediaContent? {
        // First try to get from generated content
        generatedContent[id]?.let { return it }
        
        // Fallback to generating content if not found (for backwards compatibility)
        val allMovies = localDataSource.getAllContent()
        val movieData = allMovies.getOrNull((id - 1) % allMovies.size) ?: return null
        
        val type = when {
            movieData in localDataSource.getAllMovies() -> MediaType.Movie
            movieData in localDataSource.getAllCartoons() -> MediaType.Cartoon
            else -> MediaType.Documentary
        }
        
        val content = MediaContent(
            id = id,
            title = movieData.title,
            description = movieData.description,
            imageUrl = movieData.imageUrl,
            type = type,
            year = movieData.year,
            rating = movieData.rating,
            isFavorite = false // Will be set by favorites flow
        )
        
        // Store for future retrieval
        generatedContent[id] = content
        return content
    }
    
    // Favorites management
    suspend fun toggleFavorite(mediaId: Int) {
        favoritesDataSource.toggleFavorite(mediaId)
    }
    
    suspend fun addFavorite(mediaId: Int) {
        favoritesDataSource.addFavorite(mediaId)
    }
    
    suspend fun removeFavorite(mediaId: Int) {
        favoritesDataSource.removeFavorite(mediaId)
    }
    
    // Get content with favorites status
    fun getContentWithFavorites(count: Int): Flow<List<MediaContent>> {
        return combine(
            flow { emit(generateRandomContent(count)) },
            favoritesDataSource.favoritesFlow
        ) { content, favorites ->
            content.map { mediaContent ->
                mediaContent.copy(isFavorite = favorites.contains(mediaContent.id.toString()))
            }
        }
    }
    
    fun getMediaByIdWithFavorites(id: Int): Flow<MediaContent?> {
        return combine(
            flow { emit(getMediaById(id)) },
            favoritesDataSource.favoritesFlow
        ) { mediaContent, favorites ->
            mediaContent?.copy(isFavorite = favorites.contains(id.toString()))
        }
    }
}
