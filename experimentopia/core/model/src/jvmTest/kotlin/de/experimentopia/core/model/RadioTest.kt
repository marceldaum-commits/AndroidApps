package de.experimentopia.core.model

import org.junit.Assert.*
import org.junit.Test

/** Radioaktivität: Formeln gegen Buchwerte, Antworten aus dem Modell, jedes Ziel mit den Reglern erreichbar */
class RadioTest {
    @Test fun zerfallsgesetz() {
        assertEquals(0.5, Radio.remaining(8.0, 8.0), 1e-12); assertEquals(0.25, Radio.remaining(16.0, 8.0), 1e-12); assertEquals(0.125, Radio.remaining(24.0, 8.0), 1e-12)
        assertEquals(0.0625, Radio.remaining(24.0, 6.0), 1e-12)
        assertEquals(0.249, Radio.remaining(11_500.0, 5730.0), 1e-3)
        assertEquals(11_460.0, Radio.timeFor(0.25, 5730.0), 1e-6); assertEquals(24.0, Radio.timeFor(0.125, 8.0), 1e-9)
        assertEquals(3.0, Radio.halfLives(24.0, 8.0), 1e-12)
        // 800 Kerne, 3 Halbwertszeiten: 100 Kerne
        assertEquals(100.0, 800 * Radio.remaining(3.0, 1.0), 1e-9)
    }

    @Test fun abschirmungUndAbstand() {
        assertEquals(0.125, Radio.transmitted(3.0, 1.0), 1e-12); assertEquals(0.088, Radio.transmitted(3.5, 1.0), 1e-3)
        assertEquals(3.32, Radio.thicknessFor(0.1, 1.0), 0.01); assertEquals(16.6, Radio.thicknessFor(0.1, 5.0), 0.05)
        assertEquals(0.095, Radio.transmitted(17.0, 5.0), 1e-3); assertEquals(0.1015, Radio.transmitted(16.5, 5.0), 1e-3)
        assertEquals(0.0625, Radio.atDistance(4.0), 1e-12); assertEquals(0.25, Radio.atDistance(2.0), 1e-12); assertEquals(1.0 / 9, Radio.atDistance(3.0), 1e-12)
        assertEquals(4.0, Radio.distanceFor(0.0625), 1e-9)
    }

    @Test fun jedesZielErreichbarUndAmAnfangNicht() {
        val exps = Topic.RADIOAKTIVITAET.experiments(); assertEquals(8, exps.size)
        for (e in exps) {
            val s = e.setup as RadioSetup; val target = s.targetPercent!!
            val ok = when (s.mode) {
                RadioMode.DECAY -> s.isotope.steps.any { RadioUi.hit(Radio.remaining(it, s.isotope.halfLife) * 100, target) }
                RadioMode.SHIELD -> RadioUi.THICKNESSES.any { Radio.transmitted(it, s.material.halfThicknessCm) * 100 <= target + 1e-9 }
                RadioMode.DISTANCE -> RadioUi.DISTANCES.any { Radio.atDistance(it) * 100 <= target + 1e-9 }
            }
            assertTrue("${e.id}: Ziel nicht erreichbar", ok)
            // Start: Zeit 0, Dicke 0, Abstand 1 m = 100 % – das Ziel liegt darunter
            assertTrue("${e.id}: Ziel schon zu Beginn erreicht", target < 100.0)
            // Das Ziel wird nicht schon vom ersten Schritt erreicht
            val first = when (s.mode) { RadioMode.DECAY -> Radio.remaining(s.isotope.steps[1], s.isotope.halfLife) * 100; RadioMode.SHIELD -> Radio.transmitted(RadioUi.THICKNESSES[1], s.material.halfThicknessCm) * 100; RadioMode.DISTANCE -> Radio.atDistance(RadioUi.DISTANCES[1]) * 100 }
            assertTrue("${e.id}: erster Schritt trifft das Ziel schon", first > target)
        }
    }

    @Test fun antwortenStimmen() {
        fun answer(id: String) = Catalog.byId(id)!!.let { it.predict.choices[it.predict.answer].text }.replace(Regex("[\\s\\u00A0\\u202F]+"), " ")
        assertEquals("50 %", answer("r1")); assertEquals("25 %", answer("r2")); assertEquals("12,5 %", answer("r3")); assertEquals("6,3 %", answer("r4"))
        assertEquals("11460 Jahre", answer("r5")); assertEquals("12,5 %", answer("r6")); assertEquals("16,6 cm", answer("r7")); assertEquals("6,3 %", answer("r8"))
    }

    @Test fun theorieBeispiele() {
        val t = Theory.of(Topic.RADIOAKTIVITAET).pro.joinToString(" ") { it.text }
        assertTrue(t.contains("12,5 %")); assertTrue(t.contains("11 460 Jahre")); assertTrue(t.contains("8,8 %")); assertTrue(t.contains("6,25 %"))
    }
}
