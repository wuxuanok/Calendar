package com.example.helloworld.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.helloworld.R
import com.example.helloworld.adapters.CalendarAdapter
import com.example.helloworld.adapters.EventListAdapter   // 复用即可
import com.example.helloworld.database.EventDatabase
import com.example.helloworld.databinding.FragmentMonthBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MonthFragment : Fragment(R.layout.fragment_month) {

    private var _binding: FragmentMonthBinding? = null
    private val binding get() = _binding!!
    private val calendar = Calendar.getInstance()
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentMonthBinding.bind(view)

        // 1. 顶部年月
        binding.tvMonthYear.text =
            "${calendar.get(Calendar.YEAR)}年${calendar.get(Calendar.MONTH) + 1}月"

        // 2. 日历网格（保留点击弹窗）
        val gridAdapter = CalendarAdapter(
            requireContext(),
            calendar
        ) { date ->
            lifecycleScope.launch {
                val list = EventDatabase.get(requireContext())
                    .eventDao()
                    .getEventsByDate(sdf.format(date))
                val msg = if (list.isEmpty()) "无事件" else list.joinToString("\n") {
                    "${it.title}  ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.startTime))}"
                }
                AlertDialog.Builder(requireContext())
                    .setTitle(sdf.format(date))
                    .setMessage(msg)
                    .setPositiveButton("关闭", null)
                    .show()
            }
        }
        binding.calendarGrid.adapter = gridAdapter

        // 3. 下方“今天事件”列表（默认展开）
        val todayAdapter = EventListAdapter(
            onClick = { event -> /* 可跳编辑页，同 DayFragment */ },
            onLongClick = { event -> /* 可长按删除，同 DayFragment */ }
        )
        binding.rvTodayEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTodayEvents.adapter = todayAdapter

        loadTodayEvents(todayAdapter)

        // 4. 月份切换
        binding.btnPrevMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            gridAdapter.updateCalendar(calendar)
            binding.tvMonthYear.text =
                "${calendar.get(Calendar.YEAR)}年${calendar.get(Calendar.MONTH) + 1}月"
            loadTodayEvents(todayAdapter)
        }
        binding.btnNextMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            gridAdapter.updateCalendar(calendar)
            binding.tvMonthYear.text =
                "${calendar.get(Calendar.YEAR)}年${calendar.get(Calendar.MONTH) + 1}月"
            loadTodayEvents(todayAdapter)
        }
    }

    private fun loadTodayEvents(adapter: EventListAdapter) {
        lifecycleScope.launch {
            val todayStr = sdf.format(Calendar.getInstance().time)
            val list = EventDatabase.get(requireContext())
                .eventDao()
                .getEventsByDate(todayStr)
            adapter.submitList(list)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}