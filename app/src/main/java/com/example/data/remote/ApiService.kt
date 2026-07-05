package com.example.data.remote

import com.example.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(
        @Body request: Map<String, String>
    ): LoginResponse

    @POST("login/google")
    suspend fun loginWithGoogle(
        @Body request: Map<String, String>
    ): LoginResponse

    @POST("auth/exchange-token")
    suspend fun exchangeToken(
        @Body request: Map<String, String>
    ): LoginResponse

    @GET("admin/stats")
    suspend fun getStats(): DashboardStatsResponse

    // LXC Endpoints
    @GET("admin/lxc")
    suspend fun getLxcServers(): LxcListResponse

    @POST("admin/lxc")
    suspend fun createLxcServer(
        @Body request: Map<String, Any>
    ): LxcCreateResponse

    @GET("admin/lxc/{id}")
    suspend fun getLxcServerDetails(
        @Path("id") id: Int
    ): Map<String, Any> // Details contain "server" and "real_status"

    @DELETE("admin/lxc/{id}")
    suspend fun deleteLxcServer(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("admin/lxc/sync")
    suspend fun syncLxcFromProxmox(): Map<String, Any>

    @POST("admin/lxc/{id}/power")
    suspend fun lxcPowerAction(
        @Path("id") id: Int,
        @Body request: Map<String, String> // "action": "start" or "stop"
    ): SuccessMessageResponse

    @POST("admin/lxc/{id}/repair-ssh")
    suspend fun repairLxcSsh(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("admin/lxc/{id}/generate-invoice")
    suspend fun generateLxcInvoice(
        @Path("id") id: Int,
        @Body request: Map<String, Int?>? = null // "product_id" (optional)
    ): Map<String, Any>

    @POST("admin/lxc/{id}/migrate")
    suspend fun migrateLxc(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("admin/lxc/{id}/due-date")
    suspend fun setLxcDueDate(
        @Path("id") id: Int,
        @Body request: Map<String, String>
    ): Map<String, Any>

    @GET("admin/lxc/networking/node-health")
    suspend fun getLxcNodeHealth(): Map<String, Any>

    @GET("admin/lxc/networking")
    suspend fun getLxcNetworking(): Map<String, Any>

    @POST("admin/lxc/networking/sync-ssh-ports")
    suspend fun syncLxcSshPorts(): Map<String, Any>

    @POST("admin/lxc/networking/action")
    suspend fun executeLiveNatAction(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("admin/lxc/networking/reconcile/port-forward")
    suspend fun reconcilePortForward(
        @Body request: Map<String, Int>
    ): Map<String, Any>

    @POST("admin/lxc/networking/remove-unauthorized/port-forward")
    suspend fun removeUnauthorizedPortForward(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("admin/lxc/networking/reconcile/domain")
    suspend fun reconcileDomain(
        @Body request: Map<String, Int>
    ): Map<String, Any>

    @POST("admin/lxc/networking/remove-unauthorized/domain")
    suspend fun removeUnauthorizedDomain(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("admin/lxc/networking/assign-port-forward")
    suspend fun assignPortForward(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("admin/lxc/networking/assign-domain")
    suspend fun assignDomain(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    // KVM Endpoints
    @GET("admin/kvm")
    suspend fun getKvmServers(): KvmListResponse

    @POST("admin/kvm")
    suspend fun createKvmServer(
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @PUT("admin/kvm/{id}")
    suspend fun updateKvmServer(
        @Path("id") id: Int,
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @DELETE("admin/kvm/{id}")
    suspend fun deleteKvmServer(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("admin/kvm/{id}/generate-invoice")
    suspend fun generateKvmInvoice(
        @Path("id") id: Int
    ): Map<String, Any>

    @POST("admin/kvm/{id}/renew")
    suspend fun renewKvmFromBalance(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("admin/kvm/{id}/renew-from-balance")
    suspend fun renewKvmFromBalanceAlternative(
        @Path("id") id: Int
    ): SuccessMessageResponse

    // Coupons Endpoints
    @GET("admin/coupons")
    suspend fun getCoupons(): CouponListResponse

    @POST("admin/coupons")
    suspend fun createCoupon(
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @PUT("admin/coupons/{id}")
    suspend fun updateCoupon(
        @Path("id") id: Int,
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @DELETE("admin/coupons/{id}")
    suspend fun deleteCoupon(
        @Path("id") id: Int
    ): SuccessMessageResponse

    // Users Endpoints
    @GET("admin/users")
    suspend fun getUsers(
        @Query("q") query: String? = null,
        @Query("role") role: String? = null,
        @Query("page") page: Int? = null
    ): UserListResponse

    @POST("admin/users")
    suspend fun createUser(
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @PUT("admin/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: Map<String, Any>
    ): Map<String, Any>

    @DELETE("admin/users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("admin/users/{id}/balance")
    suspend fun adjustUserBalance(
        @Path("id") id: Int,
        @Body request: Map<String, Any> // "direction": "credit"|"debit", "amount": float, "reason": string
    ): Map<String, Any>

    // Tickets Endpoints
    @GET("admin/tickets")
    suspend fun getAdminTickets(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): TicketListResponse

    @GET("tickets")
    suspend fun getUserTickets(): TicketListResponse

    @GET("admin/tickets/{externalId}")
    suspend fun getTicketDetails(
        @Path("externalId") externalId: String
    ): TicketDetailResponse

    @Multipart
    @POST("admin/tickets/{externalId}/replies")
    suspend fun replyToTicket(
        @Path("externalId") externalId: String,
        @Part("message") message: RequestBody,
        @Part attachment: MultipartBody.Part? = null
    ): Map<String, Any>

    @PUT("admin/tickets/{externalId}/status")
    suspend fun updateTicketStatus(
        @Path("externalId") externalId: String,
        @Body request: Map<String, String> // "status": "open"|"closed"|...
    ): Map<String, Any>

    // Backups Endpoints
    @GET("admin/backups")
    suspend fun getBackups(): BackupListResponse

    @POST("admin/backups")
    suspend fun createBackup(): Map<String, Any>

    @DELETE("admin/backups/{filename}")
    suspend fun deleteBackup(
        @Path("filename") filename: String
    ): SuccessMessageResponse

    @POST("admin/backups/{filename}/restore")
    suspend fun restoreBackup(
        @Path("filename") filename: String
    ): Map<String, Any>

    // Products Endpoints
    @GET("products")
    suspend fun getProducts(): ProductListResponse

    @POST("products")
    suspend fun createProduct(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @GET("products/{product}")
    suspend fun showProduct(
        @Path("product") product: Int
    ): ProductDetailResponse

    @PUT("products/{product}")
    suspend fun updateProduct(
        @Path("product") product: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @DELETE("products/{product}")
    suspend fun deleteProduct(
        @Path("product") product: Int
    ): SuccessMessageResponse

    // New API Alignment Endpoints
    @Streaming
    @GET("admin/backups/{filename}/download")
    suspend fun downloadBackup(
        @Path("filename") filename: String
    ): okhttp3.ResponseBody

    @GET("admin/blog")
    suspend fun getAdminBlogPosts(): AdminBlogListResponse

    @POST("admin/blog")
    suspend fun createBlogPost(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @PUT("admin/blog/{id}")
    suspend fun updateBlogPost(
        @Path("id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @DELETE("admin/blog/{id}")
    suspend fun deleteBlogPost(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @GET("blog")
    suspend fun listBlogPosts(
        @Query("page") page: Int? = null
    ): BlogListResponse

    @GET("blog/{slug}")
    suspend fun getBlogPost(
        @Path("slug") slug: String
    ): BlogPostDetailResponse

    @GET("landing")
    suspend fun getLandingSettings(): LandingResponse

    @POST("landing/update")
    suspend fun updateLandingSettings(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @POST("landing/test-webhook")
    suspend fun testLandingWebhook(): SuccessMessageResponse

    @POST("admin/lxc/attach-existing")
    suspend fun attachExistingLxc(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): LxcAttachResponse

    @GET("admin/lxc/user/{userId}")
    suspend fun adminLxcUserServers(
        @Path("userId") userId: Int
    ): LxcListResponse

    @POST("admin/lxc/{id}/notify-migrated")
    suspend fun notifyLxcMigrated(
        @Path("id") id: Int
    ): SuccessMessageResponse

    @POST("coupons/validate")
    suspend fun validateCoupon(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): CouponValidationResponse

    @GET("admin/tickets/notifications")
    suspend fun getAdminTicketNotifications(): Map<String, Any>

    @POST("admin/tickets/{externalId}/read")
    suspend fun markAdminTicketRead(
        @Path("externalId") externalId: String
    ): SuccessMessageResponse

    @GET("tickets/notifications")
    suspend fun getUserTicketNotifications(): Map<String, Any>

    @POST("tickets/{externalId}/read")
    suspend fun markUserTicketRead(
        @Path("externalId") externalId: String
    ): SuccessMessageResponse

    @POST("tickets/{externalId}/close")
    suspend fun closeTicket(
        @Path("externalId") externalId: String
    ): SuccessMessageResponse

    @POST("tickets/{externalId}/reopen")
    suspend fun reopenTicket(
        @Path("externalId") externalId: String
    ): SuccessMessageResponse

    @POST("tickets")
    suspend fun createTicket(
        @Body request: Map<String, @JvmSuppressWildcards Any?>
    ): Map<String, Any>

    @GET("tickets/{externalId}")
    suspend fun getUserTicketDetails(
        @Path("externalId") externalId: String
    ): TicketDetailResponse

    @Multipart
    @POST("tickets/{externalId}/replies")
    suspend fun replyToUserTicket(
        @Path("externalId") externalId: String,
        @Part("message") message: RequestBody,
        @Part attachment: MultipartBody.Part? = null
    ): Map<String, Any>

    @GET("admin/users/export/excel")
    suspend fun exportUsersExcel(): okhttp3.ResponseBody

    @Multipart
    @POST("admin/users/import/excel")
    suspend fun importUsersExcel(
        @Part file: MultipartBody.Part
    ): Map<String, Any>

    @GET("admin/kvm/{id}")
    suspend fun getKvmServerDetails(
        @Path("id") id: Int
    ): Map<String, Any>
}

