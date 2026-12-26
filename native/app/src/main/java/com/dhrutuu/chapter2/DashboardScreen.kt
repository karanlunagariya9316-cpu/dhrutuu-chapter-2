package com.dhrutuu.chapter2

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Dark = Color(0xFF240514)
private val BarColor = Color(0xFF3A0820)
private val Accent = Color(0xFFE0457B)

private class Section(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

private val sections = listOf(
    Section("Memories", "Photos & videos", Icons.Filled.Favorite, Color(0xFFE0457B)),
    Section("Letter", "Tara mate", Icons.Filled.Email, Color(0xFFE8765C)),
    Section("Gift", "Ek surprise", Icons.Filled.Star, Color(0xFF8E44AD)),
    Section("Surprise", "Jaldi avse", Icons.Filled.Lock, Color(0xFF7A1E48))
)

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

    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(Modifier.fillMaxSize().background(Dark)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(open, label = "page") { page ->
                    if (page == 0) Home(photo) { open = it }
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
private fun Home(photo: ImageBitmap?, onOpen: (Int) -> Unit) {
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
            if (photo != null) {
                Image(photo, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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

        Text("Tara surprises", color = Color.White,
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
            Text("Jaldi avse ✨", color = Color.White, fontSize = 20.sp)
        }
    }
}
