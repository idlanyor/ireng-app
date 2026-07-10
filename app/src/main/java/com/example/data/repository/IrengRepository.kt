package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.ApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.UUID
import okhttp3.MultipartBody


class IrengRepository(
    private val context: Context,
    private val database: AppDatabase
) {
    private val sessionDao = database.sessionConfigDao()
    private val lxcDao = database.lxcServerDao()
    private val kvmDao = database.kvmServerDao()
    private val userDao = database.clientUserDao()
    private val couponDao = database.couponDao()
    private val ticketDao = database.ticketDao()
    private val backupDao = database.backupDao()
    private val productDao = database.productDao()
    private val blogPostDao = database.blogPostDao()
    private val siteSettingDao = database.siteSettingDao()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Observe active session
    val sessionFlow: Flow<SessionConfig?> = sessionDao.getSessionFlow()

    suspend fun getSessionDirect(): SessionConfig? = sessionDao.getSession()

    // Reactive lists from DB cache
    val cachedLxcServers: Flow<List<LxcServer>> = lxcDao.getAllServersFlow()
    val cachedKvmServers: Flow<List<KvmServer>> = kvmDao.getAllServersFlow()
    val cachedUsers: Flow<List<ClientUserEntity>> = userDao.getAllUsersFlow()
    val cachedCoupons: Flow<List<Coupon>> = couponDao.getAllCouponsFlow()
    val cachedTickets: Flow<List<Ticket>> = ticketDao.getAllTicketsFlow()
    val cachedBackups: Flow<List<Backup>> = backupDao.getAllBackupsFlow()
    val cachedProducts: Flow<List<Product>> = productDao.getAllProductsFlow()
    val cachedBlogPosts: Flow<List<BlogPost>> = blogPostDao.getAllPostsFlow()
    val cachedSiteSettings: Flow<List<SiteSetting>> = siteSettingDao.getAllSettingsFlow()

    // Cached API service to avoid recreating OkHttpClient/Retrofit on every call
    private var cachedApi: ApiService? = null
    private var cachedApiKey: String? = null // "baseUrl|token" key for cache invalidation

    // Helper to get raw api service based on current configuration, or throws exception if not authenticated
    private suspend fun getApiOrThrow(): ApiService {
        val session = sessionDao.getSession() ?: throw IllegalStateException("No active session config found. Please login.")
        val token = session.token ?: throw IllegalStateException("No active token found. Please login.")

        val cacheKey = "${session.baseUrl}|$token"
        cachedApi?.let { api ->
            if (cachedApiKey == cacheKey) return api
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                requestBuilder.addHeader("Authorization", "Bearer $token")
                chain.proceed(requestBuilder.build())
            }
            .build()

        val sanitizedUrl = if (session.baseUrl.endsWith("/")) session.baseUrl else "${session.baseUrl}/"

        val api = Retrofit.Builder()
            .baseUrl(sanitizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ApiService::class.java)

        cachedApi = api
        cachedApiKey = cacheKey
        return api
    }

    // --- SESSION METHODS ---

    suspend fun initializeSessionIfEmpty() {
        val current = sessionDao.getSession()
        if (current == null) {
            sessionDao.saveSession(
                SessionConfig(
                    id = 1,
                    baseUrl = "https://irengcloud.net/api",
                    token = null,
                    isDemoMode = false,
                    adminName = "Live Admin",
                    adminEmail = "admin@irengcloud.net",
                    adminAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?q=80&w=256",
                    adminBalance = 0.0
                )
            )
        }
    }

    suspend fun updateSession(baseUrl: String, token: String?, isDemoMode: Boolean) {
        val current = sessionDao.getSession() ?: SessionConfig(id = 1)
        val updated = current.copy(
            baseUrl = baseUrl,
            token = token,
            isDemoMode = isDemoMode,
            adminName = current.adminName ?: "Live Admin",
            adminEmail = current.adminEmail ?: "admin@irengcloud.net",
            role = current.role
        )
        sessionDao.saveSession(updated)
        clearCache()
    }

    suspend fun logout() {
        val current = sessionDao.getSession()
        if (current != null) {
            sessionDao.saveSession(
                current.copy(
                    token = null,
                    isDemoMode = false,
                    adminName = "Live Admin",
                    adminEmail = "admin@irengcloud.net",
                    role = current.role
                )
            )
        }
        clearCache()
    }

    private suspend fun clearCache() {
        lxcDao.clearAll()
        kvmDao.clearAll()
        userDao.clearAll()
        couponDao.clearAll()
        ticketDao.clearAll()
        backupDao.clearAll()
        productDao.clearAll()
        blogPostDao.clearAll()
        siteSettingDao.clearAll()
    }

    // --- DASHBOARD METHODS ---

    suspend fun fetchDashboardStats(): DashboardStatsResponse = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.getStats()
        // Sync KVM cache from dashboard data (no user cache here — syncUsers() handles all users with full pagination)
        res.recentKvm.let { kvmDao.insertServers(it) }
        res
    }

    // --- LXC METHODS ---

    suspend fun syncLxcServers() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getLxcServers()
            lxcDao.clearAll()
            lxcDao.insertServers(res.servers)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync LXC from live api", e)
            throw e
        }
    }

    suspend fun createLxcServer(hostname: String, node: String, userId: Int, ram: Int, cpu: Int, disk: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any>(
            "hostname" to hostname,
            "node" to node,
            "user_id" to userId,
            "memory_limit" to ram,
            "cpu_limit" to cpu,
            "disk_limit" to disk
        )
        val res = api.createLxcServer(req)
        lxcDao.insertServers(listOf(res.server))
        res
    }

    suspend fun triggerLxcPower(id: Int, action: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.lxcPowerAction(id, mapOf("action" to action))
        // Resync the server list to get the updated status
        try {
            syncLxcServers()
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to resync after power action", e)
        }
        res
    }

    suspend fun repairLxcSsh(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.repairLxcSsh(id)
    }

    suspend fun generateLxcInvoice(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.generateLxcInvoice(id, null)
    }

    suspend fun deleteLxcServer(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteLxcServer(id)
        lxcDao.deleteById(id)
        res
    }

    suspend fun syncLxcFromProxmox() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.syncLxcFromProxmox()
    }

    suspend fun migrateLxc(id: Int, targetNode: String, online: Boolean, targetStorage: String?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.migrateLxc(id, mapOf("target_node" to targetNode, "online" to online, "target_storage" to targetStorage))
    }

    suspend fun setLxcDueDate(id: Int, dueDate: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.setLxcDueDate(id, mapOf("due_date" to dueDate))
    }

    suspend fun getLxcNodeHealth() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.getLxcNodeHealth()
    }

    suspend fun getLxcNetworking() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.getLxcNetworking()
    }

    suspend fun syncLxcSshPorts() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.syncLxcSshPorts()
    }

    suspend fun executeLiveNatAction(node: String, actionType: String, actionArgs: Map<String, Any?>) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.executeLiveNatAction(mapOf("node" to node, "action" to actionType, "args" to actionArgs))
    }

    suspend fun reconcilePortForward(dbId: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.reconcilePortForward(mapOf("db_id" to dbId))
    }

    suspend fun removeUnauthorizedPortForward(node: String, protocol: String, externalPort: Int, internalIp: String, internalPort: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.removeUnauthorizedPortForward(mapOf(
            "node" to node,
            "protocol" to protocol,
            "external_port" to externalPort,
            "internal_ip" to internalIp,
            "internal_port" to internalPort
        ))
    }

    suspend fun reconcileDomain(dbId: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.reconcileDomain(mapOf("db_id" to dbId))
    }

    suspend fun removeUnauthorizedDomain(node: String, domain: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.removeUnauthorizedDomain(mapOf("node" to node, "domain" to domain))
    }

    suspend fun assignPortForward(node: String, protocol: String, externalPort: Int, internalIp: String, internalPort: Int, userId: Int, description: String?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.assignPortForward(mapOf(
            "node" to node,
            "protocol" to protocol,
            "external_port" to externalPort,
            "internal_ip" to internalIp,
            "internal_port" to internalPort,
            "user_id" to userId,
            "description" to description
        ))
    }

    suspend fun assignDomain(node: String, domain: String, internalIp: String, internalPort: Int, userId: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.assignDomain(mapOf(
            "node" to node,
            "domain" to domain,
            "internal_ip" to internalIp,
            "internal_port" to internalPort,
            "user_id" to userId
        ))
    }

    // --- KVM METHODS ---

    suspend fun syncKvmServers() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getKvmServers()
            kvmDao.clearAll()
            kvmDao.insertServers(res.servers)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync KVM from live api", e)
            throw e
        }
    }

    suspend fun createKvmServer(hostname: String, plan: String, ram: String, cpu: Int, disk: String, ip: String, userId: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val today = java.time.LocalDate.now()
        val nextMonth = today.plusMonths(1)
        val req = mapOf<String, Any>(
            "user_id" to userId,
            "ipv4" to ip,
            "hostname" to hostname,
            "plan" to plan,
            "password" to "secureKvm${UUID.randomUUID().toString().take(8)}!",
            "next_payment" to nextMonth.toString(),
            "local_ip" to "192.168.1.15",
            "region" to "Singapore",
            "ram" to ram,
            "os" to "Ubuntu 22.04",
            "cpu_core" to cpu,
            "cpu_model" to "Intel Xeon",
            "disk" to disk,
            "bandwidth" to "5 TB",
            "creation_date" to today.toString(),
            "status" to "active"
        )
        val res = api.createKvmServer(req)
        syncKvmServers()
        res
    }

    suspend fun deleteKvmServer(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteKvmServer(id)
        kvmDao.deleteById(id)
        res
    }

    suspend fun generateKvmInvoice(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.generateKvmInvoice(id)
    }

    suspend fun renewKvmFromBalance(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = try {
            api.renewKvmFromBalance(id)
        } catch (e: Exception) {
            api.renewKvmFromBalanceAlternative(id)
        }
        syncKvmServers()
        res
    }

    suspend fun updateKvmServer(id: Int, request: Map<String, Any>) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.updateKvmServer(id, request)
        syncKvmServers()
        res
    }

    // --- USERS METHODS ---

    suspend fun syncUsers() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            // Fetch page 1 first to get pagination info
            val firstPage = api.getUsers(page = 1)
            val lastPage = firstPage.pagination?.lastPage ?: 1

            userDao.clearAll()

            // Collect all users across all pages
            val allEntities = mutableListOf<ClientUserEntity>()
            allEntities += firstPage.users.map { u ->
                ClientUserEntity(u.id, u.name, u.email, u.role ?: "client", u.whatsapp, u.balance?.toDoubleOrNull() ?: 0.0, u.displayAppserverCount, u.lxcCount, u.joined ?: "2026-01-01", u.status ?: "active")
            }

            // Fetch remaining pages if any
            for (page in 2..lastPage) {
                val res = api.getUsers(page = page)
                allEntities += res.users.map { u ->
                    ClientUserEntity(u.id, u.name, u.email, u.role ?: "client", u.whatsapp, u.balance?.toDoubleOrNull() ?: 0.0, u.displayAppserverCount, u.lxcCount, u.joined ?: "2026-01-01", u.status ?: "active")
                }
            }

            userDao.insertUsers(allEntities)
            Log.d("IrengRepository", "Synced ${allEntities.size} users across $lastPage page(s)")
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to fetch users", e)
            throw e
        }
    }

    suspend fun createUser(name: String, email: String, role: String, whatsapp: String?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any>(
            "name" to name,
            "email" to email,
            "password" to "clientpassword123!",
            "role" to role,
            "whatsapp" to (whatsapp ?: "")
        )
        val res = api.createUser(req)
        syncUsers()
        res
    }

    suspend fun updateUser(id: Int, name: String, email: String, role: String, whatsapp: String?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any>(
            "name" to name,
            "email" to email,
            "role" to role,
            "whatsapp" to (whatsapp ?: "")
        )
        val res = api.updateUser(id, req)
        syncUsers()
        res
    }

    suspend fun deleteUser(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteUser(id)
        userDao.deleteById(id)
        res
    }

    suspend fun adjustUserBalance(id: Int, direction: String, amount: Double, reason: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any>(
            "direction" to direction,
            "amount" to amount,
            "reason" to reason
        )
        val res = api.adjustUserBalance(id, req)
        syncUsers()
        res
    }

    // --- COUPON METHODS ---

    suspend fun syncCoupons() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getCoupons()
            couponDao.clearAll()
            couponDao.insertCoupons(res.coupons)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync coupons", e)
            throw e
        }
    }

    suspend fun createCoupon(code: String, type: String, scope: String, value: Double, desc: String?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any>(
            "code" to code,
            "type" to type,
            "scope" to scope,
            "discount_duration" to "first_month",
            "value" to value,
            "description" to (desc ?: ""),
            "is_active" to true
        )
        val res = api.createCoupon(req)
        syncCoupons()
        res
    }

    suspend fun deleteCoupon(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteCoupon(id)
        couponDao.deleteById(id)
        res
    }

    // --- PRODUCTS METHODS ---

    suspend fun syncProducts() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getProducts()
            productDao.clearAll()
            productDao.insertProducts(res.products)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync products", e)
            throw e
        }
    }

    suspend fun createProduct(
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
    ) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "name" to name,
            "category" to category,
            "price" to price,
            "cpu" to cpu,
            "memory" to memory,
            "disk" to disk,
            "stock" to (stock ?: 100),
            "portspeed" to (portspeed ?: "1 Gbps"),
            "bandwidth" to (bandwidth ?: "Unlimited"),
            "description" to (description ?: ""),
            "billing_durations" to (billingDurations ?: listOf(1, 3, 6, 12)),
            "is_active" to isActive
        )
        val res = api.createProduct(req)
        syncProducts()
        res
    }

    suspend fun updateProduct(
        id: Int,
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
    ) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "name" to name,
            "category" to category,
            "price" to price,
            "cpu" to cpu,
            "memory" to memory,
            "disk" to disk,
            "stock" to (stock ?: 100),
            "portspeed" to (portspeed ?: "1 Gbps"),
            "bandwidth" to (bandwidth ?: "Unlimited"),
            "description" to (description ?: ""),
            "billing_durations" to (billingDurations ?: listOf(1, 3, 6, 12)),
            "is_active" to isActive
        )
        val res = api.updateProduct(id, req)
        syncProducts()
        res
    }

    suspend fun deleteProduct(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteProduct(id)
        productDao.deleteById(id)
        res
    }

    // --- TICKETS METHODS ---

    suspend fun syncTickets() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getAdminTickets()
            ticketDao.clearAll()
            ticketDao.insertTickets(res.tickets)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync tickets", e)
            throw e
        }
    }

    suspend fun replyToTicket(externalId: String, message: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val messageBody = message.toRequestBody("text/plain".toMediaType())
        val res = api.replyToTicket(externalId, messageBody, null)
        syncTickets()
        res
    }

    suspend fun updateTicketStatus(externalId: String, status: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.updateTicketStatus(externalId, mapOf("status" to status))
        syncTickets()
        res
    }

    // --- BACKUPS METHODS ---

    suspend fun syncBackups() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getBackups()
            backupDao.clearAll()
            backupDao.insertBackups(res.backups)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync backups", e)
            throw e
        }
    }

    suspend fun createBackup() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.createBackup()
        syncBackups()
        res
    }

    suspend fun deleteBackup(filename: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteBackup(filename)
        backupDao.deleteByFilename(filename)
        res
    }

    suspend fun restoreBackup(filename: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.restoreBackup(filename)
    }

    // --- LOGIN ---

    suspend fun performLogin(url: String, emailOrToken: String, passwordOrToken: String): Boolean = withContext(Dispatchers.IO) {
        val cleanUrl = if (url.endsWith("/")) url else "$url/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Try standard email/password login first
        try {
            val client = OkHttpClient.Builder().addInterceptor(logging).build()
            val tempApi = Retrofit.Builder()
                .baseUrl(cleanUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(ApiService::class.java)

            val res = tempApi.login(mapOf("email" to emailOrToken, "password" to passwordOrToken))

            // Save session config
            sessionDao.saveSession(
                SessionConfig(
                    id = 1,
                    baseUrl = url,
                    token = res.accessToken,
                    role = res.user.role,
                    isDemoMode = false,
                    adminName = res.user.name,
                    adminEmail = res.user.email,
                    adminAvatar = res.user.avatar ?: "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?q=80&w=256",
                    adminBalance = res.user.balance?.toDoubleOrNull() ?: 0.0
                )
            )

            return@withContext true
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed email/password login, trying direct token authorization...", e)
        }

        // Direct token entry fallback: Try using passwordOrToken or emailOrToken as direct bearer token
        val possibleTokens = listOf(passwordOrToken, emailOrToken).filter { it.isNotBlank() }
        for (token in possibleTokens) {
            try {
                val client = OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor { chain ->
                        val req = chain.request().newBuilder()
                            .addHeader("Authorization", "Bearer $token")
                            .build()
                        chain.proceed(req)
                    }
                    .build()

                val tempApi = Retrofit.Builder()
                    .baseUrl(cleanUrl)
                    .client(client)
                    .addConverterFactory(MoshiConverterFactory.create(moshi))
                    .build()
                    .create(ApiService::class.java)

                // Verify token validity by calling getStats()
                val stats = tempApi.getStats()

                // Save session configuration on success
                sessionDao.saveSession(
                    SessionConfig(
                        id = 1,
                        baseUrl = url,
                        token = token,
                        isDemoMode = false,
                        adminName = "Authorized Token User",
                        adminEmail = "token-admin@irengcloud.net",
                        adminAvatar = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?q=80&w=256",
                        adminBalance = stats.stats.totalRevenue
                    )
                )

                return@withContext true
            } catch (tokException: Exception) {
                Log.e("IrengRepository", "Direct token validation failed for token: $token", tokException)
            }
        }

        false
    }

    suspend fun performGoogleLogin(url: String, email: String, idToken: String): Boolean = withContext(Dispatchers.IO) {
        val cleanUrl = if (url.endsWith("/")) url else "$url/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        try {
            val client = OkHttpClient.Builder().addInterceptor(logging).build()
            val tempApi = Retrofit.Builder()
                .baseUrl(cleanUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(ApiService::class.java)

            val res = tempApi.loginWithGoogle(mapOf("id_token" to idToken, "email" to email))

            sessionDao.saveSession(
                SessionConfig(
                    id = 1,
                    baseUrl = url,
                    token = res.accessToken,
                    role = res.user.role,
                    isDemoMode = false,
                    adminName = res.user.name,
                    adminEmail = res.user.email,
                    adminAvatar = res.user.avatar ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?q=80&w=256",
                    adminBalance = res.user.balance?.toDoubleOrNull() ?: 0.0
                )
            )

            return@withContext true
        } catch (e: Exception) {
            Log.e("IrengRepository", "Google backend auth failed", e)
            return@withContext false
        }
    }

    /** Save a session from a register / exchange-token response (shares shape with login). */
    suspend fun saveSessionFromTokenResponse(url: String, res: LoginResponse) = withContext(Dispatchers.IO) {
        sessionDao.saveSession(
            SessionConfig(
                id = 1,
                baseUrl = url,
                token = res.accessToken,
                role = res.user.role,
                isDemoMode = false,
                adminName = res.user.name,
                adminEmail = res.user.email,
                adminAvatar = res.user.avatar ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?q=80&w=256",
                adminBalance = res.user.balance?.toDoubleOrNull() ?: 0.0
            )
        )
    }

    // --- BLOG ACTIONS ---

    suspend fun syncBlogPosts() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getAdminBlogPosts()
            blogPostDao.clearAll()
            blogPostDao.insertPosts(res.posts)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync blog posts", e)
            throw e
        }
    }

    suspend fun createBlogPost(title: String, content: String, featuredImage: String?, isPublished: Boolean) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "title" to title,
            "content" to content,
            "featured_image" to featuredImage,
            "is_published" to isPublished
        )
        val res = api.createBlogPost(req)
        syncBlogPosts()
        res
    }

    suspend fun updateBlogPost(id: Int, title: String, content: String, featuredImage: String?, isPublished: Boolean) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "title" to title,
            "content" to content,
            "featured_image" to featuredImage,
            "is_published" to isPublished
        )
        val res = api.updateBlogPost(id, req)
        syncBlogPosts()
        res
    }

    suspend fun deleteBlogPost(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.deleteBlogPost(id)
        blogPostDao.deleteById(id)
        res
    }

    // --- LANDING & CMS ACTIONS ---

    suspend fun syncSiteSettings() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        try {
            val res = api.getLandingSettings()
            siteSettingDao.clearAll()
            val settingsList = res.settings.map { SiteSetting(it.key, it.value) }
            siteSettingDao.insertSettings(settingsList)
        } catch (e: Exception) {
            Log.e("IrengRepository", "Failed to sync site settings", e)
            throw e
        }
    }

    suspend fun updateSiteSettings(settings: Map<String, String>) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.updateLandingSettings(mapOf("settings" to settings))
        syncSiteSettings()
        res
    }

    suspend fun testLandingWebhook() = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.testLandingWebhook()
    }

    // --- BACKUP DOWNLOAD ---

    suspend fun downloadBackup(filename: String): okhttp3.ResponseBody = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.downloadBackup(filename)
    }

    // --- LXC EXTRA ACTIONS ---

    suspend fun attachExistingLxc(
        userId: Int,
        vmid: Int,
        node: String,
        rootPassword: String,
        sshPort: Int,
        hostname: String?,
        internalIp: String?,
        ipAddress: String?,
        cpuLimit: Int?,
        memoryLimit: Int?,
        diskLimit: Int?,
        dueDate: String?,
        status: String?,
        setupSsh: Boolean?
    ) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "user_id" to userId,
            "vmid" to vmid,
            "node" to node,
            "root_password" to rootPassword,
            "ssh_port" to sshPort,
            "hostname" to hostname,
            "internal_ip" to internalIp,
            "ip_address" to ipAddress,
            "cpu_limit" to cpuLimit,
            "memory_limit" to memoryLimit,
            "disk_limit" to diskLimit,
            "due_date" to dueDate,
            "status" to status,
            "setup_ssh" to setupSsh
        )
        val res = api.attachExistingLxc(req)
        syncLxcServers()
        res
    }

    suspend fun notifyLxcMigrated(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.notifyLxcMigrated(id)
    }

    // --- KVM EXTRA DETAILS ---

    suspend fun getKvmServerDetails(id: Int) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.getKvmServerDetails(id)
    }

    // --- COUPON VALIDATION ---

    suspend fun validateCoupon(couponCode: String?, productId: Int, type: String?, months: Int?) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val req = mapOf<String, Any?>(
            "coupon_code" to couponCode,
            "product_id" to productId,
            "type" to type,
            "months" to months
        )
        api.validateCoupon(req)
    }

    // --- TICKETS CLOSE/REOPEN/READ ---

    suspend fun closeTicket(externalId: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.closeTicket(externalId)
        syncTickets()
        res
    }

    suspend fun reopenTicket(externalId: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val res = api.reopenTicket(externalId)
        syncTickets()
        res
    }

    suspend fun markTicketRead(externalId: String, isAdmin: Boolean) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        if (isAdmin) {
            api.markAdminTicketRead(externalId)
        } else {
            api.markUserTicketRead(externalId)
        }
    }

    // --- EXPORT/IMPORT USERS EXCEL ---

    suspend fun exportUsersExcel(): okhttp3.ResponseBody = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        api.exportUsersExcel()
    }

    suspend fun importUsersExcel(fileBytes: ByteArray, filename: String) = withContext(Dispatchers.IO) {
        val api = getApiOrThrow()
        val requestFile = fileBytes.toRequestBody("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".toMediaType())
        val body = MultipartBody.Part.createFormData("file", filename, requestFile)
        val res = api.importUsersExcel(body)
        syncUsers()
        res
    }
}
