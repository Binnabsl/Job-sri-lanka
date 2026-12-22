package lk.jobsrilanka.app.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostAdScreen(nav: NavController) {
    val context = LocalContext.current
    val user = AppRepository.getUser(context)

    if (!user.isLoggedIn) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Login අවශ්‍යයි", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
                )
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🔒", fontSize = 48.sp)
                    Text("දැන්වීමක් පළ කිරීමට Login විය යුතුය", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("බලන්න Login ඕන නෑ. ඇඩ් එකක් දාන්න විතරයි Login වෙන්න ඕනේ.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { nav.navigate("login/post") { popUpTo("home") } }, modifier = Modifier.fillMaxWidth()) {
                        Text("Login වන්න")
                    }
                }
            }
        }
        return
    }

    val freeMode = remember { AppRepository.isFreeMode(context) }
    val availablePackages = remember { if (freeMode) PACKAGES else PACKAGES.filter { it.price > 0 } }

    var mainCat by remember { mutableStateOf(MAIN_CATEGORIES.first()) }
    var subCat by remember { mutableStateOf(SUB_CATEGORIES[MAIN_CATEGORIES.first().id]!!.first()) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedProvince by remember { mutableStateOf(PROVINCES.first()) }
    var selectedCity by remember { mutableStateOf(PROVINCE_CITIES[PROVINCES.first()]!!.first()) }
    var priceText by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("New") }
    var contact by remember { mutableStateOf(user.phone.ifBlank { "0770000000" }) }
    var sellerName by remember { mutableStateOf(user.name) }
    var selectedPkg by remember { mutableStateOf(availablePackages.first()) }
    var images by remember { mutableStateOf<List<Uri>>(emptyList()) }

    var provMenu by remember { mutableStateOf(false) }
    var cityMenu by remember { mutableStateOf(false) }
    var subMenu by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) images = (images + uris).take(5)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("අලුත් දැන්වීමක් දාන්න", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ප්‍රධාන කාණ්ඩය:", fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MAIN_CATEGORIES.forEach { cat ->
                    val sel = mainCat.id == cat.id
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (sel) Color(0xFFFF6D00) else MaterialTheme.colorScheme.surfaceVariant).clickable { mainCat = cat; subCat = SUB_CATEGORIES[cat.id]?.firstOrNull() ?: "Other" }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text("${cat.emoji} ${cat.title}", color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            val subs = SUB_CATEGORIES[mainCat.id] ?: emptyList()
            ExposedDropdownMenuBox(expanded = subMenu, onExpandedChange = { subMenu = !subMenu }) {
                OutlinedTextField(value = subCat, onValueChange = {}, readOnly = true, label = { Text("උප කාණ්ඩය") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(subMenu) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                ExposedDropdownMenu(expanded = subMenu, onDismissRequest = { subMenu = false }) {
                    subs.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { subCat = s; subMenu = false }) }
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("මාතෘකාව *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("විස්තරය *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 3)

            OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("ඡායාරූප එකතු කරන්න (${images.size}/5)")
            }

            ExposedDropdownMenuBox(expanded = provMenu, onExpandedChange = { provMenu = !provMenu }) {
                OutlinedTextField(value = selectedProvince, onValueChange = {}, readOnly = true, label = { Text("පළාත") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(provMenu) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                ExposedDropdownMenu(expanded = provMenu, onDismissRequest = { provMenu = false }) {
                    PROVINCES.forEach { p -> DropdownMenuItem(text = { Text(p) }, onClick = { selectedProvince = p; selectedCity = PROVINCE_CITIES[p]?.firstOrNull() ?: ""; provMenu = false }) }
                }
            }

            val cities = PROVINCE_CITIES[selectedProvince] ?: emptyList()
            ExposedDropdownMenuBox(expanded = cityMenu, onExpandedChange = { cityMenu = !cityMenu }) {
                OutlinedTextField(value = selectedCity, onValueChange = {}, readOnly = true, label = { Text("නගරය") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(cityMenu) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                ExposedDropdownMenu(expanded = cityMenu, onDismissRequest = { cityMenu = false }) {
                    cities.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { selectedCity = c; cityMenu = false }) }
                }
            }

            OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("මිල / වැටුප") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = condition, onValueChange = { condition = it }, label = { Text("තත්වය (New/Used/Urgent)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = sellerName, onValueChange = { sellerName = it }, label = { Text("ඔයාගේ නම") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("දුරකථන අංකය *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Text(
                if (freeMode) "දැන්වීම් පැකේජය (දැනට Free Mode ක්‍රියාත්මකයි):"
                else "ගෙවීම් පැකේජය තෝරන්න (අනිවාර්යයි):",
                fontWeight = FontWeight.Bold
            )
            availablePackages.forEach { pkg ->
                val sel = selectedPkg.id == pkg.id
                Card(Modifier.fillMaxWidth().clickable { selectedPkg = pkg }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = if (sel) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) { Text(pkg.name, fontWeight = FontWeight.Bold); Text(pkg.desc, fontSize = 12.sp) }
                        Text(if (pkg.price == 0) "Free" else "Rs.${pkg.price}", fontWeight = FontWeight.Bold, color = Color(0xFF1A237E))
                    }
                }
            }

            Button(onClick = {
                if (title.isBlank() || description.isBlank() || contact.isBlank()) { Toast.makeText(context, "අවශ්‍ය තැන් පුරවන්න", Toast.LENGTH_SHORT).show(); return@Button }
                val savedPaths = images.map { AppRepository.saveImageLocally(context, it) }
                val newId = AppRepository.newId()
                val status = if (selectedPkg.price > 0) "pending_payment" else "active"
                val newAd = Ad(id = newId, title = title.trim(), description = description.trim(), mainCategory = mainCat.id, subCategory = subCat, province = selectedProvince, city = selectedCity, priceText = priceText.ifBlank { "Negotiable" }, condition = condition.ifBlank { "New" }, contactPhone = contact.trim(), userName = sellerName.ifBlank { "Seller" }, images = savedPaths, packageType = selectedPkg.id, status = status, expiresAt = System.currentTimeMillis() + selectedPkg.days.toLong() * 24 * 3600 * 1000)
                AppRepository.addAd(context, newAd)
                if (selectedPkg.price > 0) nav.navigate("payment/$newId/${selectedPkg.id}") { popUpTo("post") { inclusive = true } }
                else { Toast.makeText(context, "✅ පළ කළා!", Toast.LENGTH_SHORT).show(); nav.popBackStack() }
            }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) {
                Text("දැන්වීම පළ කරන්න", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
