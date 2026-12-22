package lk.jobsrilanka.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import lk.jobsrilanka.app.data.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    val context = LocalContext.current
    var allAds by remember { mutableStateOf(AppRepository.getAds(context)) }
    var search by remember { mutableStateOf("") }
    var selectedMainCat by remember { mutableStateOf<String?>(null) }
    var selectedProvince by remember { mutableStateOf<String?>(null) }
    var selectedCity by remember { mutableStateOf<String?>(null) }
    var unreadCount by remember { mutableStateOf(AppRepository.unreadInboxCount(context)) }
    val user = AppRepository.getUser(context)

    LaunchedEffect(Unit) {
        allAds = AppRepository.getAds(context)
        unreadCount = AppRepository.unreadInboxCount(context)
    }

    val infinite = rememberInfiniteTransition(label = "grad")
    val c1 by infinite.animateColor(
        initialValue = Color(0xFF1A237E),
        targetValue = Color(0xFF283593),
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse),
        label = "c1"
    )
    val c2 by infinite.animateColor(
        initialValue = Color(0xFF3949AB),
        targetValue = Color(0xFF00897B),
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "c2"
    )

    val filtered = allAds.filter { ad ->
        val notExpired = ad.expiresAt > System.currentTimeMillis()
        val isVisible = ad.status == "active"
        val matchMain = selectedMainCat == null || ad.mainCategory == selectedMainCat
        val matchProv = selectedProvince == null || ad.province == selectedProvince
        val matchCity = selectedCity == null || ad.city == selectedCity
        val q = search.trim().lowercase()
        val matchSearch = q.isEmpty() || ad.title.lowercase().contains(q) || ad.description.lowercase().contains(q) || ad.city.lowercase().contains(q) || ad.subCategory.lowercase().contains(q)
        notExpired && isVisible && matchMain && matchProv && matchCity && matchSearch
    }.sortedByDescending { if (it.packageType == "premium") 2 else if (it.packageType == "basic") 1 else 0 }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (user.isLoggedIn) nav.navigate("post")
                    else nav.navigate("login/post")
                },
                containerColor = Color(0xFFFF6D00),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Post Ad")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(c1, c2))).padding(16.dp)) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("LK Market & Jobs 🇱🇰", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                if (user.isLoggedIn) "ආයුබෝවන්, ${user.name}" else "රැකියා · වාහන · බඩු · ඉඩම් · පෝන්",
                                color = Color(0xFFD6E8FF), fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (user.isOwner) {
                                IconButton(onClick = { nav.navigate("admin") }) {
                                    Icon(Icons.Default.Star, "Owner Admin", tint = Color(0xFFFFD54F))
                                }
                            }
                            Box {
                                IconButton(onClick = { nav.navigate("inbox") }) {
                                    Icon(Icons.Default.Email, "Inbox", tint = Color.White)
                                }
                                if (unreadCount > 0) {
                                    Box(
                                        Modifier.align(Alignment.TopEnd).size(16.dp).clip(CircleShape).background(Color.Red),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$unreadCount", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            IconButton(onClick = {
                                if (user.isLoggedIn) nav.navigate("myads") else nav.navigate("login/myads")
                            }) { Icon(Icons.Default.List, "MyAds", tint = Color.White) }
                            IconButton(onClick = { nav.navigate("profile") }) {
                                Icon(Icons.Default.Person, "Profile", tint = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = search, onValueChange = { search = it },
                        placeholder = { Text("ඕනෑම දෙයක් සොයන්න...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF1A237E)) },
                        singleLine = true, shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MainCatChip("✨ සියල්ල", selectedMainCat == null) { selectedMainCat = null }
                MAIN_CATEGORIES.forEach { cat ->
                    MainCatChip("${cat.emoji} ${cat.title}", selectedMainCat == cat.id) {
                        selectedMainCat = if (selectedMainCat == cat.id) null else cat.id
                    }
                }
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = selectedProvince == null, onClick = { selectedProvince = null; selectedCity = null }, label = { Text("සියලු පළාත්") })
                PROVINCES.forEach { p ->
                    FilterChip(selected = selectedProvince == p, onClick = { selectedProvince = if (selectedProvince == p) null else p; selectedCity = null }, label = { Text(p.substringBefore(" (")) })
                }
            }

            if (selectedProvince != null) {
                val cities = PROVINCE_CITIES[selectedProvince] ?: emptyList()
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = { selectedCity = null }, label = { Text("සියලු නගර") })
                    cities.forEach { c ->
                        FilterChip(selected = selectedCity == c, onClick = { selectedCity = if (selectedCity == c) null else c }, label = { Text(c.substringBefore(" (")) })
                    }
                }
            }

            Text("දැන්වීම්: ${filtered.size}", Modifier.padding(horizontal = 16.dp, vertical = 4.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Crossfade(targetState = filtered, label = "cf") { list ->
                if (list.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("දැන්වීම් හමු නොවීය 🔍") }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list, key = { it.id }) { ad ->
                            MarketCard(ad) { nav.navigate("detail/${ad.id}") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainCatChip(title: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(targetValue = if (selected) Color(0xFFFF6D00) else MaterialTheme.colorScheme.surface, label = "bg")
    val fg by animateColorAsState(targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, label = "fg")
    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(bg).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Text(title, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun MarketCard(ad: Ad, onClick: () -> Unit) {
    val emoji = when (ad.mainCategory) {
        "JOBS" -> "💼"; "VEHICLES" -> "🚗"; "PROPERTY" -> "🏠"
        "HOME_GOODS" -> "🛋️"; "PHONES" -> "📱"; else -> "📦"
    }
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column {
            Box(Modifier.fillMaxWidth().height(110.dp).background(Brush.linearGradient(listOf(Color(0xFFE8EAF6), Color(0xFFE0F2F1)))), contentAlignment = Alignment.Center) {
                if (ad.images.isNotEmpty()) {
                    val model = if (ad.images.first().startsWith("/")) File(ad.images.first()) else ad.images.first()
                    AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(emoji, fontSize = 40.sp)
                }
                if (ad.packageType == "premium") {
                    Surface(color = Color(0xFFFFB300), shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                        Text("⭐ TOP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Column(Modifier.padding(10.dp)) {
                Text(ad.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(ad.priceText, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFFFF6D00), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("📍 ${ad.city.substringBefore(" (")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text(ad.subCategory, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
