package me.mondiversi.spacecompass

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SpaceCompassRepositoryActions() {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val state by SpaceCompassUpdates.state.collectAsState()
    val shareLabel = stringResource(R.string.share_app)
    val repositoryLabel = stringResource(R.string.open_github_repository)
    CompositionLocalProvider(LocalSpaceCompassSettingsActionButtons provides true) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SpaceCompassSettingsActionGap)) {
            SpaceCompassSettingsActionButton(shareLabel,
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Space Compass")
                        putExtra(Intent.EXTRA_TITLE, "Space Compass")
                        putExtra(Intent.EXTRA_TEXT, "Space Compass\n${SpaceCompassUpdatePolicy.REPOSITORY_URL}/releases/latest")
                    }
                    context.startActivity(Intent.createChooser(intent, shareLabel))
                }, primary = false, modifier = Modifier.testTag("share-app")) {
                SpaceCompassPanoramaActionIcon(share = true)
            }
            val enabled = !state.checking && !state.busy
            SpaceCompassSettingsActionButton(
                stringResource(if (state.checking) R.string.update_checking else R.string.check_for_updates),
                onClick = { SpaceCompassUpdates.check(context, manual = true) }, enabled = enabled,
                modifier = Modifier.testTag("check-app-updates")) {
                if (state.checking) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else SpaceCompassActionIcon(R.drawable.ic_update)
            }
        }
    }
    Text("github.com/mondiversi/SpaceCompass",
        Modifier.testTag("open-github-repository").clickable(onClickLabel = repositoryLabel) {
            uri.openUri(SpaceCompassUpdatePolicy.REPOSITORY_URL)
        }, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline)
}
