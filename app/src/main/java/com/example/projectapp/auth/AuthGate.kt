package com.example.projectapp.auth


import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.example.projectapp.ui.MediTrackApp
import com.example.projectapp.ui.screens.LoginScreen

@Composable
fun AuthGate() {

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var currentUserId by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    DisposableEffect(auth) {

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserId = firebaseAuth.currentUser?.uid
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (currentUserId == null) {
        LoginScreen(
            onLoginSuccess = {
                currentUserId = auth.currentUser?.uid
            }
        )
    } else {
        MediTrackApp(
            userid = currentUserId!!
        )
    }
}