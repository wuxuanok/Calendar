package com.example.helloworld

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.helloworld.adapters.ViewPagerAdapter
import com.example.helloworld.databinding.ActivityMainBinding
import com.example.helloworld.receiver.ReminderReceiver
import com.google.android.material.snackbar.Snackbar
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.e("MainActivity", "=== onCreate 开始 ===")
        Log.e("MainActivity", "SDK_INT=${Build.VERSION.SDK_INT}")
        Log.e("MainActivity", "canScheduleExactAlarms=${if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) (getSystemService(AlarmManager::class.java) as AlarmManager).canScheduleExactAlarms() else "低于S"}")
        Log.e("MainActivity", "areNotificationsEnabled=${NotificationManagerCompat.from(this).areNotificationsEnabled()}")
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "日历"

        // 1. Android 12+ 精确闹钟权限
        exactAlarmPermission()
        // 2. 通知总开关 + 渠道被关闭检测
        notificationPermission()

        binding.viewPager.adapter = ViewPagerAdapter(this)
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigation.selectedItemId = when (position) {
                    0 -> R.id.nav_month
                    1 -> R.id.nav_week
                    else -> R.id.nav_day
                }
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            binding.viewPager.currentItem = when (item.itemId) {
                R.id.nav_month -> 0
                R.id.nav_week  -> 1
                else           -> 2
            }
            true
        }

        binding.fabAddEvent.setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java)
                .putExtra("date", Calendar.getInstance().timeInMillis))
        }
    }

    /**
     * Android 12（API 31）+ 精确闹钟权限
     */
    private fun exactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = getSystemService(AlarmManager::class.java)
            if (!am.canScheduleExactAlarms()) {
                AlertDialog.Builder(this)
                    .setTitle("需要权限")
                    .setMessage("本应用需要“设置精确闹钟”权限才能提醒您事件到达，请立即开启")
                    .setCancelable(false)
                    .setPositiveButton("去开启") { _, _ ->
                        startIntent(
                            Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(android.net.Uri.parse("package:$packageName"))
                        )
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        }
    }

    /**
     * 通知总开关 + 后台弹窗 + 渠道被关闭检测
     */
    private fun notificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // 1. 通知总开关
            if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                AlertDialog.Builder(this)
                    .setTitle("需要通知权限")
                    .setMessage("请允许通知，否则无法弹出提醒")
                    .setPositiveButton("去开启") { _, _ ->
                        startIntent(
                            Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .setData(android.net.Uri.parse("package:$packageName"))
                        )
                    }
                    .setNegativeButton("取消", null)
                    .show()
                return
            }

            // 2. 渠道被关闭（HarmonyOS / 国产 ROM 后台弹窗）
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = getSystemService(NotificationManager::class.java)
                val channel = nm.getNotificationChannel(ReminderReceiver.CHANNEL_ID)
                if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                    AlertDialog.Builder(this)
                        .setTitle("提醒渠道被关闭")
                        .setMessage("请打开“日程提醒”渠道，否则无弹窗无声音")
                        .setPositiveButton("去开启") { _, _ ->
                            startIntent(
                                Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                                    .apply {
                                        putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
                                        putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, ReminderReceiver.CHANNEL_ID)
                                    }
                            )
                        }
                        .setNegativeButton("取消", null)
                        .show()
                }
            }
        }
    }

    private fun startIntent(intent: Intent) {
        startActivity(intent)
    }
}