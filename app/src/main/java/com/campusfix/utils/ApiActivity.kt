package com.campusfix.utils

import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.campusfix.auth.LoginActivity
import com.campusfix.network.userMessage
import com.campusfix.repositories.AuthRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

fun AppCompatActivity.requireSession(role: String? = null): Boolean {
    val user = AuthRepository().getCurrentUser()
    if (user != null && (role == null || user.role == role)) return true
    returnToLogin()
    return false
}

fun AppCompatActivity.returnToLogin() {
    AuthRepository().signOut()
    startActivity(Intent(this, LoginActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    })
    finish()
}

suspend fun <T> AppCompatActivity.apiRequest(
    signedIn: Boolean = true,
    onError: (String) -> Unit = { Toast.makeText(this, it, Toast.LENGTH_LONG).show() },
    request: suspend () -> T
): T? {
    return try {
        request()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        onError(error.userMessage())
        if (signedIn && error is HttpException && error.code() == 401) returnToLogin()
        null
    }
}

fun View.applyScreenInsets() {
    val left = paddingLeft
    val top = paddingTop
    val right = paddingRight
    val bottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val padding = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        view.setPadding(left + padding.left, top + padding.top, right + padding.right, bottom + padding.bottom)
        WindowInsetsCompat.CONSUMED
    }
    ViewCompat.requestApplyInsets(this)
}
