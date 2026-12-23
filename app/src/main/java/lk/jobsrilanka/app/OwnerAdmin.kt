@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package lk.jobsrilanka.app

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.io.File

@Composable
fun OwnerAdminScreen(nav: NavController) {
    val ctx = LocalContext.current
    val user = Repo.getUser(ctx)
    if (!user.isOwner) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔒 Owner Only!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Button({ nav.popBackStack() }) { Text("Go Back") }
            }
        }
        return
    }

    var tab by remember { mutableStateOf<Int>(0) }
    var ads by remember { mutableStateOf<List<Ad>>(Repo.getAds(ctx)) }
    var pays by remember { mutableStateOf<List<PayRec>>(Repo.getPayments(ctx)) }
    var promos by remember { mutableStateOf<List<PromoAlert>>(Repo.getPromos(ctx)) }
    var freeMode by remember { mutableStateOf<Boolean>(Repo.isFreeMode(ctx)) }
    val op = remember { Repo.getOwnerProfile(ctx) }
    var opName by remember { mutableStateOf<String>(op.name) }
    var opPass by remember { mutableStateOf<String>(op.pass) }
    var opDesc by remember { mutableStateOf<String>(op.desc) }
    var opPhoto by remember { mutableStateOf<String>(op.photo) }

    var prTitle by remember { mutableStateOf<String>("") }
    var prDesc by remember { mutableStateOf<String>("") }
    var prPrice by remember { mutableStateOf<String>("") }
    var prPhoto by remember { mutableStateOf<String>("") }

    val promoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { prPhoto = Repo.saveLocalImage(ctx, uri); Toast.makeText(ctx, "Photo selected!", Toast.LENGTH_SHORT).show() }
    }
    val ownerPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { opPhoto = Repo.saveLocalImage(ctx, uri); Repo.saveOwnerProfile(ctx, OwnerProfile(opName, opPhoto, opPass, opDesc)) }
    }

    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Ads") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Pay") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("📢 Promo") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("⚙️ Settings") })
        }

        when (tab) {
            0 -> LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ads, key = { it.id }) { ad ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(ad.title, fontWeight = FontWeight.Bold)
                            Text("${ad.city} · ${ad.status} · ${ad.pkg}", fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button({ Repo.updateAd(ctx, ad.copy(status = "active")); ads = Repo.getAds(ctx) }) { Text("Approve") }
                                OutlinedButton({ Repo.deleteAd(ctx, ad.id); ads = Repo.getAds(ctx) }) { Text("Delete") }
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (pays.isEmpty()) item { Text("No payments", Modifier.padding(16.dp)) }
                items(pays, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${p.title} - Rs.${p.amount} (${p.pkg})", fontWeight = FontWeight.Bold)
                            Text("Ref: ${p.ref} · ${p.status}")
                            if (p.status != "paid") {
                                Button({
                                    Repo.savePayments(ctx, pays.map { if (it.id == p.id) it.copy(status = "paid") else it })
                                    pays = Repo.getPayments(ctx)
                                    val target = ads.firstOrNull { it.id == p.adId }
                                    if (target != null) { Repo.updateAd(ctx, target.copy(status = "active", expiresAt = System.currentTimeMillis() + 30 * 86400000L)); ads = Repo.getAds(ctx) }
                                    Toast.makeText(ctx, "✅ Verified & Activated!", Toast.LENGTH_SHORT).show()
                                }) { Text("✅ Verify & Activate Ad") }
                            }
                        }
                    }
                }
            }

            2 -> Column(Modifier.padding(14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("📢 Owner Promo Alert (හැමෝටම උඩින් Notification)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                OutlinedButton({ promoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (prPhoto.isBlank()) "📷 Promo Photo එකක් තෝරන්න" else "✅ Photo තෝරාගත්තා")
                }
                if (prPhoto.isNotBlank()) {
                    AsyncImage(model = if (prPhoto.startsWith("/")) File(prPhoto) else prPhoto, contentDescription = null, modifier = Modifier.fillMaxWidth().height(130.dp))
                }
                OutlinedTextField(prTitle, { prTitle = it }, label = { Text("Promo Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(prDesc, { prDesc = it }, label = { Text("විස්තරය (Description)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(prPrice, { prPrice = it }, label = { Text("මිල / Tag (උදා: Rs. 500)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (prTitle.isBlank() || prDesc.isBlank()) { Toast.makeText(ctx, "Title & Desc දාන්න", Toast.LENGTH_SHORT).show(); return@Button }
                        Repo.addPromoAndNotify(ctx, PromoAlert(Repo.newId(), prTitle.trim(), prDesc.trim(), prPhoto, prPrice.trim()))
                        promos = Repo.getPromos(ctx)
                        prTitle = ""; prDesc = ""; prPrice = ""; prPhoto = ""
                        Toast.makeText(ctx, "✅ Promo Alert එක යවන ලදී!", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                ) { Text("📢 සියලුම Users ලාට දැන් යවන්න", color = Color.White, fontWeight = FontWeight.Bold) }

                HorizontalDivider()
                Text("කලින් දාපු Promos (${promos.size}):", fontWeight = FontWeight.Bold)
                promos.forEach { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (p.photo.isNotBlank()) AsyncImage(model = if (p.photo.startsWith("/")) File(p.photo) else p.photo, contentDescription = null, modifier = Modifier.size(50.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.title, fontWeight = FontWeight.Bold)
                                Text(p.desc, fontSize = 12.sp, maxLines = 2)
                                Text(p.price, fontSize = 12.sp, color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            3 -> Column(Modifier.padding(14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("🎁 Free Mode / 💰 Paid Mode", fontWeight = FontWeight.Bold)
                            Text(if (freeMode) "දැනට හැමෝටම නොමිලේ" else "දැන් ගෙවීම් අය කරයි", fontSize = 12.sp)
                        }
                        Switch(freeMode, { freeMode = it; Repo.setFreeMode(ctx, it) })
                    }
                }
                Text("👑 Owner Profile & Password", fontWeight = FontWeight.Bold)
                OutlinedButton({ ownerPhotoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("📷 Owner Photo") }
                OutlinedTextField(opName, { opName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(opPass, { opPass = it }, label = { Text("Owner Password") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(opDesc, { opDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Button({ Repo.saveOwnerProfile(ctx, OwnerProfile(opName, opPhoto, opPass, opDesc)); Toast.makeText(ctx, "✅ Saved!", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth()) { Text("Save Owner Settings") }
            }
        }
    }
}
