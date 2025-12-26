package com.example.helloworld.adapters


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.helloworld.R
import java.text.SimpleDateFormat
import java.util.*

class WeekAdapter(
    private val context: Context,
    private var days: List<Date>
) : RecyclerView.Adapter<WeekAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayOfWeek: TextView = view.findViewById(R.id.tv_day_of_week)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_week_day, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val date = days[position]
        val cal = Calendar.getInstance().apply { time = date }

        val dayOfWeek = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "周日"
            Calendar.MONDAY -> "周一"
            Calendar.TUESDAY -> "周二"
            Calendar.WEDNESDAY -> "周三"
            Calendar.THURSDAY -> "周四"
            Calendar.FRIDAY -> "周五"
            Calendar.SATURDAY -> "周六"
            else -> ""
        }

        val sdf = SimpleDateFormat("dd", Locale.getDefault())

        holder.tvDayOfWeek.text = dayOfWeek
        holder.tvDate.text = sdf.format(date)

        // 如果是今天，高亮显示
        val today = Calendar.getInstance()
        if (isSameDay(cal, today)) {
            holder.tvDate.setBackgroundResource(R.drawable.today_bg)
            holder.tvDate.setTextColor(context.getColor(android.R.color.white))
        } else {
            holder.tvDate.background = null
            holder.tvDate.setTextColor(context.getColor(android.R.color.black))
        }
    }

    override fun getItemCount(): Int = days.size

    fun updateData(newDays: List<Date>) {
        days = newDays
        notifyDataSetChanged()
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }
}