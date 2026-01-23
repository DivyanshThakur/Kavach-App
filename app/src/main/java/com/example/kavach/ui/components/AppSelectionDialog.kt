package com.example.kavach.ui.components

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.util.KavachPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppInfo(val name: String, val packageName: String, val icon: Drawable)

@Composable
fun AppSelectionDialog(onDismiss: () -> Unit, isBlockingEnabled: Boolean) {
  val context = LocalContext.current

  // State
  var searchQuery by remember { mutableStateOf("") }
  var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }
  var appToBlock by remember { mutableStateOf<AppInfo?>(null) }

  // Preferences State
  var blockedPackageNames by remember {
    mutableStateOf(KavachPreferences.getCustomBlockedApps(context))
  }

  // Load Apps Effect
  LaunchedEffect(Unit) {
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)
      val apps =
              packages
                      .mapNotNull { packageInfo ->
                        val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null

                        // Filter Logic:
                        // 1. Must have a launch intent (user-facing)
                        // 2. Must NOT be the current app (com.example.kavach)
                        // 3. Must NOT be a system app, UNLESS it is an updated system app

                        val isSelf = packageInfo.packageName == context.packageName
                        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                        val isUpdatedSystem =
                                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

                        if (!isSelf &&
                                        pm.getLaunchIntentForPackage(packageInfo.packageName) !=
                                                null &&
                                        (!isSystem || isUpdatedSystem)
                        ) {
                          AppInfo(
                                  name = pm.getApplicationLabel(appInfo).toString(),
                                  packageName = packageInfo.packageName,
                                  icon = pm.getApplicationIcon(appInfo)
                          )
                        } else {
                          null
                        }
                      }
                      .sortedBy { it.name.lowercase() }

      withContext(Dispatchers.Main) {
        installedApps = apps
        isLoading = false
      }
    }
  }

  // Filter Logic
  val filteredInstalledApps =
          remember(installedApps, searchQuery, blockedPackageNames) {
            installedApps.filter { app ->
              (searchQuery.isEmpty() || app.name.contains(searchQuery, ignoreCase = true)) &&
                      !blockedPackageNames.contains(app.packageName)
            }
          }

  val blockedAppsList =
          remember(installedApps, blockedPackageNames, searchQuery) {
            blockedPackageNames
                    .mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }
                    .filter { app ->
                      searchQuery.isEmpty() || app.name.contains(searchQuery, ignoreCase = true)
                    }
          }

  Dialog(
          onDismissRequest = onDismiss,
          properties = DialogProperties(usePlatformDefaultWidth = false) // Full Screen
  ) {
    Column(
            modifier =
                    Modifier.fillMaxSize()
                            .background(
                                    Brush.verticalGradient(
                                            colors = listOf(Color(0xFF1a1a2e), Color(0xFF16213e))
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
                text = "Manage Blocked Apps",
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

      // Pager State
      val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { 2 })
      val scope = rememberCoroutineScope()

      // Tabs
      TabRow(
              selectedTabIndex = pagerState.currentPage,
              containerColor = Color.Transparent,
              contentColor = Color.White,
              indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                        color = KavachPurple,
                        height = 3.dp
                )
              },
              divider = { HorizontalDivider(color = Color.White.copy(alpha = 0.1f)) }
      ) {
        Tab(
                selected = pagerState.currentPage == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                text = {
                  Text(
                          "Installed Apps",
                          fontWeight =
                                  if (pagerState.currentPage == 0) FontWeight.Bold
                                  else FontWeight.Medium
                  )
                },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.White.copy(alpha = 0.5f)
        )
        Tab(
                selected = pagerState.currentPage == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                text = {
                  Text(
                          "Blocked Apps (${blockedPackageNames.size})",
                          fontWeight =
                                  if (pagerState.currentPage == 1) FontWeight.Bold
                                  else FontWeight.Medium
                  )
                },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.White.copy(alpha = 0.5f)
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Search Bar
      OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              modifier = Modifier.fillMaxWidth(),
              placeholder = { Text("Search apps...", color = Color.White.copy(alpha = 0.5f)) },
              leadingIcon = {
                Icon(Icons.Default.Search, null, tint = Color.White.copy(alpha = 0.5f))
              },
              colors =
                      OutlinedTextFieldDefaults.colors(
                              focusedTextColor = Color.White,
                              unfocusedTextColor = Color.White,
                              focusedBorderColor = KavachPurple,
                              unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                              cursorColor = KavachPurple,
                              focusedContainerColor = Color.White.copy(alpha = 0.05f),
                              unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                      ),
              shape = RoundedCornerShape(16.dp),
              singleLine = true
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Content with HorizontalPager
      if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = KavachPurple)
        }
      } else {
        androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true
        ) { page ->
          when (page) {
            0 -> {
              // Installed Apps Tab
              LazyColumn(
                      modifier = Modifier.fillMaxSize(),
                      verticalArrangement = Arrangement.spacedBy(10.dp),
                      contentPadding = PaddingValues(bottom = 16.dp)
              ) {
                items(filteredInstalledApps) { app ->
                  AppItem(
                          app = app,
                          actionIcon =
                                  @Composable
                                  {
                                    Icon(Icons.Default.Add, null, tint = Color(0xFF4ade80))
                                  },
                          onAction = { appToBlock = app }
                  )
                }
              }
            }
            1 -> {
              // Blocked Apps Tab
              LazyColumn(
                      modifier = Modifier.fillMaxSize(),
                      verticalArrangement = Arrangement.spacedBy(10.dp),
                      contentPadding = PaddingValues(bottom = 16.dp)
              ) {
                items(blockedAppsList) { app ->
                  val canRemove = !isBlockingEnabled

                  AppItem(
                          app = app,
                          actionIcon =
                                  @Composable
                                  {
                                    if (canRemove) {
                                      Icon(Icons.Default.Delete, null, tint = Color(0xFFef4444))
                                    } else {
                                      Icon(Icons.Default.Lock, null, tint = Color.Gray)
                                    }
                                  },
                          onAction = {
                            if (canRemove) {
                              KavachPreferences.removeCustomBlockedApp(context, app.packageName)
                              blockedPackageNames = blockedPackageNames - app.packageName
                              Toast.makeText(context, "Unblocked ${app.name}", Toast.LENGTH_SHORT)
                                      .show()
                            } else {
                              Toast.makeText(
                                              context,
                                              "Disable protection to remove apps",
                                              Toast.LENGTH_SHORT
                                      )
                                      .show()
                            }
                          }
                  )
                }
                if (blockedAppsList.isEmpty()) {
                  item {
                    Box(
                            modifier = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                    ) {
                      Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                                "No Apps Blocked",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                                "Add apps from the Installed Apps tab",
                                color = Color.White.copy(alpha = 0.5f)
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

      if (appToBlock != null) {
        AlertDialog(
                onDismissRequest = { appToBlock = null },
                title = { Text(text = "Block App?") },
                text = {
                  Text("Are you sure you want to add ${appToBlock?.name} to the blocklist?")
                },
                confirmButton = {
                  Button(
                          onClick = {
                            appToBlock?.let { app ->
                              KavachPreferences.addCustomBlockedApp(context, app.packageName)
                              blockedPackageNames = blockedPackageNames + app.packageName
                              Toast.makeText(context, "Blocked ${app.name}", Toast.LENGTH_SHORT)
                                      .show()
                            }
                            appToBlock = null
                          },
                          colors =
                                  ButtonDefaults.buttonColors(
                                          containerColor = KavachPurple,
                                          contentColor = Color.White
                                  )
                  ) { Text("Block") }
                },
                dismissButton = {
                  TextButton(onClick = { appToBlock = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                  }
                },
                containerColor = Color(0xFF16213e),
                titleContentColor = Color.White,
                textContentColor = Color.White
        )
      }
    }
  }
}

@Composable
fun AppItem(app: AppInfo, actionIcon: @Composable () -> Unit, onAction: () -> Unit) {
  Row(
          modifier =
                  Modifier.fillMaxWidth()
                          .clip(RoundedCornerShape(16.dp))
                          .background(Color.White.copy(alpha = 0.08f))
                          .clickable(onClick = onAction)
                          .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
  ) {
    Image(
            bitmap = app.icon.toBitmap().asImageBitmap(),
            contentDescription = null,
            modifier = Modifier.size(48.dp)
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
            text = app.name,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
    )
    IconButton(onClick = onAction) { actionIcon() }
  }
}
