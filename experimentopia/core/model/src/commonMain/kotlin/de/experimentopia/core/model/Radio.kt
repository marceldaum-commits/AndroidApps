package de.experimentopia.core.model

import kotlin.math.pow

/**
 * Radioaktivität: Zerfallsgesetz mit Halbwertszeit, Abschirmung von Gammastrahlung (Halbwertsdicke) und das Abstandsgesetz.
 * Größen: Zeit t und Halbwertszeit T in derselben Einheit, Dicke d und Halbwertsdicke D in cm, Abstand r in m, Anteil als Zahl von 0 bis 1 (1 = 100 %).
 * Die Halbwertsdicken sind vereinfachte Modellwerte für Gammastrahlung.
 */
data class Isotope(val name: String, val symbol: String, val halfLife: Double, val unit: String, val steps: List<Double>, val usedFor: String)

data class ShieldMaterial(val name: String, val emoji: String, val halfThicknessCm: Double)

object Radio {
    val IODINE = Isotope("Jod-131", "¹³¹I", 8.0, "Tage", (0..60).map { it.toDouble() }, "Schilddrüsen-Behandlung")
    val TECHNETIUM = Isotope("Technetium-99m", "⁹⁹ᵐTc", 6.0, "Stunden", (0..48).map { it.toDouble() }, "Untersuchung im Krankenhaus")
    val CARBON14 = Isotope("Kohlenstoff-14", "¹⁴C", 5730.0, "Jahre", (0..60).map { it * 500.0 }, "Altersbestimmung")
    val ISOTOPES = listOf(IODINE, TECHNETIUM, CARBON14)

    val LEAD = ShieldMaterial("Blei", "⬛", 1.0)
    val IRON = ShieldMaterial("Eisen", "🔩", 2.0)
    val CONCRETE = ShieldMaterial("Beton", "🧱", 5.0)
    val WATER = ShieldMaterial("Wasser", "💧", 10.0)
    val MATERIALS = listOf(LEAD, IRON, CONCRETE, WATER)

    /** Zerfallsgesetz: Anteil der noch nicht zerfallenen Kerne nach der Zeit [t]: N(t) ÷ N₀ = (1 ÷ 2)^(t ÷ T) */
    fun remaining(t: Double, halfLife: Double) = 0.5.pow(t / halfLife)
    /** Anzahl der Halbwertszeiten, die in [t] stecken */
    fun halfLives(t: Double, halfLife: Double) = t / halfLife
    /** Zeit, nach der nur noch der Anteil [fraction] übrig ist: t = T · log₂(1 ÷ Anteil) */
    fun timeFor(fraction: Double, halfLife: Double) = halfLife * kotlin.math.ln(1 / fraction) / kotlin.math.ln(2.0)
    /** Abschirmung: Anteil der durchgelassenen Gammastrahlung hinter [d] cm Material mit der Halbwertsdicke [halfThicknessCm]: I ÷ I₀ = (1 ÷ 2)^(d ÷ D) */
    fun transmitted(d: Double, halfThicknessCm: Double) = 0.5.pow(d / halfThicknessCm)
    /** Dicke, die nötig ist, damit nur noch der Anteil [fraction] durchkommt: d = D · log₂(1 ÷ Anteil) */
    fun thicknessFor(fraction: Double, halfThicknessCm: Double) = halfThicknessCm * kotlin.math.ln(1 / fraction) / kotlin.math.ln(2.0)
    /** Abstandsgesetz: Intensität im Abstand [r] im Vergleich zum Abstand [r0]: I ÷ I₀ = (r₀ ÷ r)² */
    fun atDistance(r: Double, r0: Double = 1.0) = (r0 / r) * (r0 / r)
    /** Abstand, ab dem nur noch der Anteil [fraction] ankommt: r = r₀ ÷ √Anteil */
    fun distanceFor(fraction: Double, r0: Double = 1.0) = r0 / kotlin.math.sqrt(fraction)
}

enum class RadioMode {
    /** Zeit so wählen, dass der Anteil der noch nicht zerfallenen Kerne [RadioSetup.targetPercent] (± 3 %) beträgt */
    DECAY,
    /** Dicke so wählen, dass höchstens [RadioSetup.targetPercent] der Gammastrahlung durchkommen */
    SHIELD,
    /** Abstand so wählen, dass höchstens [RadioSetup.targetPercent] der Strahlung ankommt */
    DISTANCE,
}

data class RadioSetup(
    val mode: RadioMode, val isotope: Isotope = Radio.IODINE, val material: ShieldMaterial = Radio.LEAD, val targetPercent: Double? = null,
) : Setup { override val lab get() = Lab.RADIO }

object RadioUi {
    /** Dicken 0…30 cm (Schritt 0,5), Abstände 1…12 m (Schritt 0,5) */
    val THICKNESSES = (0..60).map { it / 2.0 }
    val DISTANCES = (2..24).map { it / 2.0 }
    const val TOLERANCE = 0.03
    fun hit(value: Double, target: Double) = kotlin.math.abs(value - target) <= target * TOLERANCE
}
