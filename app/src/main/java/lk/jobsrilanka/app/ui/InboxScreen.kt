package lk.jobsrilanka.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import lk.jobsrilanka.app.data.AppRepository
import lk.jobsrilanka.app.data.InboxMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(nav: NavController) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf(AppRepository.getInbox(context)) }

    LaunchedEffect(Unit) {
        AppRepository.markInboxRead(context)
        messages = AppRepository.getInbox(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📥 Inbox (පණිවිඩ)", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = {
                            AppRepository.saveInbox(context, emptyList())
                            messages = emptyList()
                        }) {
                            Icon(Icons.Default.Delete, "Clear All", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White)
            )
        }
    ) { padding ->
        if (messages.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📭", fontSize = 44.sp)
                    Text("පණිවිඩ තවම නැහැ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("ඇඩ් එකක් ඇතුළෙන් 'Inbox පණිවිඩයක් යවන්න' ඔබලා පණිවිඩ යවන්න පුළුවන්.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(Modifier.padding(padding).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(messages, key = { it.id }) { msg -> InboxCard(msg) }
            }
        }
    }
}

@Composable
fun InboxCard(msg: InboxMessage) {
    val dateStr = remember(msg.createdAt) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(msg.createdAt))
    }
    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("📩 ${msg.adTitle.ifBlank { "Ad Inquiry" }}", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                if (!msg.isRead) {
                    Surface(color = Color.Red, shape = RoundedCornerShape(6.dp)) {
                        Text("NEW", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Text("එව්වේ: ${msg.fromName} (${msg.fromContact})", fontSize = 12.sp, color = Color(0xFF1A237E), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(msg.message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(dateStr, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
