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
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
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
        
        // Start new game
        startNewGame()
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
                    2 -> showAboutDialog()
                    3 -> showQuitDialog()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}