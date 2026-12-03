package de.raumlicht.core.model

/**
 * Hinweis-Diät (Recht V91a/V91h, 03.12.2026): Kurze Zeilen mit „Mehr dazu →“, der Rest steht auf den Seiten der Website.
 * Immer sichtbar bleiben Preis, Kaufknopf, Eltern-Sperre und die KI-Kennzeichnung.
 */
object Hinweis {
    const val MORE = "Mehr dazu →"
    /** Seite „Gut zu wissen“ (Seitenanfang, bis die Anker stehen) */
    const val KAUF_URL = "https://www.mathenachhilfe-online.com/gut-zu-wissen/"
    /** Datenschutzerklärung der Website (Seitenanfang, bis die Anker der einzelnen Abschnitte stehen) */
    const val DSE_URL = "https://www.mathenachhilfe-online.com/datenschutz/"
    /** Seite für Eltern zum Bericht */
    const val ELTERN_URL = "https://www.mathenachhilfe-online.com/eltern-bericht/"
}
