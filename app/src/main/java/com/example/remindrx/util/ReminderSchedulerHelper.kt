package com.example.remindrx.util

import android.content.Context
import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.service.ReminderScheduler
import java.util.Calendar

object ReminderSchedulerHelper {
    fun scheduleMedicineReminders(
        context: Context,
        medicine: Medicine,
        schedule: Schedule
    ) {
        // Cancel existing reminders for this medicine
        ReminderScheduler.cancelReminder(context, medicine.medId)

        if (schedule.type == "PRN" || schedule.type == "as_needed") {
            // No reminders for PRN medicines
            return
        }

        val calendar = Calendar.getInstance()
        val now = System.currentTimeMillis()

        // Schedule reminders based on schedule type
        when (schedule.type) {
            "daily" -> {
                schedule.times.forEach { timeStr ->
                    val (hour, minute) = timeStr.split(":").map { it.toInt() }
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    // If time has passed today, schedule for tomorrow
                    if (calendar.timeInMillis <= now) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }

                    // Schedule recurring reminders (simplified - would need WorkManager for proper recurrence)
                    ReminderScheduler.scheduleReminder(
                        context = context,
                        medId = medicine.medId,
                        medName = medicine.brandName,
                        dose = "${medicine.strength} ${medicine.form}",
                        timeInMillis = calendar.timeInMillis
                    )
                }
            }
            "weekly" -> {
                schedule.times.forEach { timeStr ->
                    val (hour, minute) = timeStr.split(":").map { it.toInt() }
                    schedule.daysOfWeek.forEach { dayOfWeek ->
                        calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek)
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)

                        // If time has passed this week, schedule for next week
                        if (calendar.timeInMillis <= now) {
                            calendar.add(Calendar.WEEK_OF_YEAR, 1)
                        }

                        // Use a unique ID for each day/time combination
                        val uniqueId = medicine.medId * 1000 + dayOfWeek * 10 + hour
                        ReminderScheduler.scheduleReminder(
                            context = context,
                            medId = uniqueId,
                            medName = medicine.brandName,
                            dose = "${medicine.strength} ${medicine.form}",
                            timeInMillis = calendar.timeInMillis
                        )
                    }
                }
            }
            "one_time" -> {
                if (schedule.startDate > now) {
                    schedule.times.forEach { timeStr ->
                        val (hour, minute) = timeStr.split(":").map { it.toInt() }
                        calendar.timeInMillis = schedule.startDate
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)

                        ReminderScheduler.scheduleReminder(
                            context = context,
                            medId = medicine.medId,
                            medName = medicine.brandName,
                            dose = "${medicine.strength} ${medicine.form}",
                            timeInMillis = calendar.timeInMillis
                        )
                    }
                }
            }
        }
    }

    fun cancelMedicineReminders(context: Context, medId: Long) {
        ReminderScheduler.cancelReminder(context, medId)
    }
}

