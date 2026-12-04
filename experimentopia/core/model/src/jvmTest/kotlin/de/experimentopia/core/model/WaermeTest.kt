package de.experimentopia.core.model

import org.junit.Assert.*
import org.junit.Test

/** Wärme wandert: Formeln gegen Buchwerte, Antworten aus dem Modell, jedes Ziel mit den Reglern erreichbar */
class WaermeTest {
    @Test fun leitung() {
        assertEquals(240.0, Waerme.conduction(400.0, 0.0004, 150.0, 0.10), 1e-9)
        assertEquals(0.09, Waerme.conduction(0.15, 0.0004, 150.0, 0.10), 1e-12)
        assertEquals(1.0, Waerme.conduction(1.0, 0.0004, 200.0, 0.08), 1e-12)        // Glas im Pfannengriff: 1,0 W
        assertEquals(50.0, Waerme.conduction(50.0, 0.0004, 200.0, 0.08), 1e-9)
    }

    @Test fun daemmung() {
        assertEquals(888.9, Waerme.wallLoss(20.0, 20.0, listOf(0.36 to 0.8)), 0.1)
        assertEquals(184.8, Waerme.wallLoss(20.0, 20.0, listOf(0.36 to 0.8, 0.06 to 0.035)), 0.1)
        assertEquals(212.9, Waerme.wallLoss(20.0, 20.0, listOf(0.36 to 0.8, 0.05 to 0.035)), 0.1)
        assertEquals(0.0542, Waerme.insulationFor(200.0, 20.0, 20.0, 0.36, 0.8, 0.035), 1e-4)
        assertEquals(0.1367, Waerme.insulationFor(100.0, 20.0, 20.0, 0.20, 2.1, 0.035), 1e-4)
        assertEquals(4200.0, Waerme.wallLoss(20.0, 20.0, listOf(0.20 to 2.1)), 1.0)
    }

    @Test fun luftUndBallon() {
        assertEquals(1.204, Waerme.airDensity(20.0), 1e-3); assertEquals(1.029, Waerme.airDensity(70.0), 1e-3); assertEquals(0.946, Waerme.airDensity(100.0), 1e-3)
        assertEquals(65.2, Waerme.insideFor(450.0, 2800.0), 0.1); assertEquals(46.5, Waerme.insideFor(100.0, 1000.0), 0.1)
        assertTrue(Waerme.balloonLift(2800.0, 66.0) >= 450.0); assertTrue(Waerme.balloonLift(2800.0, 65.0) < 450.0)
        assertTrue(Waerme.balloonLift(1000.0, 47.0) >= 100.0); assertTrue(Waerme.balloonLift(1000.0, 46.0) < 100.0)
    }

    @Test fun strahlung() {
        assertEquals(760.0, Waerme.absorbed(0.95, 1.0), 1e-9); assertEquals(1064.0, Waerme.absorbed(0.95, 1.4), 1e-9); assertEquals(988.0, Waerme.absorbed(0.95, 1.3), 1e-9)
        assertEquals(1.316, 1000.0 / (0.95 * 800.0), 1e-3)
    }

    @Test fun jedesZielErreichbarUndAmAnfangNicht() {
        val exps = Topic.WAERMEWEG.experiments(); assertEquals(8, exps.size)
        for (e in exps) {
            val s = e.setup as HeatSetup
            val (ok, start) = when (s.mode) {
                HeatMode.ROD -> Waerme.RODS.any { Waerme.conduction(it.lambda, s.rodAreaCm2 / 1e4, s.rodDeltaK, s.rodLengthCm / 100) <= s.maxW!! } to
                    (Waerme.conduction(s.rodStart.lambda, s.rodAreaCm2 / 1e4, s.rodDeltaK, s.rodLengthCm / 100) <= s.maxW!!)
                HeatMode.BALLOON -> HeatUi.INSIDE_C.any { Waerme.balloonLift(s.volumeM3, it) >= s.loadKg!! } to (Waerme.balloonLift(s.volumeM3, 20.0) >= s.loadKg!!)
                HeatMode.SOLAR -> (if (s.adjustArea) HeatUi.AREAS.any { Waerme.absorbed(s.colorStart.absorption, it) >= s.minW!! } else Waerme.COLORS.any { Waerme.absorbed(it.absorption, s.areaM2) >= s.minW!! }) to
                    (Waerme.absorbed(s.colorStart.absorption, s.areaM2) >= s.minW!!)
                HeatMode.INSULATE -> HeatUi.INSULATION_CM.any { Waerme.wallLoss(s.wallAreaM2, s.wallDeltaK, listOf(s.wallCm / 100 to s.wall.lambda, it / 100 to 0.035).filter { l -> l.first > 0 }) <= s.maxW!! } to
                    (Waerme.wallLoss(s.wallAreaM2, s.wallDeltaK, listOf(s.wallCm / 100 to s.wall.lambda)) <= s.maxW!!)
            }
            assertTrue("${e.id}: Ziel nicht erreichbar", ok); assertFalse("${e.id}: Ziel schon zu Beginn erreicht", start)
        }
    }

    @Test fun antwortenStimmen() {
        fun answer(id: String) = Catalog.byId(id)!!.let { it.predict.choices[it.predict.answer].text }.replace(Regex("[\\s\\u00A0\\u202F]+"), " ")
        assertEquals("Kupfer", answer("b1")); assertEquals("50 W", answer("b2")); assertEquals("1,2 kg", answer("b3")); assertEquals("Sie wird leichter und steigt auf", answer("b4"))
        assertEquals("760 W", answer("b5")); assertEquals("1,3 m²", answer("b6")); assertEquals("890 W", answer("b7")); assertEquals("4200 W", answer("b8"))
    }

    @Test fun theorieBeispiele() {
        val t = Theory.of(Topic.WAERMEWEG).pro.joinToString(" ") { it.text }
        assertTrue(t.contains("240 W")); assertTrue(t.contains("185 W")); assertTrue(t.contains("1,204 kg/m³")); assertTrue(t.contains("1 064 W"))
    }
}
