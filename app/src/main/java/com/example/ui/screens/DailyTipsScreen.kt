package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.BettingTipEntity
import com.example.model.TipPackage
import com.example.ui.AiGenerationState
import com.example.ui.ApexUiState
import com.example.ui.DateFilter
import com.example.ui.components.CustomerCareCompactBar
import com.example.ui.components.TipCard
import com.example.ui.components.formatPercent
import com.example.ui.components.formatUnits
import com.example.ui.components.packageVisualStyle
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald

@Composable
fun DailyTipsScreen(
  uiState: ApexUiState,
  onSelectDateFilter: (DateFilter) -> Unit,
  onSelectPackageFilter: (TipPackage?) -> Unit,
  onOpenTipDetail: (BettingTipEntity) -> Unit,
  onToggleBookmark: (BettingTipEntity) -> Unit,
  onRefreshDailyTips: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("daily_tips_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Atmospheric Stadium Hero Banner with Live KPIs
    item {
      HeroStadiumBanner(uiState = uiState)
    }

    // Daily AI Drop Active Indicator
    val isGeneratingAi = uiState.aiGenerationState is AiGenerationState.Loading
    val aiError = (uiState.aiGenerationState as? AiGenerationState.Error)?.message

    item {
      val todayCount = uiState.allTips.count { it.dateKey == uiState.todayDisplayDate }
      DailyDropBanner(
        todayDisplayDate = uiState.todayDisplayDate,
        todayTipCount = todayCount,
        isGenerating = isGeneratingAi,
        onRefresh = onRefreshDailyTips,
      )
    }

    if (aiError != null) {
      item {
        AiErrorBanner(
          message = aiError,
          onRetry = onRefreshDailyTips,
        )
      }
    }

    // Today / History / Tracked Segmented Selector
    item {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().testTag("date_filter_row"),
      ) {
        DateFilter.entries.forEachIndexed { index, filter ->
          SegmentedButton(
            selected = uiState.selectedDateFilter == filter,
            onClick = { onSelectDateFilter(filter) },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = DateFilter.entries.size),
            icon = {
              val icon =
                when (filter) {
                  DateFilter.TODAY -> Icons.Rounded.Today
                  DateFilter.HISTORY -> Icons.Rounded.History
                  DateFilter.SAVED -> Icons.Rounded.Bookmark
                }
              Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            modifier = Modifier.testTag("date_filter_${filter.name.lowercase()}"),
          ) {
            Text(text = filter.label, maxLines = 1)
          }
        }
      }
    }

    // 5-Package Tier Horizontal Filter Pills
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.selectedPackageFilter == null,
          onClick = { onSelectPackageFilter(null) },
          label = { Text(stringResource(R.string.filter_all_packages)) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
          modifier = Modifier.testTag("pkg_filter_all"),
        )

        TipPackage.entries.forEach { pkg ->
          val style = packageVisualStyle(pkg)
          FilterChip(
            selected = uiState.selectedPackageFilter == pkg,
            onClick = {
              onSelectPackageFilter(if (uiState.selectedPackageFilter == pkg) null else pkg)
            },
            leadingIcon = {
              Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accent,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text(pkg.shortTitle) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = style.container,
                selectedLabelColor = style.accent,
              ),
            modifier = Modifier.testTag("pkg_filter_${pkg.tierNumber}"),
          )
        }
      }
    }

    if (uiState.filteredTips.isEmpty()) {
      item {
        if (isGeneratingAi && uiState.selectedDateFilter == DateFilter.TODAY) {
          AiGeneratingPlaceholderCard()
        } else {
          EmptyTipsState()
        }
      }
    } else {
      items(
        items = uiState.filteredTips,
        key = { it.id },
      ) { tip ->
        TipCard(
          tip = tip,
          onClick = { onOpenTipDetail(tip) },
          onToggleBookmark = { onToggleBookmark(tip) },
        )
      }
    }

    item {
      CustomerCareCompactBar()
    }

    item {
      Text(
        text = stringResource(R.string.disclaimer_notice),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
      )
    }
  }
}

@Composable
private fun HeroStadiumBanner(uiState: ApexUiState) {
  val overall = uiState.overallStats
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(186.dp)
        .clip(MaterialTheme.shapes.large),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_stadium_1797160930581),
      contentDescription = stringResource(R.string.cd_hero_stadium),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  ObsidianBg.copy(alpha = 0.45f),
                  ObsidianBg.copy(alpha = 0.85f),
                  ObsidianBg.copy(alpha = 0.96f),
                ),
            ),
          ),
    )

    Column(
      modifier = Modifier.fillMaxSize().padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.labelSmall,
          color = PitchEmerald,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.hero_today_board),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
        Text(
          text = "${uiState.todayDisplayDate} • 5 Packages Active",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HeroStatChip(
          label = stringResource(R.string.hero_win_rate_label),
          value = formatPercent(overall.winRatePercent),
          accent = PitchEmerald,
          modifier = Modifier.weight(1f),
        )
        HeroStatChip(
          label = stringResource(R.string.hero_units_label),
          value = formatUnits(overall.unitsProfit),
          accent = ChampionshipGold,
          modifier = Modifier.weight(1f),
        )
        HeroStatChip(
          label = stringResource(R.string.hero_streak_label),
          value = "${overall.bestWinStreak}W",
          accent = Color(0xFF38BDF8),
          modifier = Modifier.weight(0.8f),
        )
      }
    }
  }
}

@Composable
private fun HeroStatChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = Color(0xFF101822).copy(alpha = 0.84f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF94A3B8),
        maxLines = 1,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun EmptyTipsState() {
  Surface(
    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
    color = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.FilterListOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp),
      )
      Text(
        text = stringResource(R.string.empty_tips_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.empty_tips_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun DailyDropBanner(
  todayDisplayDate: String,
  todayTipCount: Int,
  isGenerating: Boolean,
  onRefresh: () -> Unit,
) {
  Surface(
    onClick = { if (!isGenerating) onRefresh() },
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("daily_drop_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = PitchEmerald,
          modifier = Modifier.size(18.dp),
        )
        Column {
          Text(
            text = stringResource(R.string.daily_drop_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (isGenerating) {
                stringResource(R.string.daily_drop_generating)
              } else {
                stringResource(R.string.daily_drop_subtitle, todayTipCount, todayDisplayDate)
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.testTag("generate_ai_tips_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (isGenerating) {
            CircularProgressIndicator(
              modifier = Modifier.size(13.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_refresh_daily),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(14.dp),
            )
          }
          Text(
            text = stringResource(R.string.action_refresh_daily),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun AiGeneratingPlaceholderCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
    color = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(32.dp),
        color = PitchEmerald,
        strokeWidth = 3.dp,
      )
      Text(
        text = stringResource(R.string.daily_drop_generating),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun AiErrorBanner(
  message: String,
  onRetry: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
      TextButton(
        onClick = onRetry,
        modifier = Modifier.testTag("ai_retry_button"),
      ) {
        Text(
          text = stringResource(R.string.action_retry),
          color = MaterialTheme.colorScheme.onErrorContainer,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
