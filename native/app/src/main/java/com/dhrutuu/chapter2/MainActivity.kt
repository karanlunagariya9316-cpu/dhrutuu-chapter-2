package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private var introDone by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF3A0820.toInt()
        window.navigationBarColor = 0xFF3A0820.toInt()
        introDone = savedInstanceState?.getBoolean("introDone") ?: false
        setContent {
            Crossfade(introDone, animationSpec = tween(900), label = "screen") { done ->
                if (done) DashboardScreen() else IntroScreen { introDone = true }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("introDone", introDone)
        super.onSaveInstanceState(outState)
    }
}

@Composable
private fun IntroScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val photo = remember {
        runCatching {
            context.assets.open("IMG-20260401-WA0021.jpg").use {
                BitmapFactory.decodeStream(it)
            }?.asImageBitmap()
        }.getOrNull()
    }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(4200, easing = LinearEasing))
        onDone()
    }

    val p = progress.value
    val message = "Tara mate ek navu chapter..."
    val typed = (((p - 0.25f) / 0.5f).coerceIn(0f, 1f) * message.length).toInt()

    Box(Modifier.fillMaxSize().clipToBounds().background(Color(0xFF3A0820))) {
        if (photo != null) {
            Image(
                photo, "Dhrutuu",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    val zoom = 1f + 0.18f * progress.value
                    scaleX = zoom
                    scaleY = zoom
                    alpha = (progress.value * 5f).coerceIn(0f, 1f)
                }
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0x883A0820),
                    0.2f to Color.Transparent,
                    0.55f to Color.Transparent,
                    1f to Color(0xF23A0820)
                )
            )
        )

        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { i ->
                Box(
                    Modifier.weight(1f).height(4.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                ) {
                    Box(
                        Modifier.fillMaxHeight()
                            .fillMaxWidth((p * 3f - i).coerceIn(0f, 1f))
                            .background(Color.White)
                    )
                }
            }
        }

        Column(
            Modifier.align(Alignment.BottomStart).padding(28.dp).padding(bottom = 30.dp)
        ) {
            Text(
                "Hey Dhrutuu ❤️", color = Color.White,
                fontSize = 36.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    val a = ((progress.value - 0.1f) * 5f).coerceIn(0f, 1f)
                    alpha = a
                    translationY = (1f - a) * 40f * density
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(message.take(typed), color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp)
        }
    }
}
