package de.raumlicht.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

/** Kapitel 29 (Körper im Raum): jede Lösung unabhängig nachgerechnet */
class TourTwelveTest {
    private val eps = 1e-9
    private fun det(a: V3, b: V3, c: V3) = (a cross b) dot c
    @Test fun koerper() {
        val T = TourTwelve
        assertEquals(T.q1g.ints, (T.q1a + T.q1u + T.q1v + T.q1w).ints)
        assertEquals(T.D2.toDouble(), (T.q2u + T.q2v + T.q2w).length, eps)
        // Prisma: ½ · |AB × AC| · h
        val g = 0.5 * ((T.p3b - T.p3a) cross (T.p3c - T.p3a)).length
        assertEquals(6.0, g, eps); assertEquals(T.V3_.toDouble(), g * T.H3, eps)
        // Tetraeder: ⅙ · |Spatprodukt|, zweite Rechnung: ⅓ · Grundfläche · Höhe
        assertEquals(T.V4.toDouble(), Math.abs(det(T.t4b - T.t4a, T.t4c - T.t4a, T.t4d - T.t4a)) / 6, eps)
        assertEquals(T.V4.toDouble(), 6.0 * 3 / 3, eps)
        // Oberfläche 2 · (ab + ac + bc) mit 2, 3, 6; zweite Rechnung: sechs Rechtecke einzeln
        assertEquals(T.O5.toDouble(), 2.0 * (2 * 3 + 2 * 6 + 3 * 6), eps); assertEquals(T.O5.toDouble(), 2.0 * 6 + 2.0 * 12 + 2.0 * 18, eps)
        // Pyramidenseite: Dreiecksfläche zwei Wege – Kreuzprodukt und Heron
        val ab = T.s6b - T.s6a; val `as` = T.s6s - T.s6a; val bs = T.s6s - T.s6b
        assertEquals(T.F6.toDouble(), 0.5 * (ab cross `as`).length, eps)
        val a = ab.length; val b = `as`.length; val c = bs.length; val s = (a + b + c) / 2
        assertEquals(T.F6.toDouble(), sqrt(s * (s - a) * (s - b) * (s - c)), 1e-9)
        // Schwerpunkt des Tetraeders = Mittelwert der Ecken
        assertEquals(T.t7s.ints, ((T.t7a + T.t7b + T.t7c + T.t7d) * 0.25).ints)
        // Spat
        assertEquals(T.V8.toDouble(), Math.abs(det(T.sp8u, T.sp8v, T.sp8w)), eps)
        assertEquals(12.0, ((T.sp8u cross T.sp8v).length) * 2.0, eps)       // Grundfläche 6 · Höhe 2
    }
    @Test fun aufgabenLoesen() {
        val ch = Levels.chapters.first { it.number == 29 }
        assertEquals(8, ch.levels.size); assertEquals(1, ch.levels.count { it.abi })
        for (l in ch.levels) {
            assertTrue("${l.id}: Lösung", l.evaluate(l.solution).success); assertTrue("${l.id}: Start löst nicht", !l.evaluate(l.start).success)
            assertTrue("${l.id}: Rechenweg", l.way.size >= 3 && l.tip.isNotBlank()); assertEquals("${l.id}: Karte", "koerper", Theory.forLevel(l).key)
        }
    }
}
