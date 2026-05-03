package com.example.pam8stevanus.data.network

import com.example.pam8stevanus.data.model.*
import com.example.pam8stevanus.util.ApiConfig
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Service layer for Google Gemini API communication.
 *
 * Endpoints:
 *   POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent
 *
 * Authentication: API key passed as query parameter `key`.
 */
class GeminiService(private val client: HttpClient) {

    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta"
    private val model = "gemini-2.5-flash"

    /** System prompt that shapes the AI personality */
    private val systemInstruction = GeminiContent(
        parts = listOf(
            GeminiPart(
                text = """
                    Kamu adalah asisten AI yang cerdas, ramah, dan helpful bernama GeminiBot.
                    
                    Rules:
                    - Jawab dalam Bahasa Indonesia kecuali user menulis dalam bahasa lain
                    - Berikan jawaban yang akurat, jelas, dan informatif
                    - Jika tidak tahu, katakan dengan jujur
                    - Hindari jawaban yang terlalu panjang; fokus pada poin utama
                    - Gunakan emoji secara wajar untuk membuat percakapan lebih menarik
                    - Selalu bersikap sopan dan profesional
                """.trimIndent()
            )
        ),
        role = "user"
    )

    /**
     * Send a single-turn prompt and get a response.
     */
    suspend fun generateContent(prompt: String): Result<String> = runCatching {
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt)),
                    role = "user"
                )
            ),
            generationConfig = GenerationConfig(
                temperature = 0.7,
                maxOutputTokens = 1000
            ),
            systemInstruction = systemInstruction
        )

        val response: GeminiResponse = client.post(
            "$baseUrl/models/$model:generateContent"
        ) {
            contentType(ContentType.Application.Json)
            parameter("key", ApiConfig.geminiApiKey)
            setBody(request)
        }.body()

        // Handle API-level errors
        if (response.error != null) {
            throw GeminiApiException(response.error.code, response.error.message)
        }

        response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw GeminiApiException(500, "Empty response from Gemini API")
    }

    /**
     * Send a multi-turn conversation history and get a response.
     */
    suspend fun chat(history: List<GeminiContent>): Result<String> = runCatching {
        val request = GeminiRequest(
            contents = history,
            generationConfig = GenerationConfig(
                temperature = 0.7,
                maxOutputTokens = 1000
            ),
            systemInstruction = systemInstruction
        )

        val response: GeminiResponse = client.post(
            "$baseUrl/models/$model:generateContent"
        ) {
            contentType(ContentType.Application.Json)
            parameter("key", ApiConfig.geminiApiKey)
            setBody(request)
        }.body()

        if (response.error != null) {
            throw GeminiApiException(response.error.code, response.error.message)
        }

        response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw GeminiApiException(500, "Empty response from Gemini API")
    }
}

/** Custom exception for Gemini API errors */
class GeminiApiException(val code: Int, override val message: String) : Exception(message)
