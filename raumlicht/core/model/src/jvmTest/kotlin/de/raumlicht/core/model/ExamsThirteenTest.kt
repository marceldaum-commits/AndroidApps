package de.raumlicht.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

/** Kuppel und Seilkreuzung: Lösungen unabhängig nachgerechnet */
class ExamsThirteenTest {
    private val eps = 1e-9
    private val E = ExamsThirteen
    @Test fun kuppel() {
        val floor = V3(0, 0, 1)
        assertEquals(E.kFoot.ints, (E.kM - floor * (floor dot E.kM)).ints)          // Lotfuß auf x₃ = 0
        assertEquals(E.K_CIRCLE.toDouble(), sqrt(E.K_R.toDouble() * E.K_R - 3.0 * 3), eps)
        // Bodenkreis: ein Punkt auf Kugel und Boden hat Abstand 4 von F
        val onCircle = V3(8, 4, 0); assertEquals(E.K_R.toDouble(), (onCircle - E.kM).length, eps); assertEquals(E.K_CIRCLE.toDouble(), (onCircle - E.kFoot).length, eps)
        // Berührebene: T auf der Kugel, MT = n, c = n · T; zweiter Weg: Abstand der Ebene von M ist r
        assertEquals(E.K_R.toDouble(), (E.kT - E.kM).length, eps); assertEquals(E.kN.ints, (E.kT - E.kM).ints)
        assertEquals(E.K_C.toDouble(), E.kN dot E.kT, eps); assertEquals(E.K_R.toDouble(), Geo.distPointPlane(E.kM, E.kN, E.K_C.toDouble()), eps)
        assertEquals(E.K_D.toDouble(), E.K_R - (E.kQ - E.kM).length, eps)
    }
    @Test fun seilkreuz() {
        val ll = Geo.lineLine(E.sa, E.sad, E.sb, E.sbd)
        assertTrue(ll.relation == Relation.SKEW); assertEquals(E.S_REL, 2)
        assertEquals(E.S_ANGLE.toDouble(), Geo.angle(E.sad, E.sbd), eps)
        assertEquals(E.S_DIST.toDouble(), ll.distance, eps)
        // engste Stelle auf g: s = 1 → (2|1|2); zweite Rechnung: Abstand der Punkte g(s) zu h minimieren durch Probieren
        fun dist(s: Double) = Geo.distPointLine(E.sa + E.sad * s, E.sb, E.sbd)
        val best = (-30..60).map { it / 10.0 }.minBy { dist(it) }
        assertEquals(1.0, best, eps); assertEquals(E.sFoot.ints, (E.sa + E.sad * best).ints); assertEquals(E.S_DIST.toDouble(), dist(best), eps)
    }
    @Test fun teileLoesbar() {
        for (id in listOf("kuppel", "seilkreuz")) {
            val e = Exams.byId(id)!!; assertEquals(id, 12, e.maxPoints); assertEquals(4, e.parts.size)
            for (part in e.parts) { val l = part.level
                assertTrue("${l.id}: Lösung", l.evaluate(l.solution).success); assertTrue("${l.id}: Start löst nicht", !l.evaluate(l.start).success)
                assertTrue("${l.id}: Rechenweg", l.way.size >= 2 && l.tip.isNotBlank()) }
        }
    }
}
