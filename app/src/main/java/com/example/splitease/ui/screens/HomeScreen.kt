\
package com.example.splitease.ui.screens.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitease.data.models.Group
import com.example.splitease.viewmodel.AppStateViewModel

@Composable
fun HomeScreen(vm: AppStateViewModel, toGroup: () -> Unit, toAdd: () -> Unit) {
    val groups by vm.groups.collectAsState()
    val user by vm.user.collectAsState()

    LaunchedEffect(Unit) { vm.refreshGroups() }

    Scaffold(
        floatingActionButton = {
            Row {
                ExtendedFloatingActionButton(onClick = {
                    // Create group dialog
                    showCreateGroupDialog(vm)
                }, text = { Text("Create") })
                Spacer(Modifier.width(8.dp))
                ExtendedFloatingActionButton(onClick = {
                    showJoinGroupDialog(vm)
                }, text = { Text("Join") })
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            Text("Hi ${user?.displayName ?: ""}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            if (groups.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No groups yet. Create or join one!")
                }
            } else {
                LazyColumn {
                    items(groups) { g ->
                        GroupRow(g, onClick = {
                            vm.selectGroup(g)
                            toGroup()
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupRow(g: Group, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() }) {
        Column(Modifier.padding(16.dp)) {
            Text(g.name, style = MaterialTheme.typography.titleMedium)
            Text("Code: ${g.code}", style = MaterialTheme.typography.bodyMedium)
            Text("Members: ${g.memberIds.size}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun showCreateGroupDialog(vm: AppStateViewModel) {
    var open by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    vm.createGroup(name) { }
                    open = false
                }
            }) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = { open = false }) { Text("Cancel") } },
        title = { Text("Create group") },
        text = {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Group name") })
        }
    )
}

@Composable
private fun showJoinGroupDialog(vm: AppStateViewModel) {
    var open by remember { mutableStateOf(true) }
    var code by remember { mutableStateOf("") }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        confirmButton = {
            TextButton(onClick = {
                if (code.isNotBlank()) {
                    vm.joinGroup(code.trim()) { }
                    open = false
                }
            }) { Text("Join") }
        },
        dismissButton = { TextButton(onClick = { open = false }) { Text("Cancel") } },
        title = { Text("Join group") },
        text = {
            OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Group code") })
        }
    )
}
