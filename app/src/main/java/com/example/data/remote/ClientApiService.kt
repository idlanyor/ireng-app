package com.example.data.remote

import com.example.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ClientApiService {

    // ===================== AUTH / PROFILE =====================

    @POST("login")
    suspend fun login(
        @Body request: Map<String, String>
    ): LoginResponse

    @POST("register")
    suspend fun register(
        @Body request: Map<String, String>
    ): LoginResponse

    @POST("logout")
    suspend fun logout(
        @Body request: Map<String, String> = emptyMap()
    ): SuccessMessageResponse

    @POST("forgot-password")
    suspend fun forgotPassword(
        @Body request: Map<String, String>
    ): SuccessMessageResponse

    @POST("reset-password")
    suspend fun resetPassword(
        @Body request: Map<String, String>
    ): SuccessMessageResponse

    @POST("auth/exchange-token")
    suspend fun exchangeToken(
        @Body request: Map<String, String>
    ): Map<String, Any>

    @GET("profile")
    suspend fun getProfile(): ClientProfile

    @POST("profile/update")
    suspend fun updateProfile(
        @Body request: Map<String, String?>
    ): Map<String, Any>

    @POST("profile/password")
    suspend fun updatePassword(
        @Body request: Map<String, String>
    ): Map<String, Any>

    @POST("profile/google/bind")
    suspend fun bindGoogle(
        @Body request: Map<String, String?> = emptyMap()
    ): Map<String, Any>

    @POST("profile/google/disconnect")
    suspend fun disconnectGoogle(
        @Body request: Map<String, String>
    ): Map<String, Any>

    // ===================== LXC SERVERS =====================

    @GET("lxc/servers")
    suspend fun getLxcServers(): ClientLxcListResponse

    @GET("lxc/servers/{id}")
    suspend fun getLxcServerDetail(
        @Path("id") id: Int
    ): ClientLxcDetailResponse

    @POST("lxc/servers/{id}/power")
    suspend fun lxcPowerAction(
        @Path("id") id: Int,
        @Body request: Map<String, String>
    ): SuccessMessageResponse

    @POST("lxc/servers/{id}/renew")
    suspend fun renewLxcServer(
        @Path("id") id: Int,
        @Body request: Map<String, Int>? = null
    ): Map<String, Any>

    @POST("lxc/servers/{id}/repair-ssh")
    suspend fun repairLxcSsh(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("lxc/servers/{id}/ports")
    suspend fun addLxcPortForward(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientPortForwardAddResponse

    @DELETE("lxc/servers/{id}/ports/{forwardId}")
    suspend fun removeLxcPortForward(
        @Path("id") id: Int,
        @Path("forwardId") forwardId: Int
    ): SuccessMessageResponse

    @POST("lxc/servers/{id}/domains")
    suspend fun addLxcDomain(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientDomainAddResponse

    @DELETE("lxc/servers/{id}/domains/{domainId}")
    suspend fun removeLxcDomain(
        @Path("id") id: Int,
        @Path("domainId") domainId: Int
    ): SuccessMessageResponse

    @POST("lxc/servers/{id}/domains/{domainId}/ssl")
    suspend fun generateLxcDomainSsl(
        @Path("id") id: Int,
        @Path("domainId") domainId: Int
    ): SuccessMessageResponse

    @GET("lxc/servers/{id}/networking/live")
    suspend fun getLxcServerLiveNetworking(
        @Path("id") id: Int
    ): Map<String, Any>

    @POST("lxc/servers/{id}/networking/claim-port-forward")
    suspend fun claimLxcPortForward(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("lxc/servers/{id}/networking/sync-ssh-port")
    suspend fun syncLxcSshPort(
        @Path("id") id: Int
    ): Map<String, Any>

    @POST("lxc/servers/{id}/networking/claim-domain")
    suspend fun claimLxcDomain(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @GET("lxc/nodes")
    suspend fun getLxcNodes(): ClientLxcNodesResponse

    @GET("lxc/templates")
    suspend fun getLxcTemplates(
        @Query("node") node: String
    ): Map<String, Any>

    @POST("lxc/order")
    suspend fun orderLxcServer(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientLxcOrderResponse

    // ===================== KVM SERVERS =====================

    @GET("kvm/servers")
    suspend fun getKvmServers(): ClientKvmListResponse

    @GET("kvm/servers/{id}")
    suspend fun getKvmServerDetail(
        @Path("id") id: Int
    ): Map<String, Any>

    @POST("kvm/servers/{id}/renew")
    suspend fun renewKvmServer(
        @Path("id") id: Int,
        @Body request: Map<String, Int>? = null
    ): Map<String, Any>

    // ===================== PRODUCTS =====================

    @GET("products")
    suspend fun getProducts(): ClientProductListResponse

    @GET("products/{product}")
    suspend fun getProductDetail(
        @Path("product") product: Int
    ): Map<String, Any>

    // ===================== COUPONS =====================

    @POST("coupons/validate")
    suspend fun validateCoupon(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientCouponValidateResponse

    // ===================== TICKETS =====================

    @GET("tickets")
    suspend fun getTickets(): ClientTicketListResponse

    @POST("tickets")
    suspend fun createTicket(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @GET("tickets/{externalId}")
    suspend fun getTicketDetail(
        @Path("externalId") externalId: String
    ): ClientTicketDetailResponse

    @Multipart
    @POST("tickets/{externalId}/replies")
    suspend fun replyToTicket(
        @Path("externalId") externalId: String,
        @Part("message") message: RequestBody,
        @Part attachment: MultipartBody.Part? = null
    ): Map<String, Any>

    @POST("tickets/{externalId}/close")
    suspend fun closeTicket(
        @Path("externalId") externalId: String
    ): Map<String, Any>

    @POST("tickets/{externalId}/reopen")
    suspend fun reopenTicket(
        @Path("externalId") externalId: String
    ): Map<String, Any>

    @GET("tickets/notifications")
    suspend fun getTicketNotifications(): ClientTicketListResponse

    // ===================== API TOKENS =====================

    @GET("tokens")
    suspend fun getTokens(): ClientTokenListResponse

    @POST("tokens")
    suspend fun createToken(
        @Body request: Map<String, String>
    ): Map<String, Any>

    @DELETE("tokens/{id}")
    suspend fun deleteToken(
        @Path("id") id: Int
    ): SuccessMessageResponse

    // ===================== BLOG =====================

    @GET("blog")
    suspend fun listBlogPosts(
        @Query("page") page: Int? = null
    ): BlogListResponse

    @GET("blog/{slug}")
    suspend fun getBlogPost(
        @Path("slug") slug: String
    ): BlogPostDetailResponse

    // ===================== LANDING =====================

    @GET("landing")
    suspend fun getLandingSettings(): LandingResponse

    // ===================== LOOKING GLASS =====================

    @POST("looking-glass")
    suspend fun runLookingGlass(
        @Body request: Map<String, String>
    ): ClientLookingGlassResponse

    // ===================== APP SERVERS (Pterodactyl) =====================

    @GET("apps")
    suspend fun getApps(): ClientAppListResponse

    @POST("apps")
    suspend fun createApp(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientAppCreateResponse

    @GET("apps/{id}")
    suspend fun getAppDetail(
        @Path("id") id: Int
    ): ClientAppDetailResponse

    @DELETE("apps/{id}")
    suspend fun deleteApp(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("apps/{id}/start")
    suspend fun startApp(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("apps/{id}/stop")
    suspend fun stopApp(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("apps/{id}/restart")
    suspend fun restartApp(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("apps/{id}/renew")
    suspend fun renewApp(
        @Path("id") id: Int,
        @Body request: Map<String, Int>? = null
    ): Map<String, Any>

    @POST("apps/{id}/auto-renew")
    suspend fun toggleAppAutoRenew(
        @Path("id") id: Int,
        @Body request: Map<String, Boolean>
    ): SuccessMessageResponse

    @GET("apps/eggs")
    suspend fun getAppEggs(): ClientAppEggsResponse

    @GET("apps/products")
    suspend fun getAppProducts(): ClientAppProductsResponse

    // ===================== BILLING / INVOICES =====================

    @GET("invoices")
    suspend fun getInvoices(): ClientInvoiceListResponse

    @GET("invoices/{externalId}")
    suspend fun getInvoiceDetail(
        @Path("externalId") externalId: String
    ): ClientInvoiceDetailResponse

    @POST("checkout")
    suspend fun checkout(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): ClientCheckoutResponse

    // ===================== DASHBOARD =====================

    @GET("client/dashboard-stats")
    suspend fun getClientDashboardStats(): ClientDashboardStatsResponse

    // ===================== UPLOAD =====================

    @Multipart
    @POST("upload")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Map<String, Any>
}
