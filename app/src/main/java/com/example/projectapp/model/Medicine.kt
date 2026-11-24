
package com.example.projectapp.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Medicine(
    val id: String = "",
    val name: String,
    val dosage: String,
    val time: String,
    val startDate: String,
    val endDate: String,
    val frequency: String,
    val notes: String = "",
    val times: List<String> = listOf(time),
    val takenDoseKeys: List<String> = emptyList(),
    val isTaken: Boolean = false
)

// Creates a unique key for each dose on the current date.
fun doseKeyForToday(time: String): String {
    val date = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())

    return "$date|$time"
}

// Checks whether a specific dose has been taken today.
fun isDoseTakenToday(
    medicine: Medicine,
    time: String
): Boolean {
    val key = doseKeyForToday(time)

    if (medicine.takenDoseKeys.contains(key)) {
        return true
    }

    // Compatibility with the previous single-dose version.
    return medicine.isTaken &&
            medicine.times.size == 1 &&
            medicine.time == time &&
            medicine.takenDoseKeys.isEmpty()
}
