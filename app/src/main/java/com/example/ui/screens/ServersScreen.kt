package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.IrengViewModel

@Composable
fun ServersScreen(
    viewModel: IrengViewModel
) {
    val lxcList by viewModel.lxcServers.collectAsStateWithLifecycle()
    val kvmList by viewModel.kvmServers.collectAsStateWithLifecycle()
    val usersList by viewModel.users.collectAsStateWithLifecycle()

    val onPowerAction: (Int, String) -> Unit = { id, act -> viewModel.triggerLxcPower(id, act) }
    val onRepairSsh: (Int) -> Unit = { id -> viewModel.repairLxcSsh(id) }
    val onRenewLxc: (Int) -> Unit = { id -> viewModel.renewLxc(id) }
    val onDeleteLxc: (Int) -> Unit = { id -> viewModel.deleteLxc(id) }
    val onSyncProxmox: () -> Unit = { viewModel.syncLxcFromProxmox() }
    val onCreateLxc: (String, String, Int, Int, Int, Int) -> Unit = { hostname, node, uId, ram, cpu, disk ->
        viewModel.createLxc(hostname, node, uId, ram, cpu, disk)
    }
    val onAttachLxc: (Int, Int, String, String, Int) -> Unit = { uId, vmid, node, rootPass, sshPort ->
        viewModel.attachExistingLxc(uId, vmid, node, rootPass, sshPort, null, null, null, null, null, null, null, null, null)
    }
    val onMigrateLxc: (Int, String) -> Unit = { id, targetNode -> viewModel.migrateLxc(id, targetNode, online = true, targetStorage = null) }
    val onSetDueDateLxc: (Int, String) -> Unit = { id, dateStr -> viewModel.setLxcDueDate(id, dateStr) }
    val onRenewKvm: (Int) -> Unit = { id -> viewModel.renewKvm(id) }
    val onRenewKvmFromBalance: (Int) -> Unit = { id -> viewModel.renewKvmFromBalance(id) }
    val onDeleteKvm: (Int) -> Unit = { id -> viewModel.deleteKvm(id) }
    val onCreateKvm: (String, String, String, Int, String, String, Int) -> Unit = { hostname, plan, ram, cpu, disk, ip, uId ->
        viewModel.createKvm(hostname, plan, ram, cpu, disk, ip, uId)
    }
    val onUpdateKvm: (Int, Map<String, Any>) -> Unit = { id, request -> viewModel.updateKvm(id, request) }

    var filterTab by remember { mutableStateOf(0) } // 0: All, 1: LXC, 2: KVM
    var searchQuery by remember { mutableStateOf("") }
    var expandedServerId by remember { mutableStateOf<Int?>(null) }
    var expandedKvmId by remember { mutableStateOf<Int?>(null) }

    // Dialog sheets
    var showCreateLxcDialog by remember { mutableStateOf(false) }
    var showCreateKvmDialog by remember { mutableStateOf(false) }
    var selectedServerCredentials by remember { mutableStateOf<Pair<String, LxcServer>?>(null) }
    var selectedServerForMigration by remember { mutableStateOf<LxcServer?>(null) }
    var selectedServerForDueDate by remember { mutableStateOf<LxcServer?>(null) }
    var selectedKvmCredentials by remember { mutableStateOf<Pair<String, KvmServer>?>(null) }
    var selectedKvmForEdit by remember { mutableStateOf<KvmServer?>(null) }
    var selectedKvmForDetail by remember { mutableStateOf<KvmServer?>(null) }
    var selectedKvmForRenewBalance by remember { mutableStateOf<KvmServer?>(null) }

    val filteredLxc = remember(lxcList, searchQuery, filterTab) {
        if (filterTab == 2) emptyList()
        else lxcList.filter {
            (it.hostname?.contains(searchQuery, ignoreCase = true) == true) ||
                    (it.node?.contains(searchQuery, ignoreCase = true) == true) ||
                    (it.ipAddress?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    val filteredKvm = remember(kvmList, searchQuery, filterTab) {
        if (filterTab == 1) emptyList()
        else kvmList.filter {
            it.hostname.contains(searchQuery, ignoreCase = true) ||
                    it.plan?.contains(searchQuery, ignoreCase = true) == true ||
                    it.ipv4.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))

            // Upper Actions: Search bar and Sync with Proxmox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search host, IP, node...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Sync button
                IconButton(
                    onClick = onSyncProxmox,
                    modifier = Modifier
                        .size(50.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = "Sync Proxmox", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Horizontal Category Selector Tab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val filterLabels = listOf("All Servers", "LXC Container", "KVM Virtual Machine")
                filterLabels.forEachIndexed { index, label ->
                    val isSelected = filterTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                            .clickable { filterTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // List of servers
            if (filteredLxc.isEmpty() && filteredKvm.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Memory, contentDescription = "Empty", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No active cloud nodes matched your search.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // LXC items
                    items(filteredLxc) { server ->
                        LxcServerCard(
                            server = server,
                            isExpanded = expandedServerId == server.id,
                            onClick = {
                                expandedServerId = if (expandedServerId == server.id) null else server.id
                            },
                            onPowerClick = { action -> onPowerAction(server.id, action) },
                            onSshClick = {
                                selectedServerCredentials = Pair(
                                    "ssh root@${server.ipAddress ?: ""} -p ${server.sshPort ?: 22}",
                                    server
                                )
                            },
                            onRepairClick = { onRepairSsh(server.id) },
                            onMigrateClick = { selectedServerForMigration = server },
                            onSetDueDateClick = { selectedServerForDueDate = server },
                            onRenewClick = { onRenewLxc(server.id) },
                            onDeleteClick = { onDeleteLxc(server.id) }
                        )
                    }

                    // KVM items
                    items(filteredKvm) { server ->
                        KvmServerCard(
                            server = server,
                            isExpanded = expandedKvmId == server.id,
                            onClick = {
                                expandedKvmId = if (expandedKvmId == server.id) null else server.id
                            },
                            onRenewFromBalanceClick = { selectedKvmForRenewBalance = server },
                            onSendBillingClick = { onRenewKvm(server.id) },
                            onDetailClick = { selectedKvmForDetail = server },
                            onEditClick = { selectedKvmForEdit = server },
                            onDeleteClick = { onDeleteKvm(server.id) }
                        )
                    }
                }
            }
        }

        // Action Buttons Row (Floating at bottom-end above Nav Bar)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 90.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Provision KVM Floating action button
            FloatingActionButton(
                onClick = { showCreateKvmDialog = true },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(54.dp)
            ) {
                Icon(Icons.Default.DeveloperBoard, contentDescription = "Add KVM", modifier = Modifier.size(22.dp))
            }

            // Provision LXC Floating action button
            FloatingActionButton(
                onClick = { showCreateLxcDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background,
                shape = CircleShape,
                modifier = Modifier.size(54.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add LXC", modifier = Modifier.size(24.dp))
            }
        }

        // Dialog Modals implementation
        if (showCreateLxcDialog) {
            CreateLxcDialog(
                users = usersList,
                onDismiss = { showCreateLxcDialog = false },
                onCreate = { host, node, uid, ram, cpu, disk ->
                    onCreateLxc(host, node, uid, ram, cpu, disk)
                    showCreateLxcDialog = false
                },
                onAttach = { uid, vmid, node, rootPass, sshPort ->
                    onAttachLxc(uid, vmid, node, rootPass, sshPort)
                    showCreateLxcDialog = false
                }
            )
        }

        if (showCreateKvmDialog) {
            CreateKvmDialog(
                users = usersList,
                onDismiss = { showCreateKvmDialog = false },
                onCreate = { host, plan, ram, cpu, disk, ip, uid ->
                    onCreateKvm(host, plan, ram, cpu, disk, ip, uid)
                    showCreateKvmDialog = false
                }
            )
        }

        if (selectedServerCredentials != null) {
            CredentialsDialog(
                creds = selectedServerCredentials!!,
                onDismiss = { selectedServerCredentials = null }
            )
        }

        if (selectedServerForMigration != null) {
            MigrateLxcDialog(
                server = selectedServerForMigration!!,
                onDismiss = { selectedServerForMigration = null },
                onMigrate = { targetNode ->
                    onMigrateLxc(selectedServerForMigration!!.id, targetNode)
                    selectedServerForMigration = null
                }
            )
        }

        if (selectedServerForDueDate != null) {
            SetLxcDueDateDialog(
                server = selectedServerForDueDate!!,
                onDismiss = { selectedServerForDueDate = null },
                onSave = { dateStr ->
                    onSetDueDateLxc(selectedServerForDueDate!!.id, dateStr)
                    selectedServerForDueDate = null
                }
            )
        }

        if (selectedKvmCredentials != null) {
            KvmCredentialsDialog(
                creds = selectedKvmCredentials!!,
                onDismiss = { selectedKvmCredentials = null }
            )
        }

        if (selectedKvmForEdit != null) {
            KvmEditDialog(
                server = selectedKvmForEdit!!,
                onDismiss = { selectedKvmForEdit = null },
                onSave = { request ->
                    onUpdateKvm(selectedKvmForEdit!!.id, request)
                    selectedKvmForEdit = null
                }
            )
        }

        if (selectedKvmForDetail != null) {
            KvmDetailDialog(
                server = selectedKvmForDetail!!,
                onDismiss = { selectedKvmForDetail = null }
            )
        }

        if (selectedKvmForRenewBalance != null) {
            KvmRenewBalanceDialog(
                server = selectedKvmForRenewBalance!!,
                onDismiss = { selectedKvmForRenewBalance = null },
                onConfirm = {
                    onRenewKvmFromBalance(selectedKvmForRenewBalance!!.id)
                    selectedKvmForRenewBalance = null
                }
            )
        }
    }
}

@Composable
fun LxcServerCard(
    server: LxcServer,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onPowerClick: (String) -> Unit,
    onSshClick: () -> Unit,
    onRepairClick: () -> Unit,
    onMigrateClick: () -> Unit,
    onSetDueDateClick: () -> Unit,
    onRenewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isRunning = server.status == "running"
    val isProvisioning = server.status == "provisioning"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Main Server Header Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular status dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = when {
                                isRunning -> SuccessGreen
                                isProvisioning -> WarningOrange
                                else -> DangerRed
                            },
                            shape = CircleShape
                        )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = server.hostname ?: "unnamed",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "LXC VMID: ${server.vmid} • Proxmox Node: ${server.node ?: "unknown"}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                // Node tag status
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "LXC", color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Specs summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecPill(icon = Icons.Default.DeveloperBoard, text = "${server.cpuLimit ?: 0} Core")
                SpecPill(icon = Icons.Default.Memory, text = "${server.memoryLimit ?: 0} MB")
                SpecPill(icon = Icons.Default.Storage, text = "${server.diskLimit ?: 0} GB")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // IP addresses row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lan, contentDescription = "IP Address", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = server.ipAddress ?: "No IP Address",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (server.dueDate != null) {
                    Text(
                        text = "Due: ${server.dueDate}",
                        color = WarningOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Expanding menu action tray
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Divider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "TELEMETRY ACTIONS",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Buttons array
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Power toggle start/stop
                        Button(
                            onClick = { onPowerClick(if (isRunning) "stop" else "start") },
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) DangerRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                                contentDescription = "Power",
                                tint = if (isRunning) DangerRed else SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRunning) "Stop" else "Start",
                                color = if (isRunning) DangerRed else SuccessGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Terminal credential viewer
                        Button(
                            onClick = onSshClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = "SSH", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SSH Command", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }

                        // Repair SSH
                        Button(
                            onClick = onRepairClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = "Repair", tint = WarningOrange, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Repair SSH", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Migrate Container
                        Button(
                            onClick = onMigrateClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Migrate", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Migrate Node", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }

                        // Set Expiry
                        Button(
                            onClick = onSetDueDateClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = "Expiry", tint = WarningOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Expiry", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Billing renew invoice
                        OutlinedButton(
                            onClick = onRenewClick,
                            modifier = Modifier.weight(1.5f).height(38.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Receipt, contentDescription = "Billing", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Renew Server", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }

                        // Danger delete
                        Button(
                            onClick = onDeleteClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Terminate", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KvmServerCard(
    server: KvmServer,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onRenewFromBalanceClick: () -> Unit,
    onSendBillingClick: () -> Unit,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isActive = server.status == "active"
    val isRunning = server.status == "active" // Assuming active KVM is running

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isExpanded) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Main Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(if (isActive) SuccessGreen else DangerRed, CircleShape)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = server.hostname,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "KVM • Plan: ${server.plan ?: "Standard"} • OS: ${server.os ?: "Linux"}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "KVM", color = MaterialTheme.colorScheme.tertiary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Specs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecPill(icon = Icons.Default.DeveloperBoard, text = "${server.cpuCore} vCPU")
                SpecPill(icon = Icons.Default.Memory, text = server.ram ?: "2 GB")
                SpecPill(icon = Icons.Default.Storage, text = server.disk ?: "40 GB")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // IP row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lan, contentDescription = "IP", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = server.ipv4,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (server.nextPayment != null) {
                    Text(
                        text = "Due: ${server.nextPayment}",
                        color = WarningOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Expanded action
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Divider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "KVM MANAGEMENT ACTIONS",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Exactly the 5 KVM actions: Renew from balance, send billing & notify, detail, edit, delete
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Renew from Balance
                        Button(
                            onClick = onRenewFromBalanceClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Renew Balance", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Renew Balance", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Send Billing & Notify
                        Button(
                            onClick = onSendBillingClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send Billing", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Billing & Notify", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Detail
                        Button(
                            onClick = onDetailClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Detail", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Detail", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }

                        // Edit
                        Button(
                            onClick = onEditClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarningOrange.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = WarningOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit", color = WarningOrange, fontSize = 11.sp)
                        }

                        // Delete
                        Button(
                            onClick = onDeleteClick,
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CreateLxcDialog(
    users: List<ClientUserEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, Int, Int, Int) -> Unit,
    onAttach: (Int, Int, String, String, Int) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Provision New, 1: Attach Existing
    var hostname by remember { mutableStateOf("") }
    var selectedNode by remember { mutableStateOf("antidonasi-node4") }
    var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.id ?: 1) }

    var ram by remember { mutableStateOf(1024) } // MB
    var cpu by remember { mutableStateOf(2) }
    var disk by remember { mutableStateOf(10) } // GB

    var vmidStr by remember { mutableStateOf("") }
    var rootPassword by remember { mutableStateOf("") }
    var sshPortStr by remember { mutableStateOf("22") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (activeTab == 0) "Provision LXC Container" else "Attach Existing LXC", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tab selector
                Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(4.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).background(if (activeTab == 0) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else Color.Transparent, RoundedCornerShape(6.dp)).clickable { activeTab = 0 }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PROVISION NEW", color = if (activeTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier.weight(1f).background(if (activeTab == 1) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else Color.Transparent, RoundedCornerShape(6.dp)).clickable { activeTab = 1 }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ATTACH EXISTING", color = if (activeTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (activeTab == 0) {
                    OutlinedTextField(
                        value = hostname,
                        onValueChange = { hostname = it },
                        label = { Text("Hostname") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = vmidStr,
                        onValueChange = { vmidStr = it },
                        label = { Text("Container VMID") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = rootPassword,
                        onValueChange = { rootPassword = it },
                        label = { Text("Root Password") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sshPortStr,
                        onValueChange = { sshPortStr = it },
                        label = { Text("SSH Port") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Select Node
                Column {
                    Text("Select Proxmox Node", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    val nodes = listOf("antidonasi-node4", "irengcloud-node1", "irengcloud-node2")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        nodes.forEach { node ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selectedNode == node) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (selectedNode == node) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .clickable { selectedNode = node }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = node.replace("irengcloud-", ""), color = if (selectedNode == node) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Select Client Owner
                Column {
                    Text("Select Client Owner", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        LazyColumn {
                            items(users) { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (selectedUserId == u.id) MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f) else Color.Transparent)
                                        .clickable { selectedUserId = u.id }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = u.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "ID: ${u.id}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                }
                                Divider(color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }

                if (activeTab == 0) {
                    // Specs sliders
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Memory (RAM)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Text("${ram} MB", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = ram.toFloat(),
                            onValueChange = { ram = (it / 256).toInt() * 256 },
                            valueRange = 512f..8192f,
                            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CPU Cores", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Text("$cpu Cores", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = cpu.toFloat(),
                            onValueChange = { cpu = it.toInt() },
                            valueRange = 1f..8f,
                            steps = 7,
                            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Disk Storage (SSD)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Text("$disk GB", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = disk.toFloat(),
                            onValueChange = { disk = it.toInt() },
                            valueRange = 5f..100f,
                            colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (activeTab == 0) {
                        onCreate(hostname, selectedNode, selectedUserId, ram, cpu, disk)
                    } else {
                        val vmidVal = vmidStr.toIntOrNull() ?: 0
                        val sshPortVal = sshPortStr.toIntOrNull() ?: 22
                        onAttach(selectedUserId, vmidVal, selectedNode, rootPassword, sshPortVal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = if (activeTab == 0) hostname.isNotBlank() else vmidStr.isNotBlank() && rootPassword.isNotBlank()
            ) {
                Text(if (activeTab == 0) "PROVISION" else "ATTACH", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun CreateKvmDialog(
    users: List<ClientUserEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, String, String, Int) -> Unit
) {
    var hostname by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf("KVM-2G") }
    var ipAddress by remember { mutableStateOf("") }
    var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.id ?: 1) }

    val plans = listOf("KVM-2G", "KVM-4G", "KVM-8G")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deploy KVM Virtual Machine", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = hostname,
                    onValueChange = { hostname = it },
                    label = { Text("Hostname") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ipAddress,
                    onValueChange = { ipAddress = it },
                    label = { Text("IPv4 Address") },
                    placeholder = { Text("e.g. 103.45.67.92") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Select plan
                Column {
                    Text("Select VM Plan", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        plans.forEach { plan ->
                            val isSelected = selectedPlan == plan
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSelected) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .clickable { selectedPlan = plan }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = plan, color = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Select Owner
                Column {
                    Text("Select Owner Client", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                        LazyColumn {
                            items(users) { u ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (selectedUserId == u.id) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else Color.Transparent)
                                        .clickable { selectedUserId = u.id }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = u.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "ID: ${u.id}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                }
                                Divider(color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ramStr = when (selectedPlan) {
                        "KVM-2G" -> "2048 MB"
                        "KVM-4G" -> "4096 MB"
                        else -> "8192 MB"
                    }
                    val cpuCount = when (selectedPlan) {
                        "KVM-2G" -> 1
                        "KVM-4G" -> 2
                        else -> 4
                    }
                    val diskStr = when (selectedPlan) {
                        "KVM-2G" -> "40 GB NVMe"
                        "KVM-4G" -> "80 GB NVMe"
                        else -> "160 GB NVMe"
                    }
                    onCreate(hostname, selectedPlan, ramStr, cpuCount, diskStr, ipAddress, selectedUserId)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                enabled = hostname.isNotBlank() && ipAddress.isNotBlank()
            ) {
                Text("DEPLOY VM", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun CredentialsDialog(
    creds: Pair<String, LxcServer>,
    onDismiss: () -> Unit
) {
    val sshCommand = creds.first
    val server = creds.second

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("SSH Entry Credentials", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Use this terminal command to establish an SSH connection to ${server.hostname ?: "unnamed"}.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)

                // Terminal card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "bash terminal", color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Icon(Icons.Default.Terminal, contentDescription = "CLI", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = sshCommand,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "SSH key info", tint = WarningOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SSH key forwarding is active. Root standard credentials have been pushed to Proxmox.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("DONE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun MigrateLxcDialog(
    server: LxcServer,
    onDismiss: () -> Unit,
    onMigrate: (String) -> Unit
) {
    var selectedNode by remember { mutableStateOf("irengcloud-node1") }
    val availableNodes = listOf("antidonasi-node4", "irengcloud-node1", "irengcloud-node2")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Migrate LXC Container", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "You are preparing to migrate ${server.hostname ?: "unnamed"} (VMID ${server.vmid}) from its current node (${server.node ?: "unknown"}).",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Text("Select Target Proxmox Node", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableNodes.forEach { node ->
                        val isCurrent = server.node == node
                        val isSelected = selectedNode == node

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                    else if (isCurrent) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else if (isCurrent) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = !isCurrent) { selectedNode = node }
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = node,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCurrent) {
                                        Text("Currently active hosting node", color = WarningOrange, fontSize = 10.sp)
                                    }
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Migration details", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Zero-downtime hot migration will attempt to execute online storage transfer.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onMigrate(selectedNode) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("INITIATE MIGRATION", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun SetLxcDueDateDialog(
    server: LxcServer,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var dateString by remember { mutableStateOf(server.dueDate ?: "2026-08-04") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Expiration Due Date", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Modify the active lease / billing expiration date for ${server.hostname ?: "unnamed"}.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = dateString,
                    onValueChange = { dateString = it },
                    label = { Text("Lease Due Date (YYYY-MM-DD)") },
                    placeholder = { Text("e.g. 2026-12-31") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Billing rule notice", tint = WarningOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Changing the expiration date manually affects automated suspend and invoice generation triggers.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (dateString.isNotBlank()) onSave(dateString) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = dateString.isNotBlank()
            ) {
                Text("SAVE DATE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun KvmCredentialsDialog(
    creds: Pair<String, KvmServer>,
    onDismiss: () -> Unit
) {
    val sshCommand = creds.first
    val server = creds.second

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("KVM SSH Entry Credentials", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Use this terminal command to establish an SSH connection to ${server.hostname}.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)

                // Terminal card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "bash terminal", color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Icon(Icons.Default.Terminal, contentDescription = "CLI", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = sshCommand,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "SSH key info", tint = WarningOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SSH port forward mapping is active on your allocated KVM node.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("DISMISS", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun KvmEditDialog(
    server: KvmServer,
    onDismiss: () -> Unit,
    onSave: (Map<String, Any>) -> Unit
) {
    var hostname by remember { mutableStateOf(server.hostname) }
    var plan by remember { mutableStateOf(server.plan ?: "") }
    var ipv4 by remember { mutableStateOf(server.ipv4) }
    var localIp by remember { mutableStateOf(server.localIp ?: "") }
    var ipv6 by remember { mutableStateOf(server.ipv6 ?: "") }
    var os by remember { mutableStateOf(server.os ?: "") }
    var cpuCore by remember { mutableStateOf(server.cpuCore) }
    var cpuModel by remember { mutableStateOf(server.cpuModel ?: "") }
    var ram by remember { mutableStateOf(server.ram ?: "") }
    var disk by remember { mutableStateOf(server.disk ?: "") }
    var bandwidth by remember { mutableStateOf(server.bandwidth ?: "") }
    var region by remember { mutableStateOf(server.region ?: "") }
    var status by remember { mutableStateOf(server.status) }
    var creationDate by remember { mutableStateOf(server.creationDate ?: "") }
    var nextPayment by remember { mutableStateOf(server.nextPayment ?: "") }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit KVM Server", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Update the configuration for KVM Server ${server.hostname}.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = hostname,
                    onValueChange = { hostname = it },
                    label = { Text("Hostname *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = plan,
                    onValueChange = { plan = it },
                    label = { Text("Plan Name *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ipv4,
                    onValueChange = { ipv4 = it },
                    label = { Text("IPv4 Address *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = localIp,
                    onValueChange = { localIp = it },
                    label = { Text("Local IP Address *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ipv6,
                    onValueChange = { ipv6 = it },
                    label = { Text("IPv6 Address") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = os,
                    onValueChange = { os = it },
                    label = { Text("OS / Image *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // CPU Core Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("vCPU Cores *", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (cpuCore > 1) cpuCore-- },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape).size(32.dp)
                        ) {
                            Text("-", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                        Text("$cpuCore", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = { cpuCore++ },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape).size(32.dp)
                        ) {
                            Text("+", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = cpuModel,
                    onValueChange = { cpuModel = it },
                    label = { Text("CPU Model *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ram,
                    onValueChange = { ram = it },
                    label = { Text("RAM (e.g. 2 GB, 2048 MB) *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = disk,
                    onValueChange = { disk = it },
                    label = { Text("Disk Space (e.g. 40 GB NVMe) *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bandwidth,
                    onValueChange = { bandwidth = it },
                    label = { Text("Bandwidth *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Region *") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = creationDate,
                    onValueChange = { creationDate = it },
                    label = { Text("Creation Date (YYYY-MM-DD) *") },
                    placeholder = { Text("e.g. 2026-05-20") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nextPayment,
                    onValueChange = { nextPayment = it },
                    label = { Text("Next Payment Date (YYYY-MM-DD) *") },
                    placeholder = { Text("e.g. 2026-06-20") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Status Dropdown selector
                Column {
                    Text("Server Status *", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    val statuses = listOf("active", "suspended", "expired", "pending", "cancelled")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        statuses.forEach { s ->
                            val isSel = status == s
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSel) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                    .border(1.dp, if (isSel) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                    .clickable { status = s }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s.substring(0, minOf(s.length, 4)).uppercase(),
                                    color = if (isSel) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Root Password") },
                    placeholder = { Text("Leave empty to keep unchanged") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.tertiary, unfocusedBorderColor = MaterialTheme.colorScheme.outline),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val request = mutableMapOf<String, Any>(
                        "user_id" to server.userId,
                        "hostname" to hostname,
                        "plan" to plan,
                        "ipv4" to ipv4,
                        "local_ip" to localIp,
                        "os" to os,
                        "cpu_core" to cpuCore,
                        "cpu_model" to cpuModel,
                        "ram" to ram,
                        "disk" to disk,
                        "bandwidth" to bandwidth,
                        "region" to region,
                        "creation_date" to creationDate,
                        "next_payment" to nextPayment,
                        "status" to status
                    )
                    if (server.invoiceId != null) {
                        request["invoice_id"] = server.invoiceId
                    }
                    if (ipv6.isNotBlank()) {
                        request["ipv6"] = ipv6
                    }
                    if (password.isNotBlank()) {
                        request["password"] = password
                    }
                    onSave(request)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                enabled = hostname.isNotBlank() && plan.isNotBlank() && ipv4.isNotBlank() && localIp.isNotBlank() && os.isNotBlank() && cpuModel.isNotBlank() && ram.isNotBlank() && disk.isNotBlank() && bandwidth.isNotBlank() && region.isNotBlank() && creationDate.isNotBlank() && nextPayment.isNotBlank()
            ) {
                Text("SAVE CHANGES", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun KvmDetailDialog(
    server: KvmServer,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KVM Server Details",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (server.status == "active") SuccessGreen.copy(alpha = 0.15f) else DangerRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = server.status.uppercase(),
                        color = if (server.status == "active") SuccessGreen else DangerRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Divider(color = MaterialTheme.colorScheme.outline)

                DetailRow(label = "Hostname", value = server.hostname)
                DetailRow(label = "Plan", value = server.plan ?: "Standard")
                DetailRow(label = "OS / Image", value = server.os ?: "-")
                DetailRow(label = "IPv4 Address", value = server.ipv4, isMonospace = true)
                DetailRow(label = "IPv6 Address", value = server.ipv6 ?: "-", isMonospace = true)
                DetailRow(label = "Local IP Address", value = server.localIp ?: "-", isMonospace = true)
                DetailRow(label = "vCPU Cores", value = "${server.cpuCore} Cores")
                DetailRow(label = "CPU Model", value = server.cpuModel ?: "-")
                DetailRow(label = "RAM Size", value = server.ram ?: "-")
                DetailRow(label = "Disk Space", value = server.disk ?: "-")
                DetailRow(label = "Bandwidth", value = server.bandwidth ?: "-")
                DetailRow(label = "Region", value = server.region ?: "-")
                DetailRow(label = "Created Date", value = server.creationDate ?: "-")
                DetailRow(label = "Next Payment Due", value = server.nextPayment ?: "-", isHighlight = true)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("CLOSE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    isMonospace: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal
        )
        Text(
            text = value,
            color = if (isHighlight) WarningOrange else MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default
        )
    }
}

@Composable
fun KvmRenewBalanceDialog(
    server: KvmServer,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Renew From Balance",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Are you sure you want to renew KVM Server ${server.hostname} directly from the user's account balance?",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Balance Info", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "This action will instantly deduct the plan cost from client's deposit register.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Text("RENEW NOW", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}
