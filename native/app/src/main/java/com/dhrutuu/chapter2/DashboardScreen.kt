package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Matrix
import android.media.MediaPlayer
import android.content.Context
import android.media.ExifInterface
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.IOException
import kotlinx.coroutines.delay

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
            context.assets.open("assets/box1cover.jpg").use {
                BitmapFactory.decodeStream(it, null, options)
            }?.asImageBitmap()
        }.getOrNull()
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(Modifier.fillMaxSize().background(Dark)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(open, label = "page") { page ->
                    if (page == 0) Home(photo, cover) { open = it }
                    else if (page == 1) BoxOne(photo) { open = 0 }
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
private fun BoxOne(photo: ImageBitmap?, onBack: () -> Unit) {
    var play by remember { mutableStateOf(false) }
    var photos by remember { mutableStateOf(false) }
    BoxOneSong(play)
    if (!photos) {
        Gramophone(photo, onPlay = { play = true }, onDone = { photos = true })
    } else {
        MemoryPhotos(onBack = onBack)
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
private fun MemoryPhotos(onBack: () -> Unit) {
    val context = LocalContext.current
    val media = remember {
        val photoNames = context.assets.list("assets/box1/photos").orEmpty()
            .filter {
                val ext = it.substringAfterLast('.', "").lowercase()
                ext in setOf("jpg", "jpeg", "png", "webp")
            }
            .map { MemoryMedia("assets/box1/photos/$it", false) }
        val videoNames = context.assets.list("assets/box1/videos").orEmpty()
            .filter {
                val ext = it.substringAfterLast('.', "").lowercase()
                ext in setOf("mp4", "3gp", "webm")
            }
            .map { MemoryMedia("assets/box1/videos/$it", true) }
        val photos = photoNames.sortedBy { it.path }.toMutableList()
        val videos = videoNames.sortedBy { it.path }
        buildList {
            var photoIndex = 0
            videos.forEachIndexed { videoIndex, video ->
                val photosBeforeVideo = ((videoIndex + 1) * photos.size) / videos.size
                while (photoIndex < photosBeforeVideo) {
                    add(photos[photoIndex++])
                }
                add(video)
            }
            while (photoIndex < photos.size) {
                add(photos[photoIndex++])
            }
        }
    }
    var index by remember { mutableIntStateOf(0) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val current = media.getOrNull(index)

    Column(Modifier.fillMaxSize().boxBackdrop()) {
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✦", color = Color(0xFFFFD2E2), fontSize = 13.sp)
                Spacer(Modifier.width(7.dp))
                Text(
                    "A LITTLE TIME CAPSULE",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(7.dp))
                Text("✦", color = Color(0xFFFFD2E2), fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Over 1 year of Memories",
                color = Color.White,
                fontSize = 23.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Little moments, kept close forever",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp
            )
        }

        if (media.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Favorite, null,
                        tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Photos will come here",
                        color = Color.White.copy(alpha = 0.75f), fontSize = 16.sp)
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val previous = media.getOrNull(index - 1)
                val next = media.getOrNull(index + 1)

                if (previous != null) {
                    MemorySidePreview(
                        context = context,
                        media = previous,
                        modifier = Modifier.align(Alignment.CenterStart).width(62.dp).fillMaxHeight(0.62f)
                            .offset(x = (-28).dp).graphicsLayer {
                                rotationZ = 5f
                                alpha = 0.72f
                            }.clickable { index-- }
                    )
                }
                if (next != null) {
                    MemorySidePreview(
                        context = context,
                        media = next,
                        modifier = Modifier.align(Alignment.CenterEnd).width(62.dp).fillMaxHeight(0.62f)
                            .offset(x = 28.dp).graphicsLayer {
                                rotationZ = -5f
                                alpha = 0.72f
                            }.clickable { index++ }
                    )
                }

                Box(
                    Modifier.align(Alignment.Center).fillMaxWidth(0.82f).fillMaxHeight(0.90f)
                        .graphicsLayer {
                            translationX = dragX
                            translationY = dragY
                            rotationZ = (dragX / 28f).coerceIn(-8f, 8f)
                            scaleX = (1f - dragY.coerceAtLeast(0f).div(1600f)).coerceAtLeast(0.92f)
                            scaleY = (1f - dragY.coerceAtLeast(0f).div(1600f)).coerceAtLeast(0.92f)
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(24.dp))
                        .pointerInput(index, media.size) {
                            detectDragGestures(
                                onDrag = { _, amount ->
                                    dragX += amount.x
                                    dragY += amount.y
                                },
                                onDragEnd = {
                                    if (dragY > 150f) {
                                        onBack()
                                    } else if (dragX < -90f && index < media.lastIndex) {
                                        index++
                                    } else if (dragX > 90f && index > 0) {
                                        index--
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                }
                            )
                        }
                ) {
                    Crossfade(current, label = "memory") { item ->
                        if (item?.isVideo == true) {
                            AssetMemoryVideo(item.path, Modifier.fillMaxSize())
                        } else {
                            val bitmap = remember(item?.path) {
                                item?.path?.let {
                                    runCatching { decodeMemoryBitmap(context, it, 2)?.asImageBitmap() }
                                        .getOrNull()
                                }
                            }
                            if (bitmap != null) {
                                Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            } else {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Unable to load photo",
                                        color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.weight(0.18f).fillMaxHeight().clickable {
                            if (index > 0) index--
                        }
                    )
                    Spacer(Modifier.weight(0.64f).fillMaxHeight())
                    Box(
                        Modifier.weight(0.18f).fillMaxHeight().clickable {
                            if (index < media.lastIndex) index++
                        }
                    )
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (current?.isVideo == true) "A moving memory" else "A favorite moment",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp
                    )
                    Text(
                        "${(index + 1).toString().padStart(2, '0')}  /  ${media.size}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        Modifier.fillMaxWidth((index + 1f) / media.size).fillMaxHeight()
                            .background(Color(0xFFFFC2D4))
                    )
                }
            }
        }
    }
}

private data class MemoryMedia(val path: String, val isVideo: Boolean)

private fun decodeMemoryBitmap(context: Context, path: String, sampleSize: Int): Bitmap? {
    val bitmap = context.assets.open(path).use { input ->
        BitmapFactory.decodeStream(
            input,
            null,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        )
    } ?: return null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return bitmap

    val orientation = runCatching {
        context.assets.open(path).use { ExifInterface(it).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        ) }
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val transform = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> transform.postRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            transform.postRotate(90f)
            transform.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_90 -> transform.postRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            transform.postRotate(270f)
            transform.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> transform.postRotate(270f)
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, transform, true)
}

@Composable
private fun AssetMemoryVideo(path: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var playbackFailed by remember(path) { mutableStateOf(false) }
    val videoView = remember(context, path) {
        AssetVideoSurface(context) { playbackFailed = true }.apply { setAsset(path) }
    }

    DisposableEffect(videoView, owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> videoView.pausePlayback()
                Lifecycle.Event.ON_START -> videoView.resumePlayback()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            videoView.release()
        }
    }

    Box(modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { videoView },
            update = { it.setAsset(path) }
        )
        if (playbackFailed) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Unable to play this video", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

private class AssetVideoSurface(
    context: Context,
    private val onPlaybackError: () -> Unit
) : SurfaceView(context), SurfaceHolder.Callback {
    private var assetPath: String? = null
    private var player: MediaPlayer? = null
    private var prepared = false
    private var shouldPlay = true

    init {
        holder.addCallback(this)
    }

    fun setAsset(path: String) {
        if (assetPath == path) return
        assetPath = path
        releasePlayer()
        preparePlayer()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        preparePlayer()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        releasePlayer()
    }

    fun pausePlayback() {
        shouldPlay = false
        player?.let { if (it.isPlaying) it.pause() }
    }

    fun resumePlayback() {
        shouldPlay = true
        player?.let { if (prepared && !it.isPlaying) it.start() }
    }

    fun release() {
        holder.removeCallback(this)
        releasePlayer()
    }

    private fun preparePlayer() {
        val path = assetPath ?: return
        if (!holder.surface.isValid || player != null) return

        val candidate = MediaPlayer()
        try {
            context.assets.openFd(path).use { descriptor ->
                candidate.setDataSource(
                    descriptor.fileDescriptor,
                    descriptor.startOffset,
                    descriptor.length
                )
            }
            candidate.setDisplay(holder)
            candidate.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
            candidate.isLooping = true
            candidate.setOnPreparedListener {
                prepared = true
                if (shouldPlay) it.start()
            }
            candidate.setOnErrorListener { _, _, _ ->
                prepared = false
                onPlaybackError()
                true
            }
            player = candidate
            candidate.prepareAsync()
        } catch (error: IOException) {
            candidate.release()
            onPlaybackError()
        } catch (error: IllegalArgumentException) {
            candidate.release()
            onPlaybackError()
        } catch (error: IllegalStateException) {
            candidate.release()
            onPlaybackError()
        } catch (error: SecurityException) {
            candidate.release()
            onPlaybackError()
        }
    }

    private fun releasePlayer() {
        val activePlayer = player ?: return
        player = null
        prepared = false
        activePlayer.release()
    }
}

@Composable
private fun MemorySidePreview(
    context: android.content.Context,
    media: MemoryMedia,
    modifier: Modifier
) {
    val bitmap = remember(media.path) {
        if (media.isVideo) null else
            runCatching { decodeMemoryBitmap(context, media.path, 4)?.asImageBitmap() }.getOrNull()
    }

    Box(
        modifier.clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF6E1B3D))
            .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(
                if (media.isVideo) Icons.Filled.PlayArrow else Icons.Filled.Favorite,
                null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun Home(photo: ImageBitmap?, cover: ImageBitmap?, onOpen: (Int) -> Unit) {
    val card = cover ?: photo
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (photo != null) {
                Image(photo, "Dhrutuu", Modifier.size(52.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Hey Dhrutuu", color = Color.White,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Chapter 2", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }
        }

        Box(
            Modifier.fillMaxWidth().height(250.dp)
                .clip(RoundedCornerShape(24.dp))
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

        Text("your surprises", color = Color.White,
            fontSize = 17.sp, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AppCard(sections[1], Modifier.weight(1f)) { onOpen(2) }
            AppCard(sections[2], Modifier.weight(1f)) { onOpen(3) }
        }
        AppCard(sections[3], Modifier.fillMaxWidth()) { onOpen(4) }
    }
}

@Composable
private fun AppCard(section: Section, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(BarColor)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Box(
            Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(section.color),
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
