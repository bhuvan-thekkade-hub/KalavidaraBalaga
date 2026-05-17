package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kalavidara.balaga.databinding.ActivityLandingBinding

class LandingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLandingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        // Artist Buttons
        binding.btnArtistSignUp.setOnClickListener {
            navigateToAuth("ARTIST", isLogin = false)
        }
        binding.btnArtistLogin.setOnClickListener {
            navigateToAuth("ARTIST", isLogin = true)
        }

        // Manager Buttons
        binding.btnManagerSignUp.setOnClickListener {
            navigateToAuth("EVENT_MANAGER", isLogin = false)
        }
        binding.btnManagerLogin.setOnClickListener {
            navigateToAuth("EVENT_MANAGER", isLogin = true)
        }

        binding.tvLearnMore.setOnClickListener {
            // Optional: Open project website
        }
    }

    private fun navigateToAuth(role: String, isLogin: Boolean) {
        val intent = if (isLogin) {
            Intent(this, LoginActivity::class.java)
        } else {
            Intent(this, SignUpActivity::class.java)
        }
        intent.putExtra("USER_ROLE", role)
        startActivity(intent)
    }
}
