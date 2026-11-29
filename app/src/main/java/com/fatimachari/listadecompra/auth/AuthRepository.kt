package com.fatimachari.listadecompra.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.fatimachari.listadecompra.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    suspend fun loginWithEmail(
        email: String,
        pass: String
    ): Result<FirebaseUser> {

        return try {
            val result = auth.signInWithEmailAndPassword(
                email.trim(),
                pass
            ).await()

            val user = result.user

            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(
                    Exception("No se pudo obtener el usuario.")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerWithEmail(
        nombre: String,
        email: String,
        pass: String
    ): Result<FirebaseUser> {

        return try {
            val result = auth.createUserWithEmailAndPassword(
                email.trim(),
                pass
            ).await()

            val user = result.user

            if (user == null) {
                throw Exception("No se pudo obtener el usuario.")
            }

            val perfil = UserProfileChangeRequest.Builder()
                .setDisplayName(nombre.trim())
                .build()

            user.updateProfile(perfil).await()

            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(
        context: Context
    ): Result<FirebaseUser> {

        return try {

            val credentialManager = CredentialManager.create(context)

            val webClientId = try {
                context.getString(R.string.default_web_client_id)
            } catch (e: Exception) {
                "557488818859-u51sn6khk9549mldhbonaviap9me0sp8.apps.googleusercontent.com"
            }

            val googleOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential

            if (
                credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)

                val firebaseCredential = GoogleAuthProvider.getCredential(
                    googleCredential.idToken,
                    null
                )

                val authResult = auth.signInWithCredential(
                    firebaseCredential
                ).await()

                val user = authResult.user

                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(
                        Exception("No se pudo iniciar sesión con Google.")
                    )
                }

            } else {
                Result.failure(
                    Exception("Credencial de Google no válida.")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateName(
        nuevoNombre: String
    ): Result<Unit> {

        return try {

            val user = auth.currentUser

            if (user == null) {
                throw Exception("No hay usuario conectado.")
            }

            val perfil = UserProfileChangeRequest.Builder()
                .setDisplayName(nuevoNombre.trim())
                .build()

            user.updateProfile(perfil).await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }
}