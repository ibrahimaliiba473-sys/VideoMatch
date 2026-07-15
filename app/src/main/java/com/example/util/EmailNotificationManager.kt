package com.example.util

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.data.model.CollaborationRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object EmailNotificationManager {
    private const val TAG = "EmailNotification"

    /**
     * Triggers a simulated email notification to the business when a creator sends a proposal.
     */
    fun triggerRequestEmail(context: Context, request: CollaborationRequest, recipientEmail: String) {
        val subject = "New Collaboration Proposal: ${request.briefTitle}"
        val body = """
            Dear Business Partner,
            
            You have received a new collaboration proposal from ${request.creatorName}!
            
            Campaign / Brief Title: ${request.briefTitle}
            Pitch Message: ${request.message}
            Creator Contact Email: ${request.creatorEmail}
            
            Please open the VideoMatch app to view the application in your dashboard, review the creator's profile, and accept or decline.
            
            Best regards,
            VideoMatch Team
        """.trimIndent()
        
        sendEmail(context, recipientEmail, subject, body)
    }

    /**
     * Triggers a simulated email notification to the creator when a business responds.
     */
    fun triggerStatusUpdateEmail(context: Context, request: CollaborationRequest, newStatus: String, recipientEmail: String) {
        val subject = "Collaboration Status Update: ${request.briefTitle}"
        val body = """
            Dear ${request.creatorName},
            
            We have an update regarding your collaboration proposal for "${request.briefTitle}".
            
            The business (${request.businessName}) has updated the status of your proposal.
            
            Current Status: $newStatus
            
            Please open the VideoMatch app to view this update, discuss details in real-time, or begin co-scripting.
            
            Best regards,
            VideoMatch Team
        """.trimIndent()
        
        sendEmail(context, recipientEmail, subject, body)
    }

    /**
     * Triggers a simulated email notification when a project contract or status is updated.
     */
    fun triggerProjectStatusEmail(context: Context, collab: com.example.data.model.Collaboration, newStatus: String, recipientEmail: String) {
        val subject = "Project Contract Status Update: ${collab.briefTitle}"
        val body = """
            Hello,
            
            The project contract status for "${collab.briefTitle}" has been updated to: $newStatus.
            
            Matched Business: ${collab.businessName}
            Matched Creator: ${collab.creatorName}
            
            Please log in to the VideoMatch app to view the updated project contract and discuss further details.
            
            Best regards,
            VideoMatch Team
        """.trimIndent()
        
        sendEmail(context, recipientEmail, subject, body)
    }

    private fun sendEmail(context: Context, to: String, subject: String, body: String) {
        Log.d(TAG, "SMTP SIMULATOR - Sending Email Notification:\nTo: $to\nSubject: $subject\nBody:\n$body")
        
        // Let's show a user-friendly Toast indicating a successful email send to make the notification visible in UI.
        CoroutineScope(Dispatchers.Main).launch {
            Toast.makeText(
                context,
                "📧 Email Notification dispatched to:\n$to",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
