package com.northfield.lanedeck.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.BuildConfig
import com.northfield.lanedeck.R
import com.northfield.lanedeck.billing.PlanOfferUi
import com.northfield.lanedeck.billing.ProPlan
import com.northfield.lanedeck.ui.LaneDeckUiState
import com.northfield.lanedeck.ui.theme.TabularMetricStyle

@Composable
fun ProSyncScreen(
    state: LaneDeckUiState,
    onPurchasePlan: (Activity, ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onGoogleSignIn: (android.content.Context) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(if (state.billing.isPro) R.string.pro_header_active else R.string.pro_header_free),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("txt_pro_header"),
        )

        Text(
            text = stringResource(R.string.pro_value_prop),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.billing.offers.forEach { offer ->
            PlanOfferCard(
                offer = offer,
                isActivePlan = state.billing.activeProductId == offer.plan.productId,
                onSelect = {
                    if (activity != null) {
                        onPurchasePlan(activity, offer.plan)
                    }
                },
            )
        }

        OutlinedButton(
            onClick = onRestorePurchases,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_restore_purchases"),
        ) {
            Text(stringResource(R.string.btn_restore_purchases))
        }

        if (BuildConfig.DEBUG) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.debug_pro_preview_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.debug_pro_preview_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.billing.debugPreviewEnabled,
                        onCheckedChange = onToggleDebugPro,
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
                    )
                }
            }
        }

        CloudSyncCard(
            state = state,
            onGoogleSignIn = { onGoogleSignIn(context) },
            onSignOut = onSignOut,
            onSyncNow = onSyncNow,
        )

        DeckPreferencesCard(
            dynamicColor = state.settings.dynamicColorEnabled,
            keepScreenOn = state.settings.keepScreenOn,
            onToggleDynamicColor = onToggleDynamicColor,
            onToggleKeepScreenOn = onToggleKeepScreenOn,
            onOpenPrivacy = {
                val url =
                    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                runCatching { context.startActivity(intent) }
            },
        )

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun PlanOfferCard(
    offer: PlanOfferUi,
    isActivePlan: Boolean,
    onSelect: () -> Unit,
) {
    val border = if (offer.plan.isBestValue || isActivePlan) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag("card_plan_${offer.plan.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (offer.plan.isBestValue) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.badge_best_value),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Text(offer.plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${offer.formattedPrice} ${offer.plan.billingPeriodLabel}",
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = onSelect,
                enabled = !isActivePlan,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_buy_${offer.plan.name.lowercase()}"),
            ) {
                Text(stringResource(if (isActivePlan) R.string.btn_active else R.string.btn_choose))
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: LaneDeckUiState,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.cloud_sync_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            val user = state.cloudUser
            Text(
                text = when {
                    user != null -> stringResource(R.string.cloud_signed_in_format, user.email ?: user.uid)
                    state.isFirebaseConfigured -> stringResource(R.string.cloud_sign_in_desc)
                    else -> stringResource(R.string.cloud_offline_desc)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (user == null) {
                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.btn_google_sign_in))
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_sign_out))
                    }
                    Button(
                        onClick = onSyncNow,
                        enabled = !state.isSyncingCloud,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_sync_now"),
                    ) {
                        if (state.isSyncingCloud) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                        } else {
                            Text(stringResource(R.string.btn_sync_now))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckPreferencesCard(
    dynamicColor: Boolean,
    keepScreenOn: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.prefs_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.prefs_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = dynamicColor, onCheckedChange = onToggleDynamicColor)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.prefs_keep_awake),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = keepScreenOn, onCheckedChange = onToggleKeepScreenOn)
            }
            TextButton(onClick = onOpenPrivacy, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.btn_privacy_policy))
            }
        }
    }
}
