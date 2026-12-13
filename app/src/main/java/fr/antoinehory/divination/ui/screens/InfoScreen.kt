package fr.antoinehory.divination.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.HubDestination
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Composable screen displaying application version, developer information, social links,
 * Play Store actions, and privacy guarantee (ADR-014) with adaptive 2-column tablet/landscape layout.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfoScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHub: (HubDestination) -> Unit = {}
) {
    val context = LocalContext.current
    val versionInfo = remember(context) { readAppVersion(context) }

    AppScaffold(
        title = stringResource(R.string.informations),
        canNavigateBack = false,
        onNavigateBack = onNavigateBack,
        hubDestination = HubDestination.INFO,
        onNavigateToHub = onNavigateToHub
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 760.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InfoAppHeader(versionInfo = versionInfo)
                        InfoPersonalCard(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(14.dp))
                        InfoPlayStoreButtonsRow(context = context, modifier = Modifier.fillMaxWidth())
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoSocialCard(modifier = Modifier.fillMaxWidth())
                        InfoPrivacyCard(modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InfoAppHeader(versionInfo = versionInfo)
                    InfoPersonalCard(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    InfoPlayStoreButtonsRow(
                        context = context,
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    InfoSocialCard(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    InfoPrivacyCard(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoAppHeader(versionInfo: Pair<String, Long>) {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_foreground_mystic),
        contentDescription = null,
        modifier = Modifier.size(84.dp)
    )

    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = OrakniumGold,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
        modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
    ) {
        Text(
            text = stringResource(
                R.string.info_version_fmt,
                versionInfo.first,
                versionInfo.second
            ),
            style = MaterialTheme.typography.labelMedium,
            color = OrakniumGold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun InfoPersonalCard(modifier: Modifier = Modifier) {
    MysticCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = stringResource(R.string.mes_informations_personnelles),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        )

        InfoItemColumn(label = stringResource(R.string.d_veloppeur), value = "Antoine Crock HORY")
        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
        InfoItemColumn(label = stringResource(R.string.site_web), value = "antoinehory.fr", isLink = true, linkUri = "https://antoinehory.fr")
        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
        InfoItemColumn(label = stringResource(R.string.email), value = "contact@antoinehory.fr", isLink = true, linkUri = "mailto:contact@antoinehory.fr")
        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
        InfoItemColumn(label = stringResource(R.string.donate), value = "paypal.me/kuroku", isLink = true, linkUri = "https://paypal.me/kuroku")
    }
}

@Composable
private fun InfoPlayStoreButtonsRow(
    context: Context,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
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
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.info_playstore_btn),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumGold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.info_rate_btn),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumGold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfoSocialCard(modifier: Modifier = Modifier) {
    MysticCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = stringResource(R.string.retrouvez_moi_sur),
            style = MaterialTheme.typography.titleSmall,
            color = OrakniumGold,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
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
    }
}

@Composable
private fun InfoPrivacyCard(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    MysticCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = stringResource(R.string.info_privacy_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = stringResource(R.string.info_privacy_body),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary
        )
        HorizontalDivider(
            color = OrakniumGold.copy(alpha = 0.14f),
            modifier = Modifier.padding(vertical = 10.dp)
        )
        Text(
            text = stringResource(R.string.info_geonames_title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = stringResource(R.string.info_geonames_body),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://www.geonames.org/")
            }
        )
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
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = OrakniumTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(2.dp))

        if (isLink && linkUri != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = OrakniumGold,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri(linkUri) }
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = OrakniumTextPrimary,
                fontWeight = FontWeight.Medium,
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
            modifier = Modifier.size(34.dp)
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
        InfoScreen(onNavigateBack = {})
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 360, name = "Info Screen Landscape")
@Composable
fun InfoScreenPreviewLandscape() {
    DivinationAppTheme {
        InfoScreen(onNavigateBack = {})
    }
}
