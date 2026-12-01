package de.experimentopia.core.model

/**
 * Erweiterung (Version 2.19.0): Atombau & Periodensystem – Protonen, Neutronen, Elektronen, Isotop, Ion, Schalenmodell, Gruppen und Perioden (Lehrplan Kl. 8–10).
 * Alle Zahlen kommen aus [Atom]; Antworten werden berechnet, nicht hingeschrieben.
 */
internal object CatalogL {
    private val C = Island.CHEMIE
    private fun el(z: Int) = Atom.element(z)!!
    private fun names(vararg z: Int) = z.map { c(el(it).name) }

    private val raw = listOf(
        Experiment("a1", C, "Ein Atom bauen: Kohlenstoff", "⚛️", 8..9,
            "Blubb hat einen Bausatz für Atome: rote Protonen und graue Neutronen für den Kern, kleine Elektronen für die Hülle. Zuerst baut er Kohlenstoff, den Stoff von Kohle und Diamant.",
            quiz("Kohlenstoff hat die Ordnungszahl 6. Wie viele Protonen hat jedes Kohlenstoff-Atom?", listOf(c("3 Protonen"), c("6 Protonen"), c("12 Protonen")), listOf(3, 6, 12).indexOf(el(6).z)),
            AtomSetup(AtomMode.BUILD, p = 1, n = 0, e = 1, targetP = 6, targetN = 6),
            "Baue ein neutrales Kohlenstoff-Atom (häufigste Form: Kohlenstoff-12): Stelle Protonen, Neutronen und Elektronen richtig ein.",
            "Die Ordnungszahl Z = 6 sagt, wie viele Protonen im Kern sind: 6 Protonen. Ein neutrales Atom hat genauso viele Elektronen wie Protonen: 6 Elektronen. Das häufigste Kohlenstoff-Atom hat 6 Neutronen; Massenzahl A = Z + N = 6 + 6 = 12.",
            listOf("Die Zahl der Protonen legt fest, welches Element es ist. Neutral heißt: gleich viele Elektronen wie Protonen.", "Die Zahl der Neutronen legt das Element fest.", "Atome haben keine Elektronen."),
            "Ordnungszahl Z = Zahl der Protonen. Neutral: Elektronen = Protonen. Massenzahl A = Protonen + Neutronen.",
            quiz("Ein neutrales Atom hat 8 Protonen. Wie viele Elektronen hat es?", listOf(c("8 Elektronen"), c("16 Elektronen"), c("0 Elektronen")), 0)),

        Experiment("a2", C, "Sauerstoff, das Atemgas", "🫁", 8..9,
            "Du atmest Sauerstoff ein. Wie sieht ein Sauerstoff-Atom aus? Blubb baut es nach.",
            quiz("Welches Element entsteht, wenn du zu 7 Protonen (Stickstoff) ein Proton hinzufügst?", names(7, 8, 9).let { listOf(c("Stickstoff"), c(el(8).name), c("Fluor")) }, 1),
            AtomSetup(AtomMode.BUILD, p = 7, n = 7, e = 7, targetP = 8, targetN = 8),
            "Baue ein neutrales Sauerstoff-Atom (häufigste Form: Sauerstoff-16).",
            "Sauerstoff hat Z = 8: 8 Protonen. Neutral: 8 Elektronen. Häufigste Form: 8 Neutronen, Massenzahl A = 8 + 8 = 16. Mit 7 Protonen wäre es Stickstoff, mit 9 Fluor – der Kern bestimmt das Element.",
            listOf("Ein Proton mehr macht aus Stickstoff Sauerstoff: Die Protonenzahl legt das Element fest.", "Ein Neutron mehr macht aus Stickstoff Sauerstoff.", "Ein Elektron mehr macht aus Stickstoff Sauerstoff."),
            "Ändert sich die Protonenzahl, ändert sich das Element.",
            quiz("Wie viele Protonen hat ein Fluor-Atom (Ordnungszahl 9)?", listOf(c("9 Protonen"), c("19 Protonen"), c("10 Protonen")), 0)),

        Experiment("a3", C, "Isotope: Kohlenstoff-14", "🕰️", 9..10,
            "Forscher bestimmen das Alter von Knochen mit „Kohlenstoff-14“. Es ist Kohlenstoff – aber mit mehr Neutronen als sonst. Man nennt solche Atome Isotope.",
            quiz("Kohlenstoff-14 hat die Massenzahl 14 und 6 Protonen. Wie viele Neutronen hat es?", listOf(c("6 Neutronen"), c("8 Neutronen"), c("14 Neutronen")), 1),
            AtomSetup(AtomMode.BUILD, p = 6, n = 6, e = 6, targetP = 6, targetN = 14 - 6, adjustP = false, adjustE = false),
            "Mache aus Kohlenstoff-12 das Isotop Kohlenstoff-14: Stelle die Neutronenzahl richtig ein.",
            "Neutronenzahl N = Massenzahl A − Protonenzahl Z = 14 − 6 = 8. Isotope haben dieselbe Protonenzahl (also dasselbe Element), aber verschieden viele Neutronen: Kohlenstoff-12 hat 6, Kohlenstoff-14 hat 8 Neutronen.",
            listOf("Isotope eines Elements haben gleich viele Protonen, aber verschieden viele Neutronen. N = A − Z.", "Isotope haben verschieden viele Protonen.", "Isotope haben verschieden viele Elektronen und gleich viele Neutronen."),
            "Isotope: gleiche Protonenzahl, verschiedene Neutronenzahl. N = A − Z.",
            quiz("Chlor-37 hat 17 Protonen. Wie viele Neutronen hat es?", listOf(c("17 Neutronen"), c("20 Neutronen"), c("37 Neutronen")), 1)),

        Experiment("a4", C, "Natrium wird zum Ion", "🧂", 9..10,
            "Natrium-Atome geben in Kochsalz leicht ein Elektron ab. Dann sind sie keine neutralen Atome mehr, sondern Ionen.",
            quiz("Ein Natrium-Atom (11 Protonen, 11 Elektronen) gibt ein Elektron ab. Welche Ladung hat das Teilchen danach?", listOf(c("−1"), c("0"), c("+1")), 2),
            AtomSetup(AtomMode.ION, p = 11, n = 12, e = 11, targetCharge = 1, adjustP = false, adjustN = false),
            "Mache aus dem Natrium-Atom das Ion Na⁺: Stelle die Elektronenzahl so ein, dass die Ladung +1 ist.",
            "Ladung = Protonen − Elektronen = 11 − 10 = +1. Das Teilchen heißt Natrium-Ion, Na⁺. Es hat jetzt 10 Elektronen auf zwei Schalen (2 und 8) – wie das Edelgas Neon.",
            listOf("Gibt ein Atom Elektronen ab, hat es mehr Protonen als Elektronen: positiv geladen. Ladung = Protonen − Elektronen.", "Gibt ein Atom ein Elektron ab, wird es negativ.", "Die Ladung ändert sich nicht, nur die Masse."),
            "Ion: Ladung = Protonen − Elektronen. Elektronen abgeben → positiv.",
            quiz("Ein Magnesium-Atom (12 Protonen) gibt 2 Elektronen ab. Die Ladung ist …", listOf(c("+2"), c("−2"), c("0")), 0)),

        Experiment("a5", C, "Chlor wird zum Ion", "🏊", 9..10,
            "Chlor-Atome nehmen in Kochsalz gern ein Elektron auf. Auch Chlor wird so zum Ion – aber mit der anderen Ladung.",
            quiz("Ein Chlor-Atom (17 Protonen, 17 Elektronen) nimmt ein Elektron auf. Welche Ladung hat das Teilchen danach?", listOf(c("−1"), c("0"), c("+1")), 0),
            AtomSetup(AtomMode.ION, p = 17, n = 18, e = 17, targetCharge = -1, adjustP = false, adjustN = false),
            "Mache aus dem Chlor-Atom das Ion Cl⁻: Stelle die Elektronenzahl so ein, dass die Ladung −1 ist.",
            "Ladung = Protonen − Elektronen = 17 − 18 = −1. Das Teilchen heißt Chlorid-Ion, Cl⁻. Mit 18 Elektronen (2, 8, 8) hat es wie das Edelgas Argon eine volle Außenschale.",
            listOf("Nimmt ein Atom Elektronen auf, hat es mehr Elektronen als Protonen: negativ geladen.", "Nimmt ein Atom Elektronen auf, wird es positiv.", "Nimmt ein Atom Elektronen auf, wird es zu einem anderen Element."),
            "Elektronen aufnehmen → negatives Ion.",
            quiz("Ein Sauerstoff-Atom (8 Protonen) nimmt 2 Elektronen auf. Es hat danach … Elektronen und die Ladung …", listOf(c("10 Elektronen, Ladung −2"), c("6 Elektronen, Ladung +2"), c("10 Elektronen, Ladung +2")), 0)),

        Experiment("a6", C, "Die Edelgase", "🎈", 9..10,
            "Neon in Leuchtreklamen und Helium in Ballons reagieren fast nie mit anderen Stoffen. Warum? Weil ihre Außenschale voll ist. Wo stehen sie im Periodensystem?",
            quiz("Welches Element der Periode 2 hat eine volle Außenschale mit 8 Elektronen?", listOf(c("Fluor"), c("Neon"), c("Natrium")), 1),
            AtomSetup(AtomMode.PERIODIC, p = 6, n = 6, e = 6, targetGroup = 18, targetPeriod = 2, adjustN = false, adjustE = false),
            "Stelle die Protonenzahl so ein, dass ein Edelgas (Gruppe 18) der Periode 2 entsteht.",
            "Periode 2 heißt: zwei Elektronenschalen. Edelgas (Gruppe 18) heißt: Außenschale voll. Elektronen 2 + 8 = 10 Elektronen, also 10 Protonen: Neon (Ne). Fluor hat nur 7 Außenelektronen, Natrium hat schon eine dritte Schale.",
            listOf("Eine volle Außenschale (8 Elektronen) macht ein Atom reaktionsträge. In Periode 2 ist das Neon mit 2 + 8 = 10 Elektronen.", "Edelgase haben nur 1 Außenelektron.", "Edelgase stehen in Gruppe 1."),
            "Edelgase (Gruppe 18) haben eine volle Außenschale.",
            quiz("Welches Edelgas hat nur 2 Elektronen?", listOf(c("Helium"), c("Neon"), c("Argon")), 0)),

        Experiment("a7", C, "Alkalimetall in Periode 3", "🔥", 9..10,
            "Natrium und Kalium sind Metalle, die so weich sind, dass man sie mit einem Messer schneiden kann – und die mit Wasser heftig reagieren. Sie stehen in einer Gruppe, ganz links im Periodensystem.",
            quiz("Wie viele Außenelektronen hat ein Alkalimetall (Gruppe 1)?", listOf(c("1 Außenelektron"), c("2 Außenelektronen"), c("8 Außenelektronen")), 0),
            AtomSetup(AtomMode.PERIODIC, p = 6, n = 6, e = 6, targetGroup = 1, targetPeriod = 3, adjustN = false, adjustE = false),
            "Finde das Alkalimetall der Periode 3 (Gruppe 1, drei Schalen).",
            "Periode 3 heißt: drei Schalen (2, 8, …). Gruppe 1 heißt: 1 Außenelektron. Also 2 + 8 + 1 = 11 Elektronen und 11 Protonen: Natrium (Na).",
            listOf("Die Gruppe sagt die Zahl der Außenelektronen, die Periode die Zahl der Schalen. Gruppe 1, Periode 3: 2 + 8 + 1 = 11 → Natrium.", "Die Gruppe sagt die Zahl der Schalen.", "Die Periode sagt die Zahl der Außenelektronen."),
            "Periode = Zahl der Schalen. Hauptgruppe = Zahl der Außenelektronen (bei den Gruppen 1 und 2).",
            quiz("Lithium steht in Gruppe 1, Periode 2. Wie viele Elektronen hat es insgesamt?", listOf(c("3 Elektronen"), c("2 Elektronen"), c("8 Elektronen")), 0)),

        Experiment("a8", C, "Halogen in Periode 3", "🧪", 9..10,
            "Chlor, das Desinfektionsmittel im Schwimmbad, gehört zu den Halogenen. Ihnen fehlt nur ein Elektron zur vollen Außenschale.",
            quiz("Wie viele Außenelektronen hat ein Halogen (Gruppe 17)?", listOf(c("1 Außenelektron"), c("7 Außenelektronen"), c("8 Außenelektronen")), 1),
            AtomSetup(AtomMode.PERIODIC, p = 6, n = 6, e = 6, targetGroup = 17, targetPeriod = 3, adjustN = false, adjustE = false),
            "Finde das Halogen der Periode 3 (Gruppe 17, drei Schalen).",
            "Periode 3: drei Schalen (2, 8, …). Gruppe 17: 7 Außenelektronen. Also 2 + 8 + 7 = 17 Elektronen und 17 Protonen: Chlor (Cl). Mit einem Elektron mehr hätte es eine volle Außenschale – darum bildet es das Ion Cl⁻.",
            listOf("Gruppe 17 heißt 7 Außenelektronen; es fehlt eines zur vollen Schale. Periode 3: 2 + 8 + 7 = 17 → Chlor.", "Halogene haben 1 Außenelektron.", "Halogene haben eine volle Außenschale."),
            "Halogene (Gruppe 17) haben 7 Außenelektronen und nehmen gern eines auf.",
            quiz("Fluor steht über Chlor in Gruppe 17, Periode 2. Wie viele Protonen hat Fluor?", listOf(c("9 Protonen"), c("17 Protonen"), c("7 Protonen")), 0)),
    )

    private fun mixed(q: Quiz, shift: Int): Quiz {
        val numeric = q.choices.all { ch -> ch.text.firstOrNull()?.let { it.isDigit() || it == '−' || it == '+' } == true }
        if (numeric || q.choices.size < 2) return q
        val k = shift % q.choices.size
        val rotated = q.choices.drop(k) + q.choices.take(k)
        return q.copy(choices = rotated, answer = (q.answer - k + q.choices.size) % q.choices.size)
    }

    val atom: List<Experiment> = raw.mapIndexed { i, e -> e.copy(predict = mixed(e.predict, i), transfer = mixed(e.transfer, i + 1)) }
}
