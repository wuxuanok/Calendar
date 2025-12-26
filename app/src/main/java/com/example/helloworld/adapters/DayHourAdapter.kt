package com.example.helloworld.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.helloworld.R


class DayHourAdapter(private var hours: List<String>) : RecyclerView.Adapter<DayHourAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvHour: TextView = view.findViewById(R.id.tv_hour)
        val tvEvent: TextView = view.findViewById(R.id.tv_event)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_day_hour, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvHour.text = hours[position]
        holder.tvEvent.text = ""
    }

    override fun getItemCount(): Int = hours.size

    fun updateData(newHours: List<String>) {
        hours = newHours
        notifyDataSetChanged()
    }
}