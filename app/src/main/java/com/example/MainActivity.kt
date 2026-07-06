package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.IrengViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: IrengViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val session by viewModel.session.collectAsStateWithLifecycle()
                val userRole by viewModel.userRole.collectAsStateWithLifecycle()
                val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

                var isUserAuthenticated by remember { mutableStateOf(false) }
                var hasLoggedOut by remember { mutableStateOf(false) }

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
                    color = SlateBackground
                ) {
                    if (!isUserAuthenticated) {
                        LoginScreen(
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
                            isLoading = isLoading
                        )
                    } else if (isAdminRole) {
                        AdminMainScreen(
                            viewModel = viewModel,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                viewModel.logout()
                            }
                        )
                    } else {
                        ClientScreen(
                            viewModel = viewModel,
                            onLogout = {
                                hasLoggedOut = true
                                isUserAuthenticated = false
                                viewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }
}
