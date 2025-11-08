package com.glondonot.tictactoe.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.glondonot.tictactoe.R
import com.glondonot.tictactoe.models.OnlineGame
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter para mostrar la lista de partidas disponibles
 */
class GamesAdapter(
    private val onJoinClick: (OnlineGame) -> Unit
) : ListAdapter<OnlineGame, GamesAdapter.GameViewHolder>(GameDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game, parent, false)
        return GameViewHolder(view, onJoinClick)
    }
    
    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class GameViewHolder(
        itemView: View,
        private val onJoinClick: (OnlineGame) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val gameIdText: TextView = itemView.findViewById(R.id.game_id_text)
        private val creatorText: TextView = itemView.findViewById(R.id.creator_text)
        private val statusText: TextView = itemView.findViewById(R.id.status_text)
        private val btnJoin: MaterialButton = itemView.findViewById(R.id.btn_join)
        
        private var currentGame: OnlineGame? = null
        
        init {
            btnJoin.setOnClickListener {
                currentGame?.let { game ->
                    onJoinClick(game)
                }
            }
        }
        
        fun bind(game: OnlineGame) {
            currentGame = game
            
            // Mostrar ID corto del juego
            gameIdText.text = "Game #${game.gameId.takeLast(6)}"
            
            // Mostrar UID corto del creador
            creatorText.text = itemView.context.getString(
                R.string.created_by
            ) + " ${game.creatorUid.take(8)}..."
            
            // Mostrar status
            statusText.text = itemView.context.getString(R.string.waiting_for_opponent)
            
            // Formatear tiempo de creación si está disponible
            game.createdAt?.let { timestamp ->
                val timeAgo = getTimeAgo(timestamp.toDate())
                statusText.text = "${itemView.context.getString(R.string.waiting_for_opponent)} ($timeAgo)"
            }
        }
        
        private fun getTimeAgo(date: Date): String {
            val now = Date()
            val diff = now.time - date.time
            
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24
            
            return when {
                days > 0 -> "${days}d ago"
                hours > 0 -> "${hours}h ago"
                minutes > 0 -> "${minutes}m ago"
                else -> "Just now"
            }
        }
    }
    
    class GameDiffCallback : DiffUtil.ItemCallback<OnlineGame>() {
        override fun areItemsTheSame(oldItem: OnlineGame, newItem: OnlineGame): Boolean {
            return oldItem.gameId == newItem.gameId
        }
        
        override fun areContentsTheSame(oldItem: OnlineGame, newItem: OnlineGame): Boolean {
            return oldItem == newItem
        }
    }
}
