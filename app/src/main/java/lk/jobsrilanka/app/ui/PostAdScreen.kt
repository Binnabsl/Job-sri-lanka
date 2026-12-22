package lk.jobsrilanka.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import lk.jobsrilanka.app.data.Ad
import lk.jobsrilanka.app.data.FirestoreRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostAdScreen(nav: NavController) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Scaffold(topBar = { TopAppBar(title = { Text("Post Job") }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                scope.launch {
                    FirestoreRepository.postAd(Ad(title=title, description=desc, userId=FirebaseAuth.getInstance().currentUser?.uid ?: "", createdAt=Timestamp.now()))
                    nav.popBackStack()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Post") }
        }
    }
}
