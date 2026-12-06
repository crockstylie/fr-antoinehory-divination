package fr.antoinehory.divination.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.theme.DivinationAppTheme

/**
 * Composable screen displaying application version, developer information, social links,
 * Play Store actions, and privacy guarantee (ADR-014).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfoScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val versionInfo = remember(context) { readAppVersion(context) }

    AppScaffold(
        title = stringResource(R.string.informations),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.mes_informations_personnelles),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 8.dp)
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.info_version_fmt,
                        versionInfo.first,
                        versionInfo.second
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            InfoItemColumn(label = stringResource(R.string.d_veloppeur), value = "Antoine Crock HORY")
            InfoItemColumn(label = stringResource(R.string.site_web), value = "antoinehory.fr", isLink = true, linkUri = "https://antoinehory.fr")
            InfoItemColumn(label = stringResource(R.string.email), value = "contact@antoinehory.fr", isLink = true, linkUri = "mailto:contact@antoinehory.fr")
            InfoItemColumn(label = stringResource(R.string.donate), value = "paypal.me/kuroku", isLink = true, linkUri = "https://paypal.me/kuroku")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        openUriWithFallback(
                            context = context,
                            primary = "market://search?q=pub:Crock",
                            fallback = "https://play.google.com/store/search?q=pub:Crock&c=apps"
                        )
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.info_playstore_btn),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = {
                        val pkg = context.packageName
                        openUriWithFallback(
                            context = context,
                            primary = "market://details?id=$pkg",
                            fallback = "https://play.google.com/store/apps/details?id=$pkg"
                        )
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.info_rate_btn),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.retrouvez_moi_sur),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            FlowRow(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SocialMediaIcon(
                    iconResId = R.drawable.ic_linkedin_logo,
                    contentDescription = stringResource(R.string.linkedin_profile),
                    url = "https://www.linkedin.com/in/antoinehory/"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_github_logo,
                    contentDescription = stringResource(R.string.github_profile),
                    url = "https://github.com/crockstylie/fr-antoinehory-divination"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_behance_logo,
                    contentDescription = stringResource(R.string.behance_profile),
                    url = "https://www.behance.net/antoine-hory"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_instagram_logo,
                    contentDescription = stringResource(R.string.instagram_profile),
                    url = "https://www.instagram.com/antoine.hory.web/"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_facebook_logo,
                    contentDescription = stringResource(R.string.facebook_profile),
                    url = "https://www.facebook.com/antoinehory/"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_spotify_logo,
                    contentDescription = stringResource(R.string.spotify_profile),
                    url = "https://open.spotify.com/user/crockstylie"
                )
                SocialMediaIcon(
                    iconResId = R.drawable.ic_steam_logo,
                    contentDescription = stringResource(R.string.steam_profile),
                    url = "https://steamcommunity.com/id/crockstylie/"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.info_privacy_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.info_privacy_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun InfoItemColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isLink: Boolean = false,
    linkUri: String? = null
) {
    val uriHandler = LocalUriHandler.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = "$label :",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))

        if (isLink && linkUri != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri(linkUri) }
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SocialMediaIcon(
    @DrawableRes iconResId: Int,
    contentDescription: String,
    url: String,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    IconButton(
        onClick = { uriHandler.openUri(url) },
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(id = iconResId),
            contentDescription = contentDescription,
            tint = Color.Unspecified,
            modifier = Modifier.size(36.dp)
        )
    }
}

private fun readAppVersion(context: Context): Pair<String, Long> {
    return runCatching {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        val name = info.versionName ?: "1.0"
        val code = info.longVersionCode
        name to code
    }.getOrDefault("1.0" to 1L)
}

private fun openUriWithFallback(context: Context, primary: String, fallback: String) {
    val primaryIntent = Intent(Intent.ACTION_VIEW, Uri.parse(primary)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val launched = runCatching { context.startActivity(primaryIntent) }.isSuccess
    if (!launched) {
        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallback)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallbackIntent) }
    }
}

@Preview(showBackground = true, name = "Info Screen Portrait")
@Composable
fun InfoScreenPreview() {
    DivinationAppTheme {
        InfoScreen {}
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 360, name = "Info Screen Landscape")
@Composable
fun InfoScreenPreviewLandscape() {
    DivinationAppTheme {
        InfoScreen {}
    }
}
