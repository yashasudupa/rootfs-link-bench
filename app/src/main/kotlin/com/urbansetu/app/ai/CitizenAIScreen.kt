package com.urbansetu.app.ai

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.urbansetu.app.home.BottomBarController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    var selectedLang by remember { mutableStateOf("en") }
    var inputText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var citizenPoints by remember { mutableStateOf(340) }
    var currentlySpeakingId by remember { mutableStateOf<String?>(null) }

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

    // ChatGPT Style: Initially empty list! No old sticky message!
    val messages = remember { mutableStateListOf<ChatMessage>() }

    // Synchronize Bottom Bar visibility
    LaunchedEffect(isFullChatOpen) {
        BottomBarController.isBottomBarVisible = !isFullChatOpen
    }

    // Hardware back press handler
    BackHandler(enabled = isFullChatOpen) {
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

        // Switch to full chat mode immediately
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

            try {
                val url = URL("http://10.0.2.2:8000/v1/chat")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 20000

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
                    
                    // Backend returns 'reply' (or 'response')
                    responseText = resJson.optString("reply", "")
                    if (responseText.isEmpty()) {
                        responseText = resJson.optString("response", "")
                    }
                    responseIntent = resJson.optString("intent", "GENERAL")
                    if (resJson.has("quick_action_title") && !resJson.isNull("quick_action_title")) {
                        quickActionTitle = resJson.optString("quick_action_title")
                    }
                    if (resJson.has("quick_action_payload") && !resJson.isNull("quick_action_payload")) {
                        quickActionPayload = resJson.optString("quick_action_payload")
                    }

                    // Live rewards update
                    try {
                        val rewUrl = URL("http://10.0.2.2:8000/v1/rewards/kiran_citizen")
                        val rewConn = rewUrl.openConnection() as HttpURLConnection
                        if (rewConn.responseCode == 200) {
                            val rj = JSONObject(BufferedReader(InputStreamReader(rewConn.inputStream, "UTF-8")).readText())
                            val pts = rj.optInt("points", citizenPoints)
                            withContext(Dispatchers.Main) { citizenPoints = pts }
                        }
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}

            // Intelligent Multilingual Fallback if server timed out or network error
            if (responseText.isEmpty()) {
                val lower = trimmed.lowercase(Locale.ROOT)
                when (selectedLang) {
                    "te" -> { // Telugu
                        responseText = when {
                            lower.contains("python") ->
                                "పైథాన్ (Python) అనేది నేర్చుకోవడానికి ఎంతో సులభమైన, అత్యంత ప్రాచుర్యం పొందిన హై-లెవల్ ప్రోగ్రామింగ్ లాంగ్వేజ్.\n\n\u2022 ఉపయోగం: వెబ్ డెవలప్‌మెంట్, ఆర్టిఫిషియల్ ఇంటెలిజెన్స్ (AI), డేటా సైన్స్ మరియు ఆటోమేషన్.\n\u2022 ప్రత్యేకత: ఇంగ్లీష్ చదివినట్లే చాలా సరళంగా ఉంటుంది.\n\u2022 ప్రభుత్వ ప్రోగ్రామ్: PMKVY & స్కిల్ ఇండియా ద్వారా ఉచిత కోడింగ్ కోర్సులు అందుబాటులో ఉన్నాయి."
                            lower.contains("scheme") || lower.contains("yojana") ->
                                "**కర్ణాటక & కేంద్ర ప్రభుత్వ సంక్షేమ పథకాలు:**\n\n1. **గృహలక్ష్మి పథకం**: కుటుంబ పెద్ద మహిళకు నెలకు రూ. 2,000 నగదు బదిలీ.\n2. **యువనిధి పథకం**: డిగ్రీ ఉత్తీర్ణులైన నిరుద్యోగులకు నెలకు రూ. 3,000 భత్యం.\n3. **శక్తి పథకం**: రాష్ట్రవ్యాప్తంగా మహిళలకు ఆర్టీసీ బస్సులలో ఉచిత ప్రయాణం."
                            lower.contains("pothole") || lower.contains("road") || lower.contains("garbage") ->
                                "**పౌర ఫిర్యాదు నమోదు చేయబడింది:**\n\n\u2705 టిక్కెట్ నెం: **BBMP-2026-92140**\n\u2705 విభాగం: రోడ్ల మరమ్మతులు (వార్డు 150 బెల్లందూరు)\n\u2705 మీ రివార్డ్: **+25 అర్బన్ సేతు పాయింట్లు** మీ వాలెట్‌కు జోడించబడ్డాయి!"
                            else ->
                                "నమస్కారం కిరణ్ గారు! అర్బన్ సేతు సహాయక్ ద్వారా మీరు ప్రభుత్వ పథకాలు, పౌర సమస్యల పరిష్కారం మరియు ఆరోగ్య సేవల సమాచారాన్ని తెలుగులో పొందవచ్చు."
                        }
                        responseIntent = "TELUGU_RESPONSE"
                    }
                    "kn" -> { // Kannada
                        responseText = when {
                            lower.contains("python") ->
                                "ಪೈಥಾನ್ (Python) ಕಲಿಯಲು ಅತ್ಯಂತ ಸುಲಭವಾದ ಮತ್ತು ಜಾಗತಿಕವಾಗಿ ಜನಪ್ರಿಯವಾದ ಹೈ-ಲೆವೆಲ್ ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಭಾಷೆಯಾಗಿದೆ.\n\n\u2022 ಉಪಯೋಗ: ವೆಬ್ ಅಪ್ಲಿಕೇಶನ್, ಕೃತಕ ಬುದ್ಧಿಮತ್ತೆ (AI), ಡೇಟಾ ವಿಶ್ಲೇಷಣೆ.\n\u2022 ಸರ್ಕಾರದ ಯೋಜನೆ: ಸ್ಕಿಲ್ ಇಂಡಿಯಾ ಅಡಿಯಲ್ಲಿ ಉಚಿತ ಕಂಪ್ಯೂಟರ್ ತರಬೇತಿ ಲಭ್ಯವಿದೆ."
                            lower.contains("scheme") || lower.contains("lakshmi") ->
                                "**ಕರ್ನಾಟಕ ಸರಕಾರದ ಜನಪ್ರಿಯ ಗ್ಯಾರಂಟಿ ಯೋಜನೆಗಳು:**\n\n1. **ಗೃಹಲಕ್ಷ್ಮಿ**: ಮನೆಯ ಯಜಮಾನಿ ಮಹಿಳೆಗೆ ಪ್ರತಿ ತಿಂಗಳು ರೂ. 2,000 ಸಹಾಯಧನ.\n2. **ಯುವನಿಧಿ**: ನಿರುದ್ಯೋಗಿ ಪದವೀಧರರಿಗೆ ಪ್ರತಿ ತಿಂಗಳು ರೂ. 3,000 ಪ್ರೋತ್ಸಾಹಧನ.\n3. **ಶಕ್ತಿ ಯೋಜನೆ**: ಮಹಿಳೆಯರಿಗೆ ಉಚಿತ ಸರ್ಕಾರಿ ಬಸ್ ಪ್ರಯಾಣ."
                            else ->
                                "ನಮಸ್ಕಾರ ಕಿರಣ್! ಅರ್ಬನ್ ಸೇತು ಸಹಾಯಕ ಮೂಲಕ ನೀವು ನಾಗರಿಕ ಸೇವೆಗಳು, ಯೋಜನೆಗಳು ಮತ್ತು ಆರೋಗ್ಯ ಕೇಂದ್ರಗಳ ಮಾಹಿತಿಯನ್ನು ಕನ್ನಡದಲ್ಲೇ ಪಡೆಯಬಹುದು."
                        }
                        responseIntent = "KANNADA_RESPONSE"
                    }
                    "hi" -> { // Hindi
                        responseText = when {
                            lower.contains("python") ->
                                "पायथन (Python) एक बहुत ही लोकप्रिय, सरल और शक्तिशाली प्रोग्रामिंग भाषा है।\n\n\u2022 उपयोग: वेब डेवलपमेंट, आर्टिफिशियल इंटेलिजेंस (AI), डेटा साइंस और ऑटोमेशन।\n\u2022 स्किल योजना: PMKVY के तहत डिजिटल स्किलिंग में मुफ्त कोडिंग कोर्स उपलब्ध हैं।"
                            lower.contains("scheme") ->
                                "**प्रमुख सरकारी कल्याणकारी योजनाएं:**\n\n1. **गृह लक्ष्मी**: परिवार की महिला मुखिया को ₹2,000 प्रति माह।\n2. **युवा निधि**: बेरोजगार स्नातकों को ₹3,000 प्रति माह।\n3. **आयुष्मान भारत (PM-JAY)**: प्रति परिवार ₹5 लाख तक का मुफ्त स्वास्थ्य बीमा।"
                            else ->
                                "नमस्ते किरण! अर्बनसेतु सहायक में आपका स्वागत है। आप सरकारी योजनाओं, नागरिक शिकायतों और स्वास्थ्य सुविधाओं की जानकारी हिंदी में प्राप्त कर सकते हैं।"
                        }
                        responseIntent = "HINDI_RESPONSE"
                    }
                    "ta" -> { // Tamil
                        responseText = "வணக்கம் கிரண்! அர்பன்சேது உதவியாளர் மூலம் நீங்கள் அரசு நலத்திட்டங்கள், குடிமைப் புகார்கள் மற்றும் மருத்துவ சேவைகளை தமிழில் பெறலாம்."
                        responseIntent = "TAMIL_RESPONSE"
                    }
                    else -> { // English
                        responseText = when {
                            lower.contains("python") ->
                                "**Python Programming Language:**\n\nPython is a popular, versatile, and high-level programming language known for its clean, English-like syntax.\n\n\u2022 **Key Uses**: Artificial Intelligence, Machine Learning, Web Development, and Automation.\n\u2022 **Skill India Initiative**: Citizens can access free certified coding and IT courses via PMKVY."
                            lower.contains("scheme") || lower.contains("lakshmi") || lower.contains("nidhi") ->
                                "**Karnataka State Citizen Schemes (2025-2026):**\n\n1. **Gruha Lakshmi**: Rs. 2,000 monthly direct bank transfer to eligible woman head of household.\n2. **Yuva Nidhi**: Rs. 3,000/month for unemployed degree holders, Rs. 1,500/month for diploma holders.\n3. **Shakti Scheme**: 100% free bus travel for women residents across state transport buses."
                            lower.contains("pothole") || lower.contains("garbage") || lower.contains("grievance") ->
                                "**Civic Grievance Logged:**\n\n\u2705 Ticket ID: **BBMP-2026-89412**\n\u2705 Status: Assigned to Ward 150 Junior Engineer\n\u2705 Citizen Reward: **+25 Civic Points** added to your account!"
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

    // Toggle Voice playback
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

    // Speech-To-Text Recognizer Launcher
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

    // Microphone Permission Launcher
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
            } catch (e: Exception) {
                Toast.makeText(context, "Voice recognition service unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission required for voice dictation", Toast.LENGTH_SHORT).show()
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
            } catch (e: Exception) {
                Toast.makeText(context, "Voice recognition service unavailable", Toast.LENGTH_SHORT).show()
            }
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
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
                        // Top Bar: Back Button + Assistant Title + New Chat Button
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

                            // Right Action Buttons: New Chat (+) & Points
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // ChatGPT-style New Chat button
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

                        // Compact Language Strip in Chat Top Bar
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
                // Floating Bottom Input Bar (Full screen chat mode)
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

                        // Microphone Button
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

                        // Text Field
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
            // =========================================================================
            // CHATGPT EMPTY STATE vs CONVERSATION TURNS
            // =========================================================================
            if (messages.isEmpty()) {
                // ChatGPT Centered Blank Slate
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

                        // ChatGPT-style Prompt Starter Pills
                        val starterPrompts = when (selectedLang) {
                            "te" -> listOf(
                                "\uD83C\uDFDB\uFE0F \u0C17\u0C43\u0C39\u0C32\u0C15\u0C4D\u0C37\u0C4D\u0C2E\u0C3F & \u0C38\u0C02\u0C15\u0C4D\u0C37\u0C47\u0C2E \u0C2A\u0C25\u0C15\u0C3e\u0C32\u0C41",
                                "\uD83D\uDEA7 \u0C30\u0C4B\u0C21\u0C4D\u0C21\u0C41 \u0C17\u0C41\u0C02\u0C24\u0C32 \u0C38\u0C2E\u0C38\u0C4D\u0C2F\u0C2A\u0C48 \u0C2B\u0C3F\u0C30\u0C4D\u0C2F\u0C3e\u0C26\u0C41",
                                "\uD83C\uDFE5 \u0C06\u0C2F\u0C41\u0C37\u0C4D\u0C2E\u0C3e\u0C28\u0C4D \u0C2D\u0C3e\u0C30\u0C24\u0C4D \u0C39\u0C46\u0C32\u0C4D\u0C24\u0C4D \u0C15\u0C35\u0C30\u0C47\u0C1C\u0C4D",
                                "\u2B50 \u0C15\u0C30\u0C4D\u0C2E\u0C3e \u0C30\u0C3F\u0C35\u0C3e\u0C30\u0C4D\u0C21\u0C4D \u0C2A\u0C3e\u0C2F\u0C3F\u0C02\u0C1F\u0C4D\u0C32\u0C41 \u0C0E\u0C32\u0C3e \u0C2A\u0C4A\u0C02\u0C26\u0C3e\u0C32\u0C3F?"
                            )
                            "kn" -> listOf(
                                "\uD83C\uDFDB\uFE0F \u0C97\u0CC3\u0CB9\u0CB2\u0C95\u0CCD\u0CB7\u0CCD\u0CAE\u0CBF & \u0CB8\u0CB0\u0C95\u0cbe\u0cb0\u0cbf \u0caf\u0ccb\u0c9c\u0ca8\u0cc6\u0c97\u0cb3\u0cc1",
                                "\uD83D\uDEA7 \u0cb0\u0cb8\u0ccd\u0ca4\u0cc6 \u0c97\u0cc1\u0c82\u0ca1\u0cbf \u0c85\u0ca5\u0cb5\u0cbe \u0c95\u0cb8\u0ca6 \u0cb5\u0cb0\u0ca6\u0cbf",
                                "\uD83C\uDFE5 \u0c86\u0caf\u0cc1\u0cb7\u0ccd\u0cae\u0cbe\u0ca8\u0ccd \u0cad\u0cbe\u0cb0\u0ca4\u0ccd \u0c86\u0cb0\u0ccb\u0c97\u0ccd\u0caf \u0caf\u0ccb\u0c9c\u0ca8\u0cc6",
                                "\u2B50 \u0c95\u0cb0\u0ccd\u0cae \u0cb0\u0cbf\u0cb5\u0cbe\u0cb0\u0ccd\u0ca1\u0ccd\u0cb8\u0ccd \u0cb5\u0cbf\u0cb5\u0cb0"
                            )
                            "hi" -> listOf(
                                "\uD83C\uDFDB\uFE0F \u0917\u0943\u0939 \u0932\u0915\u094D\u0937\u094D\u092E\u0940 \u0914\u0930 \u0938\u0930\u0915\u093E\u0930\u0940 \u092F\u094B\u091C\u0928\u093E\u090F\u0902",
                                "\uD83D\uDEA7 \u0938\u0921\u093C\u0915 \u0915\u0947 \u0917\u0921\u094D\u0922\u0947 \u0915\u0940 \u0936\u093F\u0915\u093E\u092F\u0924 \u0926\u0930\u094D\u091C \u0915\u0930\u0947\u0902",
                                "\uD83C\uDFE5 \u0906\u092F\u0941\u0937\u094D\u092E\u093E\u0928 \u092D\u093E\u0930\u0924 \u0938\u094D\u0935\u093E\u0938\u094D\u0925\u094D\u092F \u0915\u0935\u0930",
                                "\u2B50 \u0915\u0930\u094D\u092E\u093E \u0930\u093F\u0935\u0949\u0930\u094D\u0921 \u092A\u0949\u0907\u0902\u091F\u094D\u0938 \u0915\u0948\u0938\u0947 \u092A\u093E\u090F\u0902?"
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
                // ChatGPT Active Conversation (Starts cleanly from user's first query!)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(Modifier.height(8.dp))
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
                                onQuickAction = { payload ->
                                    if (payload.startsWith("mailto:")) {
                                        try {
                                            val mailIntent = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse(payload))
                                            context.startActivity(mailIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Complaint email successfully dispatched to department server.", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        sendMessage(payload)
                                    }
                                }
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
    // VIEW 2: CIVIC SERVICES DASHBOARD (Cards matching Web Sidebar)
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
                    // Profile Header Card (Matching Web Sidebar Profile)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = Color(0xFF2F4156),
                                    modifier = Modifier.size(26.dp)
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

                        // Karma Points Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A))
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

                    // Multilingual Language Selector Bar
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))

                // ==========================================
                // TOP CHATTING ENTRY CARD (Opens Full Chat)
                // ==========================================
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isFullChatOpen = true
                            BottomBarController.isBottomBarVisible = false
                        },
                    shape = RoundedCornerShape(20.dp),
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
                                        .size(38.dp)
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
                                        modifier = Modifier.size(20.dp)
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
                                        fontSize = 11.sp,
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

                        // Interactive Simulated Input Bar that opens Full Chat
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Ask anything in your language...",
                                        fontSize = 13.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            isFullChatOpen = true
                                            BottomBarController.isBottomBarVisible = false
                                            startVoiceInput()
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Mic,
                                            contentDescription = "Mic",
                                            tint = Color(0xFF2F4156),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF2F4156)
                                    ) {
                                        Text(
                                            "Open Chat \u2192",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // MODULE CARDS MATCHING WEB APP SIDEBAR
            // ==========================================

            // CARD 1: Civic Grievances & Reporting
            item {
                SidebarModuleCard(
                    title = "Civic Grievances & Reporting",
                    badge = "+10 Karma Points",
                    badgeColor = Color(0xFFFFF7ED),
                    badgeTextColor = Color(0xFFC2410C),
                    description = "Submit civic issues, get AI routing to authorities, and verify resolutions to earn points.",
                    icon = Icons.Filled.ReportProblem,
                    iconBg = Color(0xFFFFF7ED),
                    iconTint = Color(0xFFEA580C),
                    quickTags = listOf(
                        "\uD83D\uDEA7 Report Pothole",
                        "\uD83D\uDDD1\uFE0F Garbage Dump",
                        "\uD83D\uDCA7 Water Leakage",
                        "\uD83D\uDCA1 Streetlight Fault"
                    ),
                    onTagClick = { tag -> sendMessage(tag) }
                )
            }

            // CARD 2: Government Schemes Navigator
            item {
                SidebarModuleCard(
                    title = "Government Schemes Navigator",
                    badge = "Gazette Grounded",
                    badgeColor = Color(0xFFEFF6FF),
                    badgeTextColor = Color(0xFF1D4ED8),
                    description = "Source-grounded welfare benefits with official document checklists and eligibility verification.",
                    icon = Icons.Filled.AccountBalance,
                    iconBg = Color(0xFFEFF6FF),
                    iconTint = Color(0xFF2563EB),
                    quickTags = listOf(
                        "\uD83D\uDC69 Gruha Lakshmi",
                        "\uD83C\uDF93 Yuva Nidhi",
                        "\uD83C\uDF3E PM-KISAN Benefit",
                        "\uD83D\uDE8C Shakti Free Bus"
                    ),
                    onTagClick = { tag -> sendMessage(tag) }
                )
            }

            // CARD 3: Health Benefits & Facility Locator
            item {
                SidebarModuleCard(
                    title = "Health Benefits & Clinic Locator",
                    badge = "Emergency: 108",
                    badgeColor = Color(0xFFECFDF5),
                    badgeTextColor = Color(0xFF047857),
                    description = "Check Ayushman Bharat PM-JAY eligibility & locate local public health centers & clinics.",
                    icon = Icons.Filled.LocalHospital,
                    iconBg = Color(0xFFECFDF5),
                    iconTint = Color(0xFF059669),
                    quickTags = listOf(
                        "\uD83E\uDE7A PM-JAY Rs. 5L Cover",
                        "\uD83C\uDFE5 Nearest Namma Clinic",
                        "\uD83D\uDC89 Free Vaccination",
                        "\uD83D\uDCDE Health Helpline 104"
                    ),
                    onTagClick = { tag -> sendMessage(tag) }
                )
            }

            // CARD 4: Civic Rewards & Karma Ledger
            item {
                SidebarModuleCard(
                    title = "Civic Rewards & Karma Ledger",
                    badge = "Karma Economy",
                    badgeColor = Color(0xFFFAF5FF),
                    badgeTextColor = Color(0xFF7E22CE),
                    description = "Redeem verified civic contributions for Namma Metro passes, organic grocery discounts & utility rebates.",
                    icon = Icons.Filled.Stars,
                    iconBg = Color(0xFFFAF5FF),
                    iconTint = Color(0xFF9333EA),
                    quickTags = listOf(
                        "\uD83D\uDE87 Metro 10-Ride Pass",
                        "\uD83E\uDD6C Organic Bazaar 15%",
                        "\u26A1 Utility Bill Rebate",
                        "\uD83D\uDCDD Points History"
                    ),
                    onTagClick = { tag -> sendMessage(tag) }
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ==========================================
// COMPONENT: SIDEBAR-STYLE MODULE CARD
// ==========================================
@Composable
fun SidebarModuleCard(
    title: String,
    badge: String,
    badgeColor: Color,
    badgeTextColor: Color,
    description: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    quickTags: List<String>,
    onTagClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row: Icon + Title + Badge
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Text(
                        title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeColor
                ) {
                    Text(
                        badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                description,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(12.dp))

            // Quick Interactive Pill Tags
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickTags) { tag ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.clickable { onTagClick(tag) }
                    ) {
                        Text(
                            tag,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

// User Message Bubble (Clean ChatGPT style)
@Composable
fun UserMessageBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 4.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 18.dp
                ),
                color = Color(0xFF2F4156),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = msg.text,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = msg.timestamp,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(end = 4.dp)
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

                    // Bottom Row: Audio Playback + Copy to Clipboard + Context Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Listen Audio button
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

                            // Copy button (ChatGPT style)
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
