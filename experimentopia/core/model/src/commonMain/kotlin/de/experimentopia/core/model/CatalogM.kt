package de.experimentopia.core.model

import de.experimentopia.core.model.Pick.nearest

/**
 * Erweiterung (Version 2.20.0): Radioaktivität – Halbwertszeit, Zerfallsgesetz, Abschirmung, Abstand, Altersbestimmung (Lehrplan Kl. 9–10).
 * Alle Zahlen kommen aus [Radio]; Antworten werden berechnet, nicht hingeschrieben.
 */
internal object CatalogM {
    private val S = Island.STROM
    private fun pct(v: Double) = "${Fmt.num(v * 100, 1)} %"
    private fun days(v: Double) = "${Fmt.num(v, 0)} Tage"
    private fun hours(v: Double) = "${Fmt.num(v, 0)} Stunden"
    private fun years(v: Double) = "${Fmt.num(v, 0)} Jahre"
    private fun cm(v: Double) = "${Fmt.num(v, 1)} cm"
    private fun metres(v: Double) = "${Fmt.num(v, 0)} m"
    private fun near(q: String, opts: List<Double>, value: Double, fmt: (Double) -> String) = quiz(q, opts.map { c(fmt(it)) }, nearest(opts, value))
    private val iod = Radio.IODINE; private val tc = Radio.TECHNETIUM; private val c14 = Radio.CARBON14

    private val raw = listOf(
        Experiment("r1", S, "Die Halbwertszeit", "⏳", 9..10,
            "Manche Atome zerfallen von allein und senden dabei Strahlung aus. Wann ein einzelnes Atom zerfällt, weiß niemand – aber bei sehr vielen Atomen weiß man genau, wie lange die Hälfte braucht. Das ist die Halbwertszeit.",
            near("Jod-131 hat eine Halbwertszeit von 8 Tagen. Wie viel von einer Probe ist nach 8 Tagen noch nicht zerfallen?", listOf(0.25, 0.5, 0.75, 1.0), Radio.remaining(8.0, iod.halfLife), ::pct),
            RadioSetup(RadioMode.DECAY, iod, targetPercent = 50.0),
            "Stelle die Zeit so ein, dass genau die Hälfte der Jod-131-Kerne übrig ist (± 3 %).",
            "Nach einer Halbwertszeit ist die Hälfte übrig: (1 ÷ 2)^(8 ÷ 8) = (1 ÷ 2)¹ = 0,5 = 50 %. Das trifft bei t = 8 Tagen zu.",
            listOf("Halbwertszeit heißt: Nach dieser Zeit ist von den radioaktiven Kernen noch die Hälfte übrig.", "Nach der Halbwertszeit ist alles zerfallen.", "Nach der Halbwertszeit sind es doppelt so viele."),
            "Halbwertszeit T: Nach der Zeit T ist noch die Hälfte der radioaktiven Kerne übrig.",
            quiz("Eine Probe hat eine Halbwertszeit von 1 Stunde. Nach 1 Stunde ist der Anteil, der übrig ist, …", listOf(c("die Hälfte"), c("alles"), c("nichts")), 0)),

        Experiment("r2", S, "Zwei Halbwertszeiten", "⏳⏳", 9..10,
            "Nach der ersten Halbwertszeit ist die Hälfte übrig. Und nach der zweiten? Wieder die Hälfte – von dem, was übrig war!",
            near("Nach 2 Halbwertszeiten (16 Tage bei Jod-131): Wie viel ist noch nicht zerfallen?", listOf(0.0, 0.25, 0.5, 0.75), Radio.remaining(16.0, iod.halfLife), ::pct),
            RadioSetup(RadioMode.DECAY, iod, targetPercent = 25.0),
            "Stelle die Zeit so ein, dass noch 25 % der Jod-131-Kerne übrig sind (± 3 %).",
            "(1 ÷ 2)^(16 ÷ 8) = (1 ÷ 2)² = 1 ÷ 4 = 0,25 = 25 %. Nach 16 Tagen sind es 25 %: erst halbiert, dann noch einmal halbiert.",
            listOf("Jede Halbwertszeit halbiert den Rest noch einmal: 100 % → 50 % → 25 % → 12,5 % …", "Nach zwei Halbwertszeiten ist alles weg.", "Nach zwei Halbwertszeiten sind noch 50 % übrig."),
            "Zerfallsgesetz: N(t) ÷ N₀ = (1 ÷ 2)^(t ÷ T). Pro Halbwertszeit halbiert sich der Rest.",
            near("Nach 3 Halbwertszeiten ist von 800 Kernen noch wie viel übrig?", listOf(50.0, 100.0, 200.0, 400.0), 800 * Radio.remaining(3.0, 1.0), { "${Fmt.num(it, 0)} Kerne" })),

        Experiment("r3", S, "Jod-131 im Krankenhaus", "🏥", 9..10,
            "In der Medizin wird Jod-131 zur Behandlung der Schilddrüse eingesetzt. Danach darf der Patient nach Hause, wenn nur noch wenig strahlt. Wie lange dauert das?",
            near("Wie viel Prozent einer Jod-131-Probe sind nach 24 Tagen (3 Halbwertszeiten) noch übrig?", listOf(3.1, 6.3, 12.5, 25.0).map { it / 100 }, Radio.remaining(24.0, iod.halfLife), ::pct),
            RadioSetup(RadioMode.DECAY, iod, targetPercent = 12.5),
            "Stelle die Zeit so ein, dass noch 12,5 % der Jod-131-Kerne übrig sind (± 3 %).",
            "(1 ÷ 2)^(24 ÷ 8) = (1 ÷ 2)³ = 1 ÷ 8 = 0,125 = 12,5 %. Nach 24 Tagen ist nur noch ein Achtel übrig.",
            listOf("Dreimal halbieren: 100 % → 50 % → 25 % → 12,5 %. Das sind 3 Halbwertszeiten = 24 Tage.", "Nach 24 Tagen ist noch ein Viertel übrig.", "Nach 24 Tagen ist alles zerfallen."),
            "Anzahl der Halbwertszeiten = t ÷ T. Anteil = (1 ÷ 2) hoch diese Anzahl.",
            near("Wann ist bei Jod-131 (T = 8 Tage) nur noch 1 ÷ 16 übrig?", listOf(8.0, 16.0, 24.0, 32.0), Radio.timeFor(1.0 / 16, iod.halfLife), ::days)),

        Experiment("r4", S, "Technetium: ein schneller Helfer", "🩻", 9..10,
            "Für Untersuchungen im Krankenhaus nimmt man Technetium-99m. Es strahlt nur kurz: Die Halbwertszeit ist 6 Stunden. So bleibt der Patient nicht lange belastet.",
            near("Wie viel Prozent des Technetiums sind nach 24 Stunden noch übrig?", listOf(1.6, 6.3, 12.5, 25.0).map { it / 100 }, Radio.remaining(24.0, tc.halfLife), ::pct),
            RadioSetup(RadioMode.DECAY, tc, targetPercent = 6.25),
            "Stelle die Zeit so ein, dass noch 6,25 % des Technetiums übrig sind (± 3 %).",
            "24 Stunden ÷ 6 Stunden = 4 Halbwertszeiten. (1 ÷ 2)⁴ = 1 ÷ 16 = 0,0625 = 6,25 %.",
            listOf("24 h sind 4 Halbwertszeiten (24 ÷ 6). Vier Mal halbieren: 100 → 50 → 25 → 12,5 → 6,25 %.", "Technetium zerfällt nie.", "Nach 24 Stunden ist noch die Hälfte übrig."),
            "Eine kurze Halbwertszeit heißt: Die Strahlung ist schnell vorbei.",
            near("Wie viele Stunden dauert es bei T = 6 Stunden, bis nur noch 1 ÷ 8 übrig ist?", listOf(6.0, 12.0, 18.0, 24.0), Radio.timeFor(1.0 / 8, tc.halfLife), ::hours)),

        Experiment("r5", S, "Die Altersuhr: Kohlenstoff-14", "🦴", 10..10,
            "Archäologen bestimmen das Alter von Knochen und Holz mit Kohlenstoff-14. Es hat eine Halbwertszeit von 5 730 Jahren. Wie viel ist nach 11 500 Jahren übrig?",
            near("Von dem Kohlenstoff-14 in einem Knochen sind noch 25 % übrig. Wie alt ist er ungefähr?", listOf(2865.0, 5730.0, 11460.0, 22920.0), Radio.timeFor(0.25, c14.halfLife), ::years),
            RadioSetup(RadioMode.DECAY, c14, targetPercent = 25.0),
            "Stelle das Alter so ein, dass noch 25 % des Kohlenstoff-14 übrig sind (± 3 %).",
            "25 % = (1 ÷ 2)², also 2 Halbwertszeiten: t = 2 · 5 730 Jahre = 11 460 Jahre. Mit 11 500 Jahren (Schrittweite 500) sind es (1 ÷ 2)^(11 500 ÷ 5 730) ≈ 24,9 %.",
            listOf("Aus dem Rest 25 % folgt: 2 Halbwertszeiten. Alter = 2 · T = 2 · 5 730 Jahre.", "Das Alter ist 5 730 Jahre.", "Das Alter ist 25 Jahre."),
            "Altersbestimmung: Aus dem übrigen Anteil folgt die Zahl der Halbwertszeiten, daraus das Alter.",
            near("Von einem Holzstück sind noch 50 % des Kohlenstoff-14 übrig. Alter?", listOf(2865.0, 5730.0, 11460.0, 17190.0), Radio.timeFor(0.5, c14.halfLife), ::years)),

        Experiment("r6", S, "Blei schützt vor Gammastrahlen", "🛡️", 9..10,
            "Gammastrahlung kommt durch dicke Wände. Man kann sie aber schwächen, und Blei kann das besonders gut. Eine Bleiplatte von 1 cm halbiert die Strahlung.",
            near("Wie viel Gammastrahlung kommt hinter 3 cm Blei (Halbwertsdicke 1 cm) noch an?", listOf(0.0125, 0.125, 0.25, 0.5), Radio.transmitted(3.0, Radio.LEAD.halfThicknessCm), ::pct),
            RadioSetup(RadioMode.SHIELD, material = Radio.LEAD, targetPercent = 10.0),
            "Wähle die Bleidicke so, dass höchstens 10 % der Gammastrahlung durchkommen.",
            "I ÷ I₀ = (1 ÷ 2)^(d ÷ D). Für 10 % brauchst du d = D · log₂(10) = 1 cm · 3,32 = 3,32 cm. Mit 3,5 cm kommen (1 ÷ 2)^3,5 ≈ 8,8 % durch; mit 3 cm sind es 12,5 % – zu viel.",
            listOf("Jede Halbwertsdicke halbiert die Strahlung. Für 10 % braucht man etwa 3,3 Halbwertsdicken.", "Dicke Wände halten alle Gammastrahlung vollständig zurück.", "Die Dicke ändert nichts."),
            "Abschirmung: I ÷ I₀ = (1 ÷ 2)^(d ÷ D). Jede Halbwertsdicke D halbiert die Gammastrahlung.",
            quiz("Welche Strahlung durchdringt dicke Wände am besten?", listOf(c("Gammastrahlung"), c("Alphastrahlung"), c("Betastrahlung")), 0)),

        Experiment("r7", S, "Beton statt Blei", "🧱", 10..10,
            "Blei ist teuer und schwer. Ein Kernkraftwerk schirmt mit Beton ab. Beton hat eine größere Halbwertsdicke (hier 5 cm), man braucht also mehr davon.",
            near("Wie dick muss Beton (Halbwertsdicke 5 cm) sein, damit nur noch 10 % durchkommen?", listOf(3.3, 8.3, 16.6, 33.2), Radio.thicknessFor(0.10, Radio.CONCRETE.halfThicknessCm), ::cm),
            RadioSetup(RadioMode.SHIELD, material = Radio.CONCRETE, targetPercent = 10.0),
            "Wähle die Betondicke so, dass höchstens 10 % der Gammastrahlung durchkommen.",
            "d = D · log₂(10) = 5 cm · 3,32 = 16,6 cm. Mit 17 cm (Schrittweite 0,5 cm) kommen (1 ÷ 2)^(17 ÷ 5) ≈ 9,5 % durch; mit 16,5 cm sind es 10,2 % – knapp zu viel.",
            listOf("Eine größere Halbwertsdicke heißt: Man braucht für dieselbe Schwächung mehr Dicke. Beton: 5-mal so dick wie Blei.", "Beton schützt besser als Blei.", "Beton schützt gar nicht."),
            "Halbwertsdicke des Materials bestimmt, wie dick eine Abschirmung sein muss.",
            near("Wie dick muss Wasser (Halbwertsdicke 10 cm) sein, damit nur noch 50 % durchkommen?", listOf(5.0, 10.0, 20.0, 33.0), Radio.thicknessFor(0.5, Radio.WATER.halfThicknessCm), ::cm)),

        Experiment("r8", S, "Abstand halten", "📏", 9..10,
            "Ein Strahler gibt in alle Richtungen Strahlung ab. Je weiter weg du bist, desto mehr verteilt sie sich. Abstand ist der einfachste Schutz.",
            near("Im Abstand 1 m kommt die volle Strahlung an. Wie viel kommt im Abstand 4 m an?", listOf(0.0625, 0.25, 0.5, 0.75), Radio.atDistance(4.0), ::pct),
            RadioSetup(RadioMode.DISTANCE, targetPercent = 6.25),
            "Wähle den Abstand so, dass höchstens 6,25 % der Strahlung ankommen.",
            "Abstandsgesetz: I ÷ I₀ = (r₀ ÷ r)² = (1 m ÷ 4 m)² = 1 ÷ 16 = 6,25 %. Doppelter Abstand: ein Viertel. Vierfacher Abstand: ein Sechzehntel.",
            listOf("Die Strahlung verteilt sich auf eine Kugeloberfläche. Die wächst mit r², darum sinkt die Strahlung mit 1 ÷ r².", "Die Strahlung sinkt mit 1 ÷ r (nicht quadratisch).", "Der Abstand ändert nichts an der Strahlung."),
            "Abstandsgesetz: Doppelter Abstand, ein Viertel der Strahlung (I ∼ 1 ÷ r²).",
            near("Bei 2 m kommt ein Viertel an. Wie viel ist es bei 3 m?", listOf(0.11, 0.25, 0.33, 0.5), Radio.atDistance(3.0), ::pct)),
    )

    private fun mixed(q: Quiz, shift: Int): Quiz {
        val numeric = q.choices.all { ch -> ch.text.firstOrNull()?.let { it.isDigit() || it == '−' } == true }
        if (numeric || q.choices.size < 2) return q
        val k = shift % q.choices.size
        val rotated = q.choices.drop(k) + q.choices.take(k)
        return q.copy(choices = rotated, answer = (q.answer - k + q.choices.size) % q.choices.size)
    }

    val radio: List<Experiment> = raw.mapIndexed { i, e -> e.copy(predict = mixed(e.predict, i), transfer = mixed(e.transfer, i + 1)) }
}
