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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAdminScreen(nav: NavController) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var ads by remember { mutableStateOf(AppRepository.getAds(context)) }
    var payments by remember { mutableStateOf(AppRepository.getPayments(context)) }
    var reports by remember { mutableStateOf(AppRepository.getReports(context)) }
    val bank = remember { AppRepository.getBank(context) }
    var remote by remember { mutableStateOf(RemoteConfigFetcher.fetch()) }

    var accNum by remember { mutableStateOf(bank.accountNumber) }
    var accName by remember { mutableStateOf(bank.accountName) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👑 Owner Admin · LK Market & Jobs", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A237E),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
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
                0 -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ads, key = { it.id }) { ad ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text(ad.title, fontWeight = FontWeight.Bold)
                                Text("${ad.province} · ${ad.city} · Status: ${ad.status}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        AppRepository.updateAd(context, ad.copy(status = "active"))
                                        ads = AppRepository.getAds(context)
                                    }) { Text("Approve") }
                                    OutlinedButton(onClick = {
                                        AppRepository.updateAd(context, ad.copy(status = "rejected"))
                                        ads = AppRepository.getAds(context)
                                    }) { Text("Reject") }
                                    OutlinedButton(onClick = {
                                        AppRepository.deleteAd(context, ad.id)
                                        ads = AppRepository.getAds(context)
                                    }) { Text("Delete", color = Color.Red) }
                                }
                            }
                        }
                    }
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (payments.isEmpty()) item { Text("Payments නැහැ") }
                    items(payments, key = { it.id }) { p ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("${p.adTitle} - Rs.${p.amount}", fontWeight = FontWeight.Bold)
                                Text("Ref: ${p.reference} · Status: ${p.status}")
                                Spacer(Modifier.height(8.dp))
                                if (p.status != "paid") {
                                    Button(onClick = {
                                        val updatedPays = payments.map {
                                            if (it.id == p.id) it.copy(status = "paid") else it
                                        }
                                        AppRepository.savePayments(context, updatedPays)
                                        payments = updatedPays

                                        val targetAd = ads.firstOrNull { it.id == p.adId }
                                        if (targetAd != null) {
                                            val days = if (p.packageType == "premium") 60 else 30
                                            AppRepository.updateAd(
                                                context,
                                                targetAd.copy(
                                                    status = "active",
                                                    expiresAt = System.currentTimeMillis() + days.toLong() * 24 * 3600 * 1000
                                                )
                                            )
                                            ads = AppRepository.getAds(context)
                                        }
                                        Toast.makeText(context, "✅ Paid & Activated!", Toast.LENGTH_SHORT).show()
                                    }) { Text("✅ Verify & Activate Ad") }
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (reports.isEmpty()) item { Text("Reports නැහැ") }
                    items(reports, key = { it.id }) { r ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("🚩 ${r.adTitle}", fontWeight = FontWeight.Bold)
                                Text("හේතුව: ${r.reason}")
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        AppRepository.deleteAd(context, r.adId)
                                        val updated = reports.map { if (it.id == r.id) it.copy(resolved = true) else it }
                                        AppRepository.saveReports(context, updated)
                                        reports = updated
                                        ads = AppRepository.getAds(context)
                                    }) { Text("Delete Ad & Resolve") }
                                    OutlinedButton(onClick = {
                                        val updated = reports.map { if (it.id == r.id) it.copy(resolved = true) else it }
                                        AppRepository.saveReports(context, updated)
                                        reports = updated
                                    }) { Text("Resolve") }
                                }
                            }
                        }
                    }
                }

                // ── Settings Tab (Owner Editable) ──
                3 -> Column(
                    modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🏦 BOC Bank Details", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = accName, onValueChange = { accName = it }, label = { Text("Account Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = accNum, onValueChange = { accNum = it }, label = { Text("Account Number") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        AppRepository.saveBank(context, BankSettings(accountName = accName, accountNumber = accNum))
                        Toast.makeText(context, "✅ Bank Details Saved!", Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save Bank Details") }

                    Divider()

                    Text("🔄 App Update & Remote Settings", fontWeight = FontWeight.Bold)
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("දැනට App Version: 2.0 (Code 2)")
                            Text("Latest Version (Remote): ${remote.latestVersionCode}")
                            Text("Notice: ${remote.notice}", fontSize = MaterialTheme.typography.bodySmall.fontSize)
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    remote = RemoteConfigFetcher.fetch()
                                    Toast.makeText(context, "🔄 Config Refresh කළා!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Check Remote Config / Update") }

                            OutlinedButton(
                                onClick = {
                                    if (remote.apkUrl.isNotBlank()) {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(remote.apkUrl)))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("⬇️ Open Update Link") }
                        }
                    }

                    Text(
                        "💡 අලුත් Settings ඔක්කොම Users ලාට යවන්න: GitHub repo එකේ තියෙන config.json file එක edit කරලා commit කරන්න. එතකොට හැමෝගෙම App එකට ඉබේම අලුත් වෙනවා.",
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
