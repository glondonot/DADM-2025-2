package com.glondonot.tictactoe.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/**
 * Representa el estado de una partida online de Triqui
 */
data class OnlineGame(
    @DocumentId
    val gameId: String = "",
    
    val status: String = "waiting", // En lugar de enum
    
    // Board como string de 9 caracteres: ' ' para vacío, 'X', 'O'
    val board: String = "         ", // 9 espacios
    
    val creatorUid: String = "",
    
    val joinerUid: String? = null,
    
    // Mapeo de símbolos a UIDs
    val playerX: String = "",
    val playerO: String = "",
    
    // Turno actual
    val currentTurn: String = "X", // En lugar de Char
    
    // Resultado
    val winner: String? = null, // En lugar de enum
    
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    
    @ServerTimestamp
    val updatedAt: Timestamp? = null
) {
    
    // Propiedades helper para trabajar con los valores
    val statusEnum: GameStatus
        get() = GameStatus.fromString(status)
    
    val currentTurnChar: Char
        get() = currentTurn.firstOrNull() ?: 'X'
    
    val winnerEnum: GameResult?
        get() = GameResult.fromString(winner)
    /**
     * Convierte el board string a CharArray para usar con TicTacToeGame
     */
    fun getBoardArray(): CharArray {
        return board.toCharArray()
    }
    
    /**
     * Verifica si el juego está completo (hay ganador o empate)
     */
    fun isGameOver(): Boolean {
        return status == "finished" || status == "aborted"
    }
    
    /**
     * Obtiene el símbolo de un jugador por su UID
     */
    fun getPlayerSymbol(uid: String): Char? {
        return when (uid) {
            playerX -> 'X'
            playerO -> 'O'
            else -> null
        }
    }
    
    /**
     * Verifica si es el turno del jugador con el UID dado
     */
    fun isPlayerTurn(uid: String): Boolean {
        val symbol = getPlayerSymbol(uid)
        val turnChar = currentTurnChar
        return symbol == turnChar && status == "playing"
    }
    
    companion object {
        /**
         * Crea un board string desde un CharArray
         */
        fun boardFromArray(boardArray: CharArray): String {
            require(boardArray.size == 9) { "Board debe tener 9 posiciones" }
            return String(boardArray)
        }
    }
}

/**
 * Estados posibles de una partida
 */
enum class GameStatus(val value: String) {
    WAITING("waiting"),       // Esperando al segundo jugador
    PLAYING("playing"),       // Partida en curso
    FINISHED("finished"),     // Partida terminada (ganador o empate)
    ABORTED("aborted");       // Partida abandonada
    
    companion object {
        fun fromString(value: String): GameStatus {
            return values().find { it.value == value } ?: WAITING
        }
    }
    
    override fun toString(): String = value
}

/**
 * Resultados posibles de una partida
 */
enum class GameResult(val value: String) {
    X_WINS("X"),
    O_WINS("O"),
    TIE("tie");
    
    companion object {
        fun fromString(value: String?): GameResult? {
            return values().find { it.value == value }
        }
    }
    
    override fun toString(): String = value
}
