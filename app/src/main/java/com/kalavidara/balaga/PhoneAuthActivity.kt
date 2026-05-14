package com.kalavidara.balaga

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.kalavidara.balaga.databinding.ActivityPhoneAuthBinding
import java.util.concurrent.TimeUnit

class PhoneAuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhoneAuthBinding
    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var userRole: String? = null
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhoneAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        userRole = intent.getStringExtra("USER_ROLE")

        setupOtpInputs()

        binding.btnSendOtp.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            if (phone.length == 10) {
                startPhoneNumberVerification("+91$phone")
            } else {
                binding.tilPhone.error = "Enter a valid 10-digit number"
            }
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = getOtpFromInputs()
            if (otp.length == 6) {
                verifyPhoneNumberWithCode(verificationId, otp)
            } else {
                Toast.makeText(this, "Enter 6-digit OTP", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvResendOtp.setOnClickListener {
            if (binding.tvResendOtp.text.toString() == "Resend OTP") {
                val phone = binding.etPhone.text.toString().trim()
                startPhoneNumberVerification("+91$phone")
            }
        }
    }

    private fun setupOtpInputs() {
        val otpInputs = arrayOf(binding.otp1, binding.otp2, binding.otp3, binding.otp4, binding.otp5, binding.otp6)
        for (i in otpInputs.indices) {
            otpInputs[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < otpInputs.size - 1) {
                        otpInputs[i + 1].requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {
                    if (s?.isEmpty() == true && i > 0) {
                        otpInputs[i - 1].requestFocus()
                    }
                }
            })
        }
    }

    private fun getOtpFromInputs(): String {
        return binding.otp1.text.toString() + binding.otp2.text.toString() +
               binding.otp3.text.toString() + binding.otp4.text.toString() +
               binding.otp5.text.toString() + binding.otp6.text.toString()
    }

    private fun startPhoneNumberVerification(phoneNumber: String) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
        binding.btnSendOtp.isEnabled = false
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            signInWithPhoneAuthCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            binding.btnSendOtp.isEnabled = true
            Toast.makeText(this@PhoneAuthActivity, "Verification Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }

        override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
            this@PhoneAuthActivity.verificationId = verificationId
            this@PhoneAuthActivity.resendToken = token
            
            binding.viewFlipper.displayedChild = 1
            binding.tvOtpSentTo.text = "Enter the 6-digit code sent to +91 ${binding.etPhone.text}"
            startResendTimer()
        }
    }

    private fun startResendTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvResendOtp.text = "Resend OTP in ${millisUntilFinished / 1000}s"
                binding.tvResendOtp.isEnabled = false
            }
            override fun onFinish() {
                binding.tvResendOtp.text = "Resend OTP"
                binding.tvResendOtp.isEnabled = true
            }
        }.start()
    }

    private fun verifyPhoneNumberWithCode(verificationId: String?, code: String) {
        if (verificationId != null) {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            signInWithPhoneAuthCredential(credential)
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    checkUserExistsInFirestore()
                } else {
                    Toast.makeText(this, "Verification Failed", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun checkUserExistsInFirestore() {
        // Logic to check if user exists and navigate to Setup or Dashboard
        val userId = auth.currentUser?.uid ?: return
        val intent = if (userRole == "ARTIST") {
            Intent(this, ArtistProfileSetupActivity::class.java)
        } else {
            Intent(this, EventManagerSetupActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
