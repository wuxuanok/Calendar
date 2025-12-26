package com.example.helloworld.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.helloworld.R
import java.text.SimpleDateFormat
import java.util.*

class CalendarAdapter(
    private val context: Context,
    private var calendar: Calendar,
    private val onDateClick: ((Date) -> Unit)? = null   // 显式可选回调
) : BaseAdapter() {

    private val sdf = SimpleDateFormat("d", Locale.getDefault())
    private val today = Calendar.getInstance()
    private val dates: List<Date> = calculateDates()

    private fun calculateDates(): List<Date> {
        val tempCal = calendar.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dateList = mutableListOf<Date>()

        // 上月末尾
        val prevCal = tempCal.clone() as Calendar
        prevCal.add(Calendar.MONTH, -1)
        val daysInPrevMonth = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (i in firstDayOfWeek - 2 downTo 0) {
            prevCal.set(Calendar.DAY_OF_MONTH, daysInPrevMonth - i)
            dateList.add(prevCal.time)
        }
        // 当月
        for (i in 1..daysInMonth) {
            tempCal.set(Calendar.DAY_OF_MONTH, i)
            dateList.add(tempCal.time)
        }
        // 下月开头
        val nextCal = tempCal.clone() as Calendar
        nextCal.add(Calendar.MONTH, 1)
        nextCal.set(Calendar.DAY_OF_MONTH, 1)
        val remaining = 42 - dateList.size
        for (i in 0 until remaining) {
            nextCal.set(Calendar.DAY_OF_MONTH, i + 1)
            dateList.add(nextCal.time)
        }
        return dateList
    }

    override fun getCount(): Int = dates.size
    override fun getItem(position: Int): Date = dates[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_calendar_day, parent, false)
        val tv = view.findViewById<TextView>(R.id.tv_day)
        val date = dates[position]
        tv.text = sdf.format(date)
        val cal = Calendar.getInstance().apply { time = date }
        if (cal.get(Calendar.MONTH) != calendar.get(Calendar.MONTH)) {
            tv.setTextColor(Color.LTGRAY)
        } else {
            tv.setTextColor(Color.BLACK)
            if (isToday(cal)) {
                tv.setBackgroundResource(R.drawable.today_bg)
                tv.setTextColor(Color.WHITE)
            } else {
                tv.background = null
            }
        }
        // 点击回调
        view.setOnClickListener { onDateClick?.invoke(date) }
        return view
    }

    private fun isToday(cal: Calendar): Boolean =
        cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                cal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH)

    fun updateCalendar(newCal: Calendar) {
        calendar = newCal
        notifyDataSetChanged()
    }
}