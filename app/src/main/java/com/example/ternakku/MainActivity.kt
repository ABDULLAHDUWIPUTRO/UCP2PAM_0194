package com.example.ternakku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LoginScreen(
                        onLoginSuccess = {
                            Toast.makeText(this@MainActivity, "Login berhasil!", Toast.LENGTH_SHORT).show()
                        },
                        onNavigateToRegister = {
                            Toast.makeText(this@MainActivity, "Layar daftar dibuat di langkah berikutnya", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}