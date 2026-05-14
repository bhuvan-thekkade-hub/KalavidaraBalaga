package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kalavidara.balaga.databinding.ActivitySignupBinding

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        userRole = intent.getStringExtra("USER_ROLE")

        binding.ivBack.setOnClickListener { finish() }

        binding.btnSignUp.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val place = binding.etPlace.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val bio = binding.etBio.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (fullName.isEmpty() || place.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password should be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            signUp(email, password, fullName, place, phone, bio)
        }
    }

    private fun signUp(email: String, password: String, fullName: String, place: String, phone: String, bio: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSignUp.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveUserData(fullName, place, phone, bio)
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSignUp.isEnabled = true
                    Toast.makeText(this, "Sign Up Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserData(fullName: String, place: String, phone: String, bio: String) {
        val userId = auth.currentUser?.uid ?: return
        
        val userData = hashMapOf(
            "id" to userId,
            "fullName" to fullName,
            "place" to place,
            "phoneNumber" to phone,
            "bio" to bio,
            "role" to userRole,
            "email" to auth.currentUser?.email,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .set(userData)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                val intent = if (userRole == "ARTIST") {
                    Intent(this, ArtistProfileSetupActivity::class.java)
                } else {
                    Intent(this, EventManagerSetupActivity::class.java)
                }
                intent.putExtra("USER_ROLE", userRole)
                intent.putExtra("FULL_NAME", fullName)
                intent.putExtra("PHONE", phone)
                intent.putExtra("PLACE", place)
                
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.btnSignUp.isEnabled = true
                Toast.makeText(this, "Failed to save user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
