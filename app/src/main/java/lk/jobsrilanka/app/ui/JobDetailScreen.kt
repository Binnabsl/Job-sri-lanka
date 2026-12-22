package lk.jobsrilanka.app.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(nav: NavController, adId: String) {
    val context = LocalContext.current
    var ad by remember { mutableStateOf<Ad?>(null) }
    var showReport by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    LaunchedEffect(adId) {
        val found = AppRepository.getAds(context).firstOrNull { it.id == adId }
        if (found != null) {
            val updated = found.copy(viewCount = found.viewCount + 1)
            AppRepository.updateAd(context, updated)
            ad = updated
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("විස්තරය", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        val item = ad
        if (item == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { Text("හමු නොවීය") }
        } else {
            Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${item.mainCategory} · ${item.subCategory}", color = Color(0xFF1A237E), fontWeight = FontWeight.Bold)
                        Text(item.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Text("📍 ${item.city} · ${item.province}")
                        Spacer(Modifier.height(6.dp))
                        Text("මිල / වැටුප: ${item.priceText}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    }
                }
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("විස්තරය", fontWeight = FontWeight.Bold)
                        Text(item.description)
                        Spacer(Modifier.height(8.dp))
                        Text("විකුණන්නා: ${item.userName} · තත්වය: ${item.condition}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.contactPhone}"))) },
                    modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A237E))
                ) { Text("📞 අමතන්න (${item.contactPhone})", fontWeight = FontWeight.Bold) }

                Button(
                    onClick = {
                        val num = item.contactPhone.replace("+", "").replace(" ", "").removePrefix("0")
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/94$num")))
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) { Text("💬 WhatsApp", color = Color.White, fontWeight = FontWeight.Bold) }

                OutlinedButton(onClick = { showReport = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("🚩 Report කරන්න", color = Color.Red)
                }
            }
        }
    }

    if (showReport) {
        AlertDialog(
            onDismissRequest = { showReport = false },
            title = { Text("Report") },
            text = { OutlinedTextField(reportReason, { reportReason = it }, label = { Text("හේතුව") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (ad != null) {
                        AppRepository.addReport(context, ReportRecord(id = AppRepository.newId(), adId = ad!!.id, adTitle = ad!!.title, reason = reportReason.ifBlank { "No reason" }))
                        Toast.makeText(context, "✅ Report යවන ලදී!", Toast.LENGTH_SHORT).show()
                    }
                    showReport = false; reportReason = ""
                }) { Text("යවන්න") }
            },
            dismissButton = { TextButton(onClick = { showReport = false }) { Text("Cancel") } }
        )
    }
}
