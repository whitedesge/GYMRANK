package com.gymrank.app

import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class WType(val label: String, val weight: Double) {
    Musculacao("Musculação", 1.0), Cardio("Cardio", 0.8), Esportes("Esportes", 1.2)
}

enum class Intensity(val label: String, val factor: Double) {
    Leve("Leve", 0.8), Moderado("Moderado", 1.0), Intenso("Intenso", 1.3)
}

data class Workout(val type: WType, val minutes: Int, val intensity: Intensity, val xp: Int, val date: String)
data class Lobby(val name: String, val code: String, val bots: List<Pair<String, Int>>)
data class Row(val name: String, val xp: Int, val me: Boolean)

data class AppState(
    val xpTotal: Int = 0, val xpWeek: Int = 0, val streak: Int = 0,
    val lastDate: String = "", val todayDate: String = "", val todayCount: Int = 0, val todayXp: Int = 0,
    val workouts: List<Workout> = emptyList(), val active: Int = 0,
    val lobbies: List<Lobby> = listOf(
        Lobby("Galera da Academia", "GYM123", listOf("Lucas" to 420, "Marina" to 510, "Pedro" to 230, "Ana" to 680))
    )
)

object Xp {
    const val MIN_MINUTES = 20
    const val MAX_PER_DAY = 300
    const val MAX_WORKOUTS = 2
    fun calc(t: WType, min: Int, i: Intensity, streak: Int): Int {
        val bonus = 1.0 + minOf(0.5, 0.05 * (streak - 1))
        return ((50 + min * t.weight) * i.factor * bonus).roundToInt()
    }
    fun level(xp: Int) = floor(sqrt(xp / 100.0)).toInt() + 1
    fun start(l: Int) = 100 * (l - 1) * (l - 1)
    fun end(l: Int) = 100 * l * l
}
