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

        binding.btnArtistSignUp.setOnClickListener {
            navigateToAuthChoice("ARTIST")
        }

        binding.btnManagerSignUp.setOnClickListener {
            navigateToAuthChoice("EVENT_MANAGER")
        }

        binding.tvLearnMore.setOnClickListener {
            // Open website or info dialog
        }
    }

    private fun navigateToAuthChoice(role: String) {
        val intent = Intent(this, AuthChoiceActivity::class.java)
        intent.putExtra("USER_ROLE", role)
        startActivity(intent)
    }
}
