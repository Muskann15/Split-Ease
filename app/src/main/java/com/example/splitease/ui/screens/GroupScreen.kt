\
package com.example.splitease.ui.screens.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitease.viewmodel.AppStateViewModel
import com.example.splitease.util.launchUpiIntent

@Composable
fun GroupScreen(vm: AppStateViewModel, onBack: () -> Unit) {
    val g by vm.selectedGroup.collectAsState()
    val expenses by vm.expenses.collectAsState()

    Scaffold(topBar = {
        TopAppBar(title = { Text(g?.name ?: "Group") })
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            Text("Expenses", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.weight(1f, fill = true)) {
                items(expenses) { e ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(e.title, style = MaterialTheme.typography.titleSmall)
                            Text("₹ %.2f".format(e.amount))
                            Text("Payer: ${e.payerId}")
                            Text("Participants: ${e.participantIds.size}")
                        }
                    }
                }
            }
            Divider()
            Spacer(Modifier.height(8.dp))
            Text("Suggested settlements", style = MaterialTheme.typography.titleMedium)
            val txs = vm.suggestedSettlements()
            if (txs.isEmpty()) {
                Text("All settled up 🎉")
            } else {
                LazyColumn {
                    items(txs) { t ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${t.fromUserId} → ${t.toUserId}")
                            Text("₹ %.2f".format(t.amount))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                // Example UPI intent button for first tx (user can edit UPI ID)
                val first = txs.first()
                Button(onClick = {
                    launchUpiIntent(
                        payeeVpa = "demo@upi",
                        payeeName = "SplitEase Member",
                        amount = first.amount,
                        note = "Settlement - ${g?.name ?: ""}"
                    )
                }) { Text("Pay first settlement via UPI") }
            }
        }
    }
}
