package com.campusfix.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.databinding.ActivityRegisterBinding
import androidx.lifecycle.lifecycleScope
import com.campusfix.repositories.AuthRepository
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import kotlinx.coroutines.launch
import com.campusfix.student.dashboard.StudentDashboardActivity

/**
 * Student Registration screen.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            if (validateForm()) {
                performRegistration()
            }
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val studentId = binding.etStudentId.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Full Name is required"
            isValid = false
        } else {
            binding.tilFullName.error = null
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email address is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email address"
            isValid = false
        } else if (!email.endsWith("@nmamit.in", ignoreCase = true)) {
            binding.tilEmail.error = "Student email must end with @nmamit.in"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (studentId.isEmpty()) {
            binding.tilStudentId.error = "Student ID is required"
            isValid = false
        } else if (studentId.length != 10) {
            binding.tilStudentId.error = "Student ID must be exactly 10 characters"
            isValid = false
        } else if (!studentId.uppercase().startsWith("NNM")) {
            binding.tilStudentId.error = "Student ID must start with NNM (e.g. NNM23CB053)"
            isValid = false
        } else {
            binding.tilStudentId.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 8 || password.toByteArray().size > 72) {
            binding.tilPassword.error = "Use at least 8 characters and at most 72 bytes"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = "Confirm Password is required"
            isValid = false
        } else if (confirmPassword != password) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        } else {
            binding.tilConfirmPassword.error = null
        }

        if (!binding.cbTerms.isChecked) {
            Toast.makeText(
                this,
                "Please accept the Terms & Conditions to proceed",
                Toast.LENGTH_SHORT
            ).show()
            isValid = false
        }

        return isValid
    }

    private fun performRegistration() {
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val studentId = binding.etStudentId.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        binding.btnRegister.isEnabled = false
        lifecycleScope.launch {
            try {
                apiRequest(signedIn = false) {
                    AuthRepository().register(fullName, email, studentId, password)
                } ?: return@launch
                startActivity(Intent(this@RegisterActivity, StudentDashboardActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            } finally {
                binding.btnRegister.isEnabled = true
            }
        }
    }
}
