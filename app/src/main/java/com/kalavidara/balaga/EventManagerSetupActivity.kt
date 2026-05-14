package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kalavidara.balaga.databinding.ActivityManagerSetupBinding

class EventManagerSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManagerSetupBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManagerSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        // Enable the back arrow in the toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }

        // Pre-fill from Sign Up data
        binding.etFullName.setText(intent.getStringExtra("FULL_NAME"))
        binding.etPhone.setText(intent.getStringExtra("PHONE"))
        binding.etCity.setText(intent.getStringExtra("PLACE"))
        binding.etEmail.setText(auth.currentUser?.email)

        binding.btnFinish.setOnClickListener {
            saveManagerProfile()
        }
    }

    private fun saveManagerProfile() {
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val company = binding.etCompany.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val about = binding.etAbout.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || city.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = auth.currentUser?.uid ?: return
        val manager = EventManager(
            id = userId,
            userId = userId,
            fullName = name,
            company = company,
            city = city,
            email = email,
            phoneNumber = phone,
            about = about
        )

        val userUpdate = mapOf(
            "role" to "EVENT_MANAGER",
            "id" to userId,
            "fullName" to name,
            "phoneNumber" to phone,
            "place" to city
        )

        db.runBatch { batch ->
            batch.set(db.collection("managers").document(userId), manager)
            batch.update(db.collection("users").document(userId), userUpdate)
        }.addOnSuccessListener {
            val intent = Intent(this, EventManagerHomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }.addOnFailureListener { e ->
            // If update fails because document doesn't exist (e.g. login instead of signup), try set merge
            db.collection("users").document(userId).set(userUpdate, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener {
                    val intent = Intent(this, EventManagerHomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
