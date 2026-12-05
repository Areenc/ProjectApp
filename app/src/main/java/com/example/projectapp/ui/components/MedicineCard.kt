
package com.example.projectapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectapp.model.Medicine
import com.example.projectapp.model.isDoseTakenToday
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val HealthGreen = Color(0xFF238B75)
private val SoftGreen = Color(0xFFE3F2EC)
private val SoftOrange = Color(0xFFFFF3D9)
private val SoftRed = Color(0xFFFCEAEA)
private val DarkText = Color(0xFF243B35)
private val SecondaryText = Color(0xFF71817B)
private val WarningText = Color(0xFFB7791F)
private val RedText = Color(0xFFD96868)

@Composable
fun MedicineCard(
    medicine: Medicine,
    onClick: () -> Unit,
    onDoseTaken: (String) -> Unit,
    showTakenDoses: Boolean = true
) {

    var currentTime by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    // Refresh countdown every 30 seconds.
    LaunchedEffect(medicine.id) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(30_000)
        }
    }

    val medicineTimes = medicine.times.ifEmpty {
        listOf(medicine.time)
    }

    val todayDate = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(
        Calendar.getInstance().apply {
            timeInMillis = currentTime
        }.time
    )

    val hasNotStarted = medicine.startDate.isNotBlank() &&
            todayDate < medicine.startDate

    val hasEnded = medicine.endDate.isNotBlank() &&
            todayDate > medicine.endDate

    val isTreatmentActive = !hasNotStarted && !hasEnded

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftGreen,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✚",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = HealthGreen
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = medicine.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = medicine.dosage,
                        fontSize = 14.sp,
                        color = SecondaryText
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = Color(0xFFE8EFEB)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Daily Medication Times",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(Modifier.height(10.dp))

            medicineTimes.forEach { doseTime ->

                val visibleMedicineTimes = medicineTimes.filter { doseTime ->
                    showTakenDoses || !isDoseTakenToday(medicine, doseTime)
                }

                visibleMedicineTimes.forEachIndexed { index, doseTime ->
                    val taken = isDoseTakenToday(
                        medicine,
                        doseTime
                    )

                    val scheduledTime = getTodayTimeMillis(
                        doseTime,
                        currentTime
                    )

                    val isOverdue = isTreatmentActive &&
                            !taken &&
                            scheduledTime != null &&
                            currentTime >= scheduledTime

                    val statusText = when {
                        hasNotStarted ->
                            "Treatment starts on ${
                                SimpleDateFormat("MMM d, yyyy", Locale.US).format(
                                    SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.US
                                    ).parse(medicine.startDate)!!
                                )
                            }"

                        hasEnded ->
                            "Treatment period has ended"

                        taken ->
                            "Dose taken successfully"

                        scheduledTime == null ->
                            "Invalid time format"

                        isOverdue ->
                            "Dose time has passed"

                        else ->
                            ""
                    }
                    val statusColor = when {
                        hasNotStarted || hasEnded -> SecondaryText
                        taken -> HealthGreen
                        isOverdue -> RedText
                        else -> WarningText
                    }

                    val statusBackground = when {
                        hasNotStarted || hasEnded -> Color(0xFFF1F3F2)
                        taken -> SoftGreen
                        isOverdue -> SoftRed
                        else -> SoftOrange
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "◷  $doseTime",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HealthGreen
                            )

                            if (statusText.isNotBlank()) {
                                Spacer(Modifier.height(7.dp))

                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = statusBackground
                                ) {
                                    Text(
                                        text = statusText,
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 7.dp
                                        ),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = statusColor
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        if (taken) {

                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = SoftGreen
                            ) {
                                Text(
                                    text = "✓ Taken",
                                    modifier = Modifier.padding(
                                        horizontal = 13.dp,
                                        vertical = 12.dp
                                    ),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthGreen
                                )
                            }

                        } else {

                            Button(
                                onClick = {
                                    onDoseTaken(doseTime)
                                },
                                enabled = isTreatmentActive && scheduledTime != null,
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HealthGreen
                                ),
                                contentPadding = PaddingValues(
                                    horizontal = 12.dp,
                                    vertical = 11.dp
                                )
                            ) {
                                Text(
                                    text = "Mark as Taken",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (index != visibleMedicineTimes.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 5.dp),
                            color = Color(0xFFF0F3F1)
                        )
                    }
                }
            }
        }
    }
}
    private fun getTodayTimeMillis(
        time: String,
        currentTime: Long
    ): Long? {

        return try {

            val formatter = SimpleDateFormat(
                "hh:mm a",
                Locale.US
            ).apply {
                isLenient = false
            }

            val parsed = formatter.parse(
                time.trim().uppercase(Locale.US)
            ) ?: return null

            val parsedCalendar = Calendar.getInstance().apply {
                this.time = parsed
            }

            Calendar.getInstance().apply {
                timeInMillis = currentTime

                set(
                    Calendar.HOUR_OF_DAY,
                    parsedCalendar.get(Calendar.HOUR_OF_DAY)
                )

                set(
                    Calendar.MINUTE,
                    parsedCalendar.get(Calendar.MINUTE)
                )

                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

        } catch (_: Exception) {
            null
        }
    }

    private fun formatDuration(milliseconds: Long): String {

        val totalMinutes = (milliseconds / 60_000).coerceAtLeast(0)

        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60

        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }
