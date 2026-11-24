package com.campusfix.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.databinding.ActivityRegisterBinding
import com.campusfix.models.User
import com.campusfix.student.dashboard.StudentDashboardActivity
import com.campusfix.utils.Constants

/**
 * Student Registration screen.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        val password = binding.etPassword.text?.toString()?.trim() ?: ""
        val confirmPassword = binding.etConfirmPassword.text?.toString()?.trim() ?: ""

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
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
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
        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val studentId = binding.etStudentId.text?.toString()?.trim() ?: ""

        val newUser = User(
            uid = studentId,
            name = fullName,
            email = email,
            role = Constants.ROLE_STUDENT
        )
        com.campusfix.repositories.AuthRepository().register(newUser)

        Toast.makeText(
            this,
            "Account created successfully! Welcome, $fullName",
            Toast.LENGTH_SHORT
        ).show()

        val intent = Intent(this, StudentDashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
