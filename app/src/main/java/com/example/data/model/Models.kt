package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String,
    val role: String, // "BUSINESS", "CREATOR"
    val industry: String = "",
    val location: String = "",
    val bio: String = "",
    val budgetRange: String = "",
    val pricing: String = "",
    val videoStyles: String = "", // Comma-separated
    val portfolioUrls: String = "", // Comma-separated
    val equipment: String = "" // Camera, audio, lighting equipment
)

@Entity(tableName = "creative_briefs")
data class CreativeBrief(
    @PrimaryKey val id: String,
    val businessId: String,
    val businessName: String,
    val title: String,
    val description: String,
    val videoStyle: String,
    val targetPlatform: String, // "TikTok", "Instagram Reels", "YouTube Shorts"
    val budget: Double,
    val locationPreference: String = "",
    val status: String = "OPEN", // "OPEN", "MATCHED", "COMPLETED"
    val generatedScript: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_recommendations")
data class MatchRecommendation(
    @PrimaryKey val id: String, // "briefId_creatorId"
    val briefId: String,
    val creatorId: String,
    val creatorName: String,
    val creatorEmail: String,
    val matchScore: Int,
    val reasoning: String
)

@Entity(tableName = "collaborations")
data class Collaboration(
    @PrimaryKey val id: String,
    val briefId: String,
    val businessId: String,
    val creatorId: String,
    val briefTitle: String,
    val businessName: String,
    val creatorName: String,
    val currentScript: String = "",
    val contractStatus: String = "PROPOSED", // "PROPOSED", "SIGNED", "DELIVERED", "PAID"
    val paymentAmount: Double = 0.0,
    val contractText: String = "",
    val businessSignature: String = "",
    val creatorSignature: String = "",
    val escrowTxId: String = "",
    val releaseTxId: String = "",
    val paymentGatewayDetails: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromBot: Boolean = false,
    val modelType: String = "" // "lite", "thinking", "grounded"
)

@Entity(tableName = "collab_messages")
data class CollabMessage(
    @PrimaryKey val id: String,
    val collabId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "collaboration_requests")
data class CollaborationRequest(
    @PrimaryKey val id: String,
    val briefId: String,
    val briefTitle: String,
    val businessId: String,
    val businessName: String,
    val creatorId: String,
    val creatorName: String,
    val creatorEmail: String,
    val creatorAvatarUrl: String,
    val message: String,
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED"
    val timestamp: Long = System.currentTimeMillis()
)

data class CollabNotification(
    val id: String,
    val requestId: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "meeting_slots")
data class MeetingSlot(
    @PrimaryKey val id: String,
    val collabId: String,
    val title: String,
    val dateStr: String, // e.g. "Jul 16, 2026"
    val timeStr: String, // e.g. "10:00 AM"
    val durationMinutes: Int = 30,
    val status: String = "AVAILABLE", // "AVAILABLE", "BOOKED"
    val hostId: String,
    val hostName: String,
    val attendeeId: String = "",
    val attendeeName: String = "",
    val notes: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "brief_templates")
data class BriefTemplate(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val videoStyle: String,
    val targetPlatform: String,
    val budget: Double,
    val locationPreference: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "collab_reviews")
data class CollabReview(
    @PrimaryKey val id: String,
    val collabId: String,
    val raterId: String,
    val raterName: String,
    val rateeId: String,
    val rateeName: String,
    val rating: Int, // 1 to 5 stars
    val feedback: String,
    val timestamp: Long = System.currentTimeMillis()
)



