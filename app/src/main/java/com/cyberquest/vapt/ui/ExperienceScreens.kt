package com.cyberquest.vapt.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.cyberquest.vapt.data.InterviewQuestion
import com.cyberquest.vapt.data.isConceptCard
import kotlinx.coroutines.launch
import java.util.Locale

private data class MentorMessage(val fromUser: Boolean, val text: String)

@Composable
fun CyberMentorScreen(
    questions: List<InterviewQuestion>,
    initialPrompt: String?,
    onBack: () -> Unit,
    onVoice: () -> Unit
) {
    val c = LocalCyberPalette.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val messages = remember { mutableStateListOf<MentorMessage>() }
    var draft by remember(initialPrompt) { mutableStateOf(initialPrompt.orEmpty()) }
    var sentInitial by remember { mutableStateOf(false) }

    fun answer(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        messages.add(MentorMessage(true, clean))
        val normalized = clean.lowercase()
        val conceptCards = questions.filter { it.isConceptCard() }
        val match = conceptCards.firstOrNull { normalized.contains(it.topic.lowercase()) }
            ?: conceptCards.maxByOrNull { question ->
                question.topic.lowercase().split(Regex("[^a-z0-9]+"))
                    .filter { it.length > 2 && normalized.contains(it) }.size
            }?.takeIf { q -> q.topic.lowercase().split(Regex("[^a-z0-9]+" )).any { it.length > 3 && normalized.contains(it) } }
        val response = if (match != null) {
            "${match.topic}: ${match.answer.substringBefore(" In an interview")}\n\nFor an assessment, verify the condition only within written scope and record enough evidence to support the impact. Open the matching visual lesson from Learn to practise the concept."
        } else {
            "I couldn't find a close topic match in this offline question bank. Try naming a concept such as SQL injection, CVSS, Nmap, or least privilege. For real testing, confirm written authorization and scope first."
        }
        messages.add(MentorMessage(false, response))
    }

    if (initialPrompt != null && !sentInitial) {
        sentInitial = true
        answer(initialPrompt)
        draft = ""
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("AI Cyber Mentor", "Offline question-bank tutor", onBack, trailing = {
            IconButton(onClick = onVoice) { Icon(Icons.Default.Mic, contentDescription = "Open voice learning", tint = c.neon) }
        })
        if (messages.isEmpty()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(18.dp))
                HologramOrb(size = 162.dp)
                Text("Ask. See. Understand.", color = c.text, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("This offline mentor finds concise explanations in your VAPT bank.", color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                Spacer(Modifier.height(20.dp))
                listOf("Explain SQL injection", "What does CVSS tell me?", "How do I validate a scanner finding?").forEach { prompt ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { draft = prompt; answer(prompt); draft = "" }, shape = RoundedCornerShape(15.dp), color = c.card,
                        border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
                    ) { Text(prompt, color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(13.dp)) }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = false, verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 15.dp)) {
                items(messages) { message ->
                    MentorBubble(message, onCopy = { clipboard.setText(AnnotatedString(message.text)) })
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask a VAPT question…", color = c.muted) },
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { answer(draft); draft = "" }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = c.violet, unfocusedBorderColor = c.border, cursorColor = c.neon, focusedTextColor = c.text, unfocusedTextColor = c.text)
            )
            Spacer(Modifier.width(7.dp))
            Surface(modifier = Modifier.clickable { answer(draft); draft = "" }, shape = CircleShape, color = c.primary) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Send, contentDescription = "Send question", tint = Color.White) }
            }
        }
        Text("Answers are drawn from the local question bank; no cloud AI is configured.", color = c.muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
    }
}

@Composable
private fun MentorBubble(message: MentorMessage, onCopy: () -> Unit) {
    val c = LocalCyberPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Card(
            modifier = Modifier.fillMaxWidth(if (message.fromUser) 0.84f else 0.94f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = if (message.fromUser) c.primary.copy(alpha = 0.27f) else c.card),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (message.fromUser) c.violet.copy(alpha = 0.48f) else c.border)
        ) {
            Column(Modifier.padding(13.dp)) {
                Text(if (message.fromUser) "YOU" else "CYBER MENTOR", color = if (message.fromUser) c.neon else c.pink, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Text(message.text, color = c.text, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 5.dp))
                if (!message.fromUser) {
                    TextButton(onClick = onCopy, modifier = Modifier.align(Alignment.End)) { Icon(Icons.Default.ContentCopy, null, tint = c.secondaryText, modifier = Modifier.size(14.dp)); Text("Copy", color = c.secondaryText, fontSize = 10.sp) }
                }
            }
        }
    }
}

@Composable
fun VoiceLearningScreen(lessonText: String, onBack: () -> Unit, onAskMentor: (String) -> Unit) {
    val c = LocalCyberPalette.current
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1f) }
    val tts = remember(context) {
        TextToSpeech(context) { status -> ttsReady = status == TextToSpeech.SUCCESS }
    }
    DisposableEffect(tts) {
        tts.language = Locale.US
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { speaking = true }
            override fun onDone(utteranceId: String?) { speaking = false }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { speaking = false }
        })
        onDispose { tts.stop(); tts.shutdown() }
    }

    var transcript by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }
    var voiceMessage by remember { mutableStateOf<String?>(null) }
    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { voiceMessage = "Listening…"; listening = true }
            override fun onBeginningOfSpeech() { listening = true }
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) { listening = false; voiceMessage = "Speech recognition stopped. Tap the mic to try again." }
            override fun onResults(results: Bundle?) {
                listening = false
                transcript = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                voiceMessage = if (transcript.isBlank()) "No speech was recognized. Try again." else "Ready to send your question to the mentor."
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        onDispose { recognizer?.cancel(); recognizer?.destroy() }
    }
    val requestMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecognition(recognizer, context) { message, active -> transcript = message; listening = active; voiceMessage = if (active) "Listening…" else "" }
        else voiceMessage = "Microphone permission is needed for voice questions."
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        ScreenTopBar("Voice learning", "Listen, replay, and ask aloud", onBack)
        Spacer(Modifier.height(8.dp))
        HologramOrb(Modifier.align(Alignment.CenterHorizontally), 245.dp)
        Text("Learn cybersecurity\nthrough voice", color = c.text, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 30.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("Listen to an explanation, then ask a question in your own words.", color = c.secondaryText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp))
        Spacer(Modifier.height(16.dp))
        GlowPanel {
            Column(Modifier.padding(15.dp)) {
                Text("CURRENT EXPLANATION", color = c.neon, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Text(lessonText.take(360), color = c.text, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Playback speed", color = c.secondaryText, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    listOf(0.8f, 1f, 1.2f).forEach { rate ->
                        TextButton(onClick = { speed = rate; tts.setSpeechRate(rate) }) { Text(if (speed == rate) "${rate}×" else "${rate}×", color = if (speed == rate) c.neon else c.muted, fontSize = 10.sp) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 13.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.clickable {
                if (speaking) { tts.stop(); speaking = false }
                else if (ttsReady) { tts.setSpeechRate(speed); tts.speak(lessonText, TextToSpeech.QUEUE_FLUSH, null, "cq-explanation") }
                else voiceMessage = "Text-to-speech is still starting. Try again in a moment."
            }, shape = CircleShape, color = c.card, border = androidx.compose.foundation.BorderStroke(1.dp, c.border)) { Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.VolumeUp, contentDescription = if (speaking) "Stop playback" else "Play explanation", tint = c.neon) } }
            NeonAction(if (listening) "Listening…" else "Ask by voice", onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    startRecognition(recognizer, context) { message, active -> transcript = message; listening = active; voiceMessage = if (active) "Listening…" else "" }
                } else requestMic.launch(Manifest.permission.RECORD_AUDIO)
            }, modifier = Modifier.weight(1f), icon = { Icon(Icons.Default.Mic, null) }, enabled = !listening)
        }
        if (transcript.isNotBlank()) {
            GlowPanel {
                Column(Modifier.padding(13.dp)) {
                    Text("YOUR QUESTION", color = c.neon, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(transcript, color = c.text, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                    TextButton(onClick = { onAskMentor(transcript) }, modifier = Modifier.align(Alignment.End)) { Text("Ask Cyber Mentor", color = c.violet) }
                }
            }
        }
        if (!voiceMessage.isNullOrBlank()) Text(voiceMessage!!, color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 9.dp, bottom = 18.dp))
        Spacer(Modifier.height(20.dp))
    }
}

private fun startRecognition(recognizer: SpeechRecognizer?, context: android.content.Context, update: (String, Boolean) -> Unit) {
    if (recognizer == null) { update("Speech recognition isn't available on this device.", false); return }
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
    }
    try { recognizer.startListening(intent); update("", true) }
    catch (_: Exception) { update("Couldn't start speech recognition. Check that a speech service is available.", false) }
}
