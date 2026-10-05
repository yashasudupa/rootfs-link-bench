package com.urbansetu.app.ai

import com.urbansetu.app.ui.theme.*

import com.urbansetu.app.home.AppLanguageManager

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import coil.compose.AsyncImage
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.urbansetu.app.home.BottomBarController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ==========================================
// GEMINI AI INTEGRATION
// ==========================================
private const val GEMINI_API_KEY = "AQ.Ab8RN6LaFssXfpnoJ6nFSWGiV_qGx5bf8ZXP_Ylgz0H9l9K-Pg"

// ==========================================
// DATA MODELS
// ==========================================
data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "assistant"
    val text: String,
    val intent: String? = null,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val quickActionTitle: String? = null,
    val quickActionPayload: String? = null
)

data class LanguageOption(
    val code: String,
    val label: String,
    val nativeLabel: String,
    val langTag: String
)

val LANGUAGES = listOf(
    LanguageOption("en", "English", "English", "en-IN"),
    LanguageOption("kn", "Kannada", "\u0C95\u0CA8\u0CCD\u0CA8\u0CA1", "kn-IN"),
    LanguageOption("hi", "Hindi", "\u0939\u093F\u0928\u094D\u0926\u0940", "hi-IN"),
    LanguageOption("ta", "Tamil", "\u0BA4\u0BAE\u0BBF\u0BB4\u0BCD", "ta-IN"),
    LanguageOption("te", "Telugu", "\u0C24\u0C46\u0C32\u0C41\u0C17\u0C41", "te-IN")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenAIScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var isFullChatOpen by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf(AppLanguageManager.currentLanguage) }
    var inputText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var citizenPoints by remember { mutableStateOf(340) }
    var currentlySpeakingId by remember { mutableStateOf<String?>(null) }

    // Dedicated Modals State
    var isReportPageOpen by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }
    var selectedReportCategory by remember { mutableStateOf("Roads & Potholes") }
    var reportLocation by remember { mutableStateOf("Near 12th Main, Ward 150, Bellandur, Bengaluru") }
    var reportDescription by remember { mutableStateOf("") }
    var hasAttachedPhoto by remember { mutableStateOf(false) }
    var submittedTicketId by remember { mutableStateOf<String?>(null) }

    var showSchemesSheet by remember { mutableStateOf(false) }
    var showHealthSheet by remember { mutableStateOf(false) }
    var showRewardsSheet by remember { mutableStateOf(false) }
    var redeemedVoucherCode by remember { mutableStateOf<String?>(null) }

    // TTS Engine for Natural Audio playback
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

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

    // ChatGPT Style: Initially empty list
    val messages = remember { mutableStateListOf<ChatMessage>() }

    // Synchronize Bottom Bar visibility
    LaunchedEffect(isFullChatOpen, isReportPageOpen) {
        BottomBarController.isBottomBarVisible = !isFullChatOpen && !isReportPageOpen
    }

    // Hardware back press handlers
    BackHandler(enabled = isReportPageOpen) {
        isReportPageOpen = false
        BottomBarController.isBottomBarVisible = true
    }

    BackHandler(enabled = isFullChatOpen && !isReportPageOpen) {
        isFullChatOpen = false
        BottomBarController.isBottomBarVisible = true
    }

    // Fetch live citizen points from backend
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val url = URL("http://10.0.2.2:8000/v1/rewards/kiran_citizen")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 3000
                conn.readTimeout = 3000
                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                    val json = JSONObject(reader.readText())
                    val pts = json.optInt("points", 340)
                    withContext(Dispatchers.Main) {
                        citizenPoints = pts
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // Core message dispatcher
    fun sendMessage(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || isGenerating) return

        // Switch to full chat mode
        isFullChatOpen = true
        BottomBarController.isBottomBarVisible = false

        messages.add(ChatMessage(sender = "user", text = trimmed))
        inputText = ""
        isGenerating = true

        scope.launch {
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }

        scope.launch(Dispatchers.IO) {
            var responseText = ""
            var responseIntent: String? = null
            var quickActionTitle: String? = null
            var quickActionPayload: String? = null

            // 1. Direct High-Intelligence Gemini 3.8 Flash API Call
            try {
                val targetLangName = when (selectedLang) {
                    "kn" -> "Kannada"
                    "hi" -> "Hindi"
                    "ta" -> "Tamil"
                    "te" -> "Telugu"
                    else -> "English"
                }

                val systemPrompt = "You are UrbanSetu Sahayak, an intelligent AI citizen assistant for India. Help citizens with any question, civic grievance, government scheme, education, business, technology, or general knowledge. Always respond accurately and fluently in the requested language ($targetLangName). Provide helpful, structured, comprehensive answers with headings and bullet points like an expert civic advisor."

                val geminiUrl = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=$GEMINI_API_KEY")
                val conn = geminiUrl.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 30000

                val payload = JSONObject().apply {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemPrompt) })
                        })
                    })
                    val contentsArray = JSONArray()
                    val validHistory = messages.filter { it.text.isNotBlank() }
                    val recent = validHistory.takeLast(6)
                    var expectedRole = "user"
                    for (m in recent) {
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
                    if (contentsArray.length() == 0 || contentsArray.getJSONObject(contentsArray.length() - 1).getString("role") != "user") {
                        contentsArray.put(JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", trimmed.ifEmpty { "Citizen Query" }) })
                            })
                        })
                    }
                    put("contents", contentsArray)
                }

                val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
                writer.write(payload.toString())
                writer.flush()
                writer.close()

                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                    val resJson = JSONObject(reader.readText())
                    val candidates = resJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val candidateContent = firstCandidate.optJSONObject("content")
                        if (candidateContent != null) {
                            val parts = candidateContent.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                responseText = parts.getJSONObject(0).optString("text", "")
                            }
                        }
                    }
                    if (responseText.isNotEmpty()) {
                        responseIntent = when (selectedLang) {
                            "kn" -> "KANNADA_AI"
                            "hi" -> "HINDI_AI"
                            "te" -> "TELUGU_AI"
                            "ta" -> "TAMIL_AI"
                            else -> "GEMINI_AI"
                        }
                        withContext(Dispatchers.Main) {
                            citizenPoints += 5
                        }
                    }
                }
            } catch (_: Exception) {}

            // 2. Secondary fallback to local backend if Gemini was unreachable
            if (responseText.isEmpty()) {
                try {
                    val url = URL("http://10.0.2.2:8000/v1/chat")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    conn.setRequestProperty("Accept", "application/json")
                    conn.doOutput = true
                    conn.connectTimeout = 8000
                    conn.readTimeout = 12000

                    val payload = JSONObject().apply {
                        put("message", trimmed)
                        put("language", selectedLang)
                        put("user_id", "kiran_citizen")
                    }

                    val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
                    writer.write(payload.toString())
                    writer.flush()
                    writer.close()

                    if (conn.responseCode == 200) {
                        val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                        val resJson = JSONObject(reader.readText())
                        responseText = resJson.optString("reply", "")
                        if (responseText.isEmpty()) {
                            responseText = resJson.optString("response", "")
                        }
                        responseIntent = resJson.optString("intent", "GENERAL")
                    }
                } catch (_: Exception) {}
            }

            // Intelligent Multilingual Fallback
            if (responseText.isEmpty()) {
                val lower = trimmed.lowercase(Locale.ROOT)
                when (selectedLang) {
                    "te" -> {
                        responseText = when {
                            lower.contains("python") ->
                                "పైథాన్ (Python) అనేది నేర్చుకోవడానికి ఎంతో సులభమైన, అత్యంత ప్రాచుర్యం పొందిన హై-లెవల్ ప్రోగ్రామింగ్ లాంగ్వేజ్.\n\n\u2022 ఉపయోగం: వెబ్ డెవలప్‌మెంట్, ఆర్టిఫిషియల్ ఇంటెలిజెన్స్ (AI), డేటా సైన్స్ మరియు ఆటోమేషన్.\n\u2022 ప్రత్యేకత: ఇంగ్లీష్ చదివినట్లే చాలా సరళంగా ఉంటుంది.\n\u2022 ప్రభుత్వ ప్రోగ్రామ్: PMKVY & స్కిల్ ఇండియా ద్వారా ఉచిత కోడింగ్ కోర్సులు అందుబాటులో ఉన్నాయి."
                            lower.contains("scheme") || lower.contains("yojana") || lower.contains("lakshmi") ->
                                "**కర్ణాటక & కేంద్ర ప్రభుత్వ సంక్షేమ పథకాలు:**\n\n1. **గృహలక్ష్మి పథకం**: కుటుంబ పెద్ద మహిళకు నెలకు రూ. 2,000 నగదు బదిలీ.\n2. **యువనిధి పథకం**: డిగ్రీ ఉత్తీర్ణులైన నిరుద్యోగులకు నెలకు రూ. 3,000 భత్యం.\n3. **శక్తి పథకం**: రాష్ట్రవ్యాప్తంగా మహిళలకు ఆర్టీసీ బస్సులలో ఉచిత ప్రయాణం."
                            lower.contains("pothole") || lower.contains("road") || lower.contains("garbage") ->
                                "**పౌర ఫిర్యాదు నమోదు చేయబడింది:**\n\n\u2705 టిక్కెట్ నెం: **BBMP-2026-92140**\n\u2705 విభాగం: రోడ్ల మరమ్మతులు (వార్డు 150 బెల్లందూరు)\n\u2705 మీ రివార్డ్: **+25 అర్బన్ సేతు పాయింట్లు** మీ వాలెట్‌కు జోడించబడ్డాయి!"
                            else ->
                                "నమస్కారం కిరణ్ గారు! అర్బన్ సేతు సహాయక్ ద్వారా మీరు ప్రభుత్వ పథకాలు, పౌర సమస్యల పరిష్కారం మరియు ఆరోగ్య సేవల సమాచారాన్ని తెలుగులో పొందవచ్చు."
                        }
                        responseIntent = "TELUGU_RESPONSE"
                    }
                    "kn" -> {
                        responseText = when {
                            lower.contains("python") ->
                                "ಪೈಥಾನ್ (Python) ಕಲಿಯಲು ಅತ್ಯಂತ ಸುಲಭವಾದ ಮತ್ತು ಜಾಗತಿಕವಾಗಿ ಜನಪ್ರಿಯವಾದ ಹೈ-ಲೆವೆಲ್ ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಭಾಷೆಯಾಗಿದೆ."
                            lower.contains("scheme") || lower.contains("lakshmi") ->
                                "**ಕರ್ನಾಟಕ ಸರಕಾರದ ಜನಪ್ರಿಯ ಗ್ಯಾರಂಟಿ ಯೋಜನೆಗಳು:**\n\n1. **ಗೃಹಲಕ್ಷ್ಮಿ**: ಮನೆಯ ಯಜಮಾನಿ ಮಹಿಳೆಗೆ ಪ್ರತಿ ತಿಂಗಳು ರೂ. 2,000 ಸಹಾಯಧನ.\n2. **ಯುವನಿಧಿ**: ನಿರುದ್ಯೋಗಿ ಪದವೀಧರರಿಗೆ ಪ್ರತಿ ತಿಂಗಳು ರೂ. 3,000 ಪ್ರೋತ್ಸಾಹಧನ."
                            else ->
                                "ನಮಸ್ಕಾರ ಕಿರಣ್! ಅರ್ಬನ್ ಸೇತು ಸಹಾಯಕ ಮೂಲಕ ನೀವು ನಾಗರಿಕ ಸೇವೆಗಳು, ಯೋಜನೆಗಳು ಮತ್ತು ಆರೋಗ್ಯ ಕೇಂದ್ರಗಳ ಮಾಹಿತಿಯನ್ನು ಕನ್ನಡದಲ್ಲೇ ಪಡೆಯಬಹುದು."
                        }
                        responseIntent = "KANNADA_RESPONSE"
                    }
                    "hi" -> {
                        responseText = when {
                            lower.contains("python") ->
                                "पायथन (Python) एक बहुत ही लोकप्रिय, सरल और शक्तिशाली प्रोग्रामिंग भाषा है।"
                            lower.contains("scheme") ->
                                "**प्रमुख सरकारी कल्याणकारी योजनाएं:**\n\n1. **गृह लक्ष्मी**: परिवार की महिला मुखिया को ₹2,000 प्रति माह।\n2. **युवा निधि**: बेरोजगार स्नातकों को ₹3,000 प्रति माह।"
                            else ->
                                "नमस्ते किरण! अर्बनसेतु सहायक में आपका स्वागत है।"
                        }
                        responseIntent = "HINDI_RESPONSE"
                    }
                    else -> {
                        responseText = when {
                            lower.contains("python") ->
                                "**Python Programming Language:**\n\nPython is a popular, versatile, and high-level programming language known for its clean syntax."
                            lower.contains("scheme") || lower.contains("lakshmi") ->
                                "**Karnataka State Citizen Schemes (2025-2026):**\n\n1. **Gruha Lakshmi**: Rs. 2,000 monthly direct bank transfer to eligible woman head of household.\n2. **Yuva Nidhi**: Rs. 3,000/month for unemployed degree holders."
                            else ->
                                "Thank you for reaching out, Kiran. You can ask about government schemes, report civic issues, find health facilities, or redeem your reward points."
                        }
                        responseIntent = "GENERAL_CIVIC"
                    }
                }
            }

            withContext(Dispatchers.Main) {
                messages.add(
                    ChatMessage(
                        sender = "assistant",
                        text = responseText,
                        intent = responseIntent,
                        quickActionTitle = quickActionTitle,
                        quickActionPayload = quickActionPayload
                    )
                )
                isGenerating = false
                scope.launch {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.size - 1)
                    }
                }
            }
        }
    }

    fun toggleSpeech(messageId: String, text: String) {
        if (currentlySpeakingId == messageId) {
            ttsInstance?.stop()
            currentlySpeakingId = null
        } else {
            ttsInstance?.stop()
            val clean = text.replace(Regex("[*#_\\-]"), "")
            ttsInstance?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, messageId)
            currentlySpeakingId = messageId
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                inputText = spoken
                sendMessage(spoken)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val langTag = LANGUAGES.firstOrNull { it.code == selectedLang }?.langTag ?: "en-IN"
            val promptText = when (selectedLang) {
                "te" -> "\u0C2E\u0C3E\u0C1F\u0C4D\u0C32\u0C3E\u0C21\u0C02\u0C21\u0C3f (Telugu)..."
                "kn" -> "\u0CAE\u0CBE\u0CA4\u0CA8\u0CBE\u0CA1\u0CBF (Kannada)..."
                "hi" -> "\u092C\u094B\u0932\u093F\u090F (Hindi)..."
                "ta" -> "\u0BAA\u0BC7\u0B9A\u0BC1\u0B99\u0BCD\u0B95\u0BB3\u0BCD (Tamil)..."
                else -> "Speak now..."
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
            }
            try {
                speechLauncher.launch(intent)
            } catch (_: Exception) {}
        }
    }

    fun startVoiceInput() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val langTag = LANGUAGES.firstOrNull { it.code == selectedLang }?.langTag ?: "en-IN"
            val promptText = when (selectedLang) {
                "te" -> "\u0C2E\u0C3E\u0C1F\u0C4D\u0C32\u0C3E\u0C21\u0C02\u0C21\u0C3f (Telugu)..."
                "kn" -> "\u0CAE\u0CBE\u0CA4\u0CA8\u0CBE\u0CA1\u0CBF (Kannada)..."
                "hi" -> "\u092C\u094B\u0932\u093F\u090F (Hindi)..."
                "ta" -> "\u0BAA\u0BC7\u0B9A\u0BC1\u0B99\u0BCD\u0B95\u0BB3\u0BCD (Tamil)..."
                else -> "Speak now..."
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
            }
            try {
                speechLauncher.launch(intent)
            } catch (_: Exception) {}
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // =========================================================================
    // VIEW 0: DEDICATED FULL-SCREEN CIVIC REPORTING PAGE (CAMERA & GALLERY)
    // =========================================================================
    if (isReportPageOpen) {
        CivicReportDedicatedScreen(
            initialCategory = selectedReportCategory,
            onBack = {
                isReportPageOpen = false
                BottomBarController.isBottomBarVisible = true
            },
            onReportSubmitted = { ptsEarned ->
                citizenPoints += ptsEarned
            }
        )
        return
    }

    // =========================================================================
    // VIEW 1: FULL IMMERSIVE CHAT VIEW (ChatGPT Layout, Bottom Bar HIDDEN)
    // =========================================================================
    if (isFullChatOpen) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color(0xFFF8FAFC),
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        isFullChatOpen = false
                                        BottomBarController.isBottomBarVisible = true
                                    }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Hub",
                                        tint = Color(0xFF2F4156)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF2F4156), Color(0xFF3C6E71))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "UrbanSetu Sahayak",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF10B981))
                                        )
                                    }
                                    Text(
                                        "Gemini 3.8 Flash \u2022 Online",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        messages.clear()
                                        ttsInstance?.stop()
                                        currentlySpeakingId = null
                                        Toast.makeText(context, "New chat started", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.AddComment,
                                        contentDescription = "New Chat",
                                        tint = Color(0xFF2F4156),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFEF3C7),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Text(
                                        "\u2B50 $citizenPoints Pts",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(LANGUAGES) { lang ->
                                val isSelected = selectedLang == lang.code
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) Color(0xFF2F4156) else Color(0xFFF1F5F9),
                                    border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.clickable {
                                        selectedLang = lang.code
                                        ttsInstance?.language = Locale.forLanguageTag(lang.langTag)
                                        Toast.makeText(context, "Language: ${lang.label}", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(
                                        lang.nativeLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "\uD83D\uDCF8 Civic Inspection Camera activated", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Outlined.PhotoCamera,
                                contentDescription = "Camera",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = { startVoiceInput() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFF1F5F9), CircleShape)
                        ) {
                            Icon(
                                Icons.Filled.Mic,
                                contentDescription = "Voice Dictation",
                                tint = Color(0xFF2F4156),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    when (selectedLang) {
                                        "te" -> "\u0C24\u0C46\u0C32\u0C41\u0C17\u0C41\u0C32\u0C4B \u0C05\u0C21\u0C17\u0C02\u0C21\u0C3f..."
                                        "kn" -> "\u0C95\u0CA8\u0CCD\u0CA8\u0CA1\u0CA6\u0CB2\u0CCD\u0CB2\u0CBF \u0C95\u0CC7\u0CB3\u0CBF..."
                                        "hi" -> "\u0939\u093F\u0902\u0926\u0940 \u092E\u0947\u0902 \u092A\u0942\u091B\u0947\u0902..."
                                        else -> "Message UrbanSetu AI..."
                                    },
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                textStyle = TextStyle(
                                    color = Color(0xFF0F172A),
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(Color(0xFF2F4156)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        val canSend = inputText.trim().isNotEmpty() && !isGenerating
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend)
                                        Brush.linearGradient(listOf(Color(0xFF2F4156), Color(0xFF3C6E71)))
                                    else
                                        SolidColor(Color(0xFFE2E8F0))
                                )
                                .clickable(enabled = canSend) {
                                    sendMessage(inputText)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.ArrowUpward,
                                contentDescription = "Send",
                                tint = if (canSend) Color.White else Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF2F4156), Color(0xFF3C6E71))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        val heading = when (selectedLang) {
                            "te" -> "\u0C08\u0C30\u0C4B\u0C1C\u0C41 \u0C28\u0C47\u0C28\u0C41 \u0C2E\u0C40\u0C15\u0C41 \u0C0E\u0C32\u0C3E \u0C38\u0C39\u0C3E\u0C2F\u0C2A\u0C21\u0C17\u0C32\u0C28\u0C41?"
                            "kn" -> "\u0C87\u0C82\u0ca6\u0cc1 \u0ca8\u0cbe\u0ca8\u0cc1 \u0ca8\u0cbf\u0cae\u0c97\u0cc6 \u0cb9\u0cc7\u0c97\u0cc6 \u0cb8\u0cb9\u0cbe\u0caf \u0cae\u0cbe\u0ca1\u0cb2\u0cbf?"
                            "hi" -> "\u0906\u091C \u092E\u0948\u0902 \u0906\u092A\u0915\u0940 \u0915\u094D\u092F\u093E \u0938\u0939\u093E\u092F\u0924\u093E \u0915\u0930 \u0938\u0915\u0924\u093E \u0939\u0942\u0901?"
                            "ta" -> "\u0B87\u0BA9\u0BCD\u0BB1\u0BC1 \u0BA8\u0BBE\u0BA9\u0BCD \u0B89\u0B99\u0BCD\u0B95\u0BB3\u0BC1\u0B95\u0BCD\u0B95\u0BC1 \u0B8E\u0BB5\u0BCD\u0BB5\u0BBE\u0BB1\u0BC1 \u0B89\u0BA4\u0BB5 \u0BAE\u0BC1\u0B9F\u0BBF\u0BAF\u0BC1\u0BAE\u0BCD?"
                            else -> "What can I help with today?"
                        }

                        Text(
                            text = heading,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "UrbanSetu Sahayak \u2022 Gemini 3.8 Intelligence",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(24.dp))

                        val starterPrompts = when (selectedLang) {
                            "te" -> listOf(
                                "\uD83C\uDFDB\uFE0F \u0C17\u0C43\u0C39\u0C32\u0C15\u0C4D\u0C37\u0C4D\u0C2E\u0C3F & \u0C38\u0C02\u0C15\u0C4D\u0C37\u0C47\u0C2E \u0C2A\u0C25\u0C15\u0C3e\u0C32\u0C41",
                                "\uD83D\uDEA7 \u0C30\u0C4B\u0C21\u0C4D\u0C21\u0C41 \u0C17\u0C41\u0C02\u0C24\u0C32 \u0C38\u0C2E\u0C38\u0C4D\u0C2F\u0C2A\u0C48 \u0C2B\u0C3F\u0C30\u0C4D\u0C2F\u0C3e\u0C26\u0C41",
                                "\uD83C\uDFE5 \u0C06\u0C2F\u0C41\u0C37\u0C4D\u0C2E\u0C3e\u0C28\u0C4D \u0C2D\u0C3e\u0C30\u0C24\u0C4D \u0C39\u0C46\u0C32\u0C4D\u0C24\u0C4D \u0C15\u0C35\u0C30\u0C47\u0C1C\u0C4D",
                                "\u2B50 \u0C15\u0C30\u0C4D\u0C2E\u0C3e \u0C30\u0C3F\u0C35\u0C3e\u0C30\u0C4D\u0C21\u0C4D \u0C2A\u0C3e\u0C2F\u0C3F\u0C02\u0C1F\u0C4D\u0C32\u0C41 \u0C0E\u0C32\u0C3E \u0C2A\u0C4A\u0C02\u0C26\u0C3e\u0C32\u0C3F?"
                            )
                            else -> listOf(
                                "\uD83C\uDFDB\uFE0F Explain Gruha Lakshmi & welfare schemes",
                                "\uD83D\uDEA7 Report a road pothole or garbage dump",
                                "\uD83C\uDFE5 Check Ayushman Bharat PM-JAY hospital cover",
                                "\u2B50 How to earn and redeem Karma reward points"
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            starterPrompts.forEach { prompt ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { sendMessage(prompt) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    shadowElevation = 1.dp
                                ) {
                                    Text(
                                        text = prompt,
                                        fontSize = 13.sp,
                                        color = Color(0xFF334155),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        // Centered TODAY Divider (Screen 4)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = UrbanCardSubtle
                            ) {
                                Text(
                                    text = "TODAY",
                                    style = UrbanMicroUppercase.copy(
                                        fontSize = 10.sp,
                                        color = UrbanTextMuted
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        if (msg.sender == "user") {
                            UserMessageBubble(msg)
                        } else {
                            AssistantMessageCard(
                                msg = msg,
                                isSpeaking = currentlySpeakingId == msg.id,
                                onToggleSpeech = { toggleSpeech(msg.id, msg.text) },
                                onCopy = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("UrbanSetu AI", msg.text)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                onQuickAction = { payload -> sendMessage(payload) }
                            )
                        }
                    }

                    if (isGenerating) {
                        item {
                            TypingIndicatorBubble()
                        }
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
        return
    }

    // =========================================================================
    // VIEW 2: CIVIC SERVICES DASHBOARD (MODERN BENTO GRID ARCHITECTURE)
    // =========================================================================
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF2F4156), Color(0xFF3C6E71))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    "Kiran Citizen",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    "Ward 150 \u2022 Bellandur, Bengaluru",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.clickable { showRewardsSheet = true }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    "\u2B50 $citizenPoints Pts",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                Text(
                                    "Karma Points",
                                    fontSize = 9.sp,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(LANGUAGES) { lang ->
                            val isSelected = selectedLang == lang.code
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) Color(0xFF2F4156) else Color(0xFFF1F5F9),
                                border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.clickable {
                                    selectedLang = lang.code
                                    ttsInstance?.language = Locale.forLanguageTag(lang.langTag)
                                    Toast.makeText(context, "Selected ${lang.label}", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        lang.nativeLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF475569)
                                    )
                                    if (isSelected) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))

                // 1. TOP CITIZEN AI CHAT ENTRY (OPENS FULL CHAT)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isFullChatOpen = true
                            BottomBarController.isBottomBarVisible = false
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF2F4156), Color(0xFF3C6E71))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column {
                                    Text(
                                        "Citizen AI Assistant",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        "Gemini 3.8 Flash \u2022 Multilingual",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                            ) {
                                Text(
                                    "\u2022 Live Engine",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        when (selectedLang) {
                                            "te" -> "\u0C24\u0C46\u0C32\u0C41\u0C17\u0C41\u0C32\u0C4B \u0C05\u0C21\u0C17\u0C02\u0C21\u0C3f..."
                                            "kn" -> "\u0C95\u0CA8\u0CCD\u0CA8\u0CA1\u0CA6\u0CB2\u0CCD\u0CB2\u0CBF \u0C95\u0CC7\u0CB3\u0CBF..."
                                            "hi" -> "\u0939\u093F\u0902\u0926\u0940 \u092E\u0947\u0902 \u092A\u0942\u091B\u0947\u0902..."
                                            else -> "Ask anything in your language..."
                                        },
                                        fontSize = 13.sp,
                                        color = Color(0xFF64748B),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            isFullChatOpen = true
                                            BottomBarController.isBottomBarVisible = false
                                            startVoiceInput()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Mic,
                                            contentDescription = "Mic",
                                            tint = Color(0xFF2F4156),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Spacer(Modifier.width(4.dp))

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF2F4156)
                                    ) {
                                        Text(
                                            "Chat \u2192",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. CIVIC GRIEVANCES HERO CARD (OPENS DEDICATED REPORT FORM!)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedReportCategory = "Roads & Potholes"
                            isReportPageOpen = true
                                        BottomBarController.isBottomBarVisible = false
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFF7ED), Color.White)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFFEDD5)
                                ) {
                                    Text(
                                        "\u26A0\uFE0F CIVIC ACTION HUB",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC2410C),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFFEF3C7)
                                ) {
                                    Text(
                                        "+10 to +25 Pts",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Report Neighborhood Grievance",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                "Geo-tagged AI photo verification for road potholes, waste dumps, broken streetlights & water leaks.",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 17.sp
                            )

                            Spacer(Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    QuickChipTag("\uD83D\uDEA7 Potholes") {
                                        selectedReportCategory = "Roads & Potholes"
                                        isReportPageOpen = true
                                        BottomBarController.isBottomBarVisible = false
                                    }
                                    QuickChipTag("\uD83D\uDDD1\uFE0F Garbage") {
                                        selectedReportCategory = "Garbage & Waste"
                                        isReportPageOpen = true
                                        BottomBarController.isBottomBarVisible = false
                                    }
                                    QuickChipTag("\uD83D\uDCA7 Water") {
                                        selectedReportCategory = "Water Leakage"
                                        isReportPageOpen = true
                                        BottomBarController.isBottomBarVisible = false
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFEA580C),
                                    modifier = Modifier.clickable {
                                        selectedReportCategory = "Roads & Potholes"
                                        isReportPageOpen = true
                                        BottomBarController.isBottomBarVisible = false
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.PhotoCamera,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Report",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. 2-COLUMN BENTO GRID: SCHEMES & HEALTH (OPENS DEDICATED SHEETS)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LEFT BENTO: Govt Schemes (OPENS SCHEMES SHEET)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showSchemesSheet = true },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFEFF6FF), Color.White)
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFDBEAFE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AccountBalance,
                                        contentDescription = "Schemes",
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "Govt Schemes",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                Text(
                                    "Gruha Lakshmi \u2022 Yuva Nidhi \u2022 PM-KISAN",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    lineHeight = 15.sp,
                                    maxLines = 2
                                )

                                Spacer(Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "View Schemes",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2563EB)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // RIGHT BENTO: Health & Emergency (OPENS HEALTH SHEET)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showHealthSheet = true },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color(0xFFD1FAE5))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFECFDF5), Color.White)
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFD1FAE5)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.LocalHospital,
                                            contentDescription = "Health",
                                            tint = Color(0xFF059669),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFEE2E8)
                                    ) {
                                        Text(
                                            "108",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFDC2626),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "Health & Clinics",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                Text(
                                    "Ayushman PM-JAY \u2022 Namma Clinic locator",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    lineHeight = 15.sp,
                                    maxLines = 2
                                )

                                Spacer(Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "Locate Care",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF059669)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. REWARDS & KARMA WALLET (OPENS REWARDS SHEET)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRewardsSheet = true },
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Color(0xFFF3E8FF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFAF5FF), Color.White)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF3E8FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Stars,
                                        contentDescription = "Rewards",
                                        tint = Color(0xFF9333EA),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Column {
                                    Text(
                                        "Karma Rewards: $citizenPoints Pts",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        "Redeem for Namma Metro passes & utility discounts",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF7E22CE)
                            ) {
                                Text(
                                    "Redeem \u2192",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // =========================================================================
    // MODAL 1: CIVIC GRIEVANCE REPORTING SHEET
    // =========================================================================
    if (showReportSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showReportSheet = false
                submittedTicketId = null
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                if (submittedTicketId != null) {
                    // Success View
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Civic Grievance Logged!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Ticket ID: $submittedTicketId",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2563EB)
                        )

                        Text(
                            "Assigned to BBMP Ward 150 Engineering Team\nSLA: 48 Hours Resolution Timeline",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A))
                        ) {
                            Text(
                                "\u2B50 +25 Karma Points added to your wallet!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                showReportSheet = false
                                submittedTicketId = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F4156)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Reporting Form
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Report a Civic Grievance",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                "Direct routing to BBMP & Ward Engineers",
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Text(
                                "+25 Pts",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                    Spacer(Modifier.height(6.dp))

                    val categories = listOf("Roads & Potholes", "Garbage & Waste", "Water Leakage", "Streetlight", "Drainage")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val isSel = selectedReportCategory == cat
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) Color(0xFFEA580C) else Color(0xFFF1F5F9),
                                modifier = Modifier.clickable { selectedReportCategory = cat }
                            ) {
                                Text(
                                    cat,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color.White else Color(0xFF475569),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text("Location / Ward", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = reportLocation,
                        onValueChange = { reportLocation = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("Description of the Issue", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = reportDescription,
                        onValueChange = { reportDescription = it },
                        placeholder = { Text("Describe the problem (e.g. 1-foot deep pothole causing vehicle hazard)...", fontSize = 12.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 4,
                        textStyle = TextStyle(fontSize = 13.sp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(14.dp))

                    // Photo Evidence Picker Button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasAttachedPhoto) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (hasAttachedPhoto) Color(0xFFA7F3D0) else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                hasAttachedPhoto = !hasAttachedPhoto
                                Toast.makeText(context, if (hasAttachedPhoto) "Photo attached with GPS coordinates" else "Photo removed", Toast.LENGTH_SHORT).show()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (hasAttachedPhoto) Icons.Filled.CheckCircle else Icons.Filled.AddAPhoto,
                                contentDescription = null,
                                tint = if (hasAttachedPhoto) Color(0xFF059669) else Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    if (hasAttachedPhoto) "Photo Attached: IMG_civic_geo.jpg" else "Attach Photo Evidence (+5 Bonus Pts)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (hasAttachedPhoto) Color(0xFF059669) else Color(0xFF334155)
                                )
                                Text(
                                    if (hasAttachedPhoto) "Geo-tag: 12.9352° N, 77.6245° E (Verified)" else "Supports JPG, PNG with camera metadata",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = {
                            val id = "BBMP-2026-" + (10000..99999).random()
                            submittedTicketId = id
                            citizenPoints += 25
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Submit Civic Report & Earn 25 Pts", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }

    // =========================================================================
    // MODAL 2: GOVERNMENT SCHEMES NAVIGATOR SHEET
    // =========================================================================
    if (showSchemesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSchemesSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Verified Government Schemes",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            "Karnataka & Central Gazette Grounding",
                            fontSize = 11.5.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEFF6FF)
                    ) {
                        Text(
                            "Official",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                val schemesList = listOf(
                    Triple(
                        "Gruha Lakshmi Scheme",
                        "Rs. 2,000/month direct bank transfer to eligible woman head of family.",
                        "Documents: Aadhaar, Ration Card, Bank Passbook"
                    ),
                    Triple(
                        "Yuva Nidhi Scheme",
                        "Rs. 3,000/month for unemployed degree holders, Rs. 1,500 for diploma holders.",
                        "Documents: Degree Certificate, Karnataka Domicile"
                    ),
                    Triple(
                        "Shakti Free Bus Travel",
                        "100% free travel in BMTC, KSRTC, NWKRTC ordinary & express buses for women.",
                        "Documents: Karnataka residence proof / ID"
                    ),
                    Triple(
                        "PM-KISAN Samman Nidhi",
                        "Rs. 6,000 per year direct income support in 3 equal installments.",
                        "Documents: Land ownership records, Aadhaar, Bank account"
                    )
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(schemesList) { (title, desc, docs) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Spacer(Modifier.height(3.dp))
                                Text(desc, fontSize = 12.sp, color = Color(0xFF475569))
                                Spacer(Modifier.height(4.dp))
                                Text(docs, fontSize = 10.5.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Medium)

                                Spacer(Modifier.height(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF2F4156),
                                    modifier = Modifier.clickable {
                                        showSchemesSheet = false
                                        sendMessage("Check eligibility and application steps for $title")
                                    }
                                ) {
                                    Text(
                                        "Ask Sahayak AI \u2192",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // =========================================================================
    // MODAL 3: HEALTH & EMERGENCY SHEET
    // =========================================================================
    if (showHealthSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHealthSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    "Health Benefits & Emergency Centers",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    "Ayushman Bharat & Public Health Centers",
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(Modifier.height(16.dp))

                // Emergency Dials
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                                context.startActivity(intent)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, Color(0xFFFECACA))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Ambulance", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                Text("Dial 108", fontSize = 11.sp, color = Color(0xFF991B1B))
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:104"))
                                context.startActivity(intent)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Health Helpline", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                Text("Dial 104", fontSize = 11.sp, color = Color(0xFFB45309))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text("Nearby Public Facilities", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                Spacer(Modifier.height(8.dp))

                val facilities = listOf(
                    Triple("Namma Clinic (Ward 150)", "Primary OPD & Free Generic Medicines \u2022 450 m away", "Open 9 AM - 4 PM"),
                    Triple("Manipal Hospital (HAL Rd)", "Ayushman Bharat PM-JAY Empanelled \u2022 1.2 km away", "24x7 Emergency"),
                    Triple("Bowring & Lady Curzon Hospital", "Govt Tertiary Care Super-speciality \u2022 3.8 km away", "24x7 Emergency")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    facilities.forEach { (name, desc, hours) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                    Text(desc, fontSize = 11.5.sp, color = Color(0xFF64748B))
                                    Text(hours, fontSize = 10.sp, color = Color(0xFF059669), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // =========================================================================
    // MODAL 4: CIVIC REWARDS & KARMA LEDGER SHEET
    // =========================================================================
    if (showRewardsSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showRewardsSheet = false
                redeemedVoucherCode = null
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    "Civic Rewards & Karma Ledger",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    "Redeem verified civic contributions for public vouchers",
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFAF5FF),
                    border = BorderStroke(1.dp, Color(0xFFE9D5FF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Available Karma Points", fontSize = 12.sp, color = Color(0xFF6B21A8))
                            Text("$citizenPoints Pts", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E22CE))
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFE9D5FF)
                        ) {
                            Text(
                                "Silver Citizen",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B21A8),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (redeemedVoucherCode != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Voucher Activated!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                            Text("Coupon Code: $redeemedVoucherCode", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF047857))
                            Text("Show this coupon at Namma Metro counters or online checkout", fontSize = 11.sp, color = Color(0xFF065F46))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Text("Available Perks to Redeem", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                Spacer(Modifier.height(8.dp))

                val perks = listOf(
                    Triple("Namma Metro 10-Ride Smartpass", 250, "METRO-10R-8942"),
                    Triple("Organic Bazaar / Green Cafe 15% Off", 120, "ORGANIC-15-2841"),
                    Triple("Bangalore One Rs. 100 Utility Credit", 300, "B1-UTIL-100-9943")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    perks.forEach { (name, cost, code) ->
                        val canRedeem = citizenPoints >= cost
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                    Text("Cost: $cost Points", fontSize = 11.sp, color = Color(0xFF7E22CE), fontWeight = FontWeight.SemiBold)
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (canRedeem) Color(0xFF7E22CE) else Color(0xFFCBD5E1),
                                    modifier = Modifier.clickable(enabled = canRedeem) {
                                        citizenPoints -= cost
                                        redeemedVoucherCode = code
                                        Toast.makeText(context, "Redeemed $name!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(
                                        "Redeem",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// Quick Chip Tag Component
@Composable
fun QuickChipTag(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFFED7AA)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF9A3412),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// User Message Bubble (Clean ChatGPT style)
@Composable
fun UserMessageBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.fillMaxWidth(0.84f)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 4.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 18.dp
                ),
                color = UrbanNavy,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = msg.text,
                    color = UrbanCard,
                    style = UrbanBody.copy(
                        fontSize = 14.sp,
                        color = UrbanCard,
                        lineHeight = 20.sp
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = msg.timestamp,
                style = UrbanMicroUppercase.copy(
                    fontSize = 10.sp,
                    color = UrbanTextMuted
                ),
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        // Arjun User Avatar
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(UrbanNavy),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "User",
                tint = UrbanCard,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// Assistant Message Card (Clean ChatGPT style with Copy & TTS)
@Composable
fun AssistantMessageCard(
    msg: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeech: () -> Unit,
    onCopy: () -> Unit,
    onQuickAction: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.96f)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 18.dp
                ),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2F4156)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "UrbanSetu Sahayak",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                        }

                        msg.intent?.let { intent ->
                            val (badgeBg, badgeFg) = when {
                                intent.contains("SCHEME") -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                                intent.contains("GRIEVANCE") -> Color(0xFFFFEDD5) to Color(0xFFC2410C)
                                intent.contains("HEALTH") -> Color(0xFFD1FAE5) to Color(0xFF047857)
                                intent.contains("REWARD") -> Color(0xFFF3E8FF) to Color(0xFF7E22CE)
                                else -> Color(0xFFF1F5F9) to Color(0xFF475569)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = badgeBg
                            ) {
                                Text(
                                    intent.replace("_", " "),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = msg.text,
                        color = Color(0xFF1E293B),
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSpeaking) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isSpeaking) Color(0xFF3B82F6) else Color(0xFFE2E8F0)),
                                modifier = Modifier.clickable { onToggleSpeech() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Voice",
                                        tint = if (isSpeaking) Color(0xFF2563EB) else Color(0xFF64748B),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (isSpeaking) "Stop Voice" else "Listen",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSpeaking) Color(0xFF2563EB) else Color(0xFF475569)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.clickable { onCopy() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Copy",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                        }

                        if (msg.quickActionTitle != null && msg.quickActionPayload != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF2F4156),
                                modifier = Modifier.clickable { onQuickAction(msg.quickActionPayload) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        msg.quickActionTitle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = msg.timestamp,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun TypingIndicatorBubble() {
    Surface(
        shape = RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 16.dp,
            bottomEnd = 16.dp,
            bottomStart = 16.dp
        ),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2F4156))
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3C6E71))
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF4A261))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Sahayak AI is thinking...",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}


// =============================================================================
// DEDICATED CIVIC REPORTING FULL SCREEN (CAMERA & GALLERY INTEGRATION)
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivicReportDedicatedScreen(
    initialCategory: String,
    onBack: () -> Unit,
    onReportSubmitted: (Int) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var locationText by remember { mutableStateOf("Near 12th Main Rd, Ward 150, Bellandur, Bengaluru") }
    var descriptionText by remember { mutableStateOf("") }
    var selectedSeverity by remember { mutableStateOf("Moderate") }

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            capturedBitmap = null
            Toast.makeText(context, "Evidence selected from gallery", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            selectedImageUri = null
            Toast.makeText(context, "Live photo captured via camera", Toast.LENGTH_SHORT).show()
        }
    }

    var isSubmitted by remember { mutableStateOf(false) }
    var generatedTicketId by remember { mutableStateOf("") }
    val hasPhoto = (capturedBitmap != null || selectedImageUri != null)
    val pointsAwarded = if (hasPhoto) 30 else 25

    val categories = listOf(
        "Roads & Potholes" to "\uD83D\uDEA7",
        "Garbage & Waste" to "\uD83D\uDDD1\uFE0F",
        "Water Leakage" to "\uD83D\uDCA7",
        "Streetlight" to "\uD83D\uDCA1",
        "Clogged Drainage" to "\uD83C\uDF0A",
        "Other Hazard" to "\u26A0\uFE0F"
    )

    val quickDescriptions = listOf(
        "Deep pothole on main road causing skids",
        "Overflowing garbage dump on pedestrian sidewalk",
        "Broken pipeline leaking drinking water",
        "Streetlight completely broken / dark street",
        "Clogged drain overflowing after rain"
    )

    if (isSubmitted) {
        Scaffold(
            containerColor = Color(0xFFF8FAFC)
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Success",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Text(
                            text = "Grievance Registered!",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        Text(
                            text = "Your civic report has been dispatched to BBMP Ward Engineers.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ticket ID", fontSize = 12.sp, color = Color(0xFF64748B))
                                    Text(generatedTicketId, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Category", fontSize = 12.sp, color = Color(0xFF64748B))
                                    Text(selectedCategory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Assigned To", fontSize = 12.sp, color = Color(0xFF64748B))
                                    Text("Ward 150 Engineering Team", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Resolution SLA", fontSize = 12.sp, color = Color(0xFF64748B))
                                    Text("Within 48 Hours", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEA580C))
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("\u2B50", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+$pointsAwarded Karma Points added to wallet!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }

                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F4156))
                        ) {
                            Text("Done \u2022 Return to Civic Hub", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF2F4156)
                            )
                        }
                        Column {
                            Text(
                                text = "Report Grievance",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "BBMP Ward 150 \u2022 Bellandur",
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("\u2B50", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+$pointsAwarded Pts",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 1: PHOTO EVIDENCE WITH DEDICATED CAMERA & GALLERY CARDS
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Photo Evidence",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Camera or Gallery photo adds +5 Bonus Karma Pts",
                                fontSize = 11.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        if (hasPhoto) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Attached",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF16A34A)
                                    )
                                }
                            }
                        }
                    }

                    if (!hasPhoto) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Camera Button
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFF7ED),
                                border = BorderStroke(1.5.dp, Color(0xFFFFEDD5)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { cameraLauncher.launch(null) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEA580C)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoCamera,
                                            contentDescription = "Camera",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Text(
                                        text = "Take Photo",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFFEA580C)
                                    )
                                    Text(
                                        text = "Live camera snap",
                                        fontSize = 11.sp,
                                        color = Color(0xFF9A3412)
                                    )
                                }
                            }

                            // Gallery Button
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.5.dp, Color(0xFFDBEAFE)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { galleryLauncher.launch("image/*") }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2563EB)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoLibrary,
                                            contentDescription = "Gallery",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Text(
                                        text = "From Gallery",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFF2563EB)
                                    )
                                    Text(
                                        text = "Upload saved image",
                                        fontSize = 11.sp,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }
                        }
                    } else {
                        // Display preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                        ) {
                            if (capturedBitmap != null) {
                                Image(
                                    bitmap = capturedBitmap!!.asImageBitmap(),
                                    contentDescription = "Captured Evidence",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (selectedImageUri != null) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Gallery Evidence",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            IconButton(
                                onClick = {
                                    capturedBitmap = null
                                    selectedImageUri = null
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(32.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove Photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF22C55E),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Geo-Tagged Evidence (+5 Pts)",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { cameraLauncher.launch(null) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retake Photo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                color = Color(0xFFF8FAFC),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { galleryLauncher.launch("image/*") }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Color(0xFF334155), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Change (Gallery)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: CATEGORY SELECTION
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Category",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (chunk in categories.chunked(2)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for ((cat, icon) in chunk) {
                                    val isSelected = selectedCategory == cat
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) Color(0xFFEA580C) else Color(0xFFF1F5F9),
                                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedCategory = cat }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(icon, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = cat,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else Color(0xFF334155),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 3: LOCATION DETAILS
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Incident Location",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFDBEAFE)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("GPS Verified", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = locationText,
                        onValueChange = { locationText = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFFEA580C))
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFEA580C),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )
                }
            }

            // SECTION 4: ISSUE DESCRIPTION & QUICK TAGS
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Description",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    OutlinedTextField(
                        value = descriptionText,
                        onValueChange = { descriptionText = it },
                        placeholder = {
                            Text(
                                "Describe the issue in detail (e.g. 2-feet pothole causing skids)...",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(105.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFEA580C),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )

                    Text(
                        text = "Quick Suggestion Prompts:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quickDescriptions) { prompt ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.clickable {
                                    descriptionText = prompt
                                }
                            ) {
                                Text(
                                    text = prompt,
                                    fontSize = 11.sp,
                                    color = Color(0xFF475569),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 5: SEVERITY SELECTION
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Severity / Urgency",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val severities = listOf("Low", "Moderate", "Critical")
                        for (sev in severities) {
                            val isSel = selectedSeverity == sev
                            val primaryColor = when (sev) {
                                "Low" -> Color(0xFF16A34A)
                                "Critical" -> Color(0xFFDC2626)
                                else -> Color(0xFFEA580C)
                            }
                            val bgColor = when (sev) {
                                "Low" -> Color(0xFFDCFCE7)
                                "Critical" -> Color(0xFFFEE2E2)
                                else -> Color(0xFFFFF7ED)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) primaryColor else bgColor,
                                border = if (isSel) null else BorderStroke(1.dp, primaryColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedSeverity = sev }
                            ) {
                                Text(
                                    text = sev,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else primaryColor,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // SUBMIT BUTTON
            Button(
                onClick = {
                    val randomNum = (10000..99999).random()
                    generatedTicketId = "BBMP-2026-$randomNum"
                    isSubmitted = true
                    onReportSubmitted(pointsAwarded)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                elevation = ButtonDefaults.buttonElevation(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Submit Grievance & Claim +$pointsAwarded Pts",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
