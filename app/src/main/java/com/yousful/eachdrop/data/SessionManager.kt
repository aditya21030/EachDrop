package com.yousful.eachdrop.data

import com.google.firebase.auth.FirebaseAuth

object SessionManager {

    private val auth = FirebaseAuth.getInstance()

    fun signInAnonymously(
        onSuccess: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            onSuccess(currentUser.uid)
            return
        }

        auth.signInAnonymously()
            .addOnSuccessListener {
                onSuccess(it.user!!.uid)
            }
            .addOnFailureListener {
                onError(it)
            }
    }
}
