package de.experimentopia.core.model

import de.experimentopia.core.model.Pick.nearest

/**
 * Erweiterung (Version 2.21.0): Wärme wandert – Wärmeleitung, aufsteigende warme Luft, Sonnenstrahlung, Dämmung (Lehrplan Kl. 5–9).
 * Alle Zahlen kommen aus [Waerme]; Antworten werden berechnet, nicht hingeschrieben.
 */
internal object CatalogN {
    private val W = Island.WAERME
    private fun watt(v: Double) = "${Fmt.num(v, 0)} W"
    private fun watt2(v: Double) = "${Fmt.num(v, 2)} W"
    private fun kgm(v: Double) = "${Fmt.num(v, 0)} kg"
    private fun celsius(v: Double) = "${Fmt.num(v, 0)} °C"
    private fun cm(v: Double) = "${Fmt.num(v, 0)} cm"
    private fun near(q: String, opts: List<Double>, value: Double, fmt: (Double) -> String) = quiz(q, opts.map { c(fmt(it)) }, nearest(opts, value))

    private val rod1 = HeatSetup(HeatMode.ROD, maxW = 1.0, rodAreaCm2 = 4.0, rodLengthCm = 10.0, rodDeltaK = 150.0)
    private val rod2 = HeatSetup(HeatMode.ROD, maxW = 0.5, rodAreaCm2 = 4.0, rodLengthCm = 8.0, rodDeltaK = 200.0)
    private fun rodP(s: HeatSetup, m: HeatMaterial) = Waerme.conduction(m.lambda, s.rodAreaCm2 / 10_000, s.rodDeltaK, s.rodLengthCm / 100)

    private val raw = listOf(
        Experiment("b1", W, "Der heiße Löffel", "🥄", 5..7,
            "Blubb rührt in heißem Tee – und plötzlich ist der Löffelstiel heiß! Aber der Holzlöffel daneben bleibt kalt. Wandert die Wärme durch manche Stoffe schneller?",
            quiz("Welches Material leitet die Wärme am besten?", listOf(c("Kupfer", "🟠"), c("Holz", "🪵"), c("Styropor", "🧊")), listOf(Waerme.KUPFER, Waerme.HOLZ, Waerme.STYROPOR).indexOf(listOf(Waerme.KUPFER, Waerme.HOLZ, Waerme.STYROPOR).maxBy { it.lambda })),
            rod1,
            "Wähle ein Material für den Griff, durch das höchstens 1 W Wärme fließt (Querschnitt 4 cm², Länge 10 cm, Temperaturunterschied 150 K).",
            "Wärmestrom P = λ · A · ΔT ÷ d = λ · 0,0004 m² · 150 K ÷ 0,10 m = λ · 0,6 m. Kupfer (λ = 400 W/(m·K)): 240 W. Glas (λ = 1,0): 0,6 W – kleiner als 1 W. Holz (λ = 0,15): 0,09 W.",
            listOf("Metalle leiten Wärme sehr gut (große Wärmeleitfähigkeit λ), Holz, Glas und Styropor schlecht.", "Alle Stoffe leiten Wärme gleich gut.", "Holz leitet die Wärme am besten."),
            "Wärmeleitung: Metalle leiten gut, Holz und Styropor leiten schlecht (Wärmeleitfähigkeit λ).",
            quiz("Warum haben Pfannen oft Griffe aus Holz oder Kunststoff?", listOf(c("Sie leiten die Wärme schlecht"), c("Sie sind schwerer"), c("Sie leiten die Wärme gut")), 0)),

        Experiment("b2", W, "Der Pfannengriff", "🍳", 6..8,
            "Eine Pfanne auf dem Herd ist 200 K wärmer als die Küche. Der Griff soll so wenig Wärme leiten, dass du ihn anfassen kannst – weniger als 0,5 W.",
            near("Wie viel Wärme fließt durch einen Stahlgriff (λ = 50 W/(m·K), A = 4 cm², d = 8 cm, ΔT = 200 K)?", listOf(5.0, 50.0, 500.0, 5000.0), rodP(rod2, Waerme.STAHL), ::watt),
            rod2,
            "Wähle ein Material, durch das höchstens 0,5 W fließen (Querschnitt 4 cm², Länge 8 cm, Temperaturunterschied 200 K).",
            "P = λ · A · ΔT ÷ d = λ · 0,0004 m² · 200 K ÷ 0,08 m = λ · 1,0 m. Stahl: 50 W. Glas: 1,0 W – zu viel. Holz: 0,15 W – gut genug. Styropor: 0,035 W.",
            listOf("Der Wärmestrom ist proportional zu λ. Je kleiner λ, desto weniger Wärme kommt durch: P = λ · A · ΔT ÷ d.", "Der Wärmestrom hängt nicht vom Material ab.", "Ein Metallgriff bleibt kälter als ein Holzgriff."),
            "Wärmestrom: P = λ · A · ΔT ÷ d. Kleine Wärmeleitfähigkeit, kleiner Wärmestrom.",
            quiz("Der Griff wird doppelt so lang (d). Der Wärmestrom wird …", listOf(c("halb so groß"), c("doppelt so groß"), c("gleich groß")), 0)),

        Experiment("b3", W, "Heißluftballon", "🎈", 7..9,
            "Ein Heißluftballon (2 800 m³) mit Korb und Gästen wiegt 450 kg mehr als die Luft, die er verdrängt. Wie heiß muss die Luft im Ballon sein, damit er abhebt? Draußen sind es 20 °C.",
            near("Wie schwer ist 1 m³ Luft bei 20 °C (Dichte)?", listOf(0.12, 1.2, 12.0, 120.0), Waerme.airDensity(20.0), { "${Fmt.num(it, 2)} kg" }),
            HeatSetup(HeatMode.BALLOON, loadKg = 450.0, volumeM3 = 2800.0),
            "Heize die Luft im Ballon so, dass er mindestens 450 kg trägt.",
            "Dichte von Luft: ρ = p ÷ (R_s · T). Außen (20 °C = 293,15 K): 101 325 ÷ (287,05 · 293,15) ≈ 1,204 kg/m³. Tragfähigkeit m = (ρ_außen − ρ_innen) · V. Für 450 kg bei 2 800 m³ muss ρ_innen ≤ 1,204 − 450 ÷ 2 800 = 1,043 kg/m³ sein, also T_innen ≥ 338,3 K = 65,2 °C. Mit 66 °C klappt es.",
            listOf("Warme Luft ist leichter als kalte. Der Unterschied der Dichte mal das Volumen ist die Last, die der Ballon trägt.", "Warme Luft ist schwerer als kalte Luft.", "Die Temperatur ändert die Luft nicht."),
            "Warme Luft hat eine kleinere Dichte und steigt auf: Tragfähigkeit m = (ρ_außen − ρ_innen) · V.",
            near("Wie schwer ist 1 m³ Luft bei 100 °C?", listOf(0.09, 0.95, 9.5, 95.0), Waerme.airDensity(100.0), { "${Fmt.num(it, 2)} kg" })),

        Experiment("b4", W, "Warm steigt nach oben", "🌡️", 5..7,
            "Über dem Heizkörper kräuselt sich der Vorhang: Warme Luft steigt nach oben und kalte sinkt nach unten – eine Strömung. Ein kleiner Ballon (1 000 m³) soll 100 kg tragen.",
            quiz("Was passiert mit Luft, wenn sie warm wird?", listOf(c("Sie wird leichter und steigt auf"), c("Sie wird schwerer und sinkt"), c("Sie bleibt, wo sie ist")), 0),
            HeatSetup(HeatMode.BALLOON, loadKg = 100.0, volumeM3 = 1000.0),
            "Heize die Luft im Ballon (1 000 m³) so, dass er mindestens 100 kg trägt.",
            "ρ_außen ≈ 1,204 kg/m³ (20 °C). ρ_innen ≤ 1,204 − 100 ÷ 1 000 = 1,104 kg/m³, also T_innen ≥ 319,6 K = 46,5 °C. Mit 47 °C klappt es – wärmere Luft ist leichter, Wärme wandert mit der strömenden Luft nach oben.",
            listOf("Warme Luft dehnt sich aus, hat also weniger Masse pro Kubikmeter, und steigt auf. Das nennt man Strömung (Konvektion).", "Warme Luft sinkt nach unten.", "Luft strömt nie."),
            "Strömung (Konvektion): Warme Luft steigt auf, kalte sinkt – so wandert Wärme mit dem Stoff.",
            quiz("Warum liegt der Heizkörper meist unter dem Fenster?", listOf(c("Die warme Luft steigt hoch und es entsteht eine Strömung im ganzen Raum"), c("Dort ist es am schönsten"), c("Warme Luft sinkt nach unten")), 0)),

        Experiment("b5", W, "Welche Farbe wird heiß?", "☀️", 6..8,
            "Im Sommer ist ein schwarzes T-Shirt heißer als ein weißes. Die Sonne strahlt Wärme ab, und dunkle Flächen nehmen mehr davon auf (Strahlung).",
            near("Eine schwarze Fläche (95 % Aufnahme, 1 m²) in der Sonne (800 W/m²): Wie viel Leistung nimmt sie auf?", listOf(76.0, 380.0, 760.0, 7600.0), Waerme.absorbed(Waerme.SCHWARZ.absorption, 1.0), ::watt),
            HeatSetup(HeatMode.SOLAR, minW = 600.0, areaM2 = 1.0, colorStart = Waerme.WEISS, adjustColor = true),
            "Wähle eine Farbe für 1 m², die mindestens 600 W aus der Sonnenstrahlung aufnimmt.",
            "Aufgenommene Leistung P = α · S · A (α Anteil der aufgenommenen Strahlung, S = 800 W/m², A = 1 m²). Schwarz (0,95): 760 W. Dunkelblau (0,85): 680 W. Rot (0,65): 520 W – zu wenig. Weiß (0,20): 160 W.",
            listOf("Dunkle Flächen nehmen viel Strahlung auf, helle werfen sie zurück: P = α · S · A.", "Helle Flächen nehmen mehr Strahlung auf.", "Die Farbe ändert nichts."),
            "Strahlung: Dunkle Flächen nehmen viel Wärmestrahlung auf, helle und glänzende wenig.",
            quiz("Warum tragen viele Wüstenbewohner helle Kleidung?", listOf(c("Helle Stoffe werfen mehr Sonnenstrahlung zurück"), c("Helle Stoffe sind schwerer"), c("Helle Stoffe nehmen mehr Strahlung auf")), 0)),

        Experiment("b6", W, "Die Kollektorfläche", "🔆", 7..9,
            "Ein schwarzer Sonnenkollektor soll mindestens 1 000 W aus der Sonne aufnehmen, um Wasser zu erwärmen. Wie groß muss er sein?",
            near("Ein schwarzer Kollektor (α = 0,95) braucht für 1 000 W bei 800 W/m² welche Fläche?", listOf(0.5, 1.3, 2.6, 13.0), 1000.0 / (Waerme.SCHWARZ.absorption * Waerme.SUN_W_M2), { "${Fmt.num(it, 1)} m²" }),
            HeatSetup(HeatMode.SOLAR, minW = 1000.0, areaM2 = 0.5, colorStart = Waerme.SCHWARZ, adjustArea = true, adjustColor = false),
            "Wähle die Fläche des schwarzen Kollektors so, dass er mindestens 1 000 W aufnimmt.",
            "A = P ÷ (α · S) = 1 000 W ÷ (0,95 · 800 W/m²) = 1 000 ÷ 760 ≈ 1,32 m². Mit 1,4 m² (Schrittweite 0,1) klappt es: 0,95 · 800 · 1,4 = 1 064 W; mit 1,3 m² sind es 988 W – knapp zu wenig.",
            listOf("Die aufgenommene Leistung wächst mit der Fläche: P = α · S · A. Also A = P ÷ (α · S).", "Die Fläche ändert die Leistung nicht.", "Eine größere Fläche nimmt weniger Leistung auf."),
            "Aufgenommene Strahlungsleistung: P = α · S · A. Doppelte Fläche, doppelte Leistung.",
            quiz("Der Kollektor wird doppelt so groß. Die aufgenommene Leistung wird …", listOf(c("doppelt so groß"), c("gleich groß"), c("halb so groß")), 0)),

        Experiment("b7", W, "Haus dämmen", "🏠", 7..9,
            "Ein Hausteil aus Ziegeln (36 cm dick, 20 m² Wand) verliert im Winter bei 20 K Temperaturunterschied viel Wärme – fast 900 W. Eine Schicht Styropor soll das auf höchstens 200 W senken.",
            near("Wie viel Wärme verliert die Wand ohne Dämmung (λ = 0,8 W/(m·K), d = 36 cm, A = 20 m², ΔT = 20 K)?", listOf(89.0, 890.0, 8900.0, 89000.0), Waerme.wallLoss(20.0, 20.0, listOf(0.36 to 0.8)), ::watt),
            HeatSetup(HeatMode.INSULATE, maxW = 200.0, wall = Waerme.ZIEGEL, wallCm = 36.0, wallAreaM2 = 20.0, wallDeltaK = 20.0),
            "Wähle die Dicke der Styropor-Dämmung so, dass die Wand höchstens 200 W Wärme verliert.",
            "Ohne Dämmung: P = A · ΔT ÷ (d ÷ λ) = 20 · 20 ÷ (0,36 ÷ 0,8) = 400 ÷ 0,45 ≈ 889 W. Mit Dämmung addieren sich die Widerstände: R = 0,45 + d ÷ 0,035. Für 200 W: R ≥ 400 ÷ 200 = 2,0, also d ≥ (2,0 − 0,45) · 0,035 = 0,054 m = 5,4 cm. Mit 6 cm klappt es (5 cm: 213 W – zu viel).",
            listOf("Dämmstoffe leiten Wärme sehr schlecht. Eine dünne Schicht erhöht den Widerstand der Wand stark: R = d ÷ λ.", "Dämmung macht die Wand wärmer, aber ändert den Wärmeverlust nicht.", "Je dünner die Dämmung, desto weniger Wärme geht verloren."),
            "Dämmung: Die Widerstände der Schichten addieren sich: R = d₁ ÷ λ₁ + d₂ ÷ λ₂. Wärmeverlust P = A · ΔT ÷ R.",
            quiz("Warum dämmt man mit Styropor und nicht mit Beton?", listOf(c("Styropor leitet die Wärme viel schlechter"), c("Beton ist leichter"), c("Styropor leitet die Wärme besser")), 0)),

        Experiment("b8", W, "Heizkosten sparen", "💶", 8..9,
            "Ein Betonteil des Hauses (20 cm dick, 20 m²) verliert bei 20 K Unterschied fast 4 200 W. Mit Styropor soll es höchstens 100 W sein. Wie dick muss die Dämmung sein?",
            near("Wie viel Wärme verliert die ungedämmte Betonwand (λ = 2,1 W/(m·K), d = 20 cm, A = 20 m², ΔT = 20 K)?", listOf(42.0, 420.0, 4200.0, 42000.0), Waerme.wallLoss(20.0, 20.0, listOf(0.20 to 2.1)), ::watt),
            HeatSetup(HeatMode.INSULATE, maxW = 100.0, wall = Waerme.BETON, wallCm = 20.0, wallAreaM2 = 20.0, wallDeltaK = 20.0),
            "Wähle die Dicke der Styropor-Dämmung so, dass die Betonwand höchstens 100 W Wärme verliert.",
            "Ohne Dämmung: P = 400 ÷ (0,20 ÷ 2,1) = 400 ÷ 0,0952 ≈ 4 200 W. Für 100 W: R ≥ 400 ÷ 100 = 4,0 m²·K/W, also d ≥ (4,0 − 0,0952) · 0,035 = 0,1367 m ≈ 13,7 cm. Mit 14 cm klappt es (13 cm: 105 W – knapp zu viel).",
            listOf("Der Beton allein hat kaum Widerstand. Fast der ganze Widerstand muss von der Dämmschicht kommen: d = (R − R_Wand) · λ.", "Beton dämmt besser als Styropor.", "Die Dicke der Dämmung ändert nichts."),
            "Je höher der geforderte Widerstand R, desto dicker die Dämmschicht: d = (R − R_Wand) · λ.",
            near("Wie dick muss Styropor sein, damit der Widerstand R = 2 m²·K/W entsteht (λ = 0,035)?", listOf(3.5, 7.0, 14.0, 70.0), 2.0 * 0.035 * 100, ::cm)),
    )

    private fun mixed(q: Quiz, shift: Int): Quiz {
        val numeric = q.choices.all { ch -> ch.text.firstOrNull()?.let { it.isDigit() || it == '−' } == true }
        if (numeric || q.choices.size < 2) return q
        val k = shift % q.choices.size
        val rotated = q.choices.drop(k) + q.choices.take(k)
        return q.copy(choices = rotated, answer = (q.answer - k + q.choices.size) % q.choices.size)
    }

    val heat: List<Experiment> = raw.mapIndexed { i, e -> e.copy(predict = mixed(e.predict, i), transfer = mixed(e.transfer, i + 1)) }
}
