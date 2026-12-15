package com.cyberquest.vapt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import com.cyberquest.vapt.data.InterviewQuestion
import com.cyberquest.vapt.data.LearningProgress
import com.cyberquest.vapt.data.LocalProfile
import com.cyberquest.vapt.data.LocalProfileStore
import com.cyberquest.vapt.data.isConceptCard
import com.cyberquest.vapt.data.loadQuestionBank
import com.cyberquest.vapt.ui.AuthScreen
import com.cyberquest.vapt.ui.CategoryDetailScreen
import com.cyberquest.vapt.ui.CyberBackground
import com.cyberquest.vapt.ui.CyberMentorScreen
import com.cyberquest.vapt.ui.CyberQuestTheme
import com.cyberquest.vapt.ui.FlashcardsScreen
import com.cyberquest.vapt.ui.GlowPanel
import com.cyberquest.vapt.ui.GuidedLessonScreen
import com.cyberquest.vapt.ui.HomeDashboard
import com.cyberquest.vapt.ui.LearningCategoriesScreen
import com.cyberquest.vapt.ui.LocalCyberPalette
import com.cyberquest.vapt.ui.NeonAction
import com.cyberquest.vapt.ui.PracticeScreen
import com.cyberquest.vapt.ui.ProfileSettingsScreen
import com.cyberquest.vapt.ui.QuizItem
import com.cyberquest.vapt.ui.QuizScreen
import com.cyberquest.vapt.ui.ScreenTopBar
import com.cyberquest.vapt.ui.StudyNotesScreen
import com.cyberquest.vapt.ui.VoiceLearningScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var dark by remember { mutableStateOf(context.getSharedPreferences("cyberquest_local", 0).getBoolean("theme_dark", true)) }
            CyberQuestTheme(dark = dark) {
                CyberQuestApp(dark = dark, onToggleTheme = {
                    dark = !dark
                    context.getSharedPreferences("cyberquest_local", 0).edit().putBoolean("theme_dark", dark).apply()
                })
            }
        }
    }
}

private fun quizTopicSimilarity(first: String, second: String): Int {
    val a = first.lowercase().split(Regex("[^a-z0-9]+" )).filter { it.length > 2 }.toSet()
    val b = second.lowercase().split(Regex("[^a-z0-9]+" )).filter { it.length > 2 }.toSet()
    val shared = a.intersect(b).size
    val securityFamilies = listOf(
        setOf("sql injection", "command injection", "os command injection", "cross-site scripting", "reflected xss", "stored xss", "dom-based xss", "xxe", "ssrf", "path traversal"),
        setOf("idor", "broken access control", "authorization", "authentication", "session hijacking", "session fixation", "csrf", "clickjacking"),
        setOf("brute-force attack", "dictionary attack", "credential stuffing", "password policy", "password hashing", "mfa"),
        setOf("phishing", "spear phishing", "social engineering test", "phishing simulation"),
        setOf("dos", "ddos", "dos protection", "firewall", "waf", "ips", "ids"),
        setOf("cve", "cwe", "cvss", "nvd", "vulnerability", "exploitability", "risk", "severity")
    )
    val left = first.lowercase()
    val right = second.lowercase()
    val sameFamily = securityFamilies.any { family -> family.any(left::contains) && family.any(right::contains) }
    return shared * 3 + if (sameFamily) 8 else 0
}

private fun hideAnswerTopic(answer: String, topic: String): String = answer
    .replace(Regex("\\b${Regex.escape(topic)}\\b", RegexOption.IGNORE_CASE), "this concept")
    .replace(Regex("\\bFor this concept,\\s*", RegexOption.IGNORE_CASE), "")

@Composable
private fun CyberQuestApp(dark: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var questions by remember { mutableStateOf<List<InterviewQuestion>>(emptyList()) }
    var profile by remember { mutableStateOf<LocalProfile?>(null) }
    var progress by remember { mutableStateOf(LearningProgress(0, 0, emptySet(), null, false)) }
    var remembered by remember { mutableStateOf<Set<String>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var route by remember { mutableStateOf("home") }
    var activeCategory by remember { mutableStateOf("") }
    var activeTopic by remember { mutableStateOf<InterviewQuestion?>(null) }
    var lessonStep by remember { mutableIntStateOf(0) }
    var practiceCategory by remember { mutableStateOf("") }
    var flashCategory by remember { mutableStateOf("All topics") }
    var notesCategory by remember { mutableStateOf("All topics") }
    var difficulty by remember { mutableStateOf("Easy") }
    var quizItems by remember { mutableStateOf<List<QuizItem>>(emptyList()) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var quizScore by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var mentorDraft by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        questions = withContext(Dispatchers.IO) { loadQuestionBank(context) }
        profile = LocalProfileStore.current(context)
        profile?.let {
            LocalProfileStore.touchSession(context, it)
            progress = LocalProfileStore.progress(context, it)
            remembered = LocalProfileStore.remembered(context, it)
        }
        loading = false
    }
    LaunchedEffect(profile) {
        profile?.let { user ->
            LocalProfileStore.touchSession(context, user)
            progress = LocalProfileStore.progress(context, user)
            remembered = LocalProfileStore.remembered(context, user)
        }
    }

    val categories = remember(questions) { questions.map { it.category }.distinct().sorted() }
    val topicCards = remember(questions) { questions.filter { it.isConceptCard() } }
    LaunchedEffect(categories) {
        if (practiceCategory.isBlank() && categories.isNotEmpty()) practiceCategory = categories.first()
    }

    fun refreshProgress() {
        profile?.let {
            progress = LocalProfileStore.progress(context, it)
            remembered = LocalProfileStore.remembered(context, it)
        }
    }

    fun beginLesson(topic: InterviewQuestion) {
        activeTopic = topic
        activeCategory = topic.category
        lessonStep = 0
        route = "lesson"
    }

    fun startQuiz(category: String) {
        activeCategory = category
        val categoryPool = questions.filter { it.category == category }
        val difficultyPool = categoryPool.filter {
            val form = (it.id - 1) % 10
            when (difficulty) {
                "Easy" -> form == 0
                "Medium" -> form in 2..6
                else -> form in 7..9
            }
        }
        val source = difficultyPool.ifEmpty { categoryPool }
        val chosen = source.shuffled().distinctBy { it.topic }.take(5)
        quizItems = chosen.map { question ->
            val quizQuestion = if (difficulty == "Easy") question.copy(
                question = "What does ${question.topic} mean?",
                answer = question.answer.substringBefore(" In an interview").trim()
            ) else question
            val correct = hideAnswerTopic(quizQuestion.answer, question.topic)
            val candidates = source.asSequence()
                .filter { it.topic != question.topic && it.answer != question.answer }
                .distinctBy { it.topic }
                .map { candidate -> candidate to quizTopicSimilarity(question.topic, candidate.topic) }
                .sortedByDescending { it.second }
                .toList()
            val nearMisses = candidates.take(maxOf(3, candidates.size / 3)).shuffled().mapNotNull { (candidate, _) ->
                val answer = if (difficulty == "Easy") candidate.answer.substringBefore(" In an interview").trim() else candidate.answer
                hideAnswerTopic(answer, candidate.topic)
            }.filter { it.isNotBlank() && it != correct }
                .distinct().take(3)
            val backup = categoryPool.asSequence()
                .filter { it.topic != question.topic && it.answer != question.answer }
                .map {
                    val answer = if (difficulty == "Easy") it.answer.substringBefore(" In an interview").trim() else it.answer
                    hideAnswerTopic(answer, it.topic)
                }
                .filter { it.isNotBlank() && it != correct && it !in nearMisses }
                .distinct().shuffled().take(3 - nearMisses.size).toList()
            val choices = (listOf(correct) + nearMisses + backup).distinct().toMutableList()
            val genericFallbacks = listOf(
                "It describes how to prioritize a finding by business impact rather than explain the technical concept.",
                "It is a monitoring signal used after an event, not the control or weakness described here.",
                "It is a recovery step performed after an incident, not the meaning of the topic."
            )
            genericFallbacks.forEach { fallback ->
                if (choices.size < 4 && fallback !in choices) choices.add(fallback)
            }
            QuizItem(quizQuestion, correct, choices.shuffled().take(4))
        }
        quizIndex = 0
        quizScore = 0
        selectedAnswer = null
        route = "quiz"
    }

    fun nextQuizQuestion() {
        val current = quizItems.getOrNull(quizIndex)
        if (current != null && selectedAnswer == current.correctAnswer) quizScore += 1
        if (quizIndex + 1 < quizItems.size) {
            quizIndex += 1
            selectedAnswer = null
        } else {
            profile?.let { LocalProfileStore.addXp(context, it, quizScore * 5 + 5) }
            refreshProgress()
            quizIndex = quizItems.size
        }
    }

    if (loading) {
        CyberBackground {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = LocalCyberPalette.current.neon) }
        }
        return
    }

    val user = profile
    if (user == null) {
        AuthScreen(dark, onToggleTheme) { authenticated ->
            profile = authenticated
            route = "home"
        }
        return
    }

    val rootRoutes = setOf("home", "learn", "practice", "cards", "profile")
    BackHandler(enabled = route !in rootRoutes) {
        route = when (route) {
            "category" -> "learn"
            "lesson", "lesson-complete" -> "category"
            "quiz" -> "practice"
            "mentor", "notes" -> "home"
            "voice" -> if (activeTopic != null) "lesson" else "home"
            else -> "home"
        }
    }
    val activeTab = when (route) {
        "learn", "category", "lesson", "lesson-complete" -> "learn"
        "practice", "quiz" -> "practice"
        "cards" -> "cards"
        "profile" -> "profile"
        else -> "home"
    }

    CyberBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (route in rootRoutes) {
                    val c = LocalCyberPalette.current
                    NavigationBar(containerColor = c.backgroundAlt.copy(alpha = 0.96f), contentColor = c.secondaryText) {
                        val tabs = listOf(
                            Triple("home", "Home", Icons.Default.Home),
                            Triple("learn", "Learn", Icons.Default.School),
                            Triple("practice", "Practice", Icons.Default.Quiz),
                            Triple("cards", "Cards", Icons.Default.Bookmark),
                            Triple("profile", "Profile", Icons.Default.Person)
                        )
                        tabs.forEach { (target, label, icon) ->
                            NavigationBarItem(
                                selected = activeTab == target,
                                onClick = { route = target },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = route,
                modifier = Modifier.fillMaxSize().padding(padding),
                transitionSpec = { fadeIn(tween(230)) togetherWith fadeOut(tween(120)) },
                label = "app-route"
            ) { destination ->
                when (destination) {
                    "home" -> HomeDashboard(
                        profile = user,
                        progress = progress,
                        categories = categories,
                        totalTopics = topicCards.size,
                        onLearn = { route = "learn" },
                        onPractice = { route = "practice" },
                        onCards = { route = "cards" },
                        onNotes = { notesCategory = "All topics"; route = "notes" },
                        onMentor = { mentorDraft = null; route = "mentor" },
                        onVoice = { route = "voice" },
                        onProfile = { route = "profile" }
                    )
                    "learn" -> LearningCategoriesScreen(categories, questions, progress.completedTopics, onBack = { route = "home" }, onCategory = { activeCategory = it; route = "category" })
                    "category" -> CategoryDetailScreen(
                        category = activeCategory,
                        topics = questions,
                        completed = progress.completedTopics,
                        onBack = { route = "learn" },
                        onLesson = ::beginLesson,
                        onPractice = { practiceCategory = activeCategory; route = "practice" },
                        onQuiz = { practiceCategory = activeCategory; startQuiz(activeCategory) }
                    )
                    "lesson" -> {
                        val topic = activeTopic
                        if (topic == null) route = "learn" else GuidedLessonScreen(
                            question = topic,
                            conceptQuestions = questions.filter { it.topic == topic.topic && it.category == topic.category },
                            step = lessonStep,
                            onStep = { lessonStep = it },
                            onBack = { route = "category" },
                            onComplete = {
                                LocalProfileStore.completeLesson(context, user, topic.topic)
                                refreshProgress()
                                route = "lesson-complete"
                            }
                        )
                    }
                    "lesson-complete" -> LessonCompleteScreen(
                        topic = activeTopic,
                        categoryDone = questions.count { it.category == activeCategory && it.isConceptCard() && it.topic in progress.completedTopics },
                        onQuiz = { practiceCategory = activeCategory; startQuiz(activeCategory) },
                        onNext = {
                            val next = questions.firstOrNull { it.category == activeCategory && it.isConceptCard() && it.topic !in progress.completedTopics }
                            if (next != null) beginLesson(next) else route = "category"
                        },
                        onCategory = { route = "category" }
                    )
                    "practice" -> PracticeScreen(
                        categories = categories,
                        questions = questions,
                        selectedCategory = practiceCategory,
                        onCategory = { practiceCategory = it },
                        difficulty = difficulty,
                        onDifficulty = { difficulty = it },
                        onQuiz = { startQuiz(practiceCategory) }
                    )
                    "quiz" -> QuizScreen(
                        items = quizItems,
                        index = quizIndex,
                        score = quizScore,
                        selected = selectedAnswer,
                        onSelect = { if (selectedAnswer == null) selectedAnswer = it },
                        onNext = ::nextQuizQuestion,
                        onExit = { route = "practice" }
                    )
                    "cards" -> FlashcardsScreen(
                        cards = topicCards,
                        categories = categories,
                        remembered = remembered,
                        selectedCategory = flashCategory,
                        onCategory = { flashCategory = it },
                        onRemember = { topic, known -> LocalProfileStore.markRemembered(context, user, topic, known); refreshProgress() }
                    )
                    "notes" -> StudyNotesScreen(
                        topics = topicCards,
                        categories = categories,
                        selectedCategory = notesCategory,
                        onCategory = { notesCategory = it },
                        onBack = { route = "home" }
                    )
                    "profile" -> ProfileSettingsScreen(
                        profile = user, progress = progress, dark = dark, onToggleTheme = onToggleTheme,
                        onSignOut = { LocalProfileStore.signOut(context); profile = null; route = "home" }
                    )
                    "mentor" -> CyberMentorScreen(questions, mentorDraft, onBack = { route = "home" }, onVoice = { route = "voice" })
                    "voice" -> VoiceLearningScreen(
                        lessonText = activeTopic?.answer?.substringBefore(" In an interview") ?: "Cybersecurity assessments begin with written authorization and a clear scope. Gather evidence safely, validate findings manually, explain impact, and retest after remediation.",
                        onBack = { route = if (activeTopic != null) "lesson" else "home" },
                        onAskMentor = { mentorDraft = it; route = "mentor" }
                    )
                    else -> HomeDashboard(
                        profile = user, progress = progress, categories = categories, totalTopics = topicCards.size,
                        onLearn = { route = "learn" }, onPractice = { route = "practice" }, onCards = { route = "cards" },
                        onNotes = { notesCategory = "All topics"; route = "notes" },
                        onMentor = { mentorDraft = null; route = "mentor" }, onVoice = { route = "voice" }, onProfile = { route = "profile" }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCompleteScreen(topic: InterviewQuestion?, categoryDone: Int, onQuiz: () -> Unit, onNext: () -> Unit, onCategory: () -> Unit) {
    val c = LocalCyberPalette.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenTopBar("Lesson complete", "A new idea added to your toolkit", onBack = onCategory)
        Spacer(Modifier.height(24.dp))
        Surface(shape = CircleShape, color = c.primary.copy(alpha = 0.18f), border = androidx.compose.foundation.BorderStroke(1.dp, c.violet)) {
            Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) { Text("+20", color = c.neon, fontWeight = FontWeight.Black, fontSize = 22.sp) }
        }
        Text(topic?.topic ?: "Great work", color = c.text, fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
        Text("You finished a visual lesson and earned 20 XP.", color = c.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        Spacer(Modifier.height(20.dp))
        if (categoryDone > 0 && categoryDone % 3 == 0) {
            GlowPanel {
                Column(Modifier.padding(17.dp)) {
                    Text("PRACTICE CHECKPOINT UNLOCKED", color = c.neon, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Text("Three lessons down. Try a guided practice, then a category quiz to strengthen recall.", color = c.text, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 7.dp))
                    Text("Practice is available from the bottom navigation.", color = c.secondaryText, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
            Spacer(Modifier.height(13.dp))
            NeonAction("Take a category quiz", onQuiz, icon = { Icon(Icons.Default.Quiz, null) })
            Spacer(Modifier.height(8.dp))
        }
        NeonAction("Next visual lesson", onNext, icon = { Icon(Icons.Default.School, null) })
        TextButton(onClick = onCategory) { Text("Back to category", color = c.secondaryText) }
    }
}
