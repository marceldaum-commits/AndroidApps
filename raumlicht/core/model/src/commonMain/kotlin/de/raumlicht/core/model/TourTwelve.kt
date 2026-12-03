package de.raumlicht.core.model

import de.raumlicht.core.model.Part.Txt

/**
 * Kapitel 29: Körper im Raum – Quader, Prisma, Pyramide, Tetraeder, Spat: Ecken, Längen, Flächen, Volumen.
 * Jede Aufgabe ist von Hand durchgerechnet; [TourTwelveTest] rechnet unabhängig nach.
 */
internal object TourTwelve {
    private fun p(x: Int, y: Int, z: Int) = V3(x, y, z)
    private fun loop(vararg pts: V3) = pts.indices.map { pts[it] to pts[(it + 1) % pts.size] }
    private fun num(id: String, title: String, mission: String, name: String, range: IntRange, solution: Int, tip: String, way: List<String>, given: String, objects: List<Obj>,
                    ok: String, mistakes: Map<Int, String> = emptyMap(), what: String = "Der Wert", abi: Boolean = false) =
        ExamsTen.number(id, title, mission, name, range, solution, 0, tip, way, listOf(listOf(Txt(given))), objects, ok, mistakes, what = what, chapter = 29, abi = abi)

    /** Quader aus Ecke [a] und drei Kantenvektoren */
    fun box(a: V3, u: V3, v: V3, w: V3): List<Pair<V3, V3>> {
        val c = listOf(a, a + u, a + u + v, a + v); val t = c.map { it + w }
        return loop(*c.toTypedArray()) + loop(*t.toTypedArray()) + c.indices.map { c[it] to t[it] }
    }

    // 29-1 Quader: G = A + AB + AD + AE
    val q1a = p(1, 1, 0); val q1u = p(4, 0, 0); val q1v = p(0, 2, 0); val q1w = p(0, 0, 2); val q1g = p(5, 3, 2)
    // 29-2 Raumdiagonale 2 · 3 · 6 → 7
    val q2a = p(1, 1, 0); val q2u = p(2, 0, 0); val q2v = p(0, 3, 0); val q2w = p(0, 0, 6); const val D2 = 7
    // 29-3 Dreiecksprisma: A(1|1|0), B(5|1|0), C(1|4|0), Höhe 4 → V = 24
    val p3a = p(1, 1, 0); val p3b = p(5, 1, 0); val p3c = p(1, 4, 0); const val H3 = 4; const val V3_ = 24
    // 29-4 Tetraeder A(1|1|0), B(5|1|0), C(1|4|0), D(1|1|3): V = 1/6 |(AB × AC) · AD| = 6
    val t4a = p(1, 1, 0); val t4b = p(5, 1, 0); val t4c = p(1, 4, 0); val t4d = p(1, 1, 3); const val V4 = 6
    // 29-5 Oberfläche des Quaders 2 · 3 · 6 → 72
    const val O5 = 72
    // 29-6 Dreieck ABS: A(0|0|0), B(6|0|0), S(3|3|4) → Fläche 15
    val s6a = p(0, 0, 0); val s6b = p(6, 0, 0); val s6s = p(3, 3, 4); const val F6 = 15
    // 29-7 Schwerpunkt eines Tetraeders: A(1|1|0), B(5|1|0), C(1|5|0), D(1|1|4) → (2|2|1)
    val t7a = p(1, 1, 0); val t7b = p(5, 1, 0); val t7c = p(1, 5, 0); val t7d = p(1, 1, 4); val t7s = p(2, 2, 1)
    // 29-8 Spat: AB = (3|0|0), AD = (1|2|0), AE = (0|0|2) → V = |(AB × AD) · AE| = 12
    val sp8a = p(1, 1, 0); val sp8u = p(3, 0, 0); val sp8v = p(1, 2, 0); val sp8w = p(0, 0, 2); const val V8 = 12

    private val ch29 = listOf(
        Families.point("29-1", 29, "Quader: die fehlende Ecke", "Ein Quader steht auf dem Boden: A(1|1|0), B(5|1|0), D(1|3|0) und E(1|1|2) sind gegeben. Wo liegt die Ecke G, die A genau gegenüberliegt (schräg oben)?",
            q1g, hidden = true, name = "G", given = listOf(listOf(Txt("A(1|1|0)   B(5|1|0)   D(1|3|0)   E(1|1|2)"))),
            tip = "Von A aus drei Wege nacheinander: AB⃗, AD⃗ und AE⃗. G = A + AB⃗ + AD⃗ + AE⃗.",
            way = listOf("AB⃗ = (4|0|0), AD⃗ = (0|2|0), AE⃗ = (0|0|2)", "G = A + AB⃗ + AD⃗ + AE⃗ = (1 + 4 + 0 + 0 | 1 + 0 + 2 + 0 | 0 + 0 + 0 + 2)", "G(5|3|2)"),
            extras = { listOf(Stage.edges("kanten", listOf(q1a to q1a + q1u, q1a to q1a + q1v, q1a to q1a + q1w), "yellow")) },   // nur die drei Kanten von A: G soll gerechnet werden
            mistakes = listOf(p(5, 3, 0) to "Das ist die Ecke C auf dem Boden. G liegt noch 2 höher: x₃ = 0 + 2.")),
        num("29-2", "Raumdiagonale", "Die Kanten des Quaders sind 2, 3 und 6 lang. Wie lang ist die Raumdiagonale von A nach G?", "d", 0..10, D2,
            tip = "Zwei Mal Pythagoras in einem: d = √(a² + b² + c²).", way = listOf("AG⃗ = (2|3|6)", "d² = 2² + 3² + 6² = 4 + 9 + 36 = 49", "d = √49 = 7"),
            given = "Kanten 2, 3 und 6", objects = listOf(Stage.edges("quader", box(q2a, q2u, q2v, q2w), "yellow"), Stage.vector("diag", q2a, q2a + q2u + q2v + q2w, "pink", "d")),
            ok = "7 – eine ganze Zahl, weil 2² + 3² + 6² = 7².", what = "Die Länge", mistakes = mapOf(11 to "11 ist 2 + 3 + 6. Die Diagonale ist die Wurzel aus der Summe der Quadrate.")),
        num("29-3", "Dreiecksprisma", "Ein Prisma hat die Grundfläche A(1|1|0), B(5|1|0), C(1|4|0) und ist 4 hoch. Wie groß ist das Volumen?", "V", 0..40, V3_,
            tip = "V = Grundfläche · Höhe. Die Grundfläche ist ein Dreieck: G = ½ · |AB⃗ × AC⃗|.",
            way = listOf("AB⃗ = (4|0|0), AC⃗ = (0|3|0), AB⃗ × AC⃗ = (0|0|12)", "G = ½ · 12 = 6", "V = 6 · 4 = 24"),
            given = "A(1|1|0)   B(5|1|0)   C(1|4|0)   Höhe 4", objects = listOf(Stage.edges("prisma", loop(p3a, p3b, p3c) + loop(p3a + p(0, 0, H3), p3b + p(0, 0, H3), p3c + p(0, 0, H3)) + listOf(p3a, p3b, p3c).map { it to it + p(0, 0, H3) }, "yellow")),
            ok = "24 Volumeneinheiten.", what = "Das Volumen", mistakes = mapOf(48 to "48 wäre das Volumen eines Quaders. Ein Dreiecksprisma hat nur die halbe Grundfläche.")),
        num("29-4", "Tetraeder", "Eine Spitze D(1|1|3) sitzt über der Dreiecksfläche A(1|1|0), B(5|1|0), C(1|4|0). Wie groß ist das Volumen des Tetraeders ABCD?", "V", 0..20, V4,
            tip = "V = ⅙ · |(AB⃗ × AC⃗) · AD⃗| (Spatprodukt).", way = listOf("AB⃗ × AC⃗ = (4|0|0) × (0|3|0) = (0|0|12)", "(0|0|12) · AD⃗ = (0|0|12) · (0|0|3) = 36", "V = ⅙ · 36 = 6"),
            given = "A(1|1|0)   B(5|1|0)   C(1|4|0)   D(1|1|3)",
            objects = listOf(Stage.edges("tetraeder", listOf(t4a to t4b, t4b to t4c, t4c to t4a, t4a to t4d, t4b to t4d, t4c to t4d), "yellow", faces = listOf(listOf(t4a, t4b, t4d), listOf(t4b, t4c, t4d), listOf(t4c, t4a, t4d)))),
            ok = "6 – ein Sechstel des Spats.", what = "Das Volumen", mistakes = mapOf(36 to "36 ist das Spatprodukt. Beim Tetraeder kommt noch ⅙ dazu.", 12 to "12 ist AB⃗ × AC⃗ in der Höhe. Rechne mit AD⃗ weiter und nimm dann ⅙.")),
        num("29-5", "Oberfläche", "Die Kanten des Quaders sind 2, 3 und 6 lang. Wie groß ist seine Oberfläche?", "O", 0..100, O5,
            tip = "Sechs Rechtecke, je zwei gleich: O = 2 · (ab + ac + bc).", way = listOf("ab = 2 · 3 = 6, ac = 2 · 6 = 12, bc = 3 · 6 = 18", "Summe: 6 + 12 + 18 = 36", "O = 2 · 36 = 72"),
            given = "Kanten 2, 3 und 6", objects = listOf(Stage.edges("quader", box(q2a, q2u, q2v, q2w), "yellow")),
            ok = "72 Flächeneinheiten.", what = "Die Oberfläche", mistakes = mapOf(36 to "36 ist die halbe Oberfläche (drei Rechteckpaare, aber jedes Paar zählt zweimal).")),
        num("29-6", "Seitenfläche der Pyramide", "Eine Pyramide hat die Spitze S(3|3|4) über A(0|0|0), B(6|0|0), C(6|6|0), D(0|6|0). Wie groß ist die Seitenfläche ABS?", "F", 0..30, F6,
            tip = "F = ½ · |AB⃗ × AS⃗|.", way = listOf("AB⃗ = (6|0|0), AS⃗ = (3|3|4), AB⃗ × AS⃗ = (0|−24|18)", "|AB⃗ × AS⃗| = √(576 + 324) = √900 = 30", "F = ½ · 30 = 15"),
            given = "A(0|0|0)   B(6|0|0)   S(3|3|4)",
            objects = listOf(Stage.edges("pyramide", loop(s6a, s6b, p(6, 6, 0), p(0, 6, 0)) + listOf(s6a, s6b, p(6, 6, 0), p(0, 6, 0)).map { it to s6s }, "yellow", faces = listOf(listOf(s6a, s6b, s6s)))),
            ok = "15 Flächeneinheiten.", what = "Die Fläche", mistakes = mapOf(30 to "30 ist die Fläche des Parallelogramms. Beim Dreieck kommt die Hälfte.")),
        Families.point("29-7", 29, "Schwerpunkt des Tetraeders", "Ein Tetraeder hat die Ecken A(1|1|0), B(5|1|0), C(1|5|0), D(1|1|4). Wo liegt sein Schwerpunkt?",
            t7s, hidden = true, name = "S", given = listOf(listOf(Txt("A(1|1|0)   B(5|1|0)   C(1|5|0)   D(1|1|4)"))),
            tip = "Der Schwerpunkt ist der Mittelwert aller vier Ecken: S = ¼ · (A + B + C + D).",
            way = listOf("A + B + C + D = (1 + 5 + 1 + 1 | 1 + 1 + 5 + 1 | 0 + 0 + 0 + 4) = (8|8|4)", "S = ¼ · (8|8|4)", "S(2|2|1)"),
            extras = { listOf(Stage.edges("tetraeder", listOf(t7a to t7b, t7b to t7c, t7c to t7a, t7a to t7d, t7b to t7d, t7c to t7d), "yellow")) },
            mistakes = listOf(p(3, 3, 2) to "Das wäre ½ · (A + B + C + D) geteilt durch 2 statt 4. Es sind vier Ecken: durch 4.")),
        num("29-8", "Abi-Check: Spat", "Ein Spat (schiefer Quader) hat von A(1|1|0) aus die Kanten AB⃗ = (3|0|0), AD⃗ = (1|2|0) und AE⃗ = (0|0|2). Wie groß ist sein Volumen?", "V", 0..30, V8,
            tip = "Das Volumen eines Spats ist der Betrag des Spatprodukts: V = |(AB⃗ × AD⃗) · AE⃗|.", way = listOf("AB⃗ × AD⃗ = (3|0|0) × (1|2|0) = (0|0|6)", "(0|0|6) · AE⃗ = (0|0|6) · (0|0|2) = 12", "V = |12| = 12"),
            given = "A(1|1|0)   AB⃗ = (3|0|0)   AD⃗ = (1|2|0)   AE⃗ = (0|0|2)", objects = listOf(Stage.edges("spat", box(sp8a, sp8u, sp8v, sp8w), "yellow")),
            ok = "12 Volumeneinheiten.", what = "Das Volumen", abi = true, mistakes = mapOf(6 to "6 ist nur die Grundfläche (Betrag von AB⃗ × AD⃗). Mit der Höhe 2 mal nehmen.")),
    )

    val chapters = listOf(
        Chapter(29, "Körper im Raum", "Quader, Prisma, Pyramide, Tetraeder und Spat: Ecken, Längen, Flächen und Volumen", "Bauhof", "📦", "green", listOf(
            "Im Bauhof liegen Körper aus Kanten und Flächen. Du findest Ecken, misst Längen und rechnest Flächen und Volumen.",
            "Das Kreuzprodukt macht Flächen (Betrag), das Spatprodukt macht Volumen: für Dreieck, Pyramide, Tetraeder und Spat.",
            "Raumdiagonale und Schwerpunkt brauchst du immer wieder – auch im Abi."), ch29),
    )
}
