\
package com.example.splitease.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.splitease.data.repo.FirestoreRepository
import com.example.splitease.ui.screens.screens.*
import com.example.splitease.viewmodel.AppStateViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object Routes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val GROUP = "group"
    const val ADD_EXPENSE = "add_expense"
}

@Composable
fun SplitEaseApp() {
    val nav: NavHostController = rememberNavController()
    FirebaseApp.initializeApp(LocalAppContext.current)

    val repo = remember { FirestoreRepository(Firebase.auth, Firebase.firestore) }
    val vm: AppStateViewModel = viewModel(factory = SimpleVMFactory { AppStateViewModel(repo) })

    NavHost(navController = nav, startDestination = Routes.AUTH) {
        composable(Routes.AUTH) { AuthScreen(vm = vm, onDone = { nav.navigate(Routes.HOME) { popUpTo(Routes.AUTH) { inclusive = true } } }) }
        composable(Routes.HOME) { HomeScreen(vm = vm, toGroup = { nav.navigate(Routes.GROUP) }, toAdd = { nav.navigate(Routes.ADD_EXPENSE) }) }
        composable(Routes.GROUP) { GroupScreen(vm = vm, onBack = { nav.popBackStack() }) }
        composable(Routes.ADD_EXPENSE) { AddExpenseScreen(vm = vm, onDone = { nav.popBackStack() }) }
    }
}
