package net.arturxdroid.frametestapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import net.arturxdroid.frametestapp.R
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaType
import net.arturxdroid.frametestapp.utils.getDisplayName

// Custom pause icon
@Composable
private fun PauseIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(20.dp)
                    .background(tint, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(20.dp)
                    .background(tint, RoundedCornerShape(2.dp))
            )
        }
    }
}

// Custom fullscreen icon
@Composable
private fun FullscreenIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    isExit: Boolean = false
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(Color.Transparent)
        ) {
            // Corner brackets
            if (!isExit) {
                // Top-left corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(6.dp)
                        .background(
                            tint,
                            RoundedCornerShape(
                                topStart = 2.dp,
                                bottomEnd = 1.dp
                            )
                        )
                )
                // Top-right corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(6.dp)
                        .background(
                            tint,
                            RoundedCornerShape(
                                topEnd = 2.dp,
                                bottomStart = 1.dp
                            )
                        )
                )
                // Bottom-left corner
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(6.dp)
                        .background(
                            tint,
                            RoundedCornerShape(
                                bottomStart = 2.dp,
                                topEnd = 1.dp
                            )
                        )
                )
                // Bottom-right corner
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(6.dp)
                        .background(
                            tint,
                            RoundedCornerShape(
                                bottomEnd = 2.dp,
                                topStart = 1.dp
                            )
                        )
                )
            } else {
                // Exit fullscreen - smaller inner corners
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(10.dp)
                        .background(Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(3.dp)
                            .background(tint, RoundedCornerShape(1.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(3.dp)
                            .background(tint, RoundedCornerShape(1.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(3.dp)
                            .background(tint, RoundedCornerShape(1.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(3.dp)
                            .background(tint, RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerScreen(
    mediaContent: MediaContent,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var currentTime by remember { mutableStateOf(0f) }
    var duration by remember { mutableStateOf(100f) }
    var isFullscreen by remember { mutableStateOf(true) }
    
    // Auto-hide controls after 3 seconds
    LaunchedEffect(showControls) {
        if (showControls && isPlaying) {
            delay(3000)
            showControls = false
        }
    }
    
    // Simulate video progress
    LaunchedEffect(isPlaying) {
        while (isPlaying && currentTime < duration) {
            delay(1000)
            currentTime += 1f
        }
        if (currentTime >= duration) {
            isPlaying = false
            currentTime = 0f
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls }
    ) {
        // Video placeholder with poster
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(mediaContent.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = mediaContent.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // Dark overlay when paused
        if (!isPlaying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )
        }
        
        // Play/Pause button in center
        AnimatedVisibility(
            visible = showControls || !isPlaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            IconButton(
                onClick = { 
                    isPlaying = !isPlaying
                    if (isPlaying) showControls = false
                },
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Color.Black.copy(alpha = 0.6f),
                        CircleShape
                    )
            ) {
                if (isPlaying) {
                    PauseIcon(
                        modifier = Modifier.size(40.dp),
                        tint = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
        
        // Top controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.8f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column {
                        Text(
                            text = mediaContent.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${mediaContent.type.getDisplayName()} • ${mediaContent.year}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }
                
                Row {
                    IconButton(onClick = { /* Volume control */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    IconButton(onClick = { isFullscreen = !isFullscreen }) {
                        FullscreenIcon(
                            modifier = Modifier.size(24.dp),
                            tint = Color.White,
                            isExit = isFullscreen
                        )
                    }
                }
            }
        }
        
        // Bottom controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                // Seek controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { 
                            currentTime = maxOf(0f, currentTime - 10f)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.rewind_10_seconds),
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(32.dp))
                    
                    IconButton(
                        onClick = { 
                            isPlaying = !isPlaying
                            if (isPlaying) showControls = false
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                CircleShape
                            )
                    ) {
                        if (isPlaying) {
                            PauseIcon(
                                modifier = Modifier.size(32.dp),
                                tint = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.play),
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(32.dp))
                    
                    IconButton(
                        onClick = { 
                            currentTime = minOf(duration, currentTime + 10f)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.forward_10_seconds),
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Progress bar
                Column {
                    Slider(
                        value = currentTime,
                        onValueChange = { currentTime = it },
                        valueRange = 0f..duration,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(currentTime),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatTime(duration),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(seconds: Float): String {
    val totalSeconds = seconds.toInt()
    val minutes = totalSeconds / 60
    val remainingSeconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, remainingSeconds)
}

@Preview(showBackground = true)
@Composable
fun PlayerScreenPreview() {
    MaterialTheme {
        PlayerScreen(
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
