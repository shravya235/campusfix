package com.campusfix

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.campusfix.databinding.ActivityMainBinding

/**
 * Landing screen of Campus Fix.
 *
 * Displays the app branding and provides Login / Register entry points.
 * TODO: Navigate to LoginActivity / RegisterActivity on button click.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            // TODO: Navigate to LoginActivity
        }

        binding.btnRegister.setOnClickListener {
            // TODO: Navigate to RegisterActivity
        }
    }
}
