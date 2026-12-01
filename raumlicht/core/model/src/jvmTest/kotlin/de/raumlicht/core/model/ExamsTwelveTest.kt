package de.raumlicht.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tetraeder-Zelt und Lagerhalle: Lösungen unabhängig nachgerechnet */
class ExamsTwelveTest {
    private val eps = 1e-9
    @Test fun tetraeder() {
        val E = ExamsTwelve
        assertEquals(E.tM.ints, ((E.tb + E.tc) * 0.5).ints)
        assertEquals(E.T_V.toDouble(), Math.abs((((E.tb - E.ta) cross (E.tc - E.ta)) dot (E.td - E.ta))) / 6, eps)
        assertEquals(E.T_V.toDouble(), (0.5 * 16.0) * 3 / 3, eps)           // ⅓ · Grundfläche (½ · 4 · 4) · Höhe 3
        listOf(E.tb, E.tc, E.td).forEach { assertEquals(E.T_C.toDouble(), E.tN dot it, eps) }
        assertTrue(Geo.parallel(((E.tc - E.tb) cross (E.td - E.tb)), E.tN))
        assertEquals(E.T_BD.toDouble(), (E.td - E.tb).length, eps)
    }
    @Test fun halle() {
        val E = ExamsTwelve
        listOf(E.hD, E.hC, E.hR1, E.hR2).forEach { assertEquals(E.H_C.toDouble(), E.hN dot it, eps) }
        assertTrue(Geo.parallel(((E.hC - E.hD) cross (E.hR1 - E.hD)), E.hN))
        assertEquals(E.H_ANGLE.toDouble(), Geo.angle(E.hN, V3(0, 0, 1)), 1e-9)
        assertEquals(E.H_V.toDouble(), 6.0 * 4 * 3 + 0.5 * 4 * 2 * 6, eps)
        assertEquals(E.hMid.ints, ((E.hR1 + E.hR2) * 0.5).ints)
    }
    @Test fun teileLoesbar() {
        for (id in listOf("tetraeder", "halle")) {
            val e = Exams.byId(id)!!; assertEquals(id, 12, e.maxPoints); assertEquals(4, e.parts.size)
            for (part in e.parts) { val l = part.level
                assertTrue("${l.id}: Lösung", l.evaluate(l.solution).success); assertTrue("${l.id}: Start löst nicht", !l.evaluate(l.start).success)
                assertTrue("${l.id}: Rechenweg", l.way.size >= 2 && l.tip.isNotBlank()) }
        }
    }
}
