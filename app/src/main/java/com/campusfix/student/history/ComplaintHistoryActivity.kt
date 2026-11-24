package com.campusfix.student.history

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import com.campusfix.R
import com.campusfix.adapters.ComplaintAdapter
import com.campusfix.databinding.ActivityComplaintHistoryBinding
import com.campusfix.models.Complaint
import com.campusfix.utils.MockDataStore

/**
 * Displays the history of complaints submitted by the student with search and filter capabilities.
 */
class ComplaintHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintHistoryBinding
    private lateinit var adapter: ComplaintAdapter
    private var selectedStatusFilter: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupSearchAndFilter()
    }

    override fun onResume() {
        super.onResume()
        filterComplaints()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = ComplaintAdapter(mutableListOf()) { complaint ->
            showComplaintDetailDialog(complaint)
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
    }

    private fun setupSearchAndFilter() {
        // Search text watcher
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterComplaints()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter chips listeners
        binding.chipAll.setOnClickListener {
            selectedStatusFilter = "All"
            filterComplaints()
        }

        binding.chipPending.setOnClickListener {
            selectedStatusFilter = Complaint.STATUS_PENDING
            filterComplaints()
        }

        binding.chipInProgress.setOnClickListener {
            selectedStatusFilter = Complaint.STATUS_IN_PROGRESS
            filterComplaints()
        }

        binding.chipResolved.setOnClickListener {
            selectedStatusFilter = Complaint.STATUS_RESOLVED
            filterComplaints()
        }
    }

    private fun filterComplaints() {
        val query = binding.etSearch.text?.toString()?.trim() ?: ""
        val filteredList = MockDataStore.searchAndFilterComplaints(query, selectedStatusFilter)

        adapter.updateList(filteredList)

        if (filteredList.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvComplaints.visibility = View.GONE
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            binding.rvComplaints.visibility = View.VISIBLE
        }
    }

    private fun showComplaintDetailDialog(complaint: Complaint) {
        val dialogBuilder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_complaint_details, null)
        dialogBuilder.setView(view)
        val dialog = dialogBuilder.create()

        val tvDetailId = view.findViewById<TextView>(R.id.tvDetailId)
        val tvDetailStatus = view.findViewById<TextView>(R.id.tvDetailStatus)
        val tvDetailTitle = view.findViewById<TextView>(R.id.tvDetailTitle)
        val tvDetailCategory = view.findViewById<TextView>(R.id.tvDetailCategory)
        val tvDetailLocation = view.findViewById<TextView>(R.id.tvDetailLocation)
        val tvDetailDate = view.findViewById<TextView>(R.id.tvDetailDate)
        val tvDetailDescription = view.findViewById<TextView>(R.id.tvDetailDescription)
        val cvDetailImage = view.findViewById<CardView>(R.id.cvDetailImage)
        val ivDetailImage = view.findViewById<ImageView>(R.id.ivDetailImage)
        val btnClose = view.findViewById<Button>(R.id.btnCloseDetail)

        tvDetailId?.text = complaint.complaintId
        tvDetailStatus?.text = complaint.status
        tvDetailTitle?.text = complaint.title
        tvDetailCategory?.text = complaint.category
        tvDetailLocation?.text = complaint.location
        tvDetailDescription?.text = complaint.description

        val formattedDate = android.text.format.DateFormat.format("MMM dd, yyyy", java.util.Date(complaint.createdAt))
        tvDetailDate?.text = getString(R.string.complaint_title) + ": " + formattedDate

        if (complaint.imageUrl.isNotBlank()) {
            try {
                ivDetailImage?.setImageURI(Uri.parse(complaint.imageUrl))
                cvDetailImage?.visibility = View.VISIBLE
            } catch (ignored: Exception) {
                cvDetailImage?.visibility = View.GONE
            }
        } else {
            cvDetailImage?.visibility = View.GONE
        }

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
