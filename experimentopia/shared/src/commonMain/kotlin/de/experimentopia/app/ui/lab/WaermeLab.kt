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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.experimentopia.app.ui.common.*
import de.experimentopia.app.ui.fx.*
import de.experimentopia.app.ui.theme.E
import de.experimentopia.core.model.*
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/*
 * Wärme-Werkstatt: Wärmeleitung im Stab, aufsteigende Luft im Ballon, Strahlung auf Flächen und die gedämmte Wand.
 * Alle Zahlen kommen aus [Waerme]; unter dem Gerät steht die Rechnung mit den eingestellten Werten.
 */
private val BoardW = Color(0xFF0B0820)
private val HotRed = Color(0xFFFF6B4A)
private val ColdBlue = Color(0xFF4DB3FF)
private fun num(v: Double, d: Int = 1) = Fmt.num(v, d)

@Composable
fun WaermeLab(s: HeatSetup, free: Boolean, onGoal: () -> Unit) {
    val sfx = LocalSfx.current; val tm = rememberTextMeasurer()
    var mode by remember { mutableStateOf(s.mode) }
    var mat by remember { mutableStateOf(s.rodStart) }
    var rodLen by remember { mutableDoubleStateOf(s.rodLengthCm) }
    var rodDt by remember { mutableDoubleStateOf(s.rodDeltaK) }
    var inside by remember { mutableDoubleStateOf(20.0) }
    var volume by remember { mutableDoubleStateOf(s.volumeM3) }
    var color by remember { mutableStateOf(s.colorStart) }
    var area by remember { mutableDoubleStateOf(s.areaM2) }
    var ins by remember { mutableDoubleStateOf(0.0) }
    // Rechnungen
    val rodP = Waerme.conduction(mat.lambda, s.rodAreaCm2 / 10_000, rodDt, rodLen / 100)
    val lift = Waerme.balloonLift(volume, inside)
    val absorbed = Waerme.absorbed(color.absorption, area)
    val layers = buildList { add(s.wallCm / 100 to s.wall.lambda); if (ins > 0) add(ins / 100 to Waerme.STYROPOR.lambda) }
    val wallP = Waerme.wallLoss(s.wallAreaM2, s.wallDeltaK, layers)
    val hit = when (mode) {
        HeatMode.ROD -> s.maxW?.let { rodP <= it + 1e-9 } == true
        HeatMode.BALLOON -> s.loadKg?.let { lift >= it - 1e-9 } == true
        HeatMode.SOLAR -> s.minW?.let { absorbed >= it - 1e-9 } == true
        HeatMode.INSULATE -> s.maxW?.let { wallP <= it + 1e-9 } == true
    } && mode == s.mode
    LaunchedEffect(hit) { if (hit) sfx?.play(Sound.STAR) }
    GoalWhen(!free && hit, onGoal)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (free) ChipRow(HeatMode.entries, mode, { when (it) { HeatMode.ROD -> "🥄 Leitung"; HeatMode.BALLOON -> "🎈 Strömung"; HeatMode.SOLAR -> "☀️ Strahlung"; HeatMode.INSULATE -> "🏠 Dämmung" } }, { mode = it }, Modifier.testTag("modus"), color = E.Pink)
        Canvas(Modifier.fillMaxWidth().height(200.dp).testTag("waerme")) {
            val w = size.width; val h = size.height
            drawRoundRect(BoardW, Offset.Zero, size, CornerRadius(22f * density))
            when (mode) {
                HeatMode.ROD -> {
                    val x0 = w * 0.12f; val x1 = w * 0.88f; val cy = h * 0.45f; val th = h * 0.2f
                    // Stab: links heiß, rechts kalt – je besser die Leitung, desto weiter reicht das Rot
                    val reach = (ln(rodP + 1.0) / ln(300.0)).toFloat().coerceIn(0.04f, 1f)
                    drawRoundRect(ColdBlue.copy(alpha = 0.6f), Offset(x0, cy - th / 2), Size(x1 - x0, th), CornerRadius(8f * density))
                    drawRoundRect(HotRed, Offset(x0, cy - th / 2), Size((x1 - x0) * reach, th), CornerRadius(8f * density))
                    label(tm, "🔥", Offset(x0 - 18f * density, cy), 28.sp); label(tm, "🧊", Offset(x1 + 18f * density, cy), 28.sp)
                    label(tm, "${mat.emoji} ${mat.name}  λ = ${num(mat.lambda, 3)} W/(m·K)", Offset(w * 0.5f, h * 0.2f), 13.sp, E.Sun, true)
                    label(tm, "P = ${num(rodP, 2)} W", Offset(w * 0.5f, h * 0.78f), 16.sp, if (hit) E.Green else E.Mint, true)
                }
                HeatMode.BALLOON -> {
                    val frac = ((volume / 3000.0).coerceIn(0.2, 1.0)).toFloat()
                    val r = h * 0.22f * (0.6f + 0.4f * frac)
                    val warm = ((inside - 20.0) / 100.0).toFloat().coerceIn(0f, 1f)
                    val cx = w * 0.5f; val rise = (lift / max(s.loadKg ?: 1.0, 1.0)).toFloat().coerceIn(0f, 1.4f)
                    val cy = h * 0.72f - rise * h * 0.22f - r * 0.5f
                    drawCircle(Color(1f, 0.42f - 0.2f * warm, 0.29f, 1f).copy(alpha = 0.6f + 0.4f * warm), r, Offset(cx, cy))
                    drawRect(Color(0xFF8B5A2B), Offset(cx - 10f * density, cy + r + 8f * density), Size(20f * density, 14f * density))
                    label(tm, "${num(inside, 0)} °C innen · ${num(Waerme.airDensity(inside), 3)} kg/m³", Offset(w * 0.5f, h * 0.08f), 13.sp, E.Sun, true)
                    label(tm, "trägt ${num(lift, 0)} kg", Offset(w * 0.5f, h * 0.92f), 15.sp, if (hit) E.Green else E.Mint, true)
                }
                HeatMode.SOLAR -> {
                    val side = min(w, h) * 0.55f * kotlin.math.sqrt((area / 5.0).coerceIn(0.1, 1.0)).toFloat() + 24f * density
                    val cx = w * 0.55f; val cy = h * 0.55f
                    val col = when (color) { Waerme.SCHWARZ -> Color(0xFF15151A); Waerme.DUNKELBLAU -> Color(0xFF1E3A8A); Waerme.ROT -> Color(0xFFD7263D); Waerme.WEISS -> Color(0xFFF0F0F0); else -> Color(0xFFC0C8D8) }
                    drawRoundRect(col, Offset(cx - side / 2, cy - side / 2), Size(side, side), CornerRadius(8f * density))
                    label(tm, "☀️", Offset(w * 0.12f, h * 0.2f), 40.sp)
                    for (k in 0 until 4) drawLine(Color(0xFFFFD54F), Offset(w * 0.2f, h * (0.28f + 0.1f * k)), Offset(cx - side / 2 - 6f * density, cy - side / 2 + side * (0.15f + 0.23f * k)), 2.5f * density)
                    label(tm, "${num(absorbed, 0)} W aufgenommen", Offset(w * 0.5f, h * 0.92f), 15.sp, if (hit) E.Green else E.Mint, true)
                }
                HeatMode.INSULATE -> {
                    val wallW = w * 0.22f; val insW = (ins / 30.0).toFloat() * w * 0.22f; val x = w * 0.38f; val top = h * 0.12f; val hh = h * 0.7f
                    drawRect(Color(0xFFB5523B), Offset(x, top), Size(wallW, hh))
                    if (insW > 0f) drawRect(Color(0xFFFFE6A8), Offset(x + wallW, top), Size(insW, hh))
                    val loss = (ln(wallP + 1.0) / ln(5000.0)).toFloat().coerceIn(0.05f, 1f)
                    for (k in 0 until 4) { val y = top + hh * (0.15f + 0.23f * k); drawLine(HotRed.copy(alpha = 0.3f + 0.7f * loss), Offset(x - w * 0.18f, y), Offset(x + wallW + insW + w * 0.18f * loss, y), 3f * density) }
                    label(tm, "🏠 ${num(s.wallDeltaK, 0)} K", Offset(w * 0.16f, h * 0.45f), 15.sp, E.Sun, true)
                    label(tm, "${s.wall.name} ${num(s.wallCm, 0)} cm + Styropor ${num(ins, 0)} cm", Offset(w * 0.5f, h * 0.92f), 12.sp, E.Sun, true)
                    label(tm, "${num(wallP, 0)} W", Offset(w * 0.86f, h * 0.45f), 17.sp, if (hit) E.Green else E.Mint, true)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when (mode) {
                HeatMode.ROD -> { Readout("λ", Fmt.unit(mat.lambda, "W/(m·K)", 3), E.Sun, Modifier.weight(1f)); Readout("Wärmestrom", Fmt.unit(rodP, "W", 2), E.Mint, Modifier.weight(1f)) }
                HeatMode.BALLOON -> { Readout("Dichte innen", Fmt.unit(Waerme.airDensity(inside), "kg/m³", 3), E.Sun, Modifier.weight(1f)); Readout("Trägt", Fmt.unit(lift, "kg", 0), E.Mint, Modifier.weight(1f)) }
                HeatMode.SOLAR -> { Readout("Aufnahme α", num(color.absorption, 2), E.Sun, Modifier.weight(1f)); Readout("Leistung", Fmt.unit(absorbed, "W", 0), E.Mint, Modifier.weight(1f)) }
                HeatMode.INSULATE -> { Readout("Dämmung", Fmt.unit(ins, "cm", 0), E.Sun, Modifier.weight(1f)); Readout("Wärmeverlust", Fmt.unit(wallP, "W", 0), E.Mint, Modifier.weight(1f)) }
            }
        }
        if (mode == s.mode) {
            s.maxW?.let { Text("🎯 Ziel: höchstens ${num(it, 2)} W", color = E.Sun, fontSize = 13.sp) }
            s.minW?.let { Text("🎯 Ziel: mindestens ${num(it, 0)} W aufnehmen", color = E.Sun, fontSize = 13.sp) }
            s.loadKg?.let { Text("🎯 Ziel: den Ballon so heizen, dass er ${num(it, 0)} kg trägt", color = E.Sun, fontSize = 13.sp) }
        }
        when (mode) {
            HeatMode.ROD -> { ChipRow(Waerme.RODS, mat, { "${it.emoji} ${it.name}" }, { mat = it }, Modifier.testTag("material"), color = E.Sky) }
            HeatMode.BALLOON -> ValueSlider("🔥 Temperatur im Ballon", HeatUi.INSIDE_C.indexOfFirst { kotlin.math.abs(it - inside) < 1e-9 }.coerceAtLeast(0).toFloat(), 0f..(HeatUi.INSIDE_C.size - 1).toFloat(), "${num(inside, 0)} °C", { inside = HeatUi.INSIDE_C[roundI(it).coerceIn(HeatUi.INSIDE_C.indices)] }, HeatUi.INSIDE_C.size - 2, E.Orange, Modifier.testTag("temperatur"))
            HeatMode.SOLAR -> { if (s.adjustColor || free) ChipRow(Waerme.COLORS, color, { "${it.emoji} ${it.name}" }, { color = it }, Modifier.testTag("farbe"), color = E.Sky)
                if (s.adjustArea || free) ValueSlider("🔆 Fläche", HeatUi.AREAS.indexOfFirst { kotlin.math.abs(it - area) < 1e-9 }.coerceAtLeast(0).toFloat(), 0f..(HeatUi.AREAS.size - 1).toFloat(), "${num(area, 1)} m²", { area = HeatUi.AREAS[roundI(it).coerceIn(HeatUi.AREAS.indices)] }, HeatUi.AREAS.size - 2, E.Sun, Modifier.testTag("flaeche")) }
            HeatMode.INSULATE -> ValueSlider("🧊 Styropor-Dämmung", ins.toFloat(), 0f..30f, "${num(ins, 0)} cm", { ins = roundI(it).toDouble() }, 29, E.Sky, Modifier.testTag("daemmung"))
        }
        Text(when (mode) {
            HeatMode.ROD -> "Wärmestrom: P = λ · A · ΔT ÷ d = ${num(mat.lambda, 3)} · ${num(s.rodAreaCm2 / 10_000, 4)} m² · ${num(rodDt, 0)} K ÷ ${num(rodLen / 100, 2)} m = ${num(rodP, 3)} W"
            HeatMode.BALLOON -> "Tragfähigkeit: m = (ρ_außen − ρ_innen) · V = (${num(Waerme.airDensity(Waerme.OUTSIDE_C), 3)} − ${num(Waerme.airDensity(inside), 3)}) kg/m³ · ${num(volume, 0)} m³ = ${num(lift, 0)} kg"
            HeatMode.SOLAR -> "Strahlung: P = α · S · A = ${num(color.absorption, 2)} · ${num(Waerme.SUN_W_M2, 0)} W/m² · ${num(area, 1)} m² = ${num(absorbed, 0)} W"
            HeatMode.INSULATE -> "Wärmeverlust: R = ${layers.joinToString(" + ") { (d, l) -> "${num(d, 3)} ÷ ${num(l, 3)}" }} = ${num(layers.sumOf { (d, l) -> d / l }, 3)} m²·K/W; P = A · ΔT ÷ R = ${num(s.wallAreaM2, 0)} · ${num(s.wallDeltaK, 0)} ÷ ${num(layers.sumOf { (d, l) -> d / l }, 3)} = ${num(wallP, 0)} W"
        }, color = E.Text, fontSize = 13.sp, modifier = Modifier.testTag("rechnung"))
        if (!free) Text(if (hit) "🎯 Geschafft!" else when (mode) { HeatMode.ROD -> "Noch zu viel Wärme – ein schlechterer Leiter."; HeatMode.BALLOON -> "Noch zu schwer – die Luft muss heißer werden."; HeatMode.SOLAR -> "Noch zu wenig Leistung."; HeatMode.INSULATE -> "Noch zu viel Wärmeverlust – dicker dämmen." }, color = if (hit) E.Green else E.Muted, fontSize = 13.sp)
        if (free) Panel(border = E.Sun) {
            Text("Eigene Werte", fontWeight = FontWeight.Bold, color = E.Sun)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (mode) {
                    HeatMode.ROD -> { NumberField("Länge", "cm", 1.0, 200.0, rodLen, { rodLen = it }, Modifier.weight(1f)); NumberField("ΔT", "K", 1.0, 500.0, rodDt, { rodDt = it }, Modifier.weight(1f)) }
                    HeatMode.BALLOON -> NumberField("Volumen", "m³", 100.0, 6000.0, volume, { volume = it }, Modifier.weight(1f))
                    HeatMode.SOLAR -> NumberField("Fläche", "m²", 0.1, 20.0, area, { area = it }, Modifier.weight(1f))
                    HeatMode.INSULATE -> NumberField("Dämmung", "cm", 0.0, 60.0, ins, { ins = it }, Modifier.weight(1f))
                }
            }
        }
    }
}
