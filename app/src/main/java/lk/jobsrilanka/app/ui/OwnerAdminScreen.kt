package lk.jobsrilanka.app.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import lk.jobsrilanka.app.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAdminScreen(nav: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = AppRepository.getUser(context)

    if (!user.isOwner) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Access Denied", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFB91C1C), titleContentColor = Color.White, navigationIconContentColor = Color.White)
                )
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🔒", fontSize = 48.sp)
                    Text("මෙය Owner ට පමණි!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Button(onClick = { nav.popBackStack() }) { Text("ආපසු යන්න") }
                }
            }
        }
        return
    }

    var tab by remember { mutableStateOf(0) }
    var ads by remember { mutableStateOf(AppRepository.getAds(context)) }
    var payments by remember { mutableStateOf(AppRepository.getPayments(context)) }
    var reports by remember { mutableStateOf(AppRepository.getReports(context)) }
    val bank = remember { AppRepository.getBank(context) }
    var remote by remember { mutableStateOf(RemoteAppConfig()) }
    var freeMode by remember { mutableStateOf(AppRepository.isFreeMode(context)) }

    var accNum by remember { mutableStateOf(bank.accountNumber) }
    var accName by remember { mutableStateOf(bank.accountName) }

    LaunchedEffect(Unit) {
        remote = withContext(Dispatchers.IO) { RemoteConfigFetcher.fetch() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👑 Owner Admin", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Ads") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Payments") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Reports") })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Settings") })
            }

            when (tab) {
                0 -> LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ads, key = { it.id }) { ad ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text(ad.title, fontWeight = FontWeight.Bold)
                                Text("${ad.city} · ${ad.status}")
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { AppRepository.updateAd(context, ad.copy(status = "active")); ads = AppRepository.getAds(context) }) { Text("Approve") }
                                    OutlinedButton(onClick = { AppRepository.deleteAd(context, ad.id); ads = AppRepository.getAds(context) }) { Text("Delete") }
                                }
                            }
                        }
                    }
                }
                1 -> LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (payments.isEmpty()) item { Text("Payments නැහැ", Modifier.padding(16.dp)) }
                    items(payments, key = { it.id }) { p ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("${p.adTitle} - Rs.${p.amount}", fontWeight = FontWeight.Bold)
                                Text("Ref: ${p.reference} · ${p.status}")
                                if (p.status != "paid") {
                                    Button(onClick = {
                                        val updatedPays = payments.map { if (it.id == p.id) it.copy(status = "paid") else it }
                                        AppRepository.savePayments(context, updatedPays)
                                        payments = updatedPays
                                        val targetAd = ads.firstOrNull { it.id == p.adId }
                                        if (targetAd != null) {
                                            val days = if (p.packageType == "premium") 60 else 30
                                            AppRepository.updateAd(context, targetAd.copy(status = "active", expiresAt = System.currentTimeMillis() + days.toLong() * 24 * 3600 * 1000))
                                            ads = AppRepository.getAds(context)
                                        }
                                        Toast.makeText(context, "✅ Activated!", Toast.LENGTH_SHORT).show()
                                    }) { Text("✅ Verify & Activate") }
                                }
                            }
                        }
                    }
                }
                2 -> LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (reports.isEmpty()) item { Text("Reports නැහැ", Modifier.padding(16.dp)) }
                    items(reports, key = { it.id }) { r ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("🚩 ${r.adTitle}", fontWeight = FontWeight.Bold)
                                Text("හේතුව: ${r.reason}")
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = {
                                    AppRepository.deleteAd(context, r.adId)
                                    val updated = reports.map { if (it.id == r.id) it.copy(resolved = true) else it }
                                    AppRepository.saveReports(context, updated)
                                    reports = updated; ads = AppRepository.getAds(context)
                                }) { Text("Delete Ad & Resolve") }
                            }
                        }
                    }
                }
                3 -> Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 🎁 Free Mode / 💰 Paid Mode Toggle
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🎁 Free Mode / 💰 Paid Mode", fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(if (freeMode) "දැනට හැමෝටම නොමිලේ (Free)" else "දැන් ගෙවීම් අය කරයි (Basic 300 / Premium 1000)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("පස්සේ සල්ලි ගන්න ඕන වුණාම මේක OFF කරන්න.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = freeMode, onCheckedChange = {
                                    freeMode = it
                                    AppRepository.setFreeMode(context, it)
                                    Toast.makeText(context, if (it) "✅ Free Mode ON" else "💰 Paid Mode ON", Toast.LENGTH_SHORT).show()
                                })
                            }
                        }
                    }

                    // Package list preview
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("📦 දැන්වීම් පැකේජ:", fontWeight = FontWeight.Bold)
                            PACKAGES.forEach { pkg ->
                                Text("• ${pkg.name}: Rs.${pkg.price} (දින ${pkg.days}) — ${pkg.desc}", fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider()

                    Text("🏦 BOC Bank Details", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = accName, onValueChange = { accName = it }, label = { Text("Account Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = accNum, onValueChange = { accNum = it }, label = { Text("Account Number") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        AppRepository.saveBank(context, BankSettings(accountName = accName, accountNumber = accNum))
                        Toast.makeText(context, "✅ Saved!", Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save Bank Details") }

                    HorizontalDivider()
                    Text("🔄 Remote App Update", fontWeight = FontWeight.Bold)
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Current Version: 2.4 (Code 6)")
                            Text("Remote Latest Code: ${remote.latestVersionCode}")
                            Text("Notice: ${remote.notice}", fontSize = 12.sp)
                            Button(onClick = {
                                scope.launch(Dispatchers.IO) {
                                    val cfg = RemoteConfigFetcher.fetch()
                                    withContext(Dispatchers.Main) { remote = cfg }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Check Update Config") }
                            if (remote.apkUrl.isNotBlank()) {
                                OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(remote.apkUrl))) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("⬇️ Open Update Link")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
