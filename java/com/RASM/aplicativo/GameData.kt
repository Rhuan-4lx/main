package com.RASM.aplicativo

import java.io.Serializable

sealed class Game : Serializable

data class DailyGame(
    val date: String,
    val time: String,
    val game: String,
    val transmission: String
) : Game()

data class ChampionshipGame(
    val time: String,
    val championship: String,
    val game: String,
    val transmission: String
) : Game()

data class GameSection(
    val title: String,
    val games: List<Game>
) : Serializable
