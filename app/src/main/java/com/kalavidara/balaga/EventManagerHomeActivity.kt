package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.kalavidara.balaga.databinding.ActivityEventManagerHomeBinding

class EventManagerHomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEventManagerHomeBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ArtistAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventManagerHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarManager)

        setupArtistsList()
        fetchArtists()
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

    private fun setupArtistsList() {
        adapter = ArtistAdapter { artist ->
            val intent = Intent(this, ArtistDetailActivity::class.java)
            intent.putExtra("ARTIST_ID", artist.id)
            startActivity(intent)
        }
        binding.rvArtists.layoutManager = LinearLayoutManager(this)
        binding.rvArtists.adapter = adapter
    }

    private fun fetchArtists() {
        db.collection("artists")
            .get()
            .addOnSuccessListener { result ->
                val artists = result.toObjects(Artist::class.java)
                adapter.submitList(artists)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching artists: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
