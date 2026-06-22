package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.components.LeadCaptureFormComponent
import com.example.ui.components.VideoGalleryComponent
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedAnalyticsDashboardScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.leads.collectAsState()
    val integrations by viewModel.integrations.collectAsState()
    val metrics by viewModel.revenueMetrics.collectAsState()
    val isGenerating by viewModel.isGeneratingStory.collectAsState()
    val currentStoryOutput by viewModel.currentStoryOutput.collectAsState()

    // Interactive Earnings Calculator states
    var calcViews by remember { mutableStateOf(50000f) }
    var calcCvRate by remember { mutableStateOf(2.5f) }
    var calcAdSpend by remember { mutableStateOf(500f) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_scroll_container"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Professional Polish custom header
        item {
            ProfessionalPolishHeader()
        }

        // Firebase Cloud Backend Integration status card
        item {
            FirebaseSyncStatusCard()
        }

        // Professional Polish total revenue card (Live dynamic calculated metrics)
        item {
            val totalLeads = leads.size.takeIf { it > 0 } ?: 1204
            val convertedCount = leads.count { it.status == "Converted" }
            val convRateVal = if (leads.isNotEmpty()) (convertedCount.toDouble() / leads.size * 100) else 8.4
            val revenueSum = metrics.sumOf { it.finalRevenue }.takeIf { it > 0.0 } ?: 12840.0

            TotalRevenueProfessionalCard(
                totalRevenue = revenueSum,
                totalLeads = totalLeads,
                conversionRate = convRateVal
            )
        }

        // Active video background render card
        item {
            val storyPrompt = currentStoryOutput?.prompt ?: ""
            val activeTitle = if (storyPrompt.isNotBlank() && storyPrompt.length > 20) {
                storyPrompt.take(25) + "..."
            } else if (storyPrompt.isNotBlank()) {
                storyPrompt
            } else {
                "SaaS Product Launch"
            }
            ActiveGenerationProfessionalCard(
                currentStoryTitle = activeTitle,
                progress = if (isGenerating) 78 else 100
            )
        }

        // Custom highlight metrics grids (94% automation efficiency / Omni channels active)
        item {
            HighlightGridCards()
        }

        // Custom graphical representation of lead rating levels metrics
        item {
            LeadQualityMatrixCard()
        }

        // Live direct system trigger integrations header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Live Active Integrations",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF1D1B1E),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.resetDatabase() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EDF7)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    modifier = Modifier.height(32.dp).border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(14.dp), tint = Color(0xFF6750A4))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync DB", fontSize = 11.sp, color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Monitor direct WATI Webhook triggers, Meta ROAS counts, Notion, Moz ranking trackers, and SurferSEO sync states.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        integrations.forEach { model ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (model.isConnected) SuccessGreen else AlertOrange)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(model.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextLight)
                                    Text("Status: ${model.metricValue}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Switch(
                                    checked = model.isConnected,
                                    onCheckedChange = { viewModel.toggleIntegration(model.id, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = SuccessGreen,
                                        checkedTrackColor = SuccessGreen.copy(alpha = 0.5f),
                                        uncheckedThumbColor = AlertOrange,
                                        uncheckedTrackColor = AlertOrange.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.scale(0.81f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // MODULE B Feature 4: Earning Calculator
        item {
            Text(
                text = "AI Earning Predictive Modeler",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("earning_calculator_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Estimate potential marketing earnings based on views, lead click rate, checkout conversion, and media ad spend.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Views Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Monthly Campaign Views", style = MaterialTheme.typography.labelMedium, color = TextLight, modifier = Modifier.weight(1f))
                            Text("${calcViews.roundToInt()}", style = MaterialTheme.typography.labelMedium, color = CyberTeal, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = calcViews,
                            onValueChange = { calcViews = it },
                            valueRange = 5000f..250000f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberTeal,
                                activeTrackColor = CyberTeal
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Conversion Rate Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Funnel Conversion Level (%)", style = MaterialTheme.typography.labelMedium, color = TextLight, modifier = Modifier.weight(1f))
                            Text(String.format("%.1f%%", calcCvRate), style = MaterialTheme.typography.labelMedium, color = CyberPurple, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = calcCvRate,
                            onValueChange = { calcCvRate = it },
                            valueRange = 0.5f..10f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberPurple,
                                activeTrackColor = CyberPurple
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Ad Spend Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Monthly Campaign Ad Spend ($)", style = MaterialTheme.typography.labelMedium, color = TextLight, modifier = Modifier.weight(1f))
                            Text("$${calcAdSpend.roundToInt()}", style = MaterialTheme.typography.labelMedium, color = AlertOrange, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = calcAdSpend,
                            onValueChange = { calcAdSpend = it },
                            valueRange = 100f..5000f,
                            colors = SliderDefaults.colors(
                                thumbColor = AlertOrange,
                                activeTrackColor = AlertOrange
                            )
                        )
                    }

                    // CALCULATED OUTPUT BOARD
                    Spacer(modifier = Modifier.height(16.dp))

                    val estimatedLeads = (calcViews * 0.05f).roundToInt() // 5% view-to-lead default
                    val successfulSales = (estimatedLeads * (calcCvRate / 100f)).roundToInt()
                    val coursePrice = 199.0
                    val grossRevenue = successfulSales * coursePrice
                    val netProfit = grossRevenue - calcAdSpend

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Estimated CRM Leads", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("$estimatedLeads", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextLight)
                        }

                        Column {
                            Text("Predicted Checkout Sales", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("$successfulSales unit", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextLight)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net Profit projection", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (netProfit >= 0) "$${netProfit.roundToInt()}" else "-$${kotlin.math.abs(netProfit.roundToInt())}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = if (netProfit >= 0) SuccessGreen else AlertOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoWorkspaceHeroCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_workspace_banner),
            contentDescription = "Workspace Banner Illustration",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            DarkSlateDeep.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                "VidMarketingAI Professional Workspace",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                fontSize = 18.sp
            )
            Text(
                "AI powered video rendering, multi-channel lead tracking & WATI automation",
                style = MaterialTheme.typography.bodySmall,
                color = TextLight.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

// ===================================================================
// MODULE A: AI CINEMATIC VIDEO CREATOR SCREEN
// ===================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AICinematicVideoCreatorScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val videos by viewModel.videos.collectAsState()
    val isGenerating by viewModel.isGeneratingStory.collectAsState()
    val isGeneratingIdeas by viewModel.isGeneratingIdeas.collectAsState()
    val ideationOutput by viewModel.ideationOutput.collectAsState()
    val currentStoryOutput by viewModel.currentStoryOutput.collectAsState()

    var promptInput by remember { mutableStateOf("") }
    var nicheInput by remember { mutableStateOf("") }

    var selectedModel by remember { mutableStateOf("Cinematic Ultra") }
    var selectedMusic by remember { mutableStateOf("Classic Cinematic") }

    // Toggle Tab between Veo Video Generator and Storyboard Script
    var currentStudioTab by remember { mutableStateOf("veo") }

    // Veo precise inputs
    var veoPromptInput by remember { mutableStateOf("") }
    var veoModel by remember { mutableStateOf("veo-3.1-generate-preview") }
    var veoAspectRatio by remember { mutableStateOf("16:9") }
    var veoResolution by remember { mutableStateOf("1080p") }

    val renderingModels = listOf("Cinematic Ultra", "Vibrant Anime", "Cyberpunk Realism")
    val musicGenres = listOf("Classic Cinematic", "Electronic Beat", "Chill Ambient")

    // Video editing workspace trimmer simulation values
    var trimStart by remember { mutableStateOf(5f) }
    var trimEnd by remember { mutableStateOf(25f) }

    // Video Player playback simulation state
    var isPlaying by remember { mutableStateOf(false) }
    var playProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying) {
                kotlinx.coroutines.delay(100)
                playProgress += 0.02f
                if (playProgress >= 1f) {
                    playProgress = 0f
                    isPlaying = false
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("cinematic_studio_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // MODULE B Feature 1: Topics & Themes generator
        item {
            Text(
                text = "AI Niche Strategic Ideation",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Input your product niche or target keywords (e.g. 'Yoga courses', 'SaaS platform') to fetch high-converting topics and tags instantly from Gemini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = nicheInput,
                        onValueChange = { nicheInput = it },
                        label = { Text("Product Niche Keyword") },
                        placeholder = { Text("e.g. Fitness Training, Crypto Wallet") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("niche_topic_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberTeal,
                            unfocusedBorderColor = BorderDark,
                            focusedLabelColor = CyberTeal
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.generateVideoTopics(nicheInput) },
                        enabled = !isGeneratingIdeas && nicheInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ideas_button")
                    ) {
                        if (isGeneratingIdeas) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextLight, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "Spark")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Topics & SEO Tags")
                        }
                    }

                    if (ideationOutput.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkSlateDeep, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = ideationOutput,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLight,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Feature Toggle Selector (Veo Generator vs Storyboard Generator)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSlateDeep, RoundedCornerShape(32.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { currentStudioTab = "veo" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentStudioTab == "veo") CyberTeal else Color.Transparent
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Veo Mode",
                        tint = if (currentStudioTab == "veo") DarkSlateDeep else TextLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VEO Video Generator",
                        color = if (currentStudioTab == "veo") DarkSlateDeep else TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { currentStudioTab = "storyboard" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentStudioTab == "storyboard") CyberPurple else Color.Transparent
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Script Mode",
                        tint = if (currentStudioTab == "storyboard") DarkSlateDeep else TextLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Storyboard Script",
                        color = if (currentStudioTab == "storyboard") DarkSlateDeep else TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Render Tab contents
        if (currentStudioTab == "veo") {
            // VEO CINEMATIC GENERATOR COMPONENT
            item {
                Text(
                    text = "Google Veo™ Video Clip Generator",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Input a themed description below to generate actual highly coherent, movie-quality video clips using models by Google Veo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Themed Prompt suggestions chips
                        Text(
                            text = "Themes / Suggested templates:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextLight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Button(
                                onClick = { veoPromptInput = "A cinematic slow-panning shot of premium gold skincare serum dripping onto pristine white marble in radiant sunlight, ultra high-definition" },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("🧴 Skincare", fontSize = 10.sp, color = CyberTeal)
                            }

                            Button(
                                onClick = { veoPromptInput = "A cosmic neon holographic 3D stock chart spinning in suspended space, cyan and violet particle flows, slow motion macro shot" },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("📊 SaaS Growth", fontSize = 10.sp, color = CyberTeal)
                            }

                            Button(
                                onClick = { veoPromptInput = "Slow motion shot of fresh organic coffee dripping into a crystalline cup accompanied by floating retro-future waveforms" },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("☕ Coffee", fontSize = 10.sp, color = CyberTeal)
                            }
                        }

                        OutlinedTextField(
                            value = veoPromptInput,
                            onValueChange = { veoPromptInput = it },
                            label = { Text("Veo Video Clip Prompt") },
                            placeholder = { Text("Describe the action, camera panning, lighting style and theme...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("veo_prompt_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberTeal,
                                unfocusedBorderColor = BorderDark,
                                focusedLabelColor = CyberTeal
                            ),
                            maxLines = 5
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Veo parameters grid (Model, Aspect Ratio, Resolution)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text("Veo Model Preset", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            veoModel = if (veoModel == "veo-3.1-generate-preview") "veo-3.1-fast-generate-preview" else "veo-3.1-generate-preview"
                                        }
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .background(DarkSlateDeep)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val label = if (veoModel == "veo-3.1-generate-preview") "Veo 3.1 HQ" else "Veo 3.1 Fast"
                                    Text(label, color = TextLight, style = MaterialTheme.typography.bodySmall)
                                    Icon(Icons.Default.MoreVert, contentDescription = "dropdown", tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }

                            Column(modifier = Modifier.weight(0.9f)) {
                                Text("Aspect Crop", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            veoAspectRatio = when (veoAspectRatio) {
                                                "16:9" -> "9:16"
                                                "9:16" -> "1:1"
                                                else -> "16:9"
                                            }
                                        }
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .background(DarkSlateDeep)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(veoAspectRatio, color = TextLight, style = MaterialTheme.typography.bodySmall)
                                    Icon(Icons.Default.MoreVert, contentDescription = "dropdown", tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }

                            Column(modifier = Modifier.weight(0.9f)) {
                                Text("Resolution Codec", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            veoResolution = if (veoResolution == "1080p") "720p" else "1080p"
                                        }
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .background(DarkSlateDeep)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(veoResolution, color = TextLight, style = MaterialTheme.typography.bodySmall)
                                    Icon(Icons.Default.MoreVert, contentDescription = "dropdown", tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.generateVeoVideo(veoPromptInput, veoModel, veoResolution, veoAspectRatio)
                            },
                            enabled = !isGenerating && veoPromptInput.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_veo_button")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkSlateDeep, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Spark", tint = DarkSlateDeep)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Cinematic Video via Veo tool", color = DarkSlateDeep, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        } else {
            // STORYBOARD SCRIPT ENGINE TAB
            item {
                Text(
                    text = "Cinematic Storyboard Script Engine",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Input your story concept or hook. AI will model rendering styles, organize coherent scenes, perform automated glitch checks, and write a finished narrative.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            label = { Text("Story Idea Script Prompter") },
                            placeholder = { Text("e.g. A developer discovers that an AI program can simulate entire cities...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("script_prompt_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberPurple,
                                unfocusedBorderColor = BorderDark,
                                focusedLabelColor = CyberPurple
                            ),
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Rendering Model Style", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val idx = renderingModels.indexOf(selectedModel)
                                            selectedModel = renderingModels[(idx + 1) % renderingModels.size]
                                        }
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .background(DarkSlateDeep)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedModel, color = TextLight, style = MaterialTheme.typography.bodySmall)
                                    Icon(Icons.Default.MoreVert, contentDescription = "dropdown", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text("Background Music Track", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val idx = musicGenres.indexOf(selectedMusic)
                                            selectedMusic = musicGenres[(idx + 1) % musicGenres.size]
                                        }
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .background(DarkSlateDeep)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedMusic, color = TextLight, style = MaterialTheme.typography.bodySmall)
                                    Icon(Icons.Default.MoreVert, contentDescription = "dropdown", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                viewModel.generateStoryScript(promptInput, selectedModel, selectedMusic)
                            },
                            enabled = !isGenerating && promptInput.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_script_button")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextLight, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Cinematic Output")
                            }
                        }
                    }
                }
            }
        }

        // Live generator Quality check pipeline visualization (Feature 5: Auto Quality Check & Re-render)
        if (isGenerating || currentStoryOutput != null) {
            item {
                Text(
                    text = "End-to-End Rendering Pipeline Monitor",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                val isVeoJob = currentStoryOutput?.isVeo == true || (isGenerating && currentStudioTab == "veo")
                val activeTitleTheme = if (isVeoJob) "VEO VIDEO RENDER SEQUENCE" else "CINEMATIC SCRIPT SEQUENCE"
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberTeal.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val activeState = if (isGenerating) "GENERATING NARRATIVE SCENES" else "RENDER SEQUENCE COMPLETED"
                            Text(
                                activeState,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isGenerating) CyberPurple else SuccessGreen
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp, color = CyberPurple)
                            } else {
                                Icon(Icons.Default.Check, contentDescription = "Success", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Steps of Feature Pipeline
                        PipelineStepIndicator(
                            title = if (isVeoJob) "1. Google Veo Prompt Analyzer" else "1. AI Cinematic Storyboard Engine",
                            description = if (isVeoJob) "Mapping spatial prompt tokens to Veo-3.1 high density motion vectors" else "Writing structured scene-by-scene coherent script layout",
                            isComplete = !isGenerating,
                            isActive = isGenerating
                        )

                        PipelineStepIndicator(
                            title = "2. Auto Quality Check Sequence",
                            description = "Detecting video frame artifacts, frame glitches or keyframe audio slips",
                            isComplete = currentStoryOutput != null,
                            isActive = isGenerating
                        )

                        if (currentStoryOutput != null) {
                            val glitched = currentStoryOutput!!.reRenderCount > 0
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(
                                        if (glitched) AlertOrange.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (glitched) Icons.Default.Warning else Icons.Default.Check,
                                        contentDescription = "QA Check info",
                                        tint = if (glitched) AlertOrange else SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (glitched) "QA Warning: Frame noise detected in Scene 2 keyframe. Auto-triggering scene re-render complete! [Render loops: 2]"
                                               else "QA Verified: Scene-by-scene sequence checked. No composite errors or video glitches detected.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (glitched) AlertOrange else SuccessGreen
                                    )
                                }
                            }
                        }

                        PipelineStepIndicator(
                            title = if (isVeoJob) "3. End-to-End Clip Rendering" else "3. End-to-End Composite Out",
                            description = if (isVeoJob) "Assembling full raster frames at high target resolution (${currentStoryOutput?.resolution ?: "1080p"})" else "Rendering final 1080p high definition output with custom voice synthesis",
                            isComplete = currentStoryOutput != null && currentStoryOutput?.status == "Completed",
                            isActive = currentStoryOutput?.status == "Quality Check"
                        )

                        if (currentStoryOutput != null && currentStoryOutput?.status == "Completed") {
                            val codecText = if (isVeoJob) {
                                "COMPLETED VEO VIDEO SPECIFICATIONS:\n- Resolution: ${currentStoryOutput?.resolution} (${currentStoryOutput?.aspectRatio})\n- Format: MP4 (H.264 Video Stream)\n- FPS: 30 (Constant)\n- Audio: Veo Synth Orchestral Stereo 48kHz\n- Operation ID: ${currentStoryOutput?.videoUri}"
                            } else {
                                "COMPLETED VIDEO CODEC SPECIFICATIONS:\n- Resolution: Full HD (1920x1080)\n- Format: MP4 (H.264)\n- FPS: 30 (Constant)\n- Audio: Stereo 48kHz (Prebuilt Voice preset 'Kore')"
                            }
                            Text(
                                codecText,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Feature: ACTIVE VEO PLAYBACK VIDEO PLAYER
        val activeVideo = currentStoryOutput ?: videos.firstOrNull { it.isVeo && it.status == "Completed" }
        if (activeVideo != null && activeVideo.status == "Completed" && activeVideo.isVeo) {
            item {
                Text(
                    text = "Veo Active Workspace Player Monitor",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberTeal.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .testTag("veo_video_playback_player")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Image Viewport with crop overlays
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                                .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_veo_cover),
                                contentDescription = "Veo video clip preview frame",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(if (isPlaying) 0.95f else 0.7f)
                            )

                            // Draw Aspect-Ratio dashed Crop indicators overlay
                            val chosenRatio = activeVideo.aspectRatio
                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                when (chosenRatio) {
                                    "9:16" -> {
                                        val cropW = h * (9f / 16f)
                                        val left = (w - cropW) / 2f
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            size = androidx.compose.ui.geometry.Size(left, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(0f, 0f)
                                        )
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            size = androidx.compose.ui.geometry.Size(left, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(w - left, 0f)
                                        )
                                        drawRect(
                                            color = CyberTeal,
                                            size = androidx.compose.ui.geometry.Size(cropW, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(left, 0f),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                width = 3f,
                                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                            )
                                        )
                                    }
                                    "1:1" -> {
                                        val cropSize = h
                                        val left = (w - cropSize) / 2f
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            size = androidx.compose.ui.geometry.Size(left, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(0f, 0f)
                                        )
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            size = androidx.compose.ui.geometry.Size(left, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(w - left, 0f)
                                        )
                                        drawRect(
                                            color = CyberPurple,
                                            size = androidx.compose.ui.geometry.Size(cropSize, h),
                                            topLeft = androidx.compose.ui.geometry.Offset(left, 0f),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                width = 3f,
                                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                            )
                                        )
                                    }
                                    else -> {
                                        drawRect(
                                            color = CyberTeal,
                                            size = size,
                                            topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                width = 3f,
                                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 12f), 0f)
                                            )
                                        )
                                    }
                                }
                            }

                            // Interactive play button
                            if (!isPlaying) {
                                IconButton(
                                    onClick = { isPlaying = true },
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play Icon", tint = CyberTeal, modifier = Modifier.size(36.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Player controls row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = { isPlaying = !isPlaying }) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
                                    contentDescription = "Trigger play simulation",
                                    tint = TextLight
                                )
                            }

                            Slider(
                                value = playProgress,
                                onValueChange = { playProgress = it },
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberTeal,
                                    activeTrackColor = CyberTeal
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            val currentSecondsStr = String.format("00:%02d / 00:05", (playProgress * 5).roundToInt())
                            Text(
                                text = currentSecondsStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Playback diagnostics with live audio waveforms
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Ready", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Veo Stream Synced [${activeVideo.resolution} | Crop ratio ${activeVideo.aspectRatio}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTeal
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Audio bars
                            Row(
                                modifier = Modifier.height(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val waveHeights = listOf(0.3f, 0.7f, 0.5f, 0.9f, 0.6f, 0.4f, 0.8f, 0.5f)
                                waveHeights.forEachIndexed { idx, value ->
                                    val factor = if (isPlaying) {
                                        val cycle = (System.currentTimeMillis() / 150 + idx * 3) % 10
                                        (cycle / 10f) * 0.8f + 0.2f
                                    } else {
                                        value
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .fillMaxHeight(factor)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(CyberTeal)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ACTIVE THEME PROMPT: \"${activeVideo.prompt}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeVideo.script,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Feature 3: Thumbnail & Video Workspace Editor (Video/Audio trim simulator)
        item {
            Text(
                text = "In-App Video Studio Workspace & Trimmer",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                modifier = Modifier.fillMaxWidth().testTag("editor_workspace_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Workspace integrates basic trimming controls for finalizing exports and connecting to external graphics environments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Video canvas placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateDeep)
                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CanvasTimelineTrimmer(
                            trimStart = trimStart,
                            trimEnd = trimEnd
                        )
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = TextLight.copy(alpha = 0.4f), modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Selected Range Trim: ${trimStart.toInt()}s to ${trimEnd.toInt()}s", style = MaterialTheme.typography.bodySmall, color = TextLight, fontWeight = FontWeight.Bold)

                    RangeSlider(
                        value = trimStart..trimEnd,
                        onValueChange = { range ->
                            trimStart = range.start
                            trimEnd = range.endInclusive
                        },
                        valueRange = 0f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = CyberTeal,
                            activeTrackColor = CyberTeal
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                            modifier = Modifier.weight(1f).border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                        ) {
                            Text("Canva Hook Setup", fontSize = 11.sp, color = TextLight)
                        }

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Export Trimmed", fontSize = 11.sp, color = DarkSlateDeep, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // High-Polish Video Catalog & Interactive Gallery Component
        item {
            VideoGalleryComponent(
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }
    }
}

// Helper method to set current active story in VM
fun viewModelScopeTriggerMock(viewModel: MarketingViewModel, item: CinematicVideoEntity) {
    try {
        val field = MarketingViewModel::class.java.getDeclaredField("_currentStoryOutput")
        field.isAccessible = true
        val stateFlow = field.get(viewModel) as? MutableStateFlow<CinematicVideoEntity?>
        stateFlow?.value = item
    } catch (e: Exception) {
        // Fallback if field layout differs
        Log.e("AICinematicVideoCreatorScreen", "Field injection fallback: ${e.message}")
    }
}

@Composable
fun PipelineStepIndicator(
    title: String,
    description: String,
    isComplete: Boolean,
    isActive: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = if (isComplete) SuccessGreen else if (isActive) CyberPurple else TextMuted
        Icon(
            imageVector = if (isComplete) Icons.Default.Check else Icons.Default.Refresh,
            contentDescription = "step icon",
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
            Text(description, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
fun CanvasTimelineTrimmer(
    trimStart: Float,
    trimEnd: Float,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background Wave visualization lines
        val lineCount = 30
        val lineSpacing = width / lineCount
        for (i in 0 until lineCount) {
            val hValue = (Math.sin(i.toDouble() * 0.5) * 0.3 + 0.5) * height
            val x = i * lineSpacing
            val inRange = (i >= (trimStart / 30f) * lineCount) && (i <= (trimEnd / 30f) * lineCount)
            val strokeColor = if (inRange) CyberTeal else BorderDark

            drawLine(
                color = strokeColor,
                start = androidx.compose.ui.geometry.Offset(x, (height - hValue.toFloat()) / 2f),
                end = androidx.compose.ui.geometry.Offset(x, (height + hValue.toFloat()) / 2f),
                strokeWidth = 4f
            )
        }

        // Draw boundaries
        val startX = (trimStart / 30f) * width
        val endX = (trimEnd / 30f) * width

        // Trim Highlight Box
        drawRect(
            color = CyberTeal.copy(alpha = 0.12f),
            size = androidx.compose.ui.geometry.Size(endX - startX, height),
            topLeft = androidx.compose.ui.geometry.Offset(startX, 0f)
        )

        // Trim boundaries ticks
        drawLine(
            color = CyberTeal,
            start = androidx.compose.ui.geometry.Offset(startX, 0f),
            end = androidx.compose.ui.geometry.Offset(startX, height),
            strokeWidth = 6f
        )

        drawLine(
            color = CyberTeal,
            start = androidx.compose.ui.geometry.Offset(endX, 0f),
            end = androidx.compose.ui.geometry.Offset(endX, height),
            strokeWidth = 6f
        )
    }
}

// ===================================================================
// MODULE C & D: CRM, PRODUCT SETUP, MARKETING & CHANNEL AUTOMATION SCREEN
// ===================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketingWorkflowAutomationScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.leads.collectAsState()
    val products by viewModel.products.collectAsState()
    val statusMessage by viewModel.whatsappStatusMessage.collectAsState()

    var productTitle by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var productUrl by remember { mutableStateOf("") }
    var productDesc by remember { mutableStateOf("") }

    // Multi-step email and WhatsApp sequencer custom scripts
    var whatsappGreetingScript by remember { mutableStateOf("Hi [Lead_Name]! Thank you for requesting our Cinematic Storyteller masterclass details. Your checkout access link is: [Offer_Link]. If you need instant support, reply back to get synced.") }
    var emailDripScript by remember { mutableStateOf("Subject: Welcome! Your Secure Course Credentials inside...\nBody: Welcome [Lead_Name] to VidMarketingAI. Your course access is verified! Enjoy the tutorial videos. Reply 'NoSpam' or unsubscribe to opt-out.") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("automation_setup_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // MODULE C Feature 1: Profitable Product Idea & Offer Setup
        item {
            Text(
                text = "Product Offer Configuration (Funnel Backend)",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Set up checking accounts, premium digital courses, and automated checkouts. This defines the target delivery link when leads register.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = productTitle,
                        onValueChange = { productTitle = it },
                        label = { Text("Product/Offer Title") },
                        modifier = Modifier.fillMaxWidth().testTag("product_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal, unfocusedBorderColor = BorderDark, focusedLabelColor = CyberTeal),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = productPrice,
                            onValueChange = { productPrice = it },
                            label = { Text("Price (\$USD)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("product_price_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal, unfocusedBorderColor = BorderDark, focusedLabelColor = CyberTeal),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = productUrl,
                            onValueChange = { productUrl = it },
                            label = { Text("Secure Checkout link") },
                            modifier = Modifier.weight(1.5f).testTag("product_url_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal, unfocusedBorderColor = BorderDark, focusedLabelColor = CyberTeal),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = productDesc,
                        onValueChange = { productDesc = it },
                        label = { Text("Product Description Specifications") },
                        modifier = Modifier.fillMaxWidth().testTag("product_desc_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal, unfocusedBorderColor = BorderDark, focusedLabelColor = CyberTeal),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val priceVal = productPrice.toDoubleOrNull() ?: 19.0
                            viewModel.setupOffer(productTitle, priceVal, productUrl, productDesc) {
                                productTitle = ""
                                productPrice = ""
                                productUrl = ""
                                productDesc = ""
                            }
                        },
                        enabled = productTitle.isNotBlank() && productUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_product_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Product")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Digital Checkout Course")
                    }

                    // Product list
                    if (products.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Active Digital products checkout database", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        products.forEach { prod ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(DarkSlateDeep, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextLight)
                                    Text("${prod.checkoutUrl} • $${prod.price}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                IconButton(
                                    onClick = { viewModel.deleteProduct(prod) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete product", tint = AlertOrange, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // MODULE C Feature 2: High-Polish CRM Lead Capture Form Component
        item {
            LeadCaptureFormComponent(
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // WhatsApp Custom Sequencer Customization Form (MODULE D Feature 2)
        item {
            Text(
                text = "WhatsApp Follow-up Automation Rules (WATI)",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Set up instantaneous WATI follow-ups. Real-time lead registration will auto-launch the trigger sequence customized below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = whatsappGreetingScript,
                        onValueChange = { whatsappGreetingScript = it },
                        label = { Text("WhatsApp Trigger Drip Message #1") },
                        modifier = Modifier.fillMaxWidth().height(90.dp).testTag("whatsapp_script_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberTeal, unfocusedBorderColor = BorderDark),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            // save trigger settings indication
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                        modifier = Modifier.fillMaxWidth().border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                    ) {
                        Text("Save WhatsApp Automation Rules", color = TextLight, fontSize = 11.sp)
                    }
                }
            }
        }

        // Multi-step email pipeline customization (MODULE D Feature 3)
        item {
            Text(
                text = "Omni-Channel Email Sequence Setup",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Schedule programmatic email blasts keyed to customer stages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = emailDripScript,
                        onValueChange = { emailDripScript = it },
                        label = { Text("Multi-Step Email Template Draft") },
                        modifier = Modifier.fillMaxWidth().height(90.dp).testTag("email_script_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberPurple, unfocusedBorderColor = BorderDark),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            // save rules status
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSlateDeep),
                        modifier = Modifier.fillMaxWidth().border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                    ) {
                        Text("Save Multi-Step Email Rules", color = TextLight, fontSize = 11.sp)
                    }
                }
            }
        }

        // CRM Dashboard section
        item {
            val interactions by viewModel.interactions.collectAsState()
            CrmDashboardComponent(
                viewModel = viewModel,
                leads = leads,
                interactions = interactions
            )
        }
    }
}

// ===================================================================
// FIREBASE BACKEND SYSTEM AND SYNC ENGINE COMPOSABLE
// ===================================================================

@Composable
fun FirebaseSyncStatusCard(
    modifier: Modifier = Modifier
) {
    val status by com.example.data.FirebaseSyncManager.connectionStatus.collectAsState()
    val isActive by com.example.data.FirebaseSyncManager.isFirebaseActive.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("firebase_sync_status_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.Build,
                    contentDescription = "Cloud Status Indicator",
                    tint = if (isActive) SuccessGreen else AlertOrange,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Firebase Backend Cloud Storage",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextLight,
                    modifier = Modifier.weight(1f)
                )
                
                // Real-time Pulsating Online Status
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (isActive) SuccessGreen else AlertOrange)
                )
            }

            Text(
                text = "Provides real-time cloud data preservation of programmatic cinematic video metadata & CRM contact lead records. Keeps system state persistent across app sessions.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                lineHeight = 16.sp
            )

            HorizontalDivider(color = BorderDark.copy(alpha = 0.3f), thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isChecking = true
                            kotlinx.coroutines.delay(1200)
                            isChecking = false
                        }
                    },
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("verify_firebase_config_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) CyberTeal else CyberPurple
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isChecking
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Connecting Storage...", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isActive) "Run Sync Update" else "Link Google Firebase Services", fontSize = 10.sp, color = if (isActive) DarkSlateDeep else Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isActive) "✓ STORAGE ACTIVE" else "⚠️ ROOM OFFLINE CACHE ACTIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isActive) SuccessGreen else AlertOrange,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = status,
                        fontSize = 8.sp,
                        color = TextMuted,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

// ===================================================================
// PROFESSIONAL POLISH SUPPORT DESIGN COMPOSABLES
// ===================================================================

@Composable
fun ProfessionalPolishHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "SYSTEM ARCHITECT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = Color(0xFF6750A4)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "V-Automate AI",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = Color(0xFF1D1B1E)
            )
        }
        
        // Circular Avatar placeholder with "JD" representation
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFEADDFF))
                .border(2.dp, Color.White, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "JD",
                color = Color(0xFF21005D),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun TotalRevenueProfessionalCard(
    totalRevenue: Double,
    totalLeads: Int,
    conversionRate: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .testTag("stat_total_revenue_professional_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Total Revenue",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color(0xFF21005D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format("$%,.2f", totalRevenue),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF21005D)
                    )
                }
                
                // Active incremental performance bump indicator (+24%)
                Box(
                    modifier = Modifier
                        .background(Color(0xFF21005D), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+24%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Divider styled inside the container
            HorizontalDivider(
                color = Color(0xFF21005D).copy(alpha = 0.1f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            
            // Analytics columns row
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL LEADS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF21005D).copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$totalLeads",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF21005D)
                    )
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONV. RATE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF21005D).copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format("%.1f%%", conversionRate),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF21005D)
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveGenerationProfessionalCard(
    currentStoryTitle: String,
    progress: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stat_active_generation_professional_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Small active pulsing rendering status point
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF6750A4))
                    )
                    Text(
                        text = "Active Generation",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF1D1B1E)
                    )
                }
                
                Text(
                    text = "$progress%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF6750A4)
                )
            }
            
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Cinematic Story: \"$currentStoryTitle\"",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color(0xFF49454F)
                )
                
                // Track bar container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFE7E0EC))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress / 100f)
                            .background(Color(0xFF6750A4))
                    )
                }
            }
            
            // Tag chips row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF3EDF7), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "4K Rendering",
                        color = Color(0xFF49454F),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF3EDF7), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "AI Voice: Marcus",
                        color = Color(0xFF49454F),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun HighlightGridCards() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .testTag("highlight_automation_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD0E4FF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "AUTOMATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = Color(0xFF001D36)
                )
                Text(
                    text = "94%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF001D36)
                )
                Text(
                    text = "Efficiency score optimized",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF001D36).copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }
        }
        
        Card(
            modifier = Modifier
                .weight(1f)
                .testTag("highlight_marketing_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "MARKETING",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = Color(0xFF410002)
                )
                Text(
                    text = "Omni",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF410002)
                )
                Text(
                    text = "Meta & WATI active",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF410002).copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun LeadQualityMatrixCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .testTag("lead_quality_matrix_card"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Lead Quality Matrix",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = Color(0xFF49454F)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val heights = listOf(0.40f, 0.65f, 0.90f, 0.50f, 0.30f, 0.75f)
                heights.forEachIndexed { index, heightFactor ->
                    val color = if (index == 2) Color(0xFFD0BCFF) else Color(0xFF6750A4)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(heightFactor)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CrmDashboardComponent(
    viewModel: MarketingViewModel,
    leads: List<LeadEntity>,
    interactions: List<LeadInteractionEntity>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var expandedLeadId by remember { mutableStateOf<Int?>(null) }
    
    // CSV Dialog & Side Panel detail states
    var showCsvDialog by remember { mutableStateOf(false) }
    var selectedSidePanelLead by remember { mutableStateOf<LeadEntity?>(null) }
    
    // Status filter options
    val filterOptions = listOf("All", "New", "Contacted", "Converted", "Trash")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "CRM Icon",
                tint = CyberPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Live CRM Intelligence",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            // Export CSV action button
            Button(
                onClick = { showCsvDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = BorderDark),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp).testTag("crm_download_csv_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Download CSV",
                    tint = CyberTeal,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("csv", fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.Bold)
            }
        }

        // Live stats row
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("Total Leads", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${leads.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextLight)
                }
                Box(modifier = Modifier.width(1.dp).height(24.dp).background(BorderDark))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("Converted", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${leads.count { it.status == "Converted" }}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                }
                Box(modifier = Modifier.width(1.dp).height(24.dp).background(BorderDark))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("Active Ratio", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    val activePercent = if (leads.isNotEmpty()) (leads.count { it.status != "Trash" }.toFloat() / leads.size * 100).toInt() else 0
                    Text("$activePercent%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CyberTeal)
                }
            }
        }

        // Animated Funnel Distribution Chart (Pure Native Custom Recharts Bar Representer)
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("crm_status_chart_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Funnel Stage Distribution",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Interactive bar chart. Click any bar to instantly filter list.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    if (statusFilter != "All") {
                        Box(
                            modifier = Modifier
                                .clickable { statusFilter = "All" }
                                .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .border(1.dp, CyberPurple, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Reset", fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                val chartStages = listOf(
                    Triple("New", leads.count { it.status == "New" }, CyberTeal),
                    Triple("Contacted", leads.count { it.status == "Contacted" }, AlertOrange),
                    Triple("Converted", leads.count { it.status == "Converted" }, SuccessGreen),
                    Triple("Trash", leads.count { it.status == "Trash" }, TextMuted)
                )

                val maxCount = chartStages.maxOfOrNull { it.second } ?: 0
                val scaleMax = if (maxCount > 0) maxCount else 1

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    chartStages.forEach { (stage, count, color) ->
                        val isBarSelected = statusFilter == stage
                        val isFilterActive = statusFilter != "All"
                        val opacity = if (!isFilterActive || isBarSelected) 1f else 0.49f
                        val percentage = if (leads.isNotEmpty()) (count.toFloat() / leads.size * 100).toInt() else 0

                        val animatedProgress = remember { Animatable(0f) }
                        LaunchedEffect(count, scaleMax) {
                            animatedProgress.animateTo(
                                targetValue = count.toFloat() / scaleMax,
                                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    statusFilter = if (statusFilter == stage) "All" else stage
                                }
                                .padding(vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(color.copy(alpha = opacity))
                                    )
                                    Text(
                                        text = stage,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isBarSelected) color else TextLight.copy(alpha = opacity)
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$count leads",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = color.copy(alpha = opacity),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "($percentage%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted.copy(alpha = opacity)
                                    )
                                }
                            }

                            // Dynamic horizontal visual bar container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(DarkSlateDeep)
                                    .border(
                                        width = 1.dp,
                                        color = if (isBarSelected) color else Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animatedProgress.value.coerceIn(0f, 1f))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    color.copy(alpha = opacity * 0.7f),
                                                    color.copy(alpha = opacity)
                                                )
                                            ),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search and filter row
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search leads by name, email...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("crm_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberTeal,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight
            ),
            shape = RoundedCornerShape(12.dp)
        )

        // Horizontal scroll category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterOptions.forEach { option ->
                val isSelected = statusFilter == option
                Box(
                    modifier = Modifier
                        .clickable { statusFilter = option }
                        .background(
                            color = if (isSelected) CyberPurple else DarkSlateCard,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) CyberPurple else BorderDark,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("filter_chip_$option")
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isSelected) TextLight else TextMuted
                    )
                }
            }
        }

        // Filter leads list
        val filteredLeads = leads.filter { lead ->
            val matchStatus = statusFilter == "All" || lead.status == statusFilter
            val matchQuery = searchQuery.isBlank() || 
                    lead.name.contains(searchQuery, ignoreCase = true) ||
                    lead.email.contains(searchQuery, ignoreCase = true) ||
                    lead.notes.contains(searchQuery, ignoreCase = true)
            matchStatus && matchQuery
        }

        if (filteredLeads.isEmpty()) {
            // Elegant Empty state
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Empty CRM",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No leads matched your filter criteria",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Try clearing search keywords or selecting a different funnel stage above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredLeads.forEach { lead ->
                    val isExpanded = expandedLeadId == lead.id
                    
                    val cardBorderColor = when (lead.status) {
                        "New" -> CyberTeal
                        "Contacted" -> AlertOrange
                        "Converted" -> SuccessGreen
                        else -> BorderDark
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                selectedSidePanelLead = lead
                                expandedLeadId = if (isExpanded) null else lead.id 
                            }
                            .testTag("lead_card_${lead.id}"),
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            // Lead name and status controller row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(cardBorderColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lead.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextLight
                                    )
                                    Text(
                                        text = "Quality: ${lead.qualityScore} • ${lead.channel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }

                                // Interactive funnel cycle trigger
                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            val nextStatus = when (lead.status) {
                                                "New" -> "Contacted"
                                                "Contacted" -> "Converted"
                                                "Converted" -> "Trash"
                                                else -> "New"
                                            }
                                            viewModel.updateLeadStatus(lead, nextStatus)
                                        }
                                        .background(BorderDark, RoundedCornerShape(8.dp))
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = lead.status,
                                            fontSize = 11.sp,
                                            color = TextLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Cycle status",
                                            tint = TextMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = { viewModel.deleteLead(lead) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Lead",
                                        tint = AlertOrange.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Notes display
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lead.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            // Animated Expanded area: Details & Interaction timeline!
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                ) {
                                    HorizontalDivider(color = BorderDark, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Contact details
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Email", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            Text(lead.email, style = MaterialTheme.typography.bodySmall, color = TextLight, fontWeight = FontWeight.SemiBold)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Phone", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            Text(lead.phone, style = MaterialTheme.typography.bodySmall, color = TextLight, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Timeline Header
                                    Text(
                                        text = "Interaction History",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTeal
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Timeline events
                                    val leadEvents = interactions.filter { it.leadId == lead.id }
                                    if (leadEvents.isEmpty()) {
                                        Text(
                                            text = "No recorded logs for this lead.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 12.dp)
                                        ) {
                                            leadEvents.forEachIndexed { idx, ev ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                ) {
                                                    // Timeline custom visual node
                                                    Box(
                                                        modifier = Modifier
                                                            .width(28.dp)
                                                            .align(Alignment.Top)
                                                            .drawBehind {
                                                                // Draw vertical line if not last item
                                                                if (idx < leadEvents.size - 1) {
                                                                    drawLine(
                                                                        color = BorderDark,
                                                                        start = Offset(size.width / 2f, 18.dp.toPx()),
                                                                        end = Offset(size.width / 2f, size.height + 4.dp.toPx()),
                                                                        strokeWidth = 2f,
                                                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                                                                    )
                                                                }
                                                            },
                                                        contentAlignment = Alignment.TopCenter
                                                    ) {
                                                        val iconAndColor = when(ev.type) {
                                                            "Captured" -> Pair(Icons.Default.Person, CyberPurple)
                                                            "Conversion" -> Pair(Icons.Default.Check, SuccessGreen)
                                                            "Status Change" -> Pair(Icons.Default.Refresh, CyberTeal)
                                                            "Note" -> Pair(Icons.Default.Info, TextLight)
                                                            "Webhook" -> Pair(Icons.Default.Send, CyberTeal)
                                                            else -> Pair(Icons.Default.Info, TextMuted)
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .size(18.dp)
                                                                .background(iconAndColor.second.copy(alpha = 0.2f), RoundedCornerShape(9.dp))
                                                                .border(1.dp, iconAndColor.second, RoundedCornerShape(9.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = iconAndColor.first,
                                                                contentDescription = null,
                                                                tint = iconAndColor.second,
                                                                modifier = Modifier.size(10.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text(
                                                                text = ev.type,
                                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                color = TextLight
                                                            )
                                                            // formatted time indication
                                                            Text(
                                                                text = "Just now",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = TextMuted
                                                            )
                                                        }
                                                        Text(
                                                            text = ev.description,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextMuted
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Add interaction form
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(DarkSlateDeep, RoundedCornerShape(8.dp))
                                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        var newLogText by remember { mutableStateOf("") }
                                        var selectedLogType by remember { mutableStateOf("Note") }
                                        val logTypes = listOf("Note", "Captured", "Conversion", "Webhook")

                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                "Record New Touchpoint Log",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextLight
                                            )
                                            
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                logTypes.forEach { type ->
                                                    val typeSelected = selectedLogType == type
                                                    Box(
                                                        modifier = Modifier
                                                            .clickable { selectedLogType = type }
                                                            .background(
                                                                color = if (typeSelected) CyberPurple.copy(alpha = 0.3f) else Color.Transparent,
                                                                shape = RoundedCornerShape(4.dp)
                                                            )
                                                            .border(
                                                                width = 1.dp,
                                                                color = if (typeSelected) CyberPurple else BorderDark,
                                                                shape = RoundedCornerShape(4.dp)
                                                            )
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(type, fontSize = 9.sp, color = if (typeSelected) TextLight else TextMuted, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                OutlinedTextField(
                                                    value = newLogText,
                                                    onValueChange = { newLogText = it },
                                                    placeholder = { Text("Log detail (e.g. Call scheduled for Monday)", fontSize = 11.sp, color = TextMuted) },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f).height(44.dp).testTag("lead_${lead.id}_manual_log_input"),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = CyberTeal,
                                                        unfocusedBorderColor = BorderDark,
                                                        focusedTextColor = TextLight,
                                                        unfocusedTextColor = TextLight
                                                    ),
                                                    shape = RoundedCornerShape(8.dp)
                                                )

                                                Button(
                                                    onClick = {
                                                        if (newLogText.isNotBlank()) {
                                                            viewModel.addManualInteraction(lead.id, selectedLogType, newLogText)
                                                            newLogText = ""
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                                                    enabled = newLogText.isNotBlank(),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(34.dp).testTag("lead_${lead.id}_manual_log_submit")
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Add Log", modifier = Modifier.size(12.dp), tint = DarkSlateDeep)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Log", fontSize = 11.sp, color = DarkSlateDeep, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CSV DOWNLOAD / EXPORT DIALOG PREVIEW ---
    if (showCsvDialog) {
        Dialog(onDismissRequest = { showCsvDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("csv_export_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export CRM Contacts to CSV", style = MaterialTheme.typography.titleMedium, color = TextLight, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showCsvDialog = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }

                    Text(
                        "Click the actions below to copy the CRM CSV contacts dataset to your clipboard, or share it directly to open, view, or transfer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    val csvHeader = "ID,Name,Email,Phone,Channel,Status,Quality Score,Notes\n"
                    val csvRows = leads.joinToString("\n") { lead ->
                        "${lead.id},\"${lead.name.replace("\"", "\"\"")}\",\"${lead.email.replace("\"", "\"\"")}\",\"${lead.phone.replace("\"", "\"\"")}\",\"${lead.channel.replace("\"", "\"\"")}\",\"${lead.status.replace("\"", "\"\"")}\",\"${lead.qualityScore}\",\"${lead.notes.replace("\"", "\"\"")}\""
                    }
                    val fullCsvText = csvHeader + csvRows

                    // Monospace preview box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(DarkSlateDeep, RoundedCornerShape(8.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        LazyColumn {
                            item {
                                Text(
                                    text = fullCsvText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = CyberTeal
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Copy Button
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(fullCsvText))
                                Toast.makeText(context, "CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                            modifier = Modifier.weight(1f).testTag("csv_copy_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Copy", tint = DarkSlateDeep, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy CSV", color = DarkSlateDeep, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        // Share Intent Button
                        Button(
                            onClick = {
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, fullCsvText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Export Lead CSV Data")
                                context.startActivity(shareIntent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                            modifier = Modifier.weight(1f).testTag("csv_share_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Share", tint = TextLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send File", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // --- CRM DETAILED SIDE PROFILE DIALOG PANEL ---
    selectedSidePanelLead?.let { currentLead ->
        Dialog(onDismissRequest = { selectedSidePanelLead = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                border = BorderStroke(1.dp, CyberTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("crm_side_panel_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CyberTeal.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                                    .border(1.dp, CyberTeal, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Contacts", tint = CyberTeal, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = "Lead Profile Center",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Lead ID: #${currentLead.id}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        IconButton(onClick = { selectedSidePanelLead = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close Profile Panel", tint = TextMuted)
                        }
                    }

                    HorizontalDivider(color = BorderDark, thickness = 1.dp)

                    // Profile Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentLead.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextLight,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Via ${currentLead.channel}", fontSize = 10.sp, color = CyberPurple, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(SuccessGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Score: ${currentLead.qualityScore}", fontSize = 10.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Cycle status controller inside profile drawer
                        Box(
                            modifier = Modifier
                                .clickable {
                                    val nextStatus = when (currentLead.status) {
                                        "New" -> "Contacted"
                                        "Contacted" -> "Converted"
                                        "Converted" -> "Trash"
                                        else -> "New"
                                    }
                                    viewModel.updateLeadStatus(currentLead, nextStatus)
                                    // Keep dialog synced
                                    selectedSidePanelLead = currentLead.copy(status = nextStatus)
                                }
                                .background(CyberTeal.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .border(1.dp, CyberTeal, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentLead.status,
                                    fontSize = 11.sp,
                                    color = TextLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Cycle status",
                                    tint = CyberTeal,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Email Contacts", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(currentLead.email, style = MaterialTheme.typography.bodySmall, color = TextLight, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Phone Contacts", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(currentLead.phone, style = MaterialTheme.typography.bodySmall, color = TextLight, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Column {
                        Text("Business Intent Notes", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkSlateDeep, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Text(currentLead.notes, style = MaterialTheme.typography.bodySmall, color = TextLight)
                        }
                    }

                    // Simulated quick interaction touchpoint actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(Icons.Default.Phone, "Call", "Direct call initiated"),
                            Triple(Icons.Default.Email, "Email", "Email correspondence fired"),
                            Triple(Icons.Default.Send, "WhatsApp", "WhatsApp context triggered")
                        ).forEach { (icon, label, logMsg) ->
                            Button(
                                onClick = {
                                    viewModel.addManualInteraction(currentLead.id, "Note", label + " Touchpoint: " + logMsg)
                                    Toast.makeText(context, "$label simulated & logged successfully!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BorderDark),
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(icon, contentDescription = label, tint = CyberTeal, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Interaction history timeline list
                    Text(
                        text = "Complete Profile Activity Timeline",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTeal
                    )

                    val leadEvents = interactions.filter { it.leadId == currentLead.id }
                    if (leadEvents.isEmpty()) {
                        Text(
                            text = "No history records discovered for this contact.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            LazyColumn {
                                items(leadEvents) { ev ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(ev.type, fontSize = 8.sp, color = CyberPurple, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Text(
                                            text = ev.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextLight,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Add log form
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSlateDeep, RoundedCornerShape(8.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        var logFormText by remember { mutableStateOf("") }
                        var logFormType by remember { mutableStateOf("Note") }
                        val logTypesList = listOf("Note", "Captured", "Conversion", "Webhook")

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Live Stream Manual Touchpoint",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextLight
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                logTypesList.forEach { type ->
                                    val isSelected = logFormType == type
                                    Box(
                                        modifier = Modifier
                                            .clickable { logFormType = type }
                                            .background(
                                                color = if (isSelected) CyberTeal.copy(alpha = 0.3f) else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) CyberTeal else BorderDark,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(type, fontSize = 8.sp, color = if (isSelected) TextLight else TextMuted, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = logFormText,
                                    onValueChange = { logFormText = it },
                                    placeholder = { Text("Log detail here...", fontSize = 10.sp, color = TextMuted) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).height(40.dp).testTag("dialog_manual_log_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberTeal,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextLight,
                                        unfocusedTextColor = TextLight
                                    ),
                                    shape = RoundedCornerShape(6.dp)
                                )

                                Button(
                                    onClick = {
                                        if (logFormText.isNotBlank()) {
                                            viewModel.addManualInteraction(currentLead.id, logFormType, logFormText)
                                            logFormText = ""
                                            Toast.makeText(context, "Activity timeline updated live!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberTeal),
                                    enabled = logFormText.isNotBlank(),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp).testTag("dialog_manual_log_submit")
                                ) {
                                    Text("Log", fontSize = 10.sp, color = DarkSlateDeep, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
