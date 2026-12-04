package com.group2.exploresiemreap.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    var currentUser by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    var isGuest by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter both email and password."
            return
        }
        isLoading = true
        errorMessage = null

        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    currentUser = auth.currentUser
                    isGuest = false
                    onSuccess()
                } else {
                    errorMessage = task.exception?.localizedMessage ?: "Sign in failed."
                }
            }
    }

    fun signUp(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.length < 6) {
            errorMessage = "Enter a valid email and a password of at least 6 characters."
            return
        }
        isLoading = true
        errorMessage = null

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    currentUser = auth.currentUser
                    isGuest = false
                    onSuccess()
                } else {
                    errorMessage = task.exception?.localizedMessage ?: "Sign up failed."
                }
            }
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        isGuest = true
        errorMessage = null
        onSuccess()
    }

    fun signOut(onComplete: () -> Unit) {
        auth.signOut()
        currentUser = null
        isGuest = false
        onComplete()
    }

    fun clearError() {
        errorMessage = null
    }
}