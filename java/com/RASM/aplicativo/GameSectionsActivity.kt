package com.RASM.aplicativo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class GameSectionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_sections)

        val sectionsContainer = findViewById<LinearLayout>(R.id.sectionsContainer)
        val gameSections = intent.getSerializableExtra("game_sections") as? ArrayList<GameSection>

        supportActionBar?.title = "Seções de Jogos"

        gameSections?.forEach { section ->
            if (section.games.isNotEmpty()) {
                val button = Button(this).apply {
                    text = section.title
                    setOnClickListener {
                        val intent = Intent(this@GameSectionsActivity, ChampionshipsActivity::class.java).apply {
                            putExtra("game_section", section)
                        }
                        startActivity(intent)
                    }
                }
                sectionsContainer.addView(button)
            }
        }
    }
}