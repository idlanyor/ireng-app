package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.preferences.SettingsManager
import com.example.ui.screens.*
import com.example.ui.screens.auth.ForgotPasswordScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.auth.ResetPasswordScreen
import com.example.ui.screens.client.ClientMainScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.IrengViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: IrengViewModel by viewModels()
    private lateinit var settingsManager: SettingsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsManager = SettingsManager(this)

        setContent {
            val darkMode by settingsManager.darkModeFlow
                .collectAsStateWithLifecycle(initialValue = false)

            MyApplicationTheme(darkTheme = darkMode) {
                val session by viewModel.session.collectAsStateWithLifecycle()
                val userRole by viewModel.userRole.collectAsStateWithLifecycle()
                val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

                var isUserAuthenticated by remember { mutableStateOf(false) }
                var hasLoggedOut by remember { mutableStateOf(false) }
                var authScreen by remember { mutableStateOf("login") } // login | register | forgot | reset

                // Handle status messages via toasts
                LaunchedEffect(Unit) {
                    viewModel.statusMessage.collect { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }

                // Auto-authenticate if token is present
                LaunchedEffect(session) {
                    session?.let {
                        if (!hasLoggedOut && it.token != null) {
                            isUserAuthenticated = true
                        } else if (it.token == null) {
                            isUserAuthenticated = false
                        }
                    }
                }

                val isAdminRole = userRole == "admin" || userRole == "user"

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isUserAuthenticated) {
                        when (authScreen) {
                            "register" -> RegisterScreen(
                                onRegister = { name, email, pass, wa ->
                                    viewModel.register(
                                        "https://irengcloud.net/api", name, email, pass, wa
                                    ) { success ->
                                        if (success) {
                                            hasLoggedOut = false
                                            isUserAuthenticated = true
                                            authScreen = "login"
                                        }
                                    }
                                },
                                onBackToLogin = { authScreen = "login" },
                                isLoading = isLoading
                            )
                            "forgot" -> ForgotPasswordScreen(
                                onSubmit = { email ->
                                    viewModel.requestPasswordReset(
                                        "https://irengcloud.net/api", email
                                    ) { success ->
                                        if (success) authScreen = "reset"
                                    }
                                },
                                onBackToLogin = { authScreen = "login" },
                                isLoading = isLoading
                            )
                            "reset" -> ResetPasswordScreen(
                                emailArg = null,
                                tokenArg = null,
                                onReset = { email, token, pass, confirm ->
                                    viewModel.performPasswordReset(email, token, pass, confirm) { success ->
                                        if (success) authScreen = "login"
                                    }
                                },
                                onBackToLogin = { authScreen = "login" },
                                isLoading = isLoading
                            )
                            else -> LoginScreen(
                                onLoginSuccess = {
                                    hasLoggedOut = false
                                    isUserAuthenticated = true
                                },
                                onLoginClick = { user, pass ->
                                    viewModel.login("https://irengcloud.net/api", user, pass) { success ->
                                        if (success) {
                                            hasLoggedOut = false
                                            isUserAuthenticated = true
                                        }
                                    }
                                },
                                onGoogleLoginClick = { email, idToken ->
                                    viewModel.loginWithGoogle(email, idToken) { success ->
                                        if (success) {
                                            hasLoggedOut = false
                                            isUserAuthenticated = true
                                        }
                                    }
                                },
                                onRegisterClick = { authScreen = "register" },
                                onForgotPasswordClick = { authScreen = "forgot" },
                                isLoading = isLoading
                            )
                        }
                    } else if (isAdminRole) {
                        AdminMainScreen(
                            viewModel = viewModel,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                viewModel.logout()
                            },
                            onToggleTheme = { isDark ->
                                lifecycleScope.launch {
                                    settingsManager.setDarkMode(isDark)
                                }
                            },
                            isDarkMode = darkMode
                        )
                    } else {
                        ClientMainScreen(
                            viewModel = viewModel,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                authScreen = "login"
                                viewModel.clientLogout()
                            },
                            onToggleTheme = { isDark ->
                                lifecycleScope.launch {
                                    settingsManager.setDarkMode(isDark)
                                }
                            },
                            isDarkMode = darkMode
                        )
                    }
                }
            }
        }
    }
}
