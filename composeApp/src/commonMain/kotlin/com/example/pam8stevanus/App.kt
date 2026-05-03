package com.example.pam8stevanus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pam8stevanus.data.network.GeminiService
import com.example.pam8stevanus.data.network.createHttpClient
import com.example.pam8stevanus.data.repository.AIRepositoryImpl
import com.example.pam8stevanus.ui.chat.ChatScreen
import com.example.pam8stevanus.ui.chat.ChatViewModel

@Composable
fun App() {
    MaterialTheme {
        // Manual DI — create dependencies once at the composition root
        val httpClient = remember { createHttpClient() }
        val geminiService = remember { GeminiService(httpClient) }
        val aiRepository = remember { AIRepositoryImpl(geminiService) }

        val chatViewModel = viewModel {
            ChatViewModel(aiRepository)
        }

        ChatScreen(viewModel = chatViewModel)
    }
}
