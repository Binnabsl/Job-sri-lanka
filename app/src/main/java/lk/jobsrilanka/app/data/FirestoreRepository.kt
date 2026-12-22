package lk.jobsrilanka.app.data
import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

object FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    suspend fun getActiveAds(): List<Ad> {
        return try {
            db.collection("ads").whereEqualTo("status", "active")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await().documents.mapNotNull { it.toObject(Ad::class.java)?.copy(id = it.id) }
        } catch (e: Exception) { emptyList() }
    }
    suspend fun postAd(ad: Ad) { db.collection("ads").add(ad).await() }
    suspend fun uploadImage(uri: Uri, userId: String): String {
        val ref = storage.reference.child("ads/$userId/${System.currentTimeMillis()}.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }
}
