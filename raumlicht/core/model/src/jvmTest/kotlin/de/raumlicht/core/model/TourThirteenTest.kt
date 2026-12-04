package de.raumlicht.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

/** Kapitel 30 (Scharen): für jede Aufgabe wird jedes a im Bereich durchprobiert – genau das gesuchte a erfüllt die Eigenschaft */
class TourThirteenTest {
    private val T = TourThirteen
    private fun dot(a: V3, b: V3) = (a dot b).toInt()
    private fun only(range: IntRange, expected: Int, holds: (Int) -> Boolean) { for (a in range) assertEquals("a=$a", a == expected, holds(a)) }

    @Test fun jedesAProbiert() {
        // 30-1 parallel (n·d = 0) und nicht in E
        only(-4..4, T.S1) { a -> dot(T.e1n, T.d1(a)) == 0 && dot(T.e1n, T.a1) != T.E1C }
        // 30-2 P auf g_a: t = 2 aus Zeile 2, dann Zeile 1 und 3
        only(-2..6, T.S2) { a -> val t = 2; (T.a2 + T.d2(a) * t.toDouble()).ints == T.p2.ints }
        // 30-3 senkrecht
        only(-4..6, T.S3) { a -> dot(T.d3(a), T.w3) == 0 }
        // 30-4 P in E_a
        only(0..8, T.S4) { a -> dot(T.n4(a), T.p4) == T.C4 }
        // 30-5 parallel (Vielfaches) und nicht identisch
        only(0..8, T.S5) { a -> (T.n5(a) cross T.f5n).isZero && T.C5 != T.F5C * 1 }
        // 30-6 senkrecht
        only(0..8, T.S6) { a -> dot(T.n6(a), T.f6n) == 0 }
        // 30-7 A in E und n·d = 0
        assertEquals(T.E1C, dot(T.e1n, T.a7))
        only(-4..4, T.S7) { a -> dot(T.e1n, T.d7(a)) == 0 }
        // 30-8 Abstand 4 vom Ursprung, nur a > 0
        only(0..6, T.S8) { a -> a > 0 && Math.abs(T.C8 / sqrt((a * a + 8).toDouble()) - 4.0) < 1e-9 }
    }

    @Test fun aufgabenLoesen() {
        val ch = Levels.chapters.first { it.number == 30 }
        assertEquals(8, ch.levels.size); assertEquals(1, ch.levels.count { it.abi })
        for (l in ch.levels) {
            assertTrue("${l.id}: Lösung", l.evaluate(l.solution).success); assertTrue("${l.id}: Start löst nicht", !l.evaluate(l.start).success)
            assertTrue("${l.id}: Rechenweg", l.way.size >= 3 && l.tip.isNotBlank()); assertEquals("${l.id}: Karte", "schar", Theory.forLevel(l).key)
            // genau eine Einstellung wird angenommen (die Aufgabe ist eindeutig)
            val c = l.controls.first(); var n = 0
            for (a in c.min[0]..c.max[0]) if (l.evaluate(mapOf(c.key to listOf(a))).success) n++
            assertEquals("${l.id}: genau eine Lösung", 1, n)
        }
    }
}
