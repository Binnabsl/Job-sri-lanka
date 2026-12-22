package lk.jobsrilanka.app.ui

import androidx.compose.foundation.layout.*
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
import lk.jobsrilanka.app.data.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(nav: NavController, darkMode: Boolean, onToggleDark: (Boolean) -> Unit) {
    val context = LocalContext.current
    val user = AppRepository.getUser(context)
    val inboxCount = AppRepository.getInbox(context).size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (user.isLoggedIn) {
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("👤 ${user.name}", fontWeight = FontWeight.Bold)
                        if (user.phone.isNotBlank()) Text("📞 ${user.phone}")
                        if (user.email.isNotBlank()) Text("📧 ${user.email}")
                        if (user.isOwner) {
                            Spacer(Modifier.height(6.dp))
                            Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(8.dp)) {
                                Text("👑 Owner Account", color = Color(0xFFE65100), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            } else {
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ඔයා Login වෙලා නැහැ", fontWeight = FontWeight.Bold)
                        Text("ඇඩ් බලන්න Login ඕන නෑ. දැන්වීම් දාන්න පමණක් Login වන්න.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { nav.navigate("login/profile") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Login වන්න")
                        }
                    }
                }
            }

            Button(
                onClick = { nav.navigate("inbox") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("📥 Inbox / ලැබුණු පණිවිඩ ($inboxCount)", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("🌙 Dark Mode", fontWeight = FontWeight.SemiBold)
                    Switch(checked = darkMode, onCheckedChange = onToggleDark)
                }
            }

            if (user.isOwner) {
                Button(
                    onClick = { nav.navigate("admin") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A237E))
                ) { Text("👑 Owner Admin Panel", color = Color.White, fontWeight = FontWeight.Bold) }
            }

            if (user.isLoggedIn) {
                Button(
                    onClick = {
                        AppRepository.saveUser(context, UserProfile())
                        nav.navigate("home") { popUpTo("home") { inclusive = true } }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Logout", color = Color.White)
                }
            }
        }
    }
}
