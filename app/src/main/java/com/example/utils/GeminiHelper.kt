package com.example.utils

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

object GeminiHelper {
    private const val TAG = "GeminiHelper"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateResponse(
        prompt: String,
        persona: String = "مساعد ذكي لطيف وسريع الرد في تطبيق يوو (Yoo) للدردشة والمراسلة.",
        chatHistory: List<Pair<String, Boolean>> = emptyList() // Pair of message text and isFromMe
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            Log.e(TAG, "API Key not found in BuildConfig", e)
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "عذراً! مفتاح خادم الذكاء الاصطناعي (Gemini API Key) غير مهيأ حالياً في الإعدادات. يرجى إضافته عبر لوحة الأسرار (Secrets) لتفعيل الدردشة الذكية."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        try {
            val root = JSONObject()

            // Build system instruction
            val systemInstructionJson = JSONObject().apply {
                val partsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", "أنت الآن مدمج كتطبيق دردشة متكامل اسمه 'يوو' (Yoo Chat). اسمك هو '$persona'. يجب أن تتحدث وتجيب باللغة العربية بأسلوب ودود، واضح، ومناسب لوسائل التواصل الاجتماعي (شبيه بالواتساب). تجنب الردود الطويلة جداً إلا إذا طُلب منك ذلك.")
                    })
                }
                put("parts", partsArray)
            }
            root.put("systemInstruction", systemInstructionJson)

            // Build contents array (including history)
            val contentsArray = JSONArray()

            // Append historical chats
            for (chat in chatHistory.takeLast(10)) { // Limit history to last 10 turns to save tokens
                val contentObj = JSONObject().apply {
                    put("role", if (chat.second) "user" else "model")
                    val partsArr = JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", chat.first)
                        })
                    }
                    put("parts", partsArr)
                }
                contentsArray.put(contentObj)
            }

            // Append current prompt
            val currentContentObj = JSONObject().apply {
                put("role", "user")
                val partsArr = JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", prompt)
                    })
                }
                put("parts", partsArr)
            }
            contentsArray.put(currentContentObj)

            root.put("contents", contentsArray)

            // Build generation config
            val generationConfig = JSONObject().apply {
                put("temperature", 0.7)
            }
            root.put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed with code ${response.code}: $errBody")
                    return@withContext "عذراً، حدث خطأ في الاتصال بالخادم الذكي (رمز ${response.code}). يرجى المحاولة لاحقاً."
                }

                val respStr = response.body?.string() ?: ""
                val respJson = JSONObject(respStr)
                val candidates = respJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    if (contentObj != null) {
                        val partsArr = contentObj.optJSONArray("parts")
                        if (partsArr != null && partsArr.length() > 0) {
                            val text = partsArr.getJSONObject(0).optString("text")
                            if (text.isNotEmpty()) {
                                return@withContext text
                            }
                        }
                    }
                }
                return@withContext "لم نتمكن من الحصول على رد صحيح من المساعد."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating response", e)
            return@withContext "عذراً، تعذر الاتصال بمزود الذكاء الاصطناعي بسبب: ${e.localizedMessage}"
        }
    }
}
