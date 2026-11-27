package com.example.projectapp.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.projectapp.model.Medicine
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MedicineRepository(userId: String) {

    private val db = FirebaseFirestore.getInstance()

    // Each user has a separate medicines collection.
    private val collection = db.collection("users")
        .document(userId)
        .collection("medicines")

    private val medicines = mutableStateListOf<Medicine>()

    private var listenerRegistration: ListenerRegistration? = null

    fun startListening(onError: (String) -> Unit = {}) {

        if (listenerRegistration != null) return

        listenerRegistration = collection.addSnapshotListener { snapshot, error ->

            if (error != null) {
                onError(error.message ?: "Failed to load medicines.")
                return@addSnapshotListener
            }

            if (snapshot == null) return@addSnapshotListener

            val updatedMedicines = snapshot.documents.mapNotNull { document ->

                val name = document.getString("name") ?: return@mapNotNull null
                val dosage = document.getString("dosage") ?: return@mapNotNull null
                val time = document.getString("time") ?: return@mapNotNull null
                val startDate = document.getString("startDate") ?: return@mapNotNull null
                val endDate = document.getString("endDate") ?: return@mapNotNull null
                val frequency = document.getString("frequency") ?: return@mapNotNull null

                Medicine(
                    id = document.id,
                    name = name,
                    dosage = dosage,
                    time = time,
                    startDate = startDate,
                    endDate = endDate,
                    frequency = frequency,
                    notes = document.getString("notes") ?: "",
                    times = (document.get("times") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?: listOf(time),
                    takenDoseKeys = (document.get("takenDoseKeys") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?: emptyList(),
                    isTaken = document.getBoolean("isTaken") ?: false
                )
            }

            medicines.clear()
            medicines.addAll(updatedMedicines)
        }
    }

    fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    fun getAllMedicines(): SnapshotStateList<Medicine> = medicines

    fun getMedicineById(id: String): Medicine? {
        return medicines.find { it.id == id }
    }

    private fun medicineToMap(medicine: Medicine): Map<String, Any> {
        return mapOf(
            "name" to medicine.name,
            "dosage" to medicine.dosage,
            "time" to medicine.time,
            "startDate" to medicine.startDate,
            "endDate" to medicine.endDate,
            "frequency" to medicine.frequency,
            "notes" to medicine.notes,
            "times" to medicine.times,
            "takenDoseKeys" to medicine.takenDoseKeys,
            "isTaken" to medicine.isTaken
        )
    }

    fun addMedicine(
        medicine: Medicine,
        onResult: (Boolean, String?) -> Unit
    ) {

        val error = MedicineValidator.validate(medicine)

        if (error != null || medicine.id.isBlank()) {
            onResult(false, error ?: "Invalid medicine ID.")
            return
        }

        collection.document(medicine.id)
            .set(medicineToMap(medicine))
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message ?: "Failed to add medicine.")
            }
    }

    fun updateMedicine(
        medicine: Medicine,
        onResult: (Boolean, String?) -> Unit
    ) {

        val error = MedicineValidator.validate(medicine)

        if (error != null || medicine.id.isBlank()) {
            onResult(false, error ?: "Invalid medicine ID.")
            return
        }

        collection.document(medicine.id)
            .set(medicineToMap(medicine))
            .addOnSuccessListener {
                onResult(true, null)
            }.addOnFailureListener {
                onResult(false, it.message ?: "Failed to update medicine.")
            }
    }

    fun deleteMedicine(
        id: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        if (id.isBlank()) {
            onResult(false, "Invalid medicine ID.")
            return
        }

        collection.document(id)
            .delete()
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message ?: "Failed to delete medicine.")
            }
    }
}