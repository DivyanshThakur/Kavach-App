package com.kavach.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShortText
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kavach.app.data.repository.KavachRepository
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachBlueMedium
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachPurple
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WebsiteBlockingDialog(onDismiss: () -> Unit, isBlockingEnabled: Boolean) {
        val pagerState = rememberPagerState(pageCount = { 2 })
        val scope = rememberCoroutineScope()

        // Data Flows
        val blockedWebsites by KavachRepository.blockedWebsites.collectAsState()
        val blockedKeywords by KavachRepository.blockedKeywords.collectAsState()

        var showAddItemDialog by remember { mutableStateOf(false) }
        var currentTab by remember { mutableIntStateOf(0) } // 0 = Websites, 1 = Keywords

        // Sync tab with pager
        LaunchedEffect(pagerState.currentPage) { currentTab = pagerState.currentPage }

        Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false) // Full Screen
        ) {
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        KavachBlueDark,
                                                                        KavachBlueMedium
                                                                )
                                                )
                                        )
                                        .padding(16.dp)
                ) {
                        // Header
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Text(
                                        text = "Content Blocking",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = onDismiss) {
                                        Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Close",
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Tab Row
                        TabRow(
                                selectedTabIndex = currentTab,
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                indicator = { tabPositions ->
                                        TabRowDefaults.SecondaryIndicator(
                                                Modifier.tabIndicatorOffset(
                                                        tabPositions[currentTab]
                                                ),
                                                color = KavachPurple,
                                                height = 3.dp
                                        )
                                },
                                divider = {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                }
                        ) {
                                Tab(
                                        selected = currentTab == 0,
                                        onClick = {
                                                scope.launch { pagerState.animateScrollToPage(0) }
                                        },
                                        text = {
                                                Text(
                                                        "Websites (${blockedWebsites.size})",
                                                        fontWeight =
                                                                if (currentTab == 0) FontWeight.Bold
                                                                else FontWeight.Medium
                                                )
                                        },
                                        selectedContentColor = Color.White,
                                        unselectedContentColor = Color.White.copy(alpha = 0.5f)
                                )
                                Tab(
                                        selected = currentTab == 1,
                                        onClick = {
                                                scope.launch { pagerState.animateScrollToPage(1) }
                                        },
                                        text = {
                                                Text(
                                                        "Keywords (${blockedKeywords.size})",
                                                        fontWeight =
                                                                if (currentTab == 1) FontWeight.Bold
                                                                else FontWeight.Medium
                                                )
                                        },
                                        selectedContentColor = Color.White,
                                        unselectedContentColor = Color.White.copy(alpha = 0.5f)
                                )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Content
                        Box(modifier = Modifier.weight(1f)) {
                                HorizontalPager(
                                        state = pagerState,
                                        modifier = Modifier.fillMaxSize()
                                ) { page ->
                                        if (page == 0) {
                                                // Website List
                                                BlockingListContent(
                                                        items = blockedWebsites.toList(),
                                                        emptyText =
                                                                "No websites blocked.\nAdd a URL to block it (e.g. reddit.com)",
                                                        itemIcon = Icons.Default.Language,
                                                        isLocked = isBlockingEnabled,
                                                        onDelete = {
                                                                KavachRepository.removeWebKeyword(
                                                                        "WEBSITE",
                                                                        it
                                                                )
                                                        }
                                                )
                                        } else {
                                                // Keyword List
                                                BlockingListContent(
                                                        items = blockedKeywords.toList(),
                                                        emptyText =
                                                                "No keywords blocked.\nAdd a word to block it anywhere (e.g. 'game')",
                                                        itemIcon = Icons.Default.ShortText,
                                                        isLocked = isBlockingEnabled,
                                                        onDelete = {
                                                                KavachRepository.removeWebKeyword(
                                                                        "KEYWORD",
                                                                        it
                                                                )
                                                        }
                                                )
                                        }
                                }
                        }

                        // Bottom Add Button (Always allowed, even if locked)
                        Button(
                                onClick = { showAddItemDialog = true },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachPurple,
                                                contentColor = Color.White
                                        ),
                                modifier =
                                        Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Rule", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                }

                if (showAddItemDialog) {
                        AddItemDialog(
                                type = if (currentTab == 0) "WEBSITE" else "KEYWORD",
                                onDismiss = { showAddItemDialog = false },
                                onAdd = { value ->
                                        KavachRepository.addWebKeyword(
                                                type =
                                                        if (currentTab == 0) "WEBSITE"
                                                        else "KEYWORD",
                                                value = value.trim()
                                        )
                                        showAddItemDialog = false
                                }
                        )
                }
        }
}

@Composable
fun BlockingListContent(
        items: List<String>,
        emptyText: String,
        itemIcon: androidx.compose.ui.graphics.vector.ImageVector,
        isLocked: Boolean,
        onDelete: (String) -> Unit
) {
        if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                                text = emptyText,
                                color = Color.White.copy(alpha = 0.5f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontSize = 16.sp
                        )
                }
        } else {
                LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                        items(items) { item ->
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(Color.White.copy(alpha = 0.08f))
                                                        .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Icon(
                                                imageVector = itemIcon,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(
                                                text = item,
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f)
                                        )

                                        if (!isLocked) {
                                                IconButton(onClick = { onDelete(item) }) {
                                                        Icon(
                                                                Icons.Default.Delete,
                                                                contentDescription = "Delete",
                                                                tint =
                                                                        KavachError.copy(
                                                                                alpha = 0.8f
                                                                        )
                                                        )
                                                }
                                        } else {
                                                Icon(
                                                        Icons.Default.Lock,
                                                        contentDescription = "Locked",
                                                        tint = Color.Gray
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
fun AddItemDialog(type: String, onDismiss: () -> Unit, onAdd: (String) -> Unit) {
        var text by remember { mutableStateOf("") }
        val title = if (type == "WEBSITE") "Block Website" else "Block Keyword"
        val placeholder = if (type == "WEBSITE") "e.g. facebook.com" else "e.g. video games"

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = KavachBlueMedium,
                title = { Text(title, color = Color.White) },
                text = {
                        OutlinedTextField(
                                value = text,
                                onValueChange = { text = it },
                                placeholder = {
                                        Text(placeholder, color = Color.White.copy(alpha = 0.3f))
                                },
                                singleLine = true,
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                cursorColor = KavachPurple,
                                                focusedBorderColor = KavachPurple,
                                                unfocusedBorderColor =
                                                        Color.White.copy(alpha = 0.3f),
                                                focusedContainerColor =
                                                        Color.White.copy(alpha = 0.05f),
                                                unfocusedContainerColor =
                                                        Color.White.copy(alpha = 0.05f)
                                        ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                        )
                },
                confirmButton = {
                        Button(
                                onClick = { if (text.isNotBlank()) onAdd(text) },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachPurple,
                                                contentColor = Color.White
                                        ),
                                enabled = text.isNotBlank()
                        ) { Text("Add") }
                },
                dismissButton = {
                        TextButton(onClick = onDismiss) {
                                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                        }
                }
        )
}
