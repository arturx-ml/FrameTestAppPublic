package net.arturxdroid.frametestapp.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import net.arturxdroid.frametestapp.R
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaType
import net.arturxdroid.frametestapp.utils.getDisplayName

@SuppressLint("DefaultLocale")
@Composable
fun MediaCard(
    mediaContent: MediaContent,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1.0f,
        animationSpec = tween(durationMillis = 200),
        label = "scale"
    )
    
    val borderColor = if (isFocused) {
        when (mediaContent.type) {
            is MediaType.Movie -> MaterialTheme.colorScheme.error
            is MediaType.Cartoon -> MaterialTheme.colorScheme.tertiary
            is MediaType.Documentary -> MaterialTheme.colorScheme.primary
        }
    } else {
        Color.Transparent
    }
    
    Card(
        modifier = modifier
            .width(160.dp)
            .height(240.dp)
            .scale(scale)
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .focusable()
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isFocused) 8.dp else 6.dp,
            pressedElevation = 10.dp,
            hoveredElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(mediaContent.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = mediaContent.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.8f)
                            ),
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )
            
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                color = when (mediaContent.type) {
                    is MediaType.Movie -> MaterialTheme.colorScheme.error
                    is MediaType.Cartoon -> MaterialTheme.colorScheme.tertiary
                    is MediaType.Documentary -> MaterialTheme.colorScheme.primary
                },
                shadowElevation = 2.dp
            ) {
                Text(
                    text = mediaContent.type.getDisplayName(),
                    color = when (mediaContent.type) {
                        is MediaType.Movie -> MaterialTheme.colorScheme.onError
                        is MediaType.Cartoon -> MaterialTheme.colorScheme.onTertiary
                        is MediaType.Documentary -> MaterialTheme.colorScheme.onPrimary
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.star_rating),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = String.format("%.1f", mediaContent.rating),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = mediaContent.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mediaContent.year.toString(),
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MediaCardPreview() {
    MaterialTheme {
        MediaCard(
            mediaContent = MediaContent(
                id = 1,
                title = "Звездные войны: Новая надежда",
                description = "Эпическое космическое приключение",
                imageUrl = "https://picsum.photos/300/450?random=1",
                type = MediaType.Movie,
                year = 1977,
                rating = 4.5f
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MediaCardCartoonPreview() {
    MaterialTheme {
        MediaCard(
            mediaContent = MediaContent(
                id = 2,
                title = "Холодное сердце",
                description = "Волшебная история о сестрах",
                imageUrl = "https://picsum.photos/300/450?random=2",
                type = MediaType.Cartoon,
                year = 2013,
                rating = 4.8f
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MediaCardDocumentaryPreview() {
    MaterialTheme {
        MediaCard(
            mediaContent = MediaContent(
                id = 3,
                title = "Планета Земля",
                description = "Удивительный мир природы",
                imageUrl = "https://picsum.photos/300/450?random=3",
                type = MediaType.Documentary,
                year = 2006,
                rating = 4.9f
            )
        )
    }
}
