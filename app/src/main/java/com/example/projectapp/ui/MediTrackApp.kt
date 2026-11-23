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
fun MediTrackApp() {

    val context = LocalContext.current

    var currentScreen by remember {
        mutableStateOf(AppScreen.HOME)
    }

    var selectedId by remember {
        mutableStateOf("")
    }

    val repository = remember {
        MedicineRepository()
    }

    val medicines = repository.getAllMedicines()

    fun showMessage(message: String) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    LaunchedEffect(Unit) {
        MedicineAlarmScheduler.restoreAlarms(context)

        medicines.forEach { medicine ->
            medicine.times.forEach { doseTime ->
                MedicineAlarmScheduler.scheduleDailyDose(
                    context = context,
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    time = doseTime
                )
            }
        }
    }

    val selectedMedicine = repository.getMedicineById(selectedId)

    fun markDoseTaken(medicine: Medicine, time: String) {

        val index = medicines.indexOfFirst {
            it.id == medicine.id
        }

        if (index >= 0) {

            val key = doseKeyForToday(time)

            val updatedKeys = (
                    medicines[index].takenDoseKeys + key
                    ).distinct()

            val allTaken = medicine.times.all { doseTime ->
                updatedKeys.contains(doseKeyForToday(doseTime))
            }

            medicines[index] = medicine.copy(
                takenDoseKeys = updatedKeys,
                isTaken = allTaken
            )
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
                                        else -> "⚙"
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

                AppScreen.SETTINGS -> SettingsScreen()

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

                            val saved = repository.addMedicine(newMedicine)

                            if (saved) {

                                newMedicine.times.forEach { doseTime ->
                                    MedicineAlarmScheduler.scheduleDailyDose(
                                        context = context,
                                        medicineId = newMedicine.id,
                                        medicineName = newMedicine.name,
                                        dosage = newMedicine.dosage,
                                        time = doseTime
                                    )
                                }

                                currentScreen = AppScreen.HOME

                                showMessage(
                                    "Medicine added successfully!"
                                )

                            } else {
                                showMessage(
                                    "Failed to save medicine."
                                )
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

                                MedicineAlarmScheduler.cancelMedicine(
                                    context,
                                    medicine.id
                                )

                                medicines.remove(medicine)

                                selectedId = ""
                                currentScreen = AppScreen.HOME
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

                                    val index = medicines.indexOfFirst {
                                        it.id == medicine.id
                                    }

                                    if (index >= 0) {

                                        val updatedMedicine = updated.copy(
                                            id = medicine.id
                                        )

                                        MedicineAlarmScheduler.cancelMedicine(
                                            context,
                                            medicine.id
                                        )

                                        medicines[index] = updatedMedicine

                                        updatedMedicine.times.forEach { doseTime ->
                                            MedicineAlarmScheduler.scheduleDailyDose(
                                                context = context,
                                                medicineId = updatedMedicine.id,
                                                medicineName = updatedMedicine.name,
                                                dosage = updatedMedicine.dosage,
                                                time = doseTime
                                            )
                                        }

                                        showMessage(
                                            "Medicine updated successfully!"
                                        )

                                        currentScreen = AppScreen.DETAILS

                                    } else {
                                        showMessage(
                                            "Medicine not found."
                                        )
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