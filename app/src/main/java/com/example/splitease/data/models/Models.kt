\
package com.example.splitease.data.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class UserProfile(
    @DocumentId val uid: String = "",
    val displayName: String = ""
)

data class Group(
    @DocumentId val id: String = "",
    val name: String = "",
    val code: String = "",
    val memberIds: List<String> = emptyList()
)

data class Expense(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val payerId: String = "",
    val participantIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class SettlementTx(
    val fromUserId: String,
    val toUserId: String,
    val amount: Double
)
