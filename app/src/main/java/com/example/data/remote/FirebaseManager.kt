package com.example.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.data.model.UserProfile
import com.example.data.model.CollaborationRequest
import com.example.data.model.CreativeBrief
import com.example.data.model.CollabReview
import com.example.data.model.CollabMessage
import kotlinx.coroutines.tasks.await

object FirebaseManager {
    private const val TAG = "FirebaseManager"
    
    var isInitialized = false
        private set

    val auth: FirebaseAuth?
        get() = if (isInitialized) {
            try {
                FirebaseAuth.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    val firestore: FirebaseFirestore?
        get() = if (isInitialized) {
            try {
                FirebaseFirestore.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    fun initialize(context: Context) {
        try {
            val app = FirebaseApp.initializeApp(context)
            isInitialized = app != null
            Log.d(TAG, "Firebase initialized successfully: $isInitialized")
        } catch (e: Exception) {
            isInitialized = false
            Log.e(TAG, "Firebase initialization failed: ${e.message}. Falling back to Room developer mode.")
        }
    }

    suspend fun saveProfileToFirestore(profile: UserProfile): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("users").document(profile.id).set(profile).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save failed: ${e.message}")
            false
        }
    }

    suspend fun getProfileFromFirestore(userId: String): UserProfile? {
        val db = firestore ?: return null
        return try {
            val doc = db.collection("users").document(userId).get().await()
            if (doc.exists()) {
                UserProfile(
                    id = doc.getString("id") ?: userId,
                    name = doc.getString("name") ?: "",
                    email = doc.getString("email") ?: "",
                    avatarUrl = doc.getString("avatarUrl") ?: "",
                    role = doc.getString("role") ?: "BUSINESS",
                    industry = doc.getString("industry") ?: "",
                    location = doc.getString("location") ?: "",
                    bio = doc.getString("bio") ?: "",
                    budgetRange = doc.getString("budgetRange") ?: "",
                    pricing = doc.getString("pricing") ?: "",
                    videoStyles = doc.getString("videoStyles") ?: "",
                    portfolioUrls = doc.getString("portfolioUrls") ?: "",
                    equipment = doc.getString("equipment") ?: ""
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore fetch failed: ${e.message}")
            null
        }
    }

    suspend fun saveBriefToFirestore(brief: CreativeBrief): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("creative_briefs").document(brief.id).set(brief).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save brief failed: ${e.message}")
            false
        }
    }

    suspend fun getBriefsFromFirestore(): List<CreativeBrief> {
        val db = firestore ?: return emptyList()
        return try {
            val querySnapshot = db.collection("creative_briefs").get().await()
            querySnapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val businessId = doc.getString("businessId") ?: ""
                val businessName = doc.getString("businessName") ?: ""
                val title = doc.getString("title") ?: ""
                val description = doc.getString("description") ?: ""
                val videoStyle = doc.getString("videoStyle") ?: ""
                val targetPlatform = doc.getString("targetPlatform") ?: ""
                val budget = doc.getDouble("budget") ?: 0.0
                val locationPreference = doc.getString("locationPreference") ?: ""
                val status = doc.getString("status") ?: "OPEN"
                val generatedScript = doc.getString("generatedScript") ?: ""
                val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                CreativeBrief(
                    id = id,
                    businessId = businessId,
                    businessName = businessName,
                    title = title,
                    description = description,
                    videoStyle = videoStyle,
                    targetPlatform = targetPlatform,
                    budget = budget,
                    locationPreference = locationPreference,
                    status = status,
                    generatedScript = generatedScript,
                    timestamp = timestamp
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore fetch briefs failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun saveCollaborationRequestToFirestore(request: CollaborationRequest): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("collaboration_requests").document(request.id).set(request).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save request failed: ${e.message}")
            false
        }
    }

    suspend fun getCollaborationRequestsFromFirestore(role: String, userId: String): List<CollaborationRequest> {
        val db = firestore ?: return emptyList()
        return try {
            val field = if (role == "BUSINESS") "businessId" else "creatorId"
            val querySnapshot = db.collection("collaboration_requests")
                .whereEqualTo(field, userId)
                .get()
                .await()
            querySnapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val briefId = doc.getString("briefId") ?: ""
                val briefTitle = doc.getString("briefTitle") ?: ""
                val businessId = doc.getString("businessId") ?: ""
                val businessName = doc.getString("businessName") ?: ""
                val creatorId = doc.getString("creatorId") ?: ""
                val creatorName = doc.getString("creatorName") ?: ""
                val creatorEmail = doc.getString("creatorEmail") ?: ""
                val creatorAvatarUrl = doc.getString("creatorAvatarUrl") ?: ""
                val message = doc.getString("message") ?: ""
                val status = doc.getString("status") ?: "PENDING"
                val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                CollaborationRequest(
                    id = id,
                    briefId = briefId,
                    briefTitle = briefTitle,
                    businessId = businessId,
                    businessName = businessName,
                    creatorId = creatorId,
                    creatorName = creatorName,
                    creatorEmail = creatorEmail,
                    creatorAvatarUrl = creatorAvatarUrl,
                    message = message,
                    status = status,
                    timestamp = timestamp
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore fetch requests failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun updateCollaborationRequestStatusInFirestore(id: String, status: String): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("collaboration_requests").document(id).update("status", status).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore update request status failed: ${e.message}")
            false
        }
    }

    suspend fun saveReviewToFirestore(review: CollabReview): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("collab_reviews").document(review.id).set(review).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save review failed: ${e.message}")
            false
        }
    }

    suspend fun getReviewsForUserFromFirestore(userId: String): List<CollabReview> {
        val db = firestore ?: return emptyList()
        return try {
            val querySnapshot = db.collection("collab_reviews")
                .whereEqualTo("rateeId", userId)
                .get()
                .await()
            querySnapshot.documents.mapNotNull { doc ->
                CollabReview(
                    id = doc.getString("id") ?: doc.id,
                    collabId = doc.getString("collabId") ?: "",
                    raterId = doc.getString("raterId") ?: "",
                    raterName = doc.getString("raterName") ?: "",
                    rateeId = doc.getString("rateeId") ?: "",
                    rateeName = doc.getString("rateeName") ?: "",
                    rating = doc.getLong("rating")?.toInt() ?: 5,
                    feedback = doc.getString("feedback") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore fetch reviews failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun saveCollabMessageToFirestore(message: CollabMessage): Boolean {
        val db = firestore ?: return false
        return try {
            db.collection("collab_messages").document(message.id).set(message).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save message failed: ${e.message}")
            false
        }
    }

    suspend fun getCollabMessagesFromFirestore(collabId: String): List<CollabMessage> {
        val db = firestore ?: return emptyList()
        return try {
            val querySnapshot = db.collection("collab_messages")
                .whereEqualTo("collabId", collabId)
                .get()
                .await()
            querySnapshot.documents.mapNotNull { doc ->
                CollabMessage(
                    id = doc.getString("id") ?: doc.id,
                    collabId = doc.getString("collabId") ?: "",
                    senderId = doc.getString("senderId") ?: "",
                    senderName = doc.getString("senderName") ?: "",
                    text = doc.getString("text") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore fetch messages failed: ${e.message}")
            emptyList()
        }
    }

    fun observeCollabMessagesRealtime(
        collabId: String,
        onMessageReceived: (CollabMessage) -> Unit
    ): com.google.firebase.firestore.ListenerRegistration? {
        val db = firestore ?: return null
        return try {
            db.collection("collab_messages")
                .whereEqualTo("collabId", collabId)
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e)
                        return@addSnapshotListener
                    }
                    if (snapshots != null) {
                        for (doc in snapshots.documentChanges) {
                            if (doc.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                                val m = doc.document
                                val msg = CollabMessage(
                                    id = m.getString("id") ?: m.id,
                                    collabId = m.getString("collabId") ?: "",
                                    senderId = m.getString("senderId") ?: "",
                                    senderName = m.getString("senderName") ?: "",
                                    text = m.getString("text") ?: "",
                                    timestamp = m.getLong("timestamp") ?: System.currentTimeMillis()
                                )
                                onMessageReceived(msg)
                            }
                        }
                    }
                }
        } catch (ex: Exception) {
            Log.e(TAG, "Error in snapshot listener: ${ex.message}")
            null
        }
    }
}

