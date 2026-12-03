package de.wissensgarten.app.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration

/** Ziele für „Mehr dazu →“ (Hinweis-Diät V91a). Anker nur verlinken, wenn es sie gibt (V91m). */
object MehrDazuZiel {
    const val GUT_ZU_WISSEN = "https://www.mathenachhilfe-online.com/gut-zu-wissen/"
    const val DSE = "https://www.mathenachhilfe-online.com/datenschutz/"
    const val DSE_WISSENSGARTEN = DSE + "#wissensgarten"
    const val DSE_VORLESEN = DSE + "#vorlesen"
}

/** Eine kurze Zeile und dahinter „Mehr dazu →“, das zum ausführlichen Text auf der Webseite führt. */
@Composable
fun HinweisZeile(text: String, ziel: String, modifier: Modifier = Modifier, farbe: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) {
    val uri = LocalUriHandler.current
    androidx.compose.foundation.layout.Column(modifier) {
        if (text.isNotBlank()) Text(text, style = MaterialTheme.typography.bodySmall, color = farbe)
        Text(
            "Mehr dazu →", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.heightIn(min = 32.dp).clickable { runCatching { uri.openUri(ziel) } },
        )
    }
}
