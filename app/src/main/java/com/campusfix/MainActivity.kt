package com.campusfix

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.auth.LoginActivity
import com.campusfix.auth.RegisterActivity
import com.campusfix.databinding.ActivityMainBinding
import com.campusfix.utils.Constants
import com.campusfix.utils.applyScreenInsets

/**
 * Landing screen of Campus Fix.
 *
 * Displays app branding, quick highlights, and provides entry points to Student Login,
 * Student Registration, and the Administrator Portal.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.mainRoot.applyScreenInsets()

        setupListeners()
    }

    private fun setupListeners() {
        // Student sign-in entry point
        binding.btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java).apply {
                putExtra(LoginActivity.EXTRA_ROLE, Constants.ROLE_STUDENT)
            }
            startActivity(intent)
        }

        // New student account registration
        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Dedicated Administrator portal entry point
        binding.cardAdminPortal.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java).apply {
                putExtra(LoginActivity.EXTRA_ROLE, Constants.ROLE_ADMIN)
            }
            startActivity(intent)
        }
    }
}
