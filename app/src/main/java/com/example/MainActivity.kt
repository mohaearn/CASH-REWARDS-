package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ads.AdService
import com.example.ads.DisabledAdService
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.RewardsRepository
import com.example.model.NavTab
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsSubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferralHubScreen
import com.example.ui.screens.RewardsWalletScreen
import com.example.ui.screens.SurveysScreen
import com.example.ui.theme.CashRewardsTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.viewmodel.CloudRewardsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class OverlayRoute {
    None,
    ReferralHub,
    Notifications,
    AdminDashboard
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
                initialValue = Firebase.auth.currentUser
            )

            val user = currentUser
            if (user == null) {
                CashRewardsTheme(darkTheme = true) {
                    AuthScreen(onAuthSuccess = {})
                }
            } else {
                key(user.uid) {
                    val context = LocalContext.current
                    val credentialManager = remember { CredentialManager.create(context) }
                    val adService: AdService = remember { DisabledAdService() }
                    val db = remember(context) {
                        FirebaseFirestore.getInstance(
                            context.applicationContext.getString(R.string.firestore_database_id)
                        )
                    }
                    val repository = remember(db) { RewardsRepository(db) }
                    val viewModel: CloudRewardsViewModel = viewModel(
                        key = user.uid,
                        factory = viewModelFactory {
                            initializer {
                                CloudRewardsViewModel(
                                    repository = repository,
                                    currentUserId = user.uid,
                                    currentUserEmail = user.email.orEmpty(),
                                    currentDisplayName = user.displayName.orEmpty().ifBlank { "Moha Member" },
                                    isEmailVerified = user.isEmailVerified
                                )
                            }
                        }
                    )

                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    val snackbarHostState = remember { SnackbarHostState() }
                    val scope = rememberCoroutineScope()
                    val haptics = LocalHapticFeedback.current

                    LaunchedEffect(user.uid) {
                        viewModel.toastEvent.collect { msg ->
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(msg)
                        }
                    }

                    CashRewardsTheme(darkTheme = uiState.darkThemeEnabled) {
                        CashRewardsApp(
                            viewModel = viewModel,
                            adService = adService,
                            snackbarHostState = snackbarHostState,
                            onPerformHaptic = {
                                if (uiState.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onShowMessage = { msg ->
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun navIcon(tab: NavTab, selected: Boolean): ImageVector = when (tab) {
    NavTab.Home -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    NavTab.Surveys -> if (selected) Icons.Rounded.Poll else Icons.Outlined.Poll
    NavTab.Games -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    NavTab.Rewards -> if (selected) Icons.Rounded.CardGiftcard else Icons.Outlined.CardGiftcard
    NavTab.Profile -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

@Composable
private fun CashRewardsApp(
    viewModel: CloudRewardsViewModel,
    adService: AdService,
    snackbarHostState: SnackbarHostState,
    onPerformHaptic: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(NavTab.Home) }
    var overlayRoute by remember { mutableStateOf(OverlayRoute.None) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && overlayRoute == OverlayRoute.None) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    onPerformHaptic()
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = navIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = RewardGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && overlayRoute == OverlayRoute.None) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    onPerformHaptic()
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = navIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = RewardGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)

                    when (overlayRoute) {
                        OverlayRoute.ReferralHub -> {
                            ReferralHubScreen(
                                state = state,
                                onSimulateNewFriend = {
                                    onPerformHaptic()
                                    viewModel.addOrSimulateFriendReferral()
                                },
                                onSimulateFriendEarn = { referral ->
                                    onPerformHaptic()
                                    viewModel.simulateFriendEarn(referral)
                                },
                                onShowMessage = onShowMessage,
                                onBack = { overlayRoute = OverlayRoute.None },
                                modifier = contentModifier
                            )
                        }

                        OverlayRoute.Notifications -> {
                            NotificationsSubScreen(
                                notifications = state.notifications,
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onBack = { overlayRoute = OverlayRoute.None },
                                modifier = contentModifier
                            )
                        }

                        OverlayRoute.AdminDashboard -> {
                            AdminDashboardScreen(
                                state = state,
                                onSaveConfig = viewModel::adminSaveConfig,
                                onProcessWithdrawal = viewModel::adminProcessWithdrawal,
                                onCreateSurvey = viewModel::adminCreateSurvey,
                                onToggleSurveyActive = viewModel::adminToggleSurveyActive,
                                onBack = { overlayRoute = OverlayRoute.None },
                                modifier = contentModifier
                            )
                        }

                        OverlayRoute.None -> {
                            Crossfade(
                                targetState = currentTab,
                                modifier = contentModifier,
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    NavTab.Home -> HomeScreen(
                                        state = state,
                                        onNavigateTab = {
                                            onPerformHaptic()
                                            currentTab = it
                                        },
                                        onOpenNotifications = { overlayRoute = OverlayRoute.Notifications },
                                        onOpenReferralHub = { overlayRoute = OverlayRoute.ReferralHub },
                                        onOpenAdminDashboard = { overlayRoute = OverlayRoute.AdminDashboard },
                                        onClaimCheckIn = {
                                            onPerformHaptic()
                                            viewModel.claimDailyCheckIn()
                                        },
                                        onClaimTask = { taskId ->
                                            onPerformHaptic()
                                            viewModel.claimDailyTask(taskId)
                                        }
                                    )

                                    NavTab.Surveys -> SurveysScreen(
                                        state = state,
                                        onSaveSurveyProgress = viewModel::saveSurveyPartialProgress,
                                        onCompleteSurvey = { surveyId ->
                                            onPerformHaptic()
                                            viewModel.completeSurvey(surveyId)
                                        },
                                        adService = adService
                                    )

                                    NavTab.Games -> GamesScreen(
                                        state = state,
                                        onWheelReward = { pts ->
                                            onPerformHaptic()
                                            viewModel.recordWheelSpin(pts)
                                        },
                                        onBlitzFinished = { taps ->
                                            onPerformHaptic()
                                            viewModel.recordTapBlitzResult(taps)
                                        },
                                        onLuckyFlipWon = { pairs ->
                                            onPerformHaptic()
                                            viewModel.recordLuckyFlipWin(pairs)
                                        },
                                        onClaimChallenge = { chId ->
                                            onPerformHaptic()
                                            viewModel.claimGameChallenge(chId)
                                        },
                                        onShowMessage = onShowMessage,
                                        adService = adService
                                    )

                                    NavTab.Rewards -> RewardsWalletScreen(
                                        state = state,
                                        onSubmitWithdrawal = { method, destination, pointsCost, amountLabel, onSubmitted ->
                                            onPerformHaptic()
                                            viewModel.submitWithdrawal(
                                                method = method,
                                                destination = destination,
                                                pointsCost = pointsCost,
                                                amountLabel = amountLabel,
                                                onSubmitted = onSubmitted
                                            )
                                        },
                                        onShowMessage = onShowMessage
                                    )

                                    NavTab.Profile -> ProfileScreen(
                                        state = state,
                                        onOpenReferralHub = { overlayRoute = OverlayRoute.ReferralHub },
                                        onOpenNotifications = { overlayRoute = OverlayRoute.Notifications },
                                        onOpenAdminDashboard = { overlayRoute = OverlayRoute.AdminDashboard },
                                        onUpdateUserName = viewModel::updateUserName,
                                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                                        onToggleHaptics = viewModel::toggleHaptics,
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
