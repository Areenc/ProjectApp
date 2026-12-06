
package com.example.projectapp.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MedicineAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        val id = intent.getStringExtra("medicine_id") ?: return
        val name = intent.getStringExtra("medicine_name") ?: return
        val dosage = intent.getStringExtra("dosage") ?: return
        val time = intent.getStringExtra("medicine_time") ?: return

        MedicineNotificationHelper.showNotification(
            context = context,
            medicineId = id,
            medicineName = name,
            dosage = dosage,
            time = time
        )

        // Schedule the next valid dose using saved days and dates.
        MedicineAlarmScheduler.scheduleNextSavedDose(
            context = context,
            medicineId = id,
            time = time
        )
    }
}
