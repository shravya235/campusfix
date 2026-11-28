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
import androidx.lifecycle.lifecycleScope
import com.campusfix.network.ComplaintRequest
import com.campusfix.repositories.ComplaintRepository
import com.campusfix.services.ImageService
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import kotlinx.coroutines.launch
import com.bumptech.glide.Glide
import com.campusfix.R
import com.campusfix.databinding.ActivitySubmitComplaintBinding
import com.campusfix.student.history.ComplaintHistoryActivity
import com.campusfix.utils.Constants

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
        if (!requireSession(Constants.ROLE_STUDENT)) return
        binding = ActivitySubmitComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()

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

        // Campus Block adapter
        val campusBlocks = listOf(
            "APJ block",
            "C V Raman block",
            "Atal block",
            "Ramanujan block",
            "SMV Block"
        )
        val buildingAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            campusBlocks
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
        Glide.with(this).load(uri).into(binding.ivSelectedImage)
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

        if (category !in Constants.CATEGORIES) {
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
        val floorNumber = binding.etFloorNumber.text?.toString()?.trim() ?: ""
        val roomNumber = binding.etRoomNumber.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""

        val location = buildString {
            append(building)
            if (floorNumber.isNotBlank()) append(", $floorNumber")
            if (roomNumber.isNotBlank()) append(" — Room $roomNumber")
        }

        val imageUri = selectedImageUri
        binding.btnSubmitComplaint.isEnabled = false
        lifecycleScope.launch {
            try {
                apiRequest {
                    val photo = imageUri?.let { ImageService.prepareUpload(this@SubmitComplaintActivity, it) }
                    ComplaintRepository().submit(
                        ComplaintRequest(title, description, category, location, photo)
                    )
                } ?: return@launch

                Toast.makeText(this@SubmitComplaintActivity, R.string.success_submitted, Toast.LENGTH_LONG).show()
                startActivity(Intent(this@SubmitComplaintActivity, ComplaintHistoryActivity::class.java))
                finish()
            } finally {
                binding.btnSubmitComplaint.isEnabled = true
            }
        }
    }
}
