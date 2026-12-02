package com.gymrank.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class GymViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("gymrank", 0)
    var state by mutableStateOf(load())
        private set

    val lobby: Lobby get() = state.lobbies[state.active]

    fun board(weekly: Boolean): List<Row> =
        (lobby.bots.map { Row(it.first, if (weekly) it.second else it.second * 3, false) } +
            Row("Você", if (weekly) state.xpWeek else state.xpTotal, true)).sortedByDescending { it.xp }

    fun position() = board(true).indexOfFirst { it.me } + 1

    fun checkIn(t: WType, min: Int, i: Intensity): String {
        val s = state
        val today = LocalDate.now().toString()
        val sameDay = s.todayDate == today
        val n = if (sameDay) s.todayCount else 0
        val dayXp = if (sameDay) s.todayXp else 0
        if (min < Xp.MIN_MINUTES) return "Mínimo de ${Xp.MIN_MINUTES} min para pontuar"
        if (n >= Xp.MAX_WORKOUTS) return "Limite de ${Xp.MAX_WORKOUTS} treinos por dia"
        if (dayXp >= Xp.MAX_PER_DAY) return "Teto diário de XP atingido"
        val streak = when (s.lastDate) {
            today -> s.streak
            LocalDate.now().minusDays(1).toString() -> s.streak + 1
            else -> 1
        }
        val xp = minOf(Xp.calc(t, min, i, streak), Xp.MAX_PER_DAY - dayXp)
        state = s.copy(
            xpTotal = s.xpTotal + xp, xpWeek = s.xpWeek + xp, streak = streak, lastDate = today,
            todayDate = today, todayCount = n + 1, todayXp = dayXp + xp,
            workouts = listOf(Workout(t, min, i, xp, today)) + s.workouts
        )
        save()
        return "+$xp XP — ponto batido!"
    }

    fun setActive(i: Int) { state = state.copy(active = i); save() }

    fun createLobby(name: String) {
        val code = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        addLobby(Lobby(name.trim(), code, emptyList()))
    }

    fun joinLobby(code: String) {
        val c = code.trim().uppercase()
        val idx = state.lobbies.indexOfFirst { it.code == c }
        if (idx >= 0) setActive(idx)
        else addLobby(Lobby("Lobby $c", c, listOf("Rafa" to 300, "Bia" to 150, "Caio" to 90)))
    }

    private fun addLobby(l: Lobby) {
        state = state.copy(lobbies = state.lobbies + l, active = state.lobbies.size); save()
    }

    fun resetWeek() { state = state.copy(xpWeek = 0); save() }
    fun resetAll() { state = AppState(); save() }

    private fun save() { prefs.edit().putString("s", toJson(state).toString()).apply() }

    private fun load(): AppState {
        val raw = prefs.getString("s", null) ?: return AppState()
        return try { parse(JSONObject(raw)) } catch (e: Exception) { AppState() }
    }

    private fun toJson(s: AppState) = JSONObject().apply {
        put("xt", s.xpTotal); put("xw", s.xpWeek); put("st", s.streak); put("ld", s.lastDate)
        put("td", s.todayDate); put("tc", s.todayCount); put("tx", s.todayXp); put("ac", s.active)
        put("w", JSONArray(s.workouts.map {
            JSONObject().put("t", it.type.name).put("m", it.minutes).put("i", it.intensity.name).put("x", it.xp).put("d", it.date)
        }))
        put("l", JSONArray(s.lobbies.map { l ->
            JSONObject().put("n", l.name).put("c", l.code)
                .put("m", JSONArray(l.bots.map { JSONObject().put("n", it.first).put("x", it.second) }))
        }))
    }

    private fun parse(j: JSONObject): AppState {
        val w = j.getJSONArray("w")
        val l = j.getJSONArray("l")
        return AppState(
            xpTotal = j.getInt("xt"), xpWeek = j.getInt("xw"), streak = j.getInt("st"), lastDate = j.getString("ld"),
            todayDate = j.getString("td"), todayCount = j.getInt("tc"), todayXp = j.getInt("tx"), active = j.getInt("ac"),
            workouts = (0 until w.length()).map {
                val o = w.getJSONObject(it)
                Workout(WType.valueOf(o.getString("t")), o.getInt("m"), Intensity.valueOf(o.getString("i")), o.getInt("x"), o.getString("d"))
            },
            lobbies = (0 until l.length()).map {
                val o = l.getJSONObject(it)
                val m = o.getJSONArray("m")
                Lobby(o.getString("n"), o.getString("c"), (0 until m.length()).map { k ->
                    val p = m.getJSONObject(k); p.getString("n") to p.getInt("x")
                })
            }
        )
    }
}
