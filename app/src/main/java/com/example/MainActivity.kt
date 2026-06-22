package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FirebaseSyncManager
import com.example.ui.AICinematicVideoCreatorScreen
import com.example.ui.MarketingWorkflowAutomationScreen
import com.example.ui.MarketingViewModel
import com.example.ui.UnifiedAnalyticsDashboardScreen
import com.example.ui.theme.DarkSlateDeep
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextLight

enum class AppTab {
    DASHBOARD, CINEMATIC, AUTOMATION
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseSyncManager.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MarketingViewModel = viewModel()
                var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkSlateDeep)
                        .safeDrawingPadding(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = "VidMarketingAI",
                                    fontWeight = FontWeight.Black,
                                    color = TextLight
                                )
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = DarkSlateDeep
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bottom_nav_bar"),
                            containerColor = Color(0xFFF3EDF7),
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = currentTab == AppTab.DASHBOARD,
                                onClick = { currentTab = AppTab.DASHBOARD },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                                label = { Text("Dashboard") },
                                modifier = Modifier.testTag("nav_dashboard_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.CINEMATIC,
                                onClick = { currentTab = AppTab.CINEMATIC },
                                icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Videos") },
                                label = { Text("AI Studio") },
                                modifier = Modifier.testTag("nav_cinematic_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.AUTOMATION,
                                onClick = { currentTab = AppTab.AUTOMATION },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "CRM") },
                                label = { Text("Funnel Setup") },
                                modifier = Modifier.testTag("nav_automation_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1D192B),
                                    selectedTextColor = Color(0xFF1D192B),
                                    indicatorColor = Color(0xFFE8DEF8),
                                    unselectedIconColor = Color(0xFF49454F),
                                    unselectedTextColor = Color(0xFF49454F)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { targetTab ->
                            when (targetTab) {
                                AppTab.DASHBOARD -> UnifiedAnalyticsDashboardScreen(
                                    viewModel = viewModel
                                )
                                AppTab.CINEMATIC -> AICinematicVideoCreatorScreen(
                                    viewModel = viewModel
                                )
                                AppTab.AUTOMATION -> MarketingWorkflowAutomationScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

