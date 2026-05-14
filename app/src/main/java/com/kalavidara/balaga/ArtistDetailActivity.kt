package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.kalavidara.balaga.databinding.ActivityArtistDetailBinding

class ArtistDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArtistDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private var artistPhoneNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtistDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val artistId = intent.getStringExtra("ARTIST_ID") ?: return

        fetchArtistDetails(artistId)

        binding.btnContact.setOnClickListener {
            artistPhoneNumber?.let { phone ->
                val intent = Intent(this, ContactInfoActivity::class.java)
                intent.putExtra("PHONE_NUMBER", phone)
                startActivity(intent)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_home -> {
                val intent = Intent(this, LandingActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun fetchArtistDetails(artistId: String) {
        db.collection("artists").document(artistId).get()
            .addOnSuccessListener { document ->
                val artist = document.toObject(Artist::class.java)
                artist?.let {
                    binding.tvArtistName.text = it.groupName
                    binding.tvArtForms.text = it.artForms.joinToString(", ")
                    binding.tvLocation.text = "${it.taluk}, ${it.district}"
                    binding.tvDescription.text = it.description
                    binding.tvRate.text = "₹${it.approximateRate}"
                    artistPhoneNumber = it.phoneNumber
                    
                    supportActionBar?.title = it.groupName
                }
            }
    }
}
