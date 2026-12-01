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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * Atom-Werkstatt: Protonen, Neutronen und Elektronen einstellen; die Hülle zeigt die Schalen (2, 8, 8, …), darunter das Periodensystem der ersten 20 Elemente.
 * Alle Zahlen kommen aus [Atom].
 */
private val ProtonRed = Color(0xFFE5484D)
private val NeutronGray = Color(0xFFA9AEBB)
private val ElectronBlue = Color(0xFF4DB3FF)
private val BoardA = Color(0xFF0B0820)

@Composable
fun AtomLab(s: AtomSetup, free: Boolean, onGoal: () -> Unit) {
    val sfx = LocalSfx.current; val tm = rememberTextMeasurer()
    var p by remember { mutableIntStateOf(s.p) }
    var nRaw by remember { mutableIntStateOf(s.n) }
    var eRaw by remember { mutableIntStateOf(s.e) }
    val editP = s.adjustP || free; val editN = s.adjustN || free; val editE = s.adjustE || free
    val el = Atom.element(p)
    // Wer nichts verstellen darf, folgt dem Element: neutral, häufigstes Isotop
    val e = if (editE) eRaw else p
    val n = if (!editN && s.mode == AtomMode.PERIODIC && el != null) el.mostCommonMass - p else nRaw
    val charge = Atom.charge(p, e); val mass = Atom.massNumber(p, n)
    val shells = Atom.shells(e)
    val hit = when (s.mode) {
        AtomMode.BUILD -> p == s.targetP && n == s.targetN && e == p
        AtomMode.ION -> charge == s.targetCharge
        AtomMode.PERIODIC -> el != null && el.group == s.targetGroup && el.period == s.targetPeriod && e == p
    }
    LaunchedEffect(hit) { if (hit) sfx?.play(Sound.STAR) }
    GoalWhen(!free && hit, onGoal)
    val phase = rememberAtomPhase()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(230.dp).testTag("atom")) {
            val w = size.width; val h = size.height
            drawRoundRect(BoardA, Offset.Zero, size, CornerRadius(22f * density))
            val cx = w * 0.5f; val cy = h * 0.5f; val maxR = min(w, h) * 0.46f
            // Schalen
            val rings = max(shells.size, 1)
            for (i in 0 until 4) drawCircle(Color(if (i < rings) 0x44FFFFFF else 0x14FFFFFF), maxR * (i + 1) / 4f, Offset(cx, cy), style = Stroke(1.5f * density))
            // Elektronen auf den Schalen
            shells.forEachIndexed { i, count ->
                val r = maxR * (i + 1) / 4f
                for (k in 0 until count) { val a = 2 * PI * (k.toDouble() / count) + phase * (1.0 - i * 0.18) * 0.6
                    drawCircle(ElectronBlue, 5f * density, Offset(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat())) }
            }
            // Kern: Protonen (rot) und Neutronen (grau) auf einer Spirale
            val total = p + n; val dot = 5.2f * density; val spread = dot * 1.35f
            var protonsLeft = p; var neutronsLeft = n
            for (k in 0 until total) { val rr = spread * sqrt(k.toFloat()) * 0.95f; val a = k * 2.399963f
                val isProton = if (k % 2 == 0) protonsLeft > 0 else neutronsLeft <= 0
                if (isProton) protonsLeft-- else neutronsLeft--
                drawCircle(if (isProton) ProtonRed else NeutronGray, dot, Offset(cx + rr * cos(a), cy + rr * sin(a))) }
            label(tm, Atom.ionLabel(el?.symbol ?: "?", charge), Offset(w * 0.12f, h * 0.14f), 24.sp, if (hit) E.Green else E.Sun, true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Readout("Element", el?.let { "${it.name}" } ?: "–", E.Sun, Modifier.weight(1.4f))
            Readout("Massenzahl A", "$mass", E.Orange, Modifier.weight(1f))
            Readout("Ladung", if (charge > 0) "+$charge" else "$charge", if (charge == 0) E.Mint else E.Pink, Modifier.weight(1f))
        }
        when (s.mode) {
            AtomMode.BUILD -> Text("🎯 Ziel: neutrales Atom mit ${s.targetP} Protonen und ${s.targetN} Neutronen", color = E.Sun, fontSize = 13.sp)
            AtomMode.ION -> Text("🎯 Ziel: ${Atom.ionLabel(Atom.element(s.p)?.symbol ?: "?", s.targetCharge ?: 0)} – Ladung ${if ((s.targetCharge ?: 0) > 0) "+" else ""}${s.targetCharge}", color = E.Sun, fontSize = 13.sp)
            AtomMode.PERIODIC -> Text("🎯 Ziel: Gruppe ${s.targetGroup}${Atom.groupName(s.targetGroup ?: 0)?.let { " ($it)" } ?: ""}, Periode ${s.targetPeriod}", color = E.Sun, fontSize = 13.sp)
        }
        // Periodensystem der ersten 20 Elemente
        Canvas(Modifier.fillMaxWidth().height(96.dp).testTag("periodensystem")) {
            val w = size.width; val cellW = w / 18f; val cellH = size.height / 4f
            for (z in Atom.ELEMENTS) {
                val x = (z.group - 1) * cellW; val y = (z.period - 1) * cellH; val on = z.z == p
                drawRoundRect(if (on) E.Sun else Color(0xFF1B1747), Offset(x + 1.5f * density, y + 1.5f * density), Size(cellW - 3f * density, cellH - 3f * density), CornerRadius(4f * density))
                label(tm, z.symbol, Offset(x + cellW / 2, y + cellH / 2), 9.sp, if (on) Color.Black else E.Text, on)
            }
        }
        if (editP) ValueSlider("🔴 Protonen", (p - 1).toFloat(), 0f..19f, "$p", { p = roundI(it) + 1 }, 18, ProtonRed, Modifier.testTag("protonen"))
        if (editN) ValueSlider("⚪ Neutronen", nRaw.toFloat(), 0f..25f, "$n", { nRaw = roundI(it) }, 24, NeutronGray, Modifier.testTag("neutronen"))
        if (editE) ValueSlider("🔵 Elektronen", eRaw.toFloat(), 0f..22f, "$e", { eRaw = roundI(it) }, 21, ElectronBlue, Modifier.testTag("elektronen"))
        Text("Massenzahl: A = Z + N = $p + $n = $mass", color = E.Text, fontSize = 13.sp, modifier = Modifier.testTag("rechnung"))
        Text("Ladung = Protonen − Elektronen = $p − $e = ${if (charge > 0) "+$charge" else "$charge"}", color = E.Text, fontSize = 13.sp)
        Text("Schalen: ${shells.joinToString(" + ")} = $e Elektronen" + (el?.let { " · Periode ${it.period}, Gruppe ${it.group}${Atom.groupName(it.group)?.let { g -> " ($g)" } ?: ""} · Außenelektronen: ${Atom.outerElectrons(e)}" } ?: ""), color = E.Text, fontSize = 13.sp)
        if (!free) Text(if (hit) "🎯 Geschafft!" else when (s.mode) { AtomMode.BUILD -> "Noch nicht ganz – Protonen, Neutronen und Elektronen prüfen."; AtomMode.ION -> "Noch nicht ganz – Elektronen abgeben oder aufnehmen."; AtomMode.PERIODIC -> "Such die Stelle im Periodensystem: Zeile = Schalen, Spalte = Gruppe." }, color = if (hit) E.Green else E.Muted, fontSize = 13.sp)
        if (free) Panel(border = E.Sun) {
            Text("Eigene Werte", fontWeight = FontWeight.Bold, color = E.Sun)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField("Protonen", "", 1.0, 20.0, p.toDouble(), { p = it.toInt() }, Modifier.weight(1f))
                NumberField("Neutronen", "", 0.0, 30.0, nRaw.toDouble(), { nRaw = it.toInt() }, Modifier.weight(1f))
                NumberField("Elektronen", "", 0.0, 25.0, eRaw.toDouble(), { eRaw = it.toInt() }, Modifier.weight(1f))
            }
        }
    }
}

/** Gleichmäßig laufender Winkel für die kreisenden Elektronen */
@Composable
private fun rememberAtomPhase(): Double {
    var phase by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(Unit) { var last = 0L; while (true) withFrameNanos { t -> if (last != 0L) phase = (phase + (t - last) / 1e9 * 0.8) % (2 * PI * 100); last = t } }
    return phase
}
