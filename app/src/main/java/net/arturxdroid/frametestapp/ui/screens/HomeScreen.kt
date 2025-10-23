package net.arturxdroid.frametestapp.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import net.arturxdroid.frametestapp.R
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.ui.components.MediaCard
import net.arturxdroid.frametestapp.utils.getContentCountString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onMediaClick: (MediaContent) -> Unit = {},
    onNavigateToCatalog: () -> Unit = {}
) {
    val repository: MediaRepository = koinInject()
    val listTitles = remember { repository.getListTitles() }
    
    Log.d("HomeScreen", "Initializing HomeScreen with ${listTitles.size} lists")
    
    val expandedLists = remember { mutableStateMapOf<Int, Boolean>() }
    
    val listsContent = remember {
        mutableStateMapOf<Int, List<MediaContent>>().apply {
            listTitles.forEachIndexed { index, title ->
                this[index] = repository.generateRandomContent(20)
            }
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HomeAppBar(
            onNavigateToCatalog = onNavigateToCatalog
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            itemsIndexed(listTitles) { index, title ->
                MediaListSection(
                    title = title,
                    mediaList = listsContent[index] ?: emptyList(),
                    isExpanded = expandedLists[index] ?: false,
                    onShowMore = {
                        if (expandedLists[index] != true) {
                            // Add 10 more items
                            val currentList = listsContent[index] ?: emptyList()
                            val additionalItems = repository.generateRandomContent(10)
                            listsContent[index] = currentList + additionalItems
                            expandedLists[index] = true
                        }
                    },
                    onMediaClick = onMediaClick,
                    listIndex = index,
                    modifier = Modifier.testTag("media_list_section_$index")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeAppBar(
    modifier: Modifier = Modifier,
    onNavigateToCatalog: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.media_library),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    TextButton(
                        onClick = onNavigateToCatalog
                    ) {
                        Text(
                            text = stringResource(R.string.catalog),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
            
            // Subtitle
            Text(
                text = stringResource(R.string.subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun MediaListSection(
    title: String,
    mediaList: List<MediaContent>,
    isExpanded: Boolean,
    onShowMore: () -> Unit,
    onMediaClick: (MediaContent) -> Unit,
    listIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = getContentCountString(mediaList.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.testTag("media_list_$listIndex")
        ) {
            items(mediaList) { mediaContent ->
                MediaCard(
                    mediaContent = mediaContent,
                    onClick = { onMediaClick(mediaContent) },
                    modifier = Modifier.testTag("media_card_${mediaContent.id}")
                )
            }

            // Show More card (only if not expanded and we have exactly 20 items)
            if (!isExpanded && mediaList.size == 20) {
                item {
                    ShowMoreCard(onClick = onShowMore)
                }
            }
        }
    }
}

@Composable
private fun ShowMoreCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .height(240.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp,
            pressedElevation = 8.dp,
            hoveredElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.show_more),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Text(
                    text = stringResource(R.string.show_more),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = stringResource(R.string.additional_elements),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen()
    }
}
