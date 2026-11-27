package com.campusfix.student.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.campusfix.admin.tracking.TrackComplaintActivity
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.repositories.NotificationRepository
import com.campusfix.repositories.UserRepository
import com.campusfix.student.notifications.NotificationsActivity
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import com.campusfix.utils.returnToLogin
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.R
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.databinding.ActivityStudentDashboardBinding
import com.campusfix.databinding.DialogProfileBinding
import com.campusfix.student.complaints.SubmitComplaintActivity
import com.campusfix.student.history.ComplaintHistoryActivity

/**
 * Student dashboard — main home screen for students.
 */
class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDashboardBinding
    private lateinit var recentAdapter: ComplaintAdapter
    private var refreshJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession(Constants.ROLE_STUDENT)) return
        binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()
        binding.tvTotalCount.setText(R.string.count_unavailable)
        binding.tvPendingCount.setText(R.string.count_unavailable)
        binding.tvResolvedCount.setText(R.string.count_unavailable)

        setupRecyclerView()
        setupListeners()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        if (!::binding.isInitialized) return
        refreshDashboardData()
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun setupRecyclerView() {
        recentAdapter = ComplaintAdapter(mutableListOf()) { complaint ->
            startActivity(TrackComplaintActivity.createIntent(this, complaint.complaintId))
        }
        binding.rvRecentComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvRecentComplaints.adapter = recentAdapter
    }

    private fun refreshDashboardData() {
        binding.tvStudentName.text = UserRepository().getCurrentUser()?.name
        refreshJob?.cancel()
        refreshJob = lifecycleScope.launch {
            launch loadComplaints@{
                binding.dashboardMessage.setText(R.string.loading_complaints)
                binding.dashboardMessage.isVisible = true
                binding.retryDashboard.isVisible = false
                val dashboard = apiRequest(onError = { message ->
                    binding.dashboardMessage.text = message
                    binding.retryDashboard.isVisible = true
                }) { ComplaintRepository().dashboard() } ?: return@loadComplaints
                binding.tvTotalCount.text = dashboard.total.toString()
                binding.tvPendingCount.text = dashboard.pending.toString()
                binding.tvResolvedCount.text = dashboard.resolved.toString()
                recentAdapter.updateList(dashboard.recent)
                binding.dashboardMessage.setText(R.string.no_complaints_found)
                binding.dashboardMessage.isVisible = dashboard.recent.isEmpty()
            }
            launch loadNotifications@{
                val notifications = apiRequest(onError = {}) { NotificationRepository().list(limit = 1) }
                    ?: return@loadNotifications
                binding.notificationDot.isVisible = notifications.unreadCount > 0
                binding.btnNotification.contentDescription = resources.getQuantityString(
                    R.plurals.notification_button, notifications.unreadCount, notifications.unreadCount
                )
            }
        }
    }

    private fun setupListeners() {
        binding.retryDashboard.setOnClickListener { refreshDashboardData() }
        // Report an issue card
        binding.cardReportIssue.setOnClickListener {
            startActivity(Intent(this, SubmitComplaintActivity::class.java))
        }

        // View All complaints link
        binding.tvViewAll.setOnClickListener {
            startActivity(Intent(this, ComplaintHistoryActivity::class.java))
        }

        // Action icons
        binding.btnProfile.setOnClickListener {
            showProfileDialog()
        }

        binding.btnNotification.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        // Category Cards
        binding.cardCatElectrical.setOnClickListener {
            openSubmitWithCategory("Electrical Problem")
        }

        binding.cardCatPlumbing.setOnClickListener {
            openSubmitWithCategory("Water Leakage")
        }

        binding.cardCatFurniture.setOnClickListener {
            openSubmitWithCategory("Broken Classroom Furniture")
        }

        binding.cardCatProjector.setOnClickListener {
            openSubmitWithCategory("Faulty Projector")
        }

        binding.cardCatWashroom.setOnClickListener {
            openSubmitWithCategory("Washroom Maintenance")
        }

        binding.cardCatOther.setOnClickListener {
            openSubmitWithCategory("Other")
        }
    }

    private fun openSubmitWithCategory(category: String) {
        val intent = Intent(this, SubmitComplaintActivity::class.java)
        intent.putExtra("EXTRA_CATEGORY", category)
        startActivity(intent)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_history -> {
                    startActivity(Intent(this, ComplaintHistoryActivity::class.java))
                    true
                }

                R.id.nav_profile -> {
                    showProfileDialog()
                    true
                }

                else -> false
            }
        }
    }

    private fun showProfileDialog() {
        val dialogBinding = DialogProfileBinding.inflate(layoutInflater)
        val user = UserRepository().getCurrentUser() ?: return

        dialogBinding.tvProfileName.text = user.name
        dialogBinding.tvProfileEmail.text = user.email
        dialogBinding.tvProfileStudentId.isVisible = user.studentNumber != null
        dialogBinding.tvProfileStudentId.text = getString(R.string.profile_student_id, user.studentNumber.orEmpty())

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnLogoutProfile.setOnClickListener {
            dialog.dismiss()
            returnToLogin()
        }

        dialog.show()
    }

}
