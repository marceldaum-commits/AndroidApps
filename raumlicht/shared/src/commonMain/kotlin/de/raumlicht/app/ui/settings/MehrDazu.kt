package de.raumlicht.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.raumlicht.app.ui.theme.Q
import de.raumlicht.core.model.Hinweis

/** „Mehr dazu →“ unter einer Kurzzeile (Hinweis-Diät): öffnet die Seite mit dem Rest */
@Composable
fun MehrDazu(url: String, tag: String, modifier: Modifier = Modifier) {
    val uri = LocalUriHandler.current
    Text(Hinweis.MORE, modifier.testTag("mehr-dazu-$tag").clip(RoundedCornerShape(8.dp)).heightIn(min = 44.dp)
        .clickable(onClickLabel = "Mehr dazu öffnen") { runCatching { uri.openUri(url) } }.padding(vertical = 10.dp),
        color = Q.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
}
