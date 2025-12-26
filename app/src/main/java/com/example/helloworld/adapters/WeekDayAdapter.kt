package com.example.helloworld.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.helloworld.R
import java.text.SimpleDateFormat
import java.util.*

class WeekDayAdapter(private var days: List<Date>) : RecyclerView.Adapter<WeekDayAdapter.VH>() {

    private val daySdf = SimpleDateFormat("dd", Locale.getDefault())
    private val dayOfWeekSdf = SimpleDateFormat("E", Locale.getDefault())

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayOfWeek: TextView = view.findViewById(R.id.tv_day_of_week)
        val tvDate: TextView      = view.findViewById(R.id.tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_week_day, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val date = days[position]
        holder.tvDayOfWeek.text = dayOfWeekSdf.format(date)
        holder.tvDate.text      = daySdf.format(date)
    }

    override fun getItemCount(): Int = days.size

    fun updateData(newDays: List<Date>) {
        days = newDays
        notifyDataSetChanged()
    }
}