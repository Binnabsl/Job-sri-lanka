package lk.jobsrilanka.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import lk.jobsrilanka.app.data.Ad
import lk.jobsrilanka.app.data.FirestoreRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    var ads by remember { mutableStateOf<List<Ad>>(emptyList()) }
    LaunchedEffect(Unit) { ads = FirestoreRepository.getActiveAds() }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Job Sri Lanka") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("post") }) { Icon(Icons.Default.Add, "Add") }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(12.dp)) {
            if (ads.isEmpty()) item { Text("No jobs yet. Post one!") }
            items(ads) { ad ->
                Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(ad.title, style = MaterialTheme.typography.titleMedium)
                        Text("${ad.city} · ${ad.category}")
                    }
                }
            }
        }
    }
}
