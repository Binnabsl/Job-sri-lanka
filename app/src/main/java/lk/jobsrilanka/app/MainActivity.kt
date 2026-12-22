package lk.jobsrilanka.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import lk.jobsrilanka.app.data.AppRepository
import lk.jobsrilanka.app.ui.*

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A237E), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF), onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFFFF6D00), onSecondary = Color.White,
    background = Color(0xFFF5F7FB), surface = Color.White, onSurface = Color(0xFF121826),
    surfaceVariant = Color(0xFFE8EDF7), onSurfaceVariant = Color(0xFF475569)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF00105C),
    primaryContainer = Color(0xFF1F2A5A), onPrimaryContainer = Color(0xFFDDE3FF),
    secondary = Color(0xFFFFB74D), onSecondary = Color(0xFF4E2600),
    background = Color(0xFF0B1020), surface = Color(0xFF151C33), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF25304F), onSurfaceVariant = Color(0xFFCBD5E1)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val ctx = LocalContext.current
            var darkMode by remember { mutableStateOf(AppRepository.isDark(ctx)) }

            MaterialTheme(colorScheme = if (darkMode) DarkColors else LightColors) {
                val nav = rememberNavController()
                val user = AppRepository.getUser(ctx)
                val startDest = if (user.isLoggedIn) "home" else "login"

                NavHost(navController = nav, startDestination = startDest) {
                    composable("login") { LoginScreen(nav) }
                    composable("home") { HomeScreen(nav) }
                    composable("post") { PostAdScreen(nav) }
                    composable("detail/{adId}") { backStack ->
                        val id = backStack.arguments?.getString("adId") ?: ""
                        JobDetailScreen(nav, id)
                    }
                    composable("payment/{adId}/{pkg}") { backStack ->
                        val id = backStack.arguments?.getString("adId") ?: ""
                        val pkg = backStack.arguments?.getString("pkg") ?: "basic"
                        PaymentScreen(nav, id, pkg)
                    }
                    composable("myads") { MyAdsScreen(nav) }
                    composable("profile") {
                        ProfileScreen(nav, darkMode) {
                            darkMode = it
                            AppRepository.setDark(ctx, it)
                        }
                    }
                    composable("admin") { OwnerAdminScreen(nav) }
                }
            }
        }
    }
}
