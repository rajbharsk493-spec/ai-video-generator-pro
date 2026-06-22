package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.example.R
import com.example.data.CinematicVideoEntity
import com.example.ui.MarketingViewModel
import com.example.ui.theme.*
import com.example.ui.viewModelScopeTriggerMock
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween

/**
 * A beautiful, feature-rich interactive Video Gallery component.
 * Allows filtering, searching, deleting, and loading completed cinematic videos.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoGalleryComponent(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val videos by viewModel.videos.collectAsState()
    
    // Search state
    var searchQuery by remember { mutableStateOf("") }
    
    // Filter state
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Veo", "Standard", "Completed"

    // Filter logic
    val filteredVideos = remember(videos, searchQuery, selectedFilter) {
        videos.filter { video ->
            // Search query filter
            val matchesSearch = video.prompt.contains(searchQuery, ignoreCase = true) || 
                                video.script.contains(searchQuery, ignoreCase = true) ||
                                video.selectedModel.contains(searchQuery, ignoreCase = true)
            
            // Type/Status filter
            val matchesFilter = when (selectedFilter) {
                "Veo" -> video.isVeo
                "Standard" -> !video.isVeo
                "Completed" -> video.status == "Completed"
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    // Stats calculations
    val totalVideos = videos.size
    val completedCount = videos.count { it.status == "Completed" }
    val veoCount = videos.count { it.isVeo }
    val averageLength = if (videos.isNotEmpty()) videos.map { it.videoLengthSec }.average().toInt() else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_gallery_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header with Dynamic Counters
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CyberTeal, CyberPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Gallery Icon",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Cinematic Video Catalog & Gallery",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextLight
                )
                Text(
                    text = "High-Fidelity Programmatic Assets ($completedCount Completed / $totalVideos Total)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        // Metrics Quick Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PolishLightPurp),
            border = BorderStroke(1.dp, BorderDark.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VEOMODELS", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontWeight = FontWeight.Bold)
                    Text("$veoCount Generated", style = MaterialTheme.typography.bodyMedium, color = CyberTeal, fontWeight = FontWeight.Black)
                }
                Box(modifier = Modifier.width(1.dp).height(24.dp).background(BorderDark))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL CLIPS", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontWeight = FontWeight.Bold)
                    Text("$totalVideos Assets", style = MaterialTheme.typography.bodyMedium, color = CyberPurple, fontWeight = FontWeight.Black)
                }
                Box(modifier = Modifier.width(1.dp).height(24.dp).background(BorderDark))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("AVG DURATION", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontWeight = FontWeight.Bold)
                    Text("${averageLength}s Render", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.Black)
                }
            }
        }

        // Search Prompt Box & Clean filters in card
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
            border = BorderStroke(1.dp, BorderDark),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Input to quickly locate specific marketing themes
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by prompt theme or model name...", color = TextMuted) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon", tint = TextMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search", tint = TextMuted)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gallery_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPurple,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                // Interactive Filters Selection Tags Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filters = listOf("All", "Veo", "Standard", "Completed")
                    filters.forEach { filter ->
                        val isSel = selectedFilter == filter
                        val filterColor = when (filter) {
                            "Veo" -> CyberTeal
                            "Completed" -> SuccessGreen
                            else -> CyberPurple
                        }
                        
                        Box(
                            modifier = Modifier
                                .clickable { selectedFilter = filter }
                                .background(
                                    color = if (isSel) filterColor else PolishLightPurp,
                                    shape = RoundedCornerShape(32.dp)
                                )
                                .border(
                                    BorderStroke(
                                        1.dp, 
                                        if (isSel) Color.Transparent else BorderDark.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(32.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("gallery_filter_tab_$filter")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (filter == "Completed") {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (isSel) Color.White else SuccessGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = filter,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Empty State Handler
        if (filteredVideos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PolishLightPurp)
                    .border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                    .testTag("gallery_empty_state"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Empty",
                        tint = TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (searchQuery.isNotEmpty()) "No video prompt matches your search query." else "No generated video assets found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            // High fidelity video cards layout
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                filteredVideos.forEach { item ->
                    key(item.id) {
                        VideoGalleryCard(
                            item = item,
                            onPlay = {
                                viewModel.generateStoryScript("", "", "") // trigger simple composition rebuild
                                viewModelScopeTriggerMock(viewModel, item)
                            },
                            onDelete = {
                                viewModel.deleteVideo(item.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Visual asset component for displaying each generated video inside the collection list
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun VideoGalleryCard(
    item: CinematicVideoEntity,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    var expandedDetails by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }

    // Computed card high-light active state (covers both Mouse hover and Mobile tap fallbacks)
    val cardActive = isHovered || expandedDetails

    // Premium interactive responsive animation states
    val scale by animateFloatAsState(
        targetValue = if (cardActive) 1.02f else 1.00f,
        animationSpec = tween(durationMillis = 200),
        label = "cardScale"
    )
    val translationY by animateDpAsState(
        targetValue = if (cardActive) (-5).dp else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "cardOffsetY"
    )
    val borderThickness by animateDpAsState(
        targetValue = if (cardActive) 2.dp else 1.dp,
        animationSpec = tween(durationMillis = 200),
        label = "borderWidth"
    )
    val borderColor by animateColorAsState(
        targetValue = if (cardActive) CyberTeal else BorderDark,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.translationY = translationY.toPx()
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .clickable {
                // Tapping or clicking toggles full expansion states natively
                expandedDetails = !expandedDetails
            }
            .testTag("gallery_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(borderThickness, borderColor)
    ) {
        Column {
            // Main Card Video Preview Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.Black)
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(id = R.drawable.img_veo_cover),
                    contentDescription = "Video Poster frame background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.6f)
                )

                // High-End Color Accent Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Engine Model Badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (item.isVeo) CyberTeal else CyberPurple,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (item.isVeo) "VEO AI 3.1" else item.selectedModel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    // Status Badge with dynamic feedback color
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (item.status) {
                                    "Completed" -> SuccessGreen
                                    "Quality Check" -> PolishLavContainer
                                    else -> PolishBlueContainer
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.status.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (item.status) {
                                "Completed" -> Color.White
                                "Quality Check" -> PolishAccentTextDark
                                else -> PolishBlueTextDark
                            }
                        )
                    }
                }

                // Interactive Overlays with pulsating spring play scale
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.status == "Completed") {
                        val playButtonScale by animateFloatAsState(
                            targetValue = if (cardActive) 1.2f else 1.0f,
                            animationSpec = tween(durationMillis = 200),
                            label = "playScale"
                        )
                        val playButtonAlpha by animateFloatAsState(
                            targetValue = if (cardActive) 1.0f else 0.7f,
                            animationSpec = tween(durationMillis = 200),
                            label = "playAlpha"
                        )
                        IconButton(
                            onClick = onPlay,
                            modifier = Modifier
                                .size(46.dp)
                                .graphicsLayer {
                                    scaleX = playButtonScale
                                    scaleY = playButtonScale
                                    alpha = playButtonAlpha
                                }
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(23.dp))
                                .testTag("gallery_play_btn_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Load Video clip to active workspace player",
                                tint = CyberTeal,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Format & Resolution label bottom left overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${item.aspectRatio} • ${item.resolution} • ${item.videoLengthSec}s",
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    if (cardActive) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(CyberTeal)
                        )
                    }
                }
            }

            // Info Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prompt Theme Spec",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.prompt.ifBlank { "Unprompted Script Template" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            maxLines = 2
                        )
                    }

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Expand/Collapse Details Button
                        IconButton(
                            onClick = { expandedDetails = !expandedDetails },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (expandedDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Toggle full details",
                                tint = if (cardActive) CyberTeal else TextMuted
                            )
                        }

                        // Secure Delete Asset Button
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("gallery_delete_btn_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete cinematic video preset",
                                tint = AlertOrange
                            )
                        }
                    }
                }

                // Secondary metadata info bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Host Voice",
                        tint = CyberPurple,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Vocalizer Preset: Male 1",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Music style",
                        tint = CyberTeal,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.musicGenre.ifBlank { "Prebuilt Music Track" },
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                // Interactive collapsible story logic script specs
                // Expands automatically when hovered or toggled via click
                AnimatedVisibility(
                    visible = cardActive,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .background(PolishLightPurp, RoundedCornerShape(12.dp))
                            .border(1.dp, BorderDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "AI GENERATED WORKSPACE STORYBOARD:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberPurple,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Text(
                            text = item.script,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLight,
                            lineHeight = 16.sp
                        )

                        HorizontalDivider(color = BorderDark.copy(alpha = 0.3f))

                        Text(
                            text = "PREVIEW VOICEOVER CODES:",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTeal,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = item.voiceoverText.ifBlank { "Voiceover text matches segment composition story script." },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        if (item.reRenderCount > 0) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "⚠️ Auto-corrected render adjustments active (Re-renders: ${item.reRenderCount})",
                                fontSize = 10.sp,
                                color = AlertOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
