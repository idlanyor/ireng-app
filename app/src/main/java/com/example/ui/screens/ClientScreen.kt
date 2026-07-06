package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.IrengViewModel

@Composable
fun ClientScreen(
    viewModel: IrengViewModel,
    onLogout: () -> Unit
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val token = session?.token ?: ""
    val profile by viewModel.clientProfile.collectAsStateWithLifecycle()
    val lxcServers by viewModel.clientLxcServers.collectAsStateWithLifecycle()
    val kvmServers by viewModel.clientKvmServers.collectAsStateWithLifecycle()
    val products by viewModel.clientProducts.collectAsStateWithLifecycle()
    val tickets by viewModel.clientTickets.collectAsStateWithLifecycle()
    val ticketDetail by viewModel.clientTicketDetail.collectAsStateWithLifecycle()
    val apiTokens by viewModel.clientApiTokens.collectAsStateWithLifecycle()
    val lxcNodes by viewModel.clientLxcNodes.collectAsStateWithLifecycle()
    val newToken by viewModel.clientNewToken.collectAsStateWithLifecycle()
    val isLoading by viewModel.clientIsLoading.collectAsStateWithLifecycle()
    val lookingGlassResult by viewModel.clientLookingGlassResult.collectAsStateWithLifecycle()

    val onRefresh: () -> Unit = { viewModel.refreshClientDataFromSession() }
    val onLxcPower: (Int, String) -> Unit = { id, act -> viewModel.clientLxcPowerAction(token, id, act) }
    val onLxcRenew: (Int) -> Unit = { id -> viewModel.clientLxcRenew(token, id) }
    val onLxcRepairSsh: (Int) -> Unit = { id -> viewModel.clientLxcRepairSsh(token, id) }
    val onKvmRenew: (Int) -> Unit = { id -> viewModel.clientKvmRenew(token, id) }
    val onFetchTicketDetail: (String) -> Unit = { extId -> viewModel.fetchClientTicketDetail(token, extId) }
    val onReplyTicket: (String, String) -> Unit = { extId, msg -> viewModel.clientReplyToTicket(token, extId, msg) }
    val onCloseTicket: (String) -> Unit = { extId -> viewModel.clientCloseTicket(token, extId) }
    val onReopenTicket: (String) -> Unit = { extId -> viewModel.clientReopenTicket(token, extId) }
    val onCreateTicket: (String, String, String, String) -> Unit = { subj, msg, cat, pri -> viewModel.clientCreateTicket(token, subj, msg, cat, pri) }
    val onCreateApiToken: (String) -> Unit = { name -> viewModel.clientCreateApiToken(token, name) }
    val onDeleteApiToken: (Int) -> Unit = { id -> viewModel.clientDeleteApiToken(token, id) }
    val onCreateLxcOrder: (Int, Int, String?, String?) -> Unit = { prodId, months, coupon, node -> viewModel.clientOrderLxc(token, prodId, months, coupon, node) }
    val onClearNewToken: () -> Unit = { viewModel.clientClearNewToken() }
    val onRunLookingGlass: (String, String) -> Unit = { host, cmd -> viewModel.clientRunLookingGlass(token, host, cmd) }
    val onClearLookingGlass: () -> Unit = { viewModel.clientClearLookingGlass() }
    val onFetchNodes: () -> Unit = { viewModel.fetchClientLxcNodes(token) }
    var activeTab by remember { mutableStateOf(0) } // 0: Overview, 1: LXC, 2: KVM, 3: Tickets, 4: Products, 5: Tokens, 6: Tools
    var expandedLxcId by remember { mutableStateOf<Int?>(null) }
    var expandedKvmId by remember { mutableStateOf<Int?>(null) }
    var selectedTicketId by remember { mutableStateOf<String?>(null) }
    var replyMessage by remember { mutableStateOf("") }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    Column(modifier = Modifier.fillMaxSize().background(SlateBackground)) {
        // Profile Header Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(NeonCyan.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.name ?: "Client User",
                        color = NeutralWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Balance: ${currencyFormatter.format(profile?.balance?.toDoubleOrNull() ?: 0.0)}",
                        color = SuccessGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonCyan, strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = StableCyan, modifier = Modifier.size(16.dp))
                    }
                }
                IconButton(onClick = onLogout, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = DangerRed, modifier = Modifier.size(16.dp))
                }
            }
        }

                // Tab Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        "Overview" to Icons.Outlined.Dashboard,
                        "LXC" to Icons.Outlined.Dns,
                        "KVM" to Icons.Outlined.DeveloperBoard,
                        "Tickets" to Icons.Outlined.SupportAgent,
                        "Products" to Icons.Outlined.ShoppingBag,
                        "Tokens" to Icons.Outlined.VpnKey,
                        "Tools" to Icons.Outlined.Build
                    )
                    tabs.forEachIndexed { index, (label, icon) ->
                        val isSelected = activeTab == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else SlateSurface)
                                .border(1.dp, if (isSelected) NeonCyan else SlateBorder, RoundedCornerShape(10.dp))
                                .clickable { activeTab = index }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(icon, contentDescription = null, tint = if (isSelected) NeonCyan else NeutralMuted, modifier = Modifier.size(14.dp))
                                Text(
                                    text = label,
                                    color = if (isSelected) NeonCyan else NeutralMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tab Content
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    when (activeTab) {
                        0 -> ClientOverviewTab(
                            profile = profile,
                            lxcCount = lxcServers.size,
                            kvmCount = kvmServers.size,
                            ticketCount = tickets.size,
                            tokenCount = apiTokens.size,
                            currencyFormatter = currencyFormatter
                        )
                        1 -> ClientLxcTab(
                            servers = lxcServers,
                            expandedId = expandedLxcId,
                            onToggleExpand = { expandedLxcId = if (expandedLxcId == it) null else it },
                            onPower = { id, act -> onLxcPower(id, act) },
                            onRenew = { onLxcRenew(it) },
                            onRepairSsh = { onLxcRepairSsh(it) },
                            currencyFormatter = currencyFormatter
                        )
                        2 -> ClientKvmTab(
                            servers = kvmServers,
                            expandedId = expandedKvmId,
                            onToggleExpand = { expandedKvmId = if (expandedKvmId == it) null else it },
                            onRenew = { onKvmRenew(it) },
                            currencyFormatter = currencyFormatter
                        )
                        3 -> ClientTicketsTab(
                            tickets = tickets,
                            ticketDetail = ticketDetail,
                            selectedTicketId = selectedTicketId,
                            onSelectTicket = { id ->
                                selectedTicketId = id
                                onFetchTicketDetail(id)
                            },
                            onBack = { selectedTicketId = null },
                            replyMessage = replyMessage,
                            onReplyMessageChange = { replyMessage = it },
                            onSendReply = {
                                if (selectedTicketId != null) {
                                    onReplyTicket(selectedTicketId!!, replyMessage)
                                    replyMessage = ""
                                }
                            },
                            onClose = { externalId -> onCloseTicket(externalId); selectedTicketId = null },
                            onReopen = { externalId -> onReopenTicket(externalId); selectedTicketId = null }
                        )
                        4 -> ClientProductsTab(
                            products = products,
                            currencyFormatter = currencyFormatter,
                            onCreateOrder = { prodId, months, coupon, node ->
                                onCreateLxcOrder(prodId, months, coupon, node)
                            }
                        )
                        5 -> ClientTokensTab(
                            tokens = apiTokens,
                            newToken = newToken,
                            onClearNewToken = onClearNewToken,
                            onCreateToken = { name -> onCreateApiToken(name) },
                            onDeleteToken = { id -> onDeleteApiToken(id) }
                        )
                        6 -> ClientToolsTab(
                            lookingGlassResult = lookingGlassResult,
                            onRunLookingGlass = { host, cmd -> onRunLookingGlass(host, cmd) },
                            onClearLookingGlass = onClearLookingGlass,
                            onFetchNodes = onFetchNodes,
                            nodes = lxcNodes
                        )
                    }
                }
            }
        }

// ===================== OVERVIEW TAB =====================

@Composable
fun ClientOverviewTab(
    profile: ClientProfile?,
    lxcCount: Int,
    kvmCount: Int,
    ticketCount: Int,
    tokenCount: Int,
    currencyFormatter: NumberFormat
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Brush.linearGradient(listOf(NeonCyan, NeonIndigo)),
                                CircleShape
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(SlateSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.name?.take(1) ?: "C").uppercase(),
                            color = NeonCyan,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = profile?.name ?: "Client", color = NeutralWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = profile?.email ?: "-", color = NeutralMuted, fontSize = 12.sp)
                        if (profile?.whatsapp != null) {
                            Text(text = "WA: ${profile.whatsapp}", color = NeutralMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Balance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ACCOUNT BALANCE", color = NeutralMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currencyFormatter.format(profile?.balance?.toDoubleOrNull() ?: 0.0),
                            color = SuccessGreen,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier.size(44.dp).background(SuccessGreen.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Default.Dns, title = "LXC", value = lxcCount.toString(),
                    modifier = Modifier.weight(1f), accentColor = NeonCyan
                )
                StatCard(
                    icon = Icons.Default.DeveloperBoard, title = "KVM", value = kvmCount.toString(),
                    modifier = Modifier.weight(1f), accentColor = NeonIndigo
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Default.SupportAgent, title = "Tickets", value = ticketCount.toString(),
                    modifier = Modifier.weight(1f), accentColor = WarningOrange
                )
                StatCard(
                    icon = Icons.Default.VpnKey, title = "API Tokens", value = tokenCount.toString(),
                    modifier = Modifier.weight(1f), accentColor = StableCyan
                )
            }
        }

        // Profile details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACCOUNT DETAILS", color = NeutralMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    ClientDetailRow(label = "Account ID", value = "#${profile?.id ?: "-"}")
                    if (profile?.role != null) ClientDetailRow(label = "Role", value = profile.role.uppercase())
                    if (profile?.googleId != null) ClientDetailRow(label = "Google Linked", value = "Yes", isHighlight = true)
                    if (profile?.pteroEmail != null) ClientDetailRow(label = "Pterodactyl Email", value = profile.pteroEmail)
                    if (profile?.createdAt != null) ClientDetailRow(label = "Member Since", value = profile.createdAt.take(10))
                }
            }
        }
    }
}

@Composable
fun StatCard(icon: ImageVector, title: String, value: String, modifier: Modifier = Modifier, accentColor: Color = NeonCyan) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(36.dp).background(accentColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = NeutralWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = NeutralMuted, fontSize = 10.sp)
        }
    }
}

@Composable
fun ClientDetailRow(label: String, value: String, isMonospace: Boolean = false, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = NeutralMuted, fontSize = 11.sp)
        Text(
            text = value,
            color = if (isHighlight) SuccessGreen else NeutralWhite,
            fontSize = 11.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default
        )
    }
}

// ===================== LXC TAB =====================

@Composable
fun ClientLxcTab(
    servers: List<ClientLxcServer>,
    expandedId: Int?,
    onToggleExpand: (Int) -> Unit,
    onPower: (Int, String) -> Unit,
    onRenew: (Int) -> Unit,
    onRepairSsh: (Int) -> Unit,
    currencyFormatter: NumberFormat
) {
    if (servers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Dns, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No LXC servers for this client.", color = NeutralMuted, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(servers, key = { it.id }) { server ->
                val isExpanded = expandedId == server.id
                val isRunning = server.status == "running" || server.status == "active"
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onToggleExpand(server.id) },
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isExpanded) NeonCyan.copy(alpha = 0.5f) else SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(if (isRunning) SuccessGreen else if (server.status == "suspended") WarningOrange else DangerRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = server.hostname ?: "unnamed", color = NeutralWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "VMID: ${server.vmid} • Node: ${server.node ?: "-"}", color = NeutralMuted, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier.background(NeonCyan.copy(alpha = 0.12f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = server.status?.uppercase() ?: "UNKNOWN", color = if (isRunning) SuccessGreen else DangerRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecPill(icon = Icons.Default.DeveloperBoard, text = "${server.cpuLimit ?: 0} Core")
                            SpecPill(icon = Icons.Default.Memory, text = "${server.memoryLimit ?: 0} MB")
                            SpecPill(icon = Icons.Default.Storage, text = "${server.diskLimit ?: 0} GB")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lan, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = server.ipAddress ?: "No IP", color = NeutralWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                HorizontalDivider(color = SlateBorder, modifier = Modifier.padding(vertical = 10.dp))
                                Text("MANAGEMENT ACTIONS", color = NeutralMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onPower(server.id, if (isRunning) "stop" else "start") },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) DangerRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(if (isRunning) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow, contentDescription = null, tint = if (isRunning) DangerRed else SuccessGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isRunning) "Stop" else "Start", color = if (isRunning) DangerRed else SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onRenew(server.id) },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.12f)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Renew", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onRepairSsh(server.id) },
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WarningOrange.copy(alpha = 0.12f)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Build, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SSH Fix", color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (server.portForwards?.isNotEmpty() == true) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("PORT FORWARDS", color = NeutralMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                                    server.portForwards.forEach { pf ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().background(SlateSurfaceElevated, RoundedCornerShape(6.dp)).padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Lan, contentDescription = null, tint = StableCyan, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = "${pf.protocol.uppercase()} :${pf.externalPort} -> :${pf.internalPort}", color = NeutralWhite, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                                if (server.domains?.isNotEmpty() == true) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    server.domains.forEach { d ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().background(SlateSurfaceElevated, RoundedCornerShape(6.dp)).padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Language, contentDescription = null, tint = NeonIndigo, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = d.domain, color = NeutralWhite, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ===================== KVM TAB =====================

@Composable
fun ClientKvmTab(
    servers: List<ClientKvmServer>,
    expandedId: Int?,
    onToggleExpand: (Int) -> Unit,
    onRenew: (Int) -> Unit,
    currencyFormatter: NumberFormat
) {
    if (servers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No KVM servers for this client.", color = NeutralMuted, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(servers, key = { it.id }) { server ->
                val isExpanded = expandedId == server.id
                val isActive = server.status == "active"
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onToggleExpand(server.id) },
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isExpanded) NeonIndigo.copy(alpha = 0.5f) else SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(10.dp).background(if (isActive) SuccessGreen else DangerRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = server.hostname, color = NeutralWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Plan: ${server.plan ?: "-"} • OS: ${server.os ?: "-"}", color = NeutralMuted, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier.background(NeonIndigo.copy(alpha = 0.12f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("KVM", color = NeonIndigo, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecPill(icon = Icons.Default.DeveloperBoard, text = "${server.cpuCore} vCPU")
                            SpecPill(icon = Icons.Default.Memory, text = server.ram ?: "-")
                            SpecPill(icon = Icons.Default.Storage, text = server.disk ?: "-")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lan, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = server.ipv4, color = NeutralWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                HorizontalDivider(color = SlateBorder, modifier = Modifier.padding(vertical = 10.dp))
                                Text("KVM ACTIONS", color = NeutralMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (server.nextPayment != null) {
                                        Text("Next Payment: ${server.nextPayment.take(10)}", color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp))
                                    }
                                }
                                Button(
                                    onClick = { onRenew(server.id) },
                                    modifier = Modifier.fillMaxWidth().height(38.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Renew Server", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                if (server.latestInvoice != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val inv = server.latestInvoice
                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(SlateSurfaceElevated, RoundedCornerShape(8.dp)).padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(text = inv.externalId, color = StableCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            Text(text = "Status: ${inv.status.uppercase()}", color = if (inv.status == "paid") SuccessGreen else WarningOrange, fontSize = 9.sp)
                                        }
                                        if (inv.amount != null) {
                                            Text(text = currencyFormatter.format(inv.amount), color = NeutralWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ===================== TICKETS TAB =====================

@Composable
fun ClientTicketsTab(
    tickets: List<ClientTicket>,
    ticketDetail: ClientTicketDetail?,
    selectedTicketId: String?,
    onSelectTicket: (String) -> Unit,
    onBack: () -> Unit,
    replyMessage: String,
    onReplyMessageChange: (String) -> Unit,
    onSendReply: () -> Unit,
    onClose: (String) -> Unit,
    onReopen: (String) -> Unit
) {
    if (selectedTicketId == null) {
        // Ticket list
        if (tickets.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No support tickets.", color = NeutralMuted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(tickets, key = { it.id }) { ticket ->
                    val isClosed = ticket.status == "closed"
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectTicket(ticket.externalId) },
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (ticket.isUnread == true) NeonCyan.copy(alpha = 0.4f) else SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = ticket.externalId, color = StableCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (ticket.isUnread == true) {
                                        Box(modifier = Modifier.size(6.dp).background(DangerRed, CircleShape))
                                    }
                                    Box(
                                        modifier = Modifier.background(
                                            when {
                                                isClosed -> SlateBorder
                                                ticket.status == "open" -> DangerRed.copy(alpha = 0.15f)
                                                else -> SuccessGreen.copy(alpha = 0.15f)
                                            }, RoundedCornerShape(4.dp)
                                        ).padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = ticket.status.uppercase(),
                                            color = when {
                                                isClosed -> NeutralMuted
                                                ticket.status == "open" -> DangerRed
                                                else -> SuccessGreen
                                            }, fontSize = 8.sp, fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = ticket.subject, color = NeutralWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${ticket.category.uppercase()} • ${ticket.priority.uppercase()}", color = NeutralMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    } else {
        // Ticket detail / chat view
        if (ticketDetail != null) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(SlateSurface, RoundedCornerShape(12.dp)).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NeutralWhite)
                    }
                    Text(text = ticketDetail.externalId, color = StableCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    if (ticketDetail.status != "closed") {
                        TextButton(onClick = { onClose(ticketDetail.externalId) }) {
                            Text("CLOSE", color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(onClick = { onReopen(ticketDetail.externalId) }) {
                            Text("REOPEN", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SlateSurfaceElevated),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("SUBJECT", color = NeutralMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(ticketDetail.subject, color = NeutralWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${ticketDetail.category.uppercase()} • ${ticketDetail.priority.uppercase()}", color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    items(ticketDetail.replies, key = { it.id }) { reply ->
                        val isFromClient = reply.userId == ticketDetail.id
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isFromClient) Arrangement.Start else Arrangement.End
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.85f),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isFromClient) SlateSurface else NeonIndigo.copy(alpha = 0.12f)
                                ),
                                border = BorderStroke(1.dp, if (isFromClient) SlateBorder else NeonIndigo.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = reply.user?.name ?: if (isFromClient) "Client" else "Admin Support",
                                        color = if (isFromClient) StableCyan else NeonIndigo,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(text = reply.message, color = NeutralWhite, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                    if (reply.createdAt != null) {
                                        Text(text = reply.createdAt, color = NeutralMuted, fontSize = 8.sp, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Reply Input
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyMessage,
                        onValueChange = onReplyMessageChange,
                        placeholder = { Text("Write reply...", color = NeutralMuted, fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = NeutralWhite, unfocusedTextColor = NeutralWhite,
                            focusedBorderColor = NeonCyan, unfocusedBorderColor = SlateBorder,
                            focusedContainerColor = SlateSurface, unfocusedContainerColor = SlateSurface
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    IconButton(
                        onClick = onSendReply,
                        modifier = Modifier.size(44.dp).background(NeonCyan, CircleShape),
                        enabled = replyMessage.isNotBlank()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = SlateBackground)
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonCyan)
            }
        }
    }
}

// ===================== PRODUCTS TAB =====================

@Composable
fun ClientProductsTab(
    products: List<ClientProduct>,
    currencyFormatter: NumberFormat,
    onCreateOrder: (Int, Int, String?, String?) -> Unit
) {
    var showOrderDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<ClientProduct?>(null) }
    var orderMonths by remember { mutableStateOf(1) }

    if (products.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = NeutralMuted, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No products available.", color = NeutralMuted, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(products, key = { it.id }) { product ->
                val price = product.price?.toDoubleOrNull() ?: 0.0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (product.isActive != false) SlateSurface else SlateSurfaceElevated),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (product.category == "lxc" || product.category == "lxc_nat") StableCyan.copy(alpha = 0.12f) else NeonIndigo.copy(alpha = 0.12f),
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (product.category == "lxc" || product.category == "lxc_nat") Icons.Default.Layers else Icons.Default.DeveloperBoard,
                                    contentDescription = null,
                                    tint = if (product.category == "lxc" || product.category == "lxc_nat") NeonCyan else NeonIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = product.name, color = NeutralWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Category: ${product.category.uppercase()}", color = NeutralMuted, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = currencyFormatter.format(price), color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "/month", color = NeutralMuted, fontSize = 9.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CPU: ${product.cpu ?: "-"} Cores", color = NeutralWhite.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("RAM: ${product.memory ?: "-"} MB", color = NeutralWhite.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("SSD: ${product.disk ?: "-"} GB", color = NeutralWhite.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                        if (product.description != null) {
                            Text(text = product.description, color = NeutralMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                selectedProduct = product
                                orderMonths = 1
                                showOrderDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = SlateBackground, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ORDER NOW", color = SlateBackground, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (showOrderDialog && selectedProduct != null) {
        AlertDialog(
            onDismissRequest = { showOrderDialog = false },
            title = { Text("Order ${selectedProduct!!.name}", color = NeutralWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Product: ${selectedProduct!!.name}", color = NeutralMuted, fontSize = 12.sp)
                    val durations = selectedProduct!!.billingDurations ?: listOf(1, 3, 6, 12)
                    Text("Select Duration", color = NeutralMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        durations.forEach { m ->
                            val isSel = orderMonths == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSel) NeonCyan.copy(alpha = 0.15f) else SlateSurfaceElevated, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSel) NeonCyan else SlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { orderMonths = m }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${m}mo", color = if (isSel) NeonCyan else NeutralMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    val price = selectedProduct!!.price?.toDoubleOrNull() ?: 0.0
                    Text(
                        text = "Total: ${currencyFormatter.format(price * orderMonths)}",
                        color = SuccessGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateOrder(selectedProduct!!.id, orderMonths, null, null)
                        showOrderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("PLACE ORDER", color = SlateBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showOrderDialog = false }) { Text("CANCEL", color = NeutralMuted) } },
            containerColor = SlateSurface
        )
    }
}

// ===================== API TOKENS TAB =====================

@Composable
fun ClientTokensTab(
    tokens: List<ClientApiToken>,
    newToken: String?,
    onClearNewToken: () -> Unit,
    onCreateToken: (String) -> Unit,
    onDeleteToken: (Int) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var tokenName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // New token banner
        if (newToken != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, SuccessGreen)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NEW TOKEN CREATED", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onClearNewToken, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = NeutralMuted, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = newToken,
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Save this token now — it won't be shown again.", color = DangerRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Button(
            onClick = { showCreateDialog = true },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = SlateBackground)
            Spacer(modifier = Modifier.width(8.dp))
            Text("CREATE API TOKEN", color = SlateBackground, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (tokens.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No API tokens.", color = NeutralMuted, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(tokens, key = { it.id }) { token ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = token.name, color = NeutralWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (token.lastUsedAt != null) "Last used: ${token.lastUsedAt}" else "Never used",
                                    color = NeutralMuted,
                                    fontSize = 10.sp
                                )
                            }
                            IconButton(
                                onClick = { onDeleteToken(token.id) },
                                modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.12f), CircleShape)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Revoke", tint = DangerRed, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create API Token", color = NeutralWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tokenName,
                    onValueChange = { tokenName = it },
                    label = { Text("Token Name") },
                    placeholder = { Text("e.g. My Mobile App") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = NeutralWhite, unfocusedTextColor = NeutralWhite, focusedBorderColor = NeonCyan),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onCreateToken(tokenName); showCreateDialog = false; tokenName = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    enabled = tokenName.isNotBlank()
                ) {
                    Text("CREATE", color = SlateBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("CANCEL", color = NeutralMuted) } },
            containerColor = SlateSurface
        )
    }
}

// ===================== TOOLS TAB =====================

@Composable
fun ClientToolsTab(
    lookingGlassResult: String?,
    onRunLookingGlass: (String, String) -> Unit,
    onClearLookingGlass: () -> Unit,
    onFetchNodes: () -> Unit,
    nodes: List<ClientNode>
) {
    var toolTab by remember { mutableStateOf(0) } // 0: Looking Glass, 1: Nodes
    var host by remember { mutableStateOf("") }
    var selectedCommand by remember { mutableStateOf("ping") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(SlateSurface, RoundedCornerShape(12.dp)).padding(3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Looking Glass", "LXC Nodes").forEachIndexed { index, label ->
                val isSelected = toolTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) SlateSurfaceElevated else Color.Transparent)
                        .clickable { toolTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (isSelected) NeonCyan else NeutralMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (toolTab) {
            0 -> {
                // Looking Glass
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    item {
                        OutlinedTextField(
                            value = host,
                            onValueChange = { host = it },
                            label = { Text("Host / IP") },
                            placeholder = { Text("e.g. google.com") },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = NeutralWhite, unfocusedTextColor = NeutralWhite, focusedBorderColor = NeonCyan),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("Command", color = NeutralMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ping", "traceroute", "mtr").forEach { cmd ->
                                val isSelected = selectedCommand == cmd
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else SlateSurfaceElevated, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (isSelected) NeonCyan else SlateBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedCommand = cmd }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cmd.uppercase(), color = if (isSelected) NeonCyan else NeutralMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = { onRunLookingGlass(host, selectedCommand) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(10.dp),
                            enabled = host.isNotBlank()
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = SlateBackground)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EXECUTE", color = SlateBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (lookingGlassResult != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SlateBackground),
                                border = BorderStroke(1.dp, SlateBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("OUTPUT", color = StableCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        IconButton(onClick = onClearLookingGlass, modifier = Modifier.size(20.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = NeutralMuted, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = lookingGlassResult,
                                        color = NeonCyan,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // LXC Nodes
                Column(modifier = Modifier.fillMaxSize()) {
                    Button(
                        onClick = onFetchNodes,
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceElevated),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("FETCH AVAILABLE NODES", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (nodes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No node data. Tap button to fetch.", color = NeutralMuted, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                            items(nodes, key = { it.node }) { node ->
                                val isOnline = node.status == "online"
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (isOnline) SlateBorder else DangerRed.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(modifier = Modifier.size(8.dp).background(if (isOnline) SuccessGreen else DangerRed, CircleShape))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = node.node, color = NeutralWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(text = node.status.uppercase(), color = if (isOnline) SuccessGreen else DangerRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (node.maxcpu != null) Column { Text("CPU", color = NeutralMuted, fontSize = 9.sp); Text("${node.maxcpu} cores", color = NeutralWhite, fontSize = 11.sp) }
                                            if (node.maxmem != null) Column { Text("RAM", color = NeutralMuted, fontSize = 9.sp); Text("${node.maxmem / (1024*1024*1024)} GB", color = NeutralWhite, fontSize = 11.sp) }
                                            if (node.maxdisk != null) Column { Text("DISK", color = NeutralMuted, fontSize = 9.sp); Text("${node.maxdisk / (1024*1024*1024)} GB", color = NeutralWhite, fontSize = 11.sp) }
                                            if (node.uptime != null) Column { Text("UPTIME", color = NeutralMuted, fontSize = 9.sp); Text("${node.uptime / 3600}h", color = NeonCyan, fontSize = 11.sp) }
                                        }
                                        if (node.templates != null && node.templates.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Templates: ${node.templates.size} available", color = NeutralMuted, fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
