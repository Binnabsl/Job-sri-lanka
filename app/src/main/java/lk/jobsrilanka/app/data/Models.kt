package lk.jobsrilanka.app.data
import com.google.firebase.Timestamp

data class Ad(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val city: String = "",
    val salary: String = "",
    val contactPhone: String = "",
    val images: List<String> = emptyList(),
    val userId: String = "",
    val userName: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null
)
data class User(val uid: String = "", val name: String = "", val phone: String = "")
val CITIES = listOf("Colombo", "Kandy", "Galle", "Jaffna", "Negombo")
val CATEGORIES = listOf("Driver", "Office", "Retail", "Hotel", "IT", "Other")
