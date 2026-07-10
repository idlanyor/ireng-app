package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.IrengViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    viewModel: IrengViewModel,
    onLogout: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    isDarkMode: Boolean
) {
    val context = LocalContext.current
    var currentNavigationTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Servers, 2: Tools, 3: Profile

    BackHandler(enabled = currentNavigationTab != 0) {
        currentNavigationTab = 0
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "IrengCloud Manager",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(
                        onClick = { onToggleTheme(!isDarkMode) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentNavigationTab == 0,
                    onClick = { currentNavigationTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (currentNavigationTab == 0) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    selected = currentNavigationTab == 1,
                    onClick = { currentNavigationTab = 1 },
                    icon = {
                        Icon(
                            imageVector = if (currentNavigationTab == 1) Icons.Filled.Dns else Icons.Outlined.Dns,
                            contentDescription = "Servers"
                        )
                    },
                    label = { Text("Servers", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    selected = currentNavigationTab == 2,
                    onClick = { currentNavigationTab = 2 },
                    icon = {
                        Icon(
                            imageVector = if (currentNavigationTab == 2) Icons.Filled.Build else Icons.Outlined.Build,
                            contentDescription = "Admin Tools"
                        )
                    },
                    label = { Text("Admin Tools", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    selected = currentNavigationTab == 3,
                    onClick = { currentNavigationTab = 3 },
                    icon = {
                        Icon(
                            imageVector = if (currentNavigationTab == 3) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = currentNavigationTab,
                transitionSpec = {
                    val animationSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
                    if (targetState > initialState) {
                        (slideInHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { width -> (width * 0.15f).toInt() } + fadeIn(animationSpec = animationSpec))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { width -> (-width * 0.15f).toInt() } + fadeOut(animationSpec = animationSpec))
                    } else {
                        (slideInHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { width -> (-width * 0.15f).toInt() } + fadeIn(animationSpec = animationSpec))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { width -> (width * 0.15f).toInt() } + fadeOut(animationSpec = animationSpec))
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "NavTransition"
            ) { tab ->
                when (tab) {
                    0 -> DashboardScreen(
                         viewModel = viewModel,
                         onNavigateToTab = { currentNavigationTab = it },
                         onLogout = onLogout
                    )
                    1 -> ServersScreen(
                        viewModel = viewModel
                    )
                    2 -> AdminToolsScreen(
                         viewModel = viewModel,
                         onDownloadBackup = { filename ->
                             viewModel.downloadBackup(filename) { bytes ->
                                 if (bytes != null) {
                                     try {
                                         val file = java.io.File(context.cacheDir, filename)
                                         file.writeBytes(bytes)
                                         Toast.makeText(context, "Backup saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                                     } catch (e: Exception) {
                                         Toast.makeText(context, "Write failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                     }
                                 }
                             }
                         },
                         onExportUsersExcel = {
                             viewModel.exportUsersExcel { bytes ->
                                 if (bytes != null) {
                                     try {
                                         val file = java.io.File(context.cacheDir, "users_export.xlsx")
                                         file.writeBytes(bytes)
                                         Toast.makeText(context, "Export saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                                     } catch (e: Exception) {
                                         Toast.makeText(context, "Export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                     }
                                 }
                             }
                         },
                         onImportUsersExcel = { bytes, name -> viewModel.importUsersExcel(bytes, name) }
                    )
                    3 -> ProfileScreen(
                        viewModel = viewModel,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
