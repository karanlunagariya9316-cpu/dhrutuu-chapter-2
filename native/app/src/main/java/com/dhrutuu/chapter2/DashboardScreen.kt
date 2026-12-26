package com.dhrutuu.chapter2

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen() {
    var message by remember { mutableStateOf("Koi ek box kholo ✨") }

    Column(
        Modifier.fillMaxSize().background(AppGradient).padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Dhrutuu ❤️", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Chapter 2 · 4 surprises", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
        Spacer(Modifier.height(22.dp))

        Row(
            Modifier.fillMaxWidth().height(330.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BentoBox(0, "📸", "Memories", "Box 1", Color(0xFFFF4D7D), Color(0xFF8E1746),
                Modifier.weight(1.4f).fillMaxHeight()) { message = "Box 1 jaldi avse 📸" }
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BentoBox(1, "💌", "Box 2", "Coming soon", Color(0xFFFF8E72), Color(0xFFC2416B),
                    Modifier.weight(1f).fillMaxWidth()) { message = "Box 2 haju baki che 💌" }
                BentoBox(2, "🎁", "Box 3", "Coming soon", Color(0xFFA855A8), Color(0xFF4C1D5F),
                    Modifier.weight(1f).fillMaxWidth()) { message = "Box 3 haju baki che 🎁" }
            }
        }
        Spacer(Modifier.height(14.dp))
        BentoBox(3, "✨", "Box 4", "Coming soon", Color(0xFFD9466F), Color(0xFF5A0F2E),
            Modifier.fillMaxWidth().height(140.dp)) { message = "Box 4 haju baki che ✨" }

        Spacer(Modifier.height(20.dp))
        Text(message, color = Color.White, fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun BentoBox(
    index: Int,
    emoji: String,
    title: String,
    subtitle: String,
    start: Color,
    end: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 140L)
        appear.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow))
    }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "press")
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier
            .graphicsLayer {
                alpha = appear.value.coerceIn(0f, 1f)
                val s = (0.8f + 0.2f * appear.value) * press
                scaleX = s
                scaleY = s
                translationY = (1f - appear.value) * 60f * density
            }
            .clip(shape)
            .background(Brush.linearGradient(listOf(start, end)))
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), shape)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(16.dp)
    ) {
        Text(emoji, fontSize = 34.sp, modifier = Modifier.align(Alignment.TopStart))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}
