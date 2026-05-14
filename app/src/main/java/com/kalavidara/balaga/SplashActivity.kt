package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kalavidara.balaga.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        startLogoAnimation()

        Handler(Looper.getMainLooper()).postDelayed({
            checkAuthStatus()
        }, 2000)
    }

    private fun startLogoAnimation() {
        val pulse = ScaleAnimation(
            1f, 1.1f, 1f, 1.1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000
            repeatCount = Animation.INFINITE
            repeatMode = Animation.REVERSE
        }
        binding.ivLogo.startAnimation(pulse)
    }

    private fun checkAuthStatus() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val role = document.getString("role")
                        navigateToDashboard(role)
                    } else {
                        navigateToLanding()
                    }
                }
                .addOnFailureListener {
                    navigateToLanding()
                }
        } else {
            navigateToLanding()
        }
    }

    private fun navigateToLanding() {
        startActivity(Intent(this, LandingActivity::class.java))
        finish()
    }

    private fun navigateToDashboard(role: String?) {
        val intent = when (role) {
            "ARTIST" -> Intent(this, ArtistDashboardActivity::class.java)
            "EVENT_MANAGER" -> Intent(this, EventManagerHomeActivity::class.java)
            else -> Intent(this, LandingActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
