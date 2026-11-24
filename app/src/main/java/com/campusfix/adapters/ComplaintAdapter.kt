package com.campusfix.adapters

import android.content.Context
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.campusfix.R
import com.campusfix.databinding.ItemComplaintBinding
import com.campusfix.models.Complaint
import java.util.Date

/**
 * RecyclerView adapter for displaying a list of campus complaints.
 */
class ComplaintAdapter(
    private val complaints: MutableList<Complaint> = mutableListOf(),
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

            // Format timestamp into date string
            val formattedDate = DateFormat.format("MMM dd, yyyy", Date(complaint.createdAt))
            binding.tvDate.text = context.getString(R.string.complaint_title) + ": " + formattedDate

            // Bind status badge styling
            bindStatusBadge(context, complaint.status)

            itemView.setOnClickListener { onItemClick?.invoke(complaint) }
            binding.tvViewDetails.setOnClickListener { onItemClick?.invoke(complaint) }
        }

        private fun bindStatusBadge(context: Context, status: String) {
            binding.tvStatusBadge.text = status
            when (status) {
                Complaint.STATUS_PENDING -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_pending)
                    binding.tvStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.statusPending)
                    )
                }

                Complaint.STATUS_IN_PROGRESS -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_in_progress)
                    binding.tvStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.statusInProgress)
                    )
                }

                Complaint.STATUS_RESOLVED -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_resolved)
                    binding.tvStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.statusResolved)
                    )
                }

                else -> {
                    binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_pending)
                    binding.tvStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.statusPending)
                    )
                }
            }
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
