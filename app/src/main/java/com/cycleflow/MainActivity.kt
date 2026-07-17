package com.cycleflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import com.cycleflow.ad.AdManager
import com.cycleflow.network.TokenManager
import com.cycleflow.ui.components.FeedbackType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cycleflow.data.model.*
import com.cycleflow.data.repository.SyncSummary
import com.cycleflow.ui.components.*
import com.cycleflow.ui.navigation.Screen
import com.cycleflow.ui.screens.AiChatScreen
import com.cycleflow.ui.screens.*
import com.cycleflow.ui.theme.CycleFlowTheme
import com.cycleflow.util.DateUtils
import com.cycleflow.viewmodel.CycleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AdManager.loadAppOpenAd(this)

        setContent {
            val viewModel: CycleViewModel = viewModel()
            CycleFlowTheme(darkTheme = false) {
                AppEntryFlow(viewModel)
            }
        }
    }
}

@Composable
fun AppEntryFlow(viewModel: CycleViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val authLoading by viewModel.authLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val showOnboarding by viewModel.showOnboarding.collectAsState()
    var showSplash by remember { mutableStateOf(true) }

    when {
        showSplash -> SplashScreen(
            onSplashComplete = {
                showSplash = false
                viewModel.completeSplash()
            }
        )
        !isLoggedIn -> {
            var showRegister by remember { mutableStateOf(false) }
            if (showRegister) {
                RegisterScreen(
                    onRegister = { email, password -> viewModel.register(email, password) },
                    onNavigateToLogin = { showRegister = false; viewModel.clearAuthError() },
                    isLoading = authLoading,
                    errorMessage = authError
                )
            } else {
                LoginScreen(
                    onLogin = { email, password -> viewModel.login(email, password) },
                    onNavigateToRegister = { showRegister = true; viewModel.clearAuthError() },
                    isLoading = authLoading,
                    errorMessage = authError
                )
            }
        }
        showOnboarding -> OnboardingScreen(
            onComplete = {
                viewModel.completeOnboarding()
            }
        )
        else -> {
            val profile by viewModel.userProfile.collectAsState()
            val showPin = profile?.pinEnabled == true
            var pinVerified by remember { mutableStateOf(!showPin) }

            if (pinVerified) {
                CycleFlowMain(viewModel)
            } else {
                PinSetupScreen(
                    mode = PinMode.VERIFY,
                    currentPin = "",
                    onPinSet = {},
                    onPinVerified = { pin ->
                        viewModel.verifyPin(pin) { pinVerified = true }
                    },
                    onBack = {},
                    onDismiss = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleFlowMain(viewModel: CycleViewModel) {
    val navController = rememberNavController()
    val showLogSheet by viewModel.showLogSheet.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sync state
    val isOnline by viewModel.isOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val pendingSyncCount by viewModel.pendingSyncCount.collectAsState()
    val lastSyncResult by viewModel.lastSyncResult.collectAsState()
    val showSyncInfoModal by viewModel.showSyncInfoModal.collectAsState()

    val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }

    // Trigger interstitial on navigation changes
    LaunchedEffect(currentRoute) {
        if (currentRoute != null && currentRoute != Screen.Home.route) {
            viewModel.onNavigated()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SyncStatusBanner(
            isOnline = isOnline,
            isSyncing = isSyncing,
            pendingCount = pendingSyncCount,
            lastSyncResult = lastSyncResult,
            onSyncTap = { viewModel.triggerSync() },
            onInfoTap = { viewModel.showSyncInfo() }
        )

        Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    val currentDestination = navBackStackEntry?.destination

                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == screen.route
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon
                                    else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            },
                            selected = selected,
                            onClick = {
                                if (screen.route != currentRoute) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToTrack = {
                        navController.navigate(Screen.Track.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true; restoreState = true
                        }
                    },
                    onNavigateToTools = {
                        navController.navigate(Screen.Tools.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true; restoreState = true
                        }
                    }
                )
            }
            composable(Screen.Tools.route) {
                ToolsScreen(viewModel = viewModel)
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(viewModel = viewModel)
            }
            composable(Screen.Track.route) {
                TrackScreen(viewModel = viewModel)
            }
            composable(Screen.Insights.route) {
                InsightsScreen(viewModel = viewModel)
            }
            composable(Screen.AiChat.route) {
                AiChatScreen(
                    messages = viewModel.chatMessages.collectAsState().value,
                    isThinking = viewModel.isAiThinking.collectAsState().value,
                    onSendMessage = { viewModel.sendAiMessage(it) },
                    onSuggestionTap = { viewModel.sendAiMessage(it) },
                    onClearChat = { viewModel.clearChat() },
                    onWatchAdForPoints = { viewModel.showAiRewardedAd() }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = viewModel)
            }
        }
    }
}

    // Sync Info Modal
    if (showSyncInfoModal) {
        SyncInfoModal(
            isOnline = isOnline,
            isSyncing = isSyncing,
            pendingCount = pendingSyncCount,
            lastSyncResult = lastSyncResult,
            onDismiss = { viewModel.dismissSyncInfo() },
            onSyncNow = { viewModel.triggerSync() }
        )
    }

    // ---- MODALS ----

    // Log Bottom Sheet
    if (showLogSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideLogSheet() },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LogBottomSheetContent(viewModel)
        }
    }

    // Achievement Modal
    val achievement by viewModel.showAchievement.collectAsState()
    achievement?.let { badge ->
        AchievementModal(badge = badge, onDismiss = { viewModel.dismissAchievement() })
    }

    // Streak Modal
    val streak by viewModel.showStreak.collectAsState()
    if (streak > 0 && streak % 7 == 0) {
        StreakModal(streak = streak, onDismiss = { viewModel.dismissStreak() })
    }

    // Level Up Modal
    val levelUp by viewModel.showLevelUp.collectAsState()
    levelUp?.let { level ->
        LevelUpModal(level = level.level, title = level.title, points = level.pointsRequired,
            onDismiss = { viewModel.dismissLevelUp() })
    }

    // Notification Center
    val showNotifCenter by viewModel.showNotificationCenter.collectAsState()
    if (showNotifCenter) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideNotificationCenter() },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            NotificationCenter(viewModel = viewModel, onDismiss = { viewModel.hideNotificationCenter() })
        }
    }

    // PIN Setup Modal
    val pinMode by viewModel.showPinSetup.collectAsState()
    pinMode?.let { mode ->
        ModalBottomSheet(
            onDismissRequest = {
                if (mode != PinMode.VERIFY) viewModel.hidePinSetup()
            },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            PinSetupScreen(
                mode = mode,
                currentPin = "",
                onPinSet = { pin -> viewModel.setPin(pin) },
                onPinVerified = { pin ->
                    when (mode) {
                        PinMode.DISABLE -> viewModel.verifyPin(pin) { viewModel.disablePin() }
                        PinMode.CHANGE -> viewModel.verifyPin(pin) {
                            viewModel.hidePinSetup()
                            viewModel.showPinSetup(PinMode.SET)
                        }
                        else -> viewModel.verifyPin(pin) { viewModel.hidePinSetup() }
                    }
                },
                onBack = { viewModel.hidePinSetup() },
                onDismiss = { if (mode != PinMode.VERIFY) viewModel.hidePinSetup() }
            )
        }
    }

    // Feedback Modal
    val feedback by viewModel.feedback.collectAsState()
    feedback?.let { (title, msg, type) ->
        FeedbackModal(type = type, title = title, message = msg, onDismiss = { viewModel.dismissFeedback() })
    }

    // Confirm Modal
    val confirm by viewModel.showConfirmModal.collectAsState()
    confirm?.let { (title, msg) ->
        ConfirmModal(title = title, message = msg, onConfirm = { viewModel.confirmAction() },
            onDismiss = { viewModel.dismissConfirm() })
    }

    // Security Modal
    val security by viewModel.showSecurityModal.collectAsState()
    security?.let { (title, msg) ->
        SecurityModal(title = title, message = msg, onDismiss = { viewModel.dismissSecurityModal() })
    }

    // Interstitial Ad
    val showInterstitial by viewModel.showInterstitialAd.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(showInterstitial) {
        if (showInterstitial) {
            val activity = LocalContext.current as? ComponentActivity
            if (activity != null) {
                AdManager.loadInterstitialAd(activity)
                delay(2000)
                val shown = AdManager.showInterstitialAd(activity)
                if (!shown) {
                    viewModel.dismissInterstitial()
                }
            }
        }
    }

    // Rewarded Ad Prompt
    val showRewarded by viewModel.showRewardedPrompt.collectAsState()
    if (showRewarded) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissRewardedPrompt() },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Earn Bonus Points", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Watch a short ad to earn +25 points toward your next level!")
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.dismissRewardedPrompt()
                    val activity = LocalContext.current as? ComponentActivity
                    if (activity != null) {
                        AdManager.loadRewardedAd(activity)
                        scope.launch {
                            delay(2000)
                            AdManager.showRewardedAd(activity,
                                onEarned = { amount -> viewModel.onRewardedEarned(amount) },
                                onFailed = { viewModel.showFeedback("Ad Not Ready", "Please try again later.", FeedbackType.ERROR) }
                            )
                        }
                    }
                }) { Text("Watch Ad") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissRewardedPrompt() }) {
                    Text("Later")
                }
            }
        )
    }

    // Rewarded Interstitial Ad Prompt
    val showRewardedInterstitial by viewModel.showRewardedInterstitialPrompt.collectAsState()
    if (showRewardedInterstitial) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissRewardedInterstitialPrompt() },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Premium Bonus!", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Watch a premium full-screen ad to earn +50 points toward your next level!")
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.dismissRewardedInterstitialPrompt()
                    val activity = LocalContext.current as? ComponentActivity
                    if (activity != null) {
                        AdManager.loadRewardedInterstitialAd(activity)
                        scope.launch {
                            delay(2000)
                            AdManager.showRewardedInterstitialAd(activity,
                                onEarned = { amount -> viewModel.onRewardedInterstitialEarned(amount) },
                                onFailed = { viewModel.showFeedback("Ad Not Ready", "Please try again later.", FeedbackType.ERROR) }
                            )
                        }
                    }
                }) { Text("Watch Premium Ad") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissRewardedInterstitialPrompt() }) {
                    Text("Later")
                }
            }
        )
    }
}

@Composable
fun LogBottomSheetContent(viewModel: CycleViewModel) {
    val today = DateUtils.today()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Period", "Symptom", "Mood")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Quick Log",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowLevel.entries.filter { it != FlowLevel.NONE }.forEach { level ->
                        val color = when (level) {
                            FlowLevel.LIGHT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            FlowLevel.MEDIUM -> MaterialTheme.colorScheme.primary
                            FlowLevel.HEAVY -> MaterialTheme.colorScheme.primary
                            FlowLevel.VERY_HEAVY -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {
                            Button(
                                onClick = { viewModel.logPeriodWithGamification(today, level, "") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.2f)),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Text(level.name, style = MaterialTheme.typography.labelMedium, color = color)
                            }
                        }
                    }
                }
            }
            1 -> {
                val commonSymptoms = listOf(SymptomType.CRAMP, SymptomType.HEADACHE, SymptomType.FATIGUE, SymptomType.BLOATING)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    commonSymptoms.forEach { symptom ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.logSymptomWithGamification(today, symptom, 3) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Text(symptom.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            2 -> {
                val quickMoods = listOf(MoodType.HAPPY, MoodType.CALM, MoodType.TIRED, MoodType.ANXIOUS)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickMoods.forEach { mood ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {
                            FilledTonalButton(
                                onClick = { viewModel.logMoodWithGamification(today, mood) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                Text(mood.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = { viewModel.hideLogSheet() },
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        ) { Text("Done") }
    }
}
