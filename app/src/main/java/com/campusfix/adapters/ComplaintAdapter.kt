package com.campusfix.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.campusfix.R
import com.campusfix.models.Complaint

/**
 * RecyclerView adapter for displaying a list of complaints.
 *
 * TODO: Create item_complaint.xml layout and bind all fields.
 */
class ComplaintAdapter(
    private val complaints: MutableList<Complaint> = mutableListOf(),
    private val onItemClick: ((Complaint) -> Unit)? = null
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    inner class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // TODO: Bind views from item_complaint.xml
        fun bind(complaint: Complaint) {
            // Placeholder — will be implemented when layout is ready
            itemView.setOnClickListener { onItemClick?.invoke(complaint) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        // TODO: Replace with R.layout.item_complaint once created
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position])
    }

    override fun getItemCount(): Int = complaints.size

    /** Replaces the current list and refreshes the adapter. */
    fun updateList(newList: List<Complaint>) {
        complaints.clear()
        complaints.addAll(newList)
        notifyDataSetChanged()
    }
}
