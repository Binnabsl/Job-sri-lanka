package lk.jobsrilanka.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(nav: NavController, redirect: String = "home") {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phoneOrEmail by remember { mutableStateOf("") }

    fun proceedWithLogin(userName: String, input: String) {
        val isOwner = AppRepository.isOwnerCredential(input)
        val isEmail = input.contains("@")
        AppRepository.saveUser(
            context,
            UserProfile(
                name = userName.trim(),
                phone = if (isEmail) "" else input.trim(),
                email = if (isEmail) input.trim() else "",
                isLoggedIn = true,
                isOwner = isOwner
            )
        )
        if (isOwner) Toast.makeText(context, "👑 Owner ලෙස සාර්ථකව ඇතුළු වුණා!", Toast.LENGTH_SHORT).show()
        else Toast.makeText(context, "✅ සාර්ථකව ඇතුළු වුණා!", Toast.LENGTH_SHORT).show()

        when (redirect) {
            "post" -> nav.navigate("post") { popUpTo("home") }
            "myads" -> nav.navigate("myads") { popUpTo("home") }
            "profile" -> nav.navigate("profile") { popUpTo("home") }
            "inbox" -> nav.navigate("inbox") { popUpTo("home") }
            "admin" -> nav.navigate("admin") { popUpTo("home") }
            else -> nav.navigate("home") { popUpTo("home") { inclusive = true } }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Login / ඇතුළු වන්න", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A237E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Box(
            Modifier.padding(padding).fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF3949AB))))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🇱🇰", fontSize = 40.sp)
                    Text("LK MARKET & JOBS", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A237E))
                    Text("දැන්වීම් දාන්න පමණක් Login වන්න. බලන්න Login ඕන නෑ!", color = Color(0xFF64748B), fontSize = 12.sp)

                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("ඔයාගේ නම") },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = phoneOrEmail, onValueChange = { phoneOrEmail = it },
                        label = { Text("Phone (07xxxxxxxx) හෝ Gmail") },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (name.isBlank() || phoneOrEmail.trim().length < 7) {
                                Toast.makeText(context, "නම සහ Phone/Gmail එක නිවැරදිව දාන්න", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            proceedWithLogin(name, phoneOrEmail)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                    ) {
                        Text("✅ ඇතුළු වන්න (Login)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }

                    HorizontalDivider()

                    OutlinedButton(
                        onClick = {
                            val quickName = name.ifBlank { "Guest User" }
                            val quickPhone = phoneOrEmail.ifBlank { "0770000001" }
                            proceedWithLogin(quickName, quickPhone)
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⚡ ඉක්මන් Login (Quick User)", fontWeight = FontWeight.Bold, color = Color(0xFF1A237E))
                    }
                }
            }
        }
    }
}
