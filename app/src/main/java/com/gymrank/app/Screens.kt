@file:OptIn(ExperimentalMaterial3Api::class)

package com.gymrank.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val card: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant

@Composable
fun HomeScreen(vm: GymViewModel, onCheckIn: () -> Unit) {
    val s = vm.state
    val lvl = Xp.level(s.xpTotal)
    val progress = ((s.xpTotal - Xp.start(lvl)).toFloat() / (Xp.end(lvl) - Xp.start(lvl))).coerceIn(0f, 1f)
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("GymRank", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(24.dp)) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                LevelRing(progress, lvl)
                Column {
                    Text("${s.xpTotal} XP", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${Xp.end(lvl) - s.xpTotal} XP para o nível ${lvl + 1}", color = muted, fontSize = 13.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("${s.streak}", "dias seguidos", Modifier.weight(1f))
            Stat("${s.xpWeek}", "XP na semana", Modifier.weight(1f))
            Stat("#${vm.position()}", "no lobby", Modifier.weight(1f))
        }
        val n = if (s.todayDate == java.time.LocalDate.now().toString()) s.todayCount else 0
        Text("Hoje: $n/${Xp.MAX_WORKOUTS} treinos", color = muted)
        Spacer(Modifier.weight(1f))
        Button(onClick = onCheckIn, modifier = Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(20.dp)) {
            Text("BATER PONTO", fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
    }
}

@Composable
fun LevelRing(progress: Float, level: Int) {
    val track = MaterialTheme.colorScheme.surface
    val arc = MaterialTheme.colorScheme.primary
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val st = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            val pad = 6.dp.toPx()
            val sz = Size(size.width - pad * 2, size.height - pad * 2)
            drawArc(track, 0f, 360f, false, Offset(pad, pad), sz, style = st)
            drawArc(arc, -90f, 360f * progress, false, Offset(pad, pad), sz, style = st)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("NÍVEL", fontSize = 10.sp, color = muted)
            Text("$level", fontSize = 28.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun Stat(value: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, color = muted)
        }
    }
}

@Composable
fun CheckInSheet(onDismiss: () -> Unit, onConfirm: (WType, Int, Intensity) -> Unit) {
    var t by remember { mutableStateOf(WType.Musculacao) }
    var m by remember { mutableFloatStateOf(45f) }
    var i by remember { mutableStateOf(Intensity.Moderado) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Registrar treino", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Tipo", color = muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WType.entries.forEach { FilterChip(selected = t == it, onClick = { t = it }, label = { Text(it.label) }) }
            }
            Text("Duração: ${m.toInt()} min", color = muted)
            Slider(value = m, onValueChange = { m = it }, valueRange = 10f..120f, steps = 21)
            Text("Intensidade", color = muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Intensity.entries.forEach { FilterChip(selected = i == it, onClick = { i = it }, label = { Text(it.label) }) }
            }
            Button(onClick = { onConfirm(t, m.toInt(), i) }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Confirmar") }
        }
    }
}

@Composable
fun RankingScreen(vm: GymViewModel) {
    var weekly by remember { mutableStateOf(true) }
    val rows = vm.board(weekly)
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(vm.lobby.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = weekly, onClick = { weekly = true }, label = { Text("Semana") })
            FilterChip(selected = !weekly, onClick = { weekly = false }, label = { Text("Geral") })
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(rows) { idx, r -> RankRow(idx + 1, r) }
        }
    }
}

@Composable
fun RankRow(pos: Int, r: Row) {
    val medal = listOf(Color(0xFFFFD54A), Color(0xFFC0C8D2), Color(0xFFE0A070)).getOrNull(pos - 1)
    val bg = if (r.me) MaterialTheme.colorScheme.primaryContainer else card
    Card(colors = CardDefaults.cardColors(containerColor = bg), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("$pos", Modifier.width(28.dp), fontWeight = FontWeight.Black, fontSize = 18.sp, color = medal ?: muted)
            Box(Modifier.size(38.dp).background(MaterialTheme.colorScheme.surface, CircleShape), contentAlignment = Alignment.Center) {
                Text(r.name.take(1), fontWeight = FontWeight.Bold)
            }
            Text(r.name, Modifier.weight(1f), fontWeight = if (r.me) FontWeight.Bold else FontWeight.Medium)
            Text("${r.xp} XP", fontWeight = FontWeight.Bold, color = if (r.me) Lime else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun LobbysScreen(vm: GymViewModel) {
    var dialog by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Lobbys", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { dialog = "create" }) { Text("Criar") }
            OutlinedButton(onClick = { dialog = "join" }) { Text("Entrar com código") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(vm.state.lobbies) { idx, l ->
                val on = idx == vm.state.active
                Card(Modifier.clickable { vm.setActive(idx) }, shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (on) MaterialTheme.colorScheme.primaryContainer else card)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(l.name, fontWeight = FontWeight.Bold)
                        Text("Código ${l.code} · ${l.bots.size + 1} membros", color = muted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
    dialog?.let { d ->
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(if (d == "create") "Novo lobby" else "Código de convite") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it.take(30) }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (text.isNotBlank()) { if (d == "create") vm.createLobby(text) else vm.joinLobby(text) }
                    dialog = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun ProfileScreen(vm: GymViewModel) {
    val s = vm.state
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Perfil", style = MaterialTheme.typo
