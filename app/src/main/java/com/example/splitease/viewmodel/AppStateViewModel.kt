\
package com.example.splitease.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.splitease.data.models.Expense
import com.example.splitease.data.models.Group
import com.example.splitease.data.models.UserProfile
import com.example.splitease.data.repo.FirestoreRepository
import com.example.splitease.data.settlement.computeNetBalances
import com.example.splitease.data.settlement.minimizeTransactions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppStateViewModel(private val repo: FirestoreRepository): ViewModel() {

    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> = _user

    private val _groups = MutableStateFlow<List<Group>>(emptyList())
    val groups: StateFlow<List<Group>> = _groups

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses

    private val _selectedGroup = MutableStateFlow<Group?>(null)
    val selectedGroup: StateFlow<Group?> = _selectedGroup

    fun ensureSignedIn(displayName: String) {
        viewModelScope.launch {
            if (repo.currentUid() == null) {
                _user.value = repo.signInAnonymously(displayName)
            } else {
                _user.value = repo.loadUser()
            }
            refreshGroups()
        }
    }

    fun refreshGroups() {
        viewModelScope.launch {
            _groups.value = repo.listMyGroups()
        }
    }

    fun selectGroup(g: Group) {
        _selectedGroup.value = g
        viewModelScope.launch {
            _expenses.value = repo.listExpenses(g.id)
        }
    }

    fun createGroup(name: String, onDone: (Group) -> Unit) {
        viewModelScope.launch {
            val g = repo.createGroup(name)
            refreshGroups()
            onDone(g)
        }
    }

    fun joinGroup(code: String, onDone: (Group?) -> Unit) {
        viewModelScope.launch {
            val g = repo.joinGroup(code)
            refreshGroups()
            onDone(g)
        }
    }

    fun addExpense(title: String, amount: Double, payerId: String, participantIds: List<String>, onDone: () -> Unit) {
        val g = _selectedGroup.value ?: return
        viewModelScope.launch {
            repo.addExpense(g.id, title, amount, payerId, participantIds)
            _expenses.value = repo.listExpenses(g.id)
            onDone()
        }
    }

    fun currentBalances(): Map<String, Double> = computeNetBalances(_expenses.value)

    fun suggestedSettlements() = minimizeTransactions(currentBalances())
}
