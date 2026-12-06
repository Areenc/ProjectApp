
package com.example.projectapp.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object MedicineAlarmScheduler {

    private const val PREFS = "medicine_alarms"
    private const val PREFIX = "dose_"

    // Schedule a medicine dose with its selected days and treatment period.
    fun scheduleDailyDose(
        context: Context,
        medicineId: String,
        medicineName: String,
        dosage: String,
        time: String,
        frequency: String = "Every Day",
        startDate: String = "",
        endDate: String = ""
    ) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val key = PREFIX + "${medicineId}_${time.hashCode()}"

        val data = JSONObject().apply {
            put("id", medicineId)
            put("name", medicineName)
            put("dosage", dosage)
            put("time", time)
            put("frequency", frequency)
            put("startDate", startDate)
            put("endDate", endDate)
        }

        prefs.edit().putString(key, data.toString()).apply()

        scheduleNext(context, data)
    }

    // Find the next valid dose date.
    private fun scheduleNext(
        context: Context,
        data: JSONObject
    ) {
        val medicineId = data.optString("id")
        val medicineName = data.optString("name")
        val dosage = data.optString("dosage")
        val time = data.optString("time")
        val frequency = data.optString("frequency", "Every Day")
        val startDate = data.optString("startDate")
        val endDate = data.optString("endDate")

        val timeFormatter = SimpleDateFormat(
            "hh:mm a",
            Locale.US
        ).apply {
            isLenient = false
        }

        val parsedTime = try {
            timeFormatter.parse(time)
        } catch (_: Exception) {
            null
        } ?: return

        val dateFormatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        val selectedDays = frequency
            .split(",")
            .map { it.trim() }

        val everyDay =
            frequency.equals("Daily", true) ||
                    frequency.equals("Every Day", true)

        val timeCalendar = Calendar.getInstance().apply {
            this.time = parsedTime
        }

        val now = System.currentTimeMillis()

        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Search for the next valid date.
        repeat(3660) {

            val candidateDate = dateFormatter.format(candidate.time)

            // Do not schedule before treatment starts.
            if (startDate.isNotBlank() &&
                candidateDate < startDate
            ) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
                return@repeat
            }

            // Stop after treatment ends.
            if (endDate.isNotBlank() &&
                candidateDate > endDate
            ) {
                return
            }

            val dayName = SimpleDateFormat(
                "EEEE",
                Locale.US
            ).format(candidate.time)

            val isSelectedDay =
                everyDay || selectedDays.any {
                    it.equals(dayName, ignoreCase = true)
                }

            if (isSelectedDay) {

                val alarmCalendar = candidate.clone() as Calendar

                alarmCalendar.set(
                    Calendar.HOUR_OF_DAY,
                    timeCalendar.get(Calendar.HOUR_OF_DAY)
                )

                alarmCalendar.set(
                    Calendar.MINUTE,
                    timeCalendar.get(Calendar.MINUTE)
                )

                alarmCalendar.set(Calendar.SECOND, 0)
                alarmCalendar.set(Calendar.MILLISECOND, 0)

                if (alarmCalendar.timeInMillis > now) {

                    scheduleAlarm(
                        context = context,
                        medicineId = medicineId,
                        medicineName = medicineName,
                        dosage = dosage,
                        time = time,
                        triggerAt = alarmCalendar.timeInMillis
                    )

                    return
                }
            }

            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    // Create the actual Android alarm.
    private fun scheduleAlarm(
        context: Context,
        medicineId: String,
        medicineName: String,
        dosage: String,
        time: String,
        triggerAt: Long
    ) {
        val intent = Intent(
            context,
            MedicineAlarmReceiver::class.java
        ).apply {
            putExtra("medicine_id", medicineId)
            putExtra("medicine_name", medicineName)
            putExtra("dosage", dosage)
            putExtra("medicine_time", time)
        }

        val requestCode = "$medicineId|$time".hashCode()

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            alarmManager.canScheduleExactAlarms()
        ) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    // Schedule the next dose using the saved medicine information.
    fun scheduleNextSavedDose(
        context: Context,
        medicineId: String,
        time: String
    ) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val key = PREFIX + "${medicineId}_${time.hashCode()}"

        val savedData = prefs.getString(key, null) ?: return

        try {
            scheduleNext(
                context,
                JSONObject(savedData)
            )
        } catch (_: Exception) {
            // Ignore invalid saved alarm data.
        }
    }

    // Cancel all alarms belonging to one medicine.
    fun cancelMedicine(
        context: Context,
        medicineId: String
    ) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val editor = prefs.edit()

        prefs.all.forEach { (key, value) ->

            if (key.startsWith(PREFIX) && value is String) {

                try {
                    val data = JSONObject(value)

                    if (data.optString("id") == medicineId) {

                        val time = data.optString("time")

                        val intent = Intent(
                            context,
                            MedicineAlarmReceiver::class.java
                        )

                        val pendingIntent = PendingIntent.getBroadcast(
                            context,
                            "$medicineId|$time".hashCode(),
                            intent,
                            PendingIntent.FLAG_NO_CREATE or
                                    PendingIntent.FLAG_IMMUTABLE
                        )

                        pendingIntent?.let {
                            val alarmManager = context.getSystemService(
                                Context.ALARM_SERVICE
                            ) as AlarmManager

                            alarmManager.cancel(it)
                            it.cancel()
                        }

                        editor.remove(key)
                    }
                } catch (_: Exception) {
                    // Ignore invalid saved alarm data.
                }
            }
        }

        editor.apply()
    }

    // Restore saved alarms.
    fun restoreAlarms(context: Context) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        prefs.all.forEach { (key, value) ->

            if (key.startsWith(PREFIX) && value is String) {

                try {
                    val data = JSONObject(value)
                    scheduleNext(context, data)

                } catch (_: Exception) {
                    // Ignore invalid saved alarm data.
                }
            }
        }
    }
}
