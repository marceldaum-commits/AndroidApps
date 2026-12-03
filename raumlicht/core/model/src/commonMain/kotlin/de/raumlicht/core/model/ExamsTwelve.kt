package de.raumlicht.core.model

import de.raumlicht.core.model.Part.Txt

/** Zwei weitere Abi-Prüfungen (seit 2.18.45): Tetraeder, Lagerhalle. [ExamsTwelveTest] rechnet jede Lösung unabhängig nach. */
internal object ExamsTwelve {
    private fun p(x: Int, y: Int, z: Int) = V3(x, y, z)
    private fun loop(vararg pts: V3) = pts.indices.map { pts[it] to pts[(it + 1) % pts.size] }
    private fun number(id: String, title: String, mission: String, name: String, range: IntRange, solution: Int, tip: String, way: List<String>, given: String, objects: List<Obj>,
                       ok: String, what: String, mistakes: Map<Int, String> = emptyMap(), step: Int = 1, suffix: String = "", color: String = "pink") =
        ExamsTen.number(id, title, mission, name, range, solution, 0, tip, way, listOf(listOf(Txt(given))), objects, ok, mistakes, step = step, suffix = suffix, color = color, what = what)

    // ───────────── Tetraeder ─────────────
    val ta = p(1, 1, 0); val tb = p(5, 1, 0); val tc = p(1, 5, 0); val td = p(1, 1, 3)
    val tM = p(3, 3, 0)                 // Mitte von BC
    const val T_V = 8                   // ⅙ · |(AB × AC) · AD| = ⅙ · 48
    val tN = p(3, 3, 4); const val T_C = 18   // Ebene BCD: 3x₁ + 3x₂ + 4x₃ = 18
    const val T_BD = 5                  // |BD| = |(−4|0|3)|

    private val tetra = run {
        val body = { listOf(Stage.edges("tetraeder", listOf(ta to tb, tb to tc, tc to ta, ta to td, tb to td, tc to td), "yellow", faces = listOf(listOf(ta, tb, td), listOf(tb, tc, td), listOf(tc, ta, td)))) }
        Exam("tetraeder", "Tetraeder-Zelt", "🔻", "Ein Zelt hat die Form eines Tetraeders mit A(1|1|0), B(5|1|0), C(1|5|0) und der Spitze D(1|1|3).", listOf(
            ExamPart("a", 2, Families.point("abi-tetraeder-a", 0, "Eingang", "Der Eingang liegt in der Mitte der Bodenkante BC. Wo?", tM, hidden = true, name = "M",
                given = listOf(listOf(Txt("B(5|1|0)   C(1|5|0)"))), tip = "M = ½ · (B + C).", way = listOf("x₁ = (5 + 1) : 2 = 3, x₂ = (1 + 5) : 2 = 3, x₃ = 0", "M(3|3|0)"), extras = { listOf(Stage.edges("grund", loop(ta, tb, tc), "yellow")) })),
            ExamPart("b", 3, number("abi-tetraeder-b", "Volumen", "Wie groß ist das Volumen des Zelts?", "V", 0..20, T_V,
                tip = "V = ⅙ · |(AB⃗ × AC⃗) · AD⃗|.", way = listOf("AB⃗ = (4|0|0), AC⃗ = (0|4|0), AD⃗ = (0|0|3)", "AB⃗ × AC⃗ = (0|0|16); (0|0|16) · (0|0|3) = 48", "V = ⅙ · 48 = 8"),
                given = "A(1|1|0)   B(5|1|0)   C(1|5|0)   D(1|1|3)", objects = body(), ok = "8 Kubikmeter.", what = "Das Volumen", mistakes = mapOf(48 to "48 ist das Spatprodukt. Beim Tetraeder kommt ⅙ dazu."))),
            ExamPart("c", 4, Families.plane("abi-tetraeder-c", 0, "Seitenfläche BCD", "Bestimme eine Koordinatengleichung der Ebene, in der die Seitenfläche BCD liegt.",
                listOf("B" to tb, "C" to tc, "D" to td), tN, T_C, tip = "n⃗ = BC⃗ × BD⃗ mit BC⃗ = (−4|4|0) und BD⃗ = (−4|0|3). Dann c = n⃗ · B.",
                way = listOf("BC⃗ × BD⃗ = (4·3 − 0·0 | 0·(−4) − (−4)·3 | (−4)·0 − 4·(−4)) = (12|12|16) = 4 · (3|3|4)", "E: 3x₁ + 3x₂ + 4x₃ = c; B einsetzen: c = 15 + 3 + 0 = 18", "Probe C: 3 + 15 = 18 ✓, D: 3 + 3 + 12 = 18 ✓"), extras = { body() })),
            ExamPart("d", 3, number("abi-tetraeder-d", "Kante BD", "Wie lang ist die Kante BD?", "d", 0..10, T_BD,
                tip = "|BD⃗| mit BD⃗ = D − B.", way = listOf("BD⃗ = (1|1|3) − (5|1|0) = (−4|0|3)", "|BD⃗| = √(16 + 0 + 9) = √25 = 5"),
                given = "B(5|1|0)   D(1|1|3)", objects = body(), ok = "5 Meter.", what = "Die Länge", mistakes = mapOf(7 to "7 ist 4 + 3. Die Länge ist die Wurzel aus der Summe der Quadrate."))),
        ))
    }

    // ───────────── Lagerhalle (Quader mit Satteldach) ─────────────
    val hD = p(0, 4, 3); val hC = p(6, 4, 3); val hR1 = p(0, 2, 5); val hR2 = p(6, 2, 5)
    val hN = p(0, 1, 1); const val H_C = 7          // Dachebene x₂ + x₃ = 7
    const val H_ANGLE = 45; const val H_V = 96      // Quader 6 · 4 · 3 = 72, Prisma ½ · 4 · 2 · 6 = 24
    val hMid = p(3, 2, 5)

    private val hall = run {
        val a = p(0, 0, 0); val b = p(6, 0, 0); val c = p(6, 4, 0); val d = p(0, 4, 0)
        val e = p(0, 0, 3); val f = p(6, 0, 3)
        val body = { listOf(Stage.edges("halle", loop(a, b, c, d) + loop(e, f, hC, hD) + listOf(a to e, b to f, c to hC, d to hD) + listOf(e to hR1, hD to hR1, f to hR2, hC to hR2, hR1 to hR2), "yellow")) }
        val roof = { listOf(Stage.plane("E", hN, H_C.toDouble(), "violet", "Dach")) }
        Exam("halle", "Lagerhalle", "🏭", "Eine Lagerhalle ist 6 lang, 4 breit und an den Wänden 3 hoch. Das Satteldach hat den First von R₁(0|2|5) nach R₂(6|2|5). Eine Dachfläche geht durch D′(0|4|3), C′(6|4|3) und R₁.", listOf(
            ExamPart("a", 4, Families.plane("abi-halle-a", 0, "Dachebene", "Bestimme eine Koordinatengleichung der Ebene E, in der diese Dachfläche liegt.", listOf("D′" to hD, "C′" to hC, "R₁" to hR1), hN, H_C,
                tip = "n⃗ = D′C′⃗ × D′R₁⃗ mit D′C′⃗ = (6|0|0) und D′R₁⃗ = (0|−2|2). Dann c = n⃗ · D′.",
                way = listOf("(6|0|0) × (0|−2|2) = (0·2 − 0·(−2) | 0·0 − 6·2 | 6·(−2) − 0·0) = (0|−12|−12) = −12 · (0|1|1)", "E: x₂ + x₃ = c; D′ einsetzen: c = 4 + 3 = 7", "Probe R₁: 2 + 5 = 7 ✓"), extras = { body() })),
            ExamPart("b", 3, number("abi-halle-b", "Neigung", "Unter welchem Winkel ist die Dachfläche gegen den Boden (x₃ = 0) geneigt?", "α", 0..12, H_ANGLE / 15,
                tip = "Winkel zwischen den Ebenen = Winkel zwischen den Normalen: cos α = |n⃗₁ · n⃗₂| : (|n⃗₁| · |n⃗₂|).", way = listOf("n⃗₁ = (0|1|1), n⃗₂ = (0|0|1): n⃗₁ · n⃗₂ = 1, |n⃗₁| = √2, |n⃗₂| = 1", "cos α = 1 : √2 ≈ 0,707", "α = 45°"),
                given = "E: x₂ + x₃ = 7   Boden: x₃ = 0", objects = body() + roof(), ok = "45° – die Dachfläche steigt auf 2 Meter Breite um 2 Meter.", what = "Der Winkel", step = 15, suffix = "°", color = "yellow")),
            ExamPart("c", 3, number("abi-halle-c", "Volumen", "Wie groß ist das Volumen der Halle (Quader und Dachraum)?", "V", 0..120, H_V,
                tip = "Quader 6 · 4 · 3 plus Dreiecksprisma: Dreiecksfläche (Breite 4, Dachhöhe 2) mal Länge 6.", way = listOf("Quader: 6 · 4 · 3 = 72", "Dreieck: ½ · 4 · 2 = 4, Prisma: 4 · 6 = 24", "V = 72 + 24 = 96"),
                given = "Länge 6, Breite 4, Wandhöhe 3, Firsthöhe 5", objects = body(), ok = "96 Kubikmeter.", what = "Das Volumen", mistakes = mapOf(72 to "72 ist nur der Quader. Der Dachraum kommt noch dazu."))),
            ExamPart("d", 2, Families.point("abi-halle-d", 0, "Firstmitte", "Wo liegt die Mitte des Firsts R₁R₂?", hMid, hidden = true, name = "M",
                given = listOf(listOf(Txt("R₁(0|2|5)   R₂(6|2|5)"))), tip = "M = ½ · (R₁ + R₂).", way = listOf("x₁ = (0 + 6) : 2 = 3, x₂ = 2, x₃ = 5", "M(3|2|5)"), extras = { body() })),
        ))
    }

    val all = listOf(tetra, hall)
}
