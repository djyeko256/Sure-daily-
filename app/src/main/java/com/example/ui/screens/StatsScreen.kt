package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BettingTipEntity
import com.example.data.DateUtils
import com.example.model.PackageStats
import com.example.model.TipPackage
import com.example.model.TipStatus
import com.example.ui.ApexUiState
import com.example.ui.components.SuccessTrendChart
import com.example.ui.components.formatOdds
import com.example.ui.components.formatPercent
import com.example.ui.components.formatUnits
import com.example.ui.components.packageVisualStyle
import com.example.ui.components.statusVisualStyle
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PitchEmerald

@Composable
fun StatsScreen(
  uiState: ApexUiState,
  onSelectStatsPackage: (TipPackage?) -> Unit,
  onSelectStatsOutcome: (TipStatus?) -> Unit,
  onOpenTipDetail: (BettingTipEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val overall = uiState.overallStats
  val ledgerTips =
    uiState.allTips
      .filter { it.status == TipStatus.WON || it.status == TipStatus.LOST }
      .filter { uiState.statsPackageFilter == null || it.packageType == uiState.statsPackageFilter }
      .filter { uiState.statsOutcomeFilter == null || it.status == uiState.statsOutcomeFilter }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("stats_screen_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text(
          text = stringResource(R.string.stats_screen_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.stats_screen_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // 2x2 KPI Summary Grid
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatCard(
            title = "Overall Hit Rate",
            value = formatPercent(overall.winRatePercent),
            subtitle = "${overall.wonCount} Won / ${overall.settledCount} Settled",
            icon = Icons.Rounded.EmojiEvents,
            accent = PitchEmerald,
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            title = "Net Profit (1u Flat)",
            value = formatUnits(overall.unitsProfit),
            subtitle = "ROI: ${formatPercent(overall.roiPercent)}",
            icon = Icons.Rounded.AutoGraph,
            accent = ChampionshipGold,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatCard(
            title = "Win Streak",
            value = "${overall.currentWinStreak}W Current",
            subtitle = "Best Run: ${overall.bestWinStreak}W",
            icon = Icons.Rounded.LocalFireDepartment,
            accent = Color(0xFFFB7185),
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            title = "Active / Pending",
            value = "${overall.pendingCount} Tips",
            subtitle = "${overall.totalTips} Total Tracked",
            icon = Icons.Rounded.ShowChart,
            accent = ElectricCyan,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Custom Canvas 14-Day Trend Chart
    item {
      SuccessTrendChart(points = uiState.dailyTimeline)
    }

    // Package-by-Package Success Breakdown
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.stats_package_breakdown_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          uiState.packageStats.forEach { pkgStats ->
            PackageBreakdownRow(stats = pkgStats)
          }
        }
      }
    }

    // Settled Ledger Header + Filters
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.stats_ledger_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.statsOutcomeFilter == null,
            onClick = { onSelectStatsOutcome(null) },
            label = { Text("All Outcomes") },
          )
          FilterChip(
            selected = uiState.statsOutcomeFilter == TipStatus.WON,
            onClick = {
              onSelectStatsOutcome(
                if (uiState.statsOutcomeFilter == TipStatus.WON) null else TipStatus.WON
              )
            },
            label = { Text("Won Only") },
          )
          FilterChip(
            selected = uiState.statsOutcomeFilter == TipStatus.LOST,
            onClick = {
              onSelectStatsOutcome(
                if (uiState.statsOutcomeFilter == TipStatus.LOST) null else TipStatus.LOST
              )
            },
            label = { Text("Lost Only") },
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.statsPackageFilter == null,
            onClick = { onSelectStatsPackage(null) },
            label = { Text("All Packages") },
          )
          TipPackage.entries.forEach { pkg ->
            val style = packageVisualStyle(pkg)
            FilterChip(
              selected = uiState.statsPackageFilter == pkg,
              onClick = {
                onSelectStatsPackage(if (uiState.statsPackageFilter == pkg) null else pkg)
              },
              label = { Text(pkg.shortTitle) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = style.container,
                  selectedLabelColor = style.accent,
                ),
            )
          }
        }
      }
    }

    items(
      items = ledgerTips,
      key = { "ledger_${it.id}" },
    ) { tip ->
      LedgerRowCard(tip = tip, onClick = { onOpenTipDetail(tip) })
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun KpiStatCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun PackageBreakdownRow(stats: PackageStats) {
  val style = packageVisualStyle(stats.tipPackage)
  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = style.icon,
          contentDescription = null,
          tint = style.accent,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = stats.tipPackage.displayTitle,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "${stats.wonCount}/${stats.settledCount}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = formatPercent(stats.winRatePercent),
          style = MaterialTheme.typography.labelMedium,
          color = style.accent,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    LinearProgressIndicator(
      progress = { (stats.winRatePercent / 100f).coerceIn(0f, 1f) },
      modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
      color = style.accent,
      trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
  }
}

@Composable
private fun LedgerRowCard(
  tip: BettingTipEntity,
  onClick: () -> Unit,
) {
  val pkgStyle = packageVisualStyle(tip.packageType)
  val statusStyle = statusVisualStyle(tip.status)

  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("ledger_item_${tip.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = tip.packageType.shortTitle,
            style = MaterialTheme.typography.labelSmall,
            color = pkgStyle.accent,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "•",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = DateUtils.formatDisplayDate(tip.dateKey),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = tip.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "@${formatOdds(tip.combinedOdds)}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          color = statusStyle.containerColor,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = tip.status.label,
            style = MaterialTheme.typography.labelSmall,
            color = statusStyle.contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}
