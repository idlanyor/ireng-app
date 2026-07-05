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

    private fun api(token: String) = getApiOrThrow(token)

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
}
