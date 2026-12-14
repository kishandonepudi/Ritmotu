package com.ritmotu.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ritmotu.app.BuildConfig
import com.ritmotu.app.R
import com.ritmotu.core.ui.component.RitmotuButton

// Brand guide §2.2 About placement: 48 dp tile, gap 40% of the tile.
private val AboutTileSize = 48.dp
private val AboutTileGap = 20.dp

// Lines longer than this get hard to follow, so wide screens centre the text instead of stretching it.
private val ReadableWidth = 560.dp

/** Pages reached from the remote screen. Null in the caller means the remote itself. */
enum class InfoPage { ABOUT, PRIVACY, LICENSES }

/**
 * Shows [page]. System back and the Back button go from a document to About, and from About
 * to the remote ([onNavigate] with null).
 */
@Composable
fun InfoPages(page: InfoPage, onLook: () -> Unit = {}, onNavigate: (InfoPage?) -> Unit) {
    val back = { onNavigate(if (page == InfoPage.ABOUT) null else InfoPage.ABOUT) }
    BackHandler(onBack = back)
    when (page) {
        InfoPage.ABOUT -> AboutScreen(
            onPrivacy = { onNavigate(InfoPage.PRIVACY) },
            onLicenses = { onNavigate(InfoPage.LICENSES) },
            onLook = onLook,
            onBack = back
        )

        InfoPage.PRIVACY -> DocumentScreen(stringResource(R.string.about_privacy), PRIVACY_ASSET, back)

        InfoPage.LICENSES -> DocumentScreen(stringResource(R.string.about_licenses), LICENSES_ASSET, back)
    }
}

/** Required by Legal §1 and Brand §2.2 (Play blocker B2). The disclaimer must stay word for word. */
@Composable
fun AboutScreen(onPrivacy: () -> Unit, onLicenses: () -> Unit, onBack: () -> Unit, onLook: () -> Unit = {}) {
    InfoScaffold(stringResource(R.string.about_title), onBack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Decorative: TalkBack reads the wordmark next to it.
            Image(painterResource(R.drawable.ic_brand_mark), null, Modifier.size(AboutTileSize))
            Spacer(Modifier.width(AboutTileGap))
            Column {
                Text(
                    stringResource(R.string.about_wordmark),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = WordmarkTracking
                )
                Text(stringResource(R.string.about_publisher), style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(
            stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(stringResource(R.string.about_disclaimer), style = MaterialTheme.typography.bodyLarge)
        RitmotuButton(stringResource(R.string.about_privacy), onPrivacy, Modifier.fillMaxWidth())
        RitmotuButton(stringResource(R.string.about_licenses), onLicenses, Modifier.fillMaxWidth())
        RitmotuButton("Change look (Colorful or Light)", onLook, Modifier.fillMaxWidth())
    }
}

/** Plain text is enough for the legal docs; [assetName] is one of the bundled copies. */
@Composable
fun DocumentScreen(title: String, assetName: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val lines = remember(assetName) {
        parseDocument(context.assets.open(assetName).bufferedReader().use { it.readText() })
    }
    InfoScaffold(title, onBack) {
        lines.forEach { line ->
            if (line.heading) {
                Text(
                    line.text,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(line.text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun InfoScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            // Scrolls across the full width; the text itself stops at a readable line length on tablets.
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    // The bottom pad clears the version stamp drawn in the corner.
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    Modifier.widthIn(max = ReadableWidth).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RitmotuButton(stringResource(R.string.about_back), onBack)
                        Spacer(Modifier.width(16.dp))
                        Text(
                            title,
                            Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    content()
                }
            }
            VersionStamp(Modifier.align(Alignment.BottomEnd))
        }
    }
}
