package de.experimentopia.core.model

import org.junit.Assert.*
import org.junit.Test

/** Atombau & Periodensystem: Elementtabelle gegen Buchwerte, Schalenmodell, Ionen, Antworten aus dem Modell, jedes Ziel erreichbar */
class AtomTest {
    @Test fun elementtabelle() {
        assertEquals(20, Atom.ELEMENTS.size)
        Atom.ELEMENTS.forEachIndexed { i, e -> assertEquals(i + 1, e.z) }
        assertEquals("Kohlenstoff", Atom.element(6)!!.name); assertEquals("Cl", Atom.element(17)!!.symbol)
        // Perioden: Zahl der Schalen im Grundzustand
        for (e in Atom.ELEMENTS) assertEquals("Periode von ${e.name}", e.period, Atom.shells(e.z).size)
        // Außenelektronen = Gruppe (Gruppen 1, 2) bzw. Gruppe − 10 (13 bis 17); Edelgase: He 2, Ne/Ar 8
        for (e in Atom.ELEMENTS) { val out = Atom.outerElectrons(e.z)
            val expected = when { e.z == 1 -> 1; e.z == 2 -> 2; e.group <= 2 -> e.group; e.group == 18 -> 8; else -> e.group - 10 }
            assertEquals("Außenelektronen ${e.name}", expected, out) }
    }

    @Test fun schalenmodell() {
        assertEquals(listOf(2, 8, 7), Atom.shells(17)); assertEquals(listOf(2, 8, 1), Atom.shells(11)); assertEquals(listOf(2, 8), Atom.shells(10))
        assertEquals(listOf(2, 8, 8, 2), Atom.shells(20)); assertEquals(listOf(1), Atom.shells(1)); assertEquals(emptyList<Int>(), Atom.shells(0))
        for (z in 0..20) assertEquals(z, Atom.shells(z).sum())
    }

    @Test fun massenzahlUndLadung() {
        assertEquals(12, Atom.massNumber(6, 6)); assertEquals(14, Atom.massNumber(6, 8)); assertEquals(35, Atom.massNumber(17, 18))
        assertEquals(1, Atom.charge(11, 10)); assertEquals(-1, Atom.charge(17, 18)); assertEquals(0, Atom.charge(8, 8)); assertEquals(2, Atom.charge(12, 10))
        for (e in Atom.ELEMENTS) assertTrue("Neutronenzahl ≥ 0 bei ${e.name}", e.mostCommonMass - e.z >= 0)
        assertEquals("Na⁺", Atom.ionLabel("Na", 1)); assertEquals("Cl⁻", Atom.ionLabel("Cl", -1)); assertEquals("Mg²⁺", Atom.ionLabel("Mg", 2)); assertEquals("O²⁻", Atom.ionLabel("O", -2)); assertEquals("Ne", Atom.ionLabel("Ne", 0))
    }

    @Test fun jedesZielErreichbarUndAmAnfangNicht() {
        val exps = Topic.ATOM.experiments(); assertEquals(8, exps.size)
        for (e in exps) {
            val s = e.setup as AtomSetup
            // Zustand wie im Labor: nicht verstellbare Größen folgen dem Element
            fun hit(p: Int, nRaw: Int, eRaw: Int): Boolean {
                val el = Atom.element(p); val ee = if (s.adjustE) eRaw else p
                val n = if (!s.adjustN && s.mode == AtomMode.PERIODIC && el != null) el.mostCommonMass - p else nRaw
                return when (s.mode) {
                    AtomMode.BUILD -> p == s.targetP && n == s.targetN && ee == p
                    AtomMode.ION -> Atom.charge(p, ee) == s.targetCharge
                    AtomMode.PERIODIC -> el != null && el.group == s.targetGroup && el.period == s.targetPeriod && ee == p
                }
            }
            val ps = if (s.adjustP) AtomUi.PROTONS else listOf(s.p); val ns = if (s.adjustN) AtomUi.NEUTRONS else listOf(s.n); val es = if (s.adjustE) AtomUi.ELECTRONS else listOf(s.e)
            assertTrue("${e.id}: Ziel nicht erreichbar", ps.any { p -> ns.any { n -> es.any { ee -> hit(p, n, ee) } } })
            assertFalse("${e.id}: Ziel schon zu Beginn erreicht", hit(s.p, s.n, s.e))
        }
    }

    @Test fun antwortenStimmen() {
        fun answer(id: String) = Catalog.byId(id)!!.let { it.predict.choices[it.predict.answer].text }
        assertEquals("6 Protonen", answer("a1")); assertEquals("Sauerstoff", answer("a2")); assertEquals("8 Neutronen", answer("a3"))
        assertEquals("+1", answer("a4")); assertEquals("−1", answer("a5")); assertEquals("Neon", answer("a6"))
        assertEquals("1 Außenelektron", answer("a7")); assertEquals("7 Außenelektronen", answer("a8"))
        // Rechenwege der Auflösungen
        assertEquals(8, 14 - Atom.element(6)!!.z); assertEquals(11 - 10, 1); assertEquals(17 - 18, -1)
        assertEquals(2 + 8 + 1, Atom.element(11)!!.z); assertEquals(2 + 8 + 7, Atom.element(17)!!.z)
    }
}
