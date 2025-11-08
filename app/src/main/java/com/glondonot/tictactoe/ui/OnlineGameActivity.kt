package com.glondonot.tictactoe.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.glondonot.tictactoe.BoardView
import com.glondonot.tictactoe.R
import com.glondonot.tictactoe.TicTacToeGame
import com.glondonot.tictactoe.models.GameResult
import com.glondonot.tictactoe.models.GameStatus
import com.glondonot.tictactoe.models.OnlineGame
import com.glondonot.tictactoe.repository.GameRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

/**
 * Activity para jugar una partida online
 * Sincroniza con Firestore en tiempo real
 */
class OnlineGameActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "OnlineGameActivity"
    }
    
    private lateinit var toolbar: Toolbar
    private lateinit var playerSymbolText: TextView
    private lateinit var gameStatusText: TextView
    private lateinit var boardView: BoardView
    private lateinit var actionButtons: LinearLayout
    private lateinit var btnRematch: MaterialButton
    private lateinit var btnLeave: MaterialButton
    
    private val gameRepository = GameRepository()
    private lateinit var gameId: String
    private var currentGame: OnlineGame? = null
    private var mySymbol: Char? = null
    private var isGameActive = false
    
    // Para manejar el BoardView con la lógica de TicTacToeGame
    private lateinit var mGame: TicTacToeGame
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_online_game)
        
        gameId = intent.getStringExtra(LobbyActivity.EXTRA_GAME_ID) ?: run {
            Toast.makeText(this, getString(R.string.game_not_found), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        initializeViews()
        setupGame()
        observeGame()
    }
    
    private fun initializeViews() {
        toolbar = findViewById(R.id.toolbar)
        playerSymbolText = findViewById(R.id.player_symbol_text)
        gameStatusText = findViewById(R.id.game_status_text)
        boardView = findViewById(R.id.board)
        actionButtons = findViewById(R.id.action_buttons)
        btnRematch = findViewById(R.id.btn_rematch)
        btnLeave = findViewById(R.id.btn_leave)
        
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
        
        // Setup listeners
        btnRematch.setOnClickListener {
            createRematch()
        }
        
        btnLeave.setOnClickListener {
            confirmLeaveGame()
        }
    }
    
    private fun setupGame() {
        // Inicializar TicTacToeGame para usar con BoardView
        mGame = TicTacToeGame()
        boardView.setGame(mGame)
        
        // Configurar el listener de clicks en el tablero
        boardView.setOnCellClickListener { position ->
            onCellClicked(position)
        }
    }
    
    private fun observeGame() {
        Log.d(TAG, "Observando partida con ID: $gameId")
        
        lifecycleScope.launch {
            try {
                gameRepository.observeGame(gameId).collect { game ->
                    Log.d(TAG, "Snapshot recibido. Game null: ${game == null}")
                    
                    if (game == null) {
                        Log.e(TAG, "Juego no encontrado o aún no existe en Firestore")
                        // No cerrar inmediatamente, dar tiempo para que se sincronice
                        return@collect
                    }
                    
                    Log.d(TAG, "Juego encontrado: status=${game.status}, creatorUid=${game.creatorUid}")
                    updateGameState(game)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error observando partida: ${e.message}", e)
                Toast.makeText(
                    this@OnlineGameActivity,
                    "Error loading game: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }
    
    private fun updateGameState(game: OnlineGame) {
        currentGame = game
        
        // Determinar mi símbolo
        val userId = gameRepository.getCurrentUserId()
        mySymbol = game.getPlayerSymbol(userId ?: "")
        
        // Actualizar UI
        updatePlayerSymbolText()
        updateGameStatusText(game)
        updateBoard(game)
        updateActionButtons(game)
        
        // Determinar si el juego está activo
        isGameActive = game.status == "playing"
    }
    
    private fun updatePlayerSymbolText() {
        mySymbol?.let { symbol ->
            playerSymbolText.text = if (symbol == 'X') {
                getString(R.string.you_are_x)
            } else {
                getString(R.string.you_are_o)
            }
        }
    }
    
    private fun updateGameStatusText(game: OnlineGame) {
        val userId = gameRepository.getCurrentUserId()
        
        gameStatusText.text = when (game.status) {
            "waiting" -> getString(R.string.waiting_for_opponent)
            
            "playing" -> {
                if (game.isPlayerTurn(userId ?: "")) {
                    getString(R.string.your_turn)
                } else {
                    getString(R.string.opponent_turn)
                }
            }
            
            "finished" -> {
                when (game.winner) {
                    "X" -> {
                        if (mySymbol == 'X') getString(R.string.you_win)
                        else getString(R.string.you_lose)
                    }
                    "O" -> {
                        if (mySymbol == 'O') getString(R.string.you_win)
                        else getString(R.string.you_lose)
                    }
                    "tie" -> getString(R.string.game_tie)
                    else -> "Game finished"
                }
            }
            
            "aborted" -> getString(R.string.game_aborted)
            
            else -> "Unknown status"
        }
    }
    
    private fun updateBoard(game: OnlineGame) {
        // Sincronizar el tablero con el estado remoto
        val boardArray = game.getBoardArray()
        mGame.setBoardState(boardArray)
        boardView.invalidate()
    }
    
    private fun updateActionButtons(game: OnlineGame) {
        // Mostrar botones solo cuando el juego termina
        val showButtons = game.status == "finished" || game.status == "aborted"
        actionButtons.visibility = if (showButtons) View.VISIBLE else View.GONE
    }
    
    private fun onCellClicked(position: Int) {
        val game = currentGame ?: return
        val userId = gameRepository.getCurrentUserId() ?: return
        
        // Validaciones locales
        if (game.status != "playing") {
            return
        }
        
        if (!game.isPlayerTurn(userId)) {
            Toast.makeText(this, getString(R.string.not_your_turn), Toast.LENGTH_SHORT).show()
            return
        }
        
        val boardArray = game.getBoardArray()
        if (boardArray[position] != ' ') {
            return // Celda ocupada
        }
        
        // Realizar jugada
        makeMove(position)
    }
    
    private fun makeMove(position: Int) {
        lifecycleScope.launch {
            try {
                val result = gameRepository.makeMove(gameId, position)
                
                result.onSuccess {
                    Log.d(TAG, "Jugada realizada exitosamente")
                    // Reproducir sonido
                    boardView.playSound(true)
                    
                }.onFailure { error ->
                    Log.e(TAG, "Error realizando jugada", error)
                    
                    val message = when {
                        error.message?.contains("not your turn") == true ->
                            getString(R.string.not_your_turn)
                        error.message?.contains("already occupied") == true ->
                            "Position already occupied"
                        else ->
                            getString(R.string.error_making_move)
                    }
                    
                    Toast.makeText(this@OnlineGameActivity, message, Toast.LENGTH_SHORT).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Excepción realizando jugada", e)
                Toast.makeText(
                    this@OnlineGameActivity,
                    getString(R.string.error_making_move),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun createRematch() {
        lifecycleScope.launch {
            try {
                val result = gameRepository.createGame()
                
                result.onSuccess { newGameId ->
                    Log.d(TAG, "Rematch creado: $newGameId")
                    
                    // Navegar a la nueva partida
                    val intent = Intent(this@OnlineGameActivity, OnlineGameActivity::class.java)
                    intent.putExtra(LobbyActivity.EXTRA_GAME_ID, newGameId)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                    
                }.onFailure { error ->
                    Log.e(TAG, "Error creando rematch", error)
                    Toast.makeText(
                        this@OnlineGameActivity,
                        "Error creating rematch",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Excepción creando rematch", e)
                Toast.makeText(
                    this@OnlineGameActivity,
                    "Error creating rematch",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun confirmLeaveGame() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.leave_game))
            .setMessage(getString(R.string.leave_game_question))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                leaveGame()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
    
    private fun leaveGame() {
        val game = currentGame
        
        // Si el juego está en curso, abortar
        if (game != null && game.status == "playing") {
            lifecycleScope.launch {
                try {
                    gameRepository.abortGame(gameId)
                    Log.d(TAG, "Partida abortada")
                } catch (e: Exception) {
                    Log.e(TAG, "Error abortando partida", e)
                }
                finish()
            }
        } else {
            finish()
        }
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isGameActive) {
            confirmLeaveGame()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
    
    override fun onPause() {
        super.onPause()
        boardView.releaseSounds()
    }
}
