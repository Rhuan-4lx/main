package com.RASM.aplicativo

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

private const val VIEW_TYPE_HEADER = 0
private const val VIEW_TYPE_GAME = 1

class GamesAdapter(games: List<Game>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    init {
        val groupedGames = games.groupBy {
            when (it) {
                is ChampionshipGame -> it.championship
                is DailyGame -> "Jogos do Dia" // Default group for DailyGames
            }
        }
        groupedGames.forEach { (championship, gameList) ->
            items.add(championship)
            items.addAll(gameList)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) {
            VIEW_TYPE_HEADER
        } else {
            VIEW_TYPE_GAME
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_game, parent, false)
            GameViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is HeaderViewHolder && item is String) {
            holder.bind(item)
        } else if (holder is GameViewHolder && item is Game) {
            holder.bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val headerTitle: TextView = itemView.findViewById(R.id.header_title)
        fun bind(title: String) {
            headerTitle.text = title
        }
    }

    class GameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val gameDate: TextView = itemView.findViewById(R.id.gameDate)
        private val gameTime: TextView = itemView.findViewById(R.id.gameTime)
        private val gameName: TextView = itemView.findViewById(R.id.gameName)
        private val gameTransmission: TextView = itemView.findViewById(R.id.gameTransmission)

        fun bind(game: Game) {
            when (game) {
                is DailyGame -> {
                    gameDate.visibility = View.VISIBLE
                    gameDate.text = "Data: ${game.date}"
                    gameTime.text = "Horário: ${game.time}"
                    gameName.text = "Jogo: ${game.game}"
                    gameTransmission.text = "Transmissão: ${game.transmission}"
                }
                is ChampionshipGame -> {
                    // For championship games, we hide the "Campeonato" text view as it is now in the header
                    gameDate.visibility = View.GONE
                    gameTime.text = "Horário: ${game.time}"
                    gameName.text = "Jogo: ${game.game}"
                    gameTransmission.text = "Transmissão: ${game.transmission}"
                }
            }
        }
    }
}