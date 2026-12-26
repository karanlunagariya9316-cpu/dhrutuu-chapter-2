package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var introDone by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF240514.toInt()
        window.navigationBarColor = 0xFF240514.toInt()
        introDone = savedInstanceState?.getBoolean("introDone") ?: false
        setContent {
            Crossfade(introDone, animationSpec = tween(700), label = "screen") { done ->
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
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open("IMG-20260401-WA0021.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }
    val ring = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    val name = remember { Animatable(0f) }
    val load = remember { Animatable(0f) }
    val angle by rememberInfiniteTransition(label = "orbit").animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "angle"
    )

    LaunchedEffect(Unit) {
        launch { ring.animateTo(1f, tween(1400, easing = FastOutSlowInEasing)) }
        launch { delay(400); pop.animateTo(1f, spring(0.45f, Spring.StiffnessLow)) }
        launch { delay(1000); name.animateTo(1f, tween(1300, easing = LinearEasing)) }
        load.animateTo(1f, tween(4200, easing = FastOutSlowInEasing))
        onDone()
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color(0xFF6B1238), Color(0xFF240514)))
        )
    ) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(210.dp)) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFFE0457B), Color(0xFFFFC2D4), Color(0xFFE0457B))
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * ring.value,
                        useCenter = false,
                        style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                if (photo != null) {
                    Image(
                        photo, "Dhrutuu",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(180.dp)
                            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                            .clip(CircleShape)
                    )
                }
                Box(
                    Modifier.fillMaxSize().graphicsLayer {
                        rotationZ = angle
                        alpha = ring.value
                    }
                ) {
                    Text("💗", fontSize = 24.sp, modifier = Modifier.align(Alignment.TopCenter))
                    Text("✨", fontSize = 20.sp, modifier = Modifier.align(Alignment.BottomCenter))
                }
            }
            Spacer(Modifier.height(20.dp))
            Row {
                "DHRUTUU".forEachIndexed { i, letter ->
                    Text(
                        letter.toString(), color = Color.White,
                        fontSize = 38.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 2.dp).graphicsLayer {
                            val a = ((name.value * 1.6f - i * 0.15f) * 3f).coerceIn(0f, 1f)
                            alpha = a
                            translationY = (1f - a) * -40f * density
                        }
                    )
                }
            }
            Text(
                "CHAPTER 2", color = Color(0xFFFFC2D4),
                fontSize = 14.sp, letterSpacing = 8.sp,
                modifier = Modifier.graphicsLayer { alpha = name.value }
            )
        }

        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.width(150.dp).height(3.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    Modifier.fillMaxHeight().fillMaxWidth(load.value.coerceIn(0f, 1f))
                        .background(Color(0xFFE0457B))
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Unwrapping your surprise...",
                color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp
            )
        }
    }
}
