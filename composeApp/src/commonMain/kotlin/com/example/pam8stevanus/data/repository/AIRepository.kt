package com.example.pam8stevanus.data.repository

import com.example.pam8stevanus.data.model.GeminiContent
import com.example.pam8stevanus.data.model.GeminiPart
import com.example.pam8stevanus.data.network.GeminiService

/**
 * Repository interface for AI features.
 * Abstracts the AI service so the ViewModel stays decoupled from networking.
 */
interface AIRepository {
    /**
     * Send a full conversation history and receive the next AI message.
     * @param history List of [GeminiContent] alternating user/model turns
     * @return [Result] wrapping the AI text response
     */
    suspend fun chat(history: List<GeminiContent>): Result<String>

    /**
     * Summarize a given text in 2-3 sentences.
     */
    suspend fun summarize(text: String): Result<String>
}

class AIRepositoryImpl(
    private val geminiService: GeminiService
) : AIRepository {

    override suspend fun chat(history: List<GeminiContent>): Result<String> {
        return geminiService.chat(history)
    }

    override suspend fun summarize(text: String): Result<String> {
        val prompt = """
            Rangkum teks berikut dalam 2-3 kalimat singkat dalam Bahasa Indonesia.
            Fokus pada poin-poin utama saja.
            
            Teks:
            $text
        """.trimIndent()
        return geminiService.generateContent(prompt)
    }
}

/** Helper extension to build a [GeminiContent] for a user message */
fun userContent(text: String) = GeminiContent(
    parts = listOf(GeminiPart(text = text)),
    role = "user"
)

/** Helper extension to build a [GeminiContent] for a model/assistant message */
fun modelContent(text: String) = GeminiContent(
    parts = listOf(GeminiPart(text = text)),
    role = "model"
)
