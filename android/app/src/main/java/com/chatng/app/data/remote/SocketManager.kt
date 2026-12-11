package com.chatng.app.data.remote

import com.chatng.app.BuildConfig
import com.chatng.app.data.model.MessageItem
import com.google.gson.Gson
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject

class SocketManager {
    private var socket: Socket? = null
    private val gson = Gson()

    fun connect(
        token: String,
        onOnlineUsers: (Set<String>) -> Unit,
        onUserOnline: (String) -> Unit,
        onUserOffline: (String) -> Unit,
        onNewMessage: (MessageItem) -> Unit,
        onTyping: (chatId: String, userId: String, isTyping: Boolean) -> Unit
    ) {
        disconnect()
        val options = IO.Options().apply {
            auth = mapOf("token" to token)
            reconnection = true
        }
        val instance = runCatching { IO.socket(BuildConfig.API_BASE_URL, options) }.getOrNull() ?: return

        instance.on("online-users") { args ->
            val obj = args.firstOrNull() as? JSONObject ?: return@on
            val arr = obj.optJSONArray("userIds") ?: return@on
            val ids = buildSet {
                for (i in 0 until arr.length()) add(arr.optString(i))
            }
            onOnlineUsers(ids)
        }
        instance.on("user-online") { args ->
            val obj = args.firstOrNull() as? JSONObject ?: return@on
            val uid = obj.optString("userId")
            if (uid.isNotBlank()) onUserOnline(uid)
        }
        instance.on("user-offline") { args ->
            val obj = args.firstOrNull() as? JSONObject ?: return@on
            val uid = obj.optString("userId")
            if (uid.isNotBlank()) onUserOffline(uid)
        }
        instance.on("new-message") { args ->
            val raw = args.firstOrNull()?.toString() ?: return@on
            runCatching { gson.fromJson(raw, MessageItem::class.java) }
                .getOrNull()
                ?.let(onNewMessage)
        }
        instance.on("typing") { args ->
            val obj = args.firstOrNull() as? JSONObject ?: return@on
            val chatId = obj.optString("chatId")
            val userId = obj.optString("userId")
            val isTyping = obj.optBoolean("isTyping", false)
            if (chatId.isNotBlank() && userId.isNotBlank()) {
                onTyping(chatId, userId, isTyping)
            }
        }

        instance.connect()
        socket = instance
    }

    fun joinChat(chatId: String) {
        if (socket?.connected() == true) socket?.emit("join-chat", chatId)
    }

    fun leaveChat(chatId: String) {
        if (socket?.connected() == true) socket?.emit("leave-chat", chatId)
    }

    fun sendMessage(chatId: String, text: String, imageUrl: String = "") {
        val payload = JSONObject().apply {
            put("chatId", chatId)
            put("text", text)
            if (imageUrl.isNotBlank()) put("imageUrl", imageUrl)
        }
        socket?.emit("send-message", payload)
    }

    fun sendTyping(chatId: String, isTyping: Boolean) {
        if (socket?.connected() == true) {
            val payload = JSONObject().apply {
                put("chatId", chatId)
                put("isTyping", isTyping)
            }
            socket?.emit("typing", payload)
        }
    }

    fun isConnected(): Boolean = socket?.connected() == true

    fun disconnect() {
        socket?.off()
        socket?.disconnect()
        socket = null
    }
}
