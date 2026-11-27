package com.campusfix.adapters

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.campusfix.R
import com.campusfix.databinding.ItemComplaintBinding
import com.campusfix.models.Complaint
import com.campusfix.utils.bindComplaintStatus
import java.util.Date

/**
 * RecyclerView adapter for displaying a list of campus complaints.
 */
class ComplaintAdapter(
    private val complaints: MutableList<Complaint> = mutableListOf(),
    private val showDescription: Boolean = false,
    private val onItemClick: ((Complaint) -> Unit)? = null
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    inner class ComplaintViewHolder(val binding: ItemComplaintBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(complaint: Complaint) {
            val context = itemView.context

            binding.tvComplaintId.text = complaint.complaintId
            binding.tvTitle.text = complaint.title
            binding.tvCategory.text = complaint.category
            binding.tvLocation.text = complaint.location
            binding.tvDescription.text = complaint.description
            binding.tvDescription.isVisible = showDescription

            // Format timestamp into date string
            val formattedDate = DateFormat.format("MMM dd, yyyy", Date(complaint.createdAt))
            binding.tvDate.text = context.getString(R.string.submitted_on, formattedDate)

            // Bind status badge styling
            binding.tvStatusBadge.bindComplaintStatus(complaint.status)

            itemView.setOnClickListener { onItemClick?.invoke(complaint) }
            binding.tvViewDetails.setOnClickListener { onItemClick?.invoke(complaint) }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ComplaintViewHolder(binding)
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
