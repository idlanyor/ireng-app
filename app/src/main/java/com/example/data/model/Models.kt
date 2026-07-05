package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "session_config")
data class SessionConfig(
    @PrimaryKey val id: Int = 1,
    @Json(name = "base_url") val baseUrl: String = "https://irengcloud.net/api",
    @Json(name = "token") val token: String? = null,
    @Json(name = "role") val role: String = "admin",
    @Json(name = "is_demo_mode") val isDemoMode: Boolean = false,
    @Json(name = "admin_name") val adminName: String? = null,
    @Json(name = "admin_email") val adminEmail: String? = null,
    @Json(name = "admin_avatar") val adminAvatar: String? = null,
    @Json(name = "admin_balance") val adminBalance: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String = "client", // admin, user, client
    val whatsapp: String? = null,
    val avatar: String? = null,
    val balance: String? = "0.00",
    @Json(name = "appserver_id") val appserverId: Int? = null,
    @Json(name = "appserver_count") val appserverCount: Int = 0,
    @Json(name = "lxc_count") val lxcCount: Int = 0,
    val joined: String? = null,
    val status: String? = null,
    @Json(name = "ptero_id") val pteroId: Int? = null,
    @Json(name = "ptero_count") val pteroCount: Int? = null
) {
    val displayAppserverId: Int?
        get() = appserverId ?: pteroId

    val displayAppserverCount: Int
        get() = if (appserverCount > 0) appserverCount else (pteroCount ?: 0)
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "client_users")
data class ClientUserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val whatsapp: String?,
    val balance: Double,
    @Json(name = "appserver_count") val appserverCount: Int,
    @Json(name = "lxc_count") val lxcCount: Int,
    val joined: String,
    val status: String
)

@JsonClass(generateAdapter = true)
data class LxcPortForward(
    val id: Int,
    @Json(name = "lxc_server_id") val lxcServerId: Int,
    @Json(name = "external_port") val externalPort: Int,
    @Json(name = "internal_port") val internalPort: Int,
    val protocol: String,
    val status: String
)

@JsonClass(generateAdapter = true)
data class LxcDomain(
    val id: Int,
    @Json(name = "lxc_server_id") val lxcServerId: Int,
    val domain: String,
    @Json(name = "internal_port") val internalPort: Int,
    @Json(name = "ssl_enabled") val sslEnabled: Boolean,
    val status: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "lxc_servers")
data class LxcServer(
    @PrimaryKey val id: Int,
    @Json(name = "user_id") val userId: Int?,
    val user: User?,
    val vmid: Int,
    val node: String?,
    val hostname: String?,
    @Json(name = "ip_address") val ipAddress: String?,
    @Json(name = "internal_ip") val internalIp: String?,
    @Json(name = "ssh_port") val sshPort: String?,
    @Json(name = "cpu_limit") val cpuLimit: Int?,
    @Json(name = "memory_limit") val memoryLimit: Int?, // MB
    @Json(name = "disk_limit") val diskLimit: Int?, // GB
    val status: String?, // running, stopped, suspended, provisioning, error
    @Json(name = "due_date") val dueDate: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?,
    @Json(name = "port_forwards") val portForwards: List<LxcPortForward>? = emptyList(),
    val domains: List<LxcDomain>? = emptyList()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "kvm_servers")
data class KvmServer(
    @PrimaryKey val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "invoice_id") val invoiceId: Int?,
    val ipv4: String,
    val hostname: String,
    val plan: String?,
    val ram: String?,
    val os: String?,
    @Json(name = "cpu_core") val cpuCore: Int,
    @Json(name = "cpu_model") val cpuModel: String?,
    val disk: String?,
    val bandwidth: String?,
    val ipv6: String?,
    val region: String?,
    @Json(name = "local_ip") val localIp: String?,
    val status: String, // active, suspended, pending, cancelled
    @Json(name = "next_payment") val nextPayment: String?,
    @Json(name = "creation_date") val creationDate: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val id: Int,
    val code: String,
    val type: String, // percent, fixed
    val scope: String?, // all, lxc, kvm, appserver
    @Json(name = "discount_duration") val discountDuration: String?,
    @Json(name = "discount_duration_months") val discountDurationMonths: Int?,
    val value: Double,
    val description: String?,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "starts_at") val startsAt: String?,
    @Json(name = "ends_at") val endsAt: String?,
    @Json(name = "created_at") val createdAt: String?,
    @Json(name = "updated_at") val updatedAt: String?
)

@JsonClass(generateAdapter = true)
data class TicketReply(
    val id: Int,
    @Json(name = "ticket_id") val ticketId: Int,
    @Json(name = "user_id") val userId: Int,
    val message: String,
    @Json(name = "attachment_name") val attachmentName: String?,
    @Json(name = "attachment_url") val attachmentUrl: String?,
    @Json(name = "created_at") val createdAt: String,
    val user: User?
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey val id: Int,
    @Json(name = "external_id") val externalId: String,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "context_label") val contextLabel: String?,
    val category: String,
    val priority: String,
    val subject: String,
    val status: String, // open, answered, customer_reply, closed
    @Json(name = "last_reply_at") val lastReplyAt: String?,
    @Json(name = "last_activity_at") val lastActivityAt: String?,
    @Json(name = "last_activity_role") val lastActivityRole: String?,
    @Json(name = "closed_at") val closedAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String?,
    val user: User? = null,
    val replies: List<TicketReply> = emptyList()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "backups")
data class Backup(
    @PrimaryKey val filename: String,
    val size: Long,
    @Json(name = "created_at") val createdAt: String,
    val method: String? = null
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String, // appserver, lxc, lxc_nat, kvm, lxc_addon
    val price: Double,
    val cpu: Int,
    val memory: Int, // MB
    val disk: Int, // GB
    val stock: Int?,
    val portspeed: String?,
    val bandwidth: String?,
    val description: String?,
    @Json(name = "billing_durations") val billingDurations: List<Int>?,
    @Json(name = "is_active") val isActive: Boolean
)

@JsonClass(generateAdapter = true)
data class Invoice(
    val id: Int,
    @Json(name = "external_id") val externalId: String,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "product_id") val productId: Int?,
    val type: String, // new, renewal, topup, addon
    val amount: Double,
    @Json(name = "original_amount") val originalAmount: Double?,
    @Json(name = "discount_amount") val discountAmount: Double?,
    val status: String, // pending, paid, cancelled, expired, refunded
    @Json(name = "payment_link") val paymentLink: String?,
    @Json(name = "qr_content") val qrContent: String?,
    @Json(name = "paid_at") val paidAt: String?,
    @Json(name = "created_at") val createdAt: String,
    val user: User?,
    val product: Product?
)

@JsonClass(generateAdapter = true)
data class DashboardNode(
    val name: String,
    val cpu: String,
    val ram: String,
    val disk: String,
    val status: String, // healthy, offline
    val type: String // Proxmox, AppServerLegacy
)

@JsonClass(generateAdapter = true)
data class DashboardStatsValues(
    @Json(name = "total_users") val totalUsers: Int = 0,
    @Json(name = "total_revenue") val totalRevenue: Double = 0.0,
    @Json(name = "active_lxc") val activeLxc: Int = 0,
    @Json(name = "active_kvm") val activeKvm: Int = 0,
    @Json(name = "active_appserver") val activeAppserver: Int? = null,
    @Json(name = "active_ptero") val activePtero: Int? = null
)

@JsonClass(generateAdapter = true)
data class ChartData(
    val labels: List<String> = emptyList(),
    val data: List<Double> = emptyList()
)

@JsonClass(generateAdapter = true)
data class InvoiceStatusChartData(
    val labels: List<String> = emptyList(),
    val data: List<Int> = emptyList(),
    val percentages: List<Double> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DashboardCharts(
    @Json(name = "revenue_by_service") val revenueByService: ChartData?,
    @Json(name = "invoice_status") val invoiceStatus: InvoiceStatusChartData?,
    @Json(name = "user_growth") val userGrowth: ChartData?,
    @Json(name = "server_distribution") val serverDistribution: ChartData?
)

@JsonClass(generateAdapter = true)
data class DashboardStatsResponse(
    val stats: DashboardStatsValues,
    val nodes: List<DashboardNode> = emptyList(),
    @Json(name = "recent_invoices") val recentInvoices: List<Invoice> = emptyList(),
    @Json(name = "recent_kvm") val recentKvm: List<KvmServer> = emptyList(),
    val charts: DashboardCharts?
)

// Network wrappers & responses
@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String = "Bearer",
    val user: User
)

@JsonClass(generateAdapter = true)
data class LxcListResponse(
    val servers: List<LxcServer>
)

@JsonClass(generateAdapter = true)
data class KvmListResponse(
    val servers: List<KvmServer>,
    val invoices: List<Invoice> = emptyList(),
    val products: List<Product> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LxcUserServersResponse(
    val servers: List<UserServerShort>
)

@JsonClass(generateAdapter = true)
data class UserServerShort(
    val id: Int,
    val hostname: String,
    val status: String,
    @Json(name = "due_date") val dueDate: String?,
    val type: String // lxc, kvm, appserver
)

@JsonClass(generateAdapter = true)
data class SuccessMessageResponse(
    val message: String
)

@JsonClass(generateAdapter = true)
data class LxcCreateResponse(
    val message: String,
    val server: LxcServer,
    val credentials: LxcCredentials?
)

@JsonClass(generateAdapter = true)
data class LxcCredentials(
    @Json(name = "ssh_command") val sshCommand: String?,
    @Json(name = "root_password") val rootPassword: String?,
    @Json(name = "internal_ip") val internalIp: String?
)

@JsonClass(generateAdapter = true)
data class CouponListResponse(
    val coupons: List<Coupon>
)

@JsonClass(generateAdapter = true)
data class UserListResponse(
    val users: List<User>,
    val pagination: PaginationMeta?
)

@JsonClass(generateAdapter = true)
data class PaginationMeta(
    @Json(name = "current_page") val currentPage: Int,
    @Json(name = "last_page") val lastPage: Int,
    @Json(name = "per_page") val perPage: Int,
    val total: Int
)

@JsonClass(generateAdapter = true)
data class BackupListResponse(
    val backups: List<Backup>
)

@JsonClass(generateAdapter = true)
data class TicketListResponse(
    val tickets: List<Ticket>,
    @Json(name = "unread_count") val unreadCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class TicketDetailResponse(
    val ticket: Ticket
)

@JsonClass(generateAdapter = true)
data class ProductListResponse(
    val products: List<Product>
)

@JsonClass(generateAdapter = true)
data class ProductDetailResponse(
    val product: Product
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "blog_posts")
data class BlogPost(
    @PrimaryKey val id: Int,
    @Json(name = "user_id") val userId: Int,
    val title: String,
    val slug: String,
    val excerpt: String?,
    val content: String,
    @Json(name = "featured_image") val featuredImage: String?,
    @Json(name = "is_published") val isPublished: Boolean,
    @Json(name = "published_at") val publishedAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    val author: User?
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "site_settings")
data class SiteSetting(
    @PrimaryKey val key: String,
    val value: String?
)

@JsonClass(generateAdapter = true)
data class BalanceTransaction(
    val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "actor_id") val actorId: Int?,
    val direction: String, // credit, debit
    val amount: Double,
    @Json(name = "balance_before") val balanceBefore: Double,
    @Json(name = "balance_after") val balanceAfter: Double,
    val reason: String?,
    @Json(name = "source_type") val sourceType: String?,
    @Json(name = "source_id") val sourceId: Int?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@JsonClass(generateAdapter = true)
data class BlogListResponse(
    val data: List<BlogPost>,
    val meta: PaginationMeta?
)

@JsonClass(generateAdapter = true)
data class AdminBlogListResponse(
    val posts: List<BlogPost>
)

@JsonClass(generateAdapter = true)
data class LandingStats(
    val customers: Int,
    val servers: Int,
    val rating: Float,
    val reviews: Int
)

@JsonClass(generateAdapter = true)
data class LandingResponse(
    val settings: Map<String, String?>,
    val products: List<Product>,
    val stats: LandingStats?
)

@JsonClass(generateAdapter = true)
data class CouponValidationResponse(
    val message: String,
    val coupon: Coupon?,
    @Json(name = "original_amount") val originalAmount: Double,
    @Json(name = "discount_amount") val discountAmount: Double,
    @Json(name = "final_amount") val finalAmount: Double,
    @Json(name = "discount_months") val discountMonths: Int
)

@JsonClass(generateAdapter = true)
data class LxcAttachResponse(
    val message: String,
    val server: LxcServer,
    val credentials: LxcCredentials?
)

@JsonClass(generateAdapter = true)
data class BlogPostDetailResponse(
    val post: BlogPost
)


