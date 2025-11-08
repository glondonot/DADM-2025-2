package com.glondonot.tictactoe

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.glondonot.tictactoe.auth.AuthManager
import com.glondonot.tictactoe.ui.LobbyActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

/**
 * Activity del menú principal
 * Permite elegir entre juego local o juego online
 */
class MenuActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MenuActivity"
    }
    
    private lateinit var btnPlayLocal: MaterialButton
    private lateinit var btnPlayOnline: MaterialButton
    private lateinit var userIdText: TextView
    
    private val authManager = AuthManager()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)
        
        initializeViews()
        setupListeners()
        authenticateUser()
    }
    
    private fun initializeViews() {
        btnPlayLocal = findViewById(R.id.btn_play_local)
        btnPlayOnline = findViewById(R.id.btn_play_online)
        userIdText = findViewById(R.id.user_id_text)
    }
    
    private fun setupListeners() {
        btnPlayLocal.setOnClickListener {
            startLocalGame()
        }
        
        btnPlayOnline.setOnClickListener {
            startOnlineGame()
        }
    }
    
    private fun authenticateUser() {
        lifecycleScope.launch {
            try {
                val result = authManager.signInAnonymously()
                
                result.onSuccess { user ->
                    Log.d(TAG, "Autenticación exitosa: ${user.uid}")
                    // Opcionalmente mostrar el UID (para debug)
                    // userIdText.text = "User: ${user.uid.take(8)}..."
                    // userIdText.visibility = View.VISIBLE
                }.onFailure { error ->
                    Log.e(TAG, "Error de autenticación", error)
                    Toast.makeText(
                        this@MenuActivity,
                        getString(R.string.error_authentication),
                        Toast.LENGTH_LONG
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Excepción en autenticación", e)
                Toast.makeText(
                    this@MenuActivity,
                    getString(R.string.error_authentication),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun startLocalGame() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
    
    private fun startOnlineGame() {
        if (!authManager.isUserAuthenticated()) {
            Toast.makeText(
                this,
                getString(R.string.error_authentication),
                Toast.LENGTH_SHORT
            ).show()
            // Intentar autenticar nuevamente
            authenticateUser()
            return
        }
        
        val intent = Intent(this, LobbyActivity::class.java)
        startActivity(intent)
    }
}
