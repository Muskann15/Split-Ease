\
package com.example.splitease.ui.screens.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.splitease.viewmodel.AppStateViewModel

@Composable
fun AuthScreen(vm: AppStateViewModel, onDone: () -> Unit) {
    var name by remember { mutableStateOf(TextFieldValue("")) }
    var started by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
            Text("Welcome to SplitEase", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your name") })
            Spacer(Modifier.height(12.dp))
            Button(enabled = name.text.isNotBlank(), onClick = {
                if (!started) {
                    started = true
                    vm.ensureSignedIn(name.text.trim())
                    onDone()
                }
            }) {
                Text("Continue")
            }
        }
    }
}
