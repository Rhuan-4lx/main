package com.RASM.aplicativo

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChampionshipsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_championships)

        val championshipsContainer = findViewById<LinearLayout>(R.id.championshipsContainer)
        val section = intent.getSerializableExtra("game_section") as? GameSection

        if (section == null) {
            finish() // Can't do anything without a section
            return
        }

        supportActionBar?.title = section.title

        // Group games by championship
        val gamesByChampionship = section.games.groupBy {
            when (it) {
                is ChampionshipGame -> it.championship
                is DailyGame -> "Jogos do Dia"
            }
        }

        // Create a button for each championship
        gamesByChampionship.forEach { (championship, games) ->
            val button = Button(this).apply {
                text = championship
                setOnClickListener {
                    showGamesPopup(championship, games)
                }
            }
            championshipsContainer.addView(button)
        }
    }

    private fun showGamesPopup(championship: String, games: List<Game>) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(championship)

        val inflater = LayoutInflater.from(this)
        val dialogView = inflater.inflate(R.layout.dialog_games, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.gamesRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = GamesAdapter(games)
        recyclerView.adapter = adapter

        builder.setView(dialogView)
        builder.setPositiveButton("Fechar") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }
}