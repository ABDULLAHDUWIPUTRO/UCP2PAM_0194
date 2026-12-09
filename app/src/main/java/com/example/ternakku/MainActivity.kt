package com.example.ternakku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var showRegister by rememberSaveable { mutableStateOf(false) }

                    if (showRegister) {
                        RegisterScreen(
                            onRegisterSuccess = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Registrasi berhasil, silakan masuk",
                                    Toast.LENGTH_SHORT
                                ).show()
                                showRegister = false
                            },
                            onNavigateToLogin = { showRegister = false }
                        )
                    } else {
                        LoginScreen(
                            onLoginSuccess = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Login berhasil!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onNavigateToRegister = { showRegister = true }
                        )
                    }
                }
            }
        }
    }
}