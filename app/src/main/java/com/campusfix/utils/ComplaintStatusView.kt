package com.campusfix.utils

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.campusfix.R
import com.campusfix.models.Complaint

fun TextView.bindComplaintStatus(status: String) {
    text = status
    val (background, color) = when (status) {
        Complaint.STATUS_IN_PROGRESS -> R.drawable.bg_status_in_progress to R.color.statusInProgress
        Complaint.STATUS_RESOLVED -> R.drawable.bg_status_resolved to R.color.statusResolved
        else -> R.drawable.bg_status_pending to R.color.statusPending
    }
    setBackgroundResource(background)
    setTextColor(ContextCompat.getColor(context, color))
}
