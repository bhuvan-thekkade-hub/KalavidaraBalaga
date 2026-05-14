package com.kalavidara.balaga

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ArtistSetupViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val groupName = MutableLiveData<String>()
    val leadContact = MutableLiveData<String>()
    val phoneNumber = MutableLiveData<String>()
    val place = MutableLiveData<String>()
    val district = MutableLiveData<String>()
    val taluk = MutableLiveData<String>()
    val artForms = MutableLiveData<List<String>>(emptyList())
    
    val groupSize = MutableLiveData<Int>()
    val equipment = MutableLiveData<String>()
    val experience = MutableLiveData<String>()
    val duration = MutableLiveData<String>()
    val rate = MutableLiveData<Int>()
    
    val description = MutableLiveData<String>()
    val videoLink = MutableLiveData<String>()

    fun initFromSignUp(name: String?, phone: String?, placeStr: String?) {
        groupName.value = name ?: ""
        leadContact.value = name ?: ""
        phoneNumber.value = phone ?: ""
        place.value = placeStr ?: ""
    }

    fun saveArtistProfile(onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        // We skip image storage and pass an empty string for the photo URL
        saveToFirestore(userId, "", onSuccess, onFailure)
    }

    private fun saveToFirestore(userId: String, profileUrl: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val artist = Artist(
            id = userId,
            userId = userId,
            groupName = groupName.value ?: "",
            leadContact = leadContact.value ?: "",
            phoneNumber = phoneNumber.value ?: "",
            district = district.value ?: "",
            taluk = taluk.value ?: "",
            artForms = artForms.value ?: emptyList(),
            groupSize = groupSize.value ?: 0,
            equipment = equipment.value ?: "",
            experience = experience.value ?: "",
            performanceDuration = duration.value ?: "",
            approximateRate = rate.value ?: 0,
            profilePhotoUrl = profileUrl,
            description = description.value ?: "",
            videoLink = videoLink.value ?: "",
            createdAt = System.currentTimeMillis()
        )

        val userUpdate = mapOf(
            "role" to "ARTIST",
            "id" to userId,
            "fullName" to (groupName.value ?: ""),
            "phoneNumber" to (phoneNumber.value ?: ""),
            "place" to (place.value ?: "")
        )

        db.runBatch { batch ->
            batch.set(db.collection("artists").document(userId), artist)
            // Use merge to not overwrite the email/bio from sign up if they exist
            batch.update(db.collection("users").document(userId), userUpdate)
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener {
            // If update fails because document doesn't exist, try set
            db.collection("users").document(userId).set(userUpdate, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener(onFailure)
        }
    }
}
