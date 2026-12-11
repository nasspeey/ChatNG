package com.chatng.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chatng.app.data.model.ChatSummary
import com.chatng.app.data.model.GroupDiscoverItem
import com.chatng.app.data.model.StoryItem
import com.chatng.app.data.model.UserProfile
import com.chatng.app.data.model.UserSummary
import com.chatng.app.ui.components.AvatarWithStatus
import com.chatng.app.ui.components.ChatNgBottomBar
import com.chatng.app.ui.components.ChatNgLogo
import com.chatng.app.ui.components.PrimaryPillButton
import com.chatng.app.ui.components.SegmentedTabs
import com.chatng.app.ui.components.formatShortTime
import com.chatng.app.ui.theme.ChatNgBlue
import com.chatng.app.ui.theme.ChatNgTeal
import com.chatng.app.ui.theme.ChatNgTheme
import com.chatng.app.ui.viewmodel.HomeTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHomeScreen(
    activeTab: HomeTab,
    currentUser: UserProfile?,
    chats: List<ChatSummary>,
    discoverGroups: List<GroupDiscoverItem>,
    friends: List<UserSummary>,
    searchUsers: List<UserSummary>,
    incomingRequestsCount: Int,
    stories: List<StoryItem>,
    onlineUserIds: Set<String>,
    typingByChat: Map<String, String>,
    onSelectTab: (HomeTab) -> Unit,
    onOpenChat: (ChatSummary) -> Unit,
    onStartChatWithUser: (String) -> Unit,
    onOpenFriendRequests: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchUsers: (String) -> Unit,
    onLoadFriends: (Boolean) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onCreateGroup: (String, String) -> Unit,
    onJoinGroup: (String) -> Unit,
    onCreateStory: (String, String) -> Unit,
    onLikeStory: (String) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit
) {
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showFindFriendsDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showCreateStoryDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    when (activeTab) {
                        HomeTab.CHATS -> Row(verticalAlignment = Alignment.CenterVertically) {
                            ChatNgLogo(size = 28.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ChatNG", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        HomeTab.FRIENDS -> Text("Friends", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        HomeTab.GROUPS -> Text("Groups", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        HomeTab.STORIES -> Text("Stories", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        HomeTab.PROFILE -> Text("Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
                actions = {
                    if (activeTab != HomeTab.PROFILE) {
                        IconButton(onClick = { searchOpen = !searchOpen }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
                        }
                    }
                    if (activeTab == HomeTab.FRIENDS) {
                        IconButton(onClick = onOpenFriendRequests) {
                            BadgedBox(
                                badge = {
                                    if (incomingRequestsCount > 0) {
                                        Badge { Text("$incomingRequestsCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.PersonAdd, contentDescription = "Friend Requests")
                            }
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            ChatNgBottomBar(activeTab = activeTab, onSelectTab = onSelectTab)
        },
        floatingActionButton = {
            if (activeTab == HomeTab.CHATS) {
                FloatingActionButton(
                    onClick = {
                        onSearchUsers("")
                        showFindFriendsDialog = true
                    },
                    containerColor = ChatNgBlue,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New Chat")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (searchOpen && activeTab != HomeTab.PROFILE) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            when (activeTab) {
                HomeTab.CHATS -> ChatsTabContent(
                    chats = chats.filter {
                        if (searchQuery.isBlank()) true
                        else {
                            val title = if (it.isGroup) it.groupName else it.participant?.name.orEmpty()
                            title.contains(searchQuery, ignoreCase = true)
                        }
                    },
                    stories = stories,
                    currentUser = currentUser,
                    onlineUserIds = onlineUserIds,
                    typingByChat = typingByChat,
                    onOpenChat = onOpenChat,
                    onAddStory = { showCreateStoryDialog = true },
                    onOpenStoriesTab = { onSelectTab(HomeTab.STORIES) }
                )

                HomeTab.FRIENDS -> FriendsTabContent(
                    friends = friends.filter {
                        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                    },
                    onlineUserIds = onlineUserIds,
                    incomingRequestsCount = incomingRequestsCount,
                    onFilterChanged = onLoadFriends,
                    onOpenChatWithFriend = onStartChatWithUser,
                    onOpenFriendRequests = onOpenFriendRequests,
                    onFindFriends = {
                        onSearchUsers("")
                        showFindFriendsDialog = true
                    }
                )

                HomeTab.GROUPS -> GroupsTabContent(
                    myGroups = chats.filter { it.isGroup },
                    discoverGroups = discoverGroups.filter {
                        searchQuery.isBlank() || it.groupName.contains(searchQuery, ignoreCase = true)
                    },
                    onOpenGroup = onOpenChat,
                    onJoinGroup = onJoinGroup,
                    onCreateGroupClick = { showCreateGroupDialog = true }
                )

                HomeTab.STORIES -> StoriesTabContent(
                    stories = stories,
                    currentUser = currentUser,
                    onAddStory = { showCreateStoryDialog = true },
                    onLikeStory = onLikeStory
                )

                HomeTab.PROFILE -> ProfileTabContent(
                    user = currentUser,
                    friendsCount = friends.size,
                    onEditProfile = { showEditProfileDialog = true },
                    onOpenSettings = onOpenSettings,
                    onOpenStories = { onSelectTab(HomeTab.STORIES) }
                )
            }
        }
    }

    if (showFindFriendsDialog) {
        FindFriendsDialog(
            users = searchUsers,
            onSearch = onSearchUsers,
            onMessage = {
                showFindFriendsDialog = false
                onStartChatWithUser(it._id)
            },
            onAddFriend = { onSendFriendRequest(it._id) },
            onDismiss = { showFindFriendsDialog = false }
        )
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            onCreate = { name, desc ->
                showCreateGroupDialog = false
                onCreateGroup(name, desc)
            },
            onDismiss = { showCreateGroupDialog = false }
        )
    }

    if (showCreateStoryDialog) {
        CreateStoryDialog(
            onShare = { caption, imageUrl ->
                showCreateStoryDialog = false
                onCreateStory(caption, imageUrl)
            },
            onDismiss = { showCreateStoryDialog = false }
        )
    }

    if (showEditProfileDialog && currentUser != null) {
        EditProfileDialog(
            user = currentUser,
            onSave = { name, username, bio, phone ->
                showEditProfileDialog = false
                onUpdateProfile(name, username, bio, phone)
            },
            onDismiss = { showEditProfileDialog = false }
        )
    }
}

// Screen 7: Chats Tab
@Composable
private fun ChatsTabContent(
    chats: List<ChatSummary>,
    stories: List<StoryItem>,
    currentUser: UserProfile?,
    onlineUserIds: Set<String>,
    typingByChat: Map<String, String>,
    onOpenChat: (ChatSummary) -> Unit,
    onAddStory: () -> Unit,
    onOpenStoriesTab: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(onClick = onAddStory)
                    ) {
                        Box(modifier = Modifier.size(56.dp)) {
                            AvatarWithStatus(
                                avatarUrl = currentUser?.avatar.orEmpty(),
                                name = currentUser?.name ?: "You",
                                size = 56.dp
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(ChatNgBlue)
                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Add Story",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Add Story", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(stories.distinctBy { it.author._id }.take(8)) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(onClick = onOpenStoriesTab)
                    ) {
                        AvatarWithStatus(
                            avatarUrl = story.author.avatar,
                            name = story.author.name,
                            size = 56.dp,
                            ringColor = ChatNgBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = story.author.name.substringBefore(" "),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        }

        if (chats.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No chats yet. Tap + to start chatting!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(chats, key = { it._id }) { chat ->
                val title = if (chat.isGroup) chat.groupName else chat.participant?.name ?: "Unknown"
                val avatar = if (chat.isGroup) chat.groupAvatar else chat.participant?.avatar.orEmpty()
                val isOnline = !chat.isGroup && chat.participant?._id?.let { onlineUserIds.contains(it) } == true
                val isTyping = typingByChat.containsKey(chat._id)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(chat) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarWithStatus(avatarUrl = avatar, name = title, size = 54.dp, isOnline = isOnline)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatShortTime(chat.lastMessageAt),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isTyping) "typing..." else chat.lastMessage?.text?.ifBlank { "Photo" } ?: "Start a conversation",
                                fontSize = 13.sp,
                                color = if (isTyping) ChatNgBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = ChatNgBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Screen 10: Friends List Tab
@Composable
private fun FriendsTabContent(
    friends: List<UserSummary>,
    onlineUserIds: Set<String>,
    incomingRequestsCount: Int,
    onFilterChanged: (Boolean) -> Unit,
    onOpenChatWithFriend: (String) -> Unit,
    onOpenFriendRequests: () -> Unit,
    onFindFriends: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        SegmentedTabs(
            tabs = listOf("All Friends", "Recently Added"),
            selectedIndex = selectedTab,
            onSelect = {
                selectedTab = it
                onFilterChanged(it == 1)
            }
        )

        if (incomingRequestsCount > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = ChatNgBlue.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenFriendRequests)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$incomingRequestsCount incoming friend request(s)",
                        color = ChatNgBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ChatNgBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(friends, key = { it._id }) { friend ->
                val isOnline = onlineUserIds.contains(friend._id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChatWithFriend(friend._id) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarWithStatus(
                        avatarUrl = friend.avatar,
                        name = friend.name,
                        size = 50.dp,
                        isOnline = isOnline
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(
                            text = if (isOnline) "Online" else "Last seen recently",
                            fontSize = 12.sp,
                            color = if (isOnline) ChatNgTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        PrimaryPillButton(
            text = "Find Friends",
            onClick = onFindFriends,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
    }
}

// Screen 11: Groups Tab
@Composable
private fun GroupsTabContent(
    myGroups: List<ChatSummary>,
    discoverGroups: List<GroupDiscoverItem>,
    onOpenGroup: (ChatSummary) -> Unit,
    onJoinGroup: (String) -> Unit,
    onCreateGroupClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        SegmentedTabs(
            tabs = listOf("My Groups", "Discover"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            if (selectedTab == 0) {
                items(myGroups, key = { it._id }) { group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGroup(group) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarWithStatus(
                            avatarUrl = group.groupAvatar,
                            name = group.groupName,
                            size = 52.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.groupName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(
                                text = "${group.memberCount} members",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(discoverGroups, key = { it._id }) { group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarWithStatus(
                            avatarUrl = group.groupAvatar,
                            name = group.groupName,
                            size = 52.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.groupName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(
                                text = "${group.memberCount} members",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!group.isMember) {
                            OutlinedButton(
                                onClick = { onJoinGroup(group._id) },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Join") }
                        } else {
                            Text("Joined", color = ChatNgTeal, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        PrimaryPillButton(
            text = "Create Group",
            onClick = onCreateGroupClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
    }
}

// Screen 13: Stories Tab
@Composable
private fun StoriesTabContent(
    stories: List<StoryItem>,
    currentUser: UserProfile?,
    onAddStory: () -> Unit,
    onLikeStory: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(onClick = onAddStory)
                    ) {
                        Box(modifier = Modifier.size(58.dp)) {
                            AvatarWithStatus(
                                avatarUrl = currentUser?.avatar.orEmpty(),
                                name = currentUser?.name ?: "You",
                                size = 58.dp
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(ChatNgBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your Story", fontSize = 11.sp)
                    }
                }
                items(stories.distinctBy { it.author._id }) { story ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarWithStatus(
                            avatarUrl = story.author.avatar,
                            name = story.author.name,
                            size = 58.dp,
                            ringColor = ChatNgBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(story.author.name.substringBefore(" "), fontSize = 11.sp)
                    }
                }
            }
        }

        items(stories, key = { it._id }) { story ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarWithStatus(story.author.avatar, story.author.name, size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(story.author.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                text = formatShortTime(story.createdAt).ifBlank { "2h ago" },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (story.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = story.imageUrl,
                            contentDescription = story.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Brush.linearGradient(listOf(ChatNgBlue, ChatNgTeal)))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = story.caption,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.caption.ifBlank { "Shared a moment" },
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onLikeStory(story._id) }
                        ) {
                            Icon(
                                imageVector = if (story.likesCount > 0) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = ChatNgBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${story.likesCount}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// Screen 14: Profile Tab
@Composable
private fun ProfileTabContent(
    user: UserProfile?,
    friendsCount: Int,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStories: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(104.dp)) {
            AvatarWithStatus(
                avatarUrl = user?.avatar.orEmpty(),
                name = user?.name ?: "Anass Haruna",
                size = 104.dp,
                ringColor = ChatNgBlue
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(ChatNgBlue)
                    .clickable(onClick = onEditProfile),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = "Edit photo", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = user?.name ?: "Anass Haruna",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "@${user?.username ?: "anassharuna"}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = user?.bio ?: "A tech enthusiast and developer.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProfileStatItem("${user?.postsCount ?: 12}", "Posts")
            ProfileStatItem("${maxOf(friendsCount, user?.friendsCount ?: 0)}", "Friends")
            ProfileStatItem("${user?.followersCount ?: 18}", "Followers")
        }

        Spacer(modifier = Modifier.height(18.dp))

        PrimaryPillButton(
            text = "Edit Profile",
            onClick = onEditProfile,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ProfileRowItem(Icons.Outlined.History, "My Activity", onOpenStories)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ProfileRowItem(Icons.Outlined.Info, "About Me", onEditProfile)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ProfileRowItem(Icons.Outlined.Share, "Share Profile", onOpenSettings)
        }
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileRowItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ChatNgBlue, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FindFriendsDialog(
    users: List<UserSummary>,
    onSearch: (String) -> Unit,
    onMessage: (UserSummary) -> Unit,
    onAddFriend: (UserSummary) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find Friends") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearch(it)
                    },
                    placeholder = { Text("Search people...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(users, key = { it._id }) { user ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarWithStatus(user.avatar, user.name, size = 40.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("@${user.username}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!user.isFriend) {
                                TextButton(onClick = { onAddFriend(user) }) { Text("Add") }
                            }
                            TextButton(onClick = { onMessage(user) }) { Text("Chat") }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun CreateGroupDialog(onCreate: (String, String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Group name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onCreate(name.trim(), description.trim()) }
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateStoryDialog(onShare: (String, String) -> Unit, onDismiss: () -> Unit) {
    var caption by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Story") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("What's on your mind?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    placeholder = { Text("Image URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = caption.isNotBlank() || imageUrl.isNotBlank(),
                onClick = { onShare(caption.trim(), imageUrl.trim()) }
            ) { Text("Share") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditProfileDialog(
    user: UserProfile,
    onSave: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var phone by remember { mutableStateOf(user.phone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, username, bio, phone) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Preview(showBackground = true)
@Composable
fun MainHomePreview() {
    ChatNgTheme {
        MainHomeScreen(
            activeTab = HomeTab.CHATS,
            currentUser = UserProfile(name = "Anass Haruna", username = "anassharuna"),
            chats = listOf(
                ChatSummary(
                    _id = "1",
                    participant = UserSummary(_id = "2", name = "Aisha Bello"),
                    lastMessage = com.chatng.app.data.model.LastMessageInfo(text = "Hello!"),
                    lastMessageAt = "2026-12-11T10:00:00Z"
                )
            ),
            discoverGroups = emptyList(),
            friends = emptyList(),
            searchUsers = emptyList(),
            incomingRequestsCount = 2,
            stories = emptyList(),
            onlineUserIds = setOf("2"),
            typingByChat = emptyMap(),
            onSelectTab = {}, onOpenChat = {}, onStartChatWithUser = {}, onOpenFriendRequests = {},
            onOpenSettings = {}, onSearchUsers = {}, onLoadFriends = {}, onSendFriendRequest = {},
            onCreateGroup = { _, _ -> }, onJoinGroup = {}, onCreateStory = { _, _ -> },
            onLikeStory = {}, onUpdateProfile = { _, _, _, _ -> }
        )
    }
}
