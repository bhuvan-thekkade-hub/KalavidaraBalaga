package com.kalavidara.balaga

import com.google.firebase.firestore.ServerTimestamp
import java.util.*

data class Artist(
    val id: String = "",
    val userId: String = "",
    val groupName: String = "",
    val leadContact: String = "",
    val phoneNumber: String = "",
    val district: String = "",
    val taluk: String = "",
    val artForms: List<String> = emptyList(),
    val groupSize: Int = 0,
    val equipment: String = "",
    val experience: String = "",
    val performanceDuration: String = "",
    val approximateRate: Int = 0,
    val profilePhotoUrl: String = "",
    val coverPhotoUrl: String = "",
    val performancePhotos: List<String> = emptyList(),
    val videoLink: String = "",
    val description: String = "",
    val isVerified: Boolean = false,
    val isAvailable: Boolean = true,
    val rating: Float = 0f,
    val totalRatings: Int = 0,
    val totalBookings: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Booking(
    val id: String = "",
    val artistId: String = "",
    val managerId: String = "",
    val artistName: String = "",
    val managerName: String = "",
    val artistPhone: String = "",
    val managerPhone: String = "",
    val eventDate: String = "",
    val eventTime: String = "",
    val eventLocation: String = "",
    val eventType: String = "",
    val artFormRequested: String = "",
    val amount: Int = 0,
    val status: String = "pending", // pending, confirmed, completed, cancelled
    val cancelledBy: String = "",
    val cancellationReason: String = "",
    val ratingByArtist: Int = 0,
    val ratingByManager: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0
)

data class Review(
    val id: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val reviewedId: String = "",
    val rating: Int = 0,
    val reviewText: String = "",
    val helpfulCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class User(
    val id: String = "",
    val phoneNumber: String = "",
    val role: String = "", // ARTIST or EVENT_MANAGER
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
)

data class EventManager(
    val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val company: String = "",
    val city: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val profilePhotoUrl: String = "",
    val about: String = "",
    val totalBookings: Int = 0,
    val rating: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
