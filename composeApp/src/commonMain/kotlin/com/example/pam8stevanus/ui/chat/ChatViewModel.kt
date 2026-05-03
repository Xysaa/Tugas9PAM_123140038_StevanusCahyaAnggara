package com.example.pam8stevanus.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pam8stevanus.data.model.ChatMessage
import com.example.pam8stevanus.data.model.ChatUiState
import com.example.pam8stevanus.data.model.GeminiContent
import com.example.pam8stevanus.data.repository.AIRepository
import com.example.pam8stevanus.data.repository.modelContent
import com.example.pam8stevanus.data.repository.userContent
import com.example.pam8stevanus.data.network.GeminiApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Chat screen.
 *
 * Responsibilities:
 * - Maintain [ChatUiState] as a [StateFlow] for the UI to collect
 * - Convert UI chat messages to Gemini API conversation history
 * - Handle loading states and error mapping
 */
class ChatViewModel(
    private val aiRepository: AIRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /** Internal conversation history sent to Gemini (keeps context) */
    private val conversationHistory = mutableListOf<GeminiContent>()

    // ── Public Actions ──────────────────────────────────────────────────────

    /** Called when user taps Send */
    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank() || _uiState.value.isLoading) return

        val userMsg = ChatMessage(
            id = generateId(),
            text = trimmed,
            isUser = true,
            timestamp = currentTimeMillis()
        )

        // Update UI immediately with user message
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                error = null,
                inputText = ""
            )
        }

        // Add to conversation history for Gemini
        conversationHistory.add(userContent(trimmed))

        viewModelScope.launch {
            aiRepository.chat(conversationHistory.toList())
                .onSuccess { responseText ->
                    val aiMsg = ChatMessage(
                        id = generateId(),
                        text = responseText,
                        isUser = false,
                        timestamp = currentTimeMillis()
                    )
                    // Save AI response to history so next turn has context
                    conversationHistory.add(modelContent(responseText))

                    _uiState.update {
                        it.copy(
                            messages = it.messages + aiMsg,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    // Remove last user history entry on failure so retry is clean
                    if (conversationHistory.isNotEmpty()) {
                        conversationHistory.removeAt(conversationHistory.size - 1)
                    }
                    val errorMessage = when (error) {
                        is GeminiApiException -> when (error.code) {
                            401, 403 -> "❌ API key tidak valid. Periksa konfigurasi GEMINI_API_KEY."
                            429 -> "⏳ Terlalu banyak request. Tunggu sebentar dan coba lagi."
                            in 500..599 -> "🔧 Server Gemini sedang bermasalah. Coba lagi nanti."
                            else -> "❌ Error ${error.code}: ${error.message}"
                        }
                        else -> "🌐 Tidak ada koneksi internet. Periksa jaringan Anda."
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = errorMessage
                        )
                    }
                }
        }
    }

    /** Update text field state without sending */
    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    /** Clear the error banner */
    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    /** Clear all messages and history */
    fun clearConversation() {
        conversationHistory.clear()
        _uiState.update { ChatUiState() }
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private var idCounter = 0L
    private fun generateId(): String = "msg_${++idCounter}"
}

/** Platform-provided current time in ms */
expect fun currentTimeMillis(): Long
