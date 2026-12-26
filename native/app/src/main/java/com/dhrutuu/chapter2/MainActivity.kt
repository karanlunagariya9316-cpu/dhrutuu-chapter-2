package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var introDone by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        introDone = savedInstanceState?.getBoolean("introDone") ?: false
        setContent {
            Crossfade(introDone, animationSpec = tween(800), label = "screen") { done ->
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
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            context.assets.open("IMG-20260401-WA0021.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }
    val pop = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { pop.animateTo(1f, spring(0.5f, Spring.StiffnessLow)) }
        progress.animateTo(1f, tween(3600, easing = LinearEasing))
        onDone()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(AppGradient)) {
        val height = maxHeight.value
        val width = maxWidth.value

        repeat(14) { i ->
            Text(
                if (i % 3 == 0) "✨" else "💗", fontSize = (18 + i % 4 * 5).sp,
                modifier = Modifier.graphicsLayer {
                    val p = (progress.value + i * 0.27f) % 1f
                    translationX = width * ((i * 0.618f) % 1f) * density
                    translationY = height * (1f - p) * density
                    alpha = 0.6f * (1f - p)
                }
            )
        }

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (photo != null) {
                Image(
                    photo, "Dhrutuu",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                )
            }
            Spacer(Modifier.height(26.dp))
            Column(
                Modifier.graphicsLayer {
                    val a = ((progress.value - 0.15f) * 3f).coerceIn(0f, 1f)
                    alpha = a
                    translationY = (1f - a) * 30f * density
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Hey Dhrutuu ❤️", color = Color.White,
                    fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Tara mate ek navu chapter…", color = Color.White.copy(alpha = 0.85f),
                    fontSize = 16.sp)
            }
            Spacer(Modifier.height(34.dp))
            Box(
                Modifier.width(180.dp).height(4.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
            ) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress.value).background(Color.White))
            }
        }
    }
}
