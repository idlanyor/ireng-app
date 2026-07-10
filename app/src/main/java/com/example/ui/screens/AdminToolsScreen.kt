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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
fun AdminToolsScreen(
    viewModel: IrengViewModel,
    onDownloadBackup: (String) -> Unit,
    onExportUsersExcel: () -> Unit,
    onImportUsersExcel: (ByteArray, String) -> Unit
) {
    var activeSubTool by remember { mutableStateOf<Int?>(null) } // null: Grid menu, 1: Users, 2: Coupons, 3: Tickets, 4: Backups, 5: Products, 6: LXC Edge, 7: Blog Manager, 8: Landing CMS

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    val onCreateUser: (String, String, String, String?) -> Unit = { name, email, role, wa -> viewModel.createUser(name, email, role, wa) }
    val onEditUser: (Int, String, String, String, String?) -> Unit = { id, name, email, role, wa -> viewModel.editUser(id, name, email, role, wa) }
    val onDeleteUser: (Int) -> Unit = { id -> viewModel.deleteUser(id) }
    val onAdjustBalance: (Int, String, Double, String) -> Unit = { id, dir, amt, reason -> viewModel.adjustUserBalance(id, dir, amt, reason) }

    val onCreateCoupon: (String, String, String, Double, String?) -> Unit = { code, type, scope, value, desc -> viewModel.createCoupon(code, type, scope, value, desc) }
    val onDeleteCoupon: (Int) -> Unit = { id -> viewModel.deleteCoupon(id) }
    val onReplyTicket: (String, String) -> Unit = { id, msg -> viewModel.replyToTicket(id, msg) }
    val onUpdateTicketStatus: (String, String) -> Unit = { id, status -> viewModel.updateTicketStatus(id, status) }
    val onCreateBackup: () -> Unit = { viewModel.createBackup() }
    val onRestoreBackup: (String) -> Unit = { name -> viewModel.restoreBackup(name) }
    val onDeleteBackup: (String) -> Unit = { name -> viewModel.deleteBackup(name) }

    val onCreateProduct: (String, String, Double, Int, Int, Int, Int?, String?, String?, String?, List<Int>?, Boolean) -> Unit = { name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active ->
        viewModel.createProduct(name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
    }
    val onEditProduct: (Int, String, String, Double, Int, Int, Int, Int?, String?, String?, String?, List<Int>?, Boolean) -> Unit = { id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active ->
        viewModel.editProduct(id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
    }
    val onDeleteProduct: (Int) -> Unit = { id -> viewModel.deleteProduct(id) }

    val onRefreshNodeHealth: () -> Unit = { viewModel.fetchLxcNodeHealth() }
    val onRefreshNetworking: () -> Unit = { viewModel.fetchLxcNetworking() }
    val onSyncSshPorts: () -> Unit = { viewModel.syncLxcSshPorts() }
    val onReconcilePortForward: (Int) -> Unit = { dbId -> viewModel.reconcilePortForward(dbId) }
    val onRemoveUnauthorizedPortForward: (String, String, Int, String, Int) -> Unit = { node, proto, extPort, intIp, intPort ->
        viewModel.removeUnauthorizedPortForward(node, proto, extPort, intIp, intPort)
    }
    val onReconcileDomain: (Int) -> Unit = { dbId -> viewModel.reconcileDomain(dbId) }
    val onRemoveUnauthorizedDomain: (String, String) -> Unit = { node, dom ->
        viewModel.removeUnauthorizedDomain(node, dom)
    }
    val onAssignPortForward: (String, String, Int, String, Int, Int, String?) -> Unit = { node, proto, extPort, intIp, intPort, uId, desc ->
        viewModel.assignPortForward(node, proto, extPort, intIp, intPort, uId, desc)
    }
    val onAssignDomain: (String, String, String, Int, Int) -> Unit = { node, dom, intIp, intPort, uId ->
        viewModel.assignDomain(node, dom, intIp, intPort, uId)
    }

    val onCreatePost: (String, String, String?, Boolean) -> Unit = { title, content, img, pub -> viewModel.createBlogPost(title, content, img, pub) }
    val onEditPost: (Int, String, String, String?, Boolean) -> Unit = { id, title, content, img, pub -> viewModel.editBlogPost(id, title, content, img, pub) }
    val onDeletePost: (Int) -> Unit = { id -> viewModel.deleteBlogPost(id) }

    val onUpdateSettings: (Map<String, String>) -> Unit = { settings -> viewModel.updateSiteSettings(settings) }
    val onTestWebhook: () -> Unit = { viewModel.testLandingWebhook() }
    val onValidateCoupon: (String?, Int, String?, Int?) -> Unit = { code, prodId, type, months -> viewModel.validateCoupon(code, prodId, type, months) }
    val onClearCouponValidation: () -> Unit = { viewModel.clearCouponValidation() }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = activeSubTool,
            transitionSpec = {
                if (targetState != null) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            },
            label = "SubToolTransition"
        ) { subTool ->
            if (subTool == null) {
                // Grid Menu of Admin Tools
                ToolsGridMenu(onToolSelected = { activeSubTool = it })
            } else {
                // Individual Sub Tool View with Back Navigation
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
                                1 -> "Users Directory"
                                2 -> "Promo Coupons"
                                3 -> "Support Tickets"
                                4 -> "System Backups"
                                5 -> "Products Pricing"
                                6 -> "LXC Edge & Networking"
                                7 -> "Blog Manager"
                                8 -> "Landing CMS & Settings"
                                else -> ""
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (subTool) {
                            1 -> UsersToolView(viewModel.users, onCreateUser, onEditUser, onDeleteUser, onAdjustBalance, currencyFormatter, onExportUsersExcel, onImportUsersExcel)
                            2 -> CouponsToolView(viewModel.coupons, onCreateCoupon, onDeleteCoupon, viewModel.couponValidationResult, onValidateCoupon, onClearCouponValidation, viewModel.products)
                            3 -> TicketsToolView(viewModel.tickets, onReplyTicket, onUpdateTicketStatus)
                            4 -> BackupsToolView(viewModel.backups, onCreateBackup, onRestoreBackup, onDeleteBackup, onDownloadBackup)
                            5 -> ProductsToolView(viewModel.products, currencyFormatter, onCreateProduct, onEditProduct, onDeleteProduct)
                            6 -> LxcNetworkingToolView(
                                usersFlow = viewModel.users,
                                nodeHealthFlow = viewModel.nodeHealth,
                                lxcNetworkingFlow = viewModel.lxcNetworking,
                                onRefreshNodeHealth = onRefreshNodeHealth,
                                onRefreshNetworking = onRefreshNetworking,
                                onSyncSshPorts = onSyncSshPorts,
                                onReconcilePortForward = onReconcilePortForward,
                                onRemoveUnauthorizedPortForward = onRemoveUnauthorizedPortForward,
                                onReconcileDomain = onReconcileDomain,
                                onRemoveUnauthorizedDomain = onRemoveUnauthorizedDomain,
                                onAssignPortForward = onAssignPortForward,
                                onAssignDomain = onAssignDomain
                            )
                            7 -> BlogToolView(viewModel.blogPosts, onCreatePost, onEditPost, onDeletePost)
                            8 -> LandingCmsToolView(viewModel.siteSettings, onUpdateSettings, onTestWebhook)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsGridMenu(onToolSelected: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "IRENGCLOUD SYSTEM UTILITIES",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(top = 10.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard(
                    title = "Users Account",
                    desc = "Manage balances, user credentials & limits",
                    icon = Icons.Default.Group,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onToolSelected(1) }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard(
                    title = "Promo Coupons",
                    desc = "Deploy discount coupons & scopes",
                    icon = Icons.Default.ConfirmationNumber,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { onToolSelected(2) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard(
                    title = "Tickets Center",
                    desc = "Answer support queries & chat feeds",
                    icon = Icons.Default.SupportAgent,
                    color = SuccessGreen,
                    onClick = { onToolSelected(3) }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                ToolMenuCard(
                    title = "SQL Backups",
                    desc = "Generate mysqldump snapshots & restore",
                    icon = Icons.Default.CloudDownload,
                    color = WarningOrange,
                    onClick = { onToolSelected(4) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1.0f)) {
                ToolMenuCard(
                    title = "Products List",
                    desc = "Hosting packages specifications reference",
                    icon = Icons.Default.ShoppingBag,
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = { onToolSelected(5) }
                )
            }
            Box(modifier = Modifier.weight(1.0f)) {
                ToolMenuCard(
                    title = "LXC Edge & NAT",
                    desc = "Manage port forwards, node health & domains",
                    icon = Icons.Default.Lan,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onToolSelected(6) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.weight(1.0f)) {
                ToolMenuCard(
                    title = "Blog Manager",
                    desc = "Write, edit, and publish blog posts",
                    icon = Icons.Default.Article,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { onToolSelected(7) }
                )
            }
            Box(modifier = Modifier.weight(1.0f)) {
                ToolMenuCard(
                    title = "Landing CMS",
                    desc = "Update public settings, titles & webhook",
                    icon = Icons.Default.Web,
                    color = WarningOrange,
                    onClick = { onToolSelected(8) }
                )
            }
        }
    }
}

@Composable
fun ToolMenuCard(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

// ================== 1. USERS UTILITY ==================
@Composable
fun UsersToolView(
    usersFlow: StateFlow<List<ClientUserEntity>>,
    onCreateUser: (String, String, String, String?) -> Unit,
    onEditUser: (Int, String, String, String, String?) -> Unit,
    onDeleteUser: (Int) -> Unit,
    onAdjustBalance: (Int, String, Double, String) -> Unit,
    currencyFormatter: NumberFormat,
    onExportUsersExcel: () -> Unit,
    onImportUsersExcel: (ByteArray, String) -> Unit
) {
    val users by usersFlow.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showCreateUserDialog by remember { mutableStateOf(false) }
    var selectedUserForBalance by remember { mutableStateOf<ClientUserEntity?>(null) }
    var selectedUserForEdit by remember { mutableStateOf<ClientUserEntity?>(null) }

    val filtered = users.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search client name / email...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.secondary) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExportUsersExcel,
                    modifier = Modifier.weight(1f).height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Export Excel", tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EXPORT EXCEL", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val mockExcelPayload = "Excel Binary Mock Data".toByteArray()
                        onImportUsersExcel(mockExcelPayload, "users_import.xlsx")
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Import Excel", tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("IMPORT EXCEL", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(filtered) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = user.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = user.email, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                                Box(
                                    modifier = Modifier.background(
                                        if (user.role == "admin") WarningOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                                        RoundedCornerShape(6.dp)
                                    ).padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(text = user.role.uppercase(), color = if (user.role == "admin") WarningOrange else MaterialTheme.colorScheme.secondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "ACC BALANCE", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = currencyFormatter.format(user.balance),
                                        color = SuccessGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = { selectedUserForBalance = user },
                                        modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Icon(Icons.Default.AddCard, contentDescription = "Add Balance", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    }
                                    IconButton(
                                        onClick = { selectedUserForEdit = user },
                                        modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit User", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteUser(user.id) },
                                        modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.15f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating action create user
        FloatingActionButton(
            onClick = { showCreateUserDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.background,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 20.dp)
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = "Add User")
        }

        // Dialog forms
        if (showCreateUserDialog) {
            CreateUserDialog(onDismiss = { showCreateUserDialog = false }, onCreate = onCreateUser)
        }

        if (selectedUserForEdit != null) {
            EditUserDialog(user = selectedUserForEdit!!, onDismiss = { selectedUserForEdit = null }, onEdit = onEditUser)
        }

        if (selectedUserForBalance != null) {
            AdjustBalanceDialog(user = selectedUserForBalance!!, onDismiss = { selectedUserForBalance = null }, onConfirm = onAdjustBalance)
        }
    }
}

@Composable
fun CreateUserDialog(onDismiss: () -> Unit, onCreate: (String, String, String, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("client") }
    var whatsapp by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Client Account", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp (Optional)") }, placeholder = { Text("e.g. 62812345...") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())

                Column {
                    Text("Account Role", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("client", "admin").forEach { r ->
                            val isSel = role == r
                            Box(
                                modifier = Modifier.weight(1f).background(if (isSel) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).clickable { role = r }.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = r.uppercase(), color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, email, role, whatsapp.ifBlank { null }); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), enabled = name.isNotBlank() && email.isNotBlank()) {
                Text("REGISTER", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun EditUserDialog(user: ClientUserEntity, onDismiss: () -> Unit, onEdit: (Int, String, String, String, String?) -> Unit) {
    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var role by remember { mutableStateOf(user.role) }
    var whatsapp by remember { mutableStateOf(user.whatsapp ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Client Details", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onEdit(user.id, name, email, role, whatsapp.ifBlank { null }); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), enabled = name.isNotBlank() && email.isNotBlank()) {
                Text("SAVE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun AdjustBalanceDialog(user: ClientUserEntity, onDismiss: () -> Unit, onConfirm: (Int, String, Double, String) -> Unit) {
    var direction by remember { mutableStateOf("credit") } // credit (+), debit (-)
    var amountStr by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adjust User Balance", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "User: ${user.name}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("credit", "debit").forEach { dir ->
                        val isSel = direction == dir
                        val isCredit = dir == "credit"
                        Box(
                            modifier = Modifier.weight(1f).background(if (isSel) (if (isCredit) SuccessGreen.copy(alpha = 0.15f) else DangerRed.copy(alpha = 0.15f)) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).border(1.dp, if (isSel) (if (isCredit) SuccessGreen else DangerRed) else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).clickable { direction = dir }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = if (isCredit) "CREDIT (+)" else "DEBIT (-)", color = if (isSel) (if (isCredit) SuccessGreen else DangerRed) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount (IDR)") }, placeholder = { Text("e.g. 50000") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Adjustment Reason") }, placeholder = { Text("e.g. Top up via bank transfer") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    onConfirm(user.id, direction, amt, reason)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = amountStr.toDoubleOrNull() != null && reason.isNotBlank()
            ) {
                Text("APPLY", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

// ================== 2. COUPONS UTILITY ==================
@Composable
fun CouponsToolView(
    couponsFlow: StateFlow<List<Coupon>>,
    onCreateCoupon: (String, String, String, Double, String?) -> Unit,
    onDeleteCoupon: (Int) -> Unit,
    validationResultFlow: StateFlow<CouponValidationResponse?>,
    onValidateCoupon: (String?, Int, String?, Int?) -> Unit,
    onClearValidation: () -> Unit,
    productsFlow: StateFlow<List<Product>>
) {
    val coupons by couponsFlow.collectAsStateWithLifecycle()
    val validationResult by validationResultFlow.collectAsStateWithLifecycle()
    val products by productsFlow.collectAsStateWithLifecycle()
    var showCreateCouponDialog by remember { mutableStateOf(false) }
    var couponCodeVal by remember { mutableStateOf("") }
    var selectedProductId by remember { mutableStateOf<Int?>(null) }
    var showValidationSection by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showValidationSection = !showValidationSection },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "COUPON VALIDATOR SANDBOX",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Icon(
                        imageVector = if (showValidationSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle validation",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (showValidationSection) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = couponCodeVal,
                        onValueChange = { couponCodeVal = it },
                        label = { Text("Coupon Code") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Target Product", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            products.forEach { product ->
                                val isSel = selectedProductId == product.id
                                Box(
                                    modifier = Modifier
                                        .background(if (isSel) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                        .clickable { selectedProductId = product.id }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${product.name} (IDR ${product.price.toInt()})",
                                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (selectedProductId != null) {
                                    onValidateCoupon(couponCodeVal.ifBlank { null }, selectedProductId!!, "new", 1)
                                }
                            },
                            modifier = Modifier.weight(1f).height(36.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            enabled = selectedProductId != null
                        ) {
                            Text("VALIDATE", color = MaterialTheme.colorScheme.background, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        val vResult = validationResult
                        if (vResult != null) {
                            Button(
                                onClick = {
                                    couponCodeVal = ""
                                    selectedProductId = null
                                    onClearValidation()
                                },
                                modifier = Modifier.weight(1f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("CLEAR", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    val vResultForPreview = validationResult
                    if (vResultForPreview != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Preview calculation:",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Original: IDR ${vResultForPreview.originalAmount.toInt()} | Discount: IDR ${vResultForPreview.discountAmount.toInt()}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Final Price: IDR ${vResultForPreview.finalAmount.toInt()}",
                                    color = SuccessGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (coupons.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No discount coupons available.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(coupons) { coupon ->
                        val isPercent = coupon.type == "percent"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = if (coupon.isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant),
                            border = if (coupon.isActive) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = coupon.code, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier.padding(start = 10.dp).background(if (coupon.isActive) SuccessGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = if (coupon.isActive) "Active" else "Expired", color = if (coupon.isActive) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                        }
                                    }
                                    Text(text = coupon.description ?: "Discount code", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                    Text(text = "Discount: ${coupon.value}${if (isPercent) "%" else " IDR"} (${coupon.scope ?: "all"} plans)", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                                IconButton(onClick = { onDeleteCoupon(coupon.id) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showCreateCouponDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Coupon")
            }

            if (showCreateCouponDialog) {
                CreateCouponDialog(onDismiss = { showCreateCouponDialog = false }, onCreate = onCreateCoupon)
            }
        }
    }
}

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.background,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    content: @Composable () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        content()
    }
}

@Composable
fun CreateCouponDialog(onDismiss: () -> Unit, onCreate: (String, String, String, Double, String?) -> Unit) {
    var code by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("percent") } // percent, fixed
    var scope by remember { mutableStateOf("all") } // all, lxc, kvm
    var valueStr by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generate Discount Coupon", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Coupon Code (e.g. SAVE30)") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("percent", "fixed").forEach { t ->
                        val isSel = type == t
                        Box(
                            modifier = Modifier.weight(1f).background(if (isSel) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).clickable { type = t }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = t.uppercase(), color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("all", "lxc", "kvm").forEach { sc ->
                        val isSel = scope == sc
                        Box(
                            modifier = Modifier.weight(1f).background(if (isSel) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).clickable { scope = sc }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = sc.uppercase(), color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(value = valueStr, onValueChange = { valueStr = it }, label = { Text(if (type == "percent") "Discount Value (%)" else "Fixed Value (IDR)") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Short Description") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(code, type, scope, valueStr.toDoubleOrNull() ?: 0.0, description.ifBlank { null }); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), enabled = code.isNotBlank() && valueStr.toDoubleOrNull() != null) {
                Text("CREATE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

// ================== 3. SUPPORT TICKETS UTILITY ==================
@Composable
fun TicketsToolView(
    ticketsFlow: StateFlow<List<Ticket>>,
    onReply: (String, String) -> Unit,
    onStatusUpdate: (String, String) -> Unit
) {
    val tickets by ticketsFlow.collectAsStateWithLifecycle()
    var selectedTicket by remember { mutableStateOf<Ticket?>(null) }
    var replyMessage by remember { mutableStateOf("") }

    if (selectedTicket == null) {
        // Tickets List
        if (tickets.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No support tickets currently logged.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tickets) { ticket ->
                    val isClosed = ticket.status == "closed"
                    val isPendingAdmin = ticket.status == "open" || ticket.status == "customer_reply"

                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedTicket = ticket },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isPendingAdmin) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ticket.externalId,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Box(
                                    modifier = Modifier.background(
                                        when {
                                            isClosed -> MaterialTheme.colorScheme.outline
                                            isPendingAdmin -> DangerRed.copy(alpha = 0.15f)
                                            else -> SuccessGreen.copy(alpha = 0.15f)
                                        },
                                        RoundedCornerShape(6.dp)
                                    ).padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = ticket.status.uppercase(),
                                        color = when {
                                            isClosed -> MaterialTheme.colorScheme.onSurfaceVariant
                                            isPendingAdmin -> DangerRed
                                            else -> SuccessGreen
                                        },
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = ticket.subject, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "From: ${ticket.user?.name ?: "Client"} • Category: ${ticket.category.uppercase()}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))

                            if (ticket.contextLabel != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 8.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Default.Terminal, contentDescription = "Terminal Context", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = ticket.contextLabel, color = MaterialTheme.colorScheme.onSurface, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Conversation Feed & Chat box
        val activeTicket = tickets.firstOrNull { it.id == selectedTicket!!.id } ?: selectedTicket!!

        Column(modifier = Modifier.fillMaxSize()) {
            // Internal Header
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { selectedTicket = null }) {
                    Icon(Icons.Default.Close, contentDescription = "Close chat", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Text(
                    text = activeTicket.externalId,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                // Quick Close Button
                if (activeTicket.status != "closed") {
                    TextButton(onClick = { onStatusUpdate(activeTicket.externalId, "closed") }) {
                        Text("CLOSE TICKET", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { onStatusUpdate(activeTicket.externalId, "open") }) {
                        Text("REOPEN", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Replies scrollable area
            LazyColumn(
                modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Initial message or subject description
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp)).padding(12.dp)
                    ) {
                        Column {
                            Text(text = "TICKET SUBJECT:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(text = activeTicket.subject, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            Text(text = "Priority Level: ${activeTicket.priority.uppercase()}", color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }

                items(activeTicket.replies) { r ->
                    val isAdmin = r.userId == 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isAdmin) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(0.85f),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAdmin) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, if (isAdmin) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isAdmin) "Admin Support" else (r.user?.name ?: "Client Owner"),
                                        color = if (isAdmin) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(text = r.createdAt.substringAfter(" "), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                                }
                                Text(text = r.message, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))

                                if (r.attachmentName != null) {
                                    Row(
                                        modifier = Modifier.padding(top = 8.dp).background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp)).padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.AttachFile, contentDescription = "Proof", tint = WarningOrange, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = r.attachmentName, color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chat input row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = replyMessage,
                    onValueChange = { replyMessage = it },
                    placeholder = { Text("Write response comment...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                IconButton(
                    onClick = {
                        if (replyMessage.isNotBlank()) {
                            onReply(activeTicket.externalId, replyMessage)
                            replyMessage = ""
                        }
                    },
                    modifier = Modifier.size(46.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                    enabled = replyMessage.isNotBlank()
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.background)
                }
            }
        }
    }
}

// ================== 4. SQL BACKUPS UTILITY ==================
@Composable
fun BackupsToolView(
    backupsFlow: StateFlow<List<Backup>>,
    onCreateBackup: () -> Unit,
    onRestore: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDownload: (String) -> Unit
) {
    val backups by backupsFlow.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Trigger Backups Button
            Button(
                onClick = onCreateBackup,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarningOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Storage, contentDescription = "Backup", tint = MaterialTheme.colorScheme.background)
                Spacer(modifier = Modifier.width(10.dp))
                Text("TRIGGER NEW DATABASE BACKUP", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "HISTORIC SQL DUMPS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

            Spacer(modifier = Modifier.height(10.dp))

            if (backups.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No SQL backup snapshots found.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(backups) { backup ->
                        val sizeMb = String.format("%.2f MB", backup.size.toDouble() / (1024 * 1024))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FolderZip, contentDescription = "SQL", tint = WarningOrange, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = backup.filename,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "Created: ${backup.createdAt} • Size: $sizeMb",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onRestore(backup.filename) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WarningOrange.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Restore, contentDescription = "Restore", tint = WarningOrange, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Restore", color = WarningOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { onDownload(backup.filename) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = "Download", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Download", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { onDelete(backup.filename) },
                                        modifier = Modifier.weight(1f).height(34.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                                        shape = RoundedCornerShape(6.dp),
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
        }
    }
}

// ================== 5. PRODUCTS PRICING UTILITY ==================
@Composable
fun ProductsToolView(
    productsFlow: StateFlow<List<Product>>,
    currencyFormatter: NumberFormat,
    onCreateProduct: (String, String, Double, Int, Int, Int, Int?, String?, String?, String?, List<Int>?, Boolean) -> Unit,
    onEditProduct: (Int, String, String, Double, Int, Int, Int, Int?, String?, String?, String?, List<Int>?, Boolean) -> Unit,
    onDeleteProduct: (Int) -> Unit
) {
    val products by productsFlow.collectAsStateWithLifecycle()
    var showProductDialog by remember { mutableStateOf(false) }
    var selectedProductForEdit by remember { mutableStateOf<Product?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf("all") }

    val categories = listOf("all", "lxc", "kvm", "appserver", "lxc_nat", "lxc_addon")

    val itemsToDisplay = remember(products, selectedCategoryFilter) {
        val base = products.ifEmpty {
            listOf(
                Product(1, "LXC Standard SG", "lxc", 35000.0, 2, 1024, 15, 45, "1 Gbps", "Unlimited", "LXC Container Singapore", listOf(1, 3, 6, 12), true),
                Product(2, "LXC Premium SG", "lxc", 75000.0, 4, 4096, 50, 20, "1 Gbps", "Unlimited", "LXC Container High RAM", listOf(1, 3, 6, 12), true),
                Product(3, "KVM Starter ID", "kvm", 150000.0, 2, 2048, 40, 10, "1 Gbps", "10 TB", "KVM Virtual Machine Indonesia", listOf(1, 3, 6, 12), true)
            )
        }
        if (selectedCategoryFilter == "all") {
            base
        } else {
            base.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Action: Add Product Button
        Button(
            onClick = {
                selectedProductForEdit = null
                showProductDialog = true
            },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Product", tint = MaterialTheme.colorScheme.background)
            Spacer(modifier = Modifier.width(10.dp))
            Text("CREATE NEW HOSTING PLAN", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Horizontal Category Filter Bar
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategoryFilter == cat
                Box(
                    modifier = Modifier
                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                        .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .clickable { selectedCategoryFilter = cat }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat.uppercase(),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Products List
        if (itemsToDisplay.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No products match the selected category.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(itemsToDisplay) { plan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = if (plan.isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, if (plan.isActive) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (plan.category == "lxc" || plan.category == "lxc_nat") MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (plan.category == "lxc" || plan.category == "lxc_nat") Icons.Default.Layers else Icons.Default.DeveloperBoard,
                                        contentDescription = plan.category,
                                        tint = if (plan.category == "lxc" || plan.category == "lxc_nat") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = plan.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        if (!plan.isActive) {
                                            Box(
                                                modifier = Modifier.padding(start = 8.dp).background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Inactive", color = DangerRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Category: ${plan.category.uppercase()} • Stock: ${plan.stock ?: "Unlim"}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = currencyFormatter.format(plan.price),
                                        color = SuccessGreen,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(text = "/ Month", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, modifier = Modifier.padding(top = 1.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "CPU: ${plan.cpu} Cores • RAM: ${plan.memory} MB • SSD: ${plan.disk} GB",
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (!plan.description.isNullOrBlank()) {
                                        Text(
                                            text = plan.description,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            selectedProductForEdit = plan
                                            showProductDialog = true
                                        },
                                        modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    }

                                    IconButton(
                                        onClick = { onDeleteProduct(plan.id) },
                                        modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.1f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        ProductFormDialog(
            product = selectedProductForEdit,
            onDismiss = { showProductDialog = false },
            onConfirm = { id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active ->
                if (id == null) {
                    onCreateProduct(name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
                } else {
                    onEditProduct(id, name, cat, price, cpu, ram, disk, stock, speed, bwidth, desc, billing, active)
                }
                showProductDialog = false
            }
        )
    }
}

@Composable
fun ProductFormDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onConfirm: (
        id: Int?,
        name: String,
        category: String,
        price: Double,
        cpu: Int,
        memory: Int,
        disk: Int,
        stock: Int?,
        portspeed: String?,
        bandwidth: String?,
        description: String?,
        billingDurations: List<Int>?,
        isActive: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var category by remember { mutableStateOf(product?.category ?: "lxc") }
    var priceStr by remember { mutableStateOf(product?.price?.toLong()?.toString() ?: "") }
    var cpuStr by remember { mutableStateOf(product?.cpu?.toString() ?: "2") }
    var memoryStr by remember { mutableStateOf(product?.memory?.toString() ?: "1024") }
    var diskStr by remember { mutableStateOf(product?.disk?.toString() ?: "20") }
    var stockStr by remember { mutableStateOf(product?.stock?.toString() ?: "100") }
    var portspeed by remember { mutableStateOf(product?.portspeed ?: "1 Gbps") }
    var bandwidth by remember { mutableStateOf(product?.bandwidth ?: "Unlimited") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var isActive by remember { mutableStateOf(product?.isActive ?: true) }

    val categories = listOf("lxc", "kvm", "appserver", "lxc_nat", "lxc_addon")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (product == null) "Create Hosting Plan" else "Edit Hosting Plan",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Plan Name") },
                    placeholder = { Text("e.g. LXC Standard SG") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Chips
                Text("Category", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = category == cat
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cat.uppercase(), color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Price
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (IDR / Month)") },
                    placeholder = { Text("e.g. 35000") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // CPU cores & RAM MB Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cpuStr,
                        onValueChange = { cpuStr = it },
                        label = { Text("CPU (Cores)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = memoryStr,
                        onValueChange = { memoryStr = it },
                        label = { Text("RAM (MB)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                // SSD Disk & Stock Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = diskStr,
                        onValueChange = { diskStr = it },
                        label = { Text("SSD (GB)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("Stock") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                // Portspeed & Bandwidth Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = portspeed,
                        onValueChange = { portspeed = it },
                        label = { Text("Network Speed") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bandwidth,
                        onValueChange = { bandwidth = it },
                        label = { Text("Bandwidth") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Brief plan features details") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Is Active Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Plan Status", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary, checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalPrice = priceStr.toDoubleOrNull() ?: 0.0
                    val finalCpu = cpuStr.toIntOrNull() ?: 1
                    val finalMemory = memoryStr.toIntOrNull() ?: 512
                    val finalDisk = diskStr.toIntOrNull() ?: 10
                    val finalStock = stockStr.toIntOrNull()

                    onConfirm(
                        product?.id,
                        name,
                        category,
                        finalPrice,
                        finalCpu,
                        finalMemory,
                        finalDisk,
                        finalStock,
                        portspeed,
                        bandwidth,
                        description,
                        product?.billingDurations ?: listOf(1, 3, 6, 12),
                        isActive
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = name.isNotBlank() && priceStr.toDoubleOrNull() != null
            ) {
                Text("SAVE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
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
fun LxcNetworkingToolView(
    usersFlow: StateFlow<List<ClientUserEntity>>,
    nodeHealthFlow: StateFlow<Map<String, Any>?>,
    lxcNetworkingFlow: StateFlow<Map<String, Any>?>,
    onRefreshNodeHealth: () -> Unit,
    onRefreshNetworking: () -> Unit,
    onSyncSshPorts: () -> Unit,
    onReconcilePortForward: (Int) -> Unit,
    onRemoveUnauthorizedPortForward: (String, String, Int, String, Int) -> Unit,
    onReconcileDomain: (Int) -> Unit,
    onRemoveUnauthorizedDomain: (String, String) -> Unit,
    onAssignPortForward: (String, String, Int, String, Int, Int, String?) -> Unit,
    onAssignDomain: (String, String, String, Int, Int) -> Unit
) {
    val users by usersFlow.collectAsStateWithLifecycle()
    val nodeHealth by nodeHealthFlow.collectAsStateWithLifecycle()
    val lxcNetworking by lxcNetworkingFlow.collectAsStateWithLifecycle()
    var networkTab by remember { mutableStateOf(0) } // 0: Nodes, 1: NAT Rules, 2: Domains

    var showAddForwardDialog by remember { mutableStateOf(false) }
    var showAddDomainDialog by remember { mutableStateOf(false) }

    // Selected unauthorized rule for mapping
    var mappingForwardRule by remember { mutableStateOf<Map<String, Any>?>(null) }
    var mappingDomainRule by remember { mutableStateOf<Map<String, Any>?>(null) }

    val nodesList = remember(nodeHealth) {
        nodeHealth?.get("nodes") as? List<Map<String, Any>> ?: emptyList()
    }

    val forwardsList = remember(lxcNetworking) {
        lxcNetworking?.get("port_forwards") as? List<Map<String, Any>> ?: emptyList()
    }

    val domainsList = remember(lxcNetworking) {
        lxcNetworking?.get("domains") as? List<Map<String, Any>> ?: emptyList()
    }

    LaunchedEffect(Unit) {
        onRefreshNodeHealth()
        onRefreshNetworking()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tabs = listOf("Edge Nodes", "Port Forwards", "Nginx Domains")
            tabs.forEachIndexed { index, label ->
                val isSelected = networkTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                        .clickable { networkTab = index }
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

        when (networkTab) {
            0 -> {
                // Nodes Status Tab
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRefreshNodeHealth,
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reprobe", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reprobe Health", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }

                        Button(
                            onClick = onSyncSshPorts,
                            modifier = Modifier.weight(1.2f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Sync", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync SSH Ports", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (nodesList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        nodesList.forEach { node ->
                            val name = node["name"] as? String ?: "Unknown"
                            val online = node["online"] as? Boolean ?: false
                            val sshStatus = node["ssh_status"] as? String ?: "failed"
                            val latency = node["latency"] as? String ?: "N/A"
                            val uptime = node["uptime"] as? String ?: "N/A"
                            val containers = (node["containers"] as? Double ?: node["containers"] as? Int ?: 0).toString()

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (online) MaterialTheme.colorScheme.outline else DangerRed.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(if (online) SuccessGreen else DangerRed, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = name, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (sshStatus == "connected") SuccessGreen.copy(alpha = 0.12f)
                                                    else DangerRed.copy(alpha = 0.12f),
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "SSH: ${sshStatus.uppercase()}",
                                                color = if (sshStatus == "connected") SuccessGreen else DangerRed,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Ping Latency", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                            Text(latency, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Column {
                                            Text("Active Uptime", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                            Text(uptime, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Column {
                                            Text("Containers", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                            Text("$containers active", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Port Forwards Tab
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ACTIVE NAT REDIRECTS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

                        Button(
                            onClick = { showAddForwardDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Forward", tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DEPLOY NAT", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (forwardsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("No NAT rules loaded.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(forwardsList) { rule ->
                                val id = (rule["id"] as? Double ?: rule["id"] as? Int ?: 0).toInt()
                                val node = rule["node"] as? String ?: "Unknown"
                                val proto = rule["protocol"] as? String ?: "tcp"
                                val extPort = (rule["external_port"] as? Double ?: rule["external_port"] as? Int ?: 0).toInt()
                                val intIp = rule["internal_ip"] as? String ?: "10.10.10.1"
                                val intPort = (rule["internal_port"] as? Double ?: rule["internal_port"] as? Int ?: 0).toInt()
                                val authorized = rule["authorized"] as? Boolean ?: false
                                val desc = rule["description"] as? String ?: "Unlabeled rule"

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (authorized) MaterialTheme.colorScheme.outline else DangerRed.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Router, contentDescription = "NAT", tint = if (authorized) MaterialTheme.colorScheme.primary else DangerRed, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = ":$extPort → $intIp:$intPort",
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (authorized) SuccessGreen.copy(alpha = 0.12f)
                                                        else DangerRed.copy(alpha = 0.12f),
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (authorized) "SYNCED" else "UNAUTHORIZED",
                                                    color = if (authorized) SuccessGreen else DangerRed,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = "Node: $node • Proto: ${proto.uppercase()} • $desc", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!authorized) {
                                                // Rogue rule actions
                                                TextButton(
                                                    onClick = {
                                                        onRemoveUnauthorizedPortForward(node, proto, extPort, intIp, intPort)
                                                    },
                                                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Tear down", modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Purge Rule", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Button(
                                                    onClick = { mappingForwardRule = rule },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    modifier = Modifier.height(28.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                                ) {
                                                    Text("Map Client", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                // Synced rule action - reconcile
                                                OutlinedButton(
                                                    onClick = { onReconcilePortForward(id) },
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.height(28.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                                ) {
                                                    Icon(Icons.Default.Sync, contentDescription = "Reload", tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Reload Live Rules", color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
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

            2 -> {
                // Domains Tab
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ACTIVE NGINX REVERSE PROXIES", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

                        Button(
                            onClick = { showAddDomainDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Domain", tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DEPLOY VHOST", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (domainsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("No reverse domains loaded.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(domainsList) { rule ->
                                val id = (rule["id"] as? Double ?: rule["id"] as? Int ?: 0).toInt()
                                val node = rule["node"] as? String ?: "Unknown"
                                val domain = rule["domain"] as? String ?: "Unknown"
                                val intIp = rule["internal_ip"] as? String ?: "10.10.10.1"
                                val intPort = (rule["internal_port"] as? Double ?: rule["internal_port"] as? Int ?: 0).toInt()
                                val authorized = rule["authorized"] as? Boolean ?: false

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (authorized) MaterialTheme.colorScheme.outline else DangerRed.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Dns, contentDescription = "Domain", tint = if (authorized) MaterialTheme.colorScheme.primary else DangerRed, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = domain,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (authorized) SuccessGreen.copy(alpha = 0.12f)
                                                        else DangerRed.copy(alpha = 0.12f),
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (authorized) "SYNCED" else "UNAUTHORIZED",
                                                    color = if (authorized) SuccessGreen else DangerRed,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = "Node: $node • Proxying to: $intIp:$intPort", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (!authorized) {
                                                // Rogue rule actions
                                                TextButton(
                                                    onClick = {
                                                        onRemoveUnauthorizedDomain(node, domain)
                                                    },
                                                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Tear down", modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Purge Vhost", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Button(
                                                    onClick = { mappingDomainRule = rule },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    modifier = Modifier.height(28.dp),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                                ) {
                                                    Text("Map Client", color = MaterialTheme.colorScheme.background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                // Synced rule action - reconcile
                                                OutlinedButton(
                                                    onClick = { onReconcileDomain(id) },
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.height(28.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                                ) {
                                                    Icon(Icons.Default.Sync, contentDescription = "Reload", tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Reload Vhost", color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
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
    }

    // Modal dialogs
    if (showAddForwardDialog) {
        CreatePortForwardDialog(
            users = users,
            onDismiss = { showAddForwardDialog = false },
            onDeploy = { node, proto, ext, ip, internalPort, userId, desc ->
                onAssignPortForward(node, proto, ext, ip, internalPort, userId, desc)
                showAddForwardDialog = false
            }
        )
    }

    if (showAddDomainDialog) {
        CreateDomainProxyDialog(
            users = users,
            onDismiss = { showAddDomainDialog = false },
            onDeploy = { node, domain, ip, port, userId ->
                onAssignDomain(node, domain, ip, port, userId)
                showAddDomainDialog = false
            }
        )
    }

    if (mappingForwardRule != null) {
        val node = mappingForwardRule!!["node"] as? String ?: ""
        val proto = mappingForwardRule!!["protocol"] as? String ?: "tcp"
        val extPort = (mappingForwardRule!!["external_port"] as? Double ?: mappingForwardRule!!["external_port"] as? Int ?: 0).toInt()
        val intIp = mappingForwardRule!!["internal_ip"] as? String ?: ""
        val intPort = (mappingForwardRule!!["internal_port"] as? Double ?: mappingForwardRule!!["internal_port"] as? Int ?: 0).toInt()

        AssignRuleDialog(
            title = "Record Rogue NAT Rule",
            subtitle = "Assign mapping :$extPort to internal $intIp:$intPort",
            users = users,
            onDismiss = { mappingForwardRule = null },
            onAssign = { userId, desc ->
                onAssignPortForward(node, proto, extPort, intIp, intPort, userId, desc)
                mappingForwardRule = null
            }
        )
    }

    if (mappingDomainRule != null) {
        val node = mappingDomainRule!!["node"] as? String ?: ""
        val domain = mappingDomainRule!!["domain"] as? String ?: ""
        val intIp = mappingDomainRule!!["internal_ip"] as? String ?: ""
        val intPort = (mappingDomainRule!!["internal_port"] as? Double ?: mappingDomainRule!!["internal_port"] as? Int ?: 0).toInt()

        AssignRuleDialog(
            title = "Record Rogue Vhost",
            subtitle = "Assign proxy domain $domain to container $intIp:$intPort",
            users = users,
            onDismiss = { mappingDomainRule = null },
            onAssign = { userId, desc ->
                onAssignDomain(node, domain, intIp, intPort, userId)
                mappingDomainRule = null
            }
        )
    }
}

@Composable
fun CreatePortForwardDialog(
    users: List<ClientUserEntity>,
    onDismiss: () -> Unit,
    onDeploy: (String, String, Int, String, Int, Int, String?) -> Unit
) {
    var selectedNode by remember { mutableStateOf("antidonasi-node4") }
    var protocol by remember { mutableStateOf("tcp") }
    var externalPortStr by remember { mutableStateOf("") }
    var internalIp by remember { mutableStateOf("") }
    var internalPortStr by remember { mutableStateOf("") }
    var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.id ?: 1) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deploy Edge NAT Mapping", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Select Node
                Column {
                    Text("Proxmox Edge Router Node", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val nodes = listOf("antidonasi-node4", "irengcloud-node1")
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

                // Protocol
                Column {
                    Text("Protocol", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("tcp", "udp").forEach { proto ->
                            val isSelected = protocol == proto
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .clickable { protocol = proto }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = proto.uppercase(), color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = externalPortStr,
                    onValueChange = { externalPortStr = it },
                    label = { Text("External Edge Port") },
                    placeholder = { Text("e.g. 22025") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = internalIp,
                    onValueChange = { internalIp = it },
                    label = { Text("Container Private IP") },
                    placeholder = { Text("e.g. 10.10.10.125") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = internalPortStr,
                    onValueChange = { internalPortStr = it },
                    label = { Text("Internal Destination Port") },
                    placeholder = { Text("e.g. 22") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Rule Description (Optional)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Owner client
                Column {
                    Text("Associate Owner Client", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ext = externalPortStr.toIntOrNull() ?: 0
                    val intPort = internalPortStr.toIntOrNull() ?: 22
                    onDeploy(selectedNode, protocol, ext, internalIp, intPort, selectedUserId, description.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = externalPortStr.isNotBlank() && internalIp.isNotBlank() && internalPortStr.isNotBlank()
            ) {
                Text("DEPLOY NAT", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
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
fun CreateDomainProxyDialog(
    users: List<ClientUserEntity>,
    onDismiss: () -> Unit,
    onDeploy: (String, String, String, Int, Int) -> Unit
) {
    var selectedNode by remember { mutableStateOf("irengcloud-node1") }
    var domain by remember { mutableStateOf("") }
    var internalIp by remember { mutableStateOf("") }
    var internalPortStr by remember { mutableStateOf("80") }
    var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.id ?: 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Deploy Nginx Domain Reverse Proxy", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Select Node
                Column {
                    Text("Nginx Edge Node Provider", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val nodes = listOf("antidonasi-node4", "irengcloud-node1")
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

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("Domain Name (vhost)") },
                    placeholder = { Text("e.g. app.mycustomer.id") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = internalIp,
                    onValueChange = { internalIp = it },
                    label = { Text("Container Private IP") },
                    placeholder = { Text("e.g. 10.10.10.105") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = internalPortStr,
                    onValueChange = { internalPortStr = it },
                    label = { Text("Container Port") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Owner client
                Column {
                    Text("Associate Owner Client", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val portVal = internalPortStr.toIntOrNull() ?: 80
                    onDeploy(selectedNode, domain, internalIp, portVal, selectedUserId)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                enabled = domain.isNotBlank() && internalIp.isNotBlank() && internalPortStr.isNotBlank()
            ) {
                Text("DEPLOY VHOST", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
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
fun AssignRuleDialog(
    title: String,
    subtitle: String,
    users: List<ClientUserEntity>,
    onDismiss: () -> Unit,
    onAssign: (Int, String) -> Unit
) {
    var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.id ?: 1) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium)

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Label") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Select Client Owner", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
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
            }
        },
        confirmButton = {
            Button(
                onClick = { onAssign(selectedUserId, description) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("BIND & REGISTER", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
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

// ================== 7. BLOG MANAGER UTILITY ==================
@Composable
fun BlogToolView(
    blogPostsFlow: StateFlow<List<BlogPost>>,
    onCreatePost: (String, String, String?, Boolean) -> Unit,
    onEditPost: (Int, String, String, String?, Boolean) -> Unit,
    onDeletePost: (Int) -> Unit
) {
    val blogPosts by blogPostsFlow.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedPostForEdit by remember { mutableStateOf<BlogPost?>(null) }

    val filtered = blogPosts.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.content.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search articles...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.secondary) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No blog posts found.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(filtered) { post ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = post.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "Slug: ${post.slug}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    Box(
                                        modifier = Modifier.background(
                                            if (post.isPublished) SuccessGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outline,
                                            RoundedCornerShape(6.dp)
                                        ).padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (post.isPublished) "PUBLISHED" else "DRAFT",
                                            color = if (post.isPublished) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (!post.excerpt.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = post.excerpt, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 2)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Author: ${post.author?.name ?: "Admin"}",
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontSize = 11.sp
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(
                                            onClick = { selectedPostForEdit = post },
                                            modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeletePost(post.id) },
                                            modifier = Modifier.size(32.dp).background(DangerRed.copy(alpha = 0.15f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.background,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Article")
        }

        if (showCreateDialog) {
            CreateBlogPostDialog(onDismiss = { showCreateDialog = false }, onCreate = onCreatePost)
        }

        if (selectedPostForEdit != null) {
            EditBlogPostDialog(post = selectedPostForEdit!!, onDismiss = { selectedPostForEdit = null }, onEdit = onEditPost)
        }
    }
}

@Composable
fun CreateBlogPostDialog(onDismiss: () -> Unit, onCreate: (String, String, String?, Boolean) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var featuredImage by remember { mutableStateOf("") }
    var isPublished by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write New Article", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content (HTML/Text)") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth().height(120.dp))
                OutlinedTextField(value = featuredImage, onValueChange = { featuredImage = it }, label = { Text("Featured Image URL (Optional)") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublished, onCheckedChange = { isPublished = it }, colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish immediately", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title, content, featuredImage.ifBlank { null }, isPublished); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), enabled = title.isNotBlank() && content.isNotBlank()) {
                Text("PUBLISH", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun EditBlogPostDialog(post: BlogPost, onDismiss: () -> Unit, onEdit: (Int, String, String, String?, Boolean) -> Unit) {
    var title by remember { mutableStateOf(post.title) }
    var content by remember { mutableStateOf(post.content) }
    var featuredImage by remember { mutableStateOf(post.featuredImage ?: "") }
    var isPublished by remember { mutableStateOf(post.isPublished) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Article", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth().height(120.dp))
                OutlinedTextField(value = featuredImage, onValueChange = { featuredImage = it }, label = { Text("Featured Image URL") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublished, onCheckedChange = { isPublished = it }, colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Published Status", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onEdit(post.id, title, content, featuredImage.ifBlank { null }, isPublished); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), enabled = title.isNotBlank() && content.isNotBlank()) {
                Text("SAVE CHANGES", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

// ================== 8. LANDING CMS UTILITY ==================
@Composable
fun LandingCmsToolView(
    settingsFlow: StateFlow<List<SiteSetting>>,
    onUpdateSettings: (Map<String, String>) -> Unit,
    onTestWebhook: () -> Unit
) {
    val settings by settingsFlow.collectAsStateWithLifecycle()
    var selectedSettingForEdit by remember { mutableStateOf<SiteSetting?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "SITE CONFIGURATIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Button(
                onClick = onTestWebhook,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Icon(Icons.Default.Mail, contentDescription = "Test Mail", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("TEST EMAIL", color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (settings.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No site settings synchronized.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(settings) { setting ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = setting.key.replace("_", " ").uppercase(),
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = setting.value ?: "",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(onClick = { selectedSettingForEdit = setting }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit value", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        if (selectedSettingForEdit != null) {
            var editingValue by remember { mutableStateOf(selectedSettingForEdit!!.value ?: "") }
            AlertDialog(
                onDismissRequest = { selectedSettingForEdit = null },
                title = { Text("Edit Site Setting", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = selectedSettingForEdit!!.key.replace("_", " ").uppercase(),
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = editingValue,
                            onValueChange = { editingValue = it },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onUpdateSettings(mapOf(selectedSettingForEdit!!.key to editingValue))
                            selectedSettingForEdit = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("SAVE", color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedSettingForEdit = null }) {
                        Text("CANCEL", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

