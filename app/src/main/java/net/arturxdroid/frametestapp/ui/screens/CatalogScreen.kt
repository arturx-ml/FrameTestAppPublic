package net.arturxdroid.frametestapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.data.MediaType
import net.arturxdroid.frametestapp.ui.components.MediaCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onMediaClick: (MediaContent) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val repository = remember { MediaRepository() }
    var allContent by remember { mutableStateOf(repository.generateRandomContent(100)) }
    
    var selectedType by remember { mutableStateOf<MediaType?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showTypeDropdown by remember { mutableStateOf(false) }
    var showYearDropdown by remember { mutableStateOf(false) }
    
    val availableYears = remember(allContent) {
        allContent.map { it.year }.distinct().sorted().reversed()
    }
    
    val filteredContent = remember(allContent, selectedType, selectedYear, showFavoritesOnly) {
        allContent.filter { content ->
            val typeMatch = selectedType?.let { content.type == it } ?: true
            val yearMatch = selectedYear?.let { content.year == it } ?: true
            val favoriteMatch = if (showFavoritesOnly) content.isFavorite else true
            
            typeMatch && yearMatch && favoriteMatch
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Каталог",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        FilterChip(
                            onClick = { showTypeDropdown = true },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedType?.displayName ?: "Тип контента",
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            selected = selectedType != null,
                            trailingIcon = if (selectedType != null) {
                                {
                                    IconButton(
                                        onClick = { selectedType = null },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Очистить",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            } else null
                        )
                        
                        DropdownMenu(
                            expanded = showTypeDropdown,
                            onDismissRequest = { showTypeDropdown = false }
                        ) {
                            MediaType.values().forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName) },
                                    onClick = {
                                        selectedType = type
                                        showTypeDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Box {
                        FilterChip(
                            onClick = { showYearDropdown = true },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedYear?.toString() ?: "Год выпуска",
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            selected = selectedYear != null,
                            trailingIcon = if (selectedYear != null) {
                                {
                                    IconButton(
                                        onClick = { selectedYear = null },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Очистить",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            } else null
                        )
                        
                        DropdownMenu(
                            expanded = showYearDropdown,
                            onDismissRequest = { showYearDropdown = false }
                        ) {
                            availableYears.forEach { year ->
                                DropdownMenuItem(
                                    text = { Text(year.toString()) },
                                    onClick = {
                                        selectedYear = year
                                        showYearDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Favorites Filter
                    FilterChip(
                        onClick = { showFavoritesOnly = !showFavoritesOnly },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Избранное",
                                    fontSize = 14.sp
                                )
                            }
                        },
                        selected = showFavoritesOnly
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Results count
                Text(
                    text = "Найдено: ${filteredContent.size} ${
                        when {
                            filteredContent.size % 10 == 1 && filteredContent.size % 100 != 11 -> "элемент"
                            filteredContent.size % 10 in 2..4 && filteredContent.size % 100 !in 12..14 -> "элемента"
                            else -> "элементов"
                        }
                    }",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        if (filteredContent.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Контент не найден",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Попробуйте изменить фильтры",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredContent) { mediaContent ->
                    MediaCard(
                        mediaContent = mediaContent,
                        onClick = { onMediaClick(mediaContent) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CatalogScreenPreview() {
    MaterialTheme {
        CatalogScreen()
    }
}
