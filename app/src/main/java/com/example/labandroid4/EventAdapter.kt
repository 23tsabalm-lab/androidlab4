package com.example.labandroid4

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class EventAdapter(
    private val onDeleteClick: (Event) -> Unit
) : ListAdapter<Event, EventAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvEventTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvEventDescription)
        private val tvDate: TextView = itemView.findViewById(R.id.tvEventDate)
        private val tvTime: TextView = itemView.findViewById(R.id.tvEventTime)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvEventCategory)
        private val viewCategoryStrip: View = itemView.findViewById(R.id.viewCategoryStrip)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(event: Event) {
            tvTitle.text = event.title
            tvDescription.text = event.description
            tvDate.text = event.date
            tvTime.text = event.time

            // Set category name and color
            val context = itemView.context
            val (categoryName, categoryColor) = when (event.category) {
                "Work" -> context.getString(R.string.category_work) to ContextCompat.getColor(context, R.color.category_work)
                "Personal" -> context.getString(R.string.category_personal) to ContextCompat.getColor(context, R.color.category_personal)
                "Health" -> context.getString(R.string.category_health) to ContextCompat.getColor(context, R.color.category_health)
                "Education" -> context.getString(R.string.category_education) to ContextCompat.getColor(context, R.color.category_education)
                else -> context.getString(R.string.category_other) to ContextCompat.getColor(context, R.color.category_other)
            }

            tvCategory.text = categoryName
            viewCategoryStrip.setBackgroundColor(categoryColor)

            btnDelete.setOnClickListener {
                onDeleteClick(event)
            }
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }
}
