package cz.muni.fi.pv239.features.materials.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import cz.muni.fi.pv239.features.materials.data.model.Material
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class MaterialsService @Inject constructor(
    firestore: FirebaseFirestore,
) {
    private val collection = firestore.collection("materials")

    suspend fun getAllMaterials(): List<Material> = try {
        collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.data?.let { data ->
                    val mutableData = data.toMutableMap()
                    mutableData["id"] = doc.id
                    Material.fromJson(mutableData)
                }
            }
    } catch (e: Exception) {
        Log.e("MaterialsService", "Error loading materials", e)
        emptyList()
    }

    suspend fun getMaterial(id: String): Material? = try {
        val snapshot = collection.document(id).get().await()
        if (snapshot.exists()) {
            val data = snapshot.data?.toMutableMap() ?: mutableMapOf()
            data["id"] = snapshot.id
            Material.fromJson(data)
        } else {
            null
        }
    } catch (e: Exception) {
        Log.e("MaterialsService", "Error loading material $id", e)
        null
    }

    suspend fun createMaterial(material: Material): String {
        val json = Material.toJson(material).toMutableMap()
        json.remove("id")
        val docRef = collection.add(json).await()
        return docRef.id
    }

    suspend fun updateMaterial(id: String, material: Material) {
        val json = Material.toJson(material).toMutableMap()
        json.remove("id")
        collection.document(id).set(json).await()
    }

    suspend fun deleteMaterial(id: String) {
        collection.document(id).delete().await()
    }

    suspend fun seedIfEmpty(materials: List<Material>) {
        try {
            val snapshot = collection.limit(1).get().await()
            if (snapshot.isEmpty) {
                Log.d("MaterialsService", "Seeding ${materials.size} materials")
                materials.forEach { createMaterial(it) }
            }
        } catch (e: Exception) {
            Log.e("MaterialsService", "Error seeding materials", e)
        }
    }
}
