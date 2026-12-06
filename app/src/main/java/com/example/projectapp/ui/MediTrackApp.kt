
package com.example.projectapp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.projectapp.data.MedicineRepository
import com.example.projectapp.data.MedicineValidator
import com.example.projectapp.model.Medicine
import com.example.projectapp.model.doseKeyForToday
import com.example.projectapp.notifications.MedicineAlarmScheduler
import com.example.projectapp.ui.screens.*
import java.util.UUID

enum class AppScreen {
    HOME, SCHEDULE, HISTORY, SETTINGS,
    ADD, DETAILS, EDIT
}

@Composable
fun MediTrackApp(userid: String) {

    val context = LocalContext.current

    var currentScreen by remember {
        mutableStateOf(AppScreen.HOME)
    }

    var selectedId by remember {
        mutableStateOf("")
    }

    val repository = remember(userid) {
        MedicineRepository(userid)
    }

    val medicines = repository.getAllMedicines()

    fun showMessage(message: String) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    // Start real-time Firestore updates.
    DisposableEffect(repository) {
        repository.startListening { error ->
            showMessage(error)
        }

        onDispose {
            repository.stopListening()
        }
    }

    // Restore saved alarms.
    LaunchedEffect(Unit) {
        MedicineAlarmScheduler.restoreAlarms(context)
    }

    // NEW: Monitor medicine days and treatment dates.
    LaunchedEffect(
        medicines.map { medicine ->
            listOf(
                medicine.id,
                medicine.name,
                medicine.dosage,
                medicine.times,
                medicine.frequency,
                medicine.startDate,
                medicine.endDate
            )
        }
    ) {
        medicines.forEach { medicine ->
            medicine.times.forEach { doseTime ->

                MedicineAlarmScheduler.scheduleDailyDose(
                    context = context,
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    time = doseTime,
                    frequency = medicine.frequency,
                    startDate = medicine.startDate,
                    endDate = medicine.endDate
                )
            }
        }
    }

    val selectedMedicine = repository.getMedicineById(selectedId)

    fun markDoseTaken(medicine: Medicine, time: String) {

        val currentMedicine = repository.getMedicineById(medicine.id)
            ?: return

        val key = doseKeyForToday(time)

        val updatedKeys = (
                currentMedicine.takenDoseKeys + key
                ).distinct()

        val allTaken = currentMedicine.times.all { doseTime ->
            updatedKeys.contains(doseKeyForToday(doseTime))
        }

        val updatedMedicine = currentMedicine.copy(
            takenDoseKeys = updatedKeys,
            isTaken = allTaken
        )

        repository.updateMedicine(updatedMedicine) { saved, error ->
            if (!saved) {
                showMessage(error ?: "Failed to update dose.")
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (currentScreen in listOf(
                    AppScreen.HOME,
                    AppScreen.SCHEDULE,
                    AppScreen.HISTORY,
                    AppScreen.SETTINGS
                )
            ) {
                NavigationBar {

                    val items = listOf(
                        AppScreen.HOME to "Home",
                        AppScreen.SCHEDULE to "Schedule",
                        AppScreen.HISTORY to "History",
                        AppScreen.SETTINGS to "Settings"
                    )

                    items.forEach { (screen, label) ->

                        NavigationBarItem(
                            selected = currentScreen == screen,
                            onClick = {
                                currentScreen = screen
                            },
                            icon = {
                                Text(
                                    when (screen) {
                                        AppScreen.HOME -> "⌂"
                                        AppScreen.SCHEDULE -> "▦"
                                        AppScreen.HISTORY -> "◷"
                                        else -> "⚙️"
                                    }
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (currentScreen) {

                AppScreen.HOME -> HomeScreen(
                    medicines = medicines,
                    showFirstMedicinePrompt =
                        repository.hasEverAddedMedicine.value == false,

                    onAdd = {
                        currentScreen = AppScreen.ADD
                    },

                    onOpen = { id ->
                        selectedId = id
                        currentScreen = AppScreen.DETAILS
                    },

                    onDoseTaken = { medicine, time ->
                        markDoseTaken(medicine, time)
                    }
                )

                AppScreen.SCHEDULE -> ScheduleScreen(
                    medicines = medicines,

                    onOpen = { id ->
                        selectedId = id
                        currentScreen = AppScreen.DETAILS
                    },

                    onDoseTaken = { medicine, time ->
                        markDoseTaken(medicine, time)
                    }
                )

                AppScreen.HISTORY -> HistoryScreen(
                    medicines = medicines
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    onLogout = {
                        com.google.firebase.auth.FirebaseAuth
                            .getInstance()
                            .signOut()
                    }
                )

                AppScreen.ADD -> MedicineFormScreen(
                    medicine = null,

                    onBack = {
                        currentScreen = AppScreen.HOME
                    },

                    onSave = { medicine ->

                        val error = MedicineValidator.validate(medicine)

                        if (error != null) {
                            showMessage(error)
                        } else {

                            val newMedicine = medicine.copy(
                                id = UUID.randomUUID().toString()
                            )

                            repository.addMedicine(newMedicine) { saved, saveError ->

                                if (saved) {

                                    // NEW: Schedule using selected days and dates.
                                    newMedicine.times.forEach { doseTime ->

                                        MedicineAlarmScheduler.scheduleDailyDose(
                                            context = context,
                                            medicineId = newMedicine.id,
                                            medicineName = newMedicine.name,
                                            dosage = newMedicine.dosage,
                                            time = doseTime,
                                            frequency = newMedicine.frequency,
                                            startDate = newMedicine.startDate,
                                            endDate = newMedicine.endDate
                                        )
                                    }

                                    currentScreen = AppScreen.HOME

                                    showMessage(
                                        "${newMedicine.name} added successfully!"
                                    )

                                } else {
                                    showMessage(
                                        saveError ?: "Failed to save medicine."
                                    )
                                }
                            }
                        }
                    }
                )

                AppScreen.DETAILS -> {

                    selectedMedicine?.let { medicine ->

                        DetailsScreen(
                            medicine = medicine,

                            onBack = {
                                currentScreen = AppScreen.HOME
                            },

                            onEdit = {
                                currentScreen = AppScreen.EDIT
                            },

                            onDelete = {

                                repository.deleteMedicine(medicine.id) { deleted, error ->

                                    if (deleted) {

                                        MedicineAlarmScheduler.cancelMedicine(
                                            context,
                                            medicine.id
                                        )

                                        selectedId = ""
                                        currentScreen = AppScreen.HOME

                                        showMessage(
                                            "Medicine deleted successfully!"
                                        )

                                    } else {
                                        showMessage(
                                            error ?: "Failed to delete medicine."
                                        )
                                    }
                                }
                            }
                        )
                    }
                }

                AppScreen.EDIT -> {

                    selectedMedicine?.let { medicine ->

                        MedicineFormScreen(
                            medicine = medicine,

                            onBack = {
                                currentScreen = AppScreen.DETAILS
                            },

                            onSave = { updated ->

                                val error = MedicineValidator.validate(updated)

                                if (error != null) {
                                    showMessage(error)
                                } else {

                                    val updatedMedicine = updated.copy(
                                        id = medicine.id
                                    )

                                    repository.updateMedicine(updatedMedicine) { saved, saveError ->

                                        if (saved) {

                                            // Cancel previous alarms.
                                            MedicineAlarmScheduler.cancelMedicine(
                                                context,
                                                medicine.id
                                            )

                                            // NEW: Schedule using updated days and dates.
                                            updatedMedicine.times.forEach { doseTime ->

                                                MedicineAlarmScheduler.scheduleDailyDose(
                                                    context = context,
                                                    medicineId = updatedMedicine.id,
                                                    medicineName = updatedMedicine.name,
                                                    dosage = updatedMedicine.dosage,
                                                    time = doseTime,
                                                    frequency = updatedMedicine.frequency,
                                                    startDate = updatedMedicine.startDate,
                                                    endDate = updatedMedicine.endDate
                                                )
                                            }

                                            showMessage(
                                                "Medicine updated successfully!"
                                            )

                                            currentScreen = AppScreen.DETAILS

                                        } else {
                                            showMessage(
                                                saveError ?: "Failed to update medicine."
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
