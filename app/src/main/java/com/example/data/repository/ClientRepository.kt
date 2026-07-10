package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.*
import com.example.data.remote.ClientApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ClientRepository(
    private val context: Context
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private var cachedApi: ClientApiService? = null
    private var cachedToken: String? = null

    private fun getApiOrThrow(token: String, baseUrl: String = "https://irengcloud.net/api"): ClientApiService {
        if (cachedApi != null && cachedToken == token) {
            return cachedApi!!
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                requestBuilder.addHeader("Authorization", "Bearer $token")
                chain.proceed(requestBuilder.build())
            }
            .build()

        val sanitizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        val api = Retrofit.Builder()
            .baseUrl(sanitizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ClientApiService::class.java)

        cachedApi = api
        cachedToken = token
        return api
    }

    /** Retrofit instance for public endpoints (register/forgot/reset/exchange-token). No bearer token. */
    private fun publicApi(baseUrl: String = "https://irengcloud.net/api"): ClientApiService {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        val sanitizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(sanitizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ClientApiService::class.java)
    }

    private fun api(token: String) = getApiOrThrow(token)

    // ===================== AUTH (public, no token needed) =====================

    suspend fun register(name: String, email: String, password: String, whatsapp: String): LoginResponse = withContext(Dispatchers.IO) {
        publicApi().register(mapOf(
            "name" to name,
            "email" to email,
            "password" to password,
            "whatsapp" to whatsapp
        ))
    }

    suspend fun forgotPassword(email: String): SuccessMessageResponse = withContext(Dispatchers.IO) {
        publicApi().forgotPassword(mapOf("email" to email))
    }

    suspend fun resetPassword(email: String, token: String, password: String, passwordConfirmation: String): SuccessMessageResponse = withContext(Dispatchers.IO) {
        publicApi().resetPassword(mapOf(
            "email" to email,
            "token" to token,
            "password" to password,
            "password_confirmation" to passwordConfirmation
        ))
    }

    suspend fun exchangeToken(code: String): Map<String, Any> = withContext(Dispatchers.IO) {
        publicApi().exchangeToken(mapOf("code" to code))
    }

    // ===================== AUTH (authenticated) =====================

    suspend fun logout(token: String): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).logout()
    }

    suspend fun bindGoogle(token: String, redirectTo: String? = null): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).bindGoogle(mapOf("redirect_to" to redirectTo))
    }

    suspend fun disconnectGoogle(token: String, currentPassword: String): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).disconnectGoogle(mapOf("current_password" to currentPassword))
    }

    // ===================== PROFILE =====================

    suspend fun getProfile(token: String): ClientProfile = withContext(Dispatchers.IO) {
        api(token).getProfile()
    }

    suspend fun updateProfile(token: String, name: String?, email: String?, whatsapp: String?): Map<String, Any> = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, String?>()
        if (name != null) req["name"] = name
        if (email != null) req["email"] = email
        if (whatsapp != null) req["whatsapp"] = whatsapp
        api(token).updateProfile(req)
    }

    // ===================== LXC =====================

    suspend fun getLxcServers(token: String): List<ClientLxcServer> = withContext(Dispatchers.IO) {
        api(token).getLxcServers().servers
    }

    suspend fun getLxcServerDetail(token: String, id: Int): ClientLxcDetailResponse = withContext(Dispatchers.IO) {
        api(token).getLxcServerDetail(id)
    }

    suspend fun triggerLxcPower(token: String, id: Int, action: String): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).lxcPowerAction(id, mapOf("action" to action))
    }

    suspend fun renewLxcServer(token: String, id: Int, months: Int = 1): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).renewLxcServer(id, mapOf("months" to months))
    }

    suspend fun repairLxcSsh(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).repairLxcSsh(id)
    }

    suspend fun addLxcPortForward(token: String, id: Int, internalPort: Int, protocol: String, externalPort: Int? = null): ClientPortForwardAddResponse = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "internal_port" to internalPort,
            "protocol" to protocol
        )
        if (externalPort != null) req["external_port"] = externalPort
        api(token).addLxcPortForward(id, req)
    }

    suspend fun removeLxcPortForward(token: String, id: Int, forwardId: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).removeLxcPortForward(id, forwardId)
    }

    suspend fun addLxcDomain(token: String, id: Int, domain: String, internalPort: Int): ClientDomainAddResponse = withContext(Dispatchers.IO) {
        api(token).addLxcDomain(id, mapOf("domain" to domain, "internal_port" to internalPort))
    }

    suspend fun removeLxcDomain(token: String, id: Int, domainId: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).removeLxcDomain(id, domainId)
    }

    suspend fun getLxcNodes(token: String): List<ClientNode> = withContext(Dispatchers.IO) {
        api(token).getLxcNodes().nodes
    }

    suspend fun orderLxcServer(token: String, productId: Int, couponCode: String? = null, months: Int = 1, node: String? = null, rootPassword: String? = null, paymentMethod: String = "balance"): ClientLxcOrderResponse = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "product_id" to productId,
            "months" to months,
            "payment_method" to paymentMethod
        )
        if (couponCode != null) req["coupon_code"] = couponCode
        if (node != null) req["node"] = node
        if (rootPassword != null) req["root_password"] = rootPassword
        api(token).orderLxcServer(req)
    }

    // ===================== KVM =====================

    suspend fun getKvmServers(token: String): List<ClientKvmServer> = withContext(Dispatchers.IO) {
        api(token).getKvmServers().servers
    }

    suspend fun renewKvmServer(token: String, id: Int, months: Int = 1): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).renewKvmServer(id, mapOf("months" to months))
    }

    // ===================== PRODUCTS =====================

    suspend fun getProducts(token: String): List<ClientProduct> = withContext(Dispatchers.IO) {
        api(token).getProducts().products
    }

    // ===================== COUPONS =====================

    suspend fun validateCoupon(token: String, couponCode: String?, productId: Int, type: String? = null, months: Int? = null): ClientCouponValidateResponse = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "product_id" to productId
        )
        if (couponCode != null) req["coupon_code"] = couponCode
        if (type != null) req["type"] = type
        if (months != null) req["months"] = months
        api(token).validateCoupon(req)
    }

    // ===================== TICKETS =====================

    suspend fun getTickets(token: String): ClientTicketListResponse = withContext(Dispatchers.IO) {
        api(token).getTickets()
    }

    suspend fun getTicketDetail(token: String, externalId: String): ClientTicketDetailResponse = withContext(Dispatchers.IO) {
        api(token).getTicketDetail(externalId)
    }

    suspend fun createTicket(token: String, subject: String, message: String, category: String, priority: String, contextType: String? = null, contextId: Int? = null): Map<String, Any> = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "subject" to subject,
            "message" to message,
            "category" to category,
            "priority" to priority
        )
        if (contextType != null && contextId != null) {
            req["context_type"] = contextType
            req["context_id"] = contextId
        }
        api(token).createTicket(req)
    }

    suspend fun replyToTicket(token: String, externalId: String, message: String): Map<String, Any> = withContext(Dispatchers.IO) {
        val messageBody = message.toRequestBody("text/plain".toMediaType())
        api(token).replyToTicket(externalId, messageBody, null)
    }

    suspend fun closeTicket(token: String, externalId: String): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).closeTicket(externalId)
    }

    suspend fun reopenTicket(token: String, externalId: String): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).reopenTicket(externalId)
    }

    // ===================== API TOKENS =====================

    suspend fun getTokens(token: String): List<ClientApiToken> = withContext(Dispatchers.IO) {
        api(token).getTokens().tokens
    }

    suspend fun createToken(token: String, name: String): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).createToken(mapOf("name" to name))
    }

    suspend fun deleteToken(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).deleteToken(id)
    }

    // ===================== LOOKING GLASS =====================

    suspend fun runLookingGlass(token: String, host: String, command: String): String = withContext(Dispatchers.IO) {
        api(token).runLookingGlass(mapOf("host" to host, "command" to command)).output
    }

    // ===================== APP SERVERS (Pterodactyl) =====================

    suspend fun getApps(token: String): List<ClientAppServer> = withContext(Dispatchers.IO) {
        api(token).getApps().servers
    }

    suspend fun getAppDetail(token: String, id: Int): ClientAppServer = withContext(Dispatchers.IO) {
        api(token).getAppDetail(id).server
    }

    suspend fun createApp(
        token: String,
        name: String,
        productId: Int,
        eggId: Int? = null,
        gitAddress: String? = null,
        branch: String? = null,
        username: String? = null,
        accessToken: String? = null,
        cmdRun: String? = null,
        appPort: Int? = null,
        envVars: String? = null
    ): ClientAppCreateResponse = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "name" to name,
            "product_id" to productId
        )
        if (eggId != null) req["egg_id"] = eggId
        if (gitAddress != null) req["git_address"] = gitAddress
        if (branch != null) req["branch"] = branch
        if (username != null) req["username"] = username
        if (accessToken != null) req["access_token"] = accessToken
        if (cmdRun != null) req["cmd_run"] = cmdRun
        if (appPort != null) req["app_port"] = appPort
        if (envVars != null) req["env_vars"] = envVars
        api(token).createApp(req)
    }

    suspend fun deleteApp(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).deleteApp(id)
    }

    suspend fun startApp(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).startApp(id)
    }

    suspend fun stopApp(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).stopApp(id)
    }

    suspend fun restartApp(token: String, id: Int): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).restartApp(id)
    }

    suspend fun renewApp(token: String, id: Int, months: Int = 1): Map<String, Any> = withContext(Dispatchers.IO) {
        api(token).renewApp(id, mapOf("months" to months))
    }

    suspend fun toggleAppAutoRenew(token: String, id: Int, enabled: Boolean): SuccessMessageResponse = withContext(Dispatchers.IO) {
        api(token).toggleAppAutoRenew(id, mapOf("auto_renew" to enabled))
    }

    suspend fun getAppEggs(token: String): List<ClientAppEgg> = withContext(Dispatchers.IO) {
        api(token).getAppEggs().eggs
    }

    suspend fun getAppProducts(token: String): List<ClientAppProduct> = withContext(Dispatchers.IO) {
        api(token).getAppProducts().products
    }

    // ===================== BILLING / INVOICES =====================

    suspend fun getInvoices(token: String): List<ClientInvoice> = withContext(Dispatchers.IO) {
        api(token).getInvoices().invoices
    }

    suspend fun getInvoiceDetail(token: String, externalId: String): ClientInvoice = withContext(Dispatchers.IO) {
        api(token).getInvoiceDetail(externalId).invoice
    }

    suspend fun checkout(
        token: String,
        productId: Int,
        serverId: Int? = null,
        serverType: String? = null,
        type: String? = null,
        couponCode: String? = null,
        months: Int? = null,
        node: String? = null,
        ostemplate: String? = null,
        rootPassword: String? = null,
        region: String? = null,
        osImage: String? = null,
        paymentMethod: String = "qris"
    ): ClientCheckoutResponse = withContext(Dispatchers.IO) {
        val req = mutableMapOf<String, Any?>(
            "product_id" to productId,
            "payment_method" to paymentMethod
        )
        if (serverId != null) req["server_id"] = serverId
        if (serverType != null) req["server_type"] = serverType
        if (type != null) req["type"] = type
        if (couponCode != null) req["coupon_code"] = couponCode
        if (months != null) req["months"] = months
        if (node != null) req["node"] = node
        if (ostemplate != null) req["ostemplate"] = ostemplate
        if (rootPassword != null) req["root_password"] = rootPassword
        if (region != null) req["region"] = region
        if (osImage != null) req["os_image"] = osImage
        api(token).checkout(req)
    }

    // ===================== DASHBOARD =====================

    suspend fun getDashboardStats(token: String): ClientDashboardStats = withContext(Dispatchers.IO) {
        api(token).getClientDashboardStats().stats
    }

    // ===================== UPLOAD =====================

    suspend fun uploadImage(token: String, bytes: ByteArray, fileName: String = "upload.jpg"): String = withContext(Dispatchers.IO) {
        val mediaType = "image/jpeg".toMediaType()
        val body = bytes.toRequestBody(mediaType)
        val part = MultipartBody.Part.createFormData("image", fileName, body)
        val res = api(token).uploadImage(part)
        (res["url"] as? String) ?: (res["path"] as? String) ?: ""
    }
}
