package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ===================== CLIENT PROFILE =====================

@JsonClass(generateAdapter = true)
data class ClientProfile(
    val id: Int,
    val name: String,
    val email: String,
    val whatsapp: String?,
    val avatar: String?,
    @Json(name = "ptero_id") val pteroId: Int?,
    @Json(name = "ptero_email") val pteroEmail: String?,
    @Json(name = "google_id") val googleId: String?,
    val role: String,
    val balance: String,
    @Json(name = "panel_password") val panelPassword: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

// ===================== CLIENT LXC SERVER =====================

@JsonClass(generateAdapter = true)
data class ClientLxcServer(
    val id: Int,
    val vmid: Int,
    val hostname: String?,
    val node: String?,
    val status: String?,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "ip_address") val ipAddress: String?,
    @Json(name = "internal_ip") val internalIp: String?,
    @Json(name = "ssh_port") val sshPort: String?,
    @Json(name = "cpu_limit") val cpuLimit: Int?,
    @Json(name = "memory_limit") val memoryLimit: Int?,
    @Json(name = "disk_limit") val diskLimit: Int?,
    @Json(name = "root_password") val rootPassword: String?,
    @Json(name = "portForwards") val portForwards: List<ClientPortForward>? = emptyList(),
    val domains: List<ClientDomain>? = emptyList(),
    val user: ClientUserBrief? = null
)

@JsonClass(generateAdapter = true)
data class ClientPortForward(
    val id: Int,
    @Json(name = "lxc_server_id") val lxcServerId: Int,
    @Json(name = "external_port") val externalPort: Int,
    @Json(name = "internal_port") val internalPort: Int,
    val protocol: String,
    val status: String?
)

@JsonClass(generateAdapter = true)
data class ClientDomain(
    val id: Int,
    @Json(name = "lxc_server_id") val lxcServerId: Int,
    val domain: String,
    @Json(name = "internal_port") val internalPort: Int,
    @Json(name = "ssl_enabled") val sslEnabled: Boolean?,
    val status: String?
)

@JsonClass(generateAdapter = true)
data class ClientUserBrief(
    val id: Int,
    val name: String,
    val email: String,
    val avatar: String?,
    val role: String?,
    val balance: String?
)

// ===================== CLIENT KVM SERVER =====================

@JsonClass(generateAdapter = true)
data class ClientKvmServer(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "invoice_id") val invoiceId: Int?,
    val hostname: String,
    val plan: String?,
    val password: String?,
    val ipv4: String,
    @Json(name = "local_ip") val localIp: String?,
    val region: String?,
    val ram: String?,
    @Json(name = "cpu_core") val cpuCore: Int,
    @Json(name = "cpu_model") val cpuModel: String?,
    val disk: String?,
    val bandwidth: String?,
    val os: String?,
    val ipv6: String?,
    val status: String,
    @Json(name = "auto_renew") val autoRenew: Boolean?,
    @Json(name = "creation_date") val creationDate: String?,
    @Json(name = "next_payment") val nextPayment: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?,
    @Json(name = "latest_invoice") val latestInvoice: ClientInvoice? = null,
    val user: ClientUserBrief? = null
)

// ===================== CLIENT INVOICE =====================

@JsonClass(generateAdapter = true)
data class ClientInvoice(
    val id: Int,
    @Json(name = "external_id") val externalId: String,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "product_id") val productId: Int? = null,
    @Json(name = "server_id") val serverId: Int? = null,
    @Json(name = "server_type") val serverType: String? = null,
    val type: String?,
    val status: String,
    val amount: Double?,
    @Json(name = "original_amount") val originalAmount: Double? = null,
    @Json(name = "discount_amount") val discountAmount: Double? = null,
    val months: Int? = null,
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "paid_at") val paidAt: String?,
    @Json(name = "payment_url") val paymentUrl: String? = null,
    @Json(name = "payment_link") val paymentLink: String? = null,
    @Json(name = "qr_content") val qrContent: String? = null,
    @Json(name = "payment_reference") val paymentReference: String? = null,
    @Json(name = "midtrans_id") val midtransId: String? = null,
    val node: String? = null,
    val ostemplate: String? = null,
    val region: String? = null,
    @Json(name = "os_image") val osImage: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null,
    val product: ClientProductBrief? = null
) {
    /** Unified payment URL regardless of which field the API populated. */
    val effectivePaymentUrl: String? get() = paymentLink ?: paymentUrl
}

@JsonClass(generateAdapter = true)
data class ClientProductBrief(
    val id: Int,
    val name: String,
    val price: Double?,
    val category: String?
)

// ===================== CLIENT PRODUCT =====================

@JsonClass(generateAdapter = true)
data class ClientProduct(
    val id: Int,
    val name: String,
    val category: String,
    val price: String?,
    val cpu: Int?,
    val memory: Int?,
    val disk: Int?,
    val stock: Int?,
    val portspeed: String?,
    val bandwidth: String?,
    val description: String?,
    @Json(name = "billing_durations") val billingDurations: List<Int>?,
    @Json(name = "is_active") val isActive: Boolean?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

// ===================== CLIENT TICKET =====================

@JsonClass(generateAdapter = true)
data class ClientTicket(
    val id: Int,
    @Json(name = "external_id") val externalId: String,
    @Json(name = "user_id") val userId: Int,
    val subject: String,
    val category: String,
    val priority: String,
    val status: String,
    @Json(name = "context_label") val contextLabel: String?,
    @Json(name = "is_unread") val isUnread: Boolean?,
    @Json(name = "replies_count") val repliesCount: Int?,
    @Json(name = "last_reply_at") val lastReplyAt: String?,
    @Json(name = "last_activity_at") val lastActivityAt: String?,
    @Json(name = "last_activity_role") val lastActivityRole: String?,
    @Json(name = "closed_at") val closedAt: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?,
    @Json(name = "latest_reply") val latestReply: ClientTicketReply? = null,
    @Json(name = "ticketable") val ticketable: Map<String, Any>? = null
)

@JsonClass(generateAdapter = true)
data class ClientTicketReply(
    val id: Int,
    val message: String,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "attachment_name") val attachmentName: String?,
    @Json(name = "attachment_url") val attachmentUrl: String?,
    @Json(name = "created_at") val createdAt: String?,
    val user: ClientUserBrief? = null
)

// ===================== CLIENT TICKET DETAIL =====================

@JsonClass(generateAdapter = true)
data class ClientTicketDetailResponse(
    val ticket: ClientTicketDetail
)

@JsonClass(generateAdapter = true)
data class ClientTicketDetail(
    val id: Int,
    @Json(name = "external_id") val externalId: String,
    val subject: String,
    val category: String,
    val priority: String,
    val status: String,
    @Json(name = "created_at") val createdAt: String?,
    val replies: List<ClientTicketReply> = emptyList()
)

// ===================== API TOKEN =====================

@JsonClass(generateAdapter = true)
data class ClientApiToken(
    val id: Int,
    val name: String,
    @Json(name = "last_used_at") val lastUsedAt: String?,
    @Json(name = "created_at") val createdAt: String?
)

// ===================== RESPONSE WRAPPERS =====================

@JsonClass(generateAdapter = true)
data class ClientLxcListResponse(
    val servers: List<ClientLxcServer>
)

@JsonClass(generateAdapter = true)
data class ClientKvmListResponse(
    val servers: List<ClientKvmServer>
)

@JsonClass(generateAdapter = true)
data class ClientProductListResponse(
    val products: List<ClientProduct>
)

@JsonClass(generateAdapter = true)
data class ClientTicketListResponse(
    val tickets: List<ClientTicket>,
    @Json(name = "unread_count") val unreadCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class ClientTokenListResponse(
    val tokens: List<ClientApiToken>
)

@JsonClass(generateAdapter = true)
data class ClientLxcDetailResponse(
    val server: ClientLxcServer,
    @Json(name = "real_status") val realStatus: String?,
    @Json(name = "live_ssh_port") val liveSshPort: Int?
)

@JsonClass(generateAdapter = true)
data class ClientLxcNodesResponse(
    val nodes: List<ClientNode>
)

@JsonClass(generateAdapter = true)
data class ClientNode(
    val node: String,
    val status: String,
    val uptime: Long?,
    val maxcpu: Int?,
    val maxmem: Long?,
    val mem: Long?,
    val maxdisk: Long?,
    val disk: Long?,
    val cpu: Double?,
    val templates: List<ClientTemplate>? = null
)

@JsonClass(generateAdapter = true)
data class ClientTemplate(
    val volid: String,
    val format: String?,
    val size: Long?
)

@JsonClass(generateAdapter = true)
data class ClientLxcOrderResponse(
    val message: String,
    val invoice: Map<String, Any>?,
    @Json(name = "payment_url") val paymentUrl: String?,
    @Json(name = "paid_by_discount") val paidByDiscount: Boolean? = false
)

@JsonClass(generateAdapter = true)
data class ClientCouponValidateResponse(
    val message: String,
    val coupon: ClientCouponBrief?,
    @Json(name = "original_amount") val originalAmount: Double,
    @Json(name = "discount_amount") val discountAmount: Double,
    @Json(name = "final_amount") val finalAmount: Double,
    @Json(name = "discount_months") val discountMonths: Int
)

@JsonClass(generateAdapter = true)
data class ClientCouponBrief(
    val id: Int,
    val code: String,
    val type: String,
    val scope: String?,
    @Json(name = "discount_duration") val discountDuration: String?,
    @Json(name = "discount_duration_months") val discountDurationMonths: Int?,
    val value: Double,
    val description: String?
)

@JsonClass(generateAdapter = true)
data class ClientPortForwardAddResponse(
    val message: String,
    val forward: ClientPortForward? = null
)

@JsonClass(generateAdapter = true)
data class ClientDomainAddResponse(
    val message: String,
    val domain: ClientDomain? = null
)

@JsonClass(generateAdapter = true)
data class ClientLookingGlassResponse(
    val output: String
)

@JsonClass(generateAdapter = true)
data class ClientServerBrief(
    val id: Int,
    val hostname: String,
    val status: String,
    val type: String
)

@JsonClass(generateAdapter = true)
data class ClientUserServersResponse(
    val servers: List<ClientServerBrief>
)

// ===================== CLIENT APP SERVER (Pterodactyl) =====================

@JsonClass(generateAdapter = true)
data class ClientAppServer(
    val id: Int,
    @Json(name = "user_id") val userId: Int? = null,
    val uuid: String? = null,
    val identifier: String? = null,
    val name: String,
    @Json(name = "egg_id") val eggId: Int? = null,
    @Json(name = "node_name") val nodeName: String? = null,
    @Json(name = "ip_address") val ipAddress: String? = null,
    val port: Int? = null,
    @Json(name = "cpu_limit") val cpuLimit: Int? = null,
    @Json(name = "memory_limit") val memoryLimit: Int? = null,
    @Json(name = "disk_limit") val diskLimit: Int? = null,
    val status: String,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "auto_renew") val autoRenew: Boolean? = null,
    @Json(name = "latest_invoice") val latestInvoice: ClientInvoice? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class ClientAppEgg(
    val id: Int,
    val name: String,
    val uuid: String? = null,
    val description: String? = null
)

@JsonClass(generateAdapter = true)
data class ClientAppProduct(
    val id: Int,
    val name: String,
    val price: String?,
    val category: String? = null,
    val cpu: Int? = null,
    val memory: Int? = null,
    val disk: Int? = null,
    @Json(name = "is_active") val isActive: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class ClientAppListResponse(
    val servers: List<ClientAppServer>
)

@JsonClass(generateAdapter = true)
data class ClientAppDetailResponse(
    val server: ClientAppServer
)

@JsonClass(generateAdapter = true)
data class ClientAppEggsResponse(
    val eggs: List<ClientAppEgg>
)

@JsonClass(generateAdapter = true)
data class ClientAppProductsResponse(
    val products: List<ClientAppProduct>
)

@JsonClass(generateAdapter = true)
data class ClientAppCreateResponse(
    val message: String,
    val server: ClientAppServer? = null
)

// ===================== CLIENT DASHBOARD STATS =====================

@JsonClass(generateAdapter = true)
data class ClientDashboardStats(
    @Json(name = "total_servers") val totalServers: Int = 0,
    @Json(name = "active_servers") val activeServers: Int = 0,
    @Json(name = "suspended_servers") val suspendedServers: Int = 0,
    @Json(name = "total_invoices") val totalInvoices: Int = 0,
    @Json(name = "unpaid_invoices") val unpaidInvoices: Int = 0,
    @Json(name = "open_tickets") val openTickets: Int = 0,
    val balance: Double? = null
)

@JsonClass(generateAdapter = true)
data class ClientDashboardStatsResponse(
    val stats: ClientDashboardStats
)

// ===================== CLIENT BILLING / CHECKOUT =====================

@JsonClass(generateAdapter = true)
data class ClientInvoiceListResponse(
    val invoices: List<ClientInvoice>
)

@JsonClass(generateAdapter = true)
data class ClientInvoiceDetailResponse(
    val invoice: ClientInvoice
)

@JsonClass(generateAdapter = true)
data class ClientCheckoutResponse(
    val message: String,
    val invoice: ClientInvoice? = null,
    @Json(name = "payment_url") val paymentUrl: String? = null,
    @Json(name = "qr_content") val qrContent: String? = null,
    @Json(name = "paid_by_balance") val paidByBalance: Boolean? = false,
    @Json(name = "paid_by_discount") val paidByDiscount: Boolean? = false
)
