package com.glondonot.tictactoe

import kotlin.random.Random

class TicTacToeGame {
    
    companion object {
        const val HUMAN_PLAYER = 'X'
        const val COMPUTER_PLAYER = 'O'
        const val OPEN_SPOT = ' '
        
        const val HUMAN_WINS = 1
        const val COMPUTER_WINS = 2
        const val TIE = 3
        const val NO_WINNER = 0
        
        private const val BOARD_SIZE = 9
    }
    
    enum class DifficultyLevel {
        EASY,    // More random moves
        HARDER,  // Balanced strategy
        EXPERT   // Always optimal play
    }
    
    private val board = CharArray(BOARD_SIZE) { OPEN_SPOT }
    private val random = Random.Default
    private var difficultyLevel = DifficultyLevel.HARDER
    
    /**
     * Clear the board for a new game
     */
    fun clearBoard() {
        for (i in board.indices) {
            board[i] = OPEN_SPOT
        }
    }
    
    /**
     * Set a move on the board
     * @param position Position on board (0-8)
     * @param player Player character (X or O)
     */
    fun setMove(position: Int, player: Char) {
        if (position >= 0 && position < BOARD_SIZE && board[position] == OPEN_SPOT) {
            board[position] = player
        }
    }
    
    /**
     * Get the computer's move using AI based on difficulty level
     * Strategy varies by difficulty: Easy (more random), Harder (balanced), Expert (optimal)
     */
    fun getComputerMove(): Int {
        return when (difficultyLevel) {
            DifficultyLevel.EASY -> getEasyMove()
            DifficultyLevel.HARDER -> getHarderMove()
            DifficultyLevel.EXPERT -> getExpertMove()
        }
    }
    
    private fun getEasyMove(): Int {
        // Easy: 30% chance of optimal play, 70% random
        return if (random.nextInt(100) < 30) {
            getExpertMove()
        } else {
            getRandomMove()
        }
    }
    
    private fun getHarderMove(): Int {
        // Harder: 70% chance of optimal play, 30% random
        return if (random.nextInt(100) < 70) {
            getExpertMove()
        } else {
            getRandomMove()
        }
    }
    
    private fun getExpertMove(): Int {
        // Expert: Always optimal play - Win -> Block -> Strategic -> Random
        
        // First, check if computer can win
        for (i in 0 until BOARD_SIZE) {
            if (board[i] == OPEN_SPOT) {
                board[i] = COMPUTER_PLAYER
                if (checkForWinner() == COMPUTER_WINS) {
                    board[i] = OPEN_SPOT // Undo the move
                    return i
                }
                board[i] = OPEN_SPOT // Undo the move
            }
        }
        
        // Second, check if computer needs to block human
        for (i in 0 until BOARD_SIZE) {
            if (board[i] == OPEN_SPOT) {
                board[i] = HUMAN_PLAYER
                if (checkForWinner() == HUMAN_WINS) {
                    board[i] = OPEN_SPOT // Undo the move
                    return i
                }
                board[i] = OPEN_SPOT // Undo the move
            }
        }
        
        // Third, take center if available
        if (board[4] == OPEN_SPOT) {
            return 4
        }
        
        // Fourth, take corners
        val corners = intArrayOf(0, 2, 6, 8)
        val availableCorners = mutableListOf<Int>()
        for (corner in corners) {
            if (board[corner] == OPEN_SPOT) {
                availableCorners.add(corner)
            }
        }
        if (availableCorners.isNotEmpty()) {
            return availableCorners[random.nextInt(availableCorners.size)]
        }
        
        // Finally, make any available move
        return getRandomMove()
    }
    
    private fun getRandomMove(): Int {
        val availableSpots = mutableListOf<Int>()
        for (i in 0 until BOARD_SIZE) {
            if (board[i] == OPEN_SPOT) {
                availableSpots.add(i)
            }
        }
        
        return if (availableSpots.isNotEmpty()) {
            availableSpots[random.nextInt(availableSpots.size)]
        } else {
            -1 // No moves available
        }
    }
    
    /**
     * Check for winner or tie
     * @return HUMAN_WINS, COMPUTER_WINS, TIE, or NO_WINNER
     */
    fun checkForWinner(): Int {
        // Check rows
        for (i in 0..6 step 3) {
            if (board[i] != OPEN_SPOT && 
                board[i] == board[i + 1] && 
                board[i + 1] == board[i + 2]) {
                return if (board[i] == HUMAN_PLAYER) HUMAN_WINS else COMPUTER_WINS
            }
        }
        
        // Check columns
        for (i in 0..2) {
            if (board[i] != OPEN_SPOT && 
                board[i] == board[i + 3] && 
                board[i + 3] == board[i + 6]) {
                return if (board[i] == HUMAN_PLAYER) HUMAN_WINS else COMPUTER_WINS
            }
        }
        
        // Check diagonals
        if (board[0] != OPEN_SPOT && board[0] == board[4] && board[4] == board[8]) {
            return if (board[0] == HUMAN_PLAYER) HUMAN_WINS else COMPUTER_WINS
        }
        
        if (board[2] != OPEN_SPOT && board[2] == board[4] && board[4] == board[6]) {
            return if (board[2] == HUMAN_PLAYER) HUMAN_WINS else COMPUTER_WINS
        }
        
        // Check for tie (board full)
        var isFull = true
        for (cell in board) {
            if (cell == OPEN_SPOT) {
                isFull = false
                break
            }
        }
        
        return if (isFull) TIE else NO_WINNER
    }
    
    /**
     * Check if a position is available
     */
    fun isPositionAvailable(position: Int): Boolean {
        return position >= 0 && position < BOARD_SIZE && board[position] == OPEN_SPOT
    }
    
    /**
     * Get the current board state
     */
    fun getBoardState(): CharArray {
        return board.copyOf()
    }
    
    /**
     * Get the value at a specific position
     */
    fun getBoardOccupant(position: Int): Char {
        return if (position >= 0 && position < BOARD_SIZE) {
            board[position]
        } else {
            OPEN_SPOT
        }
    }
    
    /**
     * Set the difficulty level
     */
    fun setDifficultyLevel(level: DifficultyLevel) {
        difficultyLevel = level
    }
    
    /**
     * Get the current difficulty level
     */
    fun getDifficultyLevel(): DifficultyLevel {
        return difficultyLevel
    }
    
    /**
     * Set the board state (used for restoring saved games)
     */
    fun setBoardState(newBoard: CharArray) {
        if (newBoard.size == BOARD_SIZE) {
            System.arraycopy(newBoard, 0, board, 0, BOARD_SIZE)
        }
    }
}