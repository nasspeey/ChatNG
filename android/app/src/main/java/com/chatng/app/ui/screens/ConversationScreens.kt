package com.chatng.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chatng.app.data.model.ChatSummary
import com.chatng.app.data.model.FriendRequestItem
import com.chatng.app.data.model.MessageItem
import com.chatng.app.data.model.MessageSender
import com.chatng.app.ui.components.AvatarWithStatus
import com.chatng.app.ui.components.SegmentedTabs
import com.chatng.app.ui.components.formatShortTime
import com.chatng.app.ui.theme.ChatNgBlue
import com.chatng.app.ui.theme.ChatNgTeal
import com.chatng.app.ui.theme.ChatNgTheme

// Screens 8 & 12: Direct Chat Conversation & Group Chat
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatConversationScreen(
    chat: ChatSummary,
    currentUserId: String,
    messages: List<MessageItem>,
    isOnline: Boolean,
    isTyping: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onTypingChanged: (Boolean) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val title = if (chat.isGroup) chat.groupName else chat.participant?.name ?: "Chat"
    val avatar = if (chat.isGroup) chat.groupAvatar else chat.participant?.avatar.orEmpty()
    val subtitle = when {
        chat.isGroup -> "${chat.memberCount} members"
        isTyping -> "typing..."
        isOnline -> "Online"
        else -> "Offline"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarWithStatus(
                            avatarUrl = avatar,
                            name = title,
                            size = 38.dp,
                            isOnline = !chat.isGroup && isOnline
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                color = if (isOnline || isTyping) ChatNgTeal else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (!chat.isGroup) {
                        IconButton(onClick = {}) { Icon(Icons.Outlined.Call, contentDescription = "Call") }
                    }
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Videocam, contentDescription = "Video") }
                    IconButton(onClick = {}) { Icon(Icons.Outlined.MoreVert, contentDescription = "More") }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            onTypingChanged(it.isNotEmpty())
                        },
                        placeholder = { Text("Type a message...") },
                        leadingIcon = {
                            IconButton(onClick = { draft += "😊" }) {
                                Icon(Icons.Outlined.EmojiEmotions, contentDescription = "Emoji")
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = false,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = ChatNgBlue
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ChatNgBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendMessage(draft)
                                    draft = ""
                                    onTypingChanged(false)
                                }
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it._id }) { msg ->
                val isFromMe = msg.sender._id == currentUserId
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
                ) {
                    if (chat.isGroup && !isFromMe) {
                        Text(
                            text = "${msg.sender.name}  ${formatShortTime(msg.createdAt)}",
                            fontSize = 11.sp,
                            color = ChatNgBlue,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isFromMe) 18.dp else 4.dp,
                                    bottomEnd = if (isFromMe) 4.dp else 18.dp
                                )
                            )
                            .background(if (isFromMe) ChatNgBlue else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            if (msg.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = msg.imageUrl,
                                    contentDescription = "Attachment",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                if (msg.text.isNotBlank()) Spacer(modifier = Modifier.height(6.dp))
                            }
                            if (msg.text.isNotBlank()) {
                                Text(
                                    text = msg.text,
                                    color = if (isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatShortTime(msg.createdAt),
                                    fontSize = 10.sp,
                                    color = if (isFromMe) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isFromMe) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.DoneAll,
                                        contentDescription = "Read",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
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

// Screen 9: Friend Requests
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendRequestsScreen(
    incoming: List<FriendRequestItem>,
    outgoing: List<FriendRequestItem>,
    onBack: () -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }

    val list = if (selectedTab == 0) incoming else outgoing
    val filtered = list.filter {
        searchQuery.isBlank() || it.user?.name?.contains(searchQuery, ignoreCase = true) == true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Friend Requests", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { searchOpen = !searchOpen }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (searchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search requests...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }

            SegmentedTabs(
                tabs = listOf("Incoming (${incoming.size})", "Outgoing (${outgoing.size})"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it._id }) { item ->
                    val user = item.user ?: return@items
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarWithStatus(user.avatar, user.name, size = 54.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(
                                text = "${item.mutualFriends} mutual friend(s)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (selectedTab == 0) {
                                    Button(
                                        onClick = { onAccept(item._id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ChatNgBlue),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                                    ) { Text("Accept", fontSize = 13.sp) }
                                }
                                OutlinedButton(
                                    onClick = { onDecline(item._id) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                                ) { Text(if (selectedTab == 0) "Decline" else "Cancel", fontSize = 13.sp) }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                TextButton(onClick = onBack) {
                    Text("See All Requests →", color = ChatNgBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatConversationPreview() {
    ChatNgTheme {
        ChatConversationScreen(
            chat = ChatSummary(
                _id = "1",
                participant = com.chatng.app.data.model.UserSummary(_id = "2", name = "Aisha Bello")
            ),
            currentUserId = "1",
            messages = listOf(
                MessageItem(_id = "m1", sender = MessageSender(_id = "2", name = "Aisha"), text = "Hello!"),
                MessageItem(_id = "m2", sender = MessageSender(_id = "1", name = "Anass"), text = "Good morning")
            ),
            isOnline = true,
            isTyping = false,
            onBack = {}, onSendMessage = {}, onTypingChanged = {}
        )
    }
}
