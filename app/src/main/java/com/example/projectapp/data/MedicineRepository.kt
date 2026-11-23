package com.example.projectapp.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.projectapp.model.Medicine

class MedicineRepository {

    private val medicines = mutableStateListOf<Medicine>()

    fun addMedicine(medicine: Medicine): Boolean {

        val error = MedicineValidator.validate(medicine)

        if (error != null) {
            return false
        }

        if (medicine.id.isBlank()) {
            return false
        }

        if (medicines.any { it.id == medicine.id }) {
            return false
        }

        medicines.add(medicine)
        return true
    }

    fun getAllMedicines(): SnapshotStateList<Medicine> {
        return medicines
    }

    fun getMedicineById(id: String): Medicine? {
        return medicines.find { it.id == id }
    }
}