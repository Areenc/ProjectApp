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

    fun updateMedicine(medicine: Medicine): Boolean {

        val error = MedicineValidator.validate(medicine)

        if (error != null || medicine.id.isBlank()) {
            return false
        }

        val index = medicines.indexOfFirst { it.id == medicine.id }

        if (index == -1) {
            return false
        }

        medicines[index] = medicine
        return true
    }

    fun deleteMedicine(id: String): Boolean {

        if (id.isBlank()) {
            return false
        }

        val index = medicines.indexOfFirst { it.id == id }

        if (index == -1) {
            return false
        }

        medicines.removeAt(index)
        return true
    }
}