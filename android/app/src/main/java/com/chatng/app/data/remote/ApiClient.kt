package com.chatng.app.data.remote

import com.chatng.app.data.model.AuthResponse
import com.chatng.app.data.model.ChatSummary
import com.chatng.app.data.model.FriendRequestsResponse
import com.chatng.app.data.model.GroupDiscoverItem
import com.chatng.app.data.model.MessageItem
import com.chatng.app.data.model.NotificationSettings
import com.chatng.app.data.model.PrivacySettings
import com.chatng.app.data.model.StoryItem
import com.chatng.app.data.model.UserProfile
import com.chatng.app.data.model.UserSummary
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ApiException(message: String) : Exception(message)

class ApiClient(private val baseUrlProvider: () -> String) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private suspend fun <T> request(
        method: String,
        path: String,
        token: String? = null,
        bodyObj: Any? = null,
        parser: (String) -> T
    ): T = withContext(Dispatchers.IO) {
        val baseUrl = baseUrlProvider().trimEnd('/')
        val builder = Request.Builder().url("$baseUrl$path")
        if (!token.isNullOrBlank()) {
            builder.addHeader("Authorization", "Bearer $token")
        }
        val body = bodyObj?.let { gson.toJson(it).toRequestBody(jsonMedia) }
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post(body ?: "{}".toRequestBody(jsonMedia))
            "PUT" -> builder.put(body ?: "{}".toRequestBody(jsonMedia))
            "DELETE" -> builder.delete(body)
        }
        client.newCall(builder.build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val msg = runCatching { JSONObject(raw).optString("message") }.getOrNull()
                throw ApiException(msg?.takeIf { it.isNotBlank() } ?: "Request failed (${resp.code})")
            }
            parser(raw)
        }
    }

    suspend fun checkHealth(targetBaseUrl: String): String = withContext(Dispatchers.IO) {
        val cleaned = targetBaseUrl.trim().trimEnd('/').let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "http://$it"
        }
        val req = Request.Builder().url("$cleaned/health").get().build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw ApiException("Server returned HTTP ${resp.code}")
            JSONObject(raw).optString("message", "Connected!")
        }
    }

    suspend fun login(email: String, password: String): AuthResponse =
        request("POST", "/api/auth/login", bodyObj = mapOf("email" to email, "password" to password)) {
            gson.fromJson(it, AuthResponse::class.java)
        }

    suspend fun register(name: String, email: String, password: String): AuthResponse =
        request(
            "POST",
            "/api/auth/register",
            bodyObj = mapOf("name" to name, "email" to email, "password" to password)
        ) {
            gson.fromJson(it, AuthResponse::class.java)
        }

    suspend fun socialLogin(provider: String): AuthResponse =
        request("POST", "/api/auth/social", bodyObj = mapOf("provider" to provider)) {
            gson.fromJson(it, AuthResponse::class.java)
        }

    suspend fun forgotPassword(email: String): String =
        request("POST", "/api/auth/forgot-password", bodyObj = mapOf("email" to email)) {
            JSONObject(it).optString("message", "Reset link sent")
        }

    suspend fun getMe(token: String): UserProfile =
        request("GET", "/api/auth/me", token = token) {
            gson.fromJson(it, UserProfile::class.java)
        }

    suspend fun updateProfile(
        token: String,
        name: String,
        username: String,
        bio: String,
        phone: String
    ): UserProfile =
        request(
            "PUT",
            "/api/users/me",
            token = token,
            bodyObj = mapOf("name" to name, "username" to username, "bio" to bio, "phone" to phone)
        ) {
            gson.fromJson(it, UserProfile::class.java)
        }

    suspend fun updateSettings(
        token: String,
        themeMode: String? = null,
        privacySettings: PrivacySettings? = null,
        notificationSettings: NotificationSettings? = null
    ) {
        val payload = mutableMapOf<String, Any>()
        if (themeMode != null) payload["themeMode"] = themeMode
        if (privacySettings != null) payload["privacySettings"] = privacySettings
        if (notificationSettings != null) payload["notificationSettings"] = notificationSettings
        request("PUT", "/api/users/me/settings", token = token, bodyObj = payload) { Unit }
    }

    suspend fun getUsers(token: String, query: String = ""): List<UserSummary> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val type = object : TypeToken<List<UserSummary>>() {}.type
        return request("GET", "/api/users?q=$encoded", token = token) { gson.fromJson(it, type) }
    }

    suspend fun getBlockedUsers(token: String): List<UserSummary> {
        val type = object : TypeToken<List<UserSummary>>() {}.type
        return request("GET", "/api/users/blocked", token = token) { gson.fromJson(it, type) }
    }

    suspend fun toggleBlockUser(token: String, userId: String) {
        request("POST", "/api/users/block/$userId", token = token) { Unit }
    }

    suspend fun getFriends(token: String, recent: Boolean = false): List<UserSummary> {
        val filter = if (recent) "recent" else "all"
        val type = object : TypeToken<List<UserSummary>>() {}.type
        return request("GET", "/api/friends?filter=$filter", token = token) { gson.fromJson(it, type) }
    }

    suspend fun getFriendRequests(token: String): FriendRequestsResponse =
        request("GET", "/api/friends/requests", token = token) {
            gson.fromJson(it, FriendRequestsResponse::class.java)
        }

    suspend fun sendFriendRequest(token: String, userId: String) {
        request("POST", "/api/friends/requests/$userId", token = token) { Unit }
    }

    suspend fun acceptFriendRequest(token: String, requestId: String) {
        request("POST", "/api/friends/requests/$requestId/accept", token = token) { Unit }
    }

    suspend fun declineFriendRequest(token: String, requestId: String) {
        request("POST", "/api/friends/requests/$requestId/decline", token = token) { Unit }
    }

    suspend fun getChats(token: String): List<ChatSummary> {
        val type = object : TypeToken<List<ChatSummary>>() {}.type
        return request("GET", "/api/chats", token = token) { gson.fromJson(it, type) }
    }

    suspend fun getOrCreateDirectChat(token: String, participantId: String): ChatSummary =
        request("POST", "/api/chats/with/$participantId", token = token) {
            gson.fromJson(it, ChatSummary::class.java)
        }

    suspend fun discoverGroups(token: String): List<GroupDiscoverItem> {
        val type = object : TypeToken<List<GroupDiscoverItem>>() {}.type
        return request("GET", "/api/chats/groups/discover", token = token) { gson.fromJson(it, type) }
    }

    suspend fun createGroup(token: String, name: String, description: String): ChatSummary =
        request(
            "POST",
            "/api/chats/groups",
            token = token,
            bodyObj = mapOf("name" to name, "description" to description)
        ) {
            gson.fromJson(it, ChatSummary::class.java)
        }

    suspend fun joinGroup(token: String, chatId: String): ChatSummary =
        request("POST", "/api/chats/groups/$chatId/join", token = token) {
            gson.fromJson(it, ChatSummary::class.java)
        }

    suspend fun getMessages(token: String, chatId: String): List<MessageItem> {
        val type = object : TypeToken<List<MessageItem>>() {}.type
        return request("GET", "/api/messages/chat/$chatId", token = token) { gson.fromJson(it, type) }
    }

    suspend fun sendMessageHttp(token: String, chatId: String, text: String, imageUrl: String = ""): MessageItem =
        request(
            "POST",
            "/api/messages/chat/$chatId",
            token = token,
            bodyObj = mapOf("text" to text, "imageUrl" to imageUrl)
        ) {
            gson.fromJson(it, MessageItem::class.java)
        }

    suspend fun getStories(token: String): List<StoryItem> {
        val type = object : TypeToken<List<StoryItem>>() {}.type
        return request("GET", "/api/stories", token = token) { gson.fromJson(it, type) }
    }

    suspend fun createStory(token: String, caption: String, imageUrl: String = ""): StoryItem =
        request(
            "POST",
            "/api/stories",
            token = token,
            bodyObj = mapOf("caption" to caption, "imageUrl" to imageUrl)
        ) {
            gson.fromJson(it, StoryItem::class.java)
        }

    suspend fun likeStory(token: String, storyId: String) {
        request("POST", "/api/stories/$storyId/like", token = token) { Unit }
    }
}
