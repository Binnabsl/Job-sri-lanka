@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package lk.jobsrilanka.app

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun LoginScreen(nav: NavController, redirect: String) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf<String>("") }
    var cred by remember { mutableStateOf<String>("") }
    var pass by remember { mutableStateOf<String>("") }
    val op = remember { Repo.getOwnerProfile(ctx) }

    fun doLogin(n: String, c: String, p: String) {
        val isOwner = Repo.isOwnerCred(c)
        if (isOwner && op.pass.isNotBlank() && p != op.pass) {
            Toast.makeText(ctx, "👑 Owner Password වැරදියි!", Toast.LENGTH_SHORT).show(); return
        }
        val isEmail = c.contains("@")
        Repo.saveUser(ctx, UserProfile(if (isOwner) op.name else n.trim(), if (isEmail) "" else c.trim(), if (isEmail) c.trim() else "", true, isOwner))
        Toast.makeText(ctx, if (isOwner) "👑 Owner Logged In!" else "✅ Logged In!", Toast.LENGTH_SHORT).show()
        val dest = if (redirect == "home") "home" else redirect
        nav.navigate(dest) { popUpTo("home") }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(T("Login / ඇතුළු වන්න","உள்நுழைவு","Login"), fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(Loc.current == "si", { Repo.setLang(ctx, "si") }, { Text("සිංහල") })
                FilterChip(Loc.current == "ta", { Repo.setLang(ctx, "ta") }, { Text("தமிழ்") })
                FilterChip(Loc.current == "en", { Repo.setLang(ctx, "en") }, { Text("English") })
            }
            Text("🇱🇰 LK MARKET & JOBS", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(name, { name = it }, label = { Text(T("නම","பெயர்","Name")) }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(cred, { cred = it }, label = { Text("Phone (0761928633) / Gmail") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(pass, { pass = it }, label = { Text(T("මතුරුපදය (Owner ට පමණි)","கடவுச்சொல் (Owner)","Password (Owner only)")) }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { if (name.isBlank() || cred.length < 7) Toast.makeText(ctx, "Fill Name & Phone/Email", Toast.LENGTH_SHORT).show() else doLogin(name, cred, pass) }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) {
                Text(T("✅ ඇතුළු වන්න","✅ உள்நுழைக","✅ Login"), color = Color.White, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = { doLogin(name.ifBlank { "Guest User" }, cred.ifBlank { "0770000001" }, "") }, modifier = Modifier.fillMaxWidth()) {
                Text(T("⚡ ඉක්මන් Login (Quick User)","⚡ விரைவு உள்நுழைவு","⚡ Quick User Login"))
            }
        }
    }
}

@Composable
fun HomeScreen(nav: NavController, onPromoClick: (PromoAlert?) -> Unit) {
    val ctx = LocalContext.current
    var ads by remember { mutableStateOf<List<Ad>>(Repo.getAds(ctx)) }
    var promos by remember { mutableStateOf<List<PromoAlert>>(Repo.getPromos(ctx)) }
    var search by remember { mutableStateOf<String>("") }
    var selCat by remember { mutableStateOf<String?>(null) }
    var selProv by remember { mutableStateOf<String?>(null) }
    var selCity by remember { mutableStateOf<String?>(null) }
    var unread by remember { mutableStateOf<Int>(Repo.unreadCount(ctx)) }
    val user = Repo.getUser(ctx)

    LaunchedEffect(Unit) {
        while (true) {
            Repo.syncAll(ctx)
            delay(1200L)
            ads = Repo.getAds(ctx); promos = Repo.getPromos(ctx); unread = Repo.unreadCount(ctx)
            delay(6000L)
        }
    }

    val filtered = ads.filter {
        it.expiresAt > System.currentTimeMillis() && it.status == "active" &&
        (selCat == null || it.mainCat == selCat) &&
        (selProv == null || it.province == selProv) &&
        (selCity == null || it.city == selCity) &&
        (search.isBlank() || it.title.lowercase().contains(search.lowercase()) || it.city.lowercase().contains(search.lowercase()))
    }.sortedByDescending { if (it.pkg == "premium") 2 else if (it.pkg == "basic") 1 else 0 }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (user.isLoggedIn) nav.navigate("post") else nav.navigate("login/post") },
                containerColor = Color(0xFFFF6D00), contentColor = Color.White, shape = RoundedCornerShape(16.dp)
            ) { Icon(Icons.Default.Add, "Post") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF1A237E), Color(0xFF00897B)))).padding(14.dp)) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("LK Market & Jobs 🇱🇰", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text(if (user.isLoggedIn) "Hi, ${user.name}" else "රැකියා · වාහන · බඩු · ඉඩම් · පෝන්", color = Color(0xFFD6E8FF), fontSize = 11.sp)
                        }
                        Row {
                            if (user.isOwner) IconButton({ nav.navigate("admin") }) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFD54F)) }
                            Box {
                                IconButton({ nav.navigate("inbox") }) { Icon(Icons.Default.Email, null, tint = Color.White) }
                                if (unread > 0) Box(Modifier.align(Alignment.TopEnd).size(16.dp).clip(CircleShape).background(Color.Red), contentAlignment = Alignment.Center) { Text("$unread", color = Color.White, fontSize = 9.sp) }
                            }
                            IconButton({ if (user.isLoggedIn) nav.navigate("myads") else nav.navigate("login/myads") }) { Icon(Icons.Default.List, null, tint = Color.White) }
                            IconButton({ nav.navigate("profile") }) { Icon(Icons.Default.Person, null, tint = Color.White) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        search, { search = it }, placeholder = { Text("සොයන්න...") }, singleLine = true, shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (promos.isNotEmpty()) {
                val p = promos.first()
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp).clickable { onPromoClick(p) },
                    shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (p.photo.isNotBlank()) {
                            val m = if (p.photo.startsWith("/")) File(p.photo) else p.photo
                            AsyncImage(model = m, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)))
                        } else Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFF6D00)), contentAlignment = Alignment.Center) { Text("📢", fontSize = 20.sp) }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("👑 PROMO: ${p.title}", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(p.desc, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (p.price.isNotBlank()) Text(p.price, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selCat == null, { selCat = null }, { Text("✨ All") })
                MAIN_CATS.forEach { c -> FilterChip(selCat == c.id, { selCat = if (selCat == c.id) null else c.id }, { Text("${c.emoji} ${mainCatTitle(c.id)}") }) }
            }

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selProv == null, { selProv = null; selCity = null }, { Text(T("සියලු පළාත්","மாகாணங்கள்","Provinces")) })
                PROVINCES.forEach { p -> FilterChip(selProv == p, { selProv = if (selProv == p) null else p; selCity = null }, { Text(provShort(p)) }) }
            }

            if (selProv != null) {
                val cities = PROVINCE_CITIES[selProv] ?: emptyList()
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip({ selCity = null }, { Text("All Cities") })
                    cities.forEach { c -> FilterChip(selCity == c, { selCity = if (selCity == c) null else c }, { Text(cityShort(c)) }) }
                }
            }

            Text("Ads: ${filtered.size}", Modifier.padding(horizontal = 14.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

            LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { ad ->
                    Card(Modifier.fillMaxWidth().clickable { nav.navigate("detail/${ad.id}") }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column {
                            Box(Modifier.fillMaxWidth().height(100.dp).background(Color(0xFFE8EAF6)), contentAlignment = Alignment.Center) {
                                if (ad.images.isNotEmpty()) {
                                    val m = if (ad.images.first().startsWith("/")) File(ad.images.first()) else ad.images.first()
                                    AsyncImage(model = m, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else Text(if (ad.mainCat == "JOBS") "💼" else if (ad.mainCat == "VEHICLES") "🚗" else "📦", fontSize = 36.sp)
                                if (ad.pkg == "premium") Surface(color = Color(0xFFFFB300), shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopStart).padding(4.dp)) { Text("⭐ TOP", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) }
                            }
                            Column(Modifier.padding(8.dp)) {
                                Text(ad.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                                Text(ad.price, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFFFF6D00), maxLines = 1)
                                Text("📍 ${cityShort(ad.city)}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PostAdScreen(nav: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = Repo.getUser(ctx)
    if (!user.isLoggedIn) { LaunchedEffect(Unit) { nav.navigate("login/post") }; return }

    val freeMode = remember { Repo.isFreeMode(ctx) }
    val pkgs = remember { if (freeMode) PKGS else PKGS.filter { it.price > 0 } }
    var mainCat by remember { mutableStateOf<String>(MAIN_CATS.first().id) }
    var subCat by remember { mutableStateOf<String>(SUB_CATS[MAIN_CATS.first().id]!!.first()) }
    var title by remember { mutableStateOf<String>("") }
    var desc by remember { mutableStateOf<String>("") }
    var prov by remember { mutableStateOf<String>(PROVINCES.first()) }
    var city by remember { mutableStateOf<String>(PROVINCE_CITIES[PROVINCES.first()]!!.first()) }
    var price by remember { mutableStateOf<String>("") }
    var phone by remember { mutableStateOf<String>(user.phone.ifBlank { "0770000000" }) }
    var pkg by remember { mutableStateOf<Pkg>(pkgs.first()) }
    var images by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var posting by remember { mutableStateOf<Boolean>(false) }
    var doneId by remember { mutableStateOf<String?>(null) }
    var doneStatus by remember { mutableStateOf<String>("active") }
    var donePkg by remember { mutableStateOf<String>("free") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris -> if (uris.isNotEmpty()) images = (images + uris).take(5) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("අලුත් දැන්වීමක්", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MAIN_CATS.forEach { c ->
                    val sel = mainCat == c.id
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(if (sel) Color(0xFFFF6D00) else MaterialTheme.colorScheme.surfaceVariant).clickable { mainCat = c.id; subCat = SUB_CATS[c.id]!!.first() }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("${c.emoji} ${mainCatTitle(c.id)}", color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (SUB_CATS[mainCat] ?: emptyList()).forEach { s -> FilterChip(subCat == s, { subCat = s }, { Text(s, fontSize = 12.sp) }) }
            }
            OutlinedTextField(title, { title = it }, label = { Text("මාතෘකාව *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc, { desc = it }, label = { Text("විස්තරය *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            OutlinedButton({ picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("📷 ඡායාරූප එකතු කරන්න (${images.size}/5)") }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PROVINCES.forEach { p -> FilterChip(prov == p, { prov = p; city = PROVINCE_CITIES[p]!!.first() }, { Text(provShort(p)) }) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (PROVINCE_CITIES[prov] ?: emptyList()).forEach { c -> FilterChip(city == c, { city = c }, { Text(cityShort(c)) }) }
            }
            OutlinedTextField(price, { price = it }, label = { Text("මිල / වැටුප") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(phone, { phone = it }, label = { Text("දුරකථන අංකය *") }, modifier = Modifier.fillMaxWidth())
            Text(if (freeMode) "🎁 Free Mode: නොමිලේ දාන්න පුළුවන්" else "💰 පැකේජය තෝරන්න:", fontWeight = FontWeight.Bold)
            pkgs.forEach { p ->
                val sel = pkg.id == p.id
                Card(Modifier.fillMaxWidth().clickable { pkg = p }, colors = CardDefaults.cardColors(containerColor = if (sel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(pkgTitle(p), fontWeight = FontWeight.Bold)
                        Text("දින ${p.days}")
                    }
                }
            }
            Button(
                onClick = {
                    if (posting) return@Button
                    if (title.isBlank() || desc.isBlank() || phone.isBlank()) { Toast.makeText(ctx, "Fill required fields", Toast.LENGTH_SHORT).show(); return@Button }
                    posting = true
                    scope.launch {
                        delay(5000L)
                        val paths = images.map { Repo.saveLocalImage(ctx, it) }
                        val nid = Repo.newId()
                        val st = if (pkg.price > 0) "pending_payment" else "active"
                        Repo.addAd(ctx, Ad(nid, title.trim(), desc.trim(), mainCat, subCat, prov, city, price.ifBlank { "Negotiable" }, "New", phone.trim(), user.name, paths, pkg.id, st, System.currentTimeMillis() + pkg.days * 86400000L))
                        doneId = nid; doneStatus = st; donePkg = pkg.id; posting = false
                    }
                },
                enabled = !posting, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
            ) { Text("දැන්වීම පළ කරන්න", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }

    if (posting || doneId != null) {
        Dialog(onDismissRequest = {}) {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (posting) {
                        CircularProgressIndicator(Modifier.size(64.dp), color = Color(0xFFFF6D00), strokeWidth = 6.dp)
                        Text("ඇඩ් එක පළ කරමින්... (තත්පර 5)", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    } else {
                        Box(Modifier.size(80.dp).clip(CircleShape).background(Color(0xFF16A34A)), contentAlignment = Alignment.Center) { Text("✅", fontSize = 40.sp) }
                        Text("ඇඩ් එක වැටුණා!", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color(0xFF16A34A))
                        if (doneStatus == "pending_payment") {
                            Button({ val id = doneId; doneId = null; if (id != null) nav.navigate("pay/$id/$donePkg") { popUpTo("post") { inclusive = true } } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) { Text("💳 දැන් ගෙවන්න (Pay Now)", color = Color.White, fontWeight = FontWeight.Bold) }
                        } else {
                            Button({ doneId = null; nav.popBackStack() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))) { Text("✅ OK", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(nav: NavController, adId: String) {
    val ctx = LocalContext.current
    val ad = remember { Repo.getAds(ctx).firstOrNull { it.id == adId } }
    var showMsg by remember { mutableStateOf<Boolean>(false) }
    var msg by remember { mutableStateOf<String>("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("විස්තරය", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        if (ad == null) Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Not found") }
        else Column(Modifier.padding(pad).padding(14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("${mainCatTitle(ad.mainCat)} · ${ad.subCat}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(ad.title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("📍 ${cityShort(ad.city)} · ${provShort(ad.province)}")
                    Text(ad.price, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                }
            }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("විස්තරය", fontWeight = FontWeight.Bold)
                    Text(ad.desc)
                    Text("විකුණන්නා: ${ad.seller}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Button({ showMsg = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))) { Text("✉️ Inbox පණිවිඩයක් යවන්න", color = Color.White, fontWeight = FontWeight.Bold) }
            Button({ ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ad.phone}"))) }, modifier = Modifier.fillMaxWidth()) { Text("📞 අමතන්න (${ad.phone})", fontWeight = FontWeight.Bold) }
            Button({ val n = ad.phone.removePrefix("0"); ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/94$n"))) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))) { Text("💬 WhatsApp", color = Color.White, fontWeight = FontWeight.Bold) }
            OutlinedButton({ Repo.addReport(ctx, ReportRec(Repo.newId(), ad.id, ad.title, "Spam")); Toast.makeText(ctx, "Reported!", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth()) { Text("🚩 Report", color = Color.Red) }
        }
    }

    if (showMsg && ad != null) {
        AlertDialog(
            onDismissRequest = { showMsg = false },
            title = { Text("Inbox Message") },
            text = { OutlinedTextField(msg, { msg = it }, label = { Text("පණිවිඩය") }) },
            confirmButton = {
                TextButton({
                    if (msg.isNotBlank()) { Repo.addInbox(ctx, InboxMsg(Repo.newId(), ad.title, Repo.getUser(ctx).name.ifBlank { "Guest" }, msg, false)); msg = "" }
                    showMsg = false
                }) { Text("යවන්න") }
            },
            dismissButton = { TextButton({ showMsg = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun PaymentScreen(nav: NavController, adId: String, pkgId: String) {
    val ctx = LocalContext.current
    val ad = remember { Repo.getAds(ctx).firstOrNull { it.id == adId } }
    val pkg = PKGS.firstOrNull { it.id == pkgId } ?: PKGS[1]
    val bank = remember { Repo.getBank(ctx) }
    val ref = remember { "JSL-${adId.take(6).uppercase()}" }
    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(pkgTitle(pkg), fontWeight = FontWeight.Bold)
                Text(ad?.title ?: "")
                Text("Rs. ${pkg.price}.00", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE65100))
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("🏦 ${bank.bank} · ${bank.acc}", fontWeight = FontWeight.Bold)
                Text("Ref: $ref", color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
            }
        }
        Button({
            Repo.addPayment(ctx, PayRec(Repo.newId(), adId, ad?.title ?: "", pkg.id, pkg.price, "pending", ref))
            Toast.makeText(ctx, "✅ Payment sent to Owner!", Toast.LENGTH_LONG).show()
            nav.navigate("myads") { popUpTo("home") }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) { Text("✅ BOC Transfer කළා (Send)", color = Color.White, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun MyAdsScreen(nav: NavController) {
    val ctx = LocalContext.current
    var ads by remember { mutableStateOf<List<Ad>>(Repo.getAds(ctx)) }
    LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ads, key = { it.id }) { ad ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(ad.title, fontWeight = FontWeight.Bold)
                    Text("${ad.status} · ${ad.pkg}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ad.status == "pending_payment") Button({ nav.navigate("pay/${ad.id}/${ad.pkg}") }) { Text("Pay") }
                        OutlinedButton({ Repo.deleteAd(ctx, ad.id); ads = Repo.getAds(ctx) }) { Text("Delete", color = Color.Red) }
                    }
                }
            }
        }
    }
}

@Composable
fun InboxScreen(nav: NavController) {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf<List<InboxMsg>>(Repo.getInbox(ctx)) }
    LaunchedEffect(Unit) { Repo.markAllRead(ctx); list = Repo.getInbox(ctx) }
    if (list.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("📭 පණිවිඩ නැහැ") }
    else LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(list, key = { it.id }) { m ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text((if (m.isPromo) "👑 PROMO: " else "📩 ") + m.title, fontWeight = FontWeight.Bold, color = if (m.isPromo) Color(0xFFE65100) else MaterialTheme.colorScheme.primary)
                    Text("From: ${m.from}", fontSize = 11.sp)
                    Text(m.msg, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(nav: NavController, dark: Boolean, onDark: (Boolean) -> Unit) {
    val ctx = LocalContext.current
    val user = Repo.getUser(ctx)
    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🌐 Language", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(Loc.current == "si", { Repo.setLang(ctx, "si") }, { Text("සිංහල") })
                    FilterChip(Loc.current == "ta", { Repo.setLang(ctx, "ta") }, { Text("தமிழ்") })
                    FilterChip(Loc.current == "en", { Repo.setLang(ctx, "en") }, { Text("English") })
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🌙 Dark Mode", fontWeight = FontWeight.Bold); Switch(dark, onCheckedChange = onDark)
            }
        }
        Button({ nav.navigate("inbox") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))) { Text("📥 Inbox", color = Color.White, fontWeight = FontWeight.Bold) }
        if (user.isOwner) Button({ nav.navigate("admin") }, modifier = Modifier.fillMaxWidth()) { Text("👑 Owner Admin Panel", fontWeight = FontWeight.Bold) }
        if (user.isLoggedIn) Button({ Repo.saveUser(ctx, UserProfile()); nav.navigate("home") { popUpTo("home") { inclusive = true } } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))) { Text("Logout", color = Color.White) }
    }
}
