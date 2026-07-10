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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.IrengViewModel

@Composable
fun DashboardScreen(
    viewModel: IrengViewModel,
    onLogout: () -> Unit,
    onNavigateToTab: (Int) -> Unit = {}
) {
    val statsResponse by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val onRefresh = { viewModel.refreshAll() }
    val onToggleDemo: (Boolean) -> Unit = { viewModel.toggleDemoMode(it) }

    val stats = statsResponse?.stats
    val nodes = statsResponse?.nodes ?: emptyList()
    val recentInvoices = statsResponse?.recentInvoices ?: emptyList()

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    val averageCpuUsage = remember(nodes) {
        if (nodes.isEmpty()) 0f else {
            var sum = 0f
            var count = 0
            nodes.forEach { node ->
                val cpuStr = node.cpu.replace("%", "").trim()
                val parsed = cpuStr.toFloatOrNull()
                if (parsed != null) {
                    sum += parsed
                    count++
                }
            }
            if (count > 0) sum / count else 0f
        }
    }

    val healthyNodesCount = remember(nodes) {
        nodes.count { it.status == "healthy" }
    }
    val offlineNodesCount = remember(nodes) {
        nodes.count { it.status != "healthy" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Dynamic refreshing indicator
        if (isLoading) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline
                )
            }
        }

        // Upper Admin Profile Bar
        item {
            AdminProfileBar(
                session = session,
                onToggleDemo = onToggleDemo,
                onLogout = onLogout,
                onRefresh = onRefresh,
                isLoading = isLoading
            )
        }

        // Stats Cards Matrix
        item {
            StatsMatrixSection(
                stats = stats,
                currencyFormatter = currencyFormatter,
                systemCpuUsage = averageCpuUsage,
                healthyNodesCount = healthyNodesCount,
                offlineNodesCount = offlineNodesCount,
                hasNodes = nodes.isNotEmpty()
            )
        }

        // Quick Actions Grid Section (Vibrant Palette style)
        item {
            QuickActionsSection(onNavigateToTab = onNavigateToTab)
        }

        // Custom Canvas Charts Section
        item {
            val charts = statsResponse?.charts
            if (charts != null) {
                ChartsSection(
                    charts = charts,
                    currencyFormatter = currencyFormatter
                )
            }
        }

        // Proxmox Node Status List
        item {
            SectionTitle(title = "Proxmox Nodes Telemetry", icon = Icons.Default.Dns)
        }

        if (nodes.isEmpty()) {
            item {
                EmptyStateCard(msg = "No nodes detected. Synchronize with Proxmox.")
            }
        } else {
            items(nodes) { node ->
                NodeStatusCard(node = node)
            }
        }

        // Recent Invoices / Activity Logs
        item {
            SectionTitle(title = "Recent Invoices", icon = Icons.Default.ReceiptLong)
        }

        if (recentInvoices.isEmpty()) {
            item {
                EmptyStateCard(msg = "No recent invoices logged.")
            }
        } else {
            items(recentInvoices) { invoice ->
                InvoiceLogCard(invoice = invoice, currencyFormatter = currencyFormatter)
            }
        }
    }
}

@Composable
fun AdminProfileBar(
    session: SessionConfig?,
    onToggleDemo: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile image
            if (session?.adminAvatar != null) {
                AsyncImage(
                    model = session.adminAvatar,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.tertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.tertiary)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session?.adminName ?: "Ireng Admin",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = session?.adminEmail ?: "admin@ireng.uk",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Mode indicator tag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = SuccessGreen,
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE SYSTEM",
                        color = SuccessGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Quick actions
            IconButton(onClick = onRefresh) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.secondary)
                }
            }

            var showSettingsMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSettingsMenu = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(
                    expanded = showSettingsMenu,
                    onDismissRequest = { showSettingsMenu = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = DangerRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Log Out", color = DangerRed, fontSize = 13.sp)
                            }
                        },
                        onClick = {
                            showSettingsMenu = false
                            onLogout()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatsMatrixSection(
    stats: DashboardStatsValues?,
    currencyFormatter: NumberFormat,
    systemCpuUsage: Float = 0f,
    healthyNodesCount: Int = 0,
    offlineNodesCount: Int = 0,
    hasNodes: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Revenue full width
        StatCardLarge(
            title = "TOTAL REVENUE GENERATED",
            value = if (stats != null) currencyFormatter.format(stats.totalRevenue) else "Rp 0",
            imageVector = Icons.Default.MonetizationOn,
            accentColor = SuccessGreen,
            systemCpuUsage = systemCpuUsage,
            healthyNodesCount = healthyNodesCount,
            offlineNodesCount = offlineNodesCount,
            hasNodes = hasNodes
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCardSmall(
                    title = "Active LXC",
                    value = (stats?.activeLxc ?: 0).toString(),
                    icon = Icons.Default.Layers,
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCardSmall(
                    title = "Active KVM",
                    value = (stats?.activeKvm ?: 0).toString(),
                    icon = Icons.Default.DeveloperBoard,
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCardSmall(
                    title = "App Servers",
                    value = (stats?.activeAppserver ?: stats?.activePtero ?: 0).toString(),
                    icon = Icons.Default.Apps,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCardSmall(
                    title = "Client Users",
                    value = (stats?.totalUsers ?: 0).toString(),
                    icon = Icons.Default.Group,
                    accentColor = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun QuickActionsSection(
    onNavigateToTab: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "QUICK UTILITIES",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = "NEW",
                icon = Icons.Default.Add,
                iconBgColor = Color(0xFFEFF6FF),
                iconColor = Color(0xFF2563EB),
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(1) } // Navigate to Servers tab
            )
            QuickActionButton(
                label = "SSH",
                icon = Icons.Default.Terminal,
                iconBgColor = Color(0xFFF5F3FF),
                iconColor = Color(0xFF7C3AED),
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(1) } // Navigate to Servers tab
            )
            QuickActionButton(
                label = "LOGS",
                icon = Icons.Default.History,
                iconBgColor = Color(0xFFFFF1F2),
                iconColor = Color(0xFFE11D48),
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(2) } // Navigate to Utilities tab
            )
            QuickActionButton(
                label = "CONFIG",
                icon = Icons.Default.Settings,
                iconBgColor = Color(0xFFFEF3C7),
                iconColor = Color(0xFFD97706),
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(2) } // Navigate to Utilities tab
            )
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 4.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun StatCardLarge(
    title: String,
    value: String,
    imageVector: ImageVector,
    accentColor: Color,
    systemCpuUsage: Float = 0f,
    healthyNodesCount: Int = 0,
    offlineNodesCount: Int = 0,
    hasNodes: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false,
                ambientColor = Color(0xFF6366F1).copy(alpha = 0.2f),
                spotColor = Color(0xFF6366F1).copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
                    )
                )
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color(0xFFC7D2FE), // Indigo-200
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = value,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = imageVector,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val displayLabel = if (hasNodes) "System CPU Load (Avg)" else "System Resource Usage"
            val displayValueText = if (hasNodes) String.format(Locale.US, "%.1f%%", systemCpuUsage) else "0%"
            val progressVal = if (hasNodes && systemCpuUsage > 0f) (systemCpuUsage / 100f).coerceIn(0f, 1f) else 0f

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayLabel,
                    color = Color(0xFFEEF2FF), // Lavender text
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = displayValueText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressVal)
                        .background(Color(0xFF34D399), RoundedCornerShape(4.dp)) // Emerald-400
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF34D399), CircleShape)
                    )
                    Text(
                        text = if (hasNodes) "$healthyNodesCount Nodes Online" else "No Nodes Online",
                        color = Color(0xFFE0E7FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (hasNodes && offlineNodesCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFFEF4444), CircleShape)
                        )
                        Text(
                            text = "$offlineNodesCount Nodes Offline",
                            color = Color(0xFFE0E7FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCardSmall(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun ChartsSection(
    charts: DashboardCharts,
    currencyFormatter: NumberFormat
) {
    var selectedChartTab by remember { mutableStateOf(0) } // 0: Revenue, 1: Growth, 2: Distribution

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Tabs selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val tabs = listOf("Revenue", "Users", "Regions")
                tabs.forEachIndexed { index, label ->
                    val isSelected = selectedChartTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.outline else Color.Transparent)
                            .clickable { selectedChartTab = index }
                            .padding(vertical = 8.dp),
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

            Spacer(modifier = Modifier.height(20.dp))

            // Draw current chart
            when (selectedChartTab) {
                0 -> {
                    // Revenue distribution vertical Bar Chart
                    val revData = charts.revenueByService
                    if (revData != null && revData.data.isNotEmpty()) {
                        Text(
                            text = "REVENUE BY HOSTING SERVICE",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        RevenueBarChart(labels = revData.labels, data = revData.data, currencyFormatter = currencyFormatter)
                    }
                }
                1 -> {
                    // User growth smooth trend Line Chart
                    val growthData = charts.userGrowth
                    if (growthData != null && growthData.data.isNotEmpty()) {
                        Text(
                            text = "CUMULATIVE USER REGISTRATION TREND",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        UserGrowthLineChart(labels = growthData.labels, data = growthData.data)
                    }
                }
                2 -> {
                    // Regions server distribution Donut Chart
                    val distData = charts.serverDistribution
                    if (distData != null && distData.data.isNotEmpty()) {
                        Text(
                            text = "PROXMOX SERVERS GEOGRAPHIC REGIONS",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        RegionsDonutChart(labels = distData.labels, data = distData.data)
                    }
                }
            }
        }
    }
}

@Composable
fun RevenueBarChart(
    labels: List<String>,
    data: List<Double>,
    currencyFormatter: NumberFormat
) {
    val maxVal = remember(data) { data.maxOrNull() ?: 1.0 }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        data.forEachIndexed { index, value ->
            val label = labels.getOrNull(index) ?: ""
            val progress = (value / maxVal).toFloat()

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = label, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = currencyFormatter.format(value),
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Progress Bar custom drawn
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                                ),
                                shape = RoundedCornerShape(5.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun UserGrowthLineChart(
    labels: List<String>,
    data: List<Double>
) {
    val maxVal = remember(data) { data.maxOrNull() ?: 1.0 }
    val minVal = remember(data) { data.minOrNull() ?: 0.0 }
    val range = (maxVal - minVal).coerceAtLeast(1.0)

    // Capture colors before Canvas block
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryAlphaColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val spacing = width / (data.size - 1)

            val points = data.mapIndexed { index, value ->
                val x = index * spacing
                val y = height - (((value - minVal) / range) * (height - 40.dp.toPx())).toFloat() - 20.dp.toPx()
                Offset(x, y)
            }

            // Draw grid line columns
            for (i in 0 until data.size) {
                val x = i * spacing
                drawLine(
                    color = outlineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
            }

            // Draw smooth Bezier curve path
            val path = Path().apply {
                if (points.isNotEmpty()) {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        val pPrev = points[i - 1]
                        val pCurr = points[i]
                        val cp1X = pPrev.x + (pCurr.x - pPrev.x) / 2f
                        val cp1Y = pPrev.y
                        val cp2X = pPrev.x + (pCurr.x - pPrev.x) / 2f
                        val cp2Y = pCurr.y
                        cubicTo(cp1X, cp1Y, cp2X, cp2Y, pCurr.x, pCurr.y)
                    }
                }
            }

            // Draw fill area below line
            val fillPath = Path().apply {
                addPath(path)
                if (points.isNotEmpty()) {
                    lineTo(points.last().x, height)
                    lineTo(points.first().x, height)
                    close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryAlphaColor, Color.Transparent)
                )
            )

            drawPath(
                path = path,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw anchor dots on points
            points.forEach { point ->
                drawCircle(
                    color = surfaceColor,
                    radius = 5.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = primaryColor,
                    radius = 3.dp.toPx(),
                    center = point
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Labels Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { label ->
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RegionsDonutChart(
    labels: List<String>,
    data: List<Double>
) {
    val total = remember(data) { data.sum().coerceAtLeast(1.0) }
    val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary, WarningOrange, SuccessGreen)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Draw Chart
        Box(
            modifier = Modifier
                .size(100.dp)
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                data.forEachIndexed { index, value ->
                    val sweepAngle = ((value / total) * 360f).toFloat()
                    val color = colors[index % colors.size]

                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        size = Size(size.width, size.height),
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    startAngle += sweepAngle
                }
            }

            // Donut center display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = total.toInt().toString(), color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(text = "SERVERS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(24.dp))

        // Legend list
        Column(
            modifier = Modifier.weight(1.2f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            data.forEachIndexed { index, value ->
                val label = labels.getOrNull(index) ?: ""
                val percent = ((value / total) * 100).toInt()
                val color = colors[index % colors.size]

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$label ($percent%)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun EmptyStateCard(msg: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = msg, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
fun NodeStatusCard(node: DashboardNode) {
    val isOnline = node.status == "healthy"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isOnline) SuccessGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (node.type == "Proxmox") Icons.Default.Dns else Icons.Default.DirectionsBoat,
                    contentDescription = "Node Type",
                    tint = if (isOnline) SuccessGreen else DangerRed,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(text = "CPU: ${node.cpu}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(text = "RAM: ${node.ram}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
            }

            Box(
                modifier = Modifier
                    .background(
                        if (isOnline) SuccessGreen.copy(alpha = 0.15f) else DangerRed.copy(alpha = 0.15f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isOnline) "ONLINE" else "OFFLINE",
                    color = if (isOnline) SuccessGreen else DangerRed,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun InvoiceLogCard(
    invoice: Invoice,
    currencyFormatter: NumberFormat
) {
    val isPaid = invoice.status == "paid"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isPaid) SuccessGreen.copy(alpha = 0.12f) else WarningOrange.copy(alpha = 0.12f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.Pending,
                    contentDescription = "Status",
                    tint = if (isPaid) SuccessGreen else WarningOrange,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = invoice.externalId,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${invoice.user?.name ?: "Client"} • ${invoice.type.uppercase()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = currencyFormatter.format(invoice.amount),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = invoice.status.uppercase(),
                    color = if (isPaid) SuccessGreen else WarningOrange,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
