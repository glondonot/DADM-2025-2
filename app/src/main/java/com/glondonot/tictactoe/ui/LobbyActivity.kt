package com.glondonot.tictactoe.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.glondonot.tictactoe.R
import com.glondonot.tictactoe.models.OnlineGame
import com.glondonot.tictactoe.repository.GameRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

/**
 * Activity que muestra el lobby con partidas disponibles
 */
class LobbyActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "LobbyActivity"
        const val EXTRA_GAME_ID = "extra_game_id"
    }
    
    private lateinit var toolbar: Toolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var loadingProgress: ProgressBar
    private lateinit var btnCreateGame: MaterialButton
    
    private lateinit var gamesAdapter: GamesAdapter
    private val gameRepository = GameRepository()
    
    private var isCreatingGame = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lobby)
        
        initializeViews()
        setupRecyclerView()
        setupListeners()
        observeGames()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        recyclerView = findViewById(R.id.games_recycler_view)
        emptyText = findViewById(R.id.empty_text)
        loadingProgress = findViewById(R.id.loading_progress)
        btnCreateGame = findViewById(R.id.btn_create_game)
        
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupRecyclerView() {
        gamesAdapter = GamesAdapter { game ->
            joinGame(game)
        }
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@LobbyActivity)
            adapter = gamesAdapter
        }
    }
    
    private fun setupListeners() {
        btnCreateGame.setOnClickListener {
            createGame()
        }
    }
    
    private fun observeGames() {
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                gameRepository.observeAvailableGames().collect { games ->
                    Log.d(TAG, "Partidas disponibles: ${games.size}")
                    
                    showLoading(false)
                    
                    if (games.isEmpty()) {
                        showEmptyState(true)
                    } else {
                        showEmptyState(false)
                        gamesAdapter.submitList(games)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error observando partidas", e)
                showLoading(false)
                showEmptyState(true)
                Toast.makeText(
                    this@LobbyActivity,
                    getString(R.string.error_loading_games),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun createGame() {
        if (isCreatingGame) return
        
        isCreatingGame = true
        btnCreateGame.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val result = gameRepository.createGame()
                
                result.onSuccess { gameId ->
                    Log.d(TAG, "Partida creada con ID: $gameId")
                    
                    if (gameId.isEmpty()) {
                        Log.e(TAG, "ERROR: gameId está vacío!")
                        Toast.makeText(
                            this@LobbyActivity,
                            "Error: Game ID is empty",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@onSuccess
                    }
                    
                    // Navegar a la pantalla de juego
                    Log.d(TAG, "Navegando a OnlineGameActivity con gameId: $gameId")
                    val intent = Intent(this@LobbyActivity, OnlineGameActivity::class.java)
                    intent.putExtra(EXTRA_GAME_ID, gameId)
                    startActivity(intent)
                    
                }.onFailure { error ->
                    Log.e(TAG, "Error creando partida", error)
                    Toast.makeText(
                        this@LobbyActivity,
                        getString(R.string.error_creating_game),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Excepción creando partida", e)
                Toast.makeText(
                    this@LobbyActivity,
                    getString(R.string.error_creating_game),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                isCreatingGame = false
                btnCreateGame.isEnabled = true
            }
        }
    }
    
    private fun joinGame(game: OnlineGame) {
        lifecycleScope.launch {
            try {
                // Verificar que no sea el creador
                val currentUserId = gameRepository.getCurrentUserId()
                if (currentUserId == game.creatorUid) {
                    Toast.makeText(
                        this@LobbyActivity,
                        "You can't join your own game!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                
                val result = gameRepository.joinGame(game.gameId)
                
                result.onSuccess {
                    Log.d(TAG, "Unido a partida: ${game.gameId}")
                    
                    // Navegar a la pantalla de juego
                    val intent = Intent(this@LobbyActivity, OnlineGameActivity::class.java)
                    intent.putExtra(EXTRA_GAME_ID, game.gameId)
                    startActivity(intent)
                    
                }.onFailure { error ->
                    Log.e(TAG, "Error uniéndose a partida", error)
                    
                    val message = when {
                        error.message?.contains("already full") == true -> 
                            getString(R.string.game_full)
                        error.message?.contains("not available") == true -> 
                            "Game is no longer available"
                        else -> 
                            getString(R.string.error_joining_game)
                    }
                    
                    Toast.makeText(this@LobbyActivity, message, Toast.LENGTH_SHORT).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Excepción uniéndose a partida", e)
                Toast.makeText(
                    this@LobbyActivity,
                    getString(R.string.error_joining_game),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        loadingProgress.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showEmptyState(show: Boolean) {
        emptyText.visibility = if (show) View.VISIBLE else View.GONE
        recyclerView.visibility = if (show) View.GONE else View.VISIBLE
    }
}
