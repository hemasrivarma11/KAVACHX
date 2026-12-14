package com.cyberquest.vapt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

private val Ink = Color(0xFF07111F)
private val Panel = Color(0xFF101E30)
private val PanelRaised = Color(0xFF16263B)
private val Cyan = Color(0xFF46E0D0)
private val Violet = Color(0xFF8D82FF)
private val Muted = Color(0xFF9AADC3)

data class InterviewQuestion(
    val id: Int,
    val category: String,
    val topic: String,
    val question: String,
    val answer: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cyan,
                    secondary = Violet,
                    background = Ink,
                    surface = Panel,
                    onPrimary = Ink,
                    onBackground = Color(0xFFF3F7FC),
                    onSurface = Color(0xFFF3F7FC)
                )
            ) {
                CyberQuestApp()
            }
        }
    }
}

@Composable
private fun CyberQuestApp() {
    val context = LocalContext.current
    var questions by remember { mutableStateOf<List<InterviewQuestion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var savedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedCategory by remember { mutableStateOf("All topics") }
    var search by remember { mutableStateOf("") }
    var savedTab by remember { mutableStateOf(false) }
    var shuffled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        savedIds = context.getSharedPreferences("cyberquest", 0)
            .getStringSet("saved_questions", emptySet())
            .orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        questions = withContext(Dispatchers.IO) {
            val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                InterviewQuestion(
                    id = item.getInt("id"),
                    category = item.getString("category"),
                    topic = item.getString("topic"),
                    question = item.getString("question"),
                    answer = item.getString("answer")
                )
            }
        }
        loading = false
    }

    val categories = remember(questions) { questions.map { it.category }.distinct().sorted() }
    val filtered = remember(questions, selectedCategory, search, savedIds, savedTab, shuffled) {
        val matching = questions.asSequence()
            .filter { selectedCategory == "All topics" || it.category == selectedCategory }
            .filter { !savedTab || it.id in savedIds }
            .filter {
                search.isBlank() || it.question.contains(search, true) ||
                    it.answer.contains(search, true) || it.topic.contains(search, true) ||
                    it.category.contains(search, true)
            }.toList()
        if (shuffled) matching.shuffled() else matching
    }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Muted) {
                NavigationBarItem(
                    selected = !savedTab,
                    onClick = { savedTab = false },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) },
                    label = { Text("Explore") }
                )
                NavigationBarItem(
                    selected = savedTab,
                    onClick = { savedTab = true },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                    label = { Text("Saved · ${savedIds.size}") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .background(Brush.verticalGradient(listOf(Color(0xFF0B1A2B), Ink)))
        ) {
            Header()
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Cyan)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        HeroCard(questionCount = questions.size, categoryCount = categories.size)
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search questions, answers, topics…", color = Muted) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Cyan) },
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == "All topics",
                                    onClick = { selectedCategory = "All topics" },
                                    label = { Text("All topics") }
                                )
                            }
                            items(categories) { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category, maxLines = 1) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(if (savedTab) "Your saved questions" else "Interview practice", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text("${filtered.size} questions", color = Muted, fontSize = 13.sp)
                            }
                            TextButton(onClick = { shuffled = !shuffled }) {
                                Icon(Icons.Default.Shuffle, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (shuffled) "In order" else "Mix it up", color = Cyan)
                            }
                        }
                    }
                    if (filtered.isEmpty()) {
                        item { EmptyState(savedTab, search) }
                    } else {
                        items(filtered, key = { it.id }) { question ->
                            QuestionCard(
                                question = question,
                                saved = question.id in savedIds,
                                onToggleSaved = {
                                    val updated = if (question.id in savedIds) savedIds - question.id else savedIds + question.id
                                    savedIds = updated
                                    context.getSharedPreferences("cyberquest", 0).edit()
                                        .putStringSet("saved_questions", updated.map(Int::toString).toSet()).apply()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Cyan, Violet))),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Security, contentDescription = null, tint = Ink) }
        Spacer(Modifier.width(11.dp))
        Column {
            Text("CYBERQUEST", fontWeight = FontWeight.Black, letterSpacing = 1.4.sp, fontSize = 16.sp)
            Text("VAPT INTERVIEW LAB", color = Muted, fontSize = 10.sp, letterSpacing = 1.7.sp)
        }
    }
}

@Composable
private fun HeroCard(questionCount: Int, categoryCount: Int) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF19334A), Color(0xFF17213C), Panel)))) {
            Column(Modifier.padding(20.dp)) {
                Surface(color = Color(0x3346E0D0), shape = CircleShape) {
                    Text("FIELD NOTES  /  VAPT", modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("Think like a tester.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Practice the questions that shape real assessments.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(17.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    StatPill("$questionCount", "questions")
                    StatPill("$categoryCount", "categories")
                    StatPill("Offline", "ready")
                }
            }
        }
    }
}

@Composable
private fun StatPill(value: String, label: String) {
    Column(Modifier.clip(RoundedCornerShape(13.dp)).background(Color(0x33101E30)).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Text(value, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
        Text(label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun QuestionCard(question: InterviewQuestion, saved: Boolean, onToggleSaved: () -> Unit) {
    var expanded by remember(question.id) { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(question.category.uppercase(), color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(7.dp))
                    Text(question.question, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp)
                }
                IconButton(onClick = onToggleSaved, modifier = Modifier.size(36.dp)) {
                    Icon(
                        if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (saved) "Remove saved question" else "Save question",
                        tint = if (saved) Cyan else Muted
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(13.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF26384C)))
                    Spacer(Modifier.height(12.dp))
                    Text("ANSWER", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(question.answer, color = Color(0xFFD1DCE8), fontSize = 14.sp, lineHeight = 21.sp)
                }
            }
            if (!expanded) {
                Text("Tap to reveal answer", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun EmptyState(savedTab: Boolean, search: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(if (savedTab && search.isBlank()) "Nothing saved yet" else "No matches found", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("Save a question or try another search.", color = Muted, fontSize = 13.sp)
    }
}
