@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private val Dark = Color(0xFF240514)
private val BarColor = Color(0xFF3A0820)
private val Accent = Color(0xFFE0457B)

private fun Modifier.boxBackdrop() = this
    .background(
        Brush.verticalGradient(
            listOf(Color(0xFF5A0F2E), Color(0xFFA8325F), Color(0xFF240514))
        )
    )
    .background(
        Brush.radialGradient(listOf(Color(0x66FF9A9E), Color.Transparent))
    )

private class Section(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

private val sections = listOf(
    Section("Memories", "Photos & videos", Icons.Filled.Favorite, Color(0xFFE0457B)),
    Section("Letter", "For you", Icons.Filled.Email, Color(0xFFE8765C)),
    Section("Gift", "open me", Icons.Filled.Star, Color(0xFF8E44AD)),
    Section("Surprise", "coming soon", Icons.Filled.Lock, Color(0xFF7A1E48))
)

private class BoxSong {
    var player: MediaPlayer? = null
    var prepared = false
    var gone = false
    var want = false

    fun kick() {
        val p = player ?: return
        if (gone || !want || !prepared || p.isPlaying) return
        p.start()
    }
}

@Composable
fun DashboardScreen() {
    var open by rememberSaveable { mutableStateOf(0) }
    BackHandler(enabled = open != 0) { open = 0 }

    val context = LocalContext.current
    val photo = remember {
        runCatching {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open("IMG-20260401-WA0021.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }
    val cover = remember {
        runCatching {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open("assets/box1.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }

    val icon = remember {
        runCatching {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open("assets/icon.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(Modifier.fillMaxSize().background(Dark)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(open, label = "page") { page ->
                    if (page == 0) Home(icon, cover) { open = it }
                    else if (page == 1) BoxOne(photo)
                    else DetailPage(sections[page - 1]) { open = 0 }
                }
            }
            NavigationBar(containerColor = BarColor) {
                val items = listOf(
                    "Home" to Icons.Filled.Home,
                    "Memories" to Icons.Filled.Favorite,
                    "Letter" to Icons.Filled.Email,
                    "Gift" to Icons.Filled.Star
                )
                items.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = open == i,
                        onClick = { open = i },
                        icon = { Icon(icon, label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = Accent,
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxOne(photo: ImageBitmap?) {
    var play by remember { mutableStateOf(false) }
    var photos by remember { mutableStateOf(false) }
    BoxOneSong(play)
    if (!photos) {
        Gramophone(photo, onPlay = { play = true }, onDone = { photos = true })
    } else {
        MemoryPhotos()
    }
}

@Composable
private fun BoxOneSong(play: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val song = remember { BoxSong() }
    song.want = play

    DisposableEffect(owner) {
        val player = MediaPlayer()
        song.player = player
        song.gone = false
        song.prepared = false
        runCatching {
            context.assets.openFd("assets/box1.mp3").use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            player.isLooping = true
            player.setOnPreparedListener {
                song.prepared = true
                song.kick()
            }
            player.prepareAsync()
        }
        val observer = LifecycleEventObserver { _, event ->
            val p = song.player ?: return@LifecycleEventObserver
            if (song.gone || !song.prepared) return@LifecycleEventObserver
            if (event == Lifecycle.Event.ON_STOP && p.isPlaying) p.pause()
            if (event == Lifecycle.Event.ON_START) song.kick()
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            song.gone = true
            owner.lifecycle.removeObserver(observer)
            runCatching { player.reset() }
            player.release()
            song.player = null
        }
    }

    LaunchedEffect(play) { song.kick() }
}

@Composable
private fun Gramophone(photo: ImageBitmap?, onPlay: () -> Unit, onDone: () -> Unit) {
    val appear = remember { Animatable(0f) }
    val arm = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val view = LocalView.current

    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        arm.animateTo(1f, tween(1300, easing = FastOutSlowInEasing))
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        onPlay()
        delay(1500)
        fade.animateTo(0f, tween(600))
        onDone()
    }

    Box(
        Modifier.fillMaxSize().boxBackdrop().graphicsLayer { alpha = fade.value },
        contentAlignment = Alignment.Center
    ) {
        RecordPlayer(photo, appear.value, arm.value)
    }
}

@Composable
private fun RecordPlayer(photo: ImageBitmap?, appear: Float, arm: Float) {
    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "deg"
    )
    Box(
        Modifier.size(320.dp).graphicsLayer {
            val s = 0.86f + appear * 0.14f
            scaleX = s
            scaleY = s
            alpha = appear
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(250.dp).graphicsLayer { rotationZ = spin }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                drawCircle(Color(0xFF141414), r)
                for (i in 1..7) {
                    drawCircle(
                        Color.White.copy(alpha = 0.07f),
                        r * (0.40f + i * 0.07f),
                        style = Stroke(1.6f)
                    )
                }
            }
            if (photo != null) {
                Image(
                    photo, null,
                    Modifier.align(Alignment.Center).size(92.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                Modifier.align(Alignment.Center).size(8.dp).clip(CircleShape)
                    .background(Color(0xFF111111))
            )
        }
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                rotationZ = (1f - arm) * -36f
                transformOrigin = TransformOrigin(0.82f, 0.18f)
            }
        ) {
            val pivot = Offset(size.width * 0.82f, size.height * 0.18f)
            val tip = Offset(size.width * 0.72f, size.height * 0.53f)
            drawCircle(Color(0xFFD8C4C4), 11f, pivot)
            drawLine(Color(0xFFF0E4E4), pivot, tip, 6f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFE0457B), 7f, tip)
        }
    }
}
@Composable
private fun MemoryPhotos() {
    val context = LocalContext.current
    val names = remember {
        context.assets.list("assets/box1/photos").orEmpty()
            .filter {
                val ext = it.substringAfterLast('.', "").lowercase()
                ext == "jpg" || ext == "jpeg"
            }
            .sorted()
    }
    var strip by remember { mutableStateOf(false) }
    var finger by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().boxBackdrop()) {
        Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.width(22.dp).height(1.dp).background(
                        Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFC2D4)))
                    )
                )
                Text(
                    "  ONE YEAR OF US  ",
                    color = Color(0xFFFFC2D4),
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    Modifier.width(22.dp).height(1.dp).background(
                        Brush.horizontalGradient(listOf(Color(0xFFFFC2D4), Color.Transparent))
                    )
                )
            }
            val shine by rememberInfiniteTransition(label = "title").animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
                label = "shine"
            )
            Text(
                "Memories",
                style = TextStyle(
                    brush = Brush.linearGradient(
                        listOf(Color.White, Color(0xFFFFD6E4), Color.White),
                        start = Offset(shine * 480f, 0f),
                        end = Offset(shine * 480f + 200f, 50f)
                    ),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        if (names.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Photos will come here", color = Color.White.copy(alpha = 0.75f), fontSize = 16.sp)
            }
        } else {
            val pager = rememberPagerState { names.size }
            val stripState = rememberLazyListState()
            val fingerNow = rememberUpdatedState(finger)
            val link = remember {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (source == NestedScrollSource.Drag) finger = true
                        return Offset.Zero
                    }
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val cardH = if (maxHeight < 400.dp) maxHeight else 400.dp
                HorizontalPager(
                    state = pager,
                    contentPadding = PaddingValues(horizontal = maxWidth * 0.12f),
                    pageSpacing = 12.dp,
                    beyondBoundsPageCount = 1,
                    modifier = Modifier.fillMaxWidth().height(cardH)
                ) { page ->
                    val name = names[page]
                    val bitmap = remember(name) {
                        runCatching {
                            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                            context.assets.open("assets/box1/photos/$name").use {
                                BitmapFactory.decodeStream(it, null, options)
                            }?.asImageBitmap()
                        }.getOrNull()
                    }
                    val away = ((pager.currentPage - page) + pager.currentPageOffsetFraction)
                        .absoluteValue.coerceIn(0f, 1f)
                    Box(
                        Modifier.fillMaxSize().graphicsLayer {
                            val scale = 1f - 0.08f * away
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - 0.28f * away
                        }
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF2A0A18))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bitmap != null) {
                            Image(bitmap, null, Modifier.fillMaxSize().padding(8.dp), contentScale = ContentScale.Fit)
                        }
                    }
                }
            }
            Text(
                "${pager.currentPage + 1}  /  ${names.size}",
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier
@Composable
private fun MemoryPhotos() {
    val context = LocalContext.current
    val names = remember {
        context.assets.list("assets/box1/photos").orEmpty()
            .filter {
                val ext = it.substringAfterLast('.', "").lowercase()
                ext == "jpg" || ext == "jpeg"
            }
            .sorted()
    }
    var showArrows by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize().boxBackdrop()) {
        Box(
            Modifier.align(Alignment.Center).size(460.dp).background(
                Brush.radialGradient(listOf(Color(0x66C45A78), Color.Transparent)),
                CircleShape
            )
        )
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.width(18.dp).height(1.dp).background(
                            Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFD6C2)))
                        )
                    )
                    Text(
                        "  ONE YEAR OF US  ✦",
                        color = Color(0xFFFFD6C2),
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                val shine by rememberInfiniteTransition(label = "title").animateFloat(
                    0f, 1f,
                    infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Reverse),
                    label = "shine"
                )
                Text(
                    "Memories",
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFFFF1E4), Color(0xFFFFC2B3), Color(0xFFFFF6EE)),
                            start = Offset(shine * 420f, 0f),
                            end = Offset(shine * 420f + 180f, 40f)
                        ),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (names.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Photos will come here", color = Color.White.copy(alpha = 0.75f), fontSize = 16.sp)
                }
            } else {
                val pager = rememberPagerState { names.size }
                LaunchedEffect(pager.currentPage) {
                    if (pager.currentPage > 0) showArrows = true
                }
                BoxWithConstraints(
                    Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cardH = if (maxHeight < 430.dp) maxHeight else 430.dp
                    HorizontalPager(
                        state = pager,
                        contentPadding = PaddingValues(horizontal = maxWidth * 0.11f),
                        pageSpacing = 14.dp,
                        beyondBoundsPageCount = 1,
                        modifier = Modifier.fillMaxWidth().height(cardH)
                    ) { page ->
                        val name = names[page]
                        val bitmap = remember(name) {
                            runCatching {
                                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                                context.assets.open("assets/box1/photos/$name").use {
                                    BitmapFactory.decodeStream(it, null, options)
                                }?.asImageBitmap()
                            }.getOrNull()
                        }
                        val away = ((pager.currentPage - page) + pager.currentPageOffsetFraction)
                            .absoluteValue.coerceIn(0f, 1f)
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                val scale = 1f - 0.06f * away
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - 0.35f * away
                            }
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))
                                    ),
                                    RoundedCornerShape(32.dp)
                                )
                                .padding(8.dp)
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap, null,
                                    Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                    AnimatedVisibility(
                        showArrows && pager.currentPage > 0,
                        Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                .clickable { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
                        }
                    }
                    AnimatedVisibility(
                        showArrows && pager.currentPage < names.lastIndex,
                        Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                .clickable {
                                    scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.ArrowBack, null,
                                Modifier.graphicsLayer { rotationZ = 180f },
                                tint = Color.White
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { dot ->
                        Box(
                            Modifier.padding(horizontal = 3.dp)
                                .size(if (dot == 2) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (dot == 2) 0.9f else 0.28f))
                        )
                    }
                    Text(
                        "${pager.currentPage + 1} of ${names.size}",
                        color = Color(0xFFFFE8DC),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    repeat(3) { dot ->
                        Box(
                            Modifier.padding(horizontal = 3.dp)
                                .size(if (dot == 0) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (dot == 0) 0.9f else 0.28f))
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun Home(photo: ImageBitmap?, cover: ImageBitmap?, onOpen: (Int) -> Unit) {
    val card = cover
    Box(Modifier.fillMaxSize()) {
        HomeGlow()
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Rise(Modifier.fillMaxWidth(), 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(photo)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Hey Dhrutuu", color = Color.White,
                            fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Chapter 2", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                    }
                }
            }

            Rise(Modifier.fillMaxWidth(), 120) {
                val float by rememberInfiniteTransition(label = "card").animateFloat(
                    0f, 1f,
                    infiniteRepeatable(tween(4600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "float"
                )
                Box(
                    Modifier.fillMaxWidth().height(250.dp)
                        .graphicsLayer { translationY = (float - 0.5f) * 8f * density }
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .background(Accent)
                        .clickable { onOpen(1) }
                ) {
                    if (card != null) {
                        Image(card, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Box(Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6240514)))
                    ))
                    Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                        Text("Memories", color = Color.White,
                            fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Photos & videos", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            }

            Rise(Modifier.fillMaxWidth(), 220) {
                Text("your surprises", color = Color.White,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            Rise(Modifier.fillMaxWidth(), 300) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AppCard(sections[1], Modifier.weight(1f)) { onOpen(2) }
                    AppCard(sections[2], Modifier.weight(1f)) { onOpen(3) }
                }
            }
            Rise(Modifier.fillMaxWidth(), 400) {
                AppCard(sections[3], Modifier.fillMaxWidth()) { onOpen(4) }
            }
        }
    }
}

@Composable
private fun HomeGlow() {
    val shift by rememberInfiniteTransition(label = "glow").animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "shift"
    )
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF3A0A22), Color(0xFF240514), Color(0xFF12030A)))
        )
    ) {
        Box(
            Modifier
                .size(300.dp)
                .offset(x = (-90).dp + (shift * 28).dp, y = (-70).dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x73A8325F), Color.Transparent)),
                    CircleShape
                )
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(240.dp)
                .offset(x = 50.dp, y = 40.dp - (shift * 20).dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x33FF9A9E), Color.Transparent)),
                    CircleShape
                )
        )
    }
}

@Composable
private fun Avatar(photo: ImageBitmap?) {
    val spin by rememberInfiniteTransition(label = "ring").animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "spin"
    )
    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { rotationZ = spin }) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFE0457B), Color(0xFFFF9A9E), Color(0xFF5A0F2E), Color(0xFFE0457B))
                ),
                startAngle = 0f,
                sweepAngle = 300f,
                useCenter = false,
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        if (photo != null) {
            Image(
                photo, "Dhrutuu",
                Modifier.size(52.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun Rise(modifier: Modifier = Modifier, delayMs: Int, content: @Composable () -> Unit) {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        shown.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    Box(
        modifier.graphicsLayer {
            alpha = shown.value
            translationY = (1f - shown.value) * 18f * density
        }
    ) { content() }
}

@Composable
private fun AppCard(section: Section, modifier: Modifier, onClick: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "icon").animateFloat(
        1f, 1.06f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .background(BarColor)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Box(
            Modifier.size(46.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }
                .clip(RoundedCornerShape(14.dp)).background(section.color),
            contentAlignment = Alignment.Center
        ) {
            Icon(section.icon, null, tint = Color.White)
        }
        Spacer(Modifier.height(14.dp))
        Text(section.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(section.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}

@Composable
private fun DetailPage(section: Section, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Dark)) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Text(section.title, color = Color.White,
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(110.dp).clip(CircleShape).background(section.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(section.icon, null, Modifier.size(52.dp), tint = Color.White)
            }
            Spacer(Modifier.height(20.dp))
            Text("coming soon✨", color = Color.White, fontSize = 20.sp)
        }
    }
}
