package de.raumlicht.core.model

/**
 * Hinweis-Diät (Recht V91a/V91h, 03.12.2026): Kurze Zeilen mit „Mehr dazu →“, der Rest steht auf den Seiten der Website.
 * Immer sichtbar bleiben Preis, Kaufknopf, Eltern-Sperre und die KI-Kennzeichnung.
 */
object Hinweis {
    const val MORE = "Mehr dazu →"
    /** Seite „Gut zu wissen“, Abschnitt Kauf (Anker stehen seit 04.12.2026; Recht V97) */
    const val KAUF_URL = "https://www.mathenachhilfe-online.com/gut-zu-wissen/#kauf"
    /** Abschnitt KI-Tutor auf „Gut zu wissen“ */
    const val KI_URL = "https://www.mathenachhilfe-online.com/gut-zu-wissen/#ki"
    /** Datenschutzerklärung der Website (Seitenanfang, bis die Anker der einzelnen Abschnitte stehen) */
    const val DSE_URL = "https://www.mathenachhilfe-online.com/datenschutz/"
    /** Seite für Eltern zum Bericht */
    const val ELTERN_URL = "https://www.mathenachhilfe-online.com/eltern-bericht/"
}
