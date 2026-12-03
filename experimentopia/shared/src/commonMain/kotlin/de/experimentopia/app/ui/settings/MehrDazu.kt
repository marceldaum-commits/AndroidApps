package de.experimentopia.app.ui.settings

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import de.experimentopia.app.ui.fx.LocalOpenLink
import de.experimentopia.app.ui.theme.E
import de.experimentopia.core.model.Angebote

/** „Mehr dazu →“: kurze Zeile in der App, der Rest steht in der Datenschutzerklärung (Recht V91a/V91g) */
@Composable
fun MehrDazu(url: String, tag: String) {
    val open = LocalOpenLink.current
    TextButton({ open(url) }, Modifier.testTag(tag)) { Text(Angebote.MEHR_DAZU, color = E.Sky, fontSize = 13.sp) }
}
