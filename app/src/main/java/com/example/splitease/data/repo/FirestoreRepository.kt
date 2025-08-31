\
package com.example.splitease.data.repo

import com.example.splitease.data.models.Expense
import com.example.splitease.data.models.Group
import com.example.splitease.data.models.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class FirestoreRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun signInAnonymously(displayName: String): UserProfile {
        if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
        val uid = auth.currentUser!!.uid
        val user = UserProfile(uid, displayName)
        db.collection("users").document(uid).set(user).await()
        return user
    }

    suspend fun loadUser(): UserProfile? {
        val uid = currentUid() ?: return null
        val snap = db.collection("users").document(uid).get().await()
        return snap.toObject(UserProfile::class.java)
    }

    suspend fun createGroup(name: String): Group {
        val code = genCode()
        val uid = currentUid() ?: error("Not signed in")
        val ref = db.collection("groups").document()
        val group = Group(
            id = ref.id,
            name = name,
            code = code,
            memberIds = listOf(uid)
        )
        ref.set(group).await()
        return group
    }

    suspend fun joinGroup(code: String): Group? {
        val uid = currentUid() ?: error("Not signed in")
        val q = db.collection("groups").whereEqualTo("code", code).limit(1).get().await()
        val doc = q.documents.firstOrNull() ?: return null
        doc.reference.update("memberIds", FieldValue.arrayUnion(uid)).await()
        return doc.toObject(Group::class.java)?.copy(id = doc.id)
    }

    suspend fun listMyGroups(): List<Group> {
        val uid = currentUid() ?: return emptyList()
        val q = db.collection("groups").whereArrayContains("memberIds", uid).get().await()
        return q.documents.mapNotNull { it.toObject(Group::class.java)?.copy(id = it.id) }
    }

    suspend fun addExpense(groupId: String, title: String, amount: Double, payerId: String, participantIds: List<String>) {
        val ref = db.collection("groups").document(groupId).collection("expenses").document()
        val expense = Expense(
            id = ref.id,
            groupId = groupId,
            title = title,
            amount = amount,
            payerId = payerId,
            participantIds = participantIds,
            createdAt = System.currentTimeMillis()
        )
        ref.set(expense).await()
    }

    suspend fun listExpenses(groupId: String): List<Expense> {
        val q = db.collection("groups").document(groupId)
            .collection("expenses")
            .orderBy("createdAt")
            .get().await()
        return q.documents.mapNotNull { it.toObject(Expense::class.java)?.copy(id = it.id) }
    }

    private fun genCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
}
