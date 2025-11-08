package com.glondonot.tictactoe.repository

import android.util.Log
import com.glondonot.tictactoe.models.GameResult
import com.glondonot.tictactoe.models.GameStatus
import com.glondonot.tictactoe.models.OnlineGame
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para manejar operaciones con Firebase Firestore
 * Gestiona partidas online de Triqui
 */
class GameRepository {
    
    companion object {
        private const val TAG = "GameRepository"
        private const val COLLECTION_GAMES = "games"
    }
    
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Obtiene el UID del usuario actual
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
    
    /**
     * Verifica si el usuario está autenticado
     */
    fun isUserAuthenticated(): Boolean {
        return auth.currentUser != null
    }
    
    /**
     * Crea una nueva partida en Firestore
     * El creador siempre es X y empieza primero
     */
    suspend fun createGame(): Result<String> {
        return try {
            val userId = getCurrentUserId() ?: return Result.failure(
                IllegalStateException("Usuario no autenticado")
            )
            
            val gameData = hashMapOf(
                "status" to GameStatus.WAITING.value,
                "board" to "         ", // 9 espacios
                "creatorUid" to userId,
                "joinerUid" to null,
                "playerX" to userId, // Creador es X
                "playerO" to "",
                "currentTurn" to "X",
                "winner" to null,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            
            val docRef = firestore.collection(COLLECTION_GAMES)
                .add(gameData)
                .await()
            
            Log.d(TAG, "Partida creada con ID: ${docRef.id}")
            Result.success(docRef.id)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error creando partida", e)
            Result.failure(e)
        }
    }
    
    /**
     * Une al jugador actual a una partida existente
     * El que se une es siempre O
     */
    suspend fun joinGame(gameId: String): Result<Unit> {
        return try {
            val userId = getCurrentUserId() ?: return Result.failure(
                IllegalStateException("Usuario no autenticado")
            )
            
            val gameRef = firestore.collection(COLLECTION_GAMES).document(gameId)
            
            // Usar transacción para evitar que dos jugadores se unan simultáneamente
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(gameRef)
                val game = snapshot.toObject(OnlineGame::class.java)
                
                if (game == null) {
                    throw IllegalStateException("Partida no encontrada")
                }
                
                if (game.status != "waiting") {
                    throw IllegalStateException("Partida no disponible")
                }
                
                if (game.joinerUid != null) {
                    throw IllegalStateException("Partida ya llena")
                }
                
                if (game.creatorUid == userId) {
                    throw IllegalStateException("No puedes unirte a tu propia partida")
                }
                
                // Actualizar partida
                transaction.update(gameRef, mapOf(
                    "joinerUid" to userId,
                    "playerO" to userId, // El que se une es O
                    "status" to GameStatus.PLAYING.value,
                    "updatedAt" to FieldValue.serverTimestamp()
                ))
            }.await()
            
            Log.d(TAG, "Unido exitosamente a partida $gameId")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error uniéndose a partida", e)
            Result.failure(e)
        }
    }
    
    /**
     * Realiza una jugada en la partida
     * Valida que sea el turno del jugador
     */
    suspend fun makeMove(gameId: String, position: Int): Result<Unit> {
        return try {
            val userId = getCurrentUserId() ?: return Result.failure(
                IllegalStateException("Usuario no autenticado")
            )
            
            if (position < 0 || position > 8) {
                return Result.failure(IllegalArgumentException("Posición inválida"))
            }
            
            val gameRef = firestore.collection(COLLECTION_GAMES).document(gameId)
            
            // Usar transacción para asegurar atomicidad
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(gameRef)
                val game = snapshot.toObject(OnlineGame::class.java)
                    ?: throw IllegalStateException("Partida no encontrada")
                
                // Validaciones
                if (game.status != "playing") {
                    throw IllegalStateException("La partida no está en curso")
                }
                
                val playerSymbol = game.getPlayerSymbol(userId)
                    ?: throw IllegalStateException("No eres parte de esta partida")
                
                if (game.currentTurnChar != playerSymbol) {
                    throw IllegalStateException("No es tu turno")
                }
                
                val boardArray = game.getBoardArray()
                if (boardArray[position] != ' ') {
                    throw IllegalStateException("Posición ya ocupada")
                }
                
                // Aplicar jugada
                boardArray[position] = playerSymbol
                val newBoard = String(boardArray)
                
                // Verificar ganador
                val winner = checkWinner(boardArray)
                val newStatus = if (winner != null || isBoardFull(boardArray)) {
                    "finished"
                } else {
                    "playing"
                }
                
                // Cambiar turno
                val nextTurn = if (playerSymbol == 'X') 'O' else 'X'
                
                // Actualizar documento
                val updates = mutableMapOf<String, Any>(
                    "board" to newBoard,
                    "currentTurn" to nextTurn.toString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                
                if (newStatus == "finished") {
                    updates["status"] = newStatus
                    if (winner != null) {
                        updates["winner"] = winner.value
                    } else {
                        updates["winner"] = GameResult.TIE.value
                    }
                }
                
                transaction.update(gameRef, updates)
            }.await()
            
            Log.d(TAG, "Jugada realizada en posición $position")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error realizando jugada", e)
            Result.failure(e)
        }
    }
    
    /**
     * Abandona o aborta una partida
     */
    suspend fun abortGame(gameId: String): Result<Unit> {
        return try {
            val userId = getCurrentUserId() ?: return Result.failure(
                IllegalStateException("Usuario no autenticado")
            )
            
            firestore.collection(COLLECTION_GAMES)
                .document(gameId)
                .update(
                    mapOf(
                        "status" to GameStatus.ABORTED.value,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            Log.d(TAG, "Partida $gameId abortada")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error abortando partida", e)
            Result.failure(e)
        }
    }
    
    /**
     * Observa las partidas disponibles en tiempo real (status = waiting)
     */
    fun observeAvailableGames(): Flow<List<OnlineGame>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_GAMES)
            .whereEqualTo("status", GameStatus.WAITING.value)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error observando partidas", error)
                    return@addSnapshotListener
                }
                
                val games = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        doc.toObject(OnlineGame::class.java)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parseando partida ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                
                trySend(games)
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Observa una partida específica en tiempo real
     */
    fun observeGame(gameId: String): Flow<OnlineGame?> = callbackFlow {
        Log.d(TAG, "Iniciando listener para gameId: $gameId")
        
        val listener = firestore.collection(COLLECTION_GAMES)
            .document(gameId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error observando partida $gameId: ${error.message}", error)
                    return@addSnapshotListener
                }
                
                Log.d(TAG, "Snapshot recibido para $gameId. Exists: ${snapshot?.exists()}")
                
                if (snapshot == null || !snapshot.exists()) {
                    Log.w(TAG, "Documento no existe aún para gameId: $gameId")
                    trySend(null)
                    return@addSnapshotListener
                }
                
                val game = try {
                    val gameObj = snapshot.toObject(OnlineGame::class.java)
                    Log.d(TAG, "Juego parseado correctamente: $gameObj")
                    gameObj
                } catch (e: Exception) {
                    Log.e(TAG, "Error parseando partida $gameId: ${e.message}", e)
                    Log.e(TAG, "Datos del snapshot: ${snapshot.data}")
                    null
                }
                
                trySend(game)
            }
        
        awaitClose { 
            Log.d(TAG, "Cerrando listener para gameId: $gameId")
            listener.remove() 
        }
    }
    
    /**
     * Obtiene una partida por ID (una sola vez, no en tiempo real)
     */
    suspend fun getGame(gameId: String): Result<OnlineGame?> {
        return try {
            val snapshot = firestore.collection(COLLECTION_GAMES)
                .document(gameId)
                .get()
                .await()
            
            val game = snapshot.toObject(OnlineGame::class.java)
            Result.success(game)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error obteniendo partida $gameId", e)
            Result.failure(e)
        }
    }
    
    /**
     * Elimina una partida (solo si está en waiting y eres el creador)
     */
    suspend fun deleteGame(gameId: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_GAMES)
                .document(gameId)
                .delete()
                .await()
            
            Log.d(TAG, "Partida $gameId eliminada")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error eliminando partida", e)
            Result.failure(e)
        }
    }
    
    // ========== Helpers para verificar ganador ==========
    
    private fun checkWinner(board: CharArray): GameResult? {
        val winPatterns = arrayOf(
            // Filas
            intArrayOf(0, 1, 2),
            intArrayOf(3, 4, 5),
            intArrayOf(6, 7, 8),
            // Columnas
            intArrayOf(0, 3, 6),
            intArrayOf(1, 4, 7),
            intArrayOf(2, 5, 8),
            // Diagonales
            intArrayOf(0, 4, 8),
            intArrayOf(2, 4, 6)
        )
        
        for (pattern in winPatterns) {
            val a = board[pattern[0]]
            val b = board[pattern[1]]
            val c = board[pattern[2]]
            
            if (a != ' ' && a == b && b == c) {
                return if (a == 'X') GameResult.X_WINS else GameResult.O_WINS
            }
        }
        
        return null
    }
    
    private fun isBoardFull(board: CharArray): Boolean {
        return board.all { it != ' ' }
    }
}
