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
import kotlinx.coroutines.flow.StateFlow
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
    val isLoading by viewModel.clientIsLoading.collectAsStateWithLifecycle()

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

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Profile Header Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.name ?: "Client User",
                        color = MaterialTheme.colorScheme.onSurface,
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
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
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
                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                        .clickable { activeTab = index }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(icon, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    profileFlow = viewModel.clientProfile,
                    lxcServersFlow = viewModel.clientLxcServers,
                    kvmServersFlow = viewModel.clientKvmServers,
                    ticketsFlow = viewModel.clientTickets,
                    apiTokensFlow = viewModel.clientApiTokens,
                    currencyFormatter = currencyFormatter
                )
                1 -> ClientLxcTab(
                    serversFlow = viewModel.clientLxcServers,
                    expandedId = expandedLxcId,
                    onToggleExpand = { expandedLxcId = if (expandedLxcId == it) null else it },
                    onPower = onLxcPower,
                    onRenew = onLxcRenew,
                    onRepairSsh = onLxcRepairSsh,
                    currencyFormatter = currencyFormatter
                )
                2 -> ClientKvmTab(
                    serversFlow = viewModel.clientKvmServers,
                    expandedId = expandedKvmId,
                    onToggleExpand = { expandedKvmId = if (expandedKvmId == it) null else it },
                    onRenew = onKvmRenew,
                    currencyFormatter = currencyFormatter
                )
                3 -> ClientTicketsTab(
                    ticketsFlow = viewModel.clientTickets,
                    ticketDetailFlow = viewModel.clientTicketDetail,
                    selectedTicketId = selectedTicketId,
                    onSelectTicket = onFetchTicketDetail,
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
                    productsFlow = viewModel.clientProducts,
                    currencyFormatter = currencyFormatter,
                    onCreateOrder = onCreateLxcOrder
                )
                5 -> ClientTokensTab(
                    tokensFlow = viewModel.clientApiTokens,
                    newTokenFlow = viewModel.clientNewToken,
                    onClearNewToken = onClearNewToken,
                    onCreateToken = onCreateApiToken,
                    onDeleteToken = onDeleteApiToken
                )
                6 -> ClientToolsTab(
                    lookingGlassResultFlow = viewModel.clientLookingGlassResult,
                    onRunLookingGlass = onRunLookingGlass,
                    onClearLookingGlass = onClearLookingGlass,
                    onFetchNodes = onFetchNodes,
                    nodesFlow = viewModel.clientLxcNodes
                )
            }
        }
    }
}

// ===================== OVERVIEW TAB =====================

@Composable
fun ClientOverviewTab(
    profileFlow: StateFlow<ClientProfile?>,
    lxcServersFlow: StateFlow<List<ClientLxcServer>>,
    kvmServersFlow: StateFlow<List<ClientKvmServer>>,
    ticketsFlow: StateFlow<List<ClientTicket>>,
    apiTokensFlow: StateFlow<List<ClientApiToken>>,
    currencyFormatter: NumberFormat
) {
    val profile by profileFlow.collectAsStateWithLifecycle()
    val lxcServers by lxcServersFlow.collectAsStateWithLifecycle()
    val kvmServers by kvmServersFlow.collectAsStateWithLifecycle()
    val tickets by ticketsFlow.collectAsStateWithLifecycle()
    val apiTokens by apiTokensFlow.collectAsStateWithLifecycle()

    val currentProfile = profile

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)),
                                CircleShape
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentProfile?.name?.take(1) ?: "C").uppercase(),
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = currentProfile?.name ?: "Client", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = currentProfile?.email ?: "-", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        if (currentProfile?.whatsapp != null) {
                            Text(text = "WA: ${currentProfile.whatsapp}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Balance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ACCOUNT BALANCE", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currencyFormatter.format(currentProfile?.balance?.toDoubleOrNull() ?: 0.0),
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
                    icon = Icons.Default.Dns, title = "LXC", value = lxcServers.size.toString(),
                    modifier = Modifier.weight(1f), accentColor = MaterialTheme.colorScheme.primary
                )
                StatCard(
                    icon = Icons.Default.DeveloperBoard, title = "KVM", value = kvmServers.size.toString(),
                    modifier = Modifier.weight(1f), accentColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Default.SupportAgent, title = "Tickets", value = tickets.size.toString(),
                    modifier = Modifier.weight(1f), accentColor = WarningOrange
                )
                StatCard(
                    icon = Icons.Default.VpnKey, title = "API Tokens", value = apiTokens.size.toString(),
                    modifier = Modifier.weight(1f), accentColor = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Profile details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACCOUNT DETAILS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    ClientDetailRow(label = "Account ID", value = "#${currentProfile?.id ?: "-"}")
                    if (currentProfile?.role != null) ClientDetailRow(label = "Role", value = currentProfile.role.uppercase())
                    if (currentProfile?.googleId != null) ClientDetailRow(label = "Google Linked", value = "Yes", isHighlight = true)
                    if (currentProfile?.pteroEmail != null) ClientDetailRow(label = "Pterodactyl Email", value = currentProfile.pteroEmail)
                    if (currentProfile?.createdAt != null) ClientDetailRow(label = "Member Since", value = currentProfile.createdAt.take(10))
                }
            }
        }
    }
}

@Composable
fun StatCard(icon: ImageVector, title: String, value: String, modifier: Modifier = Modifier, accentColor: Color = MaterialTheme.colorScheme.primary) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(36.dp).background(accentColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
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
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(
            text = value,
            color = if (isHighlight) SuccessGreen else MaterialTheme.colorScheme.onSurface,
            fontSize = 11.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default
        )
    }
}

// ===================== LXC TAB =====================

@Composable
fun ClientLxcTab(
    serversFlow: StateFlow<List<ClientLxcServer>>,
    expandedId: Int?,
    onToggleExpand: (Int) -> Unit,
    onPower: (Int, String) -> Unit,
    onRenew: (Int) -> Unit,
    onRepairSsh: (Int) -> Unit,
    currencyFormatter: NumberFormat
) {
    val servers by serversFlow.collectAsStateWithLifecycle()

    if (servers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No LXC servers for this client.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(servers, key = { it.id }) { server ->
                val isExpanded = expandedId == server.id
                val isRunning = server.status == "running" || server.status == "active"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleExpand(server.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        when (server.status) {
                                            "running", "active" -> SuccessGreen
                                            "stopped" -> DangerRed
                                            "provisioning" -> WarningOrange
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }, CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = server.hostname ?: "LXC Server",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "Node: ${server.node ?: "-"} • VMID: ${server.vmid}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("LXC", color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecPill(icon = Icons.Default.DeveloperBoard, text = "${server.cpuLimit ?: 0} vCPU")
                            SpecPill(icon = Icons.Default.Memory, text = "${server.memoryLimit ?: 0} MB")
                            SpecPill(icon = Icons.Default.Storage, text = "${server.diskLimit ?: 0} GB")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lan, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${server.ipAddress ?: "-"}:${server.sshPort ?: "-"}",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 10.dp))
                                Text("LXC ACTIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isRunning) {
                                        Button(
                                            onClick = { onPower(server.id, "stop") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Stop, contentDescription = null, tint = DangerRed, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Stop", color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onPower(server.id, "start") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Start", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Button(
                                        onClick = { onRepairSsh(server.id) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SSH Repair", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onRenew(server.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Created Invoice Renewal", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                if (server.dueDate != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Due Date: ${server.dueDate.take(10)}",
                                        color = WarningOrange,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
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

@Composable
private fun SpecPill(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ===================== KVM TAB =====================

@Composable
fun ClientKvmTab(
    serversFlow: StateFlow<List<ClientKvmServer>>,
    expandedId: Int?,
    onToggleExpand: (Int) -> Unit,
    onRenew: (Int) -> Unit,
    currencyFormatter: NumberFormat
) {
    val servers by serversFlow.collectAsStateWithLifecycle()

    if (servers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No KVM servers for this client.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(servers, key = { it.id }) { server ->
                val isExpanded = expandedId == server.id
                val isActive = server.status == "active"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleExpand(server.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(10.dp).background(if (isActive) SuccessGreen else DangerRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = server.hostname, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Plan: ${server.plan ?: "-"} • OS: ${server.os ?: "-"}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier.background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("KVM", color = MaterialTheme.colorScheme.tertiary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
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
                            Icon(Icons.Default.Lan, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = server.ipv4, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 10.dp))
                                Text("KVM ACTIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 10.dp))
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
    ticketsFlow: StateFlow<List<ClientTicket>>,
    ticketDetailFlow: StateFlow<ClientTicketDetail?>,
    selectedTicketId: String?,
    onSelectTicket: (String) -> Unit,
    onBack: () -> Unit,
    replyMessage: String,
    onReplyMessageChange: (String) -> Unit,
    onSendReply: () -> Unit,
    onClose: (String) -> Unit,
    onReopen: (String) -> Unit
) {
    val tickets by ticketsFlow.collectAsStateWithLifecycle()
    val ticketDetail by ticketDetailFlow.collectAsStateWithLifecycle()

    if (selectedTicketId == null) {
        // Ticket list
        if (tickets.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No support tickets.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(tickets, key = { it.id }) { ticket ->
                    val isClosed = ticket.status == "closed"
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectTicket(ticket.externalId) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (ticket.isUnread == true) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = ticket.externalId, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (ticket.isUnread == true) {
                                        Box(modifier = Modifier.size(6.dp).background(DangerRed, CircleShape))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when {
                                                    isClosed -> MaterialTheme.colorScheme.outline
                                                    ticket.status == "open" -> DangerRed.copy(alpha = 0.15f)
                                                    else -> SuccessGreen.copy(alpha = 0.15f)
                                                }, RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = ticket.status.uppercase(),
                                            color = when {
                                                isClosed -> MaterialTheme.colorScheme.onSurfaceVariant
                                                ticket.status == "open" -> DangerRed
                                                else -> SuccessGreen
                                            }, fontSize = 8.sp, fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = ticket.subject, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${ticket.category.uppercase()} • ${ticket.priority.uppercase()}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    } else {
        // Ticket detail / chat view
        val detail = ticketDetail
        if (detail != null) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(text = detail.externalId, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    if (detail.status != "closed") {
                        TextButton(onClick = { onClose(detail.externalId) }) {
                            Text("CLOSE", color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(onClick = { onReopen(detail.externalId) }) {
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Subject: ${detail.subject}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Opened at: ${detail.createdAt?.take(19)?.replace("T", " ") ?: ""}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                    items(detail.replies, key = { it.id }) { reply ->
                        val isFromClient = reply.user?.role == "client"
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = if (isFromClient) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.85f),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isFromClient) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isFromClient) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isFromClient) "You" else reply.user?.name ?: "Support Agent",
                                        color = if (isFromClient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = reply.message, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = reply.createdAt?.take(19)?.replace("T", " ") ?: "",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 8.sp,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }

                if (detail.status != "closed") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyMessage,
                            onValueChange = onReplyMessageChange,
                            placeholder = { Text("Reply Message...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onSendReply,
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            enabled = replyMessage.isNotBlank()
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.background)
                        }
                    }
                }
            }
        }
    }
}

// ===================== PRODUCTS TAB =====================

@Composable
fun ClientProductsTab(
    productsFlow: StateFlow<List<ClientProduct>>,
    currencyFormatter: NumberFormat,
    onCreateOrder: (Int, Int, String?, String?) -> Unit
) {
    val products by productsFlow.collectAsStateWithLifecycle()
    var showOrderDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<ClientProduct?>(null) }
    var orderMonths by remember { mutableStateOf(1) }
    var orderCoupon by remember { mutableStateOf("") }
    var orderNode by remember { mutableStateOf("") }

    if (products.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No products available.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(products, key = { it.id }) { product ->
                val price = product.price?.toDoubleOrNull() ?: 0.0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (product.isActive != false) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (product.category == "lxc" || product.category == "lxc_nat") MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (product.category == "lxc" || product.category == "lxc_nat") Icons.Default.Layers else Icons.Default.DeveloperBoard,
                                    contentDescription = null,
                                    tint = if (product.category == "lxc" || product.category == "lxc_nat") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                textNamePill(product.name, product.category ?: "")
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = currencyFormatter.format(price), color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "/month", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CPU: ${product.cpu ?: "-"} Cores", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("RAM: ${product.memory ?: "-"} MB", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("SSD: ${product.disk ?: "-"} GB", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                        if (product.description != null) {
                            Text(text = product.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                selectedProduct = product
                                orderMonths = 1
                                orderCoupon = ""
                                orderNode = ""
                                showOrderDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ORDER NOW", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (showOrderDialog && selectedProduct != null) {
        AlertDialog(
            onDismissRequest = { showOrderDialog = false },
            title = { Text("Order ${selectedProduct!!.name}", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Product: ${selectedProduct!!.name}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    val durations = selectedProduct!!.billingDurations ?: listOf(1, 3, 6, 12)
                    Text("Select Duration", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        durations.forEach { m ->
                            val isSel = orderMonths == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .clickable { orderMonths = m }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${m}mo", color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = orderCoupon,
                        onValueChange = { orderCoupon = it },
                        label = { Text("Promo Coupon (Optional)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )
                    OutlinedTextField(
                        value = orderNode,
                        onValueChange = { orderNode = it },
                        label = { Text("Preferred Node (Optional)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateOrder(selectedProduct!!.id, orderMonths, orderCoupon.ifBlank { null }, orderNode.ifBlank { null })
                        showOrderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("ORDER", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showOrderDialog = false }) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun textNamePill(name: String, category: String) {
    Text(text = name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
}

// ===================== TOKENS TAB =====================

@Composable
fun ClientTokensTab(
    tokensFlow: StateFlow<List<ClientApiToken>>,
    newTokenFlow: StateFlow<String?>,
    onClearNewToken: () -> Unit,
    onCreateToken: (String) -> Unit,
    onDeleteToken: (Int) -> Unit
) {
    val tokens by tokensFlow.collectAsStateWithLifecycle()
    val newToken by newTokenFlow.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var tokenName by remember { mutableStateOf("") }
    val context = LocalContext.current

    val currentToken = newToken
    if (currentToken != null) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SuccessGreen)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("TOKEN CREATED SUCCESSFULLY!", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Copy it now. It won't be shown again:", color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = currentToken, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("Ireng Token", currentToken)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied token", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = onClearNewToken) {
                    Text("DISMISS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("GENERATE NEW TOKEN", color = MaterialTheme.colorScheme.background, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (tokens.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active API tokens found.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(tokens, key = { it.id }) { token ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = token.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Created: ${token.createdAt?.take(19)?.replace("T", " ") ?: "-"}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp
                                )
                            }
                            IconButton(onClick = { onDeleteToken(token.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Revoke", tint = DangerRed)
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
            title = { Text("Create API Token", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tokenName,
                    onValueChange = { tokenName = it },
                    label = { Text("Token Name") },
                    placeholder = { Text("e.g. My Mobile App") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onCreateToken(tokenName); showCreateDialog = false; tokenName = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    enabled = tokenName.isNotBlank()
                ) {
                    Text("CREATE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

// ===================== TOOLS TAB =====================

@Composable
fun ClientToolsTab(
    lookingGlassResultFlow: StateFlow<String?>,
    onRunLookingGlass: (String, String) -> Unit,
    onClearLookingGlass: () -> Unit,
    onFetchNodes: () -> Unit,
    nodesFlow: StateFlow<List<ClientNode>>
) {
    val lookingGlassResult by lookingGlassResultFlow.collectAsStateWithLifecycle()
    val nodes by nodesFlow.collectAsStateWithLifecycle()

    var toolTab by remember { mutableStateOf(0) } // 0: Looking Glass, 1: Nodes
    var host by remember { mutableStateOf("") }
    var selectedCommand by remember { mutableStateOf("ping") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Looking Glass", "LXC Nodes").forEachIndexed { index, label ->
                val isSelected = toolTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                        .clickable { toolTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("Command", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ping", "traceroute", "mtr").forEach { cmd ->
                                val isSelected = selectedCommand == cmd
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                        .clickable { selectedCommand = cmd }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cmd.uppercase(), color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = { onRunLookingGlass(host, selectedCommand) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            enabled = host.isNotBlank()
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.background)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EXECUTE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (lookingGlassResult != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("OUTPUT", color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        IconButton(onClick = onClearLookingGlass, modifier = Modifier.size(20.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = lookingGlassResult!!,
                                        color = MaterialTheme.colorScheme.primary,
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
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("FETCH AVAILABLE NODES", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (nodes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No node data. Tap button to fetch.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                            items(nodes, key = { it.node }) { node ->
                                val isOnline = node.status == "online"
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (isOnline) MaterialTheme.colorScheme.outline else DangerRed.copy(alpha = 0.4f))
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
                                                Text(text = node.node, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(text = node.status.uppercase(), color = if (isOnline) SuccessGreen else DangerRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (node.maxcpu != null) Column { Text("CPU", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp); Text("${node.maxcpu} cores", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp) }
                                            if (node.maxmem != null) Column { Text("RAM", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp); Text("${node.maxmem / (1024*1024*1024)} GB", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp) }
                                            if (node.maxdisk != null) Column { Text("DISK", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp); Text("${node.maxdisk / (1024*1024*1024)} GB", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp) }
                                            if (node.uptime != null) Column { Text("UPTIME", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp); Text("${node.uptime / 3600}h", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
                                        }
                                        if (node.templates != null && node.templates.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Templates: ${node.templates.size} available", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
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

// ===================== INVOICES TAB =====================

@Composable
fun ClientInvoicesTab(
    invoicesFlow: StateFlow<List<ClientInvoice>>,
    invoiceDetailFlow: StateFlow<ClientInvoice?>,
    currencyFormatter: NumberFormat,
    onSelectInvoice: (String) -> Unit,
    onClearDetail: () -> Unit,
    onRefresh: () -> Unit
) {
    val invoices by invoicesFlow.collectAsStateWithLifecycle()
    val invoiceDetail by invoiceDetailFlow.collectAsStateWithLifecycle()
    val detail = invoiceDetail

    if (detail == null) {
        // Invoice list
        if (invoices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No invoices yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(invoices, key = { it.id }) { invoice ->
                    InvoiceRowCard(
                        invoice = invoice,
                        currencyFormatter = currencyFormatter,
                        onClick = { onSelectInvoice(invoice.externalId) }
                    )
                }
            }
        }
    } else {
        // Invoice detail
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClearDetail, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text(text = detail.externalId, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.width(32.dp))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = detail.type?.uppercase() ?: "INVOICE", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                InvoiceStatusBadge(status = detail.status)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val amount = detail.amount ?: detail.originalAmount ?: 0.0
                            Text(
                                text = currencyFormatter.format(amount),
                                color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                            )
                            if (detail.discountAmount != null && detail.discountAmount > 0.0 && detail.originalAmount != null) {
                                Text(
                                    text = "Original ${currencyFormatter.format(detail.originalAmount)} (-${currencyFormatter.format(detail.discountAmount)})",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("DETAILS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            detail.product?.let { InvoiceDetailRow("Product", it.name) }
                            detail.type?.let { InvoiceDetailRow("Type", it.uppercase()) }
                            detail.months?.let { if (it > 0) InvoiceDetailRow("Billing Period", "$it month(s)") }
                            detail.dueDate?.let { InvoiceDetailRow("Due Date", it.take(10)) }
                            detail.paidAt?.let { InvoiceDetailRow("Paid At", it.take(19).replace("T", " ")) }
                            detail.createdAt?.let { InvoiceDetailRow("Created", it.take(10)) }
                            detail.paymentReference?.let { InvoiceDetailRow("Payment Ref", it) }
                            detail.effectivePaymentUrl?.let {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Payment URL: $it", color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceStatusBadge(status: String) {
    val isPaid = status.equals("paid", ignoreCase = true)
    val isUnpaid = status.equals("unpaid", ignoreCase = true) || status.equals("due", ignoreCase = true)
    val color = when {
        isPaid -> SuccessGreen
        isUnpaid -> WarningOrange
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = status.uppercase(), color = color, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun InvoiceRowCard(
    invoice: ClientInvoice,
    currencyFormatter: NumberFormat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = invoice.externalId, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                InvoiceStatusBadge(status = invoice.status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = invoice.product?.name ?: invoice.type?.uppercase() ?: "Invoice",
                color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = currencyFormatter.format(invoice.amount ?: invoice.originalAmount ?: 0.0),
                    color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                invoice.dueDate?.let {
                    Text(text = "Due ${it.take(10)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun InvoiceDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
    }
}
