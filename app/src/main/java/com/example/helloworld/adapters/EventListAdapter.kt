package com.example.helloworld.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.helloworld.R
import com.example.helloworld.database.CalendarEvent
import java.text.SimpleDateFormat
import java.util.*

class EventListAdapter(
    private val onClick: (CalendarEvent) -> Unit,        // 短按编辑
    private val onLongClick: (CalendarEvent) -> Unit     // 长按删除
) : RecyclerView.Adapter<EventListAdapter.VH>() {

    private val data = mutableListOf<CalendarEvent>()
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_title)
        val time: TextView = view.findViewById(R.id.tv_time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.title.text = item.title
        holder.time.text =
            "${timeFormat.format(Date(item.startTime))}-${timeFormat.format(Date(item.endTime))}"

        holder.itemView.setOnClickListener { onClick(item) }
        holder.itemView.setOnLongClickListener { onLongClick(item); true }
    }

    override fun getItemCount(): Int = data.size

    fun submitList(new: List<CalendarEvent>) {
        data.clear(); data.addAll(new); notifyDataSetChanged()
    }
}