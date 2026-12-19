package com.example.quizspark.Data.Repository

import com.example.quizspark.Data.Model.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = db.collection("users")

    /** True when a real (email) user is signed in. Old anonymous sessions don't count. */
    fun isSignedIn(): Boolean = auth.currentUser?.let { !it.isAnonymous } ?: false

    fun currentDisplayName(): String = auth.currentUser?.displayName.orEmpty()

    // SIGN UP: create the account in Firebase Auth, then save the profile in Firestore
    suspend fun signUp(name: String, email: String, password: String): Result<String> = try {
        if (auth.currentUser?.isAnonymous == true) auth.signOut()
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: throw IllegalStateException("Sign up failed. Please try again.")

        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name).build()
        ).await()

        users.document(user.uid)
            .set(UserProfile(uid = user.uid, name = name, email = email))
            .await()

        Result.success(name)
    } catch (e: Exception) {
        Result.failure(Exception(friendlyMessage(e)))
    }

    // SIGN IN: check email + password, then read the name from Firestore
    suspend fun signIn(email: String, password: String): Result<String> = try {
        if (auth.currentUser?.isAnonymous == true) auth.signOut()
        val user = auth.signInWithEmailAndPassword(email, password).await().user
            ?: throw IllegalStateException("Sign in failed. Please try again.")

        val name = try {
            users.document(user.uid).get().await()
                .toObject(UserProfile::class.java)?.name
        } catch (e: Exception) {
            null
        }
        Result.success(name ?: user.displayName.orEmpty())
    } catch (e: Exception) {
        Result.failure(Exception(friendlyMessage(e)))
    }

    fun signOut() = auth.signOut()

    private fun friendlyMessage(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists. Try signing in."
        is FirebaseAuthInvalidUserException -> "No account found with this email."
        is FirebaseAuthInvalidCredentialsException -> "Email or password is incorrect."
        is FirebaseNetworkException -> "No internet connection. Check your network and try again."
        else -> e.localizedMessage ?: "Something went wrong. Please try again."
    }
}
