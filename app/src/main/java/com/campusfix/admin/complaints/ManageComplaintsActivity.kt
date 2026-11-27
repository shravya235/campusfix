package com.campusfix.admin.complaints

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.R
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.admin.tracking.TrackComplaintActivity
import com.campusfix.databinding.ActivityManageComplaintsBinding
import com.campusfix.models.Complaint
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import com.campusfix.utils.update
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ManageComplaintsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageComplaintsBinding
    private lateinit var adapter: ComplaintAdapter
    private val repository = ComplaintRepository(admin = true)
    private var loadJob: Job? = null
    private var page = 1
    private var hasNext = false
    private var status: String? = null
    private var category: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession(Constants.ROLE_ADMIN)) return

        binding = ActivityManageComplaintsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()

        adapter = ComplaintAdapter(mutableListOf(), showDescription = true) { complaint ->
            startActivity(TrackComplaintActivity.createIntent(this, complaint.complaintId))
        }
        binding.items.layoutManager = LinearLayoutManager(this)
        binding.items.adapter = adapter
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.search.doAfterTextChanged { loadPage(1, debounce = true) }
        binding.statusFilter.setOnClickListener {
            showFilter(R.string.complaint_status_label, R.string.all_statuses, Complaint.STATUSES, status) {
                status = it
                binding.statusFilter.text = it ?: getString(R.string.all_statuses)
                loadPage(1)
            }
        }
        binding.categoryFilter.setOnClickListener { chooseCategory() }
        binding.pager.apply {
            previousPage.setOnClickListener { loadPage(page - 1) }
            nextPage.setOnClickListener { loadPage(page + 1) }
            refreshPage.setOnClickListener { loadPage(1) }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) loadPage(page)
    }

    private fun chooseCategory() {
        binding.categoryFilter.isEnabled = false
        lifecycleScope.launch {
            try {
                val categories = apiRequest { repository.categories() } ?: return@launch
                showFilter(R.string.complaint_category, R.string.all_categories, categories, category) {
                    category = it
                    binding.categoryFilter.text = it ?: getString(R.string.all_categories)
                    loadPage(1)
                }
            } finally {
                binding.categoryFilter.isEnabled = true
            }
        }
    }

    private fun showFilter(
        title: Int, all: Int, choices: List<String>, selected: String?, select: (String?) -> Unit
    ) {
        val options = listOf(getString(all)) + choices
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setSingleChoiceItems(options.toTypedArray(), (selected?.let(choices::indexOf) ?: -1) + 1) { dialog, index ->
                select(choices.getOrNull(index - 1))
                dialog.dismiss()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun loadPage(requestedPage: Int, debounce: Boolean = false) {
        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            binding.pager.update(page, hasNext, loading = true)
            binding.progress.isVisible = true
            binding.message.isVisible = false
            if (debounce) delay(250)
            val result = apiRequest(onError = { message ->
                binding.message.text = message
                binding.message.isVisible = true
            }) {
                repository.list(requestedPage, binding.search.text?.toString()?.trim(), status, category)
            }
            binding.progress.isVisible = false
            if (result != null) {
                page = result.page
                hasNext = result.hasNext
                adapter.updateList(result.items)
                binding.items.scrollToPosition(0)
                binding.message.setText(R.string.no_complaints_found)
                binding.message.isVisible = result.items.isEmpty()
            } else {
                adapter.updateList(emptyList())
                hasNext = false
            }
            binding.pager.update(page, hasNext, loading = false)
        }
    }
}
