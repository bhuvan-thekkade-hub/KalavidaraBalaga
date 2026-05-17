package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkAuthStatus()
        }, 2000)
    }

    private fun checkAuthStatus() {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // User is logged in, find their role from Firestore
            FirebaseFirestore.getInstance().collection("users")
                .document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val role = document.getString("role")
                        val intent = if (role == "ARTIST") {
                            Intent(this, ArtistDashboardActivity::class.java)
                        } else {
                            Intent(this, EventManagerHomeActivity::class.java)
                        }
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        // User exists in Auth but not in DB, send to Landing to pick role
                        startActivity(Intent(this, LandingActivity::class.java))
                        finish()
                    }
                }
                .addOnFailureListener {
                    startActivity(Intent(this, LandingActivity::class.java))
                    finish()
                }
        } else {
            // No user logged in
            startActivity(Intent(this, LandingActivity::class.java))
            finish()
        }
    }
}
