
package com.example.projectapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectapp.model.Medicine
import com.example.projectapp.model.doseKeyForToday
import com.example.projectapp.model.isDoseTakenToday
import com.example.projectapp.ui.components.MedicineCard
import java.text.SimpleDateFormat
import java.util.Locale

private val HealthGreen = Color(0xFF238B75)
private val SoftGreen = Color(0xFFE3F2EC)
private val SoftOrange = Color(0xFFFFF3D9)
private val SoftRed = Color(0xFFFCEAEA)
private val DarkText = Color(0xFF243B35)
private val SecondaryText = Color(0xFF71817B)
private val WarningText = Color(0xFFB7791F)
private val RedText = Color(0xFFD96868)

// --------------------------------------------------
// HOME SCREEN
// --------------------------------------------------

@Composable
fun HomeScreen(
    medicines: List<Medicine>,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onDoseTaken: (Medicine, String) -> Unit
) {

    val totalDoses = medicines.sumOf {
        it.times.ifEmpty { listOf(it.time) }.size
    }

    val takenDoses = medicines.sumOf { medicine ->
        medicine.times.ifEmpty { listOf(medicine.time) }
            .count { time ->
                isDoseTakenToday(medicine, time)
            }
    }

    val remainingDoses = totalDoses - takenDoses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    "MediTrack",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = HealthGreen
                )

                Text(
                    "Your health, organized.",
                    color = SecondaryText,
                    fontSize = 14.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftGreen
            ) {
                Text(
                    "✚",
                    modifier = Modifier.padding(14.dp),
                    color = HealthGreen,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = HealthGreen
            )
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                Text(
                    "Hello! Stay Healthy",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Keep track of your daily medication.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    SummaryItem(
                        total = medicines.size.toString(),
                        label = "Medicines"
                    )

                    SummaryItem(
                        total = takenDoses.toString(),
                        label = "Taken today"
                    )

                    SummaryItem(
                        total = remainingDoses.toString(),
                        label = "Remaining"
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "Today's Schedule",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            TextButton(onClick = onAdd) {
                Text(
                    "+ Add Medicine",
                    color = HealthGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (medicines.isEmpty()) {

            EmptyState(
                title = "No medicines yet",
                message = "Add your first medicine to organize your schedule."
            )

            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HealthGreen
                )
            ) {
                Text("Add Your First Medicine")
            }

        } else {

            medicines.forEach { medicine ->

                MedicineCard(
                    medicine = medicine,
                    onClick = {
                        onOpen(medicine.id)
                    },
                    onDoseTaken = { time ->
                        onDoseTaken(medicine, time)
                    }
                )

                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Small steps, healthier days.",
            color = SecondaryText,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 13.sp
        )
    }
}

// --------------------------------------------------
// SCHEDULE SCREEN
// --------------------------------------------------

@Composable
fun ScheduleScreen(
    medicines: List<Medicine>,
    onOpen: (String) -> Unit,
    onDoseTaken: (Medicine, String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Medicine Schedule",
            subtitle = "Your daily medication times."
        )

        Spacer(Modifier.height(20.dp))

        if (medicines.isEmpty()) {

            EmptyState(
                "Your schedule is empty",
                "Your medicines will appear here."
            )

        } else {

            medicines.forEach { medicine ->

                MedicineCard(
                    medicine = medicine,
                    onClick = {
                        onOpen(medicine.id)
                    },
                    onDoseTaken = { time ->
                        onDoseTaken(medicine, time)
                    }
                )

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// --------------------------------------------------
// DOSE HISTORY
// --------------------------------------------------

@Composable
fun HistoryScreen(
    medicines: List<Medicine>
) {

    val allDoses = medicines.flatMap { medicine ->
        medicine.times.ifEmpty { listOf(medicine.time) }
            .map { time -> medicine to time }
    }

    val takenCount = allDoses.count { (medicine, time) ->
        isDoseTakenToday(medicine, time)
    }

    val pendingCount = allDoses.size - takenCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Dose History",
            subtitle = "Review your daily medication progress."
        )

        Spacer(Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SummaryCard(
                title = "Taken",
                value = takenCount.toString(),
                background = SoftGreen,
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Remaining",
                value = pendingCount.toString(),
                background = SoftOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Medication Records",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.height(12.dp))

        if (allDoses.isEmpty()) {

            EmptyState(
                "No records available",
                "Medication records will appear here."
            )

        } else {

            allDoses.forEach { (medicine, time) ->

                val taken = isDoseTakenToday(medicine, time)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (taken) SoftGreen else SoftOrange
                        ) {

                            Text(
                                if (taken) "✓" else "◷",
                                modifier = Modifier.padding(12.dp),
                                color = if (taken) HealthGreen else WarningText,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                medicine.name,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Text(
                                "${medicine.dosage} • $time",
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            if (taken) "Taken" else "Pending",
                            color = if (taken) HealthGreen else WarningText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// ADD AND EDIT MEDICINE
// --------------------------------------------------

@Composable
fun MedicineFormScreen(
    medicine: Medicine?,
    onBack: () -> Unit,
    onSave: (Medicine) -> Unit
) {

    var name by remember(medicine) {
        mutableStateOf(medicine?.name ?: "")
    }

    var dosage by remember(medicine) {
        mutableStateOf(medicine?.dosage ?: "")
    }

    var times by remember(medicine) {
        mutableStateOf(
            medicine?.times?.ifEmpty {
                listOf(medicine.time)
            } ?: listOf("")
        )
    }

    var startDate by remember(medicine) {
        mutableStateOf(medicine?.startDate ?: "")
    }

    var endDate by remember(medicine) {
        mutableStateOf(medicine?.endDate ?: "")
    }

    var frequency by remember(medicine) {
        mutableStateOf(medicine?.frequency ?: "Daily")
    }

    var notes by remember(medicine) {
        mutableStateOf(medicine?.notes ?: "")
    }

    var error by remember(medicine) {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back", color = HealthGreen)
        }

        Text(
            if (medicine == null) "Add Medicine" else "Edit Medicine",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Enter your medication details carefully.",
            color = SecondaryText
        )

        Spacer(Modifier.height(24.dp))

        FormLabel("Medicine Name")

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                error = ""
            },
            placeholder = {
                Text("e.g. Vitamin C")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        FormLabel("Dosage")

        OutlinedTextField(
            value = dosage,
            onValueChange = {
                dosage = it
            },
            placeholder = {
                Text("e.g. 500 mg")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(18.dp))

        // Multiple medication times.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            FormLabel("Medication Times")

            TextButton(
                onClick = {
                    times = times + ""
                }
            ) {
                Text(
                    "+ Add Time",
                    color = HealthGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        times.forEachIndexed { index, time ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = time,
                    onValueChange = { newTime ->

                        times = times.toMutableList().also {
                            it[index] = newTime.uppercase(Locale.US)
                        }

                        error = ""
                    },
                    placeholder = {
                        Text("08:00 AM")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                if (times.size > 1) {

                    TextButton(
                        onClick = {
                            times = times.toMutableList().also {
                                it.removeAt(index)
                            }
                        }
                    ) {
                        Text(
                            "Remove",
                            color = RedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(9.dp))
        }

        Text(
            "Example: 08:00 AM or 02:30 PM",
            color = SecondaryText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        FormLabel("Start Date")

        OutlinedTextField(
            value = startDate,
            onValueChange = {
                startDate = it
            },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        FormLabel("End Date")

        OutlinedTextField(
            value = endDate,
            onValueChange = {
                endDate = it
            },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        FormLabel("Frequency")

        OutlinedTextField(
            value = frequency,
            onValueChange = {
                frequency = it
            },
            placeholder = {
                Text("e.g. Daily or Weekly")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        FormLabel("Notes (Optional)")

        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
            },
            placeholder = {
                Text("Additional information...")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            minLines = 3
        )

        if (error.isNotBlank()) {

            Spacer(Modifier.height(10.dp))

            Text(
                error,
                color = RedText,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {

                val cleanTimes = times.map {
                    it.trim().uppercase(Locale.US)
                }

                when {

                    name.isBlank() ->
                        error = "Please enter the medicine name."

                    dosage.isBlank() ->
                        error = "Please enter the dosage."

                    cleanTimes.any { !isValidTime(it) } ->
                        error = "Enter all times in the format 08:00 AM."

                    cleanTimes.distinct().size != cleanTimes.size ->
                        error = "Duplicate medication times are not allowed."

                    startDate.isBlank() || endDate.isBlank() ->
                        error = "Please enter the start and end dates."

                    frequency.isBlank() ->
                        error = "Please enter the frequency."

                    else -> {

                        val sortedTimes = cleanTimes.sortedBy {
                            timeToMinutes(it)
                        }

                        onSave(
                            Medicine(
                                id = medicine?.id ?: "",
                                name = name.trim(),
                                dosage = dosage.trim(),
                                time = sortedTimes.first(),
                                times = sortedTimes,
                                startDate = startDate.trim(),
                                endDate = endDate.trim(),
                                frequency = frequency.trim(),
                                notes = notes.trim(),
                                takenDoseKeys = medicine?.takenDoseKeys
                                    ?: emptyList(),
                                isTaken = medicine?.isTaken ?: false
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HealthGreen
            )
        ) {

            Text(
                if (medicine == null) "Save Medicine" else "Save Changes",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

private fun isValidTime(time: String): Boolean {

    return try {
        val formatter = SimpleDateFormat(
            "hh:mm a",
            Locale.US
        ).apply {
            isLenient = false
        }

        val parsed = formatter.parse(time)

        parsed != null &&
                formatter.format(parsed).equals(time, ignoreCase = true)

    } catch (_: Exception) {
        false
    }
}

private fun timeToMinutes(time: String): Int {

    val formatter = SimpleDateFormat(
        "hh:mm a",
        Locale.US
    )

    val date = formatter.parse(time) ?: return 0

    val calendar = java.util.Calendar.getInstance().apply {
        this.time = date
    }

    return calendar.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
            calendar.get(java.util.Calendar.MINUTE)
}

// --------------------------------------------------
// MEDICINE DETAILS
// --------------------------------------------------

@Composable
fun DetailsScreen(
    medicine: Medicine,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back", color = HealthGreen)
        }

        Text(
            "Medicine Details",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftGreen
                ) {
                    Text(
                        "✚",
                        modifier = Modifier.padding(16.dp),
                        color = HealthGreen,
                        fontSize = 28.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    medicine.name,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Text(
                    medicine.dosage,
                    color = HealthGreen,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(20.dp))

                HorizontalDivider(color = Color(0xFFE8EFEB))

                DetailRow(
                    "Medication Times",
                    medicine.times.joinToString(" • ")
                )

                DetailRow("Start Date", medicine.startDate)
                DetailRow("End Date", medicine.endDate)
                DetailRow("Frequency", medicine.frequency)

                DetailRow(
                    "Notes",
                    medicine.notes.ifBlank {
                        "No additional notes"
                    }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HealthGreen
            )
        ) {
            Text("Edit Medicine")
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                showDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = RedText
            )
        ) {
            Text("Delete Medicine")
        }
    }

    if (showDialog) {

        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            shape = RoundedCornerShape(22.dp),
            title = {
                Text("Delete Medicine?")
            },
            text = {
                Text(
                    "Are you sure you want to delete ${medicine.name}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = RedText)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Cancel", color = HealthGreen)
                }
            }
        )
    }
}

// --------------------------------------------------
// SETTINGS
// --------------------------------------------------

@Composable
fun SettingsScreen() {

    var notifications by remember {
        mutableStateOf(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8F6))
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Settings",
            subtitle = "Customize your MediTrack experience."
        )

        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Medication Reminders",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        "Enable or disable reminders",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }

                Switch(
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = HealthGreen
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    "Time Format",
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "12-hour format",
                    color = SecondaryText
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = Color(0xFFE8EFEB)
                )

                Text(
                    "App Version",
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Text(
                    "1.0",
                    color = SecondaryText
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "MediTrack",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = HealthGreen,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your health, our priority.",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = SecondaryText,
            fontSize = 13.sp
        )
    }
}

// --------------------------------------------------
// REUSABLE COMPONENTS
// --------------------------------------------------

@Composable
private fun SummaryItem(
    total: String,
    label: String
) {

    Column {
        Text(
            total,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            color = Color.White,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String
) {

    Column {

        Text(
            title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.height(5.dp))

        Text(
            subtitle,
            fontSize = 14.sp,
            color = SecondaryText
        )
    }
}

@Composable
private fun FormLabel(text: String) {

    Text(
        text,
        fontWeight = FontWeight.SemiBold,
        color = DarkText,
        fontSize = 14.sp
    )

    Spacer(Modifier.height(7.dp))
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {

        Text(
            label,
            color = SecondaryText,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(4.dp))

        Text(
            value,
            color = DarkText,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    background: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Text(
                value,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Text(
                title,
                color = DarkText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    message: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "✚",
                fontSize = 34.sp,
                color = HealthGreen
            )

            Spacer(Modifier.height(12.dp))

            Text(
                title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(Modifier.height(6.dp))

            Text(
                message,
                color = SecondaryText,
                fontSize = 13.sp
            )
        }
    }
}
