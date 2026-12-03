package de.experimentopia.app.ui.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.experimentopia.app.ui.common.*
import de.experimentopia.app.ui.fx.*
import de.experimentopia.app.ui.theme.E
import de.experimentopia.core.model.*
import kotlin.math.max
import kotlin.math.min

/*
 * Strahlungs-Labor: Zerfall (Halbwertszeit), Abschirmung (Halbwertsdicke) und Abstand.
 * Alle Zahlen kommen aus [Radio]; unter dem Gerät steht die Rechnung mit den eingestellten Werten.
 */
private val Board4 = Color(0xFF0B0820)
private val Glow = Color(0xFF7CFF6B)
private fun num(v: Double, d: Int = 1) = Fmt.num(v, d)

@Composable
fun RadioLab(s: RadioSetup, free: Boolean, onGoal: () -> Unit) {
    val sfx = LocalSfx.current; val tm = rememberTextMeasurer()
    var mode by remember { mutableStateOf(s.mode) }
    var iso by remember { mutableStateOf(s.isotope) }
    var t by remember { mutableDoubleStateOf(0.0) }
    var mat by remember { mutableStateOf(s.material) }
    var thick by remember { mutableDoubleStateOf(0.0) }
    var dist by remember { mutableDoubleStateOf(1.0) }
    val frac = when (mode) { RadioMode.DECAY -> Radio.remaining(t, iso.halfLife); RadioMode.SHIELD -> Radio.transmitted(thick, mat.halfThicknessCm); RadioMode.DISTANCE -> Radio.atDistance(dist) }
    val target = s.targetPercent
    val hit = target != null && when (mode) { RadioMode.DECAY -> RadioUi.hit(frac * 100, target); else -> frac * 100 <= target + 1e-9 }
    LaunchedEffect(hit) { if (hit) sfx?.play(Sound.STAR) }
    GoalWhen(!free && hit, onGoal)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (free) ChipRow(RadioMode.entries, mode, { when (it) { RadioMode.DECAY -> "⏳ Zerfall"; RadioMode.SHIELD -> "🛡️ Abschirmung"; RadioMode.DISTANCE -> "📏 Abstand" } }, { mode = it }, Modifier.testTag("modus"), color = E.Pink)
        Canvas(Modifier.fillMaxWidth().height(200.dp).testTag("strahlung")) {
            val w = size.width; val h = size.height
            drawRoundRect(Board4, Offset.Zero, size, CornerRadius(22f * density))
            when (mode) {
                RadioMode.DECAY -> {
                    // 100 Kerne: übrige leuchten grün, zerfallene sind grau
                    val left = (frac * 100).let { kotlin.math.round(it).toInt() }.coerceIn(0, 100)
                    val cell = min(w * 0.8f, h * 0.86f) / 10f; val x0 = (w - cell * 10) / 2f; val y0 = (h - cell * 10) / 2f
                    for (i in 0 until 100) { val cx = x0 + (i % 10 + 0.5f) * cell; val cy = y0 + (i / 10 + 0.5f) * cell
                        drawCircle(if (i < left) Glow else Color(0xFF3B3470), cell * 0.36f, Offset(cx, cy)) }
                }
                RadioMode.SHIELD -> {
                    val wallW = (thick / 30.0).toFloat() * w * 0.34f; val wx = w * 0.4f
                    label(tm, "☢️", Offset(w * 0.12f, h * 0.5f), 36.sp)
                    drawRect(Color(0xFF8F95A8), Offset(wx, h * 0.12f), Size(max(wallW, 2f * density), h * 0.76f))
                    // Strahlen: vorn volle Stärke, hinten gemäß Durchlass
                    for (k in 0 until 5) { val y = h * (0.22f + 0.14f * k)
                        drawLine(Glow, Offset(w * 0.2f, y), Offset(wx, y), 3f * density)
                        drawLine(Glow.copy(alpha = frac.toFloat().coerceIn(0.03f, 1f)), Offset(wx + wallW, y), Offset(w * 0.8f, y), 3f * density) }
                    label(tm, "${mat.name} ${num(thick, 1)} cm", Offset(wx + wallW / 2, h * 0.94f), 11.sp, E.Sun, true)
                    label(tm, "📟 ${num(frac * 100, 1)} %", Offset(w * 0.9f, h * 0.5f), 14.sp, if (hit) E.Green else E.Mint, true)
                }
                RadioMode.DISTANCE -> {
                    val sx = w * 0.1f; val cy = h * 0.5f; val px = sx + ((dist - 1.0) / 11.0).toFloat() * w * 0.74f
                    label(tm, "☢️", Offset(sx, cy), 34.sp)
                    for (k in 1..6) drawCircle(Glow.copy(alpha = (0.5f / k)), 18f * density * k, Offset(sx, cy), style = Stroke(1.5f * density))
                    label(tm, "📟", Offset(px, cy), 28.sp)
                    label(tm, "${num(dist, 1)} m · ${num(frac * 100, 1)} %", Offset(px, h * 0.85f), 13.sp, if (hit) E.Green else E.Mint, true)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when (mode) {
                RadioMode.DECAY -> { Readout("Zeit", "${num(t, 0)} ${iso.unit}", E.Sky, Modifier.weight(1f)); Readout("Halbwertszeiten", num(Radio.halfLives(t, iso.halfLife), 2), E.Sun, Modifier.weight(1f)) }
                RadioMode.SHIELD -> { Readout("Dicke", Fmt.unit(thick, "cm", 1), E.Sky, Modifier.weight(1f)); Readout("Halbwertsdicke", Fmt.unit(mat.halfThicknessCm, "cm", 1), E.Sun, Modifier.weight(1f)) }
                RadioMode.DISTANCE -> { Readout("Abstand", Fmt.unit(dist, "m", 1), E.Sky, Modifier.weight(1f)); Readout("Quadrat", num(dist * dist, 2), E.Sun, Modifier.weight(1f)) }
            }
            Readout(if (mode == RadioMode.DECAY) "Übrig" else "Ankommend", Fmt.unit(frac * 100, "%", 1), E.Mint, Modifier.weight(1f))
        }
        if (target != null) Text(when (mode) { RadioMode.DECAY -> "🎯 Ziel: ${num(target, 2)} % übrig (± 3 %)"; else -> "🎯 Ziel: höchstens ${num(target, 2)} % kommen an" }, color = E.Sun, fontSize = 13.sp)
        when (mode) {
            RadioMode.DECAY -> { if (free) ChipRow(Radio.ISOTOPES, iso, { "${it.symbol} ${it.name}" }, { iso = it; t = 0.0 }, Modifier.testTag("isotop"), color = E.Sky)
                val idx = iso.steps.indexOfFirst { kotlin.math.abs(it - t) < 1e-9 }.coerceAtLeast(0)
                ValueSlider("⏳ Zeit (${iso.unit})", idx.toFloat(), 0f..(iso.steps.size - 1).toFloat(), "${num(t, 0)} ${iso.unit}", { t = iso.steps[roundI(it).coerceIn(iso.steps.indices)] }, iso.steps.size - 2, E.Sky, Modifier.testTag("zeit")) }
            RadioMode.SHIELD -> { if (free) ChipRow(Radio.MATERIALS, mat, { "${it.emoji} ${it.name}" }, { mat = it }, Modifier.testTag("material"), color = E.Sky)
                val idx = RadioUi.THICKNESSES.indexOfFirst { kotlin.math.abs(it - thick) < 1e-9 }.coerceAtLeast(0)
                ValueSlider("🧱 Dicke", idx.toFloat(), 0f..(RadioUi.THICKNESSES.size - 1).toFloat(), "${num(thick, 1)} cm", { thick = RadioUi.THICKNESSES[roundI(it).coerceIn(RadioUi.THICKNESSES.indices)] }, RadioUi.THICKNESSES.size - 2, E.Sky, Modifier.testTag("dicke")) }
            RadioMode.DISTANCE -> { val idx = RadioUi.DISTANCES.indexOfFirst { kotlin.math.abs(it - dist) < 1e-9 }.coerceAtLeast(0)
                ValueSlider("📏 Abstand", idx.toFloat(), 0f..(RadioUi.DISTANCES.size - 1).toFloat(), "${num(dist, 1)} m", { dist = RadioUi.DISTANCES[roundI(it).coerceIn(RadioUi.DISTANCES.indices)] }, RadioUi.DISTANCES.size - 2, E.Sky, Modifier.testTag("abstand")) }
        }
        Text(when (mode) {
            RadioMode.DECAY -> "Zerfallsgesetz: N ÷ N₀ = (1 ÷ 2)^(t ÷ T) = (1 ÷ 2)^(${num(t, 0)} ÷ ${num(iso.halfLife, 0)}) = ${num(frac * 100, 2)} %"
            RadioMode.SHIELD -> "Abschirmung: I ÷ I₀ = (1 ÷ 2)^(d ÷ D) = (1 ÷ 2)^(${num(thick, 1)} ÷ ${num(mat.halfThicknessCm, 1)}) = ${num(frac * 100, 2)} %"
            RadioMode.DISTANCE -> "Abstandsgesetz: I ÷ I₀ = (r₀ ÷ r)² = (1 ÷ ${num(dist, 1)})² = ${num(frac * 100, 2)} %"
        }, color = E.Text, fontSize = 13.sp, modifier = Modifier.testTag("rechnung"))
        if (!free && target != null) Text(if (hit) "🎯 Geschafft!" else when (mode) { RadioMode.DECAY -> "Noch nicht ganz – Zeit verändern."; RadioMode.SHIELD -> "Noch zu viel Strahlung – dicker abschirmen."; RadioMode.DISTANCE -> "Noch zu nah – weiter weg." }, color = if (hit) E.Green else E.Muted, fontSize = 13.sp)
        if (free) Panel(border = E.Sun) {
            Text("Eigene Werte", fontWeight = FontWeight.Bold, color = E.Sun)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (mode) {
                    RadioMode.DECAY -> NumberField("Zeit", iso.unit, 0.0, iso.halfLife * 20, t, { t = it }, Modifier.weight(1f))
                    RadioMode.SHIELD -> NumberField("Dicke", "cm", 0.0, 200.0, thick, { thick = it }, Modifier.weight(1f))
                    RadioMode.DISTANCE -> NumberField("Abstand", "m", 1.0, 100.0, dist, { dist = it }, Modifier.weight(1f))
                }
            }
        }
    }
}
