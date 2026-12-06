package com.example.ui.rewards

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LeaderboardEntryDoc
import com.example.model.ShopRedemptionDoc
import com.example.model.UiState
import com.example.model.UserProfileDoc
import com.example.notifications.NotificationHelper
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ElevatedSurfaceVariant
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ShopOffer
import com.example.viewmodel.VixerViewModel
import com.example.viewmodel.WatchMilestone
import com.example.viewmodel.formatCoins

@Composable
fun RewardsAndShopScreen(
    profileState: UiState<UserProfileDoc?>,
    leaderboardState: UiState<List<LeaderboardEntryDoc>>,
    redemptions: List<ShopRedemptionDoc>,
    onClaimDailyStreak: () -> Unit,
    onInviteFriend: (String) -> Unit,
    onRedeemOffer: (ShopOffer) -> Unit,
    onClaimMilestoneDemo: (WatchMilestone) -> Unit,
    onNotifyMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var inviteInput by remember { mutableStateOf("") }
    var notificationsEnabled by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        onNotifyMessage(
            if (granted) "Streak & reward alerts enabled!"
            else "Notification permission declined; in-app alerts remain active."
        )
    }

    val profile = (profileState as? UiState.Success)?.data
    val isUltra = profile?.hasActivePremium() == true

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Wallet & Active Tier Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(1.dp, if (isUltra) AmberCoin.copy(alpha = 0.65f) else BorderSubtle),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "VixerMovie Coin Wallet",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Stars,
                                        contentDescription = null,
                                        tint = AmberCoin,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = formatCoins(profile?.coinBalance ?: 0L) + " Coins",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = AmberCoin,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                color = if (isUltra) AmberCoin.copy(alpha = 0.2f) else CyanHighlight.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isUltra) AmberCoin else CyanHighlight)
                            ) {
                                Text(
                                    text = if (isUltra) "Karma-1.1 ultra" else "Karma-1.0",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isUltra) AmberCoin else CyanHighlight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isUltra) {
                                "Karma-1.1 ultra Active: All restricted movies and exclusive items are unlocked!"
                            } else {
                                "Standard Tier (Karma-1.0): Watch movies or invite friends to unlock Karma-1.1 ultra."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Total Watch Time: ${profile?.totalWatchMinutes ?: 0L} mins • Streak: ${profile?.loginStreak ?: 1L} day(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldLive
                        )
                    }
                }
            }

            // Daily Login Streak + Notification Alerts
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = CrimsonAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Daily Login Streak",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Check in daily for escalating coin payouts (Day ${profile?.loginStreak ?: 1L} streak active).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onClaimDailyStreak,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("claim_streak_button")
                            ) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Claim Daily Bonus")
                            }
                            if (!notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CyanHighlight)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Enable Alerts")
                                }
                            }
                        }
                    }
                }
            }

            // Watch-to-Earn Milestones
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = CyanHighlight)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Watch-to-Earn Coin Rewards",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        VixerViewModel.WATCH_MILESTONES.forEach { milestone ->
                            Surface(
                                color = ElevatedSurfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "${milestone.label} Watched",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "+${formatCoins(milestone.coinsReward)} Coins",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberCoin
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onClaimMilestoneDemo(milestone) },
                                        border = BorderStroke(1.dp, AmberCoin.copy(alpha = 0.6f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Credit", color = AmberCoin, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Referral System (+500 Coins)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = EmeraldLive)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Invite Friends • Earn 500 Coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your Code: ${profile?.referralCode ?: "VIXFAMILY"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanHighlight
                            )
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(profile?.referralCode ?: "VIXFAMILY"))
                                    onNotifyMessage("Referral code copied!")
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inviteInput,
                                onValueChange = { inviteInput = it },
                                label = { Text("Friend name or handle") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onInviteFriend(inviteInput)
                                    inviteInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = ObsidianBackground),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Invite +500")
                            }
                        }
                    }
                }
            }

            // Coin Redemption Shop & Premium Tiers
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = CrimsonAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Coin Redemption Shop & Karma-1.1 ultra",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            itemsIndexed(VixerViewModel.PREMIUM_AND_SHOP_OFFERS, key = { _, o -> o.id }) { _, offer ->
                val canAfford = (profile?.coinBalance ?: 0L) >= offer.coinCost
                val alreadyOwned = redemptions.any { it.itemId == offer.id && offer.category == "Digital Item" }
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                    border = BorderStroke(
                        1.dp,
                        if (offer.grantsLifetime) AmberCoin.copy(alpha = 0.7f) else BorderSubtle
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = offer.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanHighlight
                            )
                            Text(
                                text = offer.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = offer.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            val costText = if (offer.grantsLifetime) {
                                "${formatCoins(offer.coinCost)} Lakh Coins"
                            } else {
                                "${formatCoins(offer.coinCost)} Coins"
                            }
                            Text(
                                text = costText,
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberCoin,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onRedeemOffer(offer) },
                            enabled = !alreadyOwned && canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (offer.grantsUltraTier) AmberCoin else CrimsonAccent,
                                contentColor = if (offer.grantsUltraTier) ObsidianBackground else Color.White
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("redeem_${offer.id}")
                        ) {
                            if (alreadyOwned) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Owned")
                            } else {
                                Text("Redeem")
                            }
                        }
                    }
                }
            }

            // Global Leaderboard
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberCoin)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Global Coin Leaderboard",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            when (leaderboardState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanHighlight)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Text(
                            text = leaderboardState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAccent
                        )
                    }
                }

                is UiState.Success -> {
                    val entries = leaderboardState.data
                    if (entries.isEmpty()) {
                        item {
                            Text(
                                text = "Watch movies or claim your daily bonus to appear on the leaderboard!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        itemsIndexed(entries, key = { _, e -> e.userId }) { index, entry ->
                            Surface(
                                color = ElevatedSurface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, if (index == 0) AmberCoin.copy(alpha = 0.6f) else BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (index < 3) AmberCoin.copy(alpha = 0.2f) else ElevatedSurfaceVariant,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "#${index + 1}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (index < 3) AmberCoin else TextSecondary
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = entry.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "${entry.tier} • ${entry.loginStreak}d streak",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${formatCoins(entry.coinBalance)} Coins",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberCoin,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
