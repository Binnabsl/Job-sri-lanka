package lk.jobsrilanka.app.ui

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
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(nav: NavController, adId: String, pkgId: String) {
    val context = LocalContext.current
    val ad = remember { AppRepository.getAds(context).firstOrNull { it.id == adId } }
    val pkg = PACKAGES.firstOrNull { it.id == pkgId } ?: PACKAGES[1]
    val bank = remember { AppRepository.getBank(context) }
    val ref = remember { "JSL-${adId.take(6).uppercase()}" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ගෙවීම්", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("පැකේජය: ${pkg.name}", fontWeight = FontWeight.Bold)
                    Text("දැන්වීම: ${ad?.title ?: ""}")
                    Text("මුදල: Rs. ${pkg.price}.00", fontWeight = FontWeight.ExtraBold, color = Color(0xFFE65100))
                }
            }
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("🏦 ${bank.bankName}", fontWeight = FontWeight.Bold)
                    Text("නම: ${bank.accountName}")
                    Text("අංකය: ${bank.accountNumber}", fontWeight = FontWeight.Bold)
                    Text("Reference: $ref", color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = {
                    AppRepository.addPayment(
                        context,
                        PaymentRecord(id = AppRepository.newId(), adId = adId, adTitle = ad?.title ?: "", userName = ad?.userName ?: "", packageType = pkg.id, amount = pkg.price, status = "pending", reference = ref)
                    )
                    Toast.makeText(context, "✅ ගෙවීම යවන ලදී!", Toast.LENGTH_LONG).show()
                    nav.navigate("myads") { popUpTo("home") }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
            ) { Text("✅ BOC Transfer කළා (තහවුරු කිරීමට යවන්න)", fontWeight = FontWeight.Bold) }
        }
    }
}
