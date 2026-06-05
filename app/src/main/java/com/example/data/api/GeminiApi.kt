package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import android.util.Log
import kotlinx.coroutines.delay
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// --- Gemini API Contracts ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val responseSchema: ResponseSchema? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class ResponseSchema(
    val type: String,
    val description: String? = null,
    val properties: Map<String, SchemaProperty>? = null,
    val items: ResponseSchema? = null,
    val required: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class SchemaProperty(
    val type: String,
    val description: String? = null,
    val enum: List<String>? = null,
    val items: ResponseSchema? = null,
    val properties: Map<String, SchemaProperty>? = null,
    val required: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Retrofit Endpoint Definitions ---

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Network client singleton ---

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun executeWithRetry(
        model: String,
        apiKey: String,
        request: GenerateContentRequest,
        maxRetries: Int = 3,
        autoRepair: Boolean = true,
        onHealed: ((String) -> Unit)? = null
    ): GenerateContentResponse {
        var lastException: Exception? = null
        var currentModel = model
        var attempt = 0

        while (attempt <= maxRetries) {
            try {
                return service.generateContent(currentModel, apiKey, request)
            } catch (e: HttpException) {
                lastException = e
                val code = e.code()
                if (autoRepair && (code == 429 || code == 503 || code == 502 || code == 504 || code == 500)) {
                    val errorName = when (code) {
                        429 -> "Rate Limit (429)"
                        503 -> "Service Temporarily Unavailable (503)"
                        502 -> "Bad Gateway (502)"
                        504 -> "Gateway Timeout (504)"
                        else -> "Internal Grid Error (500)"
                    }
                    
                    if (currentModel == "gemini-3.1-pro-preview") {
                        val msg = "Auto-Heal: Resolved $errorName on Pro brain. Redirecting cargo to stable Standard Brain (gemini-3.5-flash)..."
                        Log.w("GeminiApi", msg)
                        onHealed?.invoke(msg)
                        currentModel = "gemini-3.5-flash"
                        // Retry immediately with standard model
                        continue
                    }

                    val delayTime = when (attempt) {
                        0 -> 1200L
                        1 -> 2500L
                        2 -> 4500L
                        else -> 6000L
                    }
                    val msg = "Auto-Heal: Caught $errorName on $currentModel. Backoff healing initialized. Retrying in ${delayTime}ms (Attempt ${attempt + 1}/$maxRetries)..."
                    Log.w("GeminiApi", msg)
                    onHealed?.invoke(msg)
                    delay(delayTime)
                    attempt++
                } else if (!autoRepair && code == 429) {
                    // Standard flow for when repair is off, only retry on 429
                    val delayTime = 2000L
                    delay(delayTime)
                    attempt++
                } else {
                    throw e
                }
            } catch (e: Exception) {
                lastException = e
                if (autoRepair) {
                    val delayTime = 1000L * (attempt + 1)
                    val msg = "Auto-Heal: Caught network/protocol fault (${e.javaClass.simpleName}). Self-repair routing active. Retrying in ${delayTime}ms..."
                    Log.w("GeminiApi", msg)
                    onHealed?.invoke(msg)
                    delay(delayTime)
                    attempt++
                } else {
                    val delayTime = 1000L * (attempt + 1)
                    delay(delayTime)
                    attempt++
                }
            }
        }
        throw lastException ?: IllegalStateException("Request failed after $maxRetries attempts due to repeated service incidents.")
    }
}

// --- Target JSON structure we receive from Gemini ---

@JsonClass(generateAdapter = true)
data class GeneratedPlanResponse(
    val title: String,
    val description: String,
    val complexity: String,
    val timeRequirement: String,
    val budgetRequirement: String,
    val skillsNeeded: String,
    val riskFactors: String,
    val healthScore: Int,
    val successProbability: Int,
    val productivityScore: Int,
    val deadline: String,
    val estimatedCompletionDate: String,
    val phases: List<GeneratedPhase>,
    val tasks: List<GeneratedTask>,
    val resources: List<GeneratedResource>,
    val costs: List<GeneratedCost>,
    val recommendations: List<GeneratedRecommendation>
)

@JsonClass(generateAdapter = true)
data class GeneratedPhase(
    val name: String,
    val description: String
)

@JsonClass(generateAdapter = true)
data class GeneratedTask(
    val title: String,
    val description: String,
    val estimatedTime: String,
    val difficulty: String,
    val priority: String
)

@JsonClass(generateAdapter = true)
data class GeneratedResource(
    val title: String,
    val url: String,
    val type: String
)

@JsonClass(generateAdapter = true)
data class GeneratedCost(
    val item: String,
    val cost: String
)

@JsonClass(generateAdapter = true)
data class GeneratedRecommendation(
    val text: String,
    val type: String
)
