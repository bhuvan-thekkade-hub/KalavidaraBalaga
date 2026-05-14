package com.kalavidara.balaga

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ArtistViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val _artist = MutableLiveData<Artist?>()
    val artist: LiveData<Artist?> = _artist

    private val _bookings = MutableLiveData<List<Booking>>()
    val bookings: LiveData<List<Booking>> = _bookings

    init {
        fetchArtistProfile()
        fetchBookings()
    }

    private fun fetchArtistProfile() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("artists").document(userId).addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists()) {
                _artist.value = snapshot.toObject(Artist::class.java)
            }
        }
    }

    private fun fetchBookings() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("bookings")
            .whereEqualTo("artistId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _bookings.value = snapshot.toObjects(Booking::class.java)
                }
            }
    }

    fun updateAvailability(available: Boolean) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("artists").document(userId).update("isAvailable", available)
    }
}
