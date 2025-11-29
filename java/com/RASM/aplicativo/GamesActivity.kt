package com.RASM.aplicativo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*

class GamesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.RASM.aplicativo.R.layout.activity_games)

        recyclerView = findViewById(com.RASM.aplicativo.R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val gameSection = intent.getSerializableExtra("game_section") as? GameSection

        if (gameSection != null) {
            // Display a specific game section
            supportActionBar?.title = gameSection.title
            val adapter = GamesAdapter(gameSection.games)
            recyclerView.adapter = adapter
        } else {
            // Fetch all game sections and show them as buttons in GameSectionsActivity
            fetchGameSectionsAndLaunchSelector()
        }
    }

    private fun fetchGameSectionsAndLaunchSelector() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("GamesActivity", "Attempting to connect to URL...")
                val document = Jsoup.connect("https://trivela.com.br/onde-assistir/futebol-ao-vivo-os-jogos-de-hoje-na-tv/").get()
                Log.d("GamesActivity", "Successfully connected and fetched document.")

                val gameSections = mutableListOf<GameSection>()

                val contentElements = document.select("body .entry-content > *") // Select direct children of .entry-content

                var currentTitle: String? = null
                var currentGames = mutableListOf<Game>()

                for (element in contentElements) {
                    if (element.tagName().startsWith("h") && element.tagName().length == 2 && element.tagName()[0] == 'h') { // h2, h3, etc.
                        if (currentTitle != null && currentGames.isNotEmpty()) {
                            gameSections.add(GameSection(currentTitle, currentGames))
                        }
                        currentTitle = element.text().trim()
                        currentGames = mutableListOf()
                    } else if (element.tagName() == "figure" && element.select("table").isNotEmpty()) {
                        val table = element.select("table").first() // Get the first table within the figure
                        table?.let {
                            val headers = it.select("thead th").map { header -> header.text().trim() }
                            val rows = it.select("tbody tr")

                            for (row in rows) {
                                val cols = row.select("td")
                                if (headers.contains("Data") && cols.size >= 4) {
                                    // DailyGame table
                                    val date = cols[0].text()
                                    val time = cols[1].text()
                                    val game = cols[2].text()
                                    val transmission = cols[3].text()
                                    currentGames.add(DailyGame(date, time, game, transmission))
                                } else if (headers.contains("Campeonato") && cols.size >= 4) {
                                    // ChampionshipGame table
                                    val time = cols[0].text()
                                    val championship = cols[1].text()
                                    val game = cols[2].text()
                                    val transmission = cols[3].text()
                                    currentGames.add(ChampionshipGame(time, championship, game, transmission))
                                }
                            }
                        }
                    }
                }

                // Add the last section if any
                if (currentTitle != null && currentGames.isNotEmpty()) {
                    gameSections.add(GameSection(currentTitle, currentGames))
                }

                runOnUiThread {
                    Log.d("GamesActivity", "Found ${gameSections.size} game sections.")
                    if (gameSections.isNotEmpty()) {
                        val intent = Intent(this@GamesActivity, GameSectionsActivity::class.java)
                        intent.putExtra("game_sections", ArrayList(gameSections))
                        startActivity(intent)
                        finish() // Finish this activity so the user doesn't come back to a blank screen
                    } else {
                        Toast.makeText(this@GamesActivity, "Nenhuma seção de jogos encontrada.", Toast.LENGTH_LONG).show()
                    }
                }

            } catch (e: Exception) {
                Log.e("GamesActivity", "Error fetching game data: ", e)
                runOnUiThread {
                    Toast.makeText(this@GamesActivity, "Falha ao carregar dados dos jogos: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun filterFutureGames(games: List<Game>): List<Game> {
        val filteredGames = mutableListOf<Game>()
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        Log.d("GamesActivity", "Filtering games starting from: ${today.time}")

        for (game in games) {
            if (game is DailyGame) {
                Log.d("GamesActivity", "Found DailyGame with date: ${game.date}")
                try {
                    val gameDate = parseDate(game.date)
                    if (gameDate != null) {
                        Log.d("GamesActivity", "Parsed game date: ${gameDate.time}")
                        if (!gameDate.before(today)) {
                            filteredGames.add(game)
                            Log.d("GamesActivity", "Game ADDED: ${game.game}")
                        } else {
                            Log.d("GamesActivity", "Game SKIPPED (before today): ${game.game}")
                        }
                    } else {
                        Log.d("GamesActivity", "Game SKIPPED (date parsing failed): ${game.game}")
                    }
                } catch (e: Exception) {
                    Log.e("GamesActivity", "Error parsing date for DailyGame: ${game.date}", e)
                }
            } else {
                filteredGames.add(game)
                if (game is ChampionshipGame) {
                    Log.d("GamesActivity", "ChampionshipGame ADDED (no date filter): ${game.game}")
                }
            }
        }
        return filteredGames
    }

    private fun parseDate(dateString: String): Calendar? {
        Log.d("GamesActivity", "Attempting to parse date: '$dateString'")
        // Expected date format from the website is "dd/MM/yyyy" or "dd/MM"
        val calendar = Calendar.getInstance()
        val todayYear = calendar.get(Calendar.YEAR)

        try {
            val formatter = if (dateString.contains("/") && dateString.length <= 5) { // dd/MM
                SimpleDateFormat("dd/MM", Locale("pt", "BR"))
            } else if (dateString.contains("/")) { // dd/MM/yyyy
                SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
            } else {
                Log.d("GamesActivity", "Unrecognized date format: '$dateString'")
                return null // Unrecognized format
            }
            formatter.isLenient = false
            val parsedDate = formatter.parse(dateString)
            if (parsedDate != null) {
                calendar.time = parsedDate
                if (dateString.length <= 5) { // If year was not present, set to current year
                    calendar.set(Calendar.YEAR, todayYear)
                }
                Log.d("GamesActivity", "Successfully parsed '$dateString' to: ${calendar.time}")
                return calendar
            }
        } catch (e: Exception) {
            Log.e("GamesActivity", "Failed to parse date: '$dateString'", e)
        }
        return null
    }
}