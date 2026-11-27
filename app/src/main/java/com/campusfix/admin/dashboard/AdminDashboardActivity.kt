package com.campusfix.admin.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.admin.complaints.ManageComplaintsActivity
import com.campusfix.admin.tracking.TrackComplaintActivity
import com.campusfix.databinding.ActivityAdminDashboardBinding
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import com.campusfix.utils.returnToLogin
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var adapter: ComplaintAdapter
    private val repository = ComplaintRepository(admin = true)
    private var loadJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession(Constants.ROLE_ADMIN)) return

        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()
        adapter = ComplaintAdapter(mutableListOf()) { complaint ->
            startActivity(TrackComplaintActivity.createIntent(this, complaint.complaintId))
        }
        binding.recent.layoutManager = LinearLayoutManager(this)
        binding.recent.adapter = adapter
        binding.manage.setOnClickListener {
            startActivity(Intent(this, ManageComplaintsActivity::class.java))
        }
        binding.refreshDashboard.setOnClickListener { loadDashboard() }
        binding.adminLogout.setOnClickListener { returnToLogin() }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) loadDashboard()
    }

    private fun loadDashboard() {
        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            binding.progress.isVisible = true
            binding.message.isVisible = false
            val dashboard = apiRequest(onError = { message ->
                binding.message.text = message
                binding.message.isVisible = true
            }) { repository.dashboard() }
            binding.progress.isVisible = false
            if (dashboard == null) return@launch

            binding.total.text = dashboard.total.toString()
            binding.pending.text = dashboard.pending.toString()
            binding.inProgress.text = dashboard.inProgress.toString()
            binding.resolved.text = dashboard.resolved.toString()
            adapter.updateList(dashboard.recent)
            binding.emptyRecent.isVisible = dashboard.recent.isEmpty()
        }
    }
}
