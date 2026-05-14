package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.kalavidara.balaga.databinding.ActivityArtistSetupBinding

class ArtistProfileSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArtistSetupBinding
    private val viewModel: ArtistSetupViewModel by viewModels()
    private var currentStep = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtistSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            if (currentStep > 1) {
                currentStep--
                showStep(currentStep)
            } else {
                onBackPressed()
            }
        }

        // Initialize ViewModel with data from Sign Up
        val name = intent.getStringExtra("FULL_NAME")
        val phone = intent.getStringExtra("PHONE")
        val place = intent.getStringExtra("PLACE")
        viewModel.initFromSignUp(name, phone, place)

        showStep(1)

        binding.btnNext.setOnClickListener {
            if (currentStep < 3) {
                currentStep++
                showStep(currentStep)
            } else {
                saveProfileAndFinish()
            }
        }

        binding.btnBack.setOnClickListener {
            if (currentStep > 1) {
                currentStep--
                showStep(currentStep)
            }
        }
    }

    private fun showStep(step: Int) {
        binding.progressBar.progress = step
        binding.btnBack.visibility = if (step > 1) View.VISIBLE else View.GONE
        binding.btnNext.text = if (step == 3) "Finish" else "Next"

        val fragment: Fragment = when (step) {
            1 -> ArtistStep1Fragment()
            2 -> ArtistStep2Fragment()
            3 -> ArtistStep3Fragment()
            else -> ArtistStep1Fragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun saveProfileAndFinish() {
        binding.btnNext.isEnabled = false
        
        viewModel.saveArtistProfile(
            onSuccess = {
                Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ArtistDashboardActivity::class.java))
                finish()
            },
            onFailure = { e ->
                binding.btnNext.isEnabled = true
                Toast.makeText(this, "Error saving profile: ${e.message}", Toast.LENGTH_LONG).show()
            }
        )
    }
}
