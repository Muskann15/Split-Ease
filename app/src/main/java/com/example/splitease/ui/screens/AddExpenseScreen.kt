\
package com.example.splitease.ui.screens.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitease.viewmodel.AppStateViewModel

@Composable
fun AddExpenseScreen(vm: AppStateViewModel, onDone: () -> Unit) {
    val user by vm.user.collectAsState()
    val group by vm.selectedGroup.collectAsState()

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    // For simplicity, payer is current user; participants = all members (toggle later if you store names)
    var includePayer by remember { mutableStateOf(true) }

    Scaffold(topBar = { TopAppBar(title = { Text("Add Expense") }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() || c=='.' } }, label = { Text("Amount (INR)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(Modifier.toggleable(value = includePayer, onValueChange = { includePayer = it })) {
                Checkbox(checked = includePayer, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text("Include me in split")
            }
            Spacer(Modifier.height(16.dp))
            Button(enabled = title.isNotBlank() && amountText.isNotBlank(), onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                val payerId = user?.uid ?: return@Button
                // NOTE: This template uses memberIds but doesn't fetch names yet.
                val participants = buildList {
                    if (includePayer) add(payerId)
                    // In a real app, allow selecting specific members; here assume all group members
                    group?.memberIds?.filter { it != payerId }?.let { addAll(it) }
                }
                vm.addExpense(title, amt, payerId, participants) {
                    onDone()
                }
            }) {
                Text("Save")
            }
        }
    }
}
