\
package com.example.splitease.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat.startActivity

@Composable
fun launchUpiIntent(
    payeeVpa: String,
    payeeName: String,
    amount: Double,
    note: String
) {
    val context = LocalContext.current
    val uri = Uri.parse(
        "upi://pay?pa=${Uri.encode(payeeVpa)}&pn=${Uri.encode(payeeName)}&am=${"%.2f".format(amount)}&cu=INR&tn=${Uri.encode(note)}"
    )
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // No app to handle UPI
    }
}
