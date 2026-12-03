package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2.data.local.SessionManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.ui.navigation.TernakNavGraph
import com.example.ucp2.ui.theme.UCP2Theme

/**
 * Activity tunggal aplikasi TernakKU (Single-Activity Compose Architecture).
 * Menginisialisasi dependency secara manual ("The Lazy Way": SessionManager -> RetrofitClient -> Repository)
 * lalu meneruskannya ke TernakNavGraph.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.create(sessionManager)
        val authRepository = AuthRepository(apiService, sessionManager)
        val hewanRepository = HewanRepository(apiService, sessionManager)

        setContent {
            UCP2Theme {
                TernakNavGraph(
                    authRepository = authRepository,
                    hewanRepository = hewanRepository
                )
            }
        }
    }
}
