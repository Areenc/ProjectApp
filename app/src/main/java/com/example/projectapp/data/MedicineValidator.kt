package com.example.projectapp.data

import com.example.projectapp.model.Medicine
import java.text.SimpleDateFormat
import java.util.Locale

object MedicineValidator {

    private fun parseDate(value: String): java.util.Date? {
        return try {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).apply {
                isLenient = false
            }

            val date = formatter.parse(value.trim())
            if (date != null &&
                formatter.format(date) == value.trim()
            ) date else null

        } catch (_: Exception) {
            null
        }
    }

    fun validate(medicine: Medicine): String? {

        if (medicine.name.isBlank()) {
            return "Please enter the medicine name."
        }

        if (medicine.dosage.isBlank()) {
            return "Please enter the dosage."
        }

        if (medicine.times.isEmpty() ||
            medicine.times.any { it.isBlank() }
        ) {
            return "Please enter medication times."
        }

        if (medicine.frequency.isBlank()) {
            return "Please enter the frequency."
        }

        if (medicine.startDate.isBlank() ||
            medicine.endDate.isBlank()
        ) {
            return "Please enter the start and end dates."
        }

        val start = parseDate(medicine.startDate)
            ?: return "Invalid start date. Use YYYY-MM-DD."

        val end = parseDate(medicine.endDate)
            ?: return "Invalid end date. Use YYYY-MM-DD."

        if (end.before(start)) {
            return "End date cannot be before start date."
        }

        return null
    }
}