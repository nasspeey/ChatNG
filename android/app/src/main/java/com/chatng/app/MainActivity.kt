package com.chatng.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chatng.app.data.model.NotificationSettings
import com.chatng.app.data.model.PrivacySettings
import com.chatng.app.ui.screens.AboutChatNgScreen
import com.chatng.app.ui.screens.ChatConversationScreen
import com.chatng.app.ui.screens.CreateAccountScreen
import com.chatng.app.ui.screens.FriendRequestsScreen
import com.chatng.app.ui.screens.MainHomeScreen
import com.chatng.app.ui.screens.NotificationsScreen
import com.chatng.app.ui.screens.OnboardingScreen
import com.chatng.app.ui.screens.PrivacySettingsScreen
import com.chatng.app.ui.screens.SettingsScreen
import com.chatng.app.ui.screens.SignInScreen
import com.chatng.app.ui.screens.SplashScreen
import com.chatng.app.ui.theme.ChatNgTheme
import com.chatng.app.ui.viewmodel.AppRoute
import com.chatng.app.ui.viewmodel.ChatNgViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatNgApp()
        }
    }
}

@Composable
fun ChatNgApp(vm: ChatNgViewModel = viewModel()) {
    ChatNgTheme(darkTheme = vm.isDarkMode) {
        when (vm.currentRoute) {
            AppRoute.SPLASH -> SplashScreen()

            AppRoute.ONBOARDING -> OnboardingScreen(
                onFinish = { vm.completeOnboarding() }
            )

            AppRoute.SIGN_IN -> SignInScreen(
                isLoading = vm.isLoading,
                errorMessage = vm.errorMessage,
                infoMessage = vm.infoMessage,
                serverUrl = vm.serverUrl,
                serverCheckResult = vm.serverCheckResult,
                onSignIn = { email, password -> vm.signIn(email, password) },
                onSocialSignIn = { provider -> vm.socialSignIn(provider) },
                onForgotPassword = { email -> vm.forgotPassword(email) },
                onUpdateServerUrl = { vm.updateServerUrl(it) },
                onTestServerConnection = { vm.testServerConnection(it) },
                onClearServerCheck = { vm.clearServerCheck() },
                onGoToCreateAccount = { vm.navigate(AppRoute.CREATE_ACCOUNT) },
                onBack = { vm.navigate(AppRoute.ONBOARDING) }
            )

            AppRoute.CREATE_ACCOUNT -> {
                BackHandler { vm.navigate(AppRoute.SIGN_IN) }
                CreateAccountScreen(
                    isLoading = vm.isLoading,
                    errorMessage = vm.errorMessage,
                    onCreateAccount = { name, email, password -> vm.register(name, email, password) },
                    onSocialSignIn = { provider -> vm.socialSignIn(provider) },
                    onGoToSignIn = { vm.navigate(AppRoute.SIGN_IN) },
                    onBack = { vm.navigate(AppRoute.SIGN_IN) }
                )
            }

            AppRoute.MAIN_HOME -> MainHomeScreen(
                activeTab = vm.activeTab,
                currentUser = vm.currentUser,
                chats = vm.chats,
                discoverGroups = vm.discoverGroups,
                friends = vm.friends,
                searchUsers = vm.searchUsers,
                incomingRequestsCount = vm.incomingRequests.size,
                stories = vm.stories,
                onlineUserIds = vm.onlineUserIds,
                typingByChat = vm.typingByChat,
                onSelectTab = { vm.selectTab(it) },
                onOpenChat = { vm.openChat(it) },
                onStartChatWithUser = { vm.startDirectChatWithUser(it) },
                onOpenFriendRequests = { vm.navigate(AppRoute.FRIEND_REQUESTS) },
                onOpenSettings = { vm.navigate(AppRoute.SETTINGS) },
                onSearchUsers = { vm.searchAllUsers(it) },
                onLoadFriends = { vm.loadFriends(it) },
                onSendFriendRequest = { vm.sendFriendRequest(it) },
                onCreateGroup = { name, desc -> vm.createGroup(name, desc) },
                onJoinGroup = { vm.joinGroup(it) },
                onCreateStory = { caption, imageUrl -> vm.createStory(caption, imageUrl) },
                onLikeStory = { vm.likeStory(it) },
                onUpdateProfile = { n, u, b, p -> vm.updateProfile(n, u, b, p) }
            )

            AppRoute.CHAT_CONVERSATION, AppRoute.GROUP_CHAT -> {
                BackHandler { vm.closeActiveChat() }
                val chat = vm.activeChat
                if (chat != null) {
                    val participantId = chat.participant?._id
                    ChatConversationScreen(
                        chat = chat,
                        currentUserId = vm.currentUser?._id.orEmpty(),
                        messages = vm.messagesByChat[chat._id].orEmpty(),
                        isOnline = participantId != null && vm.onlineUserIds.contains(participantId),
                        isTyping = vm.typingByChat.containsKey(chat._id),
                        onBack = { vm.closeActiveChat() },
                        onSendMessage = { text -> vm.sendMessage(chat._id, text) },
                        onTypingChanged = { typing -> vm.sendTyping(chat._id, typing) }
                    )
                } else {
                    vm.navigate(AppRoute.MAIN_HOME)
                }
            }

            AppRoute.FRIEND_REQUESTS -> {
                BackHandler { vm.navigate(AppRoute.MAIN_HOME) }
                FriendRequestsScreen(
                    incoming = vm.incomingRequests,
                    outgoing = vm.outgoingRequests,
                    onBack = { vm.navigate(AppRoute.MAIN_HOME) },
                    onAccept = { vm.acceptFriendRequest(it) },
                    onDecline = { vm.declineFriendRequest(it) }
                )
            }

            AppRoute.SETTINGS -> {
                BackHandler { vm.navigate(AppRoute.MAIN_HOME) }
                SettingsScreen(
                    user = vm.currentUser,
                    isDarkMode = vm.isDarkMode,
                    serverUrl = vm.serverUrl,
                    serverCheckResult = vm.serverCheckResult,
                    blockedUsers = vm.blockedUsers,
                    onBack = { vm.navigate(AppRoute.MAIN_HOME) },
                    onToggleDarkMode = { vm.setThemeDark(it) },
                    onOpenPrivacySettings = { vm.navigate(AppRoute.PRIVACY_SETTINGS) },
                    onOpenNotifications = { vm.navigate(AppRoute.NOTIFICATIONS_SETTINGS) },
                    onOpenAbout = { vm.navigate(AppRoute.ABOUT_CHATNG) },
                    onUpdateProfile = { n, u, b, p -> vm.updateProfile(n, u, b, p) },
                    onUpdateServerUrl = { vm.updateServerUrl(it) },
                    onTestServerConnection = { vm.testServerConnection(it) },
                    onClearServerCheck = { vm.clearServerCheck() },
                    onLoadBlockedUsers = { vm.loadBlockedUsers() },
                    onUnblockUser = { vm.unblockUser(it) },
                    onSignOut = { vm.signOut() }
                )
            }

            AppRoute.PRIVACY_SETTINGS -> {
                BackHandler { vm.navigate(AppRoute.SETTINGS) }
                PrivacySettingsScreen(
                    settings = vm.currentUser?.privacySettings ?: PrivacySettings(),
                    onBack = { vm.navigate(AppRoute.SETTINGS) },
                    onUpdate = { vm.updatePrivacy(it) }
                )
            }

            AppRoute.NOTIFICATIONS_SETTINGS -> {
                BackHandler { vm.navigate(AppRoute.SETTINGS) }
                NotificationsScreen(
                    settings = vm.currentUser?.notificationSettings ?: NotificationSettings(),
                    onBack = { vm.navigate(AppRoute.SETTINGS) },
                    onUpdate = { vm.updateNotifications(it) }
                )
            }

            AppRoute.ABOUT_CHATNG -> {
                BackHandler { vm.navigate(AppRoute.SETTINGS) }
                AboutChatNgScreen(
                    onClose = { vm.navigate(AppRoute.SETTINGS) }
                )
            }
        }
    }
}
