package com.cyberquest.vapt.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberquest.vapt.R

@Composable
fun CyberBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalCyberPalette.current
    Box(modifier.fillMaxSize().background(c.background)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    colors = listOf(c.primary.copy(alpha = if (MaterialTheme.colorScheme.background == c.background) 0.16f else 0.09f), Color.Transparent),
                    center = Offset(900f, -100f),
                    radius = 1100f
                )
            )
        )
        content()
    }
}

@Composable
fun TopBrandHeader(name: String, onMenu: () -> Unit, onProfile: () -> Unit) {
    val c = LocalCyberPalette.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(42.dp).clickable(onClick = onProfile),
            shape = RoundedCornerShape(13.dp),
            color = c.elevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
        ) {
            Image(painterResource(R.drawable.cyberquest_logo), contentDescription = "CyberQuest logo", contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text("GOOD TO SEE YOU", fontSize = 9.sp, letterSpacing = 1.5.sp, color = c.muted, fontWeight = FontWeight.Bold)
            Text(name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.text)
        }
        Surface(shape = CircleShape, color = c.card, border = androidx.compose.foundation.BorderStroke(1.dp, c.border)) {
            IconButton(onClick = onMenu, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Default.Menu, contentDescription = "Open profile and settings", tint = c.violet)
            }
        }
    }
}

@Composable
fun ScreenTopBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, trailing: @Composable (() -> Unit)? = null) {
    val c = LocalCyberPalette.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(shape = CircleShape, color = c.card, border = androidx.compose.foundation.BorderStroke(1.dp, c.border)) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = c.text)
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.text)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = c.secondaryText)
        }
        trailing?.invoke()
    }
}

@Composable
fun SectionLabel(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    val c = LocalCyberPalette.current
    Row(Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.text)
        if (action != null && onAction != null) {
            androidx.compose.material3.TextButton(onClick = onAction) { Text(action, color = c.neon) }
        }
    }
}

@Composable
fun NeonAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: @Composable (() -> Unit)? = null, enabled: Boolean = true) {
    val c = LocalCyberPalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp).shadow(if (enabled) 12.dp else 0.dp, RoundedCornerShape(17.dp), ambientColor = c.primary.copy(alpha = 0.28f)),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = Color.White, disabledContainerColor = c.elevated, disabledContentColor = c.muted)
    ) {
        if (icon != null) { icon(); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp)
    }
}

@Composable
fun FeatureTile(title: String, caption: String, icon: @Composable () -> Unit, onClick: () -> Unit, modifier: Modifier = Modifier, accent: Color? = null) {
    val c = LocalCyberPalette.current
    val tint = accent ?: c.violet
    Card(
        modifier = modifier.fillMaxWidth().height(142.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = c.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
    ) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(tint.copy(alpha = 0.13f), c.cyan.copy(alpha = 0.05f), c.card, c.backgroundAlt)))) {
            Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Surface(shape = CircleShape, color = tint.copy(alpha = 0.15f), border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.35f))) {
                    Box(Modifier.size(37.dp), contentAlignment = Alignment.Center) { icon() }
                }
                Column {
                    Text(title, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(caption, modifier = Modifier.weight(1f), color = c.secondaryText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp), tint = tint)
                    }
                }
            }
        }
    }
}

@Composable
fun GlowPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = LocalCyberPalette.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = c.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(c.elevated.copy(alpha = 0.72f), c.card, c.backgroundAlt.copy(alpha = 0.9f))))) { content() }
    }
}

@Composable
fun HologramOrb(modifier: Modifier = Modifier, size: Dp = 230.dp) {
    val c = LocalCyberPalette.current
    val transition = rememberInfiniteTransition(label = "hologram")
    val angle by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(8200, easing = LinearEasing)), label = "orbit-a")
    val counterAngle by transition.animateFloat(360f, 0f, infiniteRepeatable(tween(6300, easing = LinearEasing)), label = "orbit-b")
    val pulse by transition.animateFloat(0.92f, 1.07f, infiniteRepeatable(tween(1700), RepeatMode.Reverse), label = "core-pulse")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val canvasSize = this.size
            val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
            val radius = canvasSize.minDimension * 0.31f
            drawCircle(Brush.radialGradient(listOf(c.neon.copy(alpha = 0.30f), c.primary.copy(alpha = 0.12f), Color.Transparent), center, radius * 2.7f), radius * 2.7f, center)
            rotate(angle, center) {
                drawOval(c.violet.copy(alpha = 0.88f), Offset(center.x - radius * 1.42f, center.y - radius * 0.50f), Size(radius * 2.84f, radius), style = Stroke(width = 2.dp.toPx()))
                drawCircle(c.pink, radius * 0.045f, Offset(center.x + radius * 1.42f, center.y))
            }
            rotate(counterAngle, center) {
                drawOval(c.neon.copy(alpha = 0.65f), Offset(center.x - radius * 1.20f, center.y - radius * 0.36f), Size(radius * 2.4f, radius * 0.72f), style = Stroke(width = 1.5.dp.toPx()))
                drawCircle(c.violet, radius * 0.04f, Offset(center.x, center.y - radius * 0.36f))
            }
            drawCircle(Brush.radialGradient(listOf(Color.White, c.cyan, c.neon, c.primary.copy(alpha = 0.6f), Color.Transparent), center, radius * 1.3f), radius * pulse, center)
            drawCircle(c.neon.copy(alpha = 0.72f), radius * 0.85f, center, style = Stroke(width = 1.dp.toPx()))
        }
        Surface(shape = CircleShape, color = c.card.copy(alpha = 0.22f), border = androidx.compose.foundation.BorderStroke(1.dp, c.neon.copy(alpha = 0.38f))) {
            Box(Modifier.size(size * 0.37f), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Security, contentDescription = "Animated cybersecurity energy orb", tint = Color.White, modifier = Modifier.size(size * 0.16f))
            }
        }
    }
}
