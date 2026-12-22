package lk.jobsrilanka.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import lk.jobsrilanka.app.data.AppRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAdsScreen(nav: NavController) {
    val context = LocalContext.current
    var ads by remember { mutableStateOf(AppRepository.getAds(context)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("මගේ දැන්වීම්", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ads, key = { it.id }) { ad ->
                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(ad.title, fontWeight = FontWeight.Bold)
                        Text("${ad.city} · ${ad.status.uppercase()} · ${ad.packageType}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (ad.status == "pending_payment") {
                                Button(onClick = { nav.navigate("payment/${ad.id}/${ad.packageType}") }) { Text("Pay Now") }
                            }
                            OutlinedButton(onClick = {
                                AppRepository.deleteAd(context, ad.id)
                                ads = AppRepository.getAds(context)
                            }) { Text("Delete", color = Color.Red) }
                        }
                    }
                }
            }
        }
    }
}
