package com.example.ui.screens.client

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.screens.ClientInvoicesTab
import com.example.ui.screens.ClientKvmTab
import com.example.ui.screens.ClientLxcTab
import com.example.ui.screens.ClientOverviewTab
import com.example.ui.screens.ClientProductsTab
import com.example.ui.screens.ClientTicketsTab
import com.example.ui.screens.ClientTokensTab
import com.example.ui.screens.ClientToolsTab
import com.example.ui.screens.ToolMenuCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.IrengViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Client shell with a 4-tab bottom navigation: Dashboard, Tickets, Invoice, Others.
 * Mirrors the AdminMainScreen pattern (Scaffold + NavigationBar + Int tab + AnimatedContent).
 *
 * Sprint 0: navigation skeleton. Tabs reuse existing Client*Tab composables as placeholders
 * until per-domain sprints rewire them to the v2 API endpoints.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientMainScreen(
    viewModel: IrengViewModel,
    onLogout: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    isDarkMode: Boolean
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val token = session?.token ?: ""
    val profile by viewModel.clientProfile.collectAsStateWithLifecycle()
    val isLoading by viewModel.clientIsLoading.collectAsStateWithLifecycle()

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    // 0: Dashboard, 1: Tickets, 2: Invoice, 3: Others
    var activeTab by remember { mutableStateOf(0) }

    // Tickets tab local state (hoisted from the old ClientScreen)
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var replyMessage by remember { mutableStateOf("") }

    BackHandler(enabled = activeTab != 0) { activeTab = 0 }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "IrengCloud Client",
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
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(if (activeTab == 0) Icons.Filled.Dashboard else Icons.Outlined.Dashboard, "Dashboard") },
                    label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(if (activeTab == 1) Icons.Filled.SupportAgent else Icons.Outlined.SupportAgent, "Tickets") },
                    label = { Text("Tickets", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(if (activeTab == 2) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong, "Invoice") },
                    label = { Text("Invoice", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(if (activeTab == 3) Icons.Filled.Apps else Icons.Outlined.Apps, "Others") },
                    label = { Text("Others", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = itemColors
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
                targetState = activeTab,
                transitionSpec = {
                    val anim = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { w -> (w * 0.15f).toInt() } + fadeIn(anim))
                            .togetherWith(slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { w -> (-w * 0.15f).toInt() } + fadeOut(anim))
                    } else {
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { w -> (-w * 0.15f).toInt() } + fadeIn(anim))
                            .togetherWith(slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { w -> (w * 0.15f).toInt() } + fadeOut(anim))
                    }.using(SizeTransform(clip = false))
                },
                label = "ClientNavTransition"
            ) { tab ->
                when (tab) {
                    0 -> Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        ClientDashboardTab(
                            profileFlow = viewModel.clientProfile,
                            lxcServersFlow = viewModel.clientLxcServers,
                            kvmServersFlow = viewModel.clientKvmServers,
                            ticketsFlow = viewModel.clientTickets,
                            apiTokensFlow = viewModel.clientApiTokens,
                            statsFlow = viewModel.clientDashboardStats,
                            currencyFormatter = currencyFormatter,
                            isLoading = isLoading,
                            onRefresh = { viewModel.refreshClientDataFromSession() }
                        )
                    }
                    1 -> Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        ClientTicketsTab(
                            ticketsFlow = viewModel.clientTickets,
                            ticketDetailFlow = viewModel.clientTicketDetail,
                            selectedTicketId = selectedTicketId,
                            onSelectTicket = { extId -> viewModel.fetchClientTicketDetail(token, extId) },
                            onBack = { selectedTicketId = null },
                            replyMessage = replyMessage,
                            onReplyMessageChange = { replyMessage = it },
                            onSendReply = {
                                if (selectedTicketId != null) {
                                    viewModel.clientReplyToTicket(token, selectedTicketId!!, replyMessage)
                                    replyMessage = ""
                                }
                            },
                            onClose = { externalId -> viewModel.clientCloseTicket(token, externalId); selectedTicketId = null },
                            onReopen = { externalId -> viewModel.clientReopenTicket(token, externalId); selectedTicketId = null }
                        )
                    }
                    2 -> Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        ClientInvoicesTab(
                            invoicesFlow = viewModel.clientInvoices,
                            invoiceDetailFlow = viewModel.clientInvoiceDetail,
                            currencyFormatter = currencyFormatter,
                            onSelectInvoice = { extId -> viewModel.fetchClientInvoiceDetail(token, extId) },
                            onClearDetail = { viewModel.clientClearInvoiceDetail() },
                            onRefresh = { viewModel.refreshClientDataFromSession() }
                        )
                    }
                    3 -> ClientOthersTab(
                        viewModel = viewModel,
                        token = token,
                        currencyFormatter = currencyFormatter,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

// ===================== DASHBOARD TAB (Sprint 0 placeholder, reuses Overview) =====================

@Composable
private fun ClientDashboardTab(
    profileFlow: StateFlow<ClientProfile?>,
    lxcServersFlow: StateFlow<List<ClientLxcServer>>,
    kvmServersFlow: StateFlow<List<ClientKvmServer>>,
    ticketsFlow: StateFlow<List<ClientTicket>>,
    apiTokensFlow: StateFlow<List<ClientApiToken>>,
    statsFlow: StateFlow<ClientDashboardStats?>,
    currencyFormatter: NumberFormat,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    val profile by profileFlow.collectAsStateWithLifecycle()
    val stats by statsFlow.collectAsStateWithLifecycle()
    val currentProfile = profile

    Column(modifier = Modifier.fillMaxSize()) {
        // Profile header bar (fixed at top, not scrollable).
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)), CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (currentProfile?.name?.take(1) ?: "C").uppercase(),
                        color = MaterialTheme.colorScheme.primary, fontSize = 22.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(currentProfile?.name ?: "Client", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(currentProfile?.email ?: "-", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
        // Dashboard stat cards from /client/dashboard-stats
        val s = stats
        if (s != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClientStatTile(
                    label = "Servers",
                    value = "${s.totalServers}",
                    sub = "${s.activeServers} active",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ClientStatTile(
                    label = "Unpaid",
                    value = "${s.unpaidInvoices}",
                    sub = "${s.totalInvoices} total",
                    accent = WarningOrange,
                    modifier = Modifier.weight(1f)
                )
                ClientStatTile(
                    label = "Balance",
                    value = currencyFormatter.format(s.balance ?: 0.0),
                    sub = "${s.openTickets} open tickets",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Overview content fills remaining space (bounded height, so its internal
        // LazyColumn is measured correctly — no infinite-height nesting).
        Box(modifier = Modifier.weight(1f)) {
            ClientOverviewTab(
                profileFlow = profileFlow,
                lxcServersFlow = lxcServersFlow,
                kvmServersFlow = kvmServersFlow,
                ticketsFlow = ticketsFlow,
                apiTokensFlow = apiTokensFlow,
                currencyFormatter = currencyFormatter
            )
        }
    }
}

// ===================== DASHBOARD STAT TILE =====================

@Composable
private fun ClientStatTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)) {
            Text(
                text = label.uppercase(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = sub,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

// ===================== OTHERS TAB (grid menu + sub-screen navigation) =====================

@Composable
private fun ClientOthersTab(
    viewModel: IrengViewModel,
    token: String,
    currencyFormatter: NumberFormat,
    onLogout: () -> Unit
) {
    // null: grid menu, 1: Profile, 2: LXC, 3: KVM, 4: Products, 5: Tokens, 6: Tools
    var activeSubTool by remember { mutableStateOf<Int?>(null) }
    var expandedLxcId by remember { mutableStateOf<Int?>(null) }
    var expandedKvmId by remember { mutableStateOf<Int?>(null) }

    BackHandler(enabled = activeSubTool != null) { activeSubTool = null }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = activeSubTool,
            transitionSpec = {
                if (targetState != null) {
                    slideInHorizontally { w -> w } + fadeIn() togetherWith slideOutHorizontally { w -> -w } + fadeOut()
                } else {
                    slideInHorizontally { w -> -w } + fadeIn() togetherWith slideOutHorizontally { w -> w } + fadeOut()
                }
            },
            label = "OthersSubTool"
        ) { subTool ->
            if (subTool == null) {
                OthersGridMenu(onToolSelected = { activeSubTool = it })
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { activeSubTool = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (subTool) {
                                1 -> "My Profile"
                                2 -> "LXC Servers"
                                3 -> "KVM Servers"
                                4 -> "Products"
                                5 -> "API Tokens"
                                6 -> "Network Tools"
                                else -> ""
                            },
                            color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        when (subTool) {
                            1 -> OthersProfileView(viewModel = viewModel, onLogout = onLogout)
                            2 -> ClientLxcTab(
                                serversFlow = viewModel.clientLxcServers,
                                expandedId = expandedLxcId,
                                onToggleExpand = { expandedLxcId = if (expandedLxcId == it) null else it },
                                onPower = { id, act -> viewModel.clientLxcPowerAction(token, id, act) },
                                onRenew = { id -> viewModel.clientLxcRenew(token, id) },
                                onRepairSsh = { id -> viewModel.clientLxcRepairSsh(token, id) },
                                currencyFormatter = currencyFormatter
                            )
                            3 -> ClientKvmTab(
                                serversFlow = viewModel.clientKvmServers,
                                expandedId = expandedKvmId,
                                onToggleExpand = { expandedKvmId = if (expandedKvmId == it) null else it },
                                onRenew = { id -> viewModel.clientKvmRenew(token, id) },
                                currencyFormatter = currencyFormatter
                            )
                            4 -> ClientProductsTab(
                                productsFlow = viewModel.clientProducts,
                                currencyFormatter = currencyFormatter,
                                onCreateOrder = { prodId, months, coupon, node ->
                                    viewModel.clientOrderLxc(token, prodId, months, coupon, node)
                                }
                            )
                            5 -> ClientTokensTab(
                                tokensFlow = viewModel.clientApiTokens,
                                newTokenFlow = viewModel.clientNewToken,
                                onClearNewToken = { viewModel.clientClearNewToken() },
                                onCreateToken = { name -> viewModel.clientCreateApiToken(token, name) },
                                onDeleteToken = { id -> viewModel.clientDeleteApiToken(token, id) }
                            )
                            6 -> ClientToolsTab(
                                lookingGlassResultFlow = viewModel.clientLookingGlassResult,
                                onRunLookingGlass = { host, cmd -> viewModel.clientRunLookingGlass(token, host, cmd) },
                                onClearLookingGlass = { viewModel.clientClearLookingGlass() },
                                onFetchNodes = { viewModel.fetchClientLxcNodes(token) },
                                nodesFlow = viewModel.clientLxcNodes
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OthersGridMenu(onToolSelected: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "MORE",
            color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 10.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("My Profile", "Account info & settings", Icons.Default.Person, MaterialTheme.colorScheme.primary) { onToolSelected(1) }
            }
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("LXC Servers", "Manage containers, power & SSH", Icons.Default.Dns, MaterialTheme.colorScheme.secondary) { onToolSelected(2) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("KVM Servers", "Virtual machines & renewals", Icons.Default.DeveloperBoard, MaterialTheme.colorScheme.tertiary) { onToolSelected(3) }
            }
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("Products", "Order hosting packages", Icons.Default.ShoppingBag, MaterialTheme.colorScheme.error) { onToolSelected(4) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("API Tokens", "Personal access tokens", Icons.Default.VpnKey, SuccessGreen) { onToolSelected(5) }
            }
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard("Network Tools", "Looking glass & nodes", Icons.Default.Build, MaterialTheme.colorScheme.primary) { onToolSelected(6) }
            }
        }
    }
}

@Composable
private fun OthersProfileView(viewModel: IrengViewModel, onLogout: () -> Unit) {
    val profile by viewModel.clientProfile.collectAsStateWithLifecycle()
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }
    val p = profile
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)), CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (p?.name?.take(1) ?: "C").uppercase(),
                            color = MaterialTheme.colorScheme.primary, fontSize = 26.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(p?.name ?: "Client", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(p?.email ?: "-", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("BALANCE", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        currencyFormatter.format(p?.balance?.toDoubleOrNull() ?: 0.0),
                        color = SuccessGreen, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACCOUNT DETAILS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileRow("Account ID", "#${p?.id ?: "-"}")
                    if (p?.role != null) ProfileRow("Role", p.role.uppercase())
                    if (p?.whatsapp != null) ProfileRow("WhatsApp", p.whatsapp)
                    if (p?.googleId != null) ProfileRow("Google Linked", "Yes")
                    if (p?.pteroEmail != null) ProfileRow("App Server Email", p.pteroEmail)
                    if (p?.createdAt != null) ProfileRow("Member Since", p.createdAt.take(10))
                }
            }
        }
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
    }
}
