\
package com.example.splitease.ui.screens

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

val LocalAppContext = staticCompositionLocalOf { LocalContext.current.applicationContext }

class SimpleVMFactory<T: ViewModel>(val create: () -> T) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
}
