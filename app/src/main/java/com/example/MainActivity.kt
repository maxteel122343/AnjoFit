package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Conversation
import com.example.ui.AnjoFitViewModel
import com.example.ui.components.AngelMatchCelebrationOverlay
import com.example.ui.components.AuthBottomSheet
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CustomizeProfileScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GiftsDonationsScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrValidatorScreen
import com.example.ui.theme.AnjoFitTheme
import com.example.util.NotificationHelper
import kotlinx.coroutines.delay

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Feed("feed", "Início", Icons.Rounded.Home, Icons.Outlined.Home),
    Explore("explore", "Explorar", Icons.Rounded.Explore, Icons.Outlined.Explore),
    Post("post", "Postar", Icons.Rounded.Add, Icons.Rounded.Add),
    Messages("messages", "Mensagens", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    Profile("profile", "Perfil", Icons.Rounded.Person, Icons.Outlined.Person)
}

private sealed class OverlayScreen {
    data object None : OverlayScreen()
    data class Gifts(val recipientId: String? = null) : OverlayScreen()
    data object Premium : OverlayScreen()
    data object CustomizeProfile : OverlayScreen()
    data object QrValidator : OverlayScreen()
    data object Notifications : OverlayScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannels(this)
        setContent {
            val viewModel: AnjoFitViewModel = viewModel()
            AnjoFitAppRoot(viewModel)
        }
    }
}

@Composable
private fun AnjoFitAppRoot(viewModel: AnjoFitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(MainTab.Feed) }
    var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }
    var activeConversation by remember { mutableStateOf<Conversation?>(null) }
    var matchCelebrationName by remember { mutableStateOf<String?>(null) }
    var pendingMatchConversation by remember { mutableStateOf<Conversation?>(null) }

    LaunchedEffect(matchCelebrationName) {
        if (matchCelebrationName != null) {
            delay(1750)
            activeConversation = pendingMatchConversation
            matchCelebrationName = null
            pendingMatchConversation = null
            currentTab = MainTab.Messages
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val accentOverride = uiState.currentProfile?.themeColor ?: "purple"

    AnjoFitTheme(
        darkTheme = uiState.darkTheme,
        accentOverride = accentOverride
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp
            val showChrome = overlay is OverlayScreen.None

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.background,
                            tonalElevation = 4.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                if (tab == MainTab.Post) {
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Postar história",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(26.dp)
                                                    )
                                                }
                                            }
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                } else {
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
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
                    if (showChrome && isWideScreen) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.background) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = if (overlay is OverlayScreen.Gifts || overlay is OverlayScreen.None) 640.dp else 640.dp)
                        ) {
                            when (val active = overlay) {
                                is OverlayScreen.Gifts -> {
                                    GiftsDonationsScreen(
                                        uiState = uiState,
                                        recipientId = active.recipientId,
                                        onBack = {
                                            viewModel.clearPixResult()
                                            overlay = OverlayScreen.None
                                        },
                                        onCreatePix = { giftId, recId, instId, amount, msg ->
                                            viewModel.createPixDonation(giftId, recId, instId, amount, msg)
                                        },
                                        onDismissPixResult = { viewModel.clearPixResult() }
                                    )
                                }

                                is OverlayScreen.Premium -> {
                                    PremiumScreen(
                                        uiState = uiState,
                                        onBack = {
                                            viewModel.clearGeneratedPass()
                                            overlay = OverlayScreen.None
                                        },
                                        onSubscribe = { viewModel.subscribePremium() },
                                        onGeneratePass = { gymId -> viewModel.generateGymPass(gymId) },
                                        onDismissPass = { viewModel.clearGeneratedPass() }
                                    )
                                }

                                is OverlayScreen.CustomizeProfile -> {
                                    CustomizeProfileScreen(
                                        uiState = uiState,
                                        onBack = { overlay = OverlayScreen.None },
                                        onToggleHighlightMessage = { id, flag -> viewModel.toggleHighlightMessage(id, flag) },
                                        onSave = { layout, color, sections, avatar, cover ->
                                            viewModel.saveProfileCustomization(layout, color, sections, avatar, cover) {
                                                overlay = OverlayScreen.None
                                            }
                                        }
                                    )
                                }

                                is OverlayScreen.QrValidator -> {
                                    QrValidatorScreen(
                                        uiState = uiState,
                                        onBack = { overlay = OverlayScreen.None },
                                        onValidate = { gymId, code -> viewModel.validateGymPass(gymId, code) }
                                    )
                                }

                                is OverlayScreen.Notifications -> {
                                    NotificationsScreen(
                                        uiState = uiState,
                                        onBack = { overlay = OverlayScreen.None },
                                        onMarkRead = { id -> viewModel.markNotificationRead(id) }
                                    )
                                }

                                OverlayScreen.None -> {
                                    when (currentTab) {
                                        MainTab.Feed -> FeedScreen(
                                            uiState = uiState,
                                            onSelectCategory = { viewModel.loadPosts(it) },
                                            onSelectCity = { viewModel.updateCity(it) },
                                            onToggleTheme = { viewModel.toggleDarkTheme(it) },
                                            onOpenNotifications = { overlay = OverlayScreen.Notifications },
                                            onOpenExploreGyms = { currentTab = MainTab.Explore },
                                            onOpenPremium = { overlay = OverlayScreen.Premium },
                                            onOpenCreatePost = { currentTab = MainTab.Post },
                                            onRetry = { viewModel.loadPublicData() },
                                            onToggleReaction = { viewModel.toggleReaction(it) },
                                            onLoadComments = { viewModel.loadComments(it) },
                                            onSendComment = { postId, text -> viewModel.addComment(postId, text) },
                                            onCtaOfferHelp = { post ->
                                                viewModel.startConversationWith(post.authorId) { conv ->
                                                    pendingMatchConversation = conv
                                                    matchCelebrationName = post.profiles?.fullName?.substringBefore(" ") ?: "esta pessoa"
                                                }
                                            },
                                            onOpenGiftForPost = { post, _ ->
                                                overlay = OverlayScreen.Gifts(recipientId = post.authorId)
                                            }
                                        )

                                        MainTab.Explore -> ExploreScreen(
                                            uiState = uiState,
                                            onOpenPremium = { overlay = OverlayScreen.Premium },
                                            onOpenValidator = { overlay = OverlayScreen.QrValidator },
                                            onSelectGymForPass = { overlay = OverlayScreen.Premium },
                                            onRetryGyms = { viewModel.loadGyms() },
                                            onRetryRanking = { viewModel.loadRanking() }
                                        )

                                        MainTab.Post -> CreatePostScreen(
                                            uiState = uiState,
                                            onSubmitPost = { title, story, cat, secBadge, ctaLabel, ctaStyle, gymId, uri ->
                                                viewModel.createPost(title, story, cat, secBadge, ctaLabel, ctaStyle, gymId, uri) {
                                                    currentTab = MainTab.Feed
                                                }
                                            }
                                        )

                                        MainTab.Messages -> MessagesScreen(
                                            uiState = uiState,
                                            activeConversation = activeConversation,
                                            onSelectConversation = { activeConversation = it },
                                            onLoadMessages = { viewModel.loadMessages(it) },
                                            onSendMessage = { convId, text -> viewModel.sendMessage(convId, text) },
                                            onOpenGiftsForUser = { userId -> overlay = OverlayScreen.Gifts(recipientId = userId) },
                                            onScheduleMeetup = { otherId, gymName, address, lat, lng, shareLoc, iso ->
                                                viewModel.scheduleMeetup(otherId, null, gymName, address, lat, lng, shareLoc, iso) {}
                                            },
                                            onLoginClick = { viewModel.requireAuth {} }
                                        )

                                        MainTab.Profile -> ProfileScreen(
                                            uiState = uiState,
                                            onSwitchRole = { viewModel.switchRole(it) },
                                            onOpenCustomize = {
                                                viewModel.requireAuth { overlay = OverlayScreen.CustomizeProfile }
                                            },
                                            onOpenPremium = { overlay = OverlayScreen.Premium },
                                            onOpenGifts = { overlay = OverlayScreen.Gifts() },
                                            onToggleTheme = { viewModel.toggleDarkTheme(it) },
                                            onToggleHighlightMessage = { id, flag -> viewModel.toggleHighlightMessage(id, flag) },
                                            onLoginClick = { viewModel.requireAuth {} },
                                            onLogoutClick = { viewModel.signOut() }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.showAuthSheet) {
                AuthBottomSheet(
                    isLoading = uiState.authLoading,
                    errorMessage = uiState.authError,
                    onDismiss = { viewModel.dismissAuthSheet() },
                    onSignIn = { email, pass -> viewModel.signIn(email, pass) },
                    onSignUp = { name, email, pass -> viewModel.signUp(name, email, pass) }
                )
            }

            if (!uiState.onboardingDone) {
                OnboardingScreen(
                    onFinish = { viewModel.completeOnboarding() }
                )
            }

            AngelMatchCelebrationOverlay(
                visible = matchCelebrationName != null,
                personName = matchCelebrationName.orEmpty()
            )
        }
    }
}
