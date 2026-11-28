package com.campusfix.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.campusfix.admin.dashboard.AdminDashboardActivity
import com.campusfix.databinding.ActivityLoginBinding
import com.campusfix.repositories.AuthRepository
import com.campusfix.student.dashboard.StudentDashboardActivity
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import kotlinx.coroutines.launch

/**
 * Login screen for students and administrators.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val preferences by lazy { getPreferences(MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()

        // Handle role pre-selection when opened from Landing page
        val initialRole = intent.getStringExtra(EXTRA_ROLE)
        if (initialRole == Constants.ROLE_ADMIN) {
            binding.rbAdmin.isChecked = true
        } else if (initialRole == Constants.ROLE_STUDENT) {
            binding.rbStudent.isChecked = true
        }

        preferences.getString(REMEMBERED_EMAIL, null)?.let { email ->
            binding.etEmail.setText(email)
            binding.cbRememberMe.isChecked = true
            if (isAdminEmail(email)) {
                binding.rbAdmin.isChecked = true
            }
        }

        setupListeners()
    }

    private fun setupListeners() {
        // Auto-select Admin role when typing admin email (such as admincampusfix@gmail.com)
        binding.etEmail.doAfterTextChanged { text ->
            val email = text?.toString()?.trim().orEmpty()
            if (isAdminEmail(email) && !binding.rbAdmin.isChecked) {
                binding.rbAdmin.isChecked = true
                binding.tilEmail.error = null
            }
        }

        binding.btnLogin.setOnClickListener {
            if (validateForm()) {
                performLogin()
            }
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun isAdminEmail(email: String): Boolean {
        return email.equals("admincampusfix@gmail.com", ignoreCase = true) ||
            (email.startsWith("admin", ignoreCase = true) && email.contains("@") && !email.endsWith("@nmamit.in", ignoreCase = true))
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString().orEmpty()

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email address is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email address"
            isValid = false
        } else if (isAdminEmail(email)) {
            // Recognized admin account: ensure Admin radio is selected and clear student domain error
            binding.rbAdmin.isChecked = true
            binding.tilEmail.error = null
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
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (isAdminEmail(email)) {
            binding.rbAdmin.isChecked = true
        }

        val expectedRole = if (binding.rbStudent.isChecked) Constants.ROLE_STUDENT else Constants.ROLE_ADMIN
        val rememberEmail = binding.cbRememberMe.isChecked
        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val user = apiRequest(signedIn = false) {
                    AuthRepository().login(email, password, expectedRole)
                } ?: return@launch
                preferences.edit().putString(REMEMBERED_EMAIL, email.takeIf { rememberEmail }).apply()
                val destination = if (user.role == Constants.ROLE_ADMIN) {
                    AdminDashboardActivity::class.java
                } else {
                    StudentDashboardActivity::class.java
                }
                startActivity(Intent(this@LoginActivity, destination).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            } finally {
                binding.btnLogin.isEnabled = true
            }
        }
    }

    companion object {
        const val EXTRA_ROLE = "extra_role"
        private const val REMEMBERED_EMAIL = "remembered_email"
    }
}
