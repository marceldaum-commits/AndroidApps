package de.experimentopia.core.model

/**
 * Wärme wandert: Wärmeleitung (Wärmestrom), Dämmung einer Wand (Wärmedurchgang), aufsteigende warme Luft (Dichte, Auftrieb) und Strahlung (Absorption).
 * Größen in SI-Einheiten: Wärmeleitfähigkeit λ in W/(m·K), Fläche A in m², Temperaturunterschied ΔT in K, Dicke d in m, Wärmestrom P in W,
 * Dichte ρ in kg/m³, Temperatur T in K (T = Celsius-Temperatur + 273,15), Bestrahlungsstärke S in W/m².
 * Die Werte der Stoffe sind gerundete Tabellenwerte (Modell).
 */
data class HeatMaterial(val name: String, val emoji: String, val lambda: Double)
data class SurfaceColor(val name: String, val emoji: String, val absorption: Double)

object Waerme {
    val KUPFER = HeatMaterial("Kupfer", "🟠", 400.0)
    val ALUMINIUM = HeatMaterial("Aluminium", "⚪", 235.0)
    val STAHL = HeatMaterial("Stahl", "🔩", 50.0)
    val GLAS = HeatMaterial("Glas", "🪟", 1.0)
    val HOLZ = HeatMaterial("Holz", "🪵", 0.15)
    val STYROPOR = HeatMaterial("Styropor", "🧊", 0.035)
    val ZIEGEL = HeatMaterial("Ziegel", "🧱", 0.8)
    val BETON = HeatMaterial("Beton", "🏢", 2.1)
    val RODS = listOf(KUPFER, ALUMINIUM, STAHL, GLAS, HOLZ, STYROPOR)

    val SCHWARZ = SurfaceColor("Schwarz", "⬛", 0.95)
    val DUNKELBLAU = SurfaceColor("Dunkelblau", "🟦", 0.85)
    val ROT = SurfaceColor("Rot", "🟥", 0.65)
    val WEISS = SurfaceColor("Weiß", "⬜", 0.20)
    val SPIEGEL = SurfaceColor("Spiegelfolie", "🪞", 0.10)
    val COLORS = listOf(SCHWARZ, DUNKELBLAU, ROT, WEISS, SPIEGEL)

    /** Gasdichte-Rechnung für Luft: ρ = p ÷ (R_s · T) mit Luftdruck p = 101 325 Pa und spezifischer Gaskonstante R_s = 287,05 J/(kg·K) */
    const val P_AIR = 101_325.0
    const val R_AIR = 287.05
    const val KELVIN = 273.15
    /** Bestrahlungsstärke der Sonne an einem klaren Tag in W/m² (Modell) */
    const val SUN_W_M2 = 800.0
    /** Außentemperatur beim Heißluftballon in °C */
    const val OUTSIDE_C = 20.0

    /** Wärmeleitung durch einen Stab oder eine Platte: P = λ · A · ΔT ÷ d (in W) */
    fun conduction(lambda: Double, areaM2: Double, deltaK: Double, thicknessM: Double) = lambda * areaM2 * deltaK / thicknessM
    /** Wärmedurchlasswiderstand einer Schicht: R = d ÷ λ (in m²·K/W) */
    fun resistance(thicknessM: Double, lambda: Double) = thicknessM / lambda
    /** Wärmeverlust durch eine Wand aus mehreren Schichten: P = A · ΔT ÷ (Summe aller d ÷ λ) (in W) */
    fun wallLoss(areaM2: Double, deltaK: Double, layers: List<Pair<Double, Double>>) = areaM2 * deltaK / layers.sumOf { (d, l) -> resistance(d, l) }
    /** Dicke der Dämmschicht, damit der Wärmeverlust höchstens [maxW] beträgt (in m) */
    fun insulationFor(maxW: Double, areaM2: Double, deltaK: Double, wallThicknessM: Double, wallLambda: Double, insLambda: Double) =
        ((areaM2 * deltaK / maxW) - resistance(wallThicknessM, wallLambda)) * insLambda

    /** Dichte von Luft bei der Celsius-Temperatur [celsius]: ρ = p ÷ (R_s · T) (in kg/m³) */
    fun airDensity(celsius: Double) = P_AIR / (R_AIR * (celsius + KELVIN))
    /** Masse, die ein Ballon mit Volumen [volumeM3] und der Innentemperatur [insideC] trägt: m = (ρ_außen − ρ_innen) · V (in kg) */
    fun balloonLift(volumeM3: Double, insideC: Double, outsideC: Double = OUTSIDE_C) = (airDensity(outsideC) - airDensity(insideC)) * volumeM3
    /** Innentemperatur, bei der der Ballon die Last [loadKg] gerade trägt (in °C) */
    fun insideFor(loadKg: Double, volumeM3: Double, outsideC: Double = OUTSIDE_C): Double {
        val rhoIn = airDensity(outsideC) - loadKg / volumeM3
        return P_AIR / (R_AIR * rhoIn) - KELVIN
    }
    /** Aufgenommene Strahlungsleistung einer Fläche: P = α · S · A (in W) */
    fun absorbed(absorption: Double, areaM2: Double, sun: Double = SUN_W_M2) = absorption * sun * areaM2
}

enum class HeatMode {
    /** Material wählen, damit der Wärmestrom durch den Stab höchstens [HeatSetup.maxW] beträgt */
    ROD,
    /** Innentemperatur wählen, damit der Ballon die Last [HeatSetup.loadKg] trägt */
    BALLOON,
    /** Farbe oder Fläche wählen, damit die aufgenommene Leistung mindestens [HeatSetup.minW] erreicht */
    SOLAR,
    /** Dicke der Styropor-Dämmung wählen, damit der Wärmeverlust der Wand höchstens [HeatSetup.maxW] beträgt */
    INSULATE,
}

data class HeatSetup(
    val mode: HeatMode,
    val maxW: Double? = null, val minW: Double? = null, val loadKg: Double? = null,
    /** Stab: Querschnitt in cm², Länge in cm, Temperaturunterschied in K */
    val rodAreaCm2: Double = 4.0, val rodLengthCm: Double = 10.0, val rodDeltaK: Double = 150.0, val rodStart: HeatMaterial = Waerme.KUPFER,
    /** Ballon: Volumen in m³ */
    val volumeM3: Double = 2800.0,
    /** Sonne: Fläche in m² (Start), Farbe (Start), Fläche einstellbar */
    val areaM2: Double = 1.0, val colorStart: SurfaceColor = Waerme.WEISS, val adjustArea: Boolean = false, val adjustColor: Boolean = true,
    /** Wand: Material, Dicke in cm, Fläche in m², Temperaturunterschied in K */
    val wall: HeatMaterial = Waerme.ZIEGEL, val wallCm: Double = 36.0, val wallAreaM2: Double = 20.0, val wallDeltaK: Double = 20.0,
) : Setup { override val lab get() = Lab.WAERMEWEG }

object HeatUi {
    /** Regler: Innentemperatur 20…120 °C (Schritt 1), Fläche 0,5…5 m² (Schritt 0,1), Dämmung 0…30 cm (Schritt 1) */
    val INSIDE_C = (20..120).map { it.toDouble() }
    val AREAS = (5..50).map { it / 10.0 }
    val INSULATION_CM = (0..30).map { it.toDouble() }
}
