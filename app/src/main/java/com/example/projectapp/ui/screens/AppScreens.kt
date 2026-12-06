
package com.example.projectapp.ui.screens
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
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
import androidx.compose.ui.text.style.TextAlign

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
    showFirstMedicinePrompt: Boolean, // NEW
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onDoseTaken: (Medicine, String) -> Unit
){


    val todayDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .format(Calendar.getInstance().time)
    }

    val todayDay = remember {
        SimpleDateFormat("EEEE", Locale.US)
            .format(Calendar.getInstance().time)
    }

    val todayMedicines = medicines.filter { medicine ->

        val isWithinDateRange =
            todayDate >= medicine.startDate &&
                    todayDate <= medicine.endDate

        val selectedDays = medicine.frequency
            .split(",")
            .map { it.trim() }

        val isScheduledToday =
            medicine.frequency.equals("Daily", ignoreCase = true) ||
                    medicine.frequency.equals("Every Day", ignoreCase = true) ||
                    selectedDays.any {
                        it.equals(todayDay, ignoreCase = true)
                    }

        isWithinDateRange && isScheduledToday
    }


    val totalDoses = todayMedicines.sumOf {
        it.times.ifEmpty { listOf(it.time) }.size
    }

    val takenDoses = todayMedicines.sumOf { medicine ->
        medicine.times.ifEmpty { listOf(medicine.time) }
            .count { time ->
                isDoseTakenToday(medicine, time)
            }
    }

    val remainingDoses = totalDoses - takenDoses
    val remainingMedicines = todayMedicines.filter { medicine ->
        medicine.times.ifEmpty { listOf(medicine.time) }
            .any { time ->
                !isDoseTakenToday(medicine, time)
            }
    }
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
                onClick = onAdd,
                shape = RoundedCornerShape(16.dp),
                color = SoftGreen
            ) {
                Text(
                    "+",
                    modifier = Modifier.padding(
                        horizontal = 17.dp,
                        vertical = 10.dp
                    ),
                    color = HealthGreen,
                    fontSize = 30.sp,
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


        }

        if (remainingMedicines.isEmpty()) {

            EmptyState(
                title = "No medicines scheduled for today",
                message = "Your medicines will appear here when their scheduled dates begin."
            )

            // NEW: Show this button only before the first medicine is added.
            if (showFirstMedicinePrompt) {
                Button(
                    onClick = onAdd,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthGreen
                    )
                ) {
                    Text("Add Your First Medicine")
                }
            }
        } else {

            remainingMedicines.forEach { medicine ->
                MedicineCard(
                    medicine = medicine,
                    onClick = {
                        onOpen(medicine.id)
                    },
                    onDoseTaken = { time ->
                        onDoseTaken(medicine, time)
                    },
                    showTakenDoses = false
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

    val context = LocalContext.current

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

    var frequencyExpanded by remember {
        mutableStateOf(false)
    }


// --------------------------------------------------
// DATE PICKER
// --------------------------------------------------



    fun openDatePicker(
        currentDate: String,
        onDateSelected: (String) -> Unit,
        minimumDate: String? = null
    ) {
        val calendar = Calendar.getInstance()

        try {
            if (currentDate.isNotBlank()) {
                val formatter = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.US
                )
                formatter.isLenient = false

                val parsed = formatter.parse(currentDate)

                if (parsed != null) {
                    calendar.time = parsed
                }
            }
        } catch (_: Exception) {
            // Use today's date if invalid.
        }

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val minimumCalendar = Calendar.getInstance().apply {
            time = today.time
        }

        if (!minimumDate.isNullOrBlank()) {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )

            val parsedMinimum = formatter.parse(minimumDate)

            if (parsedMinimum != null &&
                parsedMinimum.after(minimumCalendar.time)
            ) {
                minimumCalendar.time = parsedMinimum
            }
        }

        val picker = DatePickerDialog(
            context,
            { _, year, month, day ->

                val selectedDate = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )

                onDateSelected(selectedDate)
                error = ""
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        picker.datePicker.minDate =
            minimumCalendar.timeInMillis

        picker.show()
    }

// --------------------------------------------------
// TIME PICKER
// --------------------------------------------------

    fun openTimePicker(
        currentTime: String,
        onTimeSelected: (String) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        try {
            if (currentTime.isNotBlank()) {
                val formatter = SimpleDateFormat(
                    "hh:mm a",
                    Locale.US
                )
                val parsed = formatter.parse(currentTime)

                if (parsed != null) {
                    calendar.time = parsed
                }
            }
        } catch (_: Exception) {
            // Use the current time if the existing time is invalid.
        }

        TimePickerDialog(
            context,
            { _, hour, minute ->

                val selectedCalendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                }

                val formattedTime = SimpleDateFormat(
                    "hh:mm a",
                    Locale.US
                ).format(selectedCalendar.time)

                onTimeSelected(formattedTime.uppercase(Locale.US))
                error = ""
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

// --------------------------------------------------
// FORM UI
// --------------------------------------------------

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

        Text("Enter your medication details carefully.",
            color = SecondaryText
        )

        Spacer(Modifier.height(24.dp))

        // MEDICINE NAME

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

        // DOSAGE

        FormLabel("Dosage")

        OutlinedTextField(
            value = dosage,
            onValueChange = {
                dosage = it
                error = ""
            },
            placeholder = {
                Text("e.g. 500 mg, 10 ml")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(Modifier.height(18.dp))

        // MEDICATION TIMES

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

                OutlinedButton(
                    onClick = {
                        openTimePicker(time) { selectedTime ->

                            times = times.toMutableList().also {
                                it[index] = selectedTime
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            time.ifBlank { "Select time" },
                            color = if (time.isBlank()) {
                                SecondaryText
                            } else {
                                DarkText
                            }
                        )

                        Text("◷", color = HealthGreen)
                    }
                }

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
            "Choose the time using the clock. You can add multiple times.",
            color = SecondaryText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))

        // START DATE

        FormLabel("Start Date")

        OutlinedButton(
            onClick = {

                openDatePicker(
                    currentDate = startDate,
                    onDateSelected = { selectedDate ->

                        startDate = selectedDate

                        // Update end date if it becomes earlier than start date.
                        if (endDate.isNotBlank() && endDate < selectedDate) {
                            endDate = selectedDate
                        }
                    }
                )

            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    startDate.ifBlank { "Select start date" },
                    color = if (startDate.isBlank()) {
                        SecondaryText} else {
                        DarkText
                    }
                )

                Text("▦", color = HealthGreen)
            }
        }

        Spacer(Modifier.height(18.dp))

        // END DATE

        FormLabel("End Date")

        OutlinedButton(
            onClick = {

                openDatePicker(
                    currentDate = endDate,
                    minimumDate = startDate,
                    onDateSelected = { selectedDate ->
                        endDate = selectedDate
                    }
                )

            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    endDate.ifBlank { "Select end date" },
                    color = if (endDate.isBlank()) {
                        SecondaryText
                    } else {
                        DarkText
                    }
                )

                Text("▦", color = HealthGreen)
            }
        }

        Spacer(Modifier.height(18.dp))

        // FREQUENCY


        // MEDICATION DAYS

        val weekDays = listOf(
            "Saturday", "Sunday", "Monday",
            "Tuesday", "Wednesday", "Thursday",
            "Friday"
        )

        var selectedDays by remember(medicine) {
            mutableStateOf(
                medicine?.frequency?.let { saved ->
                    if (saved == "Daily" || saved == "Every Day") {
                        weekDays.toSet()
                    } else {
                        weekDays.filter {
                            it in saved.split(",").map { day -> day.trim() }
                        }.toSet()
                    }
                } ?: emptySet()
            )
        }

        FormLabel("Medication Days")

        Spacer(Modifier.height(12.dp))

        // FIRST ROW

        val dayRows = listOf(
            weekDays.take(3),
            weekDays.drop(3).take(3),
            weekDays.drop(6)
        )

        dayRows.forEach { rowDays ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowDays.forEach { day ->

                    val shortDay = day.take(3)
                    val isSelected = day in selectedDays

                    Surface(
                        onClick = {
                            selectedDays = if (isSelected) {
                                selectedDays - day
                            } else {
                                selectedDays + day
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            HealthGreen
                        } else {
                            Color(0xFFE5E8E6)
                        }
                    ) {
                        Text(
                            shortDay,
                            modifier = Modifier.padding(
                                vertical = 13.dp
                            ),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) {
                                Color.White
                            } else {
                                DarkText
                            }
                        )
                    }
                }

                repeat(3 - rowDays.size) {
                    Spacer(Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        // EVERY DAY BUTTON

        val isEveryDay = selectedDays.size == 7

        Surface(
            onClick = {
                selectedDays = if (isEveryDay) {
                    emptySet()
                } else {
                    weekDays.toSet()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = if (isEveryDay) {
                HealthGreen
            } else {
                Color(0xFFE5E8E6)
            }
        ) {
            Text(
                "Every Day",
                modifier = Modifier.padding(vertical = 14.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = if (isEveryDay) {
                    Color.White
                } else {
                    DarkText
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        // SELECTED DAYS

        Text(
            text = if (isEveryDay) {
                "Selected: Every Day"
            } else if (selectedDays.isEmpty()) {
                "Selected: None"
            } else {
                "Selected: " + weekDays
                    .filter { it in selectedDays }
                    .joinToString(", ")
            },
            color = HealthGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(18.dp))


        // NOTES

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

        // SAVE MEDICINE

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
                        error = "Please select all medication times."

                    cleanTimes.distinct().size != cleanTimes.size ->
                        error = "Duplicate medication times are not allowed."

                    startDate.isBlank() || endDate.isBlank() ->
                        error = "Please select the start and end dates."

                    startDate > endDate ->
                        error = "End date cannot be before start date."

                    selectedDays.isEmpty() ->
                        error = "Please select at least one medication day."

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
                                startDate = startDate,
                                endDate = endDate,
                                frequency = if (selectedDays.size == 7) {
                                    "Every Day"
                                } else {
                                    weekDays.filter { it in selectedDays }
                                        .joinToString(", ")
                                },                                notes = notes.trim(),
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
fun SettingsScreen(    onLogout: () -> Unit) {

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

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFD96868)
            )
        ) {
            Text("Logout")
        }    }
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
