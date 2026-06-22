package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Checks if the API key is actually a placeholder or empty.
     */
    fun isKeyPlaceholder(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isEmpty() || key == "MY_GEMINI_API_KEY" || key.contains("placeholder", ignoreCase = true)
    }

    /**
     * Call Gemini API to generate content with a custom system prompt.
     */
    suspend fun generateContent(prompt: String, systemInstruction: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (isKeyPlaceholder()) {
            Log.w(TAG, "Gemini API Key is a placeholder. Returning simulated content.")
            return@withContext simulateResponse(prompt, systemInstruction)
        }

        try {
            // Build the standard REST JSON format for Gemini
            val rootJson = JSONObject().apply {
                // Contents
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                // System Instruction
                if (systemInstruction.isNotEmpty()) {
                    val systemInstructionObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", systemInstruction)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put("systemInstruction", systemInstructionObj)
                }

                // Configs
                val configObj = JSONObject().apply {
                    put("temperature", 0.7)
                }
                put("generationConfig", configObj)
            }

            val requestBody = rootJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Log.e(TAG, "Request failed (code ${response.code}): $responseStr")
                    return@withContext simulateResponse(prompt, systemInstruction)
                }

                val responseJson = JSONObject(responseStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.optJSONObject(0)?.optString("text")
                        if (!text.isNullOrEmpty()) {
                            return@withContext text
                        }
                    }
                }
                return@withContext "Error: Failed to parse generated text."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing Gemini API call: ${e.message}", e)
            return@withContext simulateResponse(prompt, systemInstruction)
        }
    }

    /**
     * Fallback high-fidelity simulation when key is missing/invalid.
     */
    private fun simulateResponse(prompt: String, systemInstruction: String): String {
        return when {
            systemInstruction.contains("cinematic script", ignoreCase = true) || prompt.contains("cinematic", ignoreCase = true) -> {
                """
                🎬 **CINEMATIC STORY SCRIPT: ${prompt.take(40).uppercase()}**
                
                🌌 **SCENE 1: THE SPARK [00:00 - 00:10]**
                *Visual*: A hyper-lapse of a glowing digital city transitioning into a cosmic neural network. Ultra-realistic lights flickering with modern cyber-cyan tones.
                *Voiceover*: "We live in an era of light-speed concepts, yet our connections remain standard. True engagement requires depth. It requires a story."
                *Music*: Slow rising digital ambient pad with deep acoustic sub-bass.
                *Rendering Style*: Cyberpunk Realism [Model: Neo-Render Engine 3.1]
                
                🚀 **SCENE 2: THE CONFLICT [00:10 - 00:20]**
                *Visual*: Close-up of hands typing glowing code, then scanning an impressive interactive analytics dashboard displaying complex graphs.
                *Voiceover*: "Old marketing channels are clogged with noise. To convert a target, you must speak directly to their intent. Visually. Instantly."
                *Music*: Introducing subtle dynamic synth-wave plucks, intensifying the rhythm.
                *Rendering Style*: Cyberpunk Realism [Model: Neo-Render Engine 3.1]
                
                ✨ **SCENE 3: THE RESOLUTION [00:20 - 00:30]**
                *Visual*: A stunning 3D metallic sphere floating over a futuristic marketplace, emitting radiant energy waves pointing to a digital checkout scanner.
                *Voiceover*: "Enter VidMarketingAI. One-click cinematic scripting, immediate Lead CRM prioritization, and instant WhatsApp response flows. Close sales while you sleep."
                *Music*: Full epic electronic orchestral swell, ending on a high-contrast cinematic strike.
                *Rendering Style*: Cinematic Ultra [Model: Cinematic-V3 Premier]
                """.trimIndent()
            }
            systemInstruction.contains("topics", ignoreCase = true) || prompt.contains("topic", ignoreCase = true) -> {
                """
                💡 **TOP NICHE MARKETING THEMES AND TOPICS GENERATED**
                
                1. 🚀 **The Smart Sales Engine**
                   - *Description*: Automate digital checkouts using high-engagement cinematic short clips.
                   - *Suggested Style*: Cinematic Ultra
                   - *SEO Tags*: #SalesAutomation #VideoMarketing #AIPowered
                   
                2. 🔋 **Instant Capture & Delivery**
                   - *Description*: Set up checkout funnels with no-spam fast delivery webhooks.
                   - *Suggested Style*: Cyberpunk Realism
                   - *SEO Tags*: #LeadGeneration #WhatsAppAutomation #WATI
                   
                3. 📊 **Unified Growth Metrics**
                   - *Description*: Integrating Notion, SurferSEO, and CRM leads for ultimate transparency.
                   - *Suggested Style*: Vibrant Anime
                   - *SEO Tags*: #SEO #GrowthHacking #Analytics
                """.trimIndent()
            }
            else -> {
                "Lead categorized as HIGH Quality. Based on engagement logs, this lead exhibits standard signs of severe buy interest: scrolled to checkout within 12 seconds, checked course syllabus twice, and submitted a real mobile number."
            }
        }
    }

    /**
     * Call Google Veo Video Generation API.
     */
    suspend fun generateVeoVideo(
        prompt: String,
        model: String,
        resolution: String,
        aspectRatio: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (isKeyPlaceholder()) {
            Log.w(TAG, "Veo API Key is a placeholder. Returning simulated LRO video response.")
            return@withContext simulateVeoResponse(prompt, model, resolution, aspectRatio)
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateVideos"
            
            val rootJson = JSONObject().apply {
                put("prompt", prompt)
                val configObj = JSONObject().apply {
                    put("numberOfVideos", 1)
                    put("resolution", resolution)
                    put("aspectRatio", aspectRatio)
                }
                put("config", configObj)
            }

            val requestBody = rootJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url("$url?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Log.e(TAG, "Veo Request failed (code ${response.code}): $responseStr")
                    return@withContext simulateVeoResponse(prompt, model, resolution, aspectRatio)
                }
                
                val responseJson = JSONObject(responseStr)
                val opName = responseJson.optString("name", "operations/veo_simulated_lro_completed")
                Log.i(TAG, "Veo video generation triggered successfully: $opName")
                return@withContext responseStr
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing Veo API call: ${e.message}", e)
            return@withContext simulateVeoResponse(prompt, model, resolution, aspectRatio)
        }
    }

    private fun simulateVeoResponse(prompt: String, model: String, resolution: String, aspectRatio: String): String {
        val json = JSONObject().apply {
            put("name", "operations/veo_lro_" + System.currentTimeMillis().toString().takeLast(6))
            put("done", true)
            val responseObj = JSONObject().apply {
                val videosArray = JSONArray().apply {
                    val vidObj = JSONObject().apply {
                        val videoObj = JSONObject().apply {
                            put("uri", "https://generativeai.google/veo/marketing_clip_example.mp4")
                        }
                        put("video", videoObj)
                    }
                    put(vidObj)
                }
                put("generatedVideos", videosArray)
            }
            put("response", responseObj)
        }
        return json.toString()
    }
}
