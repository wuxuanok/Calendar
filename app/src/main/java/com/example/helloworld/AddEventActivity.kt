package com.example.helloworld

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.helloworld.database.CalendarEvent
import com.example.helloworld.database.EventDatabase
import com.example.helloworld.databinding.ActivityAddEventBinding
import com.example.helloworld.receiver.ReminderReceiver
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class AddEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding
    private val startCalendar = Calendar.getInstance()
    private val endCalendar = Calendar.getInstance().apply { add(Calendar.HOUR, 1) }
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dateMillis = intent.getLongExtra("date", -1)
        if (dateMillis != -1L) {
            startCalendar.timeInMillis = dateMillis
            endCalendar.timeInMillis = dateMillis + 3600000
        }
        updateDateTimeButtons()

        binding.btnStartDate.setOnClickListener { showDatePicker(true) }
        binding.btnStartTime.setOnClickListener { showTimePicker(true) }
        binding.btnEndDate.setOnClickListener { showDatePicker(false) }
        binding.btnEndTime.setOnClickListener { showTimePicker(false) }
        binding.btnSave.setOnClickListener { saveEvent() }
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

    private fun saveEvent() {
        Log.e("alarm", "=== saveEvent 被点了 ===")
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            Snackbar.make(binding.btnSave, "请输入标题", Snackbar.LENGTH_SHORT).show()
            return
        }

        val event = CalendarEvent(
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

        // 统一在一个协程里完成：存库 + 注册闹钟
        CoroutineScope(Dispatchers.Main).launch {
            Log.e("alarm", "协程已启动")
            // 1. 存库
            val id = withContext(Dispatchers.IO) {
                EventDatabase.get(this@AddEventActivity).eventDao().insert(event)
                // 取刚插入的 id
                EventDatabase.get(this@AddEventActivity).eventDao().getAllEvents().last().id
            }

            // 2. 注册系统闹钟（reminderTime > 当前时间才有效）
//            if (event.hasReminder && event.reminderTime > System.currentTimeMillis()) {
//                val pi = ReminderReceiver.pendingIntent(
//                    this@AddEventActivity,
//                    id,
//                    event.title,
//                    "${event.title} 将于 ${timeFormat.format(Date(event.startTime))} 开始"
//                )
//                val am = getSystemService(ALARM_SERVICE) as AlarmManager
//                am.setExact(AlarmManager.RTC_WAKEUP, event.reminderTime, pi)
//            }
            Log.e("alarm", "准备无脑 10 秒测试")
            val testTime = System.currentTimeMillis() + 10_000
            val pi = ReminderReceiver.pendingIntent(    this@AddEventActivity, 9999, "测试", "10 秒测试")
            val am = getSystemService(ALARM_SERVICE) as AlarmManager
            am.setExact(AlarmManager.RTC_WAKEUP, testTime, pi)
            Log.e("alarm", "setExact 已调用 10 秒后")



            Snackbar.make(binding.btnSave, "事件已保存", Snackbar.LENGTH_SHORT).show()
            finish()
        }

        Log.d("alarm", "注册闹钟 ${event.reminderTime} ")
    }
}