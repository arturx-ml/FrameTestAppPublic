package net.arturxdroid.frametestapp.data

data class MediaContent(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String,
    val type: MediaType,
    val year: Int,
    val rating: Float,
    val isFavorite: Boolean = false
)

sealed class MediaType {
    object Movie : MediaType()
    object Cartoon : MediaType() 
    object Documentary : MediaType()
    
    companion object {
        fun values(): List<MediaType> = listOf(Movie, Cartoon, Documentary)
        
        fun random(): MediaType = values().random()
    }
}
