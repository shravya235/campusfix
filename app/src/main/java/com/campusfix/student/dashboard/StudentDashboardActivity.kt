package com.campusfix.student.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.R
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.auth.LoginActivity
import com.campusfix.databinding.ActivityStudentDashboardBinding
import com.campusfix.databinding.DialogProfileBinding
import com.campusfix.models.Complaint
import com.campusfix.student.complaints.SubmitComplaintActivity
import com.campusfix.student.history.ComplaintHistoryActivity
import com.campusfix.utils.MockDataStore

/**
 * Student dashboard — main home screen for students.
 */
class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDashboardBinding
    private lateinit var recentAdapter: ComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        refreshDashboardData()
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun setupRecyclerView() {
        recentAdapter = ComplaintAdapter(mutableListOf()) { complaint ->
            showComplaintDetailDialog(complaint)
        }
        binding.rvRecentComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvRecentComplaints.adapter = recentAdapter
    }

    private fun refreshDashboardData() {
        // Update greeting & counts
        binding.tvStudentName.text = MockDataStore.currentUser.name
        binding.tvTotalCount.text = MockDataStore.getTotalCount().toString()
        binding.tvPendingCount.text = MockDataStore.getPendingCount().toString()
        binding.tvResolvedCount.text = MockDataStore.getResolvedCount().toString()

        // Update recent complaints list (top 3)
        val recentList = MockDataStore.getRecentComplaints(3)
        recentAdapter.updateList(recentList)
    }

    private fun setupListeners() {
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
            Toast.makeText(
                this,
                "Notifications: All systems operational. 0 unread alerts.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Category Cards
        binding.cardCatElectrical.setOnClickListener {
            openSubmitWithCategory("Electrical")
        }

        binding.cardCatPlumbing.setOnClickListener {
            openSubmitWithCategory("Plumbing / Leakage")
        }

        binding.cardCatFurniture.setOnClickListener {
            openSubmitWithCategory("Classroom Furniture")
        }

        binding.cardCatProjector.setOnClickListener {
            openSubmitWithCategory("Projector & Equipment")
        }

        binding.cardCatWashroom.setOnClickListener {
            openSubmitWithCategory("Washroom")
        }

        binding.cardCatOther.setOnClickListener {
            openSubmitWithCategory("Other Maintenance")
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
        val user = MockDataStore.currentUser

        dialogBinding.tvProfileName.text = user.name
        dialogBinding.tvProfileEmail.text = user.email
        dialogBinding.tvProfileStudentId.text = "Student ID: ${user.uid}"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnLogoutProfile.setOnClickListener {
            dialog.dismiss()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        dialog.show()
    }

    private fun showComplaintDetailDialog(complaint: Complaint) {
        val dialogBuilder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_complaint_details, null)
        dialogBuilder.setView(view)
        val dialog = dialogBuilder.create()

        val tvDetailId = view.findViewById<android.widget.TextView>(R.id.tvDetailId)
        val tvDetailStatus = view.findViewById<android.widget.TextView>(R.id.tvDetailStatus)
        val tvDetailTitle = view.findViewById<android.widget.TextView>(R.id.tvDetailTitle)
        val tvDetailCategory = view.findViewById<android.widget.TextView>(R.id.tvDetailCategory)
        val tvDetailLocation = view.findViewById<android.widget.TextView>(R.id.tvDetailLocation)
        val tvDetailDate = view.findViewById<android.widget.TextView>(R.id.tvDetailDate)
        val tvDetailDescription = view.findViewById<android.widget.TextView>(R.id.tvDetailDescription)
        val btnClose = view.findViewById<android.widget.Button>(R.id.btnCloseDetail)

        tvDetailId?.text = complaint.complaintId
        tvDetailStatus?.text = complaint.status
        tvDetailTitle?.text = complaint.title
        tvDetailCategory?.text = complaint.category
        tvDetailLocation?.text = complaint.location
        tvDetailDescription?.text = complaint.description

        val formattedDate = android.text.format.DateFormat.format("MMM dd, yyyy", java.util.Date(complaint.createdAt))
        tvDetailDate?.text = "Submitted on $formattedDate"

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
