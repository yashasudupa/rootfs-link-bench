package com.urbansetu.app.ai

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateListOf
import com.urbansetu.app.home.AppLanguageManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DetectionCard(
    val icon: String,
    val title: String
)

data class ChatMessageItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "assistant"
    val text: String,
    val photoBitmap: Bitmap? = null,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val detections: List<DetectionCard> = emptyList(),
    val followUp: String? = null
)

object ChatHistoryManager {
    val messages = mutableStateListOf<ChatMessageItem>()
    private var isInitialized = false

    fun initIfNeeded(context: Context) {
        if (!isInitialized) {
            isInitialized = true
            loadFromStorage(context)
        }
    }

    private fun getStorageFile(context: Context): File {
        return File(context.filesDir, "urbansetu_chat_history.json")
    }

    fun getGreetingForLang(langCode: String): String {
        return when (langCode) {
            "kn" -> "ನಮಸ್ಕಾರ! ನಾನು ಅರ್ಬನ್ ಸೇತು AI ಸಹಾಯಕ. ನಿಮ್ಮ ನಗರ ಸಮಸ್ಯೆಗಳು ಅಥವಾ ಪ್ರಶ್ನೆಗಳನ್ನು ಕೇಳಿ."
            "hi" -> "नमस्ते! मैं अर्बन सेतु AI सहायक हूँ। शहर की समस्याओं या योजनाओं के बारे में कुछ भी पूछें।"
            "ta" -> "வணக்கம்! நான் அர்பன் சேது AI உதவியாளர். உங்கள் நகர பிரச்சினைகள் பற்றி கேளுங்கள்."
            "te" -> "నమస్కారం! నేను అర్బన్ సేతు AI సహాయకుడిని. మీ సమస్యల గురించి అడగండి."
            "ml" -> "നമസ്കാരം! ഞാൻ അർബൻ സേതു AI സഹായിയാണ്. നഗര പ്രശ്നങ്ങളെക്കുറിച്ച് ചോദിക്കാം."
            else -> "Hello! I'm your UrbanSetu AI Civic Assistant. How can I help you build a better city today? Ask me anything about civic issues, government schemes, or city intelligence."
        }
    }

    fun loadFromStorage(context: Context) {
        try {
            val file = getStorageFile(context)
            if (file.exists()) {
                val jsonStr = file.readText(Charsets.UTF_8)
                val jsonArr = JSONArray(jsonStr)
                messages.clear()
                for (i in 0 until jsonArr.length()) {
                    val obj = jsonArr.getJSONObject(i)
                    val id = obj.optString("id", java.util.UUID.randomUUID().toString())
                    val sender = obj.optString("sender", "assistant")
                    val text = obj.optString("text", "")
                    val timestamp = obj.optString("timestamp", SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()))
                    val followUp = if (obj.has("followUp") && !obj.isNull("followUp")) obj.optString("followUp", "") else null

                    val detectionsList = mutableListOf<DetectionCard>()
                    val detArray = obj.optJSONArray("detections")
                    if (detArray != null) {
                        for (d in 0 until detArray.length()) {
                            val dObj = detArray.getJSONObject(d)
                            detectionsList.add(
                                DetectionCard(
                                    icon = dObj.optString("icon", ""),
                                    title = dObj.optString("title", "")
                                )
                            )
                        }
                    }

                    if (text.isNotBlank()) {
                        messages.add(
                            ChatMessageItem(
                                id = id,
                                sender = sender,
                                text = text,
                                timestamp = timestamp,
                                detections = detectionsList,
                                followUp = if (followUp.isNullOrBlank()) null else followUp
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatHistoryManager", "Error reading chat history", e)
        }

        if (messages.isEmpty()) {
            messages.add(
                ChatMessageItem(
                    sender = "assistant",
                    text = getGreetingForLang(AppLanguageManager.currentLanguage),
                    timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                )
            )
        }
    }

    fun saveToStorage(context: Context) {
        try {
            val file = getStorageFile(context)
            val jsonArr = JSONArray()
            for (msg in messages) {
                if (msg.text.isNotBlank()) {
                    val obj = JSONObject().apply {
                        put("id", msg.id)
                        put("sender", msg.sender)
                        put("text", msg.text)
                        put("timestamp", msg.timestamp)
                        if (msg.followUp != null) put("followUp", msg.followUp)
                        if (msg.detections.isNotEmpty()) {
                            val detArray = JSONArray()
                            for (d in msg.detections) {
                                detArray.put(JSONObject().apply {
                                    put("icon", d.icon)
                                    put("title", d.title)
                                })
                            }
                            put("detections", detArray)
                        }
                    }
                    jsonArr.put(obj)
                }
            }
            file.writeText(jsonArr.toString(), Charsets.UTF_8)
        } catch (e: Exception) {
            android.util.Log.e("ChatHistoryManager", "Error writing chat history", e)
        }
    }

    fun addMessage(item: ChatMessageItem, context: Context? = null) {
        messages.add(item)
        if (context != null && item.text.isNotBlank()) {
            saveToStorage(context)
        }
    }

    fun updateStreaming(id: String, text: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx != -1) {
            messages[idx] = messages[idx].copy(text = text)
        }
    }

    fun finishMessage(
        id: String,
        text: String,
        detections: List<DetectionCard> = emptyList(),
        followUp: String? = null,
        context: Context? = null
    ) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx != -1) {
            messages[idx] = messages[idx].copy(
                text = text,
                detections = detections,
                followUp = followUp
            )
            if (context != null) {
                saveToStorage(context)
            }
        }
    }

    fun clearChat(context: Context, langCode: String) {
        messages.clear()
        messages.add(
            ChatMessageItem(
                sender = "assistant",
                text = getGreetingForLang(langCode),
                timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            )
        )
        saveToStorage(context)
    }
}
