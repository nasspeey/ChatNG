package com.chatng.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chatng.app.ui.theme.ChatNgBlue
import com.chatng.app.ui.theme.ChatNgTeal
import com.chatng.app.ui.viewmodel.HomeTab

@Composable
fun ChatNgLogo(size: Dp = 76.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(ChatNgBlue, Color(0xFF0E88E5), ChatNgTeal)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.56f)
                .clip(RoundedCornerShape(50))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(size * 0.06f)) {
                Box(modifier = Modifier.size(size * 0.085f).clip(CircleShape).background(ChatNgBlue))
                Box(modifier = Modifier.size(size * 0.085f).clip(CircleShape).background(Color(0xFF0E88E5)))
                Box(modifier = Modifier.size(size * 0.085f).clip(CircleShape).background(ChatNgTeal))
            }
        }
    }
}

@Composable
fun AvatarWithStatus(
    avatarUrl: String,
    name: String,
    size: Dp = 50.dp,
    isOnline: Boolean = false,
    ringColor: Color? = null
) {
    val fallbackUrl = "https://ui-avatars.com/api/?name=${java.net.URLEncoder.encode(name.ifBlank { "U" }, "UTF-8")}&background=1463F3&color=fff"
    Box(modifier = Modifier.size(size)) {
        AsyncImage(
            model = avatarUrl.ifBlank { fallbackUrl },
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .then(
                    if (ringColor != null) Modifier.border(2.dp, ringColor, CircleShape).padding(3.dp)
                    else Modifier
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size(size * 0.28f)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(ChatNgTeal)
            )
        }
    }
}

@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ChatNgBlue,
            contentColor = Color.White
        ),
        modifier = modifier.height(50.dp)
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun SegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        tabs.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) MaterialTheme.colorScheme.background else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) ChatNgBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChatNgBottomBar(
    activeTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 2.dp
    ) {
        val items = listOf(
            Triple(HomeTab.CHATS, "Chats", Pair(Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline)),
            Triple(HomeTab.FRIENDS, "Friends", Pair(Icons.Rounded.Group, Icons.Outlined.Group)),
            Triple(HomeTab.GROUPS, "Groups", Pair(Icons.Rounded.Groups, Icons.Outlined.Groups)),
            Triple(HomeTab.STORIES, "Stories", Pair(Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary)),
            Triple(HomeTab.PROFILE, "Profile", Pair(Icons.Rounded.Person, Icons.Outlined.PersonOutline))
        )
        items.forEach { (tab, label, icons) ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ChatNgBlue,
                    selectedTextColor = ChatNgBlue,
                    indicatorColor = ChatNgBlue.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

fun formatShortTime(iso: String): String {
    if (iso.isBlank()) return ""
    return runCatching {
        val instant = java.time.Instant.parse(iso)
        val local = instant.atZone(java.time.ZoneId.systemDefault()).toLocalTime()
        local.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
    }.getOrDefault("")
}
