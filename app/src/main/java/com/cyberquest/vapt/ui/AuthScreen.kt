package com.cyberquest.vapt.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Icon
import com.cyberquest.vapt.data.LocalProfile
import com.cyberquest.vapt.data.LocalProfileStore
import com.cyberquest.vapt.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AuthScreen(dark: Boolean, onToggleTheme: () -> Unit, onAuthenticated: (LocalProfile) -> Unit) {
    val c = LocalCyberPalette.current
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var createAccount by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    CyberBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(13.dp), color = c.card, border = androidx.compose.foundation.BorderStroke(1.dp, c.border)) {
                    Image(painterResource(R.drawable.cyberquest_logo), contentDescription = "CyberQuest logo", modifier = Modifier.size(43.dp), contentScale = ContentScale.Crop)
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("CYBERQUEST", color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    Text("VAPT INTERVIEW LAB", color = c.muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
                }
                Text(if (dark) "☀" else "☾", modifier = Modifier.clickable(onClick = onToggleTheme).padding(8.dp), color = c.neon, fontSize = 18.sp)
            }
            Spacer(Modifier.height(22.dp))
            HologramOrb(size = 142.dp)
            Text(if (createAccount) "Build your learning streak." else "Welcome back,\ncyber explorer.", color = c.text, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
            Spacer(Modifier.height(7.dp))
            Text("A focused space to learn, practise, and remember VAPT.", color = c.secondaryText, fontSize = 13.sp)
            Spacer(Modifier.height(22.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AuthModeChip("Sign in", selected = !createAccount, modifier = Modifier.weight(1f)) {
                    createAccount = false; error = null
                }
                AuthModeChip("Create account", selected = createAccount, modifier = Modifier.weight(1f)) {
                    createAccount = true; error = null
                }
            }
            Spacer(Modifier.height(14.dp))
            if (createAccount) {
                AuthField(name, { name = it }, "Your name", KeyboardType.Text)
                Spacer(Modifier.height(9.dp))
            }
            AuthField(email, { email = it }, "Email address", KeyboardType.Email)
            Spacer(Modifier.height(9.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = authFieldColors()
            )
            if (error != null) {
                Text(error!!, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            NeonAction(
                text = if (busy) "Please wait…" else if (createAccount) "Create on-device profile" else "Sign in",
                enabled = !busy,
                onClick = {
                    error = null
                    scope.launch {
                        busy = true
                        val result = withContext(Dispatchers.IO) {
                            if (createAccount) LocalProfileStore.register(context, name, email, password)
                            else LocalProfileStore.login(context, email, password)
                        }
                        busy = false
                        if (result.profile != null) onAuthenticated(result.profile) else error = result.error
                    }
                }
            )
            if (busy) { Spacer(Modifier.height(10.dp)); CircularProgressIndicator(color = c.neon) }
            Spacer(Modifier.height(8.dp))
            Text("or", color = c.muted, fontSize = 12.sp, modifier = Modifier.padding(7.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().height(50.dp).clickable {
                    onAuthenticated(LocalProfileStore.guest(context))
                },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                color = c.card,
                border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
            ) { androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) { Text("Continue as guest", color = c.text, fontWeight = FontWeight.SemiBold) } }
            Spacer(Modifier.height(16.dp))
            Text(
                "Profiles stay on this device. This build has no cloud sign-in or sync service.",
                color = c.muted, fontSize = 11.sp, lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AuthModeChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalCyberPalette.current
    Surface(
        modifier = modifier.height(42.dp).clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(13.dp),
        color = if (selected) c.primary.copy(alpha = 0.22f) else c.card,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) c.primary.copy(alpha = 0.7f) else c.border)
    ) { androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) { Text(label, color = if (selected) c.neon else c.secondaryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) } }
}

@Composable
private fun AuthField(value: String, onChange: (String) -> Unit, label: String, keyboard: KeyboardType) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = authFieldColors()
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalCyberPalette.current.violet,
    unfocusedBorderColor = LocalCyberPalette.current.border,
    focusedLabelColor = LocalCyberPalette.current.neon,
    unfocusedLabelColor = LocalCyberPalette.current.muted,
    focusedTextColor = LocalCyberPalette.current.text,
    unfocusedTextColor = LocalCyberPalette.current.text,
    cursorColor = LocalCyberPalette.current.neon
)
