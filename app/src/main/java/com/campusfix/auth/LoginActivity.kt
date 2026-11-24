package com.campusfix.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.R
import com.campusfix.admin.dashboard.AdminDashboardActivity
import com.campusfix.databinding.ActivityLoginBinding
import com.campusfix.repositories.AuthRepository
import com.campusfix.student.dashboard.StudentDashboardActivity
import com.campusfix.utils.Constants

/**
 * Login screen for students and administrators.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            if (validateForm()) {
                performLogin()
            }
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            if (email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(
                    this,
                    "Password reset link sent to $email",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Please enter a valid email address first",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email address is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email address"
            isValid = false
        } else if (binding.rbStudent.isChecked && !email.endsWith("@nmamit.in", ignoreCase = true)) {
            binding.tilEmail.error = "Student email must end with @nmamit.in"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        return isValid
    }

    private fun performLogin() {
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val isStudent = binding.rbStudent.isChecked
        val role = if (isStudent) Constants.ROLE_STUDENT else Constants.ROLE_ADMIN

        AuthRepository().login(email, role)

        if (isStudent) {
            Toast.makeText(this, "Student Login Successful!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, StudentDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Admin Login Successful!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
