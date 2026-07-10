package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ClientRepository
import com.example.data.repository.IrengRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class IrengViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "ireng_cloud_manager.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = IrengRepository(application, database)
    private val clientRepository = ClientRepository(application)

    // ======================= ADMIN CACHED STATE (from Room DB) =======================

    val session: StateFlow<SessionConfig?> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val lxcServers: StateFlow<List<LxcServer>> = repository.cachedLxcServers
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val kvmServers: StateFlow<List<KvmServer>> = repository.cachedKvmServers
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val users: StateFlow<List<ClientUserEntity>> = repository.cachedUsers
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val coupons: StateFlow<List<Coupon>> = repository.cachedCoupons
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tickets: StateFlow<List<Ticket>> = repository.cachedTickets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val backups: StateFlow<List<Backup>> = repository.cachedBackups
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val products: StateFlow<List<Product>> = repository.cachedProducts
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val blogPosts: StateFlow<List<BlogPost>> = repository.cachedBlogPosts
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val siteSettings: StateFlow<List<SiteSetting>> = repository.cachedSiteSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val userRole: StateFlow<String> = session.map { it?.role ?: "admin" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "admin")

    // ======================= CLIENT VIEWER STATE =======================

    private val _clientToken = MutableStateFlow<String?>(null)
    val clientToken: StateFlow<String?> = _clientToken.asStateFlow()

    fun refreshClientDataFromSession() {
        viewModelScope.launch {
            val sess = repository.getSessionDirect()
            val token = sess?.token ?: return@launch
            _clientToken.value = token
            refreshClientData(token)
        }
    }

    private val _clientProfile = MutableStateFlow<ClientProfile?>(null)
    val clientProfile: StateFlow<ClientProfile?> = _clientProfile.asStateFlow()

    private val _clientLxcServers = MutableStateFlow<List<ClientLxcServer>>(emptyList())
    val clientLxcServers: StateFlow<List<ClientLxcServer>> = _clientLxcServers.asStateFlow()

    private val _clientKvmServers = MutableStateFlow<List<ClientKvmServer>>(emptyList())
    val clientKvmServers: StateFlow<List<ClientKvmServer>> = _clientKvmServers.asStateFlow()

    private val _clientProducts = MutableStateFlow<List<ClientProduct>>(emptyList())
    val clientProducts: StateFlow<List<ClientProduct>> = _clientProducts.asStateFlow()

    private val _clientTickets = MutableStateFlow<List<ClientTicket>>(emptyList())
    val clientTickets: StateFlow<List<ClientTicket>> = _clientTickets.asStateFlow()

    private val _clientTicketDetail = MutableStateFlow<ClientTicketDetail?>(null)
    val clientTicketDetail: StateFlow<ClientTicketDetail?> = _clientTicketDetail.asStateFlow()

    private val _clientApiTokens = MutableStateFlow<List<ClientApiToken>>(emptyList())
    val clientApiTokens: StateFlow<List<ClientApiToken>> = _clientApiTokens.asStateFlow()

    private val _clientLxcNodes = MutableStateFlow<List<ClientNode>>(emptyList())
    val clientLxcNodes: StateFlow<List<ClientNode>> = _clientLxcNodes.asStateFlow()

    private val _clientNewToken = MutableStateFlow<String?>(null)
    val clientNewToken: StateFlow<String?> = _clientNewToken.asStateFlow()

    private val _clientIsLoading = MutableStateFlow(false)
    val clientIsLoading: StateFlow<Boolean> = _clientIsLoading.asStateFlow()

    private val _clientLxcServerDetail = MutableStateFlow<ClientLxcDetailResponse?>(null)
    val clientLxcServerDetail: StateFlow<ClientLxcDetailResponse?> = _clientLxcServerDetail.asStateFlow()

    private val _clientOrderResult = MutableStateFlow<ClientLxcOrderResponse?>(null)
    val clientOrderResult: StateFlow<ClientLxcOrderResponse?> = _clientOrderResult.asStateFlow()

    private val _clientLookingGlassResult = MutableStateFlow<String?>(null)
    val clientLookingGlassResult: StateFlow<String?> = _clientLookingGlassResult.asStateFlow()

    // App Server (Pterodactyl)
    private val _clientApps = MutableStateFlow<List<ClientAppServer>>(emptyList())
    val clientApps: StateFlow<List<ClientAppServer>> = _clientApps.asStateFlow()

    private val _clientAppEggs = MutableStateFlow<List<ClientAppEgg>>(emptyList())
    val clientAppEggs: StateFlow<List<ClientAppEgg>> = _clientAppEggs.asStateFlow()

    private val _clientAppProducts = MutableStateFlow<List<ClientAppProduct>>(emptyList())
    val clientAppProducts: StateFlow<List<ClientAppProduct>> = _clientAppProducts.asStateFlow()

    private val _clientAppDetail = MutableStateFlow<ClientAppServer?>(null)
    val clientAppDetail: StateFlow<ClientAppServer?> = _clientAppDetail.asStateFlow()

    // Billing / Invoices
    private val _clientInvoices = MutableStateFlow<List<ClientInvoice>>(emptyList())
    val clientInvoices: StateFlow<List<ClientInvoice>> = _clientInvoices.asStateFlow()

    private val _clientInvoiceDetail = MutableStateFlow<ClientInvoice?>(null)
    val clientInvoiceDetail: StateFlow<ClientInvoice?> = _clientInvoiceDetail.asStateFlow()

    private val _clientCheckoutResult = MutableStateFlow<ClientCheckoutResponse?>(null)
    val clientCheckoutResult: StateFlow<ClientCheckoutResponse?> = _clientCheckoutResult.asStateFlow()

    // Dashboard
    private val _clientDashboardStats = MutableStateFlow<ClientDashboardStats?>(null)
    val clientDashboardStats: StateFlow<ClientDashboardStats?> = _clientDashboardStats.asStateFlow()

    fun setClientToken(token: String?) {
        _clientToken.value = token
        if (token == null) {
            _clientProfile.value = null
            _clientLxcServers.value = emptyList()
            _clientKvmServers.value = emptyList()
            _clientProducts.value = emptyList()
            _clientTickets.value = emptyList()
            _clientApiTokens.value = emptyList()
        }
    }

    fun refreshClientData(token: String) {
        viewModelScope.launch {
            _clientIsLoading.value = true
            try {
                _clientProfile.value = clientRepository.getProfile(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client profile failed", e)
            }
            try {
                _clientLxcServers.value = clientRepository.getLxcServers(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client LXC list failed", e)
            }
            try {
                _clientKvmServers.value = clientRepository.getKvmServers(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client KVM list failed", e)
            }
            try {
                _clientProducts.value = clientRepository.getProducts(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client products failed", e)
            }
            try {
                val ticketRes = clientRepository.getTickets(token)
                _clientTickets.value = ticketRes.tickets
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client tickets failed", e)
            }
            try {
                _clientApiTokens.value = clientRepository.getTokens(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client tokens failed", e)
            }
            try {
                _clientApps.value = clientRepository.getApps(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client apps failed", e)
            }
            try {
                _clientInvoices.value = clientRepository.getInvoices(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client invoices failed", e)
            }
            try {
                _clientDashboardStats.value = clientRepository.getDashboardStats(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client dashboard stats failed", e)
            }
            _clientIsLoading.value = false
        }
    }

    // --- CLIENT LXC ACTIONS ---

    fun fetchClientLxcDetail(token: String, id: Int) {
        viewModelScope.launch {
            try {
                _clientLxcServerDetail.value = clientRepository.getLxcServerDetail(token, id)
            } catch (e: Exception) {
                _statusMessage.emit("Failed to load LXC detail: ${e.localizedMessage}")
            }
        }
    }

    fun clientLxcPowerAction(token: String, id: Int, action: String) {
        viewModelScope.launch {
            try {
                val res = clientRepository.triggerLxcPower(token, id, action)
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("LXC power action failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientLxcRenew(token: String, id: Int, months: Int = 1) {
        viewModelScope.launch {
            try {
                val res = clientRepository.renewLxcServer(token, id, months)
                _statusMessage.emit(res["message"] as? String ?: "Renewal invoice created")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("LXC renew failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientLxcRepairSsh(token: String, id: Int) {
        viewModelScope.launch {
            try {
                val res = clientRepository.repairLxcSsh(token, id)
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("SSH repair failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientOrderLxc(token: String, productId: Int, months: Int = 1, couponCode: String? = null, node: String? = null, rootPassword: String? = null, paymentMethod: String = "balance") {
        viewModelScope.launch {
            _clientIsLoading.value = true
            try {
                val res = clientRepository.orderLxcServer(token, productId, couponCode, months, node, rootPassword, paymentMethod)
                _clientOrderResult.value = res
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Order failed: ${e.localizedMessage}")
            } finally {
                _clientIsLoading.value = false
            }
        }
    }

    fun clientAddPortForward(token: String, id: Int, internalPort: Int, protocol: String, externalPort: Int? = null) {
        viewModelScope.launch {
            try {
                val res = clientRepository.addLxcPortForward(token, id, internalPort, protocol, externalPort)
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Add port forward failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientRemovePortForward(token: String, id: Int, forwardId: Int) {
        viewModelScope.launch {
            try {
                val res = clientRepository.removeLxcPortForward(token, id, forwardId)
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Remove port forward failed: ${e.localizedMessage}")
            }
        }
    }

    // --- CLIENT KVM ACTIONS ---

    fun clientKvmRenew(token: String, id: Int, months: Int = 1) {
        viewModelScope.launch {
            try {
                val res = clientRepository.renewKvmServer(token, id, months)
                _statusMessage.emit(res["message"] as? String ?: "KVM renewal created")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("KVM renew failed: ${e.localizedMessage}")
            }
        }
    }

    // --- CLIENT TICKET ACTIONS ---

    fun fetchClientTicketDetail(token: String, externalId: String) {
        viewModelScope.launch {
            try {
                _clientTicketDetail.value = clientRepository.getTicketDetail(token, externalId).ticket
            } catch (e: Exception) {
                _statusMessage.emit("Failed to load ticket detail: ${e.localizedMessage}")
            }
        }
    }

    fun clientCreateTicket(token: String, subject: String, message: String, category: String, priority: String) {
        viewModelScope.launch {
            try {
                val res = clientRepository.createTicket(token, subject, message, category, priority)
                _statusMessage.emit(res["message"] as? String ?: "Ticket created")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Create ticket failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientReplyToTicket(token: String, externalId: String, message: String) {
        viewModelScope.launch {
            try {
                val res = clientRepository.replyToTicket(token, externalId, message)
                _statusMessage.emit(res["message"] as? String ?: "Reply sent")
                fetchClientTicketDetail(token, externalId)
            } catch (e: Exception) {
                _statusMessage.emit("Reply failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientCloseTicket(token: String, externalId: String) {
        viewModelScope.launch {
            try {
                clientRepository.closeTicket(token, externalId)
                _statusMessage.emit("Ticket closed")
                fetchClientTicketDetail(token, externalId)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Close ticket failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientReopenTicket(token: String, externalId: String) {
        viewModelScope.launch {
            try {
                clientRepository.reopenTicket(token, externalId)
                _statusMessage.emit("Ticket reopened")
                fetchClientTicketDetail(token, externalId)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Reopen ticket failed: ${e.localizedMessage}")
            }
        }
    }

    // --- CLIENT API TOKEN ACTIONS ---

    fun clientCreateApiToken(token: String, name: String) {
        viewModelScope.launch {
            try {
                val res = clientRepository.createToken(token, name)
                _clientNewToken.value = res["token"] as? String
                _statusMessage.emit("API token created: ${res["token"]}")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Token creation failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientDeleteApiToken(token: String, id: Int) {
        viewModelScope.launch {
            try {
                clientRepository.deleteToken(token, id)
                _statusMessage.emit("Token revoken")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Token deletion failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientClearNewToken() {
        _clientNewToken.value = null
    }

    // --- CLIENT LOOKING GLASS ---

    fun clientRunLookingGlass(token: String, host: String, command: String) {
        viewModelScope.launch {
            _clientIsLoading.value = true
            try {
                val output = clientRepository.runLookingGlass(token, host, command)
                _clientLookingGlassResult.value = output
            } catch (e: Exception) {
                _statusMessage.emit("Looking glass failed: ${e.localizedMessage}")
            } finally {
                _clientIsLoading.value = false
            }
        }
    }

    fun clientClearLookingGlass() {
        _clientLookingGlassResult.value = null
    }

    // --- CLIENT NODES ---

    fun fetchClientLxcNodes(token: String) {
        viewModelScope.launch {
            try {
                _clientLxcNodes.value = clientRepository.getLxcNodes(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to load LXC nodes", e)
            }
        }
    }

    // --- CLIENT APP SERVER (Pterodactyl) ---

    fun fetchClientApps(token: String) {
        viewModelScope.launch {
            try {
                _clientApps.value = clientRepository.getApps(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client apps failed", e)
            }
        }
    }

    fun fetchClientAppEggs(token: String) {
        viewModelScope.launch {
            try {
                _clientAppEggs.value = clientRepository.getAppEggs(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client app eggs failed", e)
            }
        }
    }

    fun fetchClientAppProducts(token: String) {
        viewModelScope.launch {
            try {
                _clientAppProducts.value = clientRepository.getAppProducts(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client app products failed", e)
            }
        }
    }

    fun fetchClientAppDetail(token: String, id: Int) {
        viewModelScope.launch {
            try {
                _clientAppDetail.value = clientRepository.getAppDetail(token, id)
            } catch (e: Exception) {
                _statusMessage.emit("Failed to load App Server: ${e.localizedMessage}")
            }
        }
    }

    fun clientCreateApp(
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
    ) {
        viewModelScope.launch {
            _clientIsLoading.value = true
            try {
                val res = clientRepository.createApp(token, name, productId, eggId, gitAddress, branch, username, accessToken, cmdRun, appPort, envVars)
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Create App Server failed: ${e.localizedMessage}")
            } finally {
                _clientIsLoading.value = false
            }
        }
    }

    fun clientAppPower(token: String, id: Int, action: String) {
        viewModelScope.launch {
            try {
                val res = when (action) {
                    "start" -> clientRepository.startApp(token, id)
                    "stop" -> clientRepository.stopApp(token, id)
                    "restart" -> clientRepository.restartApp(token, id)
                    else -> throw IllegalArgumentException("Unknown action: $action")
                }
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("App $action failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientDeleteApp(token: String, id: Int) {
        viewModelScope.launch {
            try {
                val res = clientRepository.deleteApp(token, id)
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Delete App Server failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientRenewApp(token: String, id: Int, months: Int = 1) {
        viewModelScope.launch {
            try {
                val res = clientRepository.renewApp(token, id, months)
                _statusMessage.emit(res["message"] as? String ?: "App renewal created")
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("App renew failed: ${e.localizedMessage}")
            }
        }
    }

    fun clientToggleAppAutoRenew(token: String, id: Int, enabled: Boolean) {
        viewModelScope.launch {
            try {
                val res = clientRepository.toggleAppAutoRenew(token, id, enabled)
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Toggle auto-renew failed: ${e.localizedMessage}")
            }
        }
    }

    // --- CLIENT INVOICES / BILLING ---

    fun fetchClientInvoices(token: String) {
        viewModelScope.launch {
            try {
                _clientInvoices.value = clientRepository.getInvoices(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client invoices failed", e)
            }
        }
    }

    fun fetchClientInvoiceDetail(token: String, externalId: String) {
        viewModelScope.launch {
            try {
                _clientInvoiceDetail.value = clientRepository.getInvoiceDetail(token, externalId)
            } catch (e: Exception) {
                _statusMessage.emit("Failed to load invoice: ${e.localizedMessage}")
            }
        }
    }

    fun clientCheckout(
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
    ) {
        viewModelScope.launch {
            _clientIsLoading.value = true
            try {
                val res = clientRepository.checkout(token, productId, serverId, serverType, type, couponCode, months, node, ostemplate, rootPassword, region, osImage, paymentMethod)
                _clientCheckoutResult.value = res
                _statusMessage.emit(res.message)
                refreshClientData(token)
            } catch (e: Exception) {
                _statusMessage.emit("Checkout failed: ${e.localizedMessage}")
            } finally {
                _clientIsLoading.value = false
            }
        }
    }

    fun clientClearCheckout() {
        _clientCheckoutResult.value = null
    }

    fun clientClearInvoiceDetail() {
        _clientInvoiceDetail.value = null
    }

    fun fetchClientDashboardStats(token: String) {
        viewModelScope.launch {
            try {
                _clientDashboardStats.value = clientRepository.getDashboardStats(token)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Client dashboard stats failed", e)
            }
        }
    }

    // (Original admin state flows continue below)


    // Advanced LXC Management state variables
    private val _nodeHealth = MutableStateFlow<Map<String, Any>?>(null)
    val nodeHealth: StateFlow<Map<String, Any>?> = _nodeHealth.asStateFlow()

    private val _lxcNetworking = MutableStateFlow<Map<String, Any>?>(null)
    val lxcNetworking: StateFlow<Map<String, Any>?> = _lxcNetworking.asStateFlow()

    // UI Operation states
    private val _dashboardStats = MutableStateFlow<DashboardStatsResponse?>(null)
    val dashboardStats: StateFlow<DashboardStatsResponse?> = _dashboardStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>()
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.initializeSessionIfEmpty()
            refreshAll()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val currentSession = repository.getSessionDirect()
            if (currentSession?.token == null) {
                _dashboardStats.value = null
                _isLoading.value = false
                return@launch
            }
            _isLoading.value = true

            // Each sync is isolated — failure in one does NOT block the others
            try {
                val stats = repository.fetchDashboardStats()
                _dashboardStats.value = stats
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to fetch dashboard stats", e)
            }

            try { repository.syncLxcServers() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncLxcServers failed", e)
            }

            try { repository.syncKvmServers() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncKvmServers failed", e)
            }

            try { repository.syncUsers() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncUsers failed", e)
                _statusMessage.emit("Failed to load users: ${e.localizedMessage}")
            }

            try { repository.syncCoupons() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncCoupons failed", e)
            }

            try { repository.syncTickets() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncTickets failed", e)
            }

            try { repository.syncBackups() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncBackups failed", e)
            }

            try { repository.syncProducts() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncProducts failed", e)
            }

            try { repository.syncBlogPosts() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncBlogPosts failed", e)
            }

            try { repository.syncSiteSettings() } catch (e: Exception) {
                Log.e("IrengViewModel", "syncSiteSettings failed", e)
            }

            try {
                _nodeHealth.value = repository.getLxcNodeHealth()
                _lxcNetworking.value = repository.getLxcNetworking()
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to load LXC networking state", e)
            }

            _isLoading.value = false
        }
    }


    // --- SESSION / AUTH ACTIONS ---

    fun login(url: String, emailOrToken: String, passwordOrToken: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = repository.performLogin(url, emailOrToken, passwordOrToken)
            _isLoading.value = false
            onResult(success)
            if (success) {
                _statusMessage.emit("Authenticated successfully.")
                val role = repository.getSessionDirect()?.role ?: "admin"
                if (role == "admin" || role == "user") {
                    refreshAll()
                } else {
                    refreshClientDataFromSession()
                }
            } else {
                _statusMessage.emit("Authentication failed.")
            }
        }
    }

    fun loginWithGoogle(email: String, idToken: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = repository.performGoogleLogin("https://irengcloud.net/api", email, idToken)
            _isLoading.value = false
            onResult(success)
            if (success) {
                _statusMessage.emit("Google session active.")
                val role = repository.getSessionDirect()?.role ?: "admin"
                if (role == "admin" || role == "user") {
                    refreshAll()
                } else {
                    refreshClientDataFromSession()
                }
            } else {
                _statusMessage.emit("Google authentication failed.")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _dashboardStats.value = null
            _statusMessage.emit("Logged out.")
            refreshAll()
        }
    }

    fun register(url: String, name: String, email: String, password: String, whatsapp: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = clientRepository.register(name, email, password, whatsapp)
                repository.saveSessionFromTokenResponse(url, res)
                _isLoading.value = false
                onResult(true)
                _statusMessage.emit("Account registered successfully.")
                val role = repository.getSessionDirect()?.role ?: "client"
                if (role == "admin" || role == "user") refreshAll() else refreshClientDataFromSession()
            } catch (e: Exception) {
                _isLoading.value = false
                onResult(false)
                _statusMessage.emit("Registration failed: ${e.message ?: "unknown error"}")
            }
        }
    }

    fun requestPasswordReset(url: String, email: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                clientRepository.forgotPassword(email)
                _isLoading.value = false
                onResult(true)
                _statusMessage.emit("If the email exists, a reset link has been sent.")
            } catch (e: Exception) {
                _isLoading.value = false
                // Spec: always returns success to prevent enumeration; surface success even on error.
                onResult(true)
                _statusMessage.emit("If the email exists, a reset link has been sent.")
            }
        }
    }

    fun performPasswordReset(email: String, token: String, password: String, passwordConfirmation: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                clientRepository.resetPassword(email, token, password, passwordConfirmation)
                _isLoading.value = false
                onResult(true)
                _statusMessage.emit("Password reset successfully. Please log in.")
            } catch (e: Exception) {
                _isLoading.value = false
                onResult(false)
                _statusMessage.emit("Reset failed: invalid or expired token.")
            }
        }
    }

    /** Best-effort server-side token revocation, then clear local session regardless of network result. */
    fun clientLogout() {
        viewModelScope.launch {
            val token = repository.getSessionDirect()?.token
            if (token != null) {
                try { clientRepository.logout(token) } catch (_: Exception) { }
            }
            repository.logout()
            _clientToken.value = null
            _clientProfile.value = null
            _statusMessage.emit("Logged out.")
        }
    }

    fun toggleDemoMode(enable: Boolean) {
        viewModelScope.launch {
            val curr = session.value ?: return@launch
            repository.updateSession(curr.baseUrl, curr.token, enable)
            _statusMessage.emit(if (enable) "Demo Mode Enabled" else "Live Mode Enabled")
            refreshAll()
        }
    }

    // --- LXC ACTIONS ---

    fun createLxc(hostname: String, node: String, userId: Int, ram: Int, cpu: Int, disk: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createLxcServer(hostname, node, userId, ram, cpu, disk)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create LXC: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun triggerLxcPower(id: Int, action: String) {
        viewModelScope.launch {
            try {
                val res = repository.triggerLxcPower(id, action)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Power action failed: ${e.localizedMessage}")
            }
        }
    }

    fun repairLxcSsh(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.repairLxcSsh(id)
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Repair SSH failed: ${e.localizedMessage}")
            }
        }
    }

    fun renewLxc(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.generateLxcInvoice(id)
                _statusMessage.emit(res["message"] as? String ?: "Renewal invoice generated.")
            } catch (e: Exception) {
                _statusMessage.emit("Failed to generate renewal invoice: ${e.localizedMessage}")
            }
        }
    }

    fun deleteLxc(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteLxcServer(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete LXC: ${e.localizedMessage}")
            }
        }
    }

    fun syncLxcFromProxmox() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.syncLxcFromProxmox()
                _statusMessage.emit(res["message"] as? String ?: "Sync with Proxmox complete.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Sync failed: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- KVM ACTIONS ---

    fun createKvm(hostname: String, plan: String, ram: String, cpu: Int, disk: String, ip: String, userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createKvmServer(hostname, plan, ram, cpu, disk, ip, userId)
                _statusMessage.emit(res["message"] as? String ?: "KVM created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create KVM: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun renewKvm(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.generateKvmInvoice(id)
                _statusMessage.emit(res["message"] as? String ?: "KVM renewal invoice generated.")
            } catch (e: Exception) {
                _statusMessage.emit("Failed to renew KVM: ${e.localizedMessage}")
            }
        }
    }

    fun renewKvmFromBalance(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.renewKvmFromBalance(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to renew KVM from balance: ${e.localizedMessage}")
            }
        }
    }

    fun deleteKvm(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteKvmServer(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete KVM: ${e.localizedMessage}")
            }
        }
    }

    fun updateKvm(id: Int, request: Map<String, Any>) {
        viewModelScope.launch {
            try {
                val res = repository.updateKvmServer(id, request)
                _statusMessage.emit(res["message"] as? String ?: "KVM Server updated successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update KVM: ${e.localizedMessage}")
            }
        }
    }

    // --- USER MANAGEMENT ---

    fun createUser(name: String, email: String, role: String, whatsapp: String?) {
        viewModelScope.launch {
            try {
                val res = repository.createUser(name, email, role, whatsapp)
                _statusMessage.emit(res["message"] as? String ?: "User created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create user: ${e.localizedMessage}")
            }
        }
    }

    fun editUser(id: Int, name: String, email: String, role: String, whatsapp: String?) {
        viewModelScope.launch {
            try {
                val res = repository.updateUser(id, name, email, role, whatsapp)
                _statusMessage.emit(res["message"] as? String ?: "User updated successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update user: ${e.localizedMessage}")
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteUser(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete user: ${e.localizedMessage}")
            }
        }
    }

    fun adjustUserBalance(id: Int, direction: String, amount: Double, reason: String) {
        viewModelScope.launch {
            try {
                val res = repository.adjustUserBalance(id, direction, amount, reason)
                _statusMessage.emit(res["message"] as? String ?: "Balance adjusted.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to adjust balance: ${e.localizedMessage}")
            }
        }
    }

    // --- COUPON ACTIONS ---

    fun createCoupon(code: String, type: String, scope: String, value: Double, desc: String?) {
        viewModelScope.launch {
            try {
                val res = repository.createCoupon(code, type, scope, value, desc)
                _statusMessage.emit(res["message"] as? String ?: "Coupon created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create coupon: ${e.localizedMessage}")
            }
        }
    }

    fun deleteCoupon(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteCoupon(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete coupon: ${e.localizedMessage}")
            }
        }
    }

    // --- TICKET ACTIONS ---

    fun replyToTicket(externalId: String, message: String) {
        viewModelScope.launch {
            try {
                val res = repository.replyToTicket(externalId, message)
                _statusMessage.emit(res["message"] as? String ?: "Reply posted successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to reply: ${e.localizedMessage}")
            }
        }
    }

    fun updateTicketStatus(externalId: String, status: String) {
        viewModelScope.launch {
            try {
                val res = repository.updateTicketStatus(externalId, status)
                _statusMessage.emit(res["message"] as? String ?: "Ticket status updated.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update status: ${e.localizedMessage}")
            }
        }
    }

    // --- BACKUP ACTIONS ---

    fun createBackup() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createBackup()
                _statusMessage.emit(res["message"] as? String ?: "Database backup created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Backup failed: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun restoreBackup(filename: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.restoreBackup(filename)
                _statusMessage.emit(res["message"] as? String ?: "Database restored from backup.")
            } catch (e: Exception) {
                _statusMessage.emit("Restore failed: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteBackup(filename: String) {
        viewModelScope.launch {
            try {
                val res = repository.deleteBackup(filename)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Deletion failed: ${e.localizedMessage}")
            }
        }
    }

    // --- PRODUCT ACTIONS ---

    fun createProduct(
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
    ) {
        viewModelScope.launch {
            try {
                val res = repository.createProduct(
                    name, category, price, cpu, memory, disk, stock, portspeed, bandwidth, description, billingDurations, isActive
                )
                _statusMessage.emit(res["message"] as? String ?: "Product created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create product: ${e.localizedMessage}")
            }
        }
    }

    fun editProduct(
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
    ) {
        viewModelScope.launch {
            try {
                val res = repository.updateProduct(
                    id, name, category, price, cpu, memory, disk, stock, portspeed, bandwidth, description, billingDurations, isActive
                )
                _statusMessage.emit(res["message"] as? String ?: "Product updated successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update product: ${e.localizedMessage}")
            }
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteProduct(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete product: ${e.localizedMessage}")
            }
        }
    }

    // --- LXC ADVANCED ACTIONS ---

    fun migrateLxc(id: Int, targetNode: String, online: Boolean, targetStorage: String?) {
        viewModelScope.launch {
            try {
                val res = repository.migrateLxc(id, targetNode, online, targetStorage)
                _statusMessage.emit(res["message"] as? String ?: "Successfully initiated LXC container migration.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Migration failed: ${e.localizedMessage}")
            }
        }
    }

    fun setLxcDueDate(id: Int, dueDate: String) {
        viewModelScope.launch {
            try {
                val res = repository.setLxcDueDate(id, dueDate)
                _statusMessage.emit(res["message"] as? String ?: "LXC due date configured successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to configure due date: ${e.localizedMessage}")
            }
        }
    }

    fun fetchLxcNodeHealth() {
        viewModelScope.launch {
            try {
                _nodeHealth.value = repository.getLxcNodeHealth()
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to load node health", e)
            }
        }
    }

    fun fetchLxcNetworking() {
        viewModelScope.launch {
            try {
                _lxcNetworking.value = repository.getLxcNetworking()
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to load networking", e)
            }
        }
    }

    fun syncLxcSshPorts() {
        viewModelScope.launch {
            try {
                val res = repository.syncLxcSshPorts()
                _statusMessage.emit(res["message"] as? String ?: "SSH ports synchronized successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Sync failed: ${e.localizedMessage}")
            }
        }
    }

    fun reconcilePortForward(dbId: Int) {
        viewModelScope.launch {
            try {
                val res = repository.reconcilePortForward(dbId)
                _statusMessage.emit(res["message"] as? String ?: "Port forward rule synchronized to edge firewall.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Reconciliation failed: ${e.localizedMessage}")
            }
        }
    }

    fun removeUnauthorizedPortForward(node: String, protocol: String, externalPort: Int, internalIp: String, internalPort: Int) {
        viewModelScope.launch {
            try {
                val res = repository.removeUnauthorizedPortForward(node, protocol, externalPort, internalIp, internalPort)
                _statusMessage.emit(res["message"] as? String ?: "Unauthorized NAT rule removed from iptables.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Removal failed: ${e.localizedMessage}")
            }
        }
    }

    fun reconcileDomain(dbId: Int) {
        viewModelScope.launch {
            try {
                val res = repository.reconcileDomain(dbId)
                _statusMessage.emit(res["message"] as? String ?: "Domain reverse proxy synchronized to edge Nginx.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Reconciliation failed: ${e.localizedMessage}")
            }
        }
    }

    fun removeUnauthorizedDomain(node: String, domain: String) {
        viewModelScope.launch {
            try {
                val res = repository.removeUnauthorizedDomain(node, domain)
                _statusMessage.emit(res["message"] as? String ?: "Unauthorized Nginx domain proxy removed.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Removal failed: ${e.localizedMessage}")
            }
        }
    }

    fun assignPortForward(node: String, protocol: String, externalPort: Int, internalIp: String, internalPort: Int, userId: Int, description: String?) {
        viewModelScope.launch {
            try {
                val res = repository.assignPortForward(node, protocol, externalPort, internalIp, internalPort, userId, description)
                _statusMessage.emit(res["message"] as? String ?: "Port forward successfully mapped and registered.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Assignment failed: ${e.localizedMessage}")
            }
        }
    }

    fun assignDomain(node: String, domain: String, internalIp: String, internalPort: Int, userId: Int) {
        viewModelScope.launch {
            try {
                val res = repository.assignDomain(node, domain, internalIp, internalPort, userId)
                _statusMessage.emit(res["message"] as? String ?: "Nginx domain proxy successfully mapped and registered.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Assignment failed: ${e.localizedMessage}")
            }
        }
    }

    // --- NEW BLOG ACTIONS ---

    fun createBlogPost(title: String, content: String, featuredImage: String?, isPublished: Boolean) {
        viewModelScope.launch {
            try {
                val res = repository.createBlogPost(title, content, featuredImage, isPublished)
                _statusMessage.emit(res["message"] as? String ?: "Blog post created successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to create blog post: ${e.localizedMessage}")
            }
        }
    }

    fun editBlogPost(id: Int, title: String, content: String, featuredImage: String?, isPublished: Boolean) {
        viewModelScope.launch {
            try {
                val res = repository.updateBlogPost(id, title, content, featuredImage, isPublished)
                _statusMessage.emit(res["message"] as? String ?: "Blog post updated successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update blog post: ${e.localizedMessage}")
            }
        }
    }

    fun deleteBlogPost(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.deleteBlogPost(id)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to delete blog post: ${e.localizedMessage}")
            }
        }
    }

    // --- NEW LANDING & CMS ACTIONS ---

    fun updateSiteSettings(settings: Map<String, String>) {
        viewModelScope.launch {
            try {
                val res = repository.updateSiteSettings(settings)
                _statusMessage.emit(res["message"] as? String ?: "Settings updated successfully.")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to update settings: ${e.localizedMessage}")
            }
        }
    }

    fun testLandingWebhook() {
        viewModelScope.launch {
            try {
                val res = repository.testLandingWebhook()
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Failed to test webhook: ${e.localizedMessage}")
            }
        }
    }

    // --- NEW BACKUP DOWNLOAD ACTION ---

    fun downloadBackup(filename: String, onComplete: (ByteArray?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val responseBody = repository.downloadBackup(filename)
                val bytes = responseBody.bytes()
                onComplete(bytes)
                _statusMessage.emit("Backup file downloaded.")
            } catch (e: Exception) {
                _statusMessage.emit("Download failed: ${e.localizedMessage}")
                onComplete(null)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- NEW LXC EXTRA ACTIONS ---

    fun attachExistingLxc(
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
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.attachExistingLxc(
                    userId, vmid, node, rootPassword, sshPort, hostname, internalIp, ipAddress, cpuLimit, memoryLimit, diskLimit, dueDate, status, setupSsh
                )
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Failed to attach LXC container: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun notifyLxcMigrated(id: Int) {
        viewModelScope.launch {
            try {
                val res = repository.notifyLxcMigrated(id)
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Migration notification failed: ${e.localizedMessage}")
            }
        }
    }

    // --- NEW COUPON VALIDATION ACTIONS ---

    private val _couponValidationResult = MutableStateFlow<CouponValidationResponse?>(null)
    val couponValidationResult: StateFlow<CouponValidationResponse?> = _couponValidationResult.asStateFlow()

    fun validateCoupon(couponCode: String?, productId: Int, type: String?, months: Int?) {
        viewModelScope.launch {
            try {
                val res = repository.validateCoupon(couponCode, productId, type, months)
                _couponValidationResult.value = res
                _statusMessage.emit(res.message)
            } catch (e: Exception) {
                _statusMessage.emit("Validation failed: ${e.localizedMessage}")
                _couponValidationResult.value = null
            }
        }
    }

    fun clearCouponValidation() {
        _couponValidationResult.value = null
    }

    // --- NEW TICKETS CLOSE/REOPEN/READ ---

    fun closeTicket(externalId: String) {
        viewModelScope.launch {
            try {
                val res = repository.closeTicket(externalId)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Close ticket failed: ${e.localizedMessage}")
            }
        }
    }

    fun reopenTicket(externalId: String) {
        viewModelScope.launch {
            try {
                val res = repository.reopenTicket(externalId)
                _statusMessage.emit(res.message)
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Reopen ticket failed: ${e.localizedMessage}")
            }
        }
    }

    fun markTicketRead(externalId: String, isAdmin: Boolean) {
        viewModelScope.launch {
            try {
                repository.markTicketRead(externalId, isAdmin)
            } catch (e: Exception) {
                Log.e("IrengViewModel", "Failed to mark ticket read", e)
            }
        }
    }

    // --- NEW EXPORT/IMPORT USERS EXCEL ---

    fun exportUsersExcel(onComplete: (ByteArray?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val responseBody = repository.exportUsersExcel()
                onComplete(responseBody.bytes())
                _statusMessage.emit("Exported user database successfully.")
            } catch (e: Exception) {
                _statusMessage.emit("Excel export failed: ${e.localizedMessage}")
                onComplete(null)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun importUsersExcel(fileBytes: ByteArray, filename: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.importUsersExcel(fileBytes, filename)
                val importedCount = (res["imported"] as? Double)?.toInt() ?: 0
                _statusMessage.emit("Import complete. Users added: $importedCount")
                refreshAll()
            } catch (e: Exception) {
                _statusMessage.emit("Import Excel failed: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
