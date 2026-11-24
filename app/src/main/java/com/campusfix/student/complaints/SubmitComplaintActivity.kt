package com.campusfix.student.complaints

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.R
import com.campusfix.databinding.ActivitySubmitComplaintBinding
import com.campusfix.models.Complaint
import com.campusfix.student.history.ComplaintHistoryActivity
import com.campusfix.utils.Constants
import com.campusfix.utils.MockDataStore
import kotlin.random.Random

/**
 * Screen for students to submit a new complaint.
 */
class SubmitComplaintActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubmitComplaintBinding
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            displayImagePreview(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubmitComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDropdowns()
        setupImagePicker()
        setupListeners()
        handleIncomingCategoryExtra()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupDropdowns() {
        // Category adapter
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            Constants.CATEGORIES
        )
        binding.actvCategory.setAdapter(categoryAdapter)

        // Building / Location adapter
        val buildings = listOf(
            "Academic Block A",
            "Academic Block B",
            "Science & Technology Building",
            "Central Library",
            "Student Union Center",
            "Main Administration",
            "Sports Complex",
            "Hostel Complex"
        )
        val buildingAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            buildings
        )
        binding.actvBuilding.setAdapter(buildingAdapter)
    }

    private fun handleIncomingCategoryExtra() {
        val extraCategory = intent.getStringExtra("EXTRA_CATEGORY")
        if (!extraCategory.isNullOrBlank()) {
            binding.actvCategory.setText(extraCategory, false)
        }
    }

    private fun setupImagePicker() {
        binding.btnUploadImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnReplaceImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnRemoveImage.setOnClickListener {
            selectedImageUri = null
            binding.cvImagePreview.visibility = View.GONE
            binding.btnUploadImage.visibility = View.VISIBLE
        }
    }

    private fun displayImagePreview(uri: Uri) {
        binding.ivSelectedImage.setImageURI(uri)
        binding.cvImagePreview.visibility = View.VISIBLE
        binding.btnUploadImage.visibility = View.GONE
    }

    private fun setupListeners() {
        binding.btnSubmitComplaint.setOnClickListener {
            if (validateForm()) {
                showConfirmationDialog()
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val title = binding.etTitle.text?.toString()?.trim() ?: ""
        val category = binding.actvCategory.text?.toString()?.trim() ?: ""
        val building = binding.actvBuilding.text?.toString()?.trim() ?: ""
        val roomNumber = binding.etRoomNumber.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""

        if (title.isEmpty()) {
            binding.tilTitle.error = "Complaint Title is required"
            isValid = false
        } else {
            binding.tilTitle.error = null
        }

        if (category.isEmpty()) {
            binding.tilCategory.error = "Please select a category"
            isValid = false
        } else {
            binding.tilCategory.error = null
        }

        if (building.isEmpty()) {
            binding.tilBuilding.error = "Please select campus building/location"
            isValid = false
        } else {
            binding.tilBuilding.error = null
        }

        if (roomNumber.isEmpty()) {
            binding.tilRoomNumber.error = "Room Number or specific spot is required"
            isValid = false
        } else {
            binding.tilRoomNumber.error = null
        }

        if (description.isEmpty()) {
            binding.tilDescription.error = "Detailed Description is required"
            isValid = false
        } else {
            binding.tilDescription.error = null
        }

        return isValid
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_submission_title)
            .setMessage(R.string.confirm_submission_msg)
            .setPositiveButton(R.string.btn_confirm) { _, _ ->
                submitComplaint()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun submitComplaint() {
        val title = binding.etTitle.text?.toString()?.trim() ?: ""
        val category = binding.actvCategory.text?.toString()?.trim() ?: ""
        val building = binding.actvBuilding.text?.toString()?.trim() ?: ""
        val roomNumber = binding.etRoomNumber.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""

        val randomIdSuffix = Random.nextInt(1000, 9999)
        val newComplaintId = "CMP-$randomIdSuffix"

        val user = MockDataStore.currentUser

        val newComplaint = Complaint(
            complaintId = newComplaintId,
            studentId = user.uid,
            studentName = user.name,
            title = title,
            description = description,
            category = category,
            imageUrl = selectedImageUri?.toString() ?: "",
            status = Complaint.STATUS_PENDING,
            location = "$building — Room $roomNumber",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        MockDataStore.addComplaint(newComplaint)

        Toast.makeText(
            this,
            R.string.success_submitted,
            Toast.LENGTH_LONG
        ).show()

        val intent = Intent(this, ComplaintHistoryActivity::class.java)
        startActivity(intent)
        finish()
    }
}
