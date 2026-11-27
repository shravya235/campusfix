package com.campusfix.admin.tracking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.campusfix.R
import com.campusfix.databinding.ActivityTrackComplaintBinding
import com.campusfix.models.Complaint
import com.campusfix.models.StatusEvent
import com.campusfix.repositories.AuthRepository
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.bindComplaintStatus
import com.campusfix.utils.requireSession
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Date

/** Shows the same complaint details to the owner and to an administrator. */
class TrackComplaintActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTrackComplaintBinding
    private lateinit var repository: ComplaintRepository
    private lateinit var complaintId: String
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession()) return
        complaintId = intent.getStringExtra(EXTRA_ID) ?: run { finish(); return }
        isAdmin = AuthRepository().getCurrentUser()?.role == Constants.ROLE_ADMIN
        repository = ComplaintRepository(isAdmin)

        binding = ActivityTrackComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()
        binding.detail.root.isVisible = false
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.refreshDetail.setOnClickListener { load() }
        binding.detail.btnCloseDetail.setOnClickListener { finish() }
        load()
    }

    private fun load(nextStatus: String? = null) {
        binding.progress.isVisible = true
        binding.message.isVisible = false
        binding.refreshDetail.isEnabled = false
        binding.detail.btnAdvanceStatus.isEnabled = false
        lifecycleScope.launch {
            val complaint = apiRequest(onError = ::showError) {
                if (nextStatus == null) repository.detail(complaintId)
                else repository.updateStatus(complaintId, nextStatus)
            }
            if (complaint != null) {
                render(complaint)
                if (complaint.imageUrl.isNotBlank()) {
                    val photo = apiRequest(onError = {
                        binding.detail.photoError.isVisible = true
                    }) { repository.image(complaintId) }
                    if (photo != null) {
                        binding.detail.cvDetailImage.isVisible = true
                        Glide.with(this@TrackComplaintActivity).load(photo)
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .skipMemoryCache(true)
                            .error(R.drawable.ic_upload)
                            .into(binding.detail.ivDetailImage)
                    }
                }
                binding.detail.btnAdvanceStatus.isEnabled = true
            }
            binding.refreshDetail.isEnabled = true
            binding.progress.isVisible = false
        }
    }

    private fun showError(message: String) {
        binding.message.text = message
        binding.message.isVisible = true
    }

    private fun render(complaint: Complaint) = with(binding.detail) {
        root.isVisible = true
        tvDetailStatus.bindComplaintStatus(complaint.status)
        tvDetailId.text = complaint.complaintId
        tvDetailTitle.text = complaint.title
        tvDetailCategory.text = complaint.category
        tvDetailLocation.text = complaint.location
        tvDetailDate.text = getString(R.string.submitted_on, timestamp(complaint.createdAt))
        tvDetailDescription.text = complaint.description
        latestUpdate.text = getString(R.string.last_updated, timestamp(complaint.updatedAt))
        val history = complaint.statusHistory.orEmpty().ifEmpty {
            if (complaint.status == Complaint.STATUS_PENDING) {
                listOf(StatusEvent(complaint.status, complaint.createdAt))
            } else {
                emptyList()
            }
        }
        timeline.text = if (history.isEmpty()) getString(R.string.no_status_history) else {
            history.joinToString("\n") { event ->
                getString(R.string.status_event, event.status, timestamp(event.changedAt))
            }
        }

        photoError.isVisible = false
        cvDetailImage.isVisible = false
        val next = Complaint.STATUSES.indexOf(complaint.status).takeIf { it >= 0 }
            ?.let { Complaint.STATUSES.getOrNull(it + 1) }
        btnAdvanceStatus.isVisible = isAdmin && next != null
        if (isAdmin && next != null) {
            btnAdvanceStatus.text = getString(R.string.advance_status, next)
            btnAdvanceStatus.setOnClickListener {
                MaterialAlertDialogBuilder(this@TrackComplaintActivity)
                    .setTitle(R.string.confirm_status_title)
                    .setMessage(getString(R.string.confirm_status_message, next))
                    .setPositiveButton(R.string.btn_confirm) { _, _ -> load(next) }
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show()
            }
        }
    }

    private fun timestamp(epoch: Long): String {
        val date = Date(epoch)
        return "${DateFormat.getMediumDateFormat(this).format(date)}, ${DateFormat.getTimeFormat(this).format(date)}"
    }

    companion object {
        private const val EXTRA_ID = "complaint_id"

        fun createIntent(context: Context, id: String) =
            Intent(context, TrackComplaintActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
