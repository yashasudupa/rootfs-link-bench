package com.urbansetu.app.ai

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.urbansetu.app.home.AppLanguageManager
import com.urbansetu.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private const val GEMINI_API_KEY = "AQ.Ab8RN6LaFssXfpnoJ6nFSWGiV_qGx5bf8ZXP_Ylgz0H9l9K-Pg"

// ============================================================
// SCREEN 4: AI CHAT (PERSISTENT IN-APP CHAT WITH GEMINI AI)
// ============================================================
@Composable
fun AIChatScreen(
    initialPrompt: String? = null,
    onClearInitialPrompt: () -> Unit = {},
    onBack: () -> Unit,
    onOpenCamera: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var currentlySpeakingId by remember { mutableStateOf<String?>(null) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    var attachedPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Chat-specific language independent of app language
    var chatLanguageCode by remember { mutableStateOf(AppLanguageManager.currentLanguage) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    val chatLanguages = listOf(
        Pair("en", "English"),
        Pair("kn", "ಕನ್ನಡ (Kannada)"),
        Pair("hi", "हिन्दी (Hindi)"),
        Pair("ta", "தமிழ் (Tamil)"),
        Pair("te", "తెలుగు (Telugu)"),
        Pair("ml", "മലയാളം (Malayalam)")
    )

    // Ensure chat messages are initialized from local storage
    LaunchedEffect(Unit) {
        ChatHistoryManager.initIfNeeded(context)
        if (ChatHistoryManager.messages.isNotEmpty()) {
            listState.scrollToItem(ChatHistoryManager.messages.size - 1)
        }
    }

    // Voice recognition launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!spoken.isNullOrEmpty()) {
                inputText = spoken[0]
            }
        }
    }

    // Audio recording permission launcher
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, chatLanguageCode)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to UrbanSetu AI...")
            }
            try {
                speechLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Voice input not available", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            attachedPhoto = bitmap
            Toast.makeText(context, "Photo captured!", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission needed to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInstance?.language = Locale.forLanguageTag("en-IN")
            }
        }
        ttsInstance = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun sendMessage(query: String) {
        val trimmed = query.trim()
        val currentPhoto = attachedPhoto
        if (trimmed.isEmpty() && currentPhoto == null) return
        if (isGenerating) return

        val userMessage = ChatMessageItem(
            sender = "user",
            text = if (trimmed.isEmpty()) "Attached Photo Evidence" else trimmed,
            photoBitmap = currentPhoto
        )
        ChatHistoryManager.addMessage(userMessage, context)
        inputText = ""
        attachedPhoto = null
        isGenerating = true

        // Live assistant bubble for ChatGPT-style thinking and typewriter streaming
        val assistantId = java.util.UUID.randomUUID().toString()
        ChatHistoryManager.addMessage(
            ChatMessageItem(
                id = assistantId,
                sender = "assistant",
                text = ""
            )
        )

        scope.launch {
            if (ChatHistoryManager.messages.isNotEmpty()) {
                listState.animateScrollToItem(ChatHistoryManager.messages.size - 1)
            }
        }

        scope.launch(Dispatchers.IO) {
            var responseText = ""
            val detections = mutableListOf<DetectionCard>()
            var followUpText: String? = null

            val lower = trimmed.lowercase(Locale.ROOT)
            if (lower.contains("street") || lower.contains("light") || lower.contains("lamp") || lower.contains("ದೀಪ") || lower.contains("लाइट")) {
                detections.add(DetectionCard("💡", "Broken Streetlight"))
            }
            if (lower.contains("garbage") || lower.contains("dump") || lower.contains("waste") || lower.contains("ಕಸ") || lower.contains("कचरा")) {
                detections.add(DetectionCard("🗑️", "Illegal Garbage Dumping"))
            }
            if (lower.contains("pothole") || lower.contains("road") || lower.contains("ಗುಂಡಿ") || lower.contains("गड्ढा")) {
                detections.add(DetectionCard("🕳️", "Pothole / Road Hazard"))
            }
            if (lower.contains("water") || lower.contains("leak") || lower.contains("ನೀರು") || lower.contains("पानी")) {
                detections.add(DetectionCard("💧", "Water / Drainage Leakage"))
            }

            try {
                val targetLangName = when (chatLanguageCode) {
                    "kn" -> "Kannada"
                    "hi" -> "Hindi"
                    "ta" -> "Tamil"
                    "te" -> "Telugu"
                    "ml" -> "Malayalam"
                    else -> "English"
                }

                val systemPrompt = "You are UrbanSetu Sahayak, an intelligent AI citizen assistant for India. Help citizens with any question, civic grievance, government scheme, education, business, technology, or general knowledge. Always respond accurately, naturally, and fluently in the requested language ($targetLangName). Provide helpful, structured, comprehensive answers with clear bullet points and steps."

                val geminiUrl = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=$GEMINI_API_KEY")
                val conn = geminiUrl.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 30000

                // Build contents strictly adhering to Gemini multi-turn format:
                // 1. Exclude the current placeholder assistant message and any empty items
                // 2. Alternate user and model turns
                // 3. Ensure the last turn is role: user containing the current query
                val contentsArray = JSONArray()
                val validHistory = ChatHistoryManager.messages.filter {
                    it.id != assistantId && it.text.isNotBlank()
                }
                val recentHistory = validHistory.takeLast(8)

                var expectedRole = "user"
                for (m in recentHistory) {
                    val role = if (m.sender == "user") "user" else "model"
                    if (role == expectedRole) {
                        contentsArray.put(JSONObject().apply {
                            put("role", role)
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", m.text) })
                            })
                        })
                        expectedRole = if (role == "user") "model" else "user"
                    }
                }

                // If contentsArray is empty or ends with model, append user query
                if (contentsArray.length() == 0 || contentsArray.getJSONObject(contentsArray.length() - 1).getString("role") != "user") {
                    contentsArray.put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", trimmed.ifEmpty { "Attached Photo Evidence" }) })
                        })
                    })
                }

                val payload = JSONObject().apply {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemPrompt) })
                        })
                    })
                    put("contents", contentsArray)
                }

                val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
                writer.write(payload.toString())
                writer.flush()
                writer.close()

                val responseCode = conn.responseCode
                if (responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                    val resJson = JSONObject(reader.readText())
                    val candidates = resJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val candidateContent = firstCandidate.optJSONObject("content")
                        if (candidateContent != null) {
                            val parts = candidateContent.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                val sb = StringBuilder()
                                for (p in 0 until parts.length()) {
                                    val t = parts.getJSONObject(p).optString("text", "")
                                    if (t.isNotEmpty()) {
                                        sb.append(t)
                                    }
                                }
                                responseText = sb.toString()
                            }
                        }
                    }
                } else {
                    val err = conn.errorStream?.bufferedReader()?.readText()
                    android.util.Log.e("UrbanSetuAI", "Gemini API HTTP $responseCode: $err")
                }
            } catch (e: Exception) {
                android.util.Log.e("UrbanSetuAI", "Error contacting Gemini: " + e.message, e)
            }

            if (responseText.isEmpty()) {
                responseText = when (chatLanguageCode) {
                    "kn" -> "ಕ್ಷಮಿಸಿ, ಸಂಪರ್ಕ ಸಾಧಿಸಲು ಸಾಧ್ಯವಾಗುತ್ತಿಲ್ಲ. ದಯವಿಟ್ಟು ನಿಮ್ಮ ಇಂಟರ್ನೆಟ್ ಸಂಪರ್ಕವನ್ನು ಪರಿಶೀಲಿಸಿ."
                    "hi" -> "क्षमा करें, सर्वर से संपर्क नहीं हो पाया। कृपया अपना इंटरनेट कनेक्शन जांचें।"
                    "ta" -> "மன்னிக்கவும், சேவையகத்தை தொடர்பு கொள்ள முடியவில்லை. தயவுசெய்து இணைய இணைப்பை சரிபார்க்கவும்."
                    "te" -> "క్షమించండి, సర్వర్‌ను సంప్రదించలేకపోయాము. దయచేసి ఇంటర్నెట్ కనెక్షన్‌ను తనిఖీ చేయండి."
                    "ml" -> "ക്ഷമിക്കണം, സെർവറുമായി ബന്ധപ്പെടാൻ കഴിഞ്ഞില്ല. ഇന്റർനെറ്റ് കണക്ഷൻ പരിശോധിക്കുക."
                    else -> "I could not reach the server right now. Please check your internet connection and try again."
                }
            }

            if (detections.isNotEmpty()) {
                followUpText = "Would you like to pin this issue on the map or attach a photo for BBMP inspection?"
            }

            // ChatGPT typewriter streaming: reveals tokens smoothly word-by-word
            val tokens = responseText.split(Regex("(?<=\\s)|(?<=\\n)"))
            var accumulated = ""
            for (i in tokens.indices) {
                accumulated += tokens[i]
                val currentAcc = accumulated
                withContext(Dispatchers.Main) {
                    ChatHistoryManager.updateStreaming(assistantId, currentAcc)
                    if (i % 3 == 0 && ChatHistoryManager.messages.isNotEmpty()) {
                        listState.scrollToItem(ChatHistoryManager.messages.size - 1)
                    }
                }
                delay(12)
            }

            withContext(Dispatchers.Main) {
                ChatHistoryManager.finishMessage(
                    id = assistantId,
                    text = responseText,
                    detections = detections,
                    followUp = followUpText,
                    context = context
                )
                isGenerating = false
                if (ChatHistoryManager.messages.isNotEmpty()) {
                    listState.animateScrollToItem(ChatHistoryManager.messages.size - 1)
                }
            }
        }
    }

    fun toggleSpeech(id: String, text: String) {
        if (currentlySpeakingId == id) {
            ttsInstance?.stop()
            currentlySpeakingId = null
        } else {
            ttsInstance?.stop()
            val clean = text.replace(Regex("[-*#_]"), "")
            ttsInstance?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, id)
            currentlySpeakingId = id
        }
    }

    // Auto-ask incoming prompt from Welfare / Home messenger
    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            val q = initialPrompt
            onClearInitialPrompt()
            ChatHistoryManager.initIfNeeded(context)
            delay(150)
            sendMessage(q)
        }
    }

    // Dialog for clearing conversation history
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = {
                Text(
                    text = "Clear Chat History?",
                    style = UrbanCardTitle.copy(fontSize = 17.sp)
                )
            },
            text = {
                Text(
                    text = "This will erase past conversations stored on this device and start a fresh chat.",
                    style = UrbanBody.copy(fontSize = 13.5.sp, color = UrbanTextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ChatHistoryManager.clearChat(context, chatLanguageCode)
                        showClearConfirm = false
                        Toast.makeText(context, "Chat history cleared", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Clear", color = UrbanRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = UrbanTextPrimary)
                }
            },
            containerColor = UrbanCard,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = UrbanSurface,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = UrbanTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(UrbanTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = UrbanCard,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(
                                "UrbanSetu AI",
                                style = UrbanCardTitle.copy(fontSize = 15.sp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(UrbanMint)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "ACTIVE NOW",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 8.5.sp,
                                        color = UrbanMint,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Chat Language Selector Pill
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { showLanguageMenu = true },
                                shape = RoundedCornerShape(20.dp),
                                color = UrbanNavy,
                                border = BorderStroke(1.dp, UrbanTeal.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = "Chat Language",
                                        tint = UrbanTeal,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    val displayTitle = chatLanguages.firstOrNull { it.first == chatLanguageCode }?.second?.split(" ")?.firstOrNull() ?: "English"
                                    Text(
                                        text = displayTitle,
                                        style = UrbanBodyBold.copy(fontSize = 11.5.sp, color = UrbanCard)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = UrbanCard,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showLanguageMenu,
                                onDismissRequest = { showLanguageMenu = false }
                            ) {
                                chatLanguages.forEach { (code, name) ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = name,
                                                style = UrbanBodyBold.copy(
                                                    fontSize = 13.sp,
                                                    color = if (code == chatLanguageCode) UrbanTeal else UrbanTextPrimary
                                                )
                                            )
                                        },
                                        onClick = {
                                            chatLanguageCode = code
                                            showLanguageMenu = false
                                            Toast.makeText(context, "AI chat language: $name", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Clear Chat / New Chat Icon Button
                        IconButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Clear History",
                                tint = UrbanTextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = UrbanCard,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Attached photo chip preview above input
                    if (attachedPhoto != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(UrbanSurface)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    bitmap = attachedPhoto!!.asImageBitmap(),
                                    contentDescription = "Attached photo",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Photo attached for inspection",
                                    style = UrbanBodyBold.copy(fontSize = 12.sp, color = UrbanNavy)
                                )
                            }
                            IconButton(
                                onClick = { attachedPhoto = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = UrbanTextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Camera Button: opens camera directly
                        IconButton(
                            onClick = {
                                val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    cameraLauncher.launch(null)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(UrbanSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Camera",
                                tint = UrbanTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        // Text input field with Voice Mic button inside
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            color = UrbanSurface,
                            border = BorderStroke(1.dp, UrbanBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (inputText.isEmpty()) {
                                        Text(
                                            text = "Ask anything or describe issue...",
                                            style = UrbanBody.copy(color = UrbanTextMuted, fontSize = 13.5.sp)
                                        )
                                    }
                                    BasicTextField(
                                        value = inputText,
                                        onValueChange = { inputText = it },
                                        textStyle = UrbanBody.copy(color = UrbanTextPrimary, fontSize = 13.5.sp),
                                        cursorBrush = SolidColor(UrbanTeal),
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(onSend = {
                                            sendMessage(inputText)
                                        })
                                    )
                                }

                                // Interactive Voice Mic button
                                IconButton(
                                    onClick = {
                                        val hasAudioPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (hasAudioPerm) {
                                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, chatLanguageCode)
                                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to UrbanSetu AI...")
                                            }
                                            try {
                                                speechLauncher.launch(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Voice input not supported", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice Input",
                                        tint = UrbanTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        val canSend = (inputText.trim().isNotEmpty() || attachedPhoto != null) && !isGenerating
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (canSend) UrbanNavy else UrbanNavy.copy(alpha = 0.35f))
                                .clickable(enabled = canSend) {
                                    sendMessage(inputText)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = UrbanCard,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = UrbanCard,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(ChatHistoryManager.messages, key = { it.id }) { msg ->
                val isUser = msg.sender == "user"

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        color = if (isUser) UrbanNavy else UrbanCard,
                        border = if (isUser) null else BorderStroke(1.dp, UrbanBorder),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // If user attached photo, display thumbnail
                            if (msg.photoBitmap != null) {
                                Image(
                                    bitmap = msg.photoBitmap.asImageBitmap(),
                                    contentDescription = "Uploaded evidence",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(8.dp))
                            }

                            if (msg.text.isEmpty() && !isUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(13.dp),
                                        color = UrbanTeal,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Thinking...",
                                        style = UrbanBodyBold.copy(fontSize = 12.5.sp, color = UrbanTeal)
                                    )
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = UrbanBody.copy(
                                        color = if (isUser) UrbanCard else UrbanTextPrimary,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg.timestamp,
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 9.sp,
                                        color = if (isUser) UrbanCard.copy(alpha = 0.6f) else UrbanTextMuted
                                    )
                                )

                                if (!isUser && msg.text.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { toggleSpeech(msg.id, msg.text) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (currentlySpeakingId == msg.id) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                                contentDescription = "Read aloud",
                                                tint = UrbanTeal,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Spacer(Modifier.width(4.dp))

                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("UrbanSetu", msg.text)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy",
                                                tint = UrbanTextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Multi-issue detections
                    if (msg.detections.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            msg.detections.forEach { d ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = UrbanTealLight,
                                    border = BorderStroke(1.dp, UrbanTeal.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable { onOpenCamera() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(d.icon, fontSize = 13.sp)
                                        Spacer(Modifier.width(4.dp))
                                        Text(d.title, style = UrbanBodyBold.copy(fontSize = 11.sp, color = UrbanTealDark))
                                    }
                                }
                            }
                        }
                    }

                    // Follow-up prompt card
                    if (msg.followUp != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UrbanCard,
                            border = BorderStroke(1.dp, UrbanBorder),
                            modifier = Modifier
                                .clickable { onOpenCamera() }
                                .padding(vertical = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PinDrop, contentDescription = null, tint = UrbanRed, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    msg.followUp,
                                    style = UrbanBody.copy(fontSize = 11.5.sp, color = UrbanTextPrimary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
