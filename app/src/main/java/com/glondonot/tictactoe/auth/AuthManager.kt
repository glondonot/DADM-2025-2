package com.glondonot.tictactoe.auth

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

/**
 * Maneja la autenticación anónima de Firebase
 */
class AuthManager {
    
    companion object {
        private const val TAG = "AuthManager"
    }
    
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Obtiene el usuario actual
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
    
    /**
     * Verifica si hay un usuario autenticado
     */
    fun isUserAuthenticated(): Boolean {
        return auth.currentUser != null
    }
    
    /**
     * Realiza login anónimo
     * Si ya hay un usuario autenticado, retorna success
     */
    suspend fun signInAnonymously(): Result<FirebaseUser> {
        return try {
            // Si ya está autenticado, retornar usuario actual
            val currentUser = auth.currentUser
            if (currentUser != null) {
                Log.d(TAG, "Usuario ya autenticado: ${currentUser.uid}")
                return Result.success(currentUser)
            }
            
            // Realizar login anónimo
            val result = auth.signInAnonymously().await()
            val user = result.user
            
            if (user != null) {
                Log.d(TAG, "Login anónimo exitoso: ${user.uid}")
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("No se pudo obtener el usuario"))
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en login anónimo", e)
            Result.failure(e)
        }
    }
    
    /**
     * Cierra sesión (opcional, normalmente no se usa con auth anónima)
     */
    fun signOut() {
        auth.signOut()
        Log.d(TAG, "Sesión cerrada")
    }
    
    /**
     * Obtiene el UID del usuario actual
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
}
