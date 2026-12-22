package lk.jobsrilanka.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A237E), onPrimary = Color.White,
    secondary = Color(0xFFFF6D00), onSecondary = Color.White,
    background = Color(0xFFF5F7FB), surface = Color.White, onSurface = Color(0xFF121826),
    surfaceVariant = Color(0xFFE8EDF7), onSurfaceVariant = Color(0xFF475569)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF00105C),
    secondary = Color(0xFFFFB74D), onSecondary = Color(0xFF4E2600),
    background = Color(0xFF0B1020), surface = Color(0xFF151C33), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF25304F), onSurfaceVariant = Color(0xFFCBD5E1)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val ctx = LocalContext.current
            val scope = rememberCoroutineScope()
            var dark by remember { mutableStateOf(Repo.isDark(ctx)) }
            var topPromo by remember { mutableStateOf<PromoAlert?>(null) }

            LaunchedEffect(Unit) {
                Repo.getLang(ctx)
                scope.launch(Dispatchers.IO) {
                    Repo.syncRemotePromos(ctx)
                    val localPromos = Repo.getPromos(ctx)
                    if (localPromos.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            topPromo = localPromos.first()
                            delay(10000L)
                            topPromo = null
                        }
                    }
                }
            }

            MaterialTheme(colorScheme = if (dark) DarkColors else LightColors) {
                val nav = rememberNavController()
                Box(Modifier.fillMaxSize()) {
                    NavHost(nav, startDestination = "home") {
                        composable("login/{redirect}") { b -> LoginScreen(nav, b.arguments?.getString("redirect") ?: "home") }
                        composable("home") { HomeScreen(nav, onPromoClick = { topPromo = it }) }
                        composable("post") { PostAdScreen(nav) }
                        composable("detail/{id}") { b -> DetailScreen(nav, b.arguments?.getString("id") ?: "") }
                        composable("pay/{id}/{pkg}") { b -> PaymentScreen(nav, b.arguments?.getString("id") ?: "", b.arguments?.getString("pkg") ?: "basic") }
                        composable("myads") { MyAdsScreen(nav) }
                        composable("inbox") { InboxScreen(nav) }
                        composable("profile") { ProfileScreen(nav, dark) { dark = it; Repo.setDark(ctx, it) } }
                        composable("admin") { OwnerAdminScreen(nav) }
                    }

                    // 📢 TOP HEADS-UP NOTIFICATION BANNER (Like WhatsApp/Helakuru from top!)
                    AnimatedVisibility(
                        visible = topPromo != null,
                        enter = slideInVertically(initialOffsetY = { -it }),
                        exit = slideOutVertically(targetOffsetY = { -it }),
                        modifier = Modifier.align(Alignment.TopCenter).padding(10.dp)
                    ) {
                        val p = topPromo
                        if (p != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                elevation = CardDefaults.cardElevation(10.dp),
                                modifier = Modifier.fillMaxWidth().clickable { nav.navigate("inbox") }
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    val imgModel = if (p.photo.startsWith("/")) File(p.photo) else p.photo
                                    if (p.photo.isNotBlank()) {
                                        AsyncImage(model = imgModel, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)))
                                    } else {
                                        Box(Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFFF6D00)), contentAlignment = Alignment.Center) {
                                            Text("📢", fontSize = 24.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("👑 OWNER PROMO · ${p.title}", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                        Text(p.desc.ifBlank { p.price }, color = Color.White, fontSize = 12.sp, maxLines = 2)
                                        if (p.price.isNotBlank()) Text(p.price, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { topPromo = null }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Close, null, tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
