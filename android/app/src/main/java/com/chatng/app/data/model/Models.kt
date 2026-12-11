package com.chatng.app.data.model

data class PrivacySettings(
    val profileVisibility: String = "everyone",
    val lastSeen: String = "everyone",
    val showOnlineStatus: Boolean = true,
    val readReceipts: Boolean = true,
    val whoCanContact: String = "everyone",
    val whoCanAddMe: String = "friends"
)

data class NotificationSettings(
    val messageNotifications: Boolean = true,
    val friendRequests: Boolean = true,
    val groupNotifications: Boolean = true,
    val storyNotifications: Boolean = true,
    val sound: String = "Default",
    val vibrate: Boolean = true
)

data class UserProfile(
    val _id: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val avatar: String = "",
    val bio: String = "",
    val phone: String = "",
    val postsCount: Int = 0,
    val followersCount: Int = 0,
    val friendsCount: Int = 0,
    val lastSeen: String = "",
    val themeMode: String = "light",
    val privacySettings: PrivacySettings = PrivacySettings(),
    val notificationSettings: NotificationSettings = NotificationSettings()
)

data class AuthResponse(
    val token: String = "",
    val user: UserProfile = UserProfile()
)

data class UserSummary(
    val _id: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val avatar: String = "",
    val bio: String = "",
    val lastSeen: String = "",
    val isFriend: Boolean = false
)

data class MessageSender(
    val _id: String = "",
    val name: String = "",
    val username: String = "",
    val avatar: String = ""
)

data class LastMessageInfo(
    val _id: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val createdAt: String = ""
)

data class ChatSummary(
    val _id: String = "",
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupDescription: String = "",
    val groupAvatar: String = "",
    val memberCount: Int = 0,
    val participant: UserSummary? = null,
    val lastMessage: LastMessageInfo? = null,
    val lastMessageAt: String = "",
    val createdAt: String = ""
)

data class GroupDiscoverItem(
    val _id: String = "",
    val isGroup: Boolean = true,
    val groupName: String = "",
    val groupDescription: String = "",
    val groupAvatar: String = "",
    val memberCount: Int = 0,
    val isMember: Boolean = false
)

data class MessageItem(
    val _id: String = "",
    val chat: String = "",
    val sender: MessageSender = MessageSender(),
    val text: String = "",
    val imageUrl: String = "",
    val readBy: List<String> = emptyList(),
    val createdAt: String = ""
)

data class FriendRequestItem(
    val _id: String = "",
    val user: UserSummary? = null,
    val mutualFriends: Int = 0,
    val status: String = "pending",
    val createdAt: String = ""
)

data class FriendRequestsResponse(
    val incoming: List<FriendRequestItem> = emptyList(),
    val outgoing: List<FriendRequestItem> = emptyList()
)

data class StoryItem(
    val _id: String = "",
    val author: UserSummary = UserSummary(),
    val caption: String = "",
    val imageUrl: String = "",
    val backgroundColor: String = "#1463F3",
    val viewsCount: Int = 0,
    val hasViewed: Boolean = false,
    val likesCount: Int = 0,
    val createdAt: String = ""
)
