package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private const val PASSCODE = "2704"
private val Pink = Color(0xFFA8325F)
val AppGradient = Brush.linearGradient(
    listOf(Color(0xFF5A0F2E), Pink, Color(0xFFFF9A9E))
)

@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val view = LocalView.current
    var entered by remember { mutableStateOf("") }
    var wrongCount by remember { mutableStateOf(0) }
    var success by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val blast = remember { Animatable(0f) }

    LaunchedEffect(wrongCount) {
        if (wrongCount > 0) {
            for (x in listOf(-14f, 14f, -10f, 10f, -5f, 0f)) {
                shake.animateTo(x, tween(60))
            }
            entered = ""
        }
    }
    LaunchedEffect(success) {
        if (success) {
            blast.animateTo(1f, tween(1800))
            onUnlocked()
        }
    }

    fun press(key: String) {
        if (success) return
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        when (key) {
            "*" -> entered = ""
            "#" -> if (entered.length == 4) {
                if (entered == PASSCODE) success = true else wrongCount++
            }
            else -> if (entered.length < 4) entered += key
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(AppGradient)) {
        val compact = maxHeight < 700.dp
        val photo = if (compact) 130.dp else 165.dp
        val keySize = if (compact) 56.dp else 66.dp

        FallingFlowers(maxWidth.value, maxHeight.value)

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Polaroid(photo)
            Spacer(Modifier.height(if (compact) 22.dp else 34.dp))
            Text("Enter your birthdate", color = Color.White,
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.graphicsLayer { translationX = shake.value * density },
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(4) { i ->
                    val filled = i < entered.length
                    val scale by animateFloatAsState(if (filled) 1.12f else 1f, label = "dot")
                    Box(
                        Modifier
                            .size(42.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = if (filled) 0.4f else 0.15f))
                            .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (filled) Text("*", color = Color.White, fontSize = 28.sp)
                    }
                }
            }
            Spacer(Modifier.height(if (compact) 18.dp else 28.dp))

            listOf("123", "456", "789", "*0#").forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    row.forEach { c ->
                        val action = c == '*' || c == '#'
                        val ready = c == '#' && entered.length == 4
                        val glow by animateFloatAsState(if (ready) 1.12f else 1f, label = "glow")
                        Box(
                            Modifier
                                .size(keySize)
                                .graphicsLayer { scaleX = glow; scaleY = glow }
                                .clip(CircleShape)
                                .background(
                                    if (!action) Color.White
                                    else Color.White.copy(alpha = if (ready) 0.55f else 0.2f)
                                )
                                .clickable { press(c.toString()) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(c.toString(), fontSize = 26.sp, fontWeight = FontWeight.Bold,
                                color = if (action) Color.White else Pink)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        if (success) {
            val emojis = listOf("💋", "🎀", "💗", "💝", "💕", "✨")
            repeat(48) { i ->
                val angle = i * 0.65f
                val radius = 70 + (i % 4) * 75
                Text(
                    emojis[i % emojis.size], fontSize = 28.sp,
                    modifier = Modifier.align(Alignment.Center).graphicsLayer {
                        val p = blast.value
                        translationX = cos(angle) * radius * p * density
                        translationY = sin(angle) * radius * p * density
                        scaleX = 0.3f + p * 1.3f
                        scaleY = 0.3f + p * 1.3f
                        alpha = 1f - p * p
                    }
                )
            }
        }
    }
}

@Composable
private fun Polaroid(size: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open("IMG-20260401-WA0021.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(4000), RepeatMode.Reverse),
        label = "floatValue"
    )
    Box(Modifier.graphicsLayer {
        translationY = -10f * float * density
        rotationZ = -3f + 2f * float
    }) {
        Box(
            Modifier
                .shadow(16.dp, RoundedCornerShape(4.dp))
                .background(Color.White)
                .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 38.dp)
        ) {
            if (bitmap != null) {
                Image(bitmap, "Dhrutuu", Modifier.size(size), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.size(size).background(Color.LightGray))
            }
        }
        Text("🎀", fontSize = 46.sp,
            modifier = Modifier.align(Alignment.TopEnd).offset(18.dp, (-22).dp))
        Text("🧸", fontSize = 54.sp,
            modifier = Modifier.align(Alignment.BottomStart).offset((-24).dp, 20.dp))
    }
}

@Composable
private fun FallingFlowers(width: Float, height: Float) {
    val time by rememberInfiniteTransition(label = "flowers").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "time"
    )
    val flowers = listOf("🌸", "💮", "🌼", "🏵️")
    repeat(20) { i ->
        Text(
            flowers[i % flowers.size], fontSize = 30.sp,
            modifier = Modifier.graphicsLayer {
                val p = (time + i * 0.37f) % 1f
                translationX = width * ((i * 0.618f) % 1f) * density
                translationY = (height * 1.2f * p - 60f) * density
                rotationZ = i * 40f + p * 180f
                alpha = 0.35f
            }
        )
    }
}
