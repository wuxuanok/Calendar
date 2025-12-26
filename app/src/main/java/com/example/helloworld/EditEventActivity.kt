package com.example.helloworld

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.helloworld.database.CalendarEvent
import com.example.helloworld.database.EventDatabase
import com.example.helloworld.databinding.ActivityAddEventBinding
import com.example.helloworld.receiver.ReminderReceiver
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class EditEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding
    private val startCalendar = Calendar.getInstance()
    private val endCalendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    private var eventId: Int = -1
    private lateinit var oldEvent: CalendarEvent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "编辑事件"

        eventId = intent.getIntExtra("event_id", -1)
        if (eventId == -1) {
            finish()
            return
        }

        // 加载旧数据
        CoroutineScope(Dispatchers.Main).launch {
            oldEvent = withContext(Dispatchers.IO) {
                EventDatabase.get(this@EditEventActivity).eventDao().getEventById(eventId)!!
            }
            // 回填 UI
            binding.etTitle.setText(oldEvent.title)
            binding.etDescription.setText(oldEvent.description)
            binding.etLocation.setText(oldEvent.location)
            binding.cbReminder.isChecked = oldEvent.hasReminder
            startCalendar.timeInMillis = oldEvent.startTime
            endCalendar.timeInMillis = oldEvent.endTime
            updateDateTimeButtons()
        }

        binding.btnStartDate.setOnClickListener { showDatePicker(true) }
        binding.btnStartTime.setOnClickListener { showTimePicker(true) }
        binding.btnEndDate.setOnClickListener { showDatePicker(false) }
        binding.btnEndTime.setOnClickListener { showTimePicker(false) }

        binding.btnSave.setOnClickListener { saveChanges() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun showDatePicker(isStart: Boolean) {
        val cal = if (isStart) startCalendar else endCalendar
        DatePickerDialog(this, { _, y, m, d ->
            cal.set(Calendar.YEAR, y)
            cal.set(Calendar.MONTH, m)
            cal.set(Calendar.DAY_OF_MONTH, d)
            updateDateTimeButtons()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePicker(isStart: Boolean) {
        val cal = if (isStart) startCalendar else endCalendar
        TimePickerDialog(this, { _, h, m ->
            cal.set(Calendar.HOUR_OF_DAY, h)
            cal.set(Calendar.MINUTE, m)
            updateDateTimeButtons()
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }

    private fun updateDateTimeButtons() {
        binding.btnStartDate.text = dateFormat.format(startCalendar.time)
        binding.btnStartTime.text = timeFormat.format(startCalendar.time)
        binding.btnEndDate.text = dateFormat.format(endCalendar.time)
        binding.btnEndTime.text = timeFormat.format(endCalendar.time)
    }

    private fun saveChanges() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            Snackbar.make(binding.btnSave, "请输入标题", Snackbar.LENGTH_SHORT).show()
            return
        }

        val newEvent = oldEvent.copy(
            title = title,
            description = binding.etDescription.text.toString().trim(),
            location = binding.etLocation.text.toString().trim(),
            startTime = startCalendar.timeInMillis,
            endTime = endCalendar.timeInMillis,
            dateStr = dateFormat.format(startCalendar.time),
            hasReminder = binding.cbReminder.isChecked,
            reminderTime = if (binding.cbReminder.isChecked)
                startCalendar.timeInMillis - 15 * 60 * 1000
            else 0
        )

        CoroutineScope(Dispatchers.Main).launch {
            // 1. 取消旧闹钟（无论有没有提醒都 cancel，防止残留）
            val oldPi = ReminderReceiver.pendingIntent(
                this@EditEventActivity,
                oldEvent.id,
                oldEvent.title,
                ""
            )
            val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(oldPi)

            // 2. 更新数据库
            withContext(Dispatchers.IO) {
                EventDatabase.get(this@EditEventActivity).eventDao().update(newEvent)
            }

            // 3. 重新注册闹钟（仅当开启且时间在未来）
            if (newEvent.hasReminder && newEvent.reminderTime > System.currentTimeMillis()) {
                // Android 12+ 先判断权限
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    Snackbar.make(binding.btnSave, "需要“设置精确闹钟”权限才能重新开启提醒", Snackbar.LENGTH_LONG)
                        .setAction("去开启") {
                            val intent = Intent(
                                android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                android.net.Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        }.show()
                } else {
                    val newPi = ReminderReceiver.pendingIntent(
                        this@EditEventActivity,
                        newEvent.id,
                        newEvent.title,
                        "${newEvent.title} 将于 ${
                            timeFormat.format(Date(newEvent.startTime))
                        } 开始"
                    )
                    am.setExact(AlarmManager.RTC_WAKEUP, newEvent.reminderTime, newPi)
                }
            }

            Snackbar.make(binding.btnSave, "已保存", Snackbar.LENGTH_SHORT).show()
            finish()
        }
    }
}