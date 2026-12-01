package de.experimentopia.core.model

/**
 * Atombau & Periodensystem: Protonen, Neutronen, Elektronen, Ion, Isotop, Schalenmodell (Bohr) und die Stellung im Periodensystem – für die Elemente 1 bis 20.
 * Größen: Ordnungszahl Z = Anzahl der Protonen, Neutronenzahl N, Massenzahl A = Z + N, Ladung = Protonen − Elektronen (in Elementarladungen e).
 */
data class AtomElement(val z: Int, val symbol: String, val name: String, val mostCommonMass: Int, val group: Int, val period: Int)

object Atom {
    val ELEMENTS = listOf(
        AtomElement(1, "H", "Wasserstoff", 1, 1, 1), AtomElement(2, "He", "Helium", 4, 18, 1),
        AtomElement(3, "Li", "Lithium", 7, 1, 2), AtomElement(4, "Be", "Beryllium", 9, 2, 2), AtomElement(5, "B", "Bor", 11, 13, 2), AtomElement(6, "C", "Kohlenstoff", 12, 14, 2),
        AtomElement(7, "N", "Stickstoff", 14, 15, 2), AtomElement(8, "O", "Sauerstoff", 16, 16, 2), AtomElement(9, "F", "Fluor", 19, 17, 2), AtomElement(10, "Ne", "Neon", 20, 18, 2),
        AtomElement(11, "Na", "Natrium", 23, 1, 3), AtomElement(12, "Mg", "Magnesium", 24, 2, 3), AtomElement(13, "Al", "Aluminium", 27, 13, 3), AtomElement(14, "Si", "Silicium", 28, 14, 3),
        AtomElement(15, "P", "Phosphor", 31, 15, 3), AtomElement(16, "S", "Schwefel", 32, 16, 3), AtomElement(17, "Cl", "Chlor", 35, 17, 3), AtomElement(18, "Ar", "Argon", 40, 18, 3),
        AtomElement(19, "K", "Kalium", 39, 1, 4), AtomElement(20, "Ca", "Calcium", 40, 2, 4),
    )
    const val MAX_Z = 20
    fun element(z: Int): AtomElement? = ELEMENTS.firstOrNull { it.z == z }
    /** Name der Gruppe, falls es einen gebräuchlichen gibt */
    fun groupName(group: Int): String? = when (group) { 1 -> "Alkalimetalle"; 2 -> "Erdalkalimetalle"; 17 -> "Halogene"; 18 -> "Edelgase"; else -> null }

    /** Massenzahl A = Protonen + Neutronen */
    fun massNumber(protons: Int, neutrons: Int) = protons + neutrons
    /** Ladung in Elementarladungen: Protonen − Elektronen */
    fun charge(protons: Int, electrons: Int) = protons - electrons
    /** Elektronen auf den Schalen (2, 8, 8, …) für [electrons] Elektronen (Schalenmodell nach Bohr, bis 20 Elektronen) */
    fun shells(electrons: Int): List<Int> {
        var left = electrons; val cap = listOf(2, 8, 8, 2); val out = mutableListOf<Int>()
        for (c in cap) { if (left <= 0) break; val k = minOf(left, c); out += k; left -= k }
        return out
    }
    /** Außenelektronen (Valenzelektronen) = Elektronen auf der äußersten Schale */
    fun outerElectrons(electrons: Int) = shells(electrons).lastOrNull() ?: 0
    /** Schreibweise eines Ions, z. B. Na⁺, Cl⁻, Mg²⁺ */
    fun ionLabel(symbol: String, charge: Int): String {
        val sup = mapOf('0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴', '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹')
        val n = kotlin.math.abs(charge)
        return when { charge == 0 -> symbol; n == 1 -> symbol + (if (charge > 0) "⁺" else "⁻"); else -> symbol + n.toString().map { sup[it] ?: it }.joinToString("") + (if (charge > 0) "⁺" else "⁻") }
    }
}

enum class AtomMode {
    /** Protonen, Neutronen und Elektronen so einstellen, dass genau [AtomSetup.targetP]/[AtomSetup.targetN]/[AtomSetup.targetP] herauskommen (neutral) */
    BUILD,
    /** Elektronenzahl so einstellen, dass das Teilchen die Ladung [AtomSetup.targetCharge] hat (Protonen fest) */
    ION,
    /** Ein Element mit Gruppe [AtomSetup.targetGroup] und Periode [AtomSetup.targetPeriod] einstellen (neutral) */
    PERIODIC,
}

data class AtomSetup(
    val mode: AtomMode, val p: Int = 1, val n: Int = 0, val e: Int = 1,
    val targetP: Int? = null, val targetN: Int? = null, val targetCharge: Int? = null, val targetGroup: Int? = null, val targetPeriod: Int? = null,
    val adjustP: Boolean = true, val adjustN: Boolean = true, val adjustE: Boolean = true,
) : Setup { override val lab get() = Lab.ATOM }

object AtomUi {
    val PROTONS = (1..20).toList(); val NEUTRONS = (0..25).toList(); val ELECTRONS = (0..22).toList()
}
