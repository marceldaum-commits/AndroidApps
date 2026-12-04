package de.raumlicht.core.model

import de.raumlicht.core.model.Families.col
import de.raumlicht.core.model.Part.Num
import de.raumlicht.core.model.Part.Txt

/**
 * Kapitel 30: Geraden- und Ebenenscharen – ein Parameter a, viele Geraden bzw. Ebenen: Welche passt?
 * Jede Aufgabe ist von Hand durchgerechnet; [TourThirteenTest] probiert alle Werte von a durch und prüft, dass genau einer passt.
 */
internal object TourThirteen {
    private fun p(x: Int, y: Int, z: Int) = V3(x, y, z)
    private fun eq(name: String, n: V3, c: Int) = listOf(Txt("$name: ${Geo.planeText(n, c)}"))
    private fun pl(id: String, n: V3, c: Int, color: String, label: String) = Stage.plane(id, n, c.toDouble(), color, label)

    private fun scharScalar(id: String, title: String, mission: String, range: IntRange, solution: Int, tip: String, way: List<String>, formula: (Int) -> List<List<Part>>,
                             objects: (Int) -> List<Obj>, ok: String, mistakes: Map<Int, String> = emptyMap(), abi: Boolean = false) =
        Families.scalar(id, 30, title, mission, "a", range, solution, 0, tip, way, "yellow", abi = abi, formula = formula, objects = { a, _ -> objects(a) },
            check = { a -> Families.compare(a, solution, "Die Zahl a", ok, mistakes) })

    /** Gerade mit einer Richtung, deren eine Zahl der Parameter a ist: [pre] a [post] */
    private fun lineA(name: String, a: V3, pre: String, v: Int, post: String, param: String = "t") =
        listOf(Txt("$name: x⃗ = "), col(a), Txt(" + $param · ($pre"), Num(Geo.num(v), "a"), Txt("$post)"))

    // 30-1: g_a: (0|0|0) + t · (3|a|1) parallel zu E: x₁ + 2x₂ − x₃ = 4
    val e1n = p(1, 2, -1); const val E1C = 4; val a1 = p(0, 0, 0); fun d1(a: Int) = p(3, a, 1); const val S1 = -1
    // 30-2: g_a: (0|0|0) + t · (a|1|2) geht durch P(4|2|4)
    val a2 = p(0, 0, 0); fun d2(a: Int) = p(a, 1, 2); val p2 = p(4, 2, 4); const val S2 = 2
    // 30-3: g_a: (1|1|1) + t · (a|2|1) senkrecht zu w = (1|1|−5)
    val a3 = p(1, 1, 1); fun d3(a: Int) = p(a, 2, 1); val w3 = p(1, 1, -5); const val S3 = 3
    // 30-4: E_a: x₁ + a·x₂ + x₃ = 11 geht durch P(1|2|2)
    fun n4(a: Int) = p(1, a, 1); const val C4 = 11; val p4 = p(1, 2, 2); const val S4 = 4
    // 30-5: E_a: a·x₁ + 2x₂ + x₃ = 3 parallel zu F: 6x₁ + 2x₂ + x₃ = 9
    fun n5(a: Int) = p(a, 2, 1); const val C5 = 3; val f5n = p(6, 2, 1); const val F5C = 9; const val S5 = 6
    // 30-6: E_a: x₁ + a·x₂ + 2x₃ = 1 senkrecht zu F: 3x₁ − x₂ + x₃ = 0
    fun n6(a: Int) = p(1, a, 2); const val C6 = 1; val f6n = p(3, -1, 1); const val S6 = 5
    // 30-7: g_a: (2|1|0) + t · (2|a|−2) liegt in E: x₁ + 2x₂ − x₃ = 4
    val a7 = p(2, 1, 0); fun d7(a: Int) = p(2, a, -2); const val S7 = -2
    // 30-8: E_a: a·x₁ + 2x₂ + 2x₃ = 12 hat Abstand 4 vom Ursprung (a > 0)
    fun n8(a: Int) = p(a, 2, 2); const val C8 = 12; const val S8 = 1

    private val ch30 = listOf(
        scharScalar("30-1", "Parallele Schar", "Alle Strahlen g_a starten im Ursprung, nur die zweite Richtungszahl a ist frei. Für welches a läuft g_a parallel zur Scheibe E (und nicht in ihr)?", -4..4, S1,
            tip = "Parallel heißt n⃗ · d⃗ = 0. Setze n⃗ = (1|2|−1) und d⃗ = (3|a|1) ein und löse nach a.",
            way = listOf("n⃗ · d⃗ = 1 · 3 + 2 · a + (−1) · 1 = 2 + 2a", "2 + 2a = 0 → a = −1", "Probe: Ursprung in E: 0 ≠ 4 → g₋₁ liegt nicht in E, sondern ist echt parallel"),
            formula = { a -> listOf(lineA("g_a", a1, "3 | ", a, " | 1"), eq("E", e1n, E1C)) },
            objects = { a -> listOf(pl("E", e1n, E1C, "violet", "E"), Stage.fullLine("g", a1, d1(a), Bounds(), "cyan", "g_a")) },
            ok = "a = −1 – dann steht d⃗ senkrecht auf n⃗, und der Ursprung liegt nicht in E: echt parallel.",
            mistakes = mapOf(1 to "Mit a = 1 ist n⃗ · d⃗ = 2 + 2 = 4 ≠ 0: Der Strahl stößt durch die Scheibe.")),
        scharScalar("30-2", "Welcher Strahl trifft?", "Die Strahlen g_a starten im Ursprung. Für welches a trifft g_a den Punkt P(4|2|4)?", -2..6, S2,
            tip = "P auf g_a heißt: (a·t | t | 2t) = (4|2|4). Die zweite Zeile verrät t.",
            way = listOf("Zeile 2: t = 2", "Zeile 3: 2t = 4 ✓", "Zeile 1: a · 2 = 4 → a = 2"),
            formula = { a -> listOf(lineA("g_a", a2, "", a, " | 1 | 2"), listOf(Txt("P(4|2|4)"))) },
            objects = { a -> listOf(Stage.fullLine("g", a2, d2(a), Bounds(), "cyan", "g_a"), Stage.point("P", p2, "pink", "P(4|2|4)")) },
            ok = "a = 2 – t = 2 passt in allen drei Zeilen.",
            mistakes = mapOf(4 to "Mit a = 4 stimmt die erste Zeile erst bei t = 1, aber die zweite verlangt t = 2.")),
        scharScalar("30-3", "Senkrechte Schar", "Die Strahlen g_a starten in (1|1|1). Für welches a steht g_a senkrecht auf dem Mast mit Richtung w⃗ = (1|1|−5)?", -4..6, S3,
            tip = "Senkrecht heißt: Skalarprodukt der Richtungen ist null. d⃗ · w⃗ = 0.",
            way = listOf("d⃗ · w⃗ = a · 1 + 2 · 1 + 1 · (−5) = a − 3", "a − 3 = 0 → a = 3", "Probe: (3|2|1) · (1|1|−5) = 3 + 2 − 5 = 0 ✓"),
            formula = { a -> listOf(lineA("g_a", a3, "", a, " | 2 | 1"), listOf(Txt("w⃗ = (1|1|−5)"))) },
            objects = { a -> listOf(Stage.fullLine("g", a3, d3(a), Bounds(), "cyan", "g_a"), Stage.vector("w", a3, a3 + w3 * 0.4, "pink", "w⃗"), Stage.point("A", a3, "white", "A")) },
            ok = "a = 3 – das Skalarprodukt ist null: senkrecht.",
            mistakes = mapOf(-3 to "Mit a = −3 wäre a + 2 − 5 = −6. Du musst a − 3 = 0 lösen, nicht a + 3 = 0.")),
        scharScalar("30-4", "Welche Scheibe der Schar?", "Die Scheiben E_a unterscheiden sich in der Zahl vor x₂. Für welches a geht E_a durch den Punkt P(1|2|2)?", 0..8, S4,
            tip = "P einsetzen: 1 + a · 2 + 2 = 11. Dann nach a lösen.",
            way = listOf("P in E_a: 1 + a · 2 + 2 = 11", "3 + 2a = 11 → 2a = 8", "a = 4"),
            formula = { a -> listOf(listOf(Txt("E_a: x₁ + "), Num(Geo.num(a), "a"), Txt("x₂ + x₃ = $C4")), listOf(Txt("P(1|2|2)"))) },
            objects = { a -> listOf(pl("E", n4(a), C4, "violet", "E_a"), Stage.point("P", p4, "pink", "P(1|2|2)")) },
            ok = "a = 4 – P liegt in der Scheibe.",
            mistakes = mapOf(8 to "8 ist 2a. Teile noch durch 2: a = 4.")),
        scharScalar("30-5", "Parallele Scheiben", "Für welches a ist E_a parallel zur festen Scheibe F (und nicht dieselbe)?", 0..8, S5,
            tip = "Parallel heißt: n⃗_a ist ein Vielfaches von n⃗_F. Die Zahlen 2 und 1 stimmen schon überein – also muss auch a gleich der ersten Zahl von F sein.",
            way = listOf("n⃗_a = (a|2|1), n⃗_F = (6|2|1); zweite und dritte Zahl gleich (Faktor 1)", "a = 6, damit n⃗_a = n⃗_F", "rechte Seite 3 ≠ 9 → verschoben, nicht identisch"),
            formula = { a -> listOf(listOf(Txt("E_a: "), Num(Geo.num(a), "a"), Txt("x₁ + 2x₂ + x₃ = $C5")), eq("F", f5n, F5C)) },
            objects = { a -> listOf(pl("E", n5(a), C5, "violet", "E_a"), pl("F", f5n, F5C, "cyan", "F")) },
            ok = "a = 6 – gleiche Richtung, verschobene Scheibe.",
            mistakes = mapOf(3 to "3 ist die rechte Seite von E_a. Gesucht ist die Zahl vor x₁, damit n⃗_a gleich (6|2|1) wird.")),
        scharScalar("30-6", "Senkrechte Scheiben", "Für welches a stehen E_a und F senkrecht aufeinander?", 0..8, S6,
            tip = "Zwei Ebenen stehen senkrecht, wenn ihre Normalenvektoren senkrecht stehen: n⃗_a · n⃗_F = 0.",
            way = listOf("n⃗_a · n⃗_F = 1 · 3 + a · (−1) + 2 · 1 = 5 − a", "5 − a = 0 → a = 5", "Probe: (1|5|2) · (3|−1|1) = 3 − 5 + 2 = 0 ✓"),
            formula = { a -> listOf(listOf(Txt("E_a: x₁ + "), Num(Geo.num(a), "a"), Txt("x₂ + 2x₃ = $C6")), eq("F", f6n, 0)) },
            objects = { a -> listOf(pl("E", n6(a), C6, "violet", "E_a"), pl("F", f6n, 0, "cyan", "F")) },
            ok = "a = 5 – die Normalenvektoren stehen senkrecht, also auch die Scheiben.",
            mistakes = mapOf(1 to "Mit a = 1 ist das Skalarprodukt 3 − 1 + 2 = 4 ≠ 0.")),
        scharScalar("30-7", "Wunschrichtung in der Schar", "Der Strahl g_a startet in A(2|1|0), und A liegt schon in der Scheibe E. Für welches a liegt ganz g_a in E?", -4..4, S7,
            tip = "A liegt in E (Punktprobe). Dann liegt g_a in E genau dann, wenn n⃗ · d⃗ = 0.",
            way = listOf("A in E: 2 + 2 · 1 − 0 = 4 ✓", "n⃗ · d⃗ = 1 · 2 + 2 · a + (−1) · (−2) = 4 + 2a", "4 + 2a = 0 → a = −2"),
            formula = { a -> listOf(lineA("g_a", a7, "2 | ", a, " | −2"), eq("E", e1n, E1C)) },
            objects = { a -> listOf(pl("E", e1n, E1C, "violet", "E"), Stage.fullLine("g", a7, d7(a), Bounds(), "cyan", "g_a"), Stage.point("A", a7, "cyan", "A")) },
            ok = "a = −2 – der Strahl bleibt in der Scheibe.",
            mistakes = mapOf(2 to "Mit a = 2 ist n⃗ · d⃗ = 8 ≠ 0 – du hast das Vorzeichen verloren: 4 + 2a = 0.")),
        scharScalar("30-8", "Abi-Check: Abstand der Schar", "Die Scheiben E_a hängen im Raum. Für welches a > 0 ist E_a genau 4 Einheiten vom Ursprung entfernt?", 0..6, S8,
            tip = "Hessesche Normalform: d = |c| : |n⃗| mit |n⃗| = √(a² + 4 + 4). Setze d = 4.",
            way = listOf("d = 12 : √(a² + 8) = 4", "√(a² + 8) = 3 → a² + 8 = 9", "a² = 1, wegen a > 0: a = 1"),
            formula = { a -> listOf(listOf(Txt("E_a: "), Num(Geo.num(a), "a"), Txt("x₁ + 2x₂ + 2x₃ = $C8")), listOf(Txt("d(O, E_a) = |c| : |n⃗| = 4"))) },
            objects = { a -> listOf(pl("E", n8(a), C8, "violet", "E_a"), Stage.point("O", p(0, 0, 0), "white", "O")) },
            ok = "a = 1 – 12 : 3 = 4.", abi = true,
            mistakes = mapOf(3 to "Bei a = 3 ist |n⃗| = √17 und d = 12 : √17 ≈ 2,9.")),
    )

    val chapters = listOf(
        Chapter(30, "Geraden- und Ebenenscharen", "ein Parameter a, viele Geraden und Ebenen: Welche passt zum Ziel?", "Lichtorgel", "🎛️", "pink", listOf(
            "In der Lichtorgel hängt eine ganze Schar von Strahlen und Scheiben. Ein Regler a verändert sie – du findest den Wert, der passt.",
            "Immer dasselbe Verfahren: die gewünschte Eigenschaft als Gleichung mit a aufschreiben (Skalarprodukt null, Punktprobe, Vielfaches) und nach a lösen.",
            "Danach die Probe: Passt a wirklich in allen Zeilen?"), ch30),
    )
}
