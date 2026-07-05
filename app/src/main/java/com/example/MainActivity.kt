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
                val lxcList by viewModel.lxcServers.collectAsStateWithLifecycle()
                val kvmList by viewModel.kvmServers.collectAsStateWithLifecycle()
                val usersList by viewModel.users.collectAsStateWithLifecycle()
                val couponsList by viewModel.coupons.collectAsStateWithLifecycle()
                val ticketsList by viewModel.tickets.collectAsStateWithLifecycle()
                val backupsList by viewModel.backups.collectAsStateWithLifecycle()
                val productsList by viewModel.products.collectAsStateWithLifecycle()
                val statsResponse by viewModel.dashboardStats.collectAsStateWithLifecycle()
                val nodeHealthState by viewModel.nodeHealth.collectAsStateWithLifecycle()
                val lxcNetworkingState by viewModel.lxcNetworking.collectAsStateWithLifecycle()
                val blogPostsList by viewModel.blogPosts.collectAsStateWithLifecycle()
                val siteSettingsList by viewModel.siteSettings.collectAsStateWithLifecycle()
                val couponValidationResult by viewModel.couponValidationResult.collectAsStateWithLifecycle()

                // Client data states
                val clientProfile by viewModel.clientProfile.collectAsStateWithLifecycle()
                val clientLxcServers by viewModel.clientLxcServers.collectAsStateWithLifecycle()
                val clientKvmServers by viewModel.clientKvmServers.collectAsStateWithLifecycle()
                val clientProducts by viewModel.clientProducts.collectAsStateWithLifecycle()
                val clientTickets by viewModel.clientTickets.collectAsStateWithLifecycle()
                val clientTicketDetail by viewModel.clientTicketDetail.collectAsStateWithLifecycle()
                val clientApiTokens by viewModel.clientApiTokens.collectAsStateWithLifecycle()
                val clientLxcNodes by viewModel.clientLxcNodes.collectAsStateWithLifecycle()
                val clientNewToken by viewModel.clientNewToken.collectAsStateWithLifecycle()
                val clientIsLoading by viewModel.clientIsLoading.collectAsStateWithLifecycle()
                val clientLookingGlassResult by viewModel.clientLookingGlassResult.collectAsStateWithLifecycle()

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
                                             onNavigateToTab = { currentNavigationTab = it },
                                            statsResponse = statsResponse,
                                            session = session,
                                            onRefresh = { viewModel.refreshAll() },
                                            onToggleDemo = { viewModel.toggleDemoMode(it) },
                                            onLogout = {
                                                hasLoggedOut = true
                                                isUserAuthenticated = false
                                                viewModel.logout()
                                            },
                                            isLoading = isLoading
                                        )
                                        1 -> ServersScreen(
                                            lxcList = lxcList,
                                            kvmList = kvmList,
                                            usersList = usersList,
                                            onPowerAction = { id, act -> viewModel.triggerLxcPower(id, act) },
                                            onRepairSsh = { id -> viewModel.repairLxcSsh(id) },
                                            onRenewLxc = { id -> viewModel.renewLxc(id) },
                                            onDeleteLxc = { id -> viewModel.deleteLxc(id) },
                                            onSyncProxmox = { viewModel.syncLxcFromProxmox() },
                                            onCreateLxc = { hostname, node, uId, ram, cpu, disk ->
                                                viewModel.createLxc(hostname, node, uId, ram, cpu, disk)
                                            },
                                            onAttachLxc = { uId, vmid, node, rootPass, sshPort ->
                                                viewModel.attachExistingLxc(uId, vmid, node, rootPass, sshPort, null, null, null, null, null, null, null, null, null)
                                            },
                                            onMigrateLxc = { id, targetNode -> viewModel.migrateLxc(id, targetNode, online = true, targetStorage = null) },
                                            onSetDueDateLxc = { id, dateStr -> viewModel.setLxcDueDate(id, dateStr) },
                                            onCreateKvm = { hostname, plan, ram, cpu, disk, ip, uId ->
                                                viewModel.createKvm(hostname, plan, ram, cpu, disk, ip, uId)
                                            },
                                            onRenewKvm = { id -> viewModel.renewKvm(id) },
                                            onRenewKvmFromBalance = { id -> viewModel.renewKvmFromBalance(id) },
                                            onDeleteKvm = { id -> viewModel.deleteKvm(id) },
                                            onUpdateKvm = { id, request -> viewModel.updateKvm(id, request) }
                                        )
                                        2 -> AdminToolsScreen(
                                             users = usersList,
                                             coupons = couponsList,
                                             tickets = ticketsList,
                                             backups = backupsList,
                                             products = productsList,
                                             blogPosts = blogPostsList,
                                             siteSettings = siteSettingsList,
                                             onCreateUser = { name, email, role, wa -> viewModel.createUser(name, email, role, wa) },
                                             onEditUser = { id, name, email, role, wa -> viewModel.editUser(id, name, email, role, wa) },
                                             onDeleteUser = { id -> viewModel.deleteUser(id) },
                                             onAdjustBalance = { id, dir, amt, reason -> viewModel.adjustUserBalance(id, dir, amt, reason) },
                                             onCreateCoupon = { code, type, scope, value, desc -> viewModel.createCoupon(code, type, scope, value, desc) },
                                             onDeleteCoupon = { id -> viewModel.deleteCoupon(id) },
                                             onReplyTicket = { id, msg -> viewModel.replyToTicket(id, msg) },
                                             onUpdateTicketStatus = { id, status -> viewModel.updateTicketStatus(id, status) },
                                             onCreateBackup = { viewModel.createBackup() },
                                             onRestoreBackup = { name -> viewModel.restoreBackup(name) },
                                             onDeleteBackup = { name -> viewModel.deleteBackup(name) },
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
                                             onCreateProduct = { name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active ->
                                                 viewModel.createProduct(name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
                                             },
                                             onEditProduct = { id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active ->
                                                 viewModel.editProduct(id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
                                             },
                                             onDeleteProduct = { id -> viewModel.deleteProduct(id) },
                                             currencyFormatter = currencyFormatter,
                                             nodeHealth = nodeHealthState,
                                             lxcNetworking = lxcNetworkingState,
                                             onRefreshNodeHealth = { viewModel.fetchLxcNodeHealth() },
                                             onRefreshNetworking = { viewModel.fetchLxcNetworking() },
                                             onSyncSshPorts = { viewModel.syncLxcSshPorts() },
                                             onReconcilePortForward = { dbId -> viewModel.reconcilePortForward(dbId) },
                                             onRemoveUnauthorizedPortForward = { node, proto, extPort, intIp, intPort ->
                                                 viewModel.removeUnauthorizedPortForward(node, proto, extPort, intIp, intPort)
                                             },
                                             onReconcileDomain = { dbId -> viewModel.reconcileDomain(dbId) },
                                             onRemoveUnauthorizedDomain = { node, dom ->
                                                 viewModel.removeUnauthorizedDomain(node, dom)
                                             },
                                             onAssignPortForward = { node, proto, extPort, intIp, intPort, uId, desc ->
                                                 viewModel.assignPortForward(node, proto, extPort, intIp, intPort, uId, desc)
                                             },
                                             onAssignDomain = { node, dom, intIp, intPort, uId ->
                                                 viewModel.assignDomain(node, dom, intIp, intPort, uId)
                                             },
                                             onCreatePost = { title, content, img, pub -> viewModel.createBlogPost(title, content, img, pub) },
                                             onEditPost = { id, title, content, img, pub -> viewModel.editBlogPost(id, title, content, img, pub) },
                                             onDeletePost = { id -> viewModel.deleteBlogPost(id) },
                                             onUpdateSettings = { settings -> viewModel.updateSiteSettings(settings) },
                                             onTestWebhook = { viewModel.testLandingWebhook() },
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
                                             onImportUsersExcel = { bytes, name -> viewModel.importUsersExcel(bytes, name) },
                                             couponValidationResult = couponValidationResult,
                                             onValidateCoupon = { code, prodId, type, months -> viewModel.validateCoupon(code, prodId, type, months) },
                                             onClearCouponValidation = { viewModel.clearCouponValidation() }
                                         )
                                        3 -> ProfileScreen(
                                            session = session,
                                            lxcCount = lxcList.size,
                                            kvmCount = kvmList.size,
                                            userCount = usersList.size,
                                            onLogout = {
                                                hasLoggedOut = true
                                                isUserAuthenticated = false
                                                viewModel.logout()
                                            },
                                            currencyFormatter = currencyFormatter
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // ═══════════ CLIENT INTERFACE ═══════════
                        ClientScreen(
                            token = session?.token ?: "",
                            profile = clientProfile,
                            lxcServers = clientLxcServers,
                            kvmServers = clientKvmServers,
                            products = clientProducts,
                            tickets = clientTickets,
                            ticketDetail = clientTicketDetail,
                            apiTokens = clientApiTokens,
                            lxcNodes = clientLxcNodes,
                            newToken = clientNewToken,
                            isLoading = clientIsLoading,
                            lookingGlassResult = clientLookingGlassResult,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                viewModel.logout()
                            },
                            onRefresh = { viewModel.refreshClientDataFromSession() },
                            onLxcPower = { id, act -> viewModel.clientLxcPowerAction(session?.token ?: "", id, act) },
                            onLxcRenew = { id -> viewModel.clientLxcRenew(session?.token ?: "", id) },
                            onLxcRepairSsh = { id -> viewModel.clientLxcRepairSsh(session?.token ?: "", id) },
                            onKvmRenew = { id -> viewModel.clientKvmRenew(session?.token ?: "", id) },
                            onFetchTicketDetail = { extId -> viewModel.fetchClientTicketDetail(session?.token ?: "", extId) },
                            onReplyTicket = { extId, msg -> viewModel.clientReplyToTicket(session?.token ?: "", extId, msg) },
                            onCloseTicket = { extId -> viewModel.clientCloseTicket(session?.token ?: "", extId) },
                            onReopenTicket = { extId -> viewModel.clientReopenTicket(session?.token ?: "", extId) },
                            onCreateTicket = { subj, msg, cat, pri -> viewModel.clientCreateTicket(session?.token ?: "", subj, msg, cat, pri) },
                            onCreateApiToken = { name -> viewModel.clientCreateApiToken(session?.token ?: "", name) },
                            onDeleteApiToken = { id -> viewModel.clientDeleteApiToken(session?.token ?: "", id) },
                            onCreateLxcOrder = { prodId, months, coupon, node ->
                                viewModel.clientOrderLxc(session?.token ?: "", prodId, months, coupon, node)
                            },
                            onClearNewToken = { viewModel.clientClearNewToken() },
                            onRunLookingGlass = { host, cmd -> viewModel.clientRunLookingGlass(session?.token ?: "", host, cmd) },
                            onClearLookingGlass = { viewModel.clientClearLookingGlass() },
                            onFetchNodes = { viewModel.fetchClientLxcNodes(session?.token ?: "") }
                        )
                    }
                }
            }
        }
    }
}
