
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

    fun scheduleDailyDose(
        context: Context,
        medicineId: String,
        medicineName: String,
        dosage: String,
        time: String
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
        }

        prefs.edit().putString(key, data.toString()).apply()

        scheduleNext(
            context,
            medicineId,
            medicineName,
            dosage,
            time
        )
    }

    private fun scheduleNext(
        context: Context,
        medicineId: String,
        medicineName: String,
        dosage: String,
        time: String
    ) {
        val formatter = SimpleDateFormat(
            "hh:mm a",
            Locale.US
        ).apply {
            isLenient = false
        }

        val parsedTime = formatter.parse(time) ?: return

        val parsedCalendar = Calendar.getInstance().apply {
            this.time = parsedTime
        }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY,
                parsedCalendar.get(Calendar.HOUR_OF_DAY))

            set(Calendar.MINUTE,
                parsedCalendar.get(Calendar.MINUTE))

            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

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
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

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
            }
        }

        editor.apply()
    }

    fun restoreAlarms(context: Context) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        prefs.all.forEach { (_, value) ->
            if (value is String) {
                try {
                    val data = JSONObject(value)

                    scheduleNext(
                        context,
                        data.getString("id"),
                        data.getString("name"),
                        data.getString("dosage"),
                        data.getString("time")
                    )
                } catch (_: Exception) {
                    // Ignore invalid saved alarm data
                }
            }
        }
    }
}
