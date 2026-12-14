package com.chatng.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chatng.app.data.local.SessionStore
import com.chatng.app.data.model.ChatSummary
import com.chatng.app.data.model.FriendRequestItem
import com.chatng.app.data.model.GroupDiscoverItem
import com.chatng.app.data.model.LastMessageInfo
import com.chatng.app.data.model.MessageItem
import com.chatng.app.data.model.NotificationSettings
import com.chatng.app.data.model.PrivacySettings
import com.chatng.app.data.model.StoryItem
import com.chatng.app.data.model.UserProfile
import com.chatng.app.data.model.UserSummary
import com.chatng.app.data.remote.ApiClient
import com.chatng.app.data.remote.SocketManager
import kotlinx.coroutines.launch

enum class AppRoute {
    SPLASH,
    ONBOARDING,
    SIGN_IN,
    CREATE_ACCOUNT,
    MAIN_HOME,
    CHAT_CONVERSATION,
    GROUP_CHAT,
    FRIEND_REQUESTS,
    SETTINGS,
    PRIVACY_SETTINGS,
    NOTIFICATIONS_SETTINGS,
    ABOUT_CHATNG
}

enum class HomeTab {
    CHATS,
    FRIENDS,
    GROUPS,
    STORIES,
    PROFILE
}

class ChatNgViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SessionStore(application)
    private val api = ApiClient { store.serverUrl }
    private val socketManager = SocketManager()

    var serverUrl by mutableStateOf(store.serverUrl)
        private set
    var serverCheckResult by mutableStateOf<String?>(null)
        private set
    var currentRoute by mutableStateOf(AppRoute.SPLASH)
        private set
    var activeTab by mutableStateOf(HomeTab.CHATS)
        private set
    var isDarkMode by mutableStateOf(store.darkMode)
        private set
    var currentUser by mutableStateOf(store.cachedUser)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var infoMessage by mutableStateOf<String?>(null)
        private set

    var chats by mutableStateOf<List<ChatSummary>>(emptyList())
        private set
    var discoverGroups by mutableStateOf<List<GroupDiscoverItem>>(emptyList())
        private set
    var friends by mutableStateOf<List<UserSummary>>(emptyList())
        private set
    var searchUsers by mutableStateOf<List<UserSummary>>(emptyList())
        private set
    var blockedUsers by mutableStateOf<List<UserSummary>>(emptyList())
        private set
    var incomingRequests by mutableStateOf<List<FriendRequestItem>>(emptyList())
        private set
    var outgoingRequests by mutableStateOf<List<FriendRequestItem>>(emptyList())
        private set
    var stories by mutableStateOf<List<StoryItem>>(emptyList())
        private set
    var onlineUserIds by mutableStateOf<Set<String>>(emptySet())
        private set
    var activeChat by mutableStateOf<ChatSummary?>(null)
        private set

    val messagesByChat = mutableStateMapOf<String, List<MessageItem>>()
    val typingByChat = mutableStateMapOf<String, String>()

    init {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(900)
            val savedToken = store.token
            if (!savedToken.isNullOrBlank()) {
                runCatching { api.getMe(savedToken) }
                    .onSuccess { user ->
                        applyAuthenticatedUser(savedToken, user)
                        currentRoute = AppRoute.MAIN_HOME
                    }
                    .onFailure {
                        store.clearSession()
                        currentUser = null
                        currentRoute = if (store.onboardingDone) AppRoute.SIGN_IN else AppRoute.ONBOARDING
                    }
            } else {
                currentRoute = if (store.onboardingDone) AppRoute.SIGN_IN else AppRoute.ONBOARDING
            }
        }
    }

    fun navigate(route: AppRoute) {
        errorMessage = null
        currentRoute = route
    }

    fun selectTab(tab: HomeTab) {
        activeTab = tab
        if (currentRoute != AppRoute.MAIN_HOME) {
            currentRoute = AppRoute.MAIN_HOME
        }
        refreshTabData(tab)
    }

    fun completeOnboarding() {
        store.onboardingDone = true
        currentRoute = AppRoute.SIGN_IN
    }

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            runCatching { api.login(email, password) }
                .onSuccess { auth ->
                    applyAuthenticatedUser(auth.token, auth.user)
                    store.onboardingDone = true
                    currentRoute = AppRoute.MAIN_HOME
                }
                .onFailure { errorMessage = it.message ?: "Sign in failed" }
            isLoading = false
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            runCatching { api.register(name, email, password) }
                .onSuccess { auth ->
                    applyAuthenticatedUser(auth.token, auth.user)
                    store.onboardingDone = true
                    currentRoute = AppRoute.MAIN_HOME
                }
                .onFailure { errorMessage = it.message ?: "Account creation failed" }
            isLoading = false
        }
    }

    fun socialSignIn(provider: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            runCatching { api.socialLogin(provider) }
                .onSuccess { auth ->
                    applyAuthenticatedUser(auth.token, auth.user)
                    store.onboardingDone = true
                    currentRoute = AppRoute.MAIN_HOME
                }
                .onFailure { errorMessage = it.message ?: "Social login failed" }
            isLoading = false
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            runCatching { api.forgotPassword(email) }
                .onSuccess { infoMessage = it }
                .onFailure { errorMessage = it.message }
        }
    }

    fun signOut() {
        socketManager.disconnect()
        store.clearSession()
        currentUser = null
        chats = emptyList()
        friends = emptyList()
        stories = emptyList()
        activeChat = null
        messagesByChat.clear()
        currentRoute = AppRoute.SIGN_IN
    }

    private fun applyAuthenticatedUser(token: String, user: UserProfile) {
        store.token = token
        store.cachedUser = user
        currentUser = user
        isDarkMode = user.themeMode == "dark"
        store.darkMode = isDarkMode
        connectSocket(token)
        refreshAllData()
    }

    fun updateServerUrl(newUrl: String) {
        if (newUrl.isBlank()) return
        store.serverUrl = newUrl
        serverUrl = store.serverUrl
        serverCheckResult = null
        errorMessage = null
        val savedToken = store.token
        if (!savedToken.isNullOrBlank()) {
            connectSocket(savedToken)
            refreshAllData()
        }
    }

    fun testServerConnection(candidateUrl: String) {
        viewModelScope.launch {
            serverCheckResult = "Checking..."
            runCatching { api.checkHealth(candidateUrl) }
                .onSuccess { msg -> serverCheckResult = "Connected: $msg" }
                .onFailure { err -> serverCheckResult = "Failed: ${err.message ?: "Unreachable"}" }
        }
    }

    fun clearServerCheck() {
        serverCheckResult = null
    }

    private fun connectSocket(token: String) {
        socketManager.connect(
            serverUrl = store.serverUrl,
            token = token,
            onOnlineUsers = { ids -> viewModelScope.launch { onlineUserIds = ids } },
            onUserOnline = { uid -> viewModelScope.launch { onlineUserIds = onlineUserIds + uid } },
            onUserOffline = { uid -> viewModelScope.launch { onlineUserIds = onlineUserIds - uid } },
            onNewMessage = { msg ->
                viewModelScope.launch {
                    val current = messagesByChat[msg.chat].orEmpty()
                    if (current.none { it._id == msg._id }) {
                        messagesByChat[msg.chat] = current + msg
                    }
                    chats = chats.map { c ->
                        if (c._id == msg.chat) {
                            c.copy(
                                lastMessage = LastMessageInfo(msg._id, msg.text, msg.imageUrl, msg.createdAt),
                                lastMessageAt = msg.createdAt
                            )
                        } else c
                    }
                    typingByChat.remove(msg.chat)
                }
            },
            onTyping = { chatId, userId, isTyping ->
                viewModelScope.launch {
                    if (isTyping) typingByChat[chatId] = userId else typingByChat.remove(chatId)
                }
            }
        )
    }

    fun refreshAllData() {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getChats(token) }.onSuccess { chats = it }
            runCatching { api.getFriends(token) }.onSuccess { friends = it }
            runCatching { api.getFriendRequests(token) }.onSuccess {
                incomingRequests = it.incoming
                outgoingRequests = it.outgoing
            }
            runCatching { api.discoverGroups(token) }.onSuccess { discoverGroups = it }
            runCatching { api.getStories(token) }.onSuccess { stories = it }
        }
    }

    private fun refreshTabData(tab: HomeTab) {
        val token = store.token ?: return
        viewModelScope.launch {
            when (tab) {
                HomeTab.CHATS -> runCatching { api.getChats(token) }.onSuccess { chats = it }
                HomeTab.FRIENDS -> {
                    runCatching { api.getFriends(token) }.onSuccess { friends = it }
                    runCatching { api.getFriendRequests(token) }.onSuccess {
                        incomingRequests = it.incoming
                        outgoingRequests = it.outgoing
                    }
                }
                HomeTab.GROUPS -> {
                    runCatching { api.getChats(token) }.onSuccess { chats = it }
                    runCatching { api.discoverGroups(token) }.onSuccess { discoverGroups = it }
                }
                HomeTab.STORIES -> runCatching { api.getStories(token) }.onSuccess { stories = it }
                HomeTab.PROFILE -> runCatching { api.getMe(token) }.onSuccess {
                    currentUser = it
                    store.cachedUser = it
                }
            }
        }
    }

    fun openChat(chat: ChatSummary) {
        activeChat = chat
        currentRoute = if (chat.isGroup) AppRoute.GROUP_CHAT else AppRoute.CHAT_CONVERSATION
        socketManager.joinChat(chat._id)
        loadMessages(chat._id)
    }

    fun startDirectChatWithUser(participantId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getOrCreateDirectChat(token, participantId) }
                .onSuccess { chat ->
                    if (chats.none { it._id == chat._id }) {
                        chats = listOf(chat) + chats
                    }
                    openChat(chat)
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun closeActiveChat() {
        activeChat?._id?.let { socketManager.leaveChat(it) }
        activeChat = null
        currentRoute = AppRoute.MAIN_HOME
    }

    private fun loadMessages(chatId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getMessages(token, chatId) }
                .onSuccess { messagesByChat[chatId] = it }
                .onFailure { errorMessage = it.message }
        }
    }

    fun sendMessage(chatId: String, text: String, imageUrl: String = "") {
        val trimmed = text.trim()
        if (trimmed.isBlank() && imageUrl.isBlank()) return
        val token = store.token ?: return
        if (socketManager.isConnected()) {
            socketManager.sendMessage(chatId, trimmed, imageUrl)
        } else {
            viewModelScope.launch {
                runCatching { api.sendMessageHttp(token, chatId, trimmed, imageUrl) }
                    .onSuccess { msg ->
                        val current = messagesByChat[chatId].orEmpty()
                        if (current.none { it._id == msg._id }) {
                            messagesByChat[chatId] = current + msg
                        }
                    }
                    .onFailure { errorMessage = it.message }
            }
        }
    }

    fun sendTyping(chatId: String, isTyping: Boolean) {
        socketManager.sendTyping(chatId, isTyping)
    }

    fun searchAllUsers(query: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getUsers(token, query) }
                .onSuccess { searchUsers = it }
        }
    }

    fun loadFriends(recent: Boolean) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getFriends(token, recent) }.onSuccess { friends = it }
        }
    }

    fun sendFriendRequest(userId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.sendFriendRequest(token, userId) }
                .onSuccess {
                    infoMessage = "Friend request sent"
                    refreshTabData(HomeTab.FRIENDS)
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun acceptFriendRequest(requestId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.acceptFriendRequest(token, requestId) }
                .onSuccess {
                    infoMessage = "Friend request accepted"
                    refreshTabData(HomeTab.FRIENDS)
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun declineFriendRequest(requestId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.declineFriendRequest(token, requestId) }
                .onSuccess { refreshTabData(HomeTab.FRIENDS) }
                .onFailure { errorMessage = it.message }
        }
    }

    fun createGroup(name: String, description: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.createGroup(token, name, description) }
                .onSuccess { group ->
                    chats = listOf(group) + chats
                    refreshTabData(HomeTab.GROUPS)
                    openChat(group)
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun joinGroup(chatId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.joinGroup(token, chatId) }
                .onSuccess { group ->
                    refreshTabData(HomeTab.GROUPS)
                    openChat(group)
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun createStory(caption: String, imageUrl: String = "") {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.createStory(token, caption, imageUrl) }
                .onSuccess { story ->
                    stories = listOf(story) + stories
                    infoMessage = "Story shared!"
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun likeStory(storyId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.likeStory(token, storyId) }
                .onSuccess {
                    stories = stories.map {
                        if (it._id == storyId) it.copy(likesCount = it.likesCount + 1) else it
                    }
                }
        }
    }

    fun updateProfile(name: String, username: String, bio: String, phone: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.updateProfile(token, name, username, bio, phone) }
                .onSuccess { updated ->
                    currentUser = updated
                    store.cachedUser = updated
                    infoMessage = "Profile updated"
                }
                .onFailure { errorMessage = it.message }
        }
    }

    fun setThemeDark(dark: Boolean) {
        isDarkMode = dark
        store.darkMode = dark
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.updateSettings(token, themeMode = if (dark) "dark" else "light") }
        }
    }

    fun updatePrivacy(updated: PrivacySettings) {
        val user = currentUser ?: return
        currentUser = user.copy(privacySettings = updated)
        store.cachedUser = currentUser
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.updateSettings(token, privacySettings = updated) }
        }
    }

    fun updateNotifications(updated: NotificationSettings) {
        val user = currentUser ?: return
        currentUser = user.copy(notificationSettings = updated)
        store.cachedUser = currentUser
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.updateSettings(token, notificationSettings = updated) }
        }
    }

    fun loadBlockedUsers() {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.getBlockedUsers(token) }.onSuccess { blockedUsers = it }
        }
    }

    fun unblockUser(userId: String) {
        val token = store.token ?: return
        viewModelScope.launch {
            runCatching { api.toggleBlockUser(token, userId) }
                .onSuccess { loadBlockedUsers() }
        }
    }

    override fun onCleared() {
        super.onCleared()
        socketManager.disconnect()
    }
}
