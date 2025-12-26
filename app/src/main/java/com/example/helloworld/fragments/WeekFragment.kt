package com.example.helloworld.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.helloworld.R
import com.example.helloworld.adapters.WeekDayAdapter
import com.example.helloworld.adapters.WeekEventAdapter
import com.example.helloworld.database.CalendarEvent
import com.example.helloworld.database.EventDatabase
import com.example.helloworld.databinding.FragmentWeekBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WeekFragment : Fragment(R.layout.fragment_week) {

    private var _binding: FragmentWeekBinding? = null
    private val binding get() = _binding!!
    private val calendar = Calendar.getInstance()
    private val rangeSdf = SimpleDateFormat("MM月dd日", Locale.getDefault())
    private val dateSdf  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentWeekBinding.bind(view)

        // 1. 顶部周一-周日
        val dayAdapter = WeekDayAdapter(getWeekDays())
        binding.weekDayList.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.weekDayList.adapter = dayAdapter

        // 2. 本周事件
        val eventAdapter = WeekEventAdapter()
        binding.weekEventList.layoutManager = LinearLayoutManager(requireContext())
        binding.weekEventList.adapter = eventAdapter

        updateRange()
        loadEvents(eventAdapter)

        binding.btnPrevWeek.setOnClickListener {
            calendar.add(Calendar.WEEK_OF_YEAR, -1)
            dayAdapter.updateData(getWeekDays())
            updateRange()
            loadEvents(eventAdapter)
        }
        binding.btnNextWeek.setOnClickListener {
            calendar.add(Calendar.WEEK_OF_YEAR, 1)
            dayAdapter.updateData(getWeekDays())
            updateRange()
            loadEvents(eventAdapter)
        }
    }

    private fun getWeekDays(): List<Date> {
        val days = mutableListOf<Date>()
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        for (i in 0 until 7) {
            days.add(cal.time)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return days
    }

    private fun updateRange() {
        val start = calendar.clone() as Calendar
        start.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        val end = calendar.clone() as Calendar
        end.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
        binding.tvWeekRange.text = "${rangeSdf.format(start.time)} - ${rangeSdf.format(end.time)}"
    }

    private fun loadEvents(adapter: WeekEventAdapter) {
        val start = calendar.clone() as Calendar
        start.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)

        val end = calendar.clone() as Calendar
        end.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)

        lifecycleScope.launch {
            val db = EventDatabase.get(requireContext()).eventDao()
            // 简单做法：把本周 7 天事件全拉回来再分组
            val all = mutableListOf<CalendarEvent>()
            val cal = start.clone() as Calendar
            while (cal <= end) {
                val dayStr = dateSdf.format(cal.time)
                all += db.getEventsByDate(dayStr)
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            adapter.submitList(all)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}