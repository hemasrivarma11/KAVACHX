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
import org.json.JSONArray
import org.json.JSONObject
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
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
import com.cyberquest.vapt.data.lessonModule
import java.util.Locale

private data class MentorMessage(val fromUser: Boolean, val text: String)
private data class MentorTask(val text: String, val complete: Boolean = false)

private fun readMentorTasks(context: android.content.Context): List<MentorTask> = runCatching {
    val raw = context.getSharedPreferences("cyberquest_mentor", 0).getString("tasks", "[]") ?: "[]"
    val json = JSONArray(raw)
    List(json.length()) { index -> json.getJSONObject(index).let { MentorTask(it.getString("text"), it.optBoolean("complete")) } }
}.getOrDefault(emptyList())

private fun writeMentorTasks(context: android.content.Context, tasks: List<MentorTask>) {
    val json = JSONArray()
    tasks.forEach { json.put(JSONObject().put("text", it.text).put("complete", it.complete)) }
    context.getSharedPreferences("cyberquest_mentor", 0).edit().putString("tasks", json.toString()).apply()
}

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
    var mode by remember { mutableStateOf("Ask") }
    var draft by remember(initialPrompt) { mutableStateOf(initialPrompt.orEmpty()) }
    var sentInitial by remember { mutableStateOf(false) }
    var autoSpeak by remember { mutableStateOf(true) }
    var ttsReady by remember { mutableStateOf(false) }
    var pendingSpeech by remember { mutableStateOf<String?>(null) }
    var tasks by remember { mutableStateOf(readMentorTasks(context)) }
    var taskDraft by remember { mutableStateOf("") }
    var timeDraft by remember { mutableStateOf("") }
    var breathing by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableStateOf("Breathe in") }
    val tts = remember(context) { TextToSpeech(context) { ttsReady = it == TextToSpeech.SUCCESS } }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    LaunchedEffect(ttsReady, pendingSpeech, autoSpeak) {
        val text = pendingSpeech
        if (autoSpeak && ttsReady && text != null) {
            pendingSpeech = null
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mentor-answer")
        } else if (!autoSpeak) {
            pendingSpeech = null
            tts.stop()
        }
    }
    LaunchedEffect(breathing) {
        if (breathing) {
            while (true) {
                breathPhase = "Breathe in slowly"
                kotlinx.coroutines.delay(4000)
                breathPhase = "Breathe out gently"
                kotlinx.coroutines.delay(6000)
            }
        } else breathPhase = "Ready when you are"
    }
    val breathAnimation = rememberInfiniteTransition(label = "breathing-guide")
    val breathScale by breathAnimation.animateFloat(
        initialValue = 0.78f, targetValue = 0.78f,
        animationSpec = infiniteRepeatable(keyframes { durationMillis = 10000; 1.08f at 4000; 0.78f at 10000 }, repeatMode = RepeatMode.Restart), label = "breath-scale"
    )

    fun speak(text: String) {
        if (!autoSpeak) return
        if (ttsReady) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mentor-answer") else pendingSpeech = text
    }

    fun addTask() {
        val clean = taskDraft.trim()
        if (clean.isNotEmpty()) {
            val scheduled = timeDraft.trim().takeIf { it.isNotEmpty() }?.let { "$it · $clean" } ?: clean
            tasks = tasks + MentorTask(scheduled)
            writeMentorTasks(context, tasks)
            taskDraft = ""
            timeDraft = ""
        }
    }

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
        val response = when {
            listOf("stress", "overwhelmed", "anxious", "tense", "panic").any(normalized::contains) ->
                "That sounds like a lot to carry right now. Let's make the next step smaller: pause for a few slow breaths, then write down just one thing that must happen next. You can use the Reset tab for a short breathing guide or Plan to turn the task into a manageable checklist. If you feel unsafe or this distress feels urgent, contact someone you trust or local professional support."
            listOf("schedule", "plan my day", "study plan", "organize", "organise", "todo", "to-do").any(normalized::contains) ->
                "Let's make a realistic plan. Pick one priority, give it a focused 25-minute block, then take a 5-minute break. Add the next two tasks in Plan, include time estimates, and leave a buffer for review. A short finished list is more useful than an overloaded schedule."
            match != null -> {
                val lesson = lessonModule(match)
                "${match.topic}\n\n${lesson.overview}\n\nMEMORY CUE\n${lesson.memory}"
            }
            else -> "I couldn't find a close topic match in this offline curriculum. Try naming a concept such as SQL injection, CVSS, Nmap, or least privilege. You can also ask for a simple study plan or use the Reset tab for a breathing pause. For real testing, confirm written authorization and scope first."
        }
        messages.add(MentorMessage(false, response))
        if (autoSpeak) speak(response)
    }

    if (initialPrompt != null && !sentInitial) {
        sentInitial = true
        answer(initialPrompt)
        draft = ""
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Cyber Mentor", "Learn · plan · reset", onBack, trailing = {
            IconButton(onClick = onVoice) { Icon(Icons.Default.Mic, contentDescription = "Open voice learning", tint = c.neon) }
        })
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Ask", "Plan", "Reset").forEach { tab ->
                FilterChip(selected = mode == tab, onClick = { mode = tab }, label = { Text(tab) }, leadingIcon = if (tab == "Reset") ({ Icon(Icons.Default.SelfImprovement, null) }) else null)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = {
                autoSpeak = !autoSpeak
                if (!autoSpeak) {
                    pendingSpeech = null
                    tts.stop()
                }
            }) { Icon(Icons.Default.VolumeUp, null, tint = if (autoSpeak) c.neon else c.muted); Text(if (autoSpeak) "Voice on" else "Voice off", color = c.secondaryText, fontSize = 10.sp) }
        }
        if (mode == "Ask" && messages.isEmpty()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(18.dp))
                HologramOrb(size = 162.dp)
                Text("Ask. See. Understand.", color = c.text, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Ask a topic, get a full explanation, and hear the answer aloud.", color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                Spacer(Modifier.height(20.dp))
                listOf("Explain SQL injection", "What does CVSS tell me?", "How do I validate a scanner finding?").forEach { prompt ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { draft = prompt; answer(prompt); draft = "" }, shape = RoundedCornerShape(15.dp), color = c.card,
                        border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
                    ) { Text(prompt, color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(13.dp)) }
                }
            }
        } else if (mode == "Ask") {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = false, verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 15.dp)) {
                items(messages) { message ->
                    MentorBubble(message, onCopy = { clipboard.setText(AnnotatedString(message.text)) }, onSpeak = { speak(message.text) })
                }
            }
        }
        if (mode == "Plan") {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
                HologramOrb(Modifier.align(Alignment.CenterHorizontally), 105.dp)
                Text("Make the next step doable", color = c.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Build a study or daily checklist. Your tasks stay on this device.", color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 13.dp))
                GlowPanel {
                    Column(Modifier.padding(12.dp)) {
                        OutlinedTextField(value = timeDraft, onValueChange = { timeDraft = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Time or duration (optional)", color = c.muted) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = c.violet, unfocusedBorderColor = c.border, focusedTextColor = c.text, unfocusedTextColor = c.text))
                        OutlinedTextField(value = taskDraft, onValueChange = { taskDraft = it }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), placeholder = { Text("Add one task", color = c.muted) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = c.violet, unfocusedBorderColor = c.border, focusedTextColor = c.text, unfocusedTextColor = c.text))
                        TextButton(onClick = ::addTask, modifier = Modifier.align(Alignment.End)) { Icon(Icons.Default.Add, null, tint = c.neon); Text("Add task", color = c.neon) }
                    }
                }
                if (tasks.isEmpty()) {
                    Surface(color = c.primary.copy(alpha = 0.10f), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("A GENTLE START", color = c.neon, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("Choose one important task, estimate the time, and add a small break after it.", color = c.secondaryText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                tasks.forEachIndexed { index, task ->
                    Surface(color = c.card, shape = RoundedCornerShape(15.dp), border = androidx.compose.foundation.BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Row(Modifier.padding(start = 8.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { val updated = tasks.toMutableList().also { it[index] = task.copy(complete = !task.complete) }; tasks = updated; writeMentorTasks(context, updated) }) { Icon(Icons.Default.CheckCircle, null, tint = if (task.complete) c.success else c.muted) }
                            Text(task.text, color = if (task.complete) c.muted else c.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { val updated = tasks.toMutableList().also { it.removeAt(index) }; tasks = updated; writeMentorTasks(context, updated) }) { Icon(Icons.Default.Delete, null, tint = c.muted) }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        if (mode == "Reset") {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Surface(shape = CircleShape, color = c.primary.copy(alpha = 0.17f), border = androidx.compose.foundation.BorderStroke(1.dp, c.border), modifier = Modifier.graphicsLayer { val scale = if (breathing) breathScale else 0.88f; scaleX = scale; scaleY = scale }) {
                    Box(Modifier.size(172.dp), contentAlignment = Alignment.Center) { Text(if (breathing) breathPhase else "Pause", color = c.neon, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                }
                Text("Give your attention a reset", color = c.text, fontWeight = FontWeight.Bold, fontSize = 21.sp, modifier = Modifier.padding(top = 23.dp))
                Text("Try a gentle breathing rhythm: breathe in as the circle grows, then breathe out as it shrinks. Stop whenever you want.", color = c.secondaryText, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 7.dp))
                NeonAction(if (breathing) "Pause reset" else "Begin breathing guide", onClick = { breathing = !breathing }, modifier = Modifier.padding(top = 18.dp), icon = { Icon(Icons.Default.SelfImprovement, null) })
                Text("This is a brief wellbeing exercise, not medical care. If you feel unsafe or in immediate danger, contact local emergency or professional support.", color = c.muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 16.dp))
            }
        }
        if (mode == "Ask") Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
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
        Text(if (mode == "Ask") "Voice uses your device's built-in text-to-speech. Mentor explanations come from the on-device curriculum." else "Your plan and wellbeing guide work offline.", color = c.muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
    }
}

@Composable
private fun MentorBubble(message: MentorMessage, onCopy: () -> Unit, onSpeak: () -> Unit) {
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
                    Row(Modifier.align(Alignment.End)) {
                        TextButton(onClick = onSpeak) { Icon(Icons.Default.VolumeUp, null, tint = c.neon, modifier = Modifier.size(15.dp)); Text("Listen", color = c.neon, fontSize = 10.sp) }
                        TextButton(onClick = onCopy) { Icon(Icons.Default.ContentCopy, null, tint = c.secondaryText, modifier = Modifier.size(14.dp)); Text("Copy", color = c.secondaryText, fontSize = 10.sp) }
                    }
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
