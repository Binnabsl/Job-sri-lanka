package lk.jobsrilanka.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.AppRepository
import lk.jobsrilanka.app.data.UserProfile

@Composable
fun LoginScreen(nav: NavController) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF3949AB))))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🇱🇰", fontSize = 44.sp)
                Text(
                    "LK MARKET & JOBS",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1A237E)
                )
                Text(
                    "රැකියා · වාහන · බඩු · ඉඩම් · පෝන්",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ඔයාගේ නම (Name)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("දුරකථන අංකය (077xxxxxxx)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        if (name.isBlank() || phone.length < 9) {
                            Toast.makeText(context, "නම සහ දුරකථන අංකය නිවැරදිව දාන්න", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        AppRepository.saveUser(
                            context,
                            UserProfile(name = name.trim(), phone = phone.trim(), isLoggedIn = true, isOwner = false)
                        )
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                ) {
                    Text("ඇතුළු වන්න (Continue)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                TextButton(
                    onClick = {
                        AppRepository.saveUser(
                            context,
                            UserProfile(name = "Owner Admin", phone = "0770000000", isLoggedIn = true, isOwner = true)
                        )
                        nav.navigate("admin") { popUpTo("login") { inclusive = true } }
                    }
                ) {
                    Text("👑 Owner Admin ලෙස ඇතුළු වන්න", color = Color(0xFF1A237E), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
