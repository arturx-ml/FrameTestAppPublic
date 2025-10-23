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

sealed class MediaType(
    val displayName: String,
    val shortName: String
) {
    object Movie : MediaType("Фильм", "Ф")
    object Cartoon : MediaType("Мультфильм", "М") 
    object Documentary : MediaType("Документальный", "Д")
    
    companion object {
        fun values(): List<MediaType> = listOf(Movie, Cartoon, Documentary)
        
        fun random(): MediaType = values().random()
    }
}
