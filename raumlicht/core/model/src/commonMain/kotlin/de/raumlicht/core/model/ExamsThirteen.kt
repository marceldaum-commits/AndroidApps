package de.raumlicht.core.model

import de.raumlicht.core.model.Families.col
import de.raumlicht.core.model.Part.Txt

/** Zwei weitere Abi-Prüfungen (seit 2.18.47): Kuppel, Seilkreuzung. [ExamsThirteenTest] rechnet jede Lösung unabhängig nach. */
internal object ExamsThirteen {
    private fun p(x: Int, y: Int, z: Int) = V3(x, y, z)
    private fun lineText(name: String, a: V3, d: V3, param: String = "t") = listOf(Txt("$name: x⃗ = "), col(a), Txt(" + $param · "), col(d))
    private fun number(id: String, title: String, mission: String, name: String, range: IntRange, solution: Int, tip: String, way: List<String>, given: String, objects: List<Obj>,
                       ok: String, what: String, mistakes: Map<Int, String> = emptyMap(), step: Int = 1, suffix: String = "", color: String = "pink") =
        ExamsTen.number(id, title, mission, name, range, solution, 0, tip, way, listOf(listOf(Txt(given))), objects, ok, mistakes, step = step, suffix = suffix, color = color, what = what)

    // ───────────── Kuppel: Kugel M(4|4|3), r = 5, Boden x₃ = 0 ─────────────
    val kM = p(4, 4, 3); const val K_R = 5
    val kFoot = p(4, 4, 0); const val K_CIRCLE = 4          // √(25 − 3²)
    val kT = p(7, 8, 3); val kN = p(3, 4, 0); const val K_C = 53
    val kQ = p(7, 4, 3); const val K_D = 2

    private val dome = run {
        val s = { listOf(Stage.sphere("kuppel", kM, K_R.toDouble(), "cyan")) }
        Exam("kuppel", "Kuppel", "🕌", "Eine Kuppel hat die Form einer Kugel um M(4|4|3) mit Radius 5. Der Boden ist die Ebene x₃ = 0.", listOf(
            ExamPart("a", 2, Families.point("abi-kuppel-a", 0, "Bodenkreis: Mitte", "Die Kugel schneidet den Boden in einem Kreis. Wo liegt sein Mittelpunkt F?", kFoot, hidden = true, name = "F",
                given = listOf(listOf(Txt("M(4|4|3)   Boden: x₃ = 0"))), tip = "F ist der Lotfußpunkt von M auf dem Boden: x₁ und x₂ von M, x₃ = 0.", way = listOf("Lot von M auf x₃ = 0: senkrecht nach unten", "F = (4|4|0)"),
                extras = { s() + Stage.plane("B", p(0, 0, 1), 0.0, "violet", "Boden") })),
            ExamPart("b", 3, number("abi-kuppel-b", "Bodenkreis: Radius", "Wie groß ist der Radius des Kreises, in dem die Kugel den Boden schneidet?", "ρ", 0..8, K_CIRCLE,
                tip = "Pythagoras im Dreieck M–F–Kreispunkt: ρ² = r² − d² mit d = Abstand von M zum Boden.", way = listOf("d = |3 − 0| = 3, r = 5", "ρ² = 25 − 9 = 16", "ρ = 4"),
                given = "M(4|4|3)   r = 5   Boden x₃ = 0", objects = s() + Stage.plane("B", p(0, 0, 1), 0.0, "violet", "Boden"), ok = "4 Einheiten.", what = "Der Radius", mistakes = mapOf(5 to "5 ist der Kugelradius. Der Bodenkreis ist kleiner: ρ² = 25 − 9."))),
            ExamPart("c", 4, number("abi-kuppel-c", "Berührebene", "Im Punkt T(7|8|3) liegt eine Ebene tangential an der Kugel an. Sie hat die Gleichung 3x₁ + 4x₂ = c. Bestimme c.", "c", 0..60, K_C,
                tip = "n⃗ = MT⃗ = (3|4|0) steht senkrecht auf der Berührebene. T einsetzen: c = n⃗ · T.", way = listOf("MT⃗ = (7|8|3) − (4|4|3) = (3|4|0), |MT⃗| = 5 = r ✓", "c = n⃗ · T = 3 · 7 + 4 · 8 + 0 · 3", "c = 21 + 32 = 53"),
                given = "M(4|4|3)   r = 5   T(7|8|3)", objects = s() + Stage.point("T", kT, "pink", "T"), ok = "c = 53 – die Ebene berührt die Kugel nur in T.", what = "Die Zahl c", color = "violet")),
            ExamPart("d", 3, number("abi-kuppel-d", "Abstand zur Wand", "Ein Strahler hängt im Punkt Q(7|4|3) in der Kuppel. Wie weit ist er von der Kuppelwand entfernt?", "d", 0..6, K_D,
                tip = "Abstand zum Mittelpunkt ausrechnen und vom Radius abziehen.", way = listOf("QM⃗ = (3|0|0), |QM⃗| = 3", "d = r − |QM⃗| = 5 − 3 = 2"),
                given = "Q(7|4|3)   M(4|4|3)   r = 5", objects = s() + Stage.point("Q", kQ, "yellow", "Q"), ok = "2 Einheiten.", what = "Der Abstand", mistakes = mapOf(3 to "3 ist der Abstand zur Mitte. Bis zur Wand sind es 5 − 3."))),
        ))
    }

    // ───────────── Seilkreuzung: zwei windschiefe Seile ─────────────
    val sa = p(1, 1, 2); val sad = p(1, 0, 0); val sb = p(2, 3, 6); val sbd = p(0, 1, 0)
    const val S_REL = 2             // 0 = parallel, 1 = schneiden sich, 2 = windschief
    const val S_ANGLE = 90; const val S_DIST = 4
    val sFoot = p(2, 1, 2)          // Punkt von g, der h am nächsten ist

    private val ropes = run {
        val lines = { listOf(Stage.fullLine("g", sa, sad, Bounds(), "cyan", "g"), Stage.fullLine("h", sb, sbd, Bounds(), "yellow", "h")) }
        Exam("seilkreuz", "Seilkreuzung", "🪢", "Zwei Seile hängen im Raum: g: x⃗ = (1|1|2) + s · (1|0|0) und h: x⃗ = (2|3|6) + t · (0|1|0).", listOf(
            ExamPart("a", 3, number("abi-seilkreuz-a", "Lage", "Wie liegen die Seile zueinander? 0 = parallel, 1 = schneiden sich, 2 = windschief.", "n", 0..2, S_REL,
                tip = "Sind die Richtungen Vielfache? Gibt es s und t mit g = h? Gleichsetzen: 1 + s = 2, 1 = 3 + t, 2 = 6.", way = listOf("(1|0|0) und (0|1|0) sind keine Vielfachen → nicht parallel", "Gleichsetzen: Zeile 3: 2 = 6 – ein Widerspruch", "kein Schnittpunkt → windschief"),
                given = "g: (1|1|2) + s · (1|0|0)   h: (2|3|6) + t · (0|1|0)", objects = lines(), ok = "2 – windschief: nicht parallel und ohne Schnittpunkt.", what = "Die Zahl", mistakes = mapOf(1 to "Beim Gleichsetzen ergibt Zeile 3 den Widerspruch 2 = 6: Es gibt keinen Schnittpunkt."))),
            ExamPart("b", 2, number("abi-seilkreuz-b", "Winkel", "Unter welchem Winkel sind die Seile zueinander ausgerichtet (Winkel der Richtungen)?", "α", 0..12, S_ANGLE / 15,
                tip = "cos α = |u⃗ · v⃗| : (|u⃗| · |v⃗|).", way = listOf("u⃗ · v⃗ = 1 · 0 + 0 · 1 + 0 · 0 = 0", "cos α = 0 → α = 90°"),
                given = "u⃗ = (1|0|0)   v⃗ = (0|1|0)", objects = lines(), ok = "90° – die Seile sind senkrecht zueinander ausgerichtet.", what = "Der Winkel", step = 15, suffix = "°", color = "yellow")),
            ExamPart("c", 3, number("abi-seilkreuz-c", "Abstand", "Wie groß ist der Abstand der beiden Seile?", "d", 0..8, S_DIST,
                tip = "n⃗ = u⃗ × v⃗, dann d = |(B − A) · n⃗| : |n⃗|.", way = listOf("n⃗ = (1|0|0) × (0|1|0) = (0|0|1), |n⃗| = 1", "B − A = (1|2|4)", "d = |(1|2|4) · (0|0|1)| : 1 = 4"),
                given = "A(1|1|2)   B(2|3|6)", objects = lines(), ok = "4 Meter – der Höhenunterschied.", what = "Der Abstand", mistakes = mapOf(6 to "6 ist die Höhe von B. Der Abstand der Seile ist der Unterschied der Höhen: 6 − 2."))),
            ExamPart("d", 4, Families.point("abi-seilkreuz-d", 0, "Engste Stelle", "An welchem Punkt von g kommt das Seil h am nächsten? (Gesucht ist der Punkt auf g.)", sFoot, hidden = true, name = "P",
                given = listOf(lineText("g", sa, sad, "s"), lineText("h", sb, sbd)), tip = "Der Verbindungsvektor g(s) − h(t) steht senkrecht auf beiden Richtungen: zwei Skalarprodukte gleich null.",
                way = listOf("g(s) − h(t) = (1 + s − 2 | 1 − 3 − t | 2 − 6) = (s − 1 | −2 − t | −4)", "· (1|0|0) = 0 → s = 1; · (0|1|0) = 0 → t = −2", "P = g(1) = (2|1|2)"), extras = { lines() })),
        ))
    }

    val all = listOf(dome, ropes)
}
