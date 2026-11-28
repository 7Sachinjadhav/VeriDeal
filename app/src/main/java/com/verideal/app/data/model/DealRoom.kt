package com.verideal.app.data.model

enum class DealRoomStatus {
    ACTIVE,
    PENDING_APPROVAL,
    COMPLETED
}

data class DealMessage(
    val id: String,
    val dealRoomId: String,
    val senderOrgId: String,
    val senderName: String,
    val senderRole: String,
    val content: String,
    val timestamp: String,
    val isRevisionRequest: Boolean = false,
    val isSystemEvent: Boolean = false,
    val proposalVersionRef: String? = null
)

data class ActivityItem(
    val id: String,
    val author: String,
    val role: String,
    val message: String,
    val timestamp: String,
    val isRevisionNote: Boolean = false
)

data class DealRoomSummary(
    val id: String,
    val title: String,
    val buyerName: String,
    val providerName: String,
    val proposalVersion: String,
    val proposalValue: Double,
    val status: DealRoomStatus,
    val unreadCount: Int = 0,
    val lastActivityTime: String
)
