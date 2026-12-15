package com.cyberquest.vapt.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Movie
import android.net.Uri
import android.os.SystemClock
import android.view.View
import android.widget.VideoView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberquest.vapt.data.InterviewQuestion
import com.cyberquest.vapt.data.lessonModule
import com.cyberquest.vapt.data.LearningProgress
import com.cyberquest.vapt.data.LocalProfile
import com.cyberquest.vapt.data.VisualStage
import com.cyberquest.vapt.data.isConceptCard
import com.cyberquest.vapt.data.memoryHook

@Composable
fun HomeDashboard(
    profile: LocalProfile,
    progress: LearningProgress,
    categories: List<String>,
    totalTopics: Int,
    onLearn: () -> Unit,
    onPractice: () -> Unit,
    onCards: () -> Unit,
    onNotes: () -> Unit,
    onMentor: () -> Unit,
    onVoice: () -> Unit,
    onProfile: () -> Unit
) {
    val c = LocalCyberPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp)) {
        TopBrandHeader(profile.name, onMenu = onProfile, onProfile = onProfile)
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(5.dp))
            Text("YOUR CYBERSECURITY PATH", color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Spacer(Modifier.height(5.dp))
            Text("Master cybersecurity,\nsmarter.", color = c.text, fontSize = 29.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
            Text("Learn one idea at a time. See it. Recall it. Use it.", color = c.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
            Spacer(Modifier.height(16.dp))
            GlowPanel {
                Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TODAY'S SIGNAL", color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(if (progress.challengeComplete) "Daily quest complete" else "One lesson keeps your streak alive", color = c.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (progress.challengeComplete) "+20 XP earned today" else "Finish a guided lesson to earn 20 XP", color = c.secondaryText, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = c.pink, modifier = Modifier.size(27.dp))
                        Text("${progress.streak} day${if (progress.streak == 1) "" else "s"}", color = c.neon, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(13.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("${progress.xp}", "TOTAL XP", Icons.Default.Star, Modifier.weight(1f))
                MiniStat("${progress.completedTopics.size}/$totalTopics", "TOPICS LEARNED", Icons.Default.School, Modifier.weight(1f))
            }
            SectionLabel("Your learning studio")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Interactive Learn", "See each idea unfold", { Icon(Icons.Default.Psychology, null, tint = c.neon) }, onLearn, Modifier.weight(1f), c.violet)
                FeatureTile("Practice + Quiz", "Try a category challenge", { Icon(Icons.Default.Quiz, null, tint = c.pink) }, onPractice, Modifier.weight(1f), c.pink)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Flashcards", "Recall it, then review", { Icon(Icons.Default.School, null, tint = c.violet) }, onCards, Modifier.weight(1f), c.primary)
                FeatureTile("Cyber Mentor", "Ask the offline tutor", { Icon(Icons.Default.Lightbulb, null, tint = c.neon) }, onMentor, Modifier.weight(1f), c.neon)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Voice Learning", "Listen and ask aloud", { Icon(Icons.Default.PlayArrow, null, tint = c.pink) }, onVoice, Modifier.weight(1f), c.pink)
                FeatureTile("Study Notes", "Make revision sheets", { Icon(Icons.Default.Lightbulb, null, tint = c.violet) }, onNotes, Modifier.weight(1f), c.violet)
            }

            SectionLabel("Keep your momentum")
            GlowPanel {
                Column(Modifier.padding(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (progress.lastTopic != null) "Continue: ${progress.lastTopic}" else "Start your first topic", color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${categories.size} categories · $totalTopics guided concepts", color = c.secondaryText, fontSize = 11.sp)
                        }
                        IconButton(onClick = onLearn) { Icon(Icons.Default.ArrowForward, contentDescription = "Continue learning", tint = c.neon) }
                    }
                    LinearProgressIndicator(
                        progress = { if (totalTopics == 0) 0f else progress.completedTopics.size.toFloat() / totalTopics },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = c.neon,
                        trackColor = c.elevated
                    )
                    Text("${progress.completedTopics.size} of $totalTopics topics completed", color = c.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }
            if (progress.lastTopic != null) {
                Text("RECENTLY STUDIED", modifier = Modifier.padding(top = 17.dp, bottom = 6.dp), color = c.muted, fontSize = 10.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                Text(progress.lastTopic, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(14.dp))
            NeonAction("Start learning", onLearn, icon = { Icon(Icons.Default.ArrowForward, null) })
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    val c = LocalCyberPalette.current
    Surface(modifier = modifier, color = c.card, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, c.border)) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = c.neon, modifier = Modifier.size(21.dp))
            Column(Modifier.padding(start = 9.dp)) {
                Text(value, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(label, color = c.muted, fontSize = 9.sp, letterSpacing = 0.7.sp)
            }
        }
    }
}

@Composable
fun LearningCategoriesScreen(categories: List<String>, concepts: List<InterviewQuestion>, completed: Set<String>, onBack: () -> Unit, onCategory: (String) -> Unit) {
    val c = LocalCyberPalette.current
    var search by remember { mutableStateOf("") }
    val categoryCounts = remember(concepts) { concepts.filter { it.isConceptCard() }.groupingBy { it.category }.eachCount() }
    val visible = categories.filter { search.isBlank() || it.contains(search, true) }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Learning roadmap", "13 paths · ${concepts.count { it.isConceptCard() }} visual lessons", onBack)
        OutlinedTextField(
            value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Find a security topic", color = c.muted) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = c.violet) },
            singleLine = true, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = c.violet, unfocusedBorderColor = c.border, cursorColor = c.neon,
                focusedTextColor = c.text, unfocusedTextColor = c.text, focusedLabelColor = c.neon
            )
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(visible) { category ->
                val group = concepts.filter { it.category == category && it.isConceptCard() }
                val done = group.count { it.topic in completed }
                CategoryRoadmapCard(category, group.size, done) { onCategory(category) }
            }
        }
    }
}

@Composable
private fun CategoryRoadmapCard(category: String, total: Int, done: Int, onClick: () -> Unit) {
    val c = LocalCyberPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).animateContentSize(),
        shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.card), border = BorderStroke(1.dp, c.border)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(15.dp), color = c.primary.copy(alpha = 0.16f), border = BorderStroke(1.dp, c.primary.copy(alpha = 0.30f))) {
                Box(Modifier.size(45.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Security, null, tint = c.neon) }
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(category, color = c.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("$total concepts · $done learned", color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(7.dp))
                LinearProgressIndicator(progress = { if (total == 0) 0f else done.toFloat() / total }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = c.violet, trackColor = c.elevated)
            }
            Icon(Icons.Default.ChevronRight, null, tint = c.muted)
        }
    }
}

@Composable
private fun CategoryStoryVideo(category: String, topicCount: Int) {
    val c = LocalCyberPalette.current
    val videoId = when (category) {
        "Cloud & Containers" -> com.cyberquest.vapt.R.raw.cloud_containers
        "Cryptography & AppSec" -> com.cyberquest.vapt.R.raw.cryptography_appsec
        "Mobile Security" -> com.cyberquest.vapt.R.raw.mobile_security
        "Networking & Infrastructure" -> com.cyberquest.vapt.R.raw.networking_infrastructure
        "Reconnaissance & OSINT" -> com.cyberquest.vapt.R.raw.reconnaissance_osint
        "Reporting & Risk" -> com.cyberquest.vapt.R.raw.reporting_risk
        "Security Engineering" -> com.cyberquest.vapt.R.raw.security_engineering
        "Systems & Endpoint Security" -> com.cyberquest.vapt.R.raw.systems_endpoint_security
        "Threats & Response" -> com.cyberquest.vapt.R.raw.threats_response
        "Tools & Scanning" -> com.cyberquest.vapt.R.raw.tools_scanning
        "VAPT Foundations" -> com.cyberquest.vapt.R.raw.vapt_foundations
        "Web & API Security" -> com.cyberquest.vapt.R.raw.web_api_security
        "Wireless Security" -> com.cyberquest.vapt.R.raw.wireless_security
        else -> return
    }
    var player by remember(category) { mutableStateOf<VideoView?>(null) }
    var playing by remember(category) { mutableStateOf(false) }
    DisposableEffect(player) {
        onDispose { player?.stopPlayback() }
    }
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.card), border = BorderStroke(1.dp, c.border)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("🎬  CATEGORY STORY", color = c.neon, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text("All $topicCount topics · one animated overview", color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
                }
                TextButton(onClick = { player?.let { if (playing) it.pause() else it.start() }; playing = !playing }) {
                    Text(if (playing) "Pause" else "Play", color = c.neon)
                }
            }
            AndroidView(
                factory = { context ->
                    VideoView(context).also { view ->
                        player = view
                        view.setVideoURI(Uri.parse("android.resource://${context.packageName}/$videoId"))
                        view.setOnPreparedListener { media -> media.isLooping = true; media.start(); playing = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp))
            )
        }
    }
}

@Composable
fun CategoryDetailScreen(category: String, topics: List<InterviewQuestion>, completed: Set<String>, onBack: () -> Unit, onLesson: (InterviewQuestion) -> Unit, onPractice: () -> Unit, onQuiz: () -> Unit) {
    val c = LocalCyberPalette.current
    val concepts = topics.filter { it.category == category && it.isConceptCard() }
    val doneCount = concepts.count { it.topic in completed }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(category, "$doneCount of ${concepts.size} concepts learned", onBack)
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, top = 10.dp, end = 18.dp, bottom = 25.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { CategoryStoryVideo(category, concepts.size) }
            if (doneCount >= 3 && doneCount % 3 == 0) {
                item {
                    GlowPanel {
                        Column(Modifier.padding(16.dp)) {
                            Text("CHECKPOINT UNLOCKED", color = c.neon, fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                            Text("You have finished $doneCount lessons. Lock in what you learned.", color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 11.dp)) {
                                TextButton(onClick = onPractice) { Text("Practice", color = c.neon) }
                                TextButton(onClick = onQuiz) { Text("Take quiz", color = c.pink) }
                            }
                        }
                    }
                }
            }
            item {
                GlowPanel {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("A guided path, one idea at a time", fontWeight = FontWeight.Bold, color = c.text, fontSize = 15.sp)
                            Text("Each lesson has a visual, a memory hook, and a safe practice check.", color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        HologramOrb(size = 76.dp)
                    }
                }
            }
            items(concepts) { concept ->
                TopicRoadmapCard(concept, isDone = concept.topic in completed) { onLesson(concept) }
            }
        }
    }
}

@Composable
private fun TopicRoadmapCard(question: InterviewQuestion, isDone: Boolean, onClick: () -> Unit) {
    val c = LocalCyberPalette.current
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = c.card), border = BorderStroke(1.dp, c.border)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = if (isDone) c.success.copy(alpha = 0.14f) else c.primary.copy(alpha = 0.16f)) {
                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    if (isDone) Icon(Icons.Default.CheckCircle, null, tint = c.success, modifier = Modifier.size(20.dp)) else Text(question.id.toString().padStart(2, '0'), color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                Text(question.topic, color = c.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(question.answer.substringBefore(" In an interview").take(92), color = c.secondaryText, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            }
            Icon(Icons.Default.PlayArrow, null, tint = c.violet)
        }
    }
}

@Composable
fun GuidedLessonScreen(question: InterviewQuestion, conceptQuestions: List<InterviewQuestion>, step: Int, onStep: (Int) -> Unit, onBack: () -> Unit, onComplete: () -> Unit) {
    val c = LocalCyberPalette.current
    val module = remember(question.category, question.topic, question.answer) { lessonModule(question) }
    val progress by animateFloatAsState(1f, label = "lesson-progress")
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(question.topic, "Quick lesson", onBack)
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(5.dp).clip(CircleShape), color = c.neon, trackColor = c.elevated)
        AnimatedContent(targetState = question.topic, modifier = Modifier.weight(1f), label = "lesson-step") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp)) {
                BiteSizedLesson(question.topic, module.overview)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeonAction("Complete lesson · +20 XP", onClick = onComplete, modifier = Modifier.fillMaxWidth(), icon = { Icon(Icons.Default.CheckCircle, null) })
        }
    }
}

@Composable
private fun LessonEyebrow(text: String) {
    val c = LocalCyberPalette.current
    Text(text, color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(bottom = 7.dp))
}

@Composable
private fun BiteSizedLesson(topic: String, explanation: String) {
    val c = LocalCyberPalette.current
    val card = remember(topic, explanation) { simpleLesson(topic, explanation).firstOrNull().orEmpty() }
    Column(Modifier.fillMaxSize()) {
        LessonEyebrow("QUICK EXPLANATION ✨")
        Text(topic, color = c.text, fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
        Text("The idea in simple words", color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 15.dp))
        GlowPanel {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(topicEmoji(topic), fontSize = 31.sp)
                topicGif(topic)?.let { LessonGif(it, topic) }
                Text(card, color = c.text, fontSize = 18.sp, lineHeight = 27.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
private fun LessonGif(asset: String, topic: String) {
    AndroidView(
        factory = { context -> LessonGifView(context, asset).apply { contentDescription = "Animated ${topic.lowercase()} illustration" } },
        modifier = Modifier.fillMaxWidth().height(125.dp).padding(top = 10.dp)
    )
}

private class LessonGifView(context: Context, asset: String) : View(context) {
    private val movie = context.assets.open("learning_gifs/$asset").use(Movie::decodeStream)
    private val startTime = SystemClock.uptimeMillis()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val gif = movie ?: return
        if (gif.width() <= 0 || gif.height() <= 0 || width <= 0 || height <= 0) return
        val scale = minOf(width.toFloat() / gif.width(), height.toFloat() / gif.height())
        val left = (width - gif.width() * scale) / 2f
        val top = (height - gif.height() * scale) / 2f
        val duration = gif.duration().takeIf { it > 0 } ?: 1000
        gif.setTime(((SystemClock.uptimeMillis() - startTime) % duration).toInt())
        canvas.save()
        canvas.translate(left, top)
        canvas.scale(scale, scale)
        gif.draw(canvas, 0f, 0f)
        canvas.restore()
        postInvalidateOnAnimation()
    }
}

private fun topicGif(topic: String): String? {
    val name = topic.lowercase()
    return when {
        listOf("sql injection", "xss", "csrf", "idor", "ssrf", "command injection", "path traversal", "xxe", "clickjacking", "api", "web").any(name::contains) -> "web_flow.gif"
        listOf("phish", "social engineering", "spear phishing").any(name::contains) -> "phishing_check.gif"
        listOf("password", "credential", "authentication", "session", "mfa").any(name::contains) -> "account_lock.gif"
        listOf("network", "nmap", "port", "dns", "vpn", "wireless", "packet", "firewall").any(name::contains) -> "network_path.gif"
        else -> null
    }
}

private fun topicEmoji(topic: String): String {
    val name = topic.lowercase()
    return when {
        "sql" in name || "database" in name -> "🗃️"
        "xss" in name || "web" in name || "http" in name || "api" in name -> "🌐"
        "phish" in name || "social engineering" in name -> "🎣"
        "password" in name || "credential" in name || "authentication" in name -> "🔑"
        "encrypt" in name || "crypto" in name || "tls" in name || "certificate" in name -> "🔐"
        "network" in name || "nmap" in name || "dns" in name || "packet" in name -> "📡"
        "cloud" in name || "container" in name || "kubernetes" in name -> "☁️"
        "mobile" in name || "android" in name -> "📱"
        "malware" in name || "ransomware" in name || "incident" in name -> "🚨"
        "firewall" in name || "waf" in name || "security" in name -> "🛡️"
        "risk" in name || "cvss" in name || "severity" in name -> "⚖️"
        "scan" in name || "recon" in name || "osint" in name -> "🔎"
        "backup" in name || "recovery" in name -> "💾"
        else -> "💡"
    }
}

@Composable
private fun TopicStoryCards(title: String, emoji: String, text: String, defense: Boolean = false, memory: Boolean = false) {
    val c = LocalCyberPalette.current
    Column(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
        LessonEyebrow(if (defense) "YOUR SHIELD" else if (memory) "MEMORY TRICK" else "SPOT THE DIFFERENCE")
        Text("$emoji  $title", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(if (defense) "Simple things that help." else if (memory) "A tiny shortcut for your brain." else "Here is how this idea is different." , color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
        var open by remember(text) { mutableStateOf(false) }
        GlowPanel {
            Column(Modifier.fillMaxWidth().clickable { open = !open }.padding(18.dp).animateContentSize()) {
                Icon(if (defense) Icons.Default.Shield else if (memory) Icons.Default.Favorite else Icons.Default.AutoAwesome, null, tint = if (memory) c.pink else c.neon, modifier = Modifier.size(30.dp))
                Text(if (open) text else text.take(170).substringBeforeLast(' ').plus(if (text.length > 170) "…" else ""), color = c.text, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.padding(top = 12.dp))
                Text(if (open) "You got it! 💬" else "Tap to read the rest 👆", color = c.violet, fontSize = 11.sp, modifier = Modifier.padding(top = 14.dp))
            }
        }
    }
}

private fun simpleLesson(topic: String, detail: String): List<String> = when {
    topic.contains("SQL injection", true) -> listOf("SQL injection is when an app accidentally treats your typed words like part of a database command.", "Imagine asking a librarian for one book, but your note changes the whole search rule. The app must keep your words separate from its instructions.")
    topic.contains("XSS", true) || topic.contains("cross-site scripting", true) -> listOf("XSS is when a website mistakes someone’s text for instructions and runs it in another visitor’s browser.", "Imagine a notice board where a note should be read, but the board follows the note as a command. Safe websites show the note as text.")
    topic.equals("CSRF", true) -> listOf("CSRF tricks a signed-in browser into doing an action the person did not mean to do.", "You are logged into a shop. A sneaky page tries to make your browser change your delivery address. The shop should ask for proof that you meant to do it.")
    topic.equals("IDOR", true) || topic.contains("broken access control", true) -> listOf("This is when an app checks that you are signed in, but forgets to check that you are allowed to see this particular item.", "A library card lets you borrow books, but it does not let you open someone else’s locker. The app must check permission for every item.")
    topic.contains("phishing", true) -> listOf("Phishing is a fake message pretending to be someone you trust, hoping you will click, share a password, or send money.", "If a message says ‘urgent, pay now,’ pause and call the person using a number you already know. Don’t trust the number in the message.")
    topic.contains("ransomware", true) -> listOf("Ransomware is harmful software that locks files or computers and demands money to unlock them.", "It’s like someone putting a padlock on your school project. Safe backups are spare copies, and adults should help isolate the infected computer.")
    topic.contains("SSRF", true) -> listOf("SSRF is when an app is tricked into fetching a web address chosen by someone else.", "A receptionist should only deliver mail to approved rooms. An app should also check where it is allowed to connect.")
    topic.contains("path traversal", true) -> listOf("Path traversal is when a file request sneaks outside the folder it is supposed to use.", "A classroom key should open the classroom, not every room in the school. The app must keep file requests inside the allowed folder.")
    topic.contains("command injection", true) -> listOf("Command injection is when an app accidentally treats typed text as a command for the computer.", "A robot should follow its fixed instructions, not let a visitor secretly add new ones. The app should avoid building commands from raw text.")
    topic.contains("buffer overflow", true) -> listOf("A buffer overflow happens when a program tries to put more information into a small space than it can hold.", "Like pouring a big jug into a tiny cup: the spill can damage things nearby. Programs should check the size before copying.")
    topic.contains("password hashing", true) -> listOf("Password hashing turns a password into a scrambled check value, so the app does not keep the real password.", "It’s like checking a secret handshake without writing the secret on the classroom wall. A slow, trusted hash makes guessing harder.")
    topic.contains("least privilege", true) -> listOf("Least privilege means giving each person or app only the access it needs, and no extra keys.", "A class helper gets the classroom key, not the key to the whole school. Fewer keys mean less damage if one goes missing.")
    else -> listOf(detail.replace("untrusted input", "text from a user").replace("application", "app").replace("unauthorized", "not allowed").replace("authentication", "sign-in check").replace("authorization", "permission check").replace("vulnerability", "security weakness").replace("mitigation", "protection").take(250), "Think of $topic as one small part of a bigger system. Find where it starts, what it can affect, and which simple safety check keeps it in the right place.")
}

private fun plainVariants(topic: String, text: String, definition: String): String = when {
    topic.contains("SQL injection", true) -> "Think of a database question with a blank for a name. The unsafe kind joins the name into the instructions. The safe kind keeps the name in its own box. That small difference is the whole attack."
    topic.contains("reflected XSS", true) -> "Reflected: the unsafe text comes back in the very same page. The visitor usually has to open a crafted link."
    topic.contains("stored XSS", true) -> "Stored: the unsafe text is saved, then shown to people later—like a bad comment appearing every time someone opens a page."
    topic.contains("DOM-based XSS", true) -> "DOM-based: the browser page itself handles the text unsafely. The server may never see the bad part."
    topic.contains("CSRF", true) -> "This is different from stealing a password: the person is already signed in. The trick is making their browser send an action they did not choose."
    topic.contains("IDOR", true) || topic.contains("access control", true) -> "Signing in answers ‘who are you?’ Permission checks answer ‘may you open THIS record?’ The second check is the one that was missed."
    topic.contains("SSRF", true) -> "The unusual part: the app makes the web request, not the visitor. That can let a visitor reach places the app's server can see."
    topic.contains("path traversal", true) -> "This is a file path escaping its allowed folder. It is not the same as simply asking for a file the app already makes public."
    topic.contains("command injection", true) -> "The app is meant to run one fixed computer command. The flaw lets typed text change that command. It is different from SQL injection because it targets the operating system, not a database."
    topic.contains("XXE", true) -> "XXE is a special XML problem: the document can ask the app to fetch another file or address while it is being read."
    topic.contains("session hijacking", true) -> "Session hijacking steals an already-open pass. Password guessing tries to get in; hijacking reuses a pass that already works."
    topic.contains("open redirect", true) -> "The link starts at a trusted website, then secretly sends the visitor somewhere else. It tricks trust in the link, not the sign-in system itself."
    topic.contains("clickjacking", true) -> "The person really clicks, but a hidden page is placed under the button they can see. Unlike phishing, the trick is the invisible layout."
    topic.contains("dictionary attack", true) -> "A dictionary attack tries common passwords from a list. Brute force tries many combinations; credential stuffing reuses passwords leaked from other sites."
    topic.contains("DDoS", true) || topic.contains("denial", true) -> "A DoS comes from one source; a DDoS uses many devices. Both try to make a service too busy for real visitors."
    topic.contains("spear phishing", true) -> "Regular phishing is sent widely. Spear phishing is tailored to one person. Text-message phishing uses SMS."
    topic.contains("XSS", true) || topic.contains("cross-site scripting", true) -> "There are three common versions: reflected (comes back right away), stored (saved and shown later), and DOM-based (the browser page itself mishandles the text). Same mistake; different place it happens."
    topic.contains("phishing", true) -> "Regular phishing is sent widely. Spear phishing is tailored for one person. Text-message phishing uses SMS. In all cases, check requests through a separate trusted contact."
    topic.contains("password", true) || topic.contains("brute", true) -> "Brute force tries many guesses. A dictionary attack tries common passwords. Credential stuffing tries passwords leaked from other sites. Unique passwords help against all three."
    topic.contains("denial", true) || topic.contains("DDoS", true) -> "One kind floods the network; another tires out a service with lots of work. Both make a site slow or unavailable, but need different defenses."
    topic.contains("TLS", true) || topic.equals("HTTPS", true) -> "HTTP sends web data as readable text. HTTPS wraps it in an encrypted connection and checks the site's identity. A padlock protects the trip, not a hacked device at either end."
    topic.contains("CVSS", true) -> "CVSS is a technical severity score. It is not the same as business priority: a lower score on an exposed, critical system can need faster action."
    topic.contains("CVE", true) || topic.contains("CWE", true) -> "CVE names a known, specific vulnerability. CWE names a kind of weakness. One is like a case number; the other is like a category."
    topic.contains("Nmap", true) || topic.contains("scanner", true) -> "A scanner reports what it can see from its location. It is a clue to check, not proof that a system is vulnerable."
    topic.contains("reconnaissance", true) || topic.contains("OSINT", true) -> "Passive research uses public information without contacting the target. Active research sends requests to it, so permission and scope matter."
    topic.contains("risk", true) -> "A weakness is what could go wrong. Risk adds how likely it is and how much harm it could cause."
    topic.contains("CIA triad", true) -> "Confidentiality keeps secrets private; integrity keeps information correct; availability keeps a service working. A single incident can affect more than one."
    topic.contains("backup", true) || topic.contains("disaster recovery", true) -> "A backup is a saved copy. Recovery is the plan to restore service. A backup is useful only if it is clean and has been tested."
    topic.contains("MFA", true) -> "A password is one proof of identity. MFA adds a different kind of proof, so stealing only the password is less likely to be enough."
    topic.contains("VPN", true) -> "A VPN protects a connection to another network. It does not automatically make every device or website safe."
    topic.contains("firewall", true) || topic.contains("WAF", true) -> "A firewall filters network traffic by rules. A web application firewall focuses on web requests; neither replaces fixing the app itself."
    topic.contains("encryption", true) || topic.contains("hash", true) -> "Encryption can be unlocked with a key. Hashing is designed to be one-way. They solve different problems, so do not use one as a substitute for the other."
    topic.contains("Zero Trust", true) -> "Zero Trust means check each access request instead of trusting someone just because they are already inside the network."
    else -> "There is no separate attack family to memorize here. Use this quick example: ${definition.substringBefore('.').take(190)}. Ask what evidence would show this is true in a real system."
}

private fun plainDefense(topic: String, text: String): String = when {
    topic.contains("SQL injection", true) -> "• Keep typed values separate from database instructions.\n\n• Give the database account only the access it needs.\n\n• Check the fix with a safe test."
    topic.contains("XSS", true) || topic.contains("cross-site scripting", true) -> "• Show user text as text, never as page instructions.\n\n• Use safe page-building tools.\n\n• Protect session cookies as an extra layer."
    topic.equals("CSRF", true) -> "• Ask for a one-time proof before changing account settings.\n\n• Check where the request came from.\n\n• Use safe cookie settings."
    topic.contains("IDOR", true) || topic.contains("access control", true) -> "• Check permission for this user, this record, and this action every time.\n\n• Test with two accounts you control.\n\n• Never rely on hidden or hard-to-guess IDs."
    topic.contains("phishing", true) -> "• Verify urgent requests through a second trusted contact method.\n\n• Use an extra sign-in check.\n\n• Report suspicious messages without blaming the recipient."
    topic.contains("password", true) -> "• Choose a unique password for each site.\n\n• Add another sign-in check.\n\n• Store passwords with a slow, trusted password-hashing method."
    topic.contains("SSRF", true) -> "• Let the app contact only approved addresses.\n\n• Check redirects too.\n\n• Block connections to private internal systems."
    topic.contains("path traversal", true) -> "• Use a file ID instead of a path from the user.\n\n• Check the final path stays inside the allowed folder.\n\n• Limit what files the app account can read."
    topic.contains("command injection", true) -> "• Avoid passing user text to a command shell.\n\n• Use a fixed program with separate checked inputs.\n\n• Run it with low permissions."
    topic.contains("ransomware", true) -> "• Keep backups disconnected or protected from changes.\n\n• Practice restoring them.\n\n• Limit account access and keep devices updated."
    else -> text
        .replace("parameterized queries", "prepared database questions")
        .replace("context-aware output encoding", "show user text as plain text")
        .replace("least-privilege", "only the permissions needed")
        .replace("least privilege", "only the permissions needed")
        .replace("schema validation", "check that the data has the expected shape")
        .replace("egress", "outgoing connections")
        .replace("canonicalize", "clean up and check the final file path")
        .replace("MFA", "an extra sign-in check")
        .replace("CSRF tokens", "a one-time proof that the person meant to submit the action")
        .replace("Content Security Policy", "a browser rule that limits what a page may load")
        .replace("allowlist", "a short list of approved choices")
        .replace("password-specific hashing", "a slow, purpose-built way to store passwords")
        .replace("prepared statements", "database queries that keep code and typed values separate")
        .replace("prepared statements with bound parameters", "database queries that keep code and typed values separate")
        .replace("server-side", "on the server")
        .replace("outbound", "outgoing")
        .replace("canonical paths", "clean final file paths")
        .replace("authentication", "sign-in")
        .replace("authorization", "permission")
        .replace("privileges", "permissions")
        .replace("revoke", "cancel")
}

private fun lessonPractice(topic: String): Pair<String, String> = when {
    topic.contains("SQL injection", true) -> "A search box shows database errors when unusual text is entered. What would you check, and what is the safer fix?" to "Check whether the app joins typed text into its database instructions. The fix is a prepared query, which keeps the search text separate from the command. Test only on an approved system."
    topic.contains("XSS", true) -> "A profile page displays a visitor's saved bio to everyone. What should the developer check?" to "Check whether the bio is shown as plain text or treated like webpage instructions. Encode it when displaying it, and use safe page-building tools."
    topic.equals("CSRF", true) -> "A shop changes a delivery address with one click while the person is signed in. What extra check would help?" to "Require proof that the person meant to submit this change, such as a CSRF token, and check where the request came from."
    topic.equals("IDOR", true) || topic.contains("access control", true) -> "A user changes a record number in a URL and sees another person's order. What check is missing?" to "The server must check that this signed-in user is allowed to access that exact order on every request. Hiding or guessing IDs is not enough."
    topic.contains("phishing", true) -> "A manager emails asking for an urgent gift-card purchase. What should the employee do before paying?" to "Verify the request using a separate, already-known phone number or contact method. Do not reply to the suspicious email to confirm it."
    topic.contains("password", true) || topic.contains("brute", true) -> "Many failed sign-ins are coming from different devices. Name two protections the service should use." to "Use an extra sign-in check and slow repeated attempts with sensible rate limits. Watch for unusual patterns; avoid locking out real users too easily."
    topic.contains("ransomware", true) -> "A laptop suddenly renames files and cannot open them. What are the first safe steps?" to "Tell the response team and isolate the laptop from networks if the plan says to. Keep evidence, avoid plugging in backup drives, and restore only from known-clean backups."
    topic.contains("SSRF", true) -> "A thumbnail service fetches a URL supplied by a user. What should limit where it can connect?" to "Allow only approved destinations, check every redirect, block private internal addresses, and restrict the server's outgoing connections."
    topic.contains("path traversal", true) -> "A download button should serve files from one folder. A tester finds it can reach a file outside that folder. What should the app check?" to "Clean up the final file path, then check that it still starts inside the allowed folder. Safer still, use file IDs instead of accepting paths from users."
    topic.contains("command injection", true) -> "A support form asks the computer to check a server. What is safer than building a command from the form text?" to "Use a fixed program and separate, checked arguments. Do not pass a sentence made from user text to the system shell."
    topic.contains("XXE", true) -> "An app reads XML files from users. What parser setting should the team check first?" to "Turn off external file and network lookups in the XML parser. Then test with a harmless sample in an approved lab."
    topic.contains("clickjacking", true) -> "A bank page can be placed inside another website. What browser rule can stop that?" to "Tell the browser which sites may frame the page—or allow none. Ask for clear confirmation before sensitive actions too."
    topic.contains("open redirect", true) -> "A sign-in link accepts any destination address. What should the app allow instead?" to "Use a short list of approved destinations or fixed in-app pages. Do not send people to an address supplied freely in the link."
    topic.contains("session hijacking", true) -> "A session pass is stolen from a logged-in browser. What can the service do to make that pass harder to reuse?" to "Protect it with secure cookies and encrypted connections, replace it after sign-in, and let the user or service cancel it."
    topic.contains("dictionary attack", true) -> "A user chose a very common password. What two changes make guessing less useful?" to "Block known common passwords and require an extra sign-in check. Store passwords with a slow password-hashing method."
    topic.contains("DDoS", true) || topic.contains("denial", true) -> "A website is overwhelmed by traffic from many devices. Who can help filter that traffic before it reaches the site?" to "An upstream traffic-protection provider can filter large floods. The team should also limit expensive requests and have a response plan."
    topic.contains("buffer overflow", true) -> "A program copies a long message into a small memory space. What should happen before the copy?" to "Check the message length against the space available, and use a memory-safe API or language where possible."
    topic.contains("supply chain", true) -> "A project uses hundreds of outside code packages. How can the team know what may be affected by a package warning?" to "Keep an up-to-date list of included packages and versions, verify trusted sources, and update or remove affected packages."
    else -> "A team finds an unexpected issue involving $topic in a system they are allowed to assess. What should they check first, and what would a safe fix look like?" to "First confirm the affected feature and reproduce the behavior safely in the approved scope. Then use a control that addresses $topic directly, and repeat the same check to confirm it is fixed."
}

@Composable
private fun VisualStageDiagram(stages: List<VisualStage>) {
    val c = LocalCyberPalette.current
    var selected by remember(stages) { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        stages.forEachIndexed { index, stage ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(38.dp)) {
                    Surface(shape = CircleShape, color = if (selected == index) c.primary else c.elevated, border = BorderStroke(1.dp, if (selected == index) c.neon else c.border)) {
                        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) { Text("${index + 1}", color = c.text, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }
                    if (index != stages.lastIndex) Box(Modifier.width(1.dp).height(16.dp).background(c.violet.copy(alpha = 0.55f)))
                }
                Card(
                    modifier = Modifier.weight(1f).clickable { selected = index }.animateContentSize(),
                    shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = if (selected == index) c.elevated else c.card),
                    border = BorderStroke(1.dp, if (selected == index) c.violet.copy(alpha = 0.65f) else c.border)
                ) {
                    Column(Modifier.padding(13.dp)) {
                        Text(stage.title, color = c.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (selected == index) Text(stage.detail, color = c.secondaryText, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningTakeaway(title: String, body: String) {
    val c = LocalCyberPalette.current
    Surface(color = c.primary.copy(alpha = 0.10f), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, c.border)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, color = c.neon, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Text(body, color = c.secondaryText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun PracticeScreen(categories: List<String>, questions: List<InterviewQuestion>, selectedCategory: String, onCategory: (String) -> Unit, difficulty: String, onDifficulty: (String) -> Unit, onQuiz: () -> Unit) {
    val c = LocalCyberPalette.current
    var hintVisible by remember(selectedCategory) { mutableStateOf(false) }
    var answerVisible by remember(selectedCategory) { mutableStateOf(false) }
    val categoryItems = remember(questions, selectedCategory) { questions.filter { it.category == selectedCategory } }
    val scenario = categoryItems.firstOrNull { (it.id - 1) % 10 in 8..9 } ?: categoryItems.firstOrNull()
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Practice lab", "Build confidence before the quiz")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 7.dp)) {
            GlowPanel {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SAFE, GUIDED PRACTICE", color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                        Text("Think like an assessor", color = c.text, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(top = 5.dp))
                        Text("Choose a topic, reveal hints, then check your reasoning.", color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    HologramOrb(size = 78.dp)
                }
            }
            SectionLabel("Choose a category")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(selected = selectedCategory == category, onClick = { onCategory(category) }, label = { Text(category, maxLines = 1) })
                }
            }
            SectionLabel("Choose quiz difficulty")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Easy", "Medium", "Hard").forEach { level ->
                    FilterChip(selected = difficulty == level, onClick = { onDifficulty(level) }, label = { Text(level) })
                }
            }
            SectionLabel("Practice scenario")
            if (scenario != null) {
                GlowPanel {
                    Column(Modifier.padding(16.dp)) {
                        Text("${scenario.category.uppercase()} · ${scenario.topic}", color = c.neon, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(scenario.question, color = c.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp, modifier = Modifier.padding(top = 9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                            TextButton(onClick = { hintVisible = !hintVisible }) { Text(if (hintVisible) "Hide hint" else "Show hint", color = c.violet) }
                            TextButton(onClick = { answerVisible = !answerVisible }) { Text(if (answerVisible) "Hide solution" else "Show solution", color = c.neon) }
                        }
                        if (hintVisible) LearningTakeaway("HINT", "Confirm authorization, identify what evidence would prove the condition, and assess impact before recommending a change.")
                        if (answerVisible) Text(scenario.answer, color = c.secondaryText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 11.dp))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            NeonAction("Start $difficulty category quiz", onQuiz, icon = { Icon(Icons.Default.Quiz, null) })
            Spacer(Modifier.height(12.dp))
            Text("Each quiz uses questions and answer choices from the selected category.", color = c.muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 20.dp))
        }
    }
}

@Composable
fun QuizScreen(items: List<QuizItem>, index: Int, score: Int, selected: String?, onSelect: (String) -> Unit, onNext: () -> Unit, onExit: () -> Unit) {
    val c = LocalCyberPalette.current
    if (index >= items.size) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Star, null, tint = c.neon, modifier = Modifier.size(48.dp))
            Text("Challenge complete", color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text("$score of ${items.size} correct", color = c.secondaryText, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(20.dp)); NeonAction("Back to practice", onExit, Modifier.padding(horizontal = 24.dp))
        }
        return
    }
    val item = items[index]
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Category quiz", "Question ${index + 1} of ${items.size}", onExit)
        LinearProgressIndicator(progress = { (index + 1).toFloat() / items.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(5.dp).clip(CircleShape), color = c.neon, trackColor = c.elevated)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp)) {
            Text(item.question.category.uppercase(), color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text(item.question.question, color = c.text, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, modifier = Modifier.padding(top = 9.dp, bottom = 16.dp))
            item.options.forEachIndexed { optionIndex, option ->
                val isAnswer = option == item.correctAnswer
                val selectedThis = option == selected
                val color = when {
                    selectedThis && isAnswer -> c.success
                    selectedThis && !isAnswer -> MaterialTheme.colorScheme.error
                    selected != null && isAnswer -> c.success
                    else -> c.border
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable(enabled = selected == null) { onSelect(option) },
                    shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (selectedThis) c.elevated else c.card), border = BorderStroke(1.dp, color)
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = color.copy(alpha = 0.15f)) { Box(Modifier.size(27.dp), contentAlignment = Alignment.Center) { Text(('A' + optionIndex).toString(), color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp) } }
                        Text(option, color = c.text, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(start = 10.dp).weight(1f))
                        if (selected != null && isAnswer) Icon(Icons.Default.CheckCircle, null, tint = c.success, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (selected != null) {
                LearningTakeaway(if (selected == item.correctAnswer) "NICE WORK" else "LEARNING MOMENT", item.correctAnswer)
            }
        }
        NeonAction(if (index == items.lastIndex) "See results" else "Next question", onNext, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp), enabled = selected != null, icon = { Icon(Icons.Default.ArrowForward, null) })
    }
}

data class QuizItem(val question: InterviewQuestion, val correctAnswer: String, val options: List<String>)

@Composable
fun FlashcardsScreen(cards: List<InterviewQuestion>, categories: List<String>, remembered: Set<String>, selectedCategory: String, onCategory: (String) -> Unit, onRemember: (String, Boolean) -> Unit) {
    val c = LocalCyberPalette.current
    var deck by remember { mutableStateOf("Review") }
    var index by remember(selectedCategory, deck) { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val selectedCards = remember(cards, selectedCategory, remembered, deck) {
        cards.filter { selectedCategory == "All topics" || it.category == selectedCategory }
            .filter { when (deck) { "Remembered" -> it.topic in remembered; "Needs review" -> it.topic !in remembered; else -> true } }
    }
    val safeIndex = index.coerceIn(0, (selectedCards.size - 1).coerceAtLeast(0))
    val card = selectedCards.getOrNull(safeIndex)
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Memory cards", "${remembered.size} remembered · ${cards.size} concepts")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 5.dp)) {
                items(listOf("Review", "Needs review", "Remembered")) { item ->
                    FilterChip(selected = deck == item, onClick = { deck = item; flipped = false }, label = { Text(item) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 5.dp)) {
                item { FilterChip(selected = selectedCategory == "All topics", onClick = { onCategory("All topics") }, label = { Text("All categories") }) }
                items(categories) { category -> FilterChip(selected = selectedCategory == category, onClick = { onCategory(category) }, label = { Text(category, maxLines = 1) }) }
            }
            if (card == null) {
                GlowPanel { Column(Modifier.padding(18.dp)) { Text("All caught up", color = c.text, fontWeight = FontWeight.Bold); Text("This deck has no cards waiting for review.", color = c.secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) } }
            } else {
                Text("CARD ${safeIndex + 1} OF ${selectedCards.size}", color = c.muted, fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                FlashCardFace(card, flipped, onFlip = { flipped = !flipped })
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(top = 13.dp)) {
                    TextButton(onClick = { onRemember(card.topic, false); flipped = false; index = (safeIndex + 1) % selectedCards.size.coerceAtLeast(1) }, modifier = Modifier.weight(1f)) { Text("Review again", color = c.violet) }
                    NeonAction("I know this", onClick = { onRemember(card.topic, true); flipped = false; index = (safeIndex + 1) % selectedCards.size.coerceAtLeast(1) }, modifier = Modifier.weight(1.2f), icon = { Icon(Icons.Default.CheckCircle, null) })
                }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { flipped = false; index = (safeIndex - 1 + selectedCards.size) % selectedCards.size }) { Text("Previous", color = c.secondaryText) }
                    TextButton(onClick = { flipped = false; index = (safeIndex + 1) % selectedCards.size }) { Text("Next card", color = c.neon) }
                }
                Text("Knowing it is stored on this device. Cards marked for review stay in the review deck.", color = c.muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(bottom = 20.dp))
            }
        }
    }
}

@Composable
private fun FlashCardFace(card: InterviewQuestion, flipped: Boolean, onFlip: () -> Unit) {
    val c = LocalCyberPalette.current
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, label = "flashcard-flip")
    val showBack = rotation > 90f
    Card(
        modifier = Modifier.fillMaxWidth().height(290.dp).graphicsLayer { rotationY = rotation; cameraDistance = 14 * density }.clickable(onClick = onFlip),
        shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = c.card), border = BorderStroke(1.dp, c.violet.copy(alpha = 0.65f))
    ) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(c.primary.copy(alpha = 0.17f), c.card, c.elevated)))) {
            Column(Modifier.fillMaxSize().padding(23.dp).graphicsLayer { if (showBack) rotationY = 180f }, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (showBack) "THE IDEA" else "SAY IT FROM MEMORY", color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Spacer(Modifier.height(12.dp))
                Text(if (showBack) card.answer.substringBefore(" In an interview") else card.topic, color = c.text, fontSize = if (showBack) 17.sp else 25.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                if (showBack) {
                    Spacer(Modifier.height(15.dp))
                    Surface(color = c.primary.copy(alpha = 0.15f), shape = RoundedCornerShape(14.dp)) {
                        Text(memoryHook(card.topic, card.category), color = c.secondaryText, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(12.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Tap to flip", color = c.muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun ProfileSettingsScreen(profile: LocalProfile, progress: LearningProgress, dark: Boolean, onToggleTheme: () -> Unit, onSignOut: () -> Unit) {
    val c = LocalCyberPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp)) {
        ScreenTopBar("Your profile", "Progress and app settings")
        GlowPanel {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = c.primary.copy(alpha = 0.22f), border = BorderStroke(1.dp, c.violet)) {
                    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Text(profile.name.take(1).uppercase(), color = c.neon, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                }
                Column(Modifier.padding(start = 13.dp)) {
                    Text(profile.name, color = c.text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(profile.email ?: "Guest profile · this device", color = c.secondaryText, fontSize = 11.sp)
                }
            }
        }
        SectionLabel("Your progress")
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MiniStat("${progress.xp}", "XP", Icons.Default.Star, Modifier.weight(1f))
            MiniStat("${progress.streak}", "DAY STREAK", Icons.Default.Bolt, Modifier.weight(1f))
        }
        SectionLabel("Appearance")
        GlowPanel {
            Row(Modifier.fillMaxWidth().clickable(onClick = onToggleTheme).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (dark) Icons.Default.Lightbulb else Icons.Default.Star, null, tint = c.neon)
                Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                    Text(if (dark) "Dark mode" else "Light mode", color = c.text, fontWeight = FontWeight.SemiBold)
                    Text("Switch the CyberQuest color theme", color = c.secondaryText, fontSize = 11.sp)
                }
                androidx.compose.material3.Switch(checked = !dark, onCheckedChange = { onToggleTheme() })
            }
        }
        SectionLabel("Account")
        LearningTakeaway("ON-DEVICE PROFILE", "Sign-in details and learning progress are stored on this device. This project is not connected to Firebase or a cloud account service.")
        Spacer(Modifier.height(16.dp))
        NeonAction("Sign out", onSignOut)
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
fun StudyNotesScreen(topics: List<InterviewQuestion>, categories: List<String>, selectedCategory: String, onCategory: (String) -> Unit, onBack: () -> Unit) {
    val c = LocalCyberPalette.current
    val clipboard = LocalClipboardManager.current
    var search by remember { mutableStateOf("") }
    val notes = remember(topics, selectedCategory, search) {
        topics.filter { selectedCategory == "All topics" || it.category == selectedCategory }
            .filter { search.isBlank() || it.topic.contains(search, true) || it.answer.contains(search, true) }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Study notes", "Definitions and recall hooks", onBack)
        OutlinedTextField(
            value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Search your revision notes", color = c.muted) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = c.violet) },
            singleLine = true, shape = RoundedCornerShape(15.dp), colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = c.violet, unfocusedBorderColor = c.border, cursorColor = c.neon,
                focusedTextColor = c.text, unfocusedTextColor = c.text
            )
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)) {
            item { FilterChip(selected = selectedCategory == "All topics", onClick = { onCategory("All topics") }, label = { Text("All") }) }
            items(categories) { category -> FilterChip(selected = selectedCategory == category, onClick = { onCategory(category) }, label = { Text(category, maxLines = 1) }) }
        }
        LazyColumn(contentPadding = PaddingValues(start = 18.dp, top = 4.dp, end = 18.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                GlowPanel {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, null, tint = c.neon)
                        Text("Pick a category to build a focused revision sheet. Copy any note for your own study guide.", color = c.secondaryText, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(start = 9.dp))
                    }
                }
            }
            items(notes, key = { it.id }) { note ->
                var expanded by remember(note.id) { mutableStateOf(false) }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.animateContentSize(),
                    shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = c.card), border = BorderStroke(1.dp, c.border)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(note.category.uppercase(), color = c.neon, fontSize = 9.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                                Text(note.topic, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                            IconButton(onClick = { clipboard.setText(AnnotatedString("${note.topic}\n${note.answer.substringBefore(" In an interview")}\nMemory hook: ${memoryHook(note.topic, note.category)}")) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy ${note.topic} note", tint = c.violet, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(note.answer.substringBefore(" In an interview"), color = c.secondaryText, fontSize = 12.sp, lineHeight = 17.sp, maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                        if (expanded) {
                            Surface(color = c.primary.copy(alpha = 0.11f), shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(top = 9.dp)) {
                                Text(memoryHook(note.topic, note.category), color = c.neon, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
