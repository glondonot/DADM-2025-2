package com.glondonot.tictactoe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.MenuCompat
import android.content.SharedPreferences

class MainActivity : AppCompatActivity() {
    
    // Game logic
    private lateinit var mGame: TicTacToeGame
    private var mGameOver = false
    private var mIsComputerTurn = false
    
    // UI elements
    private lateinit var mBoardView: BoardView
    private lateinit var mInfoTextView: TextView
    private lateinit var mHumanScoreTextView: TextView
    private lateinit var mComputerScoreTextView: TextView
    private lateinit var mTieScoreTextView: TextView
    
    // Handler for delayed computer moves
    private val mHandler = Handler(Looper.getMainLooper())
    
    // Score tracking (Extra feature)
    private var mHumanScore = 0
    private var mComputerScore = 0
    private var mTieScore = 0
    private var mGoFirst = TicTacToeGame.HUMAN_PLAYER
    
    // Persistence
    private lateinit var mPrefs: SharedPreferences
    
    // Keys for SharedPreferences
    companion object {
        private const val PREFS_NAME = "ttt_prefs"
        private const val KEY_HUMAN_SCORE = "human_score"
        private const val KEY_COMPUTER_SCORE = "computer_score"
        private const val KEY_TIE_SCORE = "tie_score"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_SAVED_BOARD_STATE = "saved_board_state"
        private const val KEY_SAVED_GAME_OVER = "saved_game_over"
        private const val KEY_SAVED_IS_COMPUTER_TURN = "saved_is_computer_turn"
        private const val KEY_SAVED_GO_FIRST = "saved_go_first"
        private const val KEY_HAS_SAVED_GAME = "has_saved_game"
        
        // Keys for savedInstanceState
        private const val KEY_BOARD_STATE = "board_state"
        private const val KEY_GAME_OVER = "game_over"
        private const val KEY_IS_COMPUTER_TURN = "is_computer_turn"
        private const val KEY_GO_FIRST = "go_first"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Initialize SharedPreferences
        mPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        
        // Setup custom toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.app_name)
        
        // Setup menu button click listener
        val menuButton = findViewById<ImageButton>(R.id.menu_button)
        menuButton.setOnClickListener {
            showCustomMenu(it)
        }
        
        // Initialize game logic
        mGame = TicTacToeGame()
        
        // Initialize UI elements
        initializeViews()
        
        // Restore scores from SharedPreferences
        restoreScores()
        
        // Restore difficulty from SharedPreferences
        restoreDifficulty()
        
        // Check if we need to restore game state from rotation
        if (savedInstanceState != null) {
            restoreGameState(savedInstanceState)
        } else if (hasSavedGame()) {
            // Restore saved game from previous session
            restoreSavedGame()
        } else {
            // Start new game only if not restoring state
            startNewGame()
        }
    }
    
    private fun initializeViews() {
        // Get references to views
        mBoardView = findViewById(R.id.board)
        mInfoTextView = findViewById(R.id.info_text)
        mHumanScoreTextView = findViewById(R.id.human_score)
        mComputerScoreTextView = findViewById(R.id.android_score)
        mTieScoreTextView = findViewById(R.id.ties_score)
        
        // Setup board view
        mBoardView.setGame(mGame)
        mBoardView.setOnCellClickListener { position ->
            onCellClicked(position)
        }
        
        // Update score display
        updateScoreDisplay()
    }
    
    private fun onCellClicked(position: Int) {
        if (!mGameOver && !mIsComputerTurn && mGame.isPositionAvailable(position)) {
            setMove(position, TicTacToeGame.HUMAN_PLAYER)
        }
    }
    
    private fun startNewGame() {
        mGame.clearBoard()
        mGameOver = false
        mIsComputerTurn = false
        
        // Clear saved game state when starting new game
        clearSavedGame()
        
        // Refresh the board view
        mBoardView.invalidate()
        
        // Determine who goes first and set appropriate message
        if (mGoFirst == TicTacToeGame.HUMAN_PLAYER) {
            mInfoTextView.text = getString(R.string.first_human)
        } else {
            mInfoTextView.text = getString(R.string.turn_computer)
            mIsComputerTurn = true
            // Computer goes first with delay
            mHandler.postDelayed({
                if (!mGameOver && mIsComputerTurn) {
                    val computerMove = mGame.getComputerMove()
                    if (computerMove != -1) {
                        setMove(computerMove, TicTacToeGame.COMPUTER_PLAYER)
                    }
                    mIsComputerTurn = false
                }
            }, 1000)
        }
    }
    
    private fun setMove(position: Int, player: Char) {
        mGame.setMove(position, player)
        
        // Play sound effect
        mBoardView.playSound(player == TicTacToeGame.HUMAN_PLAYER)
        
        // Refresh the board view to show the new move
        mBoardView.invalidate()
        
        val winner = mGame.checkForWinner()
        
        when (winner) {
            TicTacToeGame.NO_WINNER -> {
                // Game continues
                if (player == TicTacToeGame.HUMAN_PLAYER) {
                    mInfoTextView.text = getString(R.string.turn_computer)
                    mIsComputerTurn = true
                    // Computer's turn with delay
                    mHandler.postDelayed({
                        if (!mGameOver && mIsComputerTurn) {
                            val computerMove = mGame.getComputerMove()
                            if (computerMove != -1) {
                                setMove(computerMove, TicTacToeGame.COMPUTER_PLAYER)
                            }
                            mIsComputerTurn = false
                        }
                    }, 1000)
                } else {
                    mInfoTextView.text = getString(R.string.turn_human)
                    mIsComputerTurn = false
                }
            }
            TicTacToeGame.HUMAN_WINS -> {
                mInfoTextView.text = getString(R.string.result_human_wins)
                mHumanScore++
                mGameOver = true
                mIsComputerTurn = false
                // Play victory sound
                mBoardView.playWinSound()
                updateScoreDisplay()
            }
            TicTacToeGame.COMPUTER_WINS -> {
                mInfoTextView.text = getString(R.string.result_computer_wins)
                mComputerScore++
                mGameOver = true
                mIsComputerTurn = false
                // Play defeat sound
                mBoardView.playLoseSound()
                updateScoreDisplay()
            }
            TicTacToeGame.TIE -> {
                mInfoTextView.text = getString(R.string.result_tie)
                mTieScore++
                mGameOver = true
                mIsComputerTurn = false
                // Play tie sound
                mBoardView.playTieSound()
                updateScoreDisplay()
            }
        }
    }
    
    private fun updateScoreDisplay() {
        mHumanScoreTextView.text = mHumanScore.toString()
        mComputerScoreTextView.text = mComputerScore.toString()
        mTieScoreTextView.text = mTieScore.toString()
    }
    
    private fun updateGameStatus() {
        // Update game status text based on current state
        val winner = mGame.checkForWinner()
        when (winner) {
            TicTacToeGame.NO_WINNER -> {
                if (mGameOver) {
                    mInfoTextView.text = getString(R.string.game_over)
                } else if (mIsComputerTurn) {
                    mInfoTextView.text = getString(R.string.turn_computer)
                } else {
                    mInfoTextView.text = getString(R.string.turn_human)
                }
            }
            TicTacToeGame.HUMAN_WINS -> {
                mInfoTextView.text = getString(R.string.result_human_wins)
            }
            TicTacToeGame.COMPUTER_WINS -> {
                mInfoTextView.text = getString(R.string.result_computer_wins)
            }
            TicTacToeGame.TIE -> {
                mInfoTextView.text = getString(R.string.result_tie)
            }
        }
    }
    
    override fun onPause() {
        super.onPause()
        // Release sound resources
        mBoardView.releaseSounds()
    }
    
    override fun onResume() {
        super.onResume()
        // Sound resources will be re-initialized when needed
    }
    
    // Menu handling with custom popup
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Don't inflate the menu automatically, we'll handle it manually
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Show custom menu instead of using the system popup
        showCustomMenu(findViewById<View>(R.id.menu_button))
        return true
    }
    
    private fun showDifficultyDialog() {
        val levels = arrayOf(
            getString(R.string.difficulty_easy),
            getString(R.string.difficulty_harder),
            getString(R.string.difficulty_expert)
        )
        
        val currentLevel = when (mGame.getDifficultyLevel()) {
            TicTacToeGame.DifficultyLevel.EASY -> 0
            TicTacToeGame.DifficultyLevel.HARDER -> 1
            TicTacToeGame.DifficultyLevel.EXPERT -> 2
        }
        
        AlertDialog.Builder(this)
            .setTitle(R.string.difficulty_choose)
            .setSingleChoiceItems(levels, currentLevel) { dialog, which ->
                val selectedLevel = when (which) {
                    0 -> TicTacToeGame.DifficultyLevel.EASY
                    1 -> TicTacToeGame.DifficultyLevel.HARDER
                    2 -> TicTacToeGame.DifficultyLevel.EXPERT
                    else -> TicTacToeGame.DifficultyLevel.HARDER
                }
                
                mGame.setDifficultyLevel(selectedLevel)
                saveDifficulty() // Save to SharedPreferences
                
                val message = getString(R.string.difficulty_changed, levels[which])
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
    
    private fun showAboutDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.about_dialog, null)
        
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
    
    private fun showQuitDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.quit)
            .setMessage(R.string.quit_question)
            .setPositiveButton(R.string.yes) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
    
    private fun showCustomMenu(view: View) {
        val menuItems = arrayOf(
            "🔄 ${getString(R.string.new_game)}",
            "⚙️ ${getString(R.string.difficulty)}",
            "🔢 ${getString(R.string.reset_scores)}",
            "ℹ️ ${getString(R.string.about)}",
            "❌ ${getString(R.string.quit)}"
        )
        
        AlertDialog.Builder(this)
            .setTitle("Menu")
            .setItems(menuItems) { _, which ->
                when (which) {
                    0 -> {
                        // New Game
                        mGoFirst = if (mGoFirst == TicTacToeGame.HUMAN_PLAYER) {
                            TicTacToeGame.COMPUTER_PLAYER
                        } else {
                            TicTacToeGame.HUMAN_PLAYER
                        }
                        startNewGame()
                    }
                    1 -> showDifficultyDialog()
                    2 -> resetScores()
                    3 -> showAboutDialog()
                    4 -> showQuitDialog()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    // Persistence methods for rotation and app lifecycle
    
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        
        // Save current game state
        outState.putCharArray(KEY_BOARD_STATE, mGame.getBoardState())
        outState.putBoolean(KEY_GAME_OVER, mGameOver)
        outState.putBoolean(KEY_IS_COMPUTER_TURN, mIsComputerTurn)
        outState.putChar(KEY_GO_FIRST, mGoFirst)
    }
    
    private fun restoreGameState(savedInstanceState: Bundle) {
        // Restore game state from saved bundle
        val boardState = savedInstanceState.getCharArray(KEY_BOARD_STATE)
        mGameOver = savedInstanceState.getBoolean(KEY_GAME_OVER, false)
        mIsComputerTurn = savedInstanceState.getBoolean(KEY_IS_COMPUTER_TURN, false)
        mGoFirst = savedInstanceState.getChar(KEY_GO_FIRST, TicTacToeGame.HUMAN_PLAYER)
        
        // Restore board state
        if (boardState != null) {
            mGame.setBoardState(boardState)
        }
        
        // Update UI
        mBoardView.invalidate()
        updateGameStatus()
        updateScoreDisplay()
        
        // If it was computer's turn when rotated, resume computer move
        if (mIsComputerTurn && !mGameOver) {
            mInfoTextView.text = getString(R.string.turn_computer)
            // Delay computer move to allow UI to settle
            mHandler.postDelayed({
                if (!isFinishing && !isDestroyed && mIsComputerTurn && !mGameOver) {
                    val computerMove = mGame.getComputerMove()
                    if (computerMove != -1) {
                        setMove(computerMove, TicTacToeGame.COMPUTER_PLAYER)
                    }
                    mIsComputerTurn = false
                }
            }, 1000)
        }
    }
    
    private fun restoreScores() {
        // Restore scores from SharedPreferences
        mHumanScore = mPrefs.getInt(KEY_HUMAN_SCORE, 0)
        mComputerScore = mPrefs.getInt(KEY_COMPUTER_SCORE, 0)
        mTieScore = mPrefs.getInt(KEY_TIE_SCORE, 0)
        updateScoreDisplay()
    }
    
    private fun restoreDifficulty() {
        // Restore difficulty from SharedPreferences
        val difficultyOrdinal = mPrefs.getInt(KEY_DIFFICULTY, TicTacToeGame.DifficultyLevel.HARDER.ordinal)
        val difficulty = TicTacToeGame.DifficultyLevel.values()[difficultyOrdinal]
        mGame.setDifficultyLevel(difficulty)
    }
    
    private fun saveScores() {
        // Save scores to SharedPreferences
        val editor = mPrefs.edit()
        editor.putInt(KEY_HUMAN_SCORE, mHumanScore)
        editor.putInt(KEY_COMPUTER_SCORE, mComputerScore)
        editor.putInt(KEY_TIE_SCORE, mTieScore)
        editor.apply()
    }
    
    private fun saveDifficulty() {
        // Save difficulty to SharedPreferences
        val editor = mPrefs.edit()
        editor.putInt(KEY_DIFFICULTY, mGame.getDifficultyLevel().ordinal)
        editor.apply()
    }
    
    fun resetScores() {
        // Reset all scores to zero
        mHumanScore = 0
        mComputerScore = 0
        mTieScore = 0
        updateScoreDisplay()
        saveScores()
        
        Toast.makeText(this, "Scores reset!", Toast.LENGTH_SHORT).show()
    }
    
    override fun onStop() {
        super.onStop()
        // Save scores and current game state when app goes to background
        saveScores()
        saveDifficulty()
        saveCurrentGame()
    }
    
    private fun hasSavedGame(): Boolean {
        return mPrefs.getBoolean(KEY_HAS_SAVED_GAME, false)
    }
    
    private fun saveCurrentGame() {
        // Save current game state to SharedPreferences
        val editor = mPrefs.edit()
        
        // Convert board state to string for storage
        val boardState = mGame.getBoardState()
        val boardString = boardState.joinToString("")
        
        editor.putString(KEY_SAVED_BOARD_STATE, boardString)
        editor.putBoolean(KEY_SAVED_GAME_OVER, mGameOver)
        editor.putBoolean(KEY_SAVED_IS_COMPUTER_TURN, mIsComputerTurn)
        editor.putString(KEY_SAVED_GO_FIRST, mGoFirst.toString())
        
        // Only save if there's an actual game in progress (not a fresh board)
        val hasGameInProgress = boardState.any { it != TicTacToeGame.OPEN_SPOT }
        editor.putBoolean(KEY_HAS_SAVED_GAME, hasGameInProgress)
        
        editor.apply()
    }
    
    private fun restoreSavedGame() {
        try {
            // Restore game state from SharedPreferences
            val boardString = mPrefs.getString(KEY_SAVED_BOARD_STATE, "")
            mGameOver = mPrefs.getBoolean(KEY_SAVED_GAME_OVER, false)
            mIsComputerTurn = mPrefs.getBoolean(KEY_SAVED_IS_COMPUTER_TURN, false)
            val goFirstString = mPrefs.getString(KEY_SAVED_GO_FIRST, TicTacToeGame.HUMAN_PLAYER.toString())
            mGoFirst = goFirstString?.get(0) ?: TicTacToeGame.HUMAN_PLAYER
            
            // Restore board state
            if (!boardString.isNullOrEmpty() && boardString.length == 9) {
                val boardState = boardString.toCharArray()
                mGame.setBoardState(boardState)
            }
            
            // Update UI
            mBoardView.invalidate()
            updateGameStatus()
            updateScoreDisplay()
            
            // Show restoration message
            Toast.makeText(this, "Game restored", Toast.LENGTH_SHORT).show()
            
            // If it was computer's turn when saved, resume computer move
            if (mIsComputerTurn && !mGameOver) {
                mInfoTextView.text = getString(R.string.turn_computer)
                // Delay computer move to allow UI to settle
                mHandler.postDelayed({
                    if (!isFinishing && !isDestroyed && mIsComputerTurn && !mGameOver) {
                        val computerMove = mGame.getComputerMove()
                        if (computerMove != -1) {
                            setMove(computerMove, TicTacToeGame.COMPUTER_PLAYER)
                        }
                        mIsComputerTurn = false
                    }
                }, 1000)
            }
        } catch (e: Exception) {
            // If restoration fails, start new game
            e.printStackTrace()
            startNewGame()
        }
    }
    
    private fun clearSavedGame() {
        // Clear saved game state
        val editor = mPrefs.edit()
        editor.putBoolean(KEY_HAS_SAVED_GAME, false)
        editor.apply()
    }
}