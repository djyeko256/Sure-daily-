package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PackageStats
import com.example.model.TipPackage
import com.example.ui.components.CustomerCareCard
import com.example.ui.components.formatOdds
import com.example.ui.components.formatPercent
import com.example.ui.components.formatUnits
import com.example.ui.components.packageVisualStyle
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald

@Composable
fun PackagesScreen(
  packageStats: List<PackageStats>,
  onOpenPackageTips: (TipPackage) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("packages_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      VipShowcaseBanner()
    }

    items(
      items = packageStats,
      key = { it.tipPackage.name },
    ) { stats ->
      PackageTierCard(
        stats = stats,
        onViewTips = { onOpenPackageTips(stats.tipPackage) },
      )
    }

    item {
      CustomerCareCard()
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun VipShowcaseBanner() {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(156.dp)
        .clip(MaterialTheme.shapes.large),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_vip_vault_1797160931072),
      contentDescription = stringResource(R.string.cd_vip_crest),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors =
                listOf(
                  ObsidianBg.copy(alpha = 0.94f),
                  ObsidianBg.copy(alpha = 0.74f),
                  ObsidianBg.copy(alpha = 0.35f),
                ),
            ),
          ),
    )

    Column(
      modifier = Modifier.fillMaxSize().padding(18.dp),
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        color = ChampionshipGold.copy(alpha = 0.18f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
      ) {
        Text(
          text = "5-TIER BETTING LADDER",
          style = MaterialTheme.typography.labelSmall,
          color = ChampionshipGold,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Packages & Live Hit Rates",
        style = MaterialTheme.typography.headlineSmall,
        color = Color.White,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "From daily Free singles up to Mega VIP 50+ accumulators.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFFCBD5E1),
      )
    }
  }
}

@Composable
private fun PackageTierCard(
  stats: PackageStats,
  onViewTips: () -> Unit,
) {
  val pkg = stats.tipPackage
  val style = packageVisualStyle(pkg)

  Card(
    onClick = onViewTips,
    modifier = Modifier.fillMaxWidth().testTag("package_card_${pkg.tierNumber}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (pkg.isVip) 1.3.dp else 1.dp,
        color =
          if (pkg.isVip) style.accent.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = style.container,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, style.accent.copy(alpha = 0.4f)),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = style.icon,
                contentDescription = stringResource(R.string.cd_package_icon),
                tint = style.accent,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = pkg.displayTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (pkg.isVip) {
                Surface(
                  color = style.accent.copy(alpha = 0.16f),
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Text(
                    text = "VIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Text(
              text = "Target Odds: ${pkg.targetOddsRange}",
              style = MaterialTheme.typography.labelMedium,
              color = style.accent,
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = formatPercent(stats.winRatePercent),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
            color = style.accent,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${stats.wonCount}W - ${stats.lostCount}L",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = pkg.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      LinearProgressIndicator(
        progress = { (stats.winRatePercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
        color = style.accent,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PackageMiniMetric(
          label = "Avg Odds",
          value = "@${formatOdds(stats.avgOdds)}",
          modifier = Modifier.weight(1f),
        )
        PackageMiniMetric(
          label = "Net Units",
          value = formatUnits(stats.unitsProfit),
          valueColor =
            if (stats.unitsProfit >= 0) PitchEmerald else MaterialTheme.colorScheme.error,
          modifier = Modifier.weight(1f),
        )
        PackageMiniMetric(
          label = "Best Streak",
          value = "${stats.bestWinStreak}W",
          icon = Icons.Rounded.LocalFireDepartment,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Button(
        onClick = onViewTips,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = style.container,
            contentColor = style.accent,
          ),
        border = BorderStroke(1.dp, style.accent.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("view_package_btn_${pkg.tierNumber}"),
      ) {
        Text(
          text = "View ${pkg.shortTitle} Tips (${stats.pendingCount} Active)",
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun PackageMiniMetric(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
  Surface(
    modifier = modifier,
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(10.dp),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ChampionshipGold,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
          text = value,
          style = MaterialTheme.typography.labelMedium,
          color = valueColor,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
