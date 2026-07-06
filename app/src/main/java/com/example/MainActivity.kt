package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.IrengViewModel
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: IrengViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val session by viewModel.session.collectAsStateWithLifecycle()
                val userRole by viewModel.userRole.collectAsStateWithLifecycle()
                val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

                // State representing current main destination screen if logged in
                var currentNavigationTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Servers, 2: Tools, 3: Profile
                var isUserAuthenticated by remember { mutableStateOf(false) }
                var hasLoggedOut by remember { mutableStateOf(false) }

                val currencyFormatter = remember {
                    NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
                        maximumFractionDigits = 0
                    }
                }

                // Handle status messages via toasts
                LaunchedEffect(Unit) {
                    viewModel.statusMessage.collect { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }

                // Auto-authenticate if token is present; auto-load client data for returning client users
                LaunchedEffect(session) {
                    session?.let {
                        if (!hasLoggedOut && it.token != null) {
                            isUserAuthenticated = true
                        } else if (it.token == null) {
                            isUserAuthenticated = false
                        }
                    }
                }

                // Detect role changes and load appropriate data
                val isAdminRole = userRole == "admin" || userRole == "user"

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SlateBackground
                ) {
                    if (!isUserAuthenticated) {
                        LoginScreen(
                            onLoginSuccess = {
                                hasLoggedOut = false
                                isUserAuthenticated = true
                            },
                            onLoginClick = { user, pass ->
                                viewModel.login("https://irengcloud.net/api", user, pass) { success ->
                                    if (success) {
                                        hasLoggedOut = false
                                        isUserAuthenticated = true
                                    }
                                }
                            },
                            onGoogleLoginClick = { email, idToken ->
                                viewModel.loginWithGoogle(email, idToken) { success ->
                                    if (success) {
                                        hasLoggedOut = false
                                        isUserAuthenticated = true
                                    }
                                }
                            },
                            isLoading = isLoading
                        )
                    } else if (isAdminRole) {
                        // ═══════════ ADMIN INTERFACE ═══════════
                        BackHandler(enabled = currentNavigationTab != 0) {
                            currentNavigationTab = 0
                        }
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                NavigationBar(
                                    containerColor = SlateSurface,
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
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = SlateSurfaceElevated,
                                            unselectedIconColor = NeutralMuted,
                                            unselectedTextColor = NeutralMuted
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
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = SlateSurfaceElevated,
                                            unselectedIconColor = NeutralMuted,
                                            unselectedTextColor = NeutralMuted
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
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = SlateSurfaceElevated,
                                            unselectedIconColor = NeutralMuted,
                                            unselectedTextColor = NeutralMuted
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
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = SlateSurfaceElevated,
                                            unselectedIconColor = NeutralMuted,
                                            unselectedTextColor = NeutralMuted
                                        )
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .background(SlateBackground)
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
                                             onLogout = {
                                                 hasLoggedOut = true
                                                 isUserAuthenticated = false
                                                 viewModel.logout()
                                             }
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
                                                             val file = java.io.File(this@MainActivity.cacheDir, filename)
                                                             file.writeBytes(bytes)
                                                             Toast.makeText(this@MainActivity, "Backup saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                                                         } catch (e: Exception) {
                                                             Toast.makeText(this@MainActivity, "Write failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                         }
                                                     }
                                                 }
                                             },
                                             onExportUsersExcel = {
                                                 viewModel.exportUsersExcel { bytes ->
                                                     if (bytes != null) {
                                                         try {
                                                             val file = java.io.File(this@MainActivity.cacheDir, "users_export.xlsx")
                                                             file.writeBytes(bytes)
                                                             Toast.makeText(this@MainActivity, "Export saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                                                         } catch (e: Exception) {
                                                             Toast.makeText(this@MainActivity, "Export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                         }
                                                     }
                                                 }
                                             },
                                             onImportUsersExcel = { bytes, name -> viewModel.importUsersExcel(bytes, name) }
                                        )
                                        3 -> ProfileScreen(
                                            viewModel = viewModel,
                                            onLogout = {
                                                hasLoggedOut = true
                                                isUserAuthenticated = false
                                                viewModel.logout()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // ═══════════ CLIENT INTERFACE ═══════════
                        ClientScreen(
                            viewModel = viewModel,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                viewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }
}
