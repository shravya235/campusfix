package com.campusfix.student.history

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.R
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.admin.tracking.TrackComplaintActivity
import com.campusfix.databinding.ActivityComplaintHistoryBinding
import com.campusfix.models.Complaint
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import com.campusfix.utils.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Displays the history of complaints submitted by the signed-in student. */
class ComplaintHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityComplaintHistoryBinding
    private lateinit var adapter: ComplaintAdapter
    private val repository = ComplaintRepository()
    private var loadJob: Job? = null
    private var page = 1
    private var hasNext = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession(Constants.ROLE_STUDENT)) return
        binding = ActivityComplaintHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = ComplaintAdapter(mutableListOf()) { complaint ->
            startActivity(TrackComplaintActivity.createIntent(this, complaint.complaintId))
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
        binding.etSearch.doAfterTextChanged { loadPage(1, debounce = true) }
        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, _ -> loadPage(1) }
        binding.pager.apply {
            refreshPage.setOnClickListener { loadPage(1) }
            previousPage.setOnClickListener { loadPage(page - 1) }
            nextPage.setOnClickListener { loadPage(page + 1) }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) loadPage(page)
    }

    private fun loadPage(requestedPage: Int, debounce: Boolean = false) {
        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            binding.pager.update(page, hasNext, loading = true)
            binding.networkProgress.isVisible = true
            binding.networkError.isVisible = false
            binding.layoutEmptyState.isVisible = false
            binding.rvComplaints.isVisible = false
            if (debounce) delay(250)

            val status = when (binding.chipGroupStatus.checkedChipId) {
                R.id.chipPending -> Complaint.STATUS_PENDING
                R.id.chipInProgress -> Complaint.STATUS_IN_PROGRESS
                R.id.chipResolved -> Complaint.STATUS_RESOLVED
                else -> null
            }
            val result = apiRequest(onError = { message ->
                binding.networkError.text = message
                binding.networkError.isVisible = true
            }) {
                repository.list(requestedPage, binding.etSearch.text?.toString()?.trim(), status)
            }
            binding.networkProgress.isVisible = false
            if (result != null) {
                page = result.page
                hasNext = result.hasNext
                adapter.updateList(result.items)
                binding.rvComplaints.scrollToPosition(0)
                binding.layoutEmptyState.isVisible = result.items.isEmpty()
                binding.rvComplaints.isVisible = result.items.isNotEmpty()
            } else {
                hasNext = false
            }
            binding.pager.update(page, hasNext, loading = false)
        }
    }
}
