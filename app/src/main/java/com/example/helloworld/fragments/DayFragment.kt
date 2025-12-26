package com.example.helloworld.fragments

import android.app.AlertDialog
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.helloworld.R
import com.example.helloworld.adapters.EventListAdapter
import com.example.helloworld.database.CalendarEvent
import com.example.helloworld.database.EventDatabase
import com.example.helloworld.databinding.FragmentDayBinding
import com.example.helloworld.receiver.ReminderReceiver
import com.example.helloworld.EditEventActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class DayFragment : Fragment(R.layout.fragment_day) {

    private var _binding: FragmentDayBinding? = null
    private val binding get() = _binding!!
    private val calendar = Calendar.getInstance()
    private val sdf = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.getDefault())
    private val dateSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentDayBinding.bind(view)

        val adapter = EventListAdapter(
            onClick = { event ->          // 短按 → 编辑页
                val intent = Intent(requireContext(), EditEventActivity::class.java)
                intent.putExtra("event_id", event.id)
                startActivity(intent)
            },
            onLongClick = { event ->      // 长按 → 删除
                deleteEvent(event)
            }
        )
        binding.rvDayEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDayEvents.adapter = adapter

        updateTitle()
        loadEvents(adapter)

        binding.btnPrevDay.setOnClickListener {
            calendar.add(Calendar.DAY_OF_MONTH, -1); updateTitle(); loadEvents(adapter)
        }
        binding.btnNextDay.setOnClickListener {
            calendar.add(Calendar.DAY_OF_MONTH, 1); updateTitle(); loadEvents(adapter)
        }
        binding.btnToday.setOnClickListener {
            calendar.timeInMillis = System.currentTimeMillis(); updateTitle(); loadEvents(adapter)
        }
    }

    private fun updateTitle() {
        binding.tvDayDate.text = sdf.format(calendar.time)
    }

    private fun loadEvents(adapter: EventListAdapter) {
        lifecycleScope.launch {
            val list = EventDatabase.get(requireContext())
                .eventDao()
                .getEventsByDate(dateSdf.format(calendar.time))
            adapter.submitList(list)
        }
    }

    private fun deleteEvent(event: CalendarEvent) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除事件")
            .setMessage("确定删除【${event.title}】？")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    // 1. 取消闹钟
                    val pi = ReminderReceiver.pendingIntent(
                        requireContext(),
                        event.id,
                        event.title,
                        ""
                    )
                    val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    am.cancel(pi)

                    // 2. 删库
                    withContext(Dispatchers.IO) {
                        EventDatabase.get(requireContext()).eventDao().delete(event)
                    }
                    // 3. 刷新
                    loadEvents(binding.rvDayEvents.adapter as EventListAdapter)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}