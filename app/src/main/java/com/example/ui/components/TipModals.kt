package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BettingTipEntity
import com.example.data.DateUtils
import com.example.model.TipStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipDetailBottomSheet(
  tip: BettingTipEntity,
  onDismiss: () -> Unit,
  onStatusChange: (TipStatus) -> Unit,
  onToggleBookmark: () -> Unit,
  onDeleteCustomTip: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val pkgStyle = packageVisualStyle(tip.packageType)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = pkgStyle.container,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, pkgStyle.accent.copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = pkgStyle.icon,
              contentDescription = null,
              tint = pkgStyle.accent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = tip.packageType.displayTitle,
              style = MaterialTheme.typography.labelLarge,
              color = pkgStyle.accent,
            )
          }
        }

        Row {
          IconButton(onClick = onToggleBookmark) {
            Icon(
              imageVector =
                if (tip.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              contentDescription = stringResource(R.string.cd_bookmark_tip),
              tint = pkgStyle.accent,
            )
          }
          if (tip.isUserCustom) {
            IconButton(onClick = onDeleteCustomTip) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete custom tip",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_close),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = tip.title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = DateUtils.formatDisplayDate(tip.dateKey),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "•",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "Combined Odds @${formatOdds(tip.combinedOdds)}",
          style = MaterialTheme.typography.labelLarge,
          fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
          color = pkgStyle.accent,
        )
        Text(
          text = "•",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "${tip.confidencePercent}% Conf.",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // All Legs Breakdown
      Text(
        text = "SLIP SELECTIONS (${tip.legs.size})",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tip.legs.forEachIndexed { idx, leg ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                  text = "${idx + 1}. ${leg.matchName}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${leg.league} • ${leg.kickoffTime}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = leg.pick,
                  style = MaterialTheme.typography.labelLarge,
                  color = pkgStyle.accent,
                )
                Text(
                  text = "@${formatOdds(leg.odds)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Analyst Note
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Insights,
            contentDescription = null,
            tint = pkgStyle.accent,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = tip.analysisNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(14.dp))

      // Result Outcome Updater (updates success rate & charts immediately)
      Text(
        text = "TRACK OUTCOME (UPDATES SUCCESS RATE)",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TipStatus.entries.forEach { statusOption ->
          val stStyle = statusVisualStyle(statusOption)
          val selected = tip.status == statusOption
          FilterChip(
            selected = selected,
            onClick = { onStatusChange(statusOption) },
            label = {
              Text(
                text = statusOption.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            },
            leadingIcon =
              if (selected) {
                {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                  )
                }
              } else null,
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = stStyle.containerColor,
                selectedLabelColor = stStyle.contentColor,
                selectedLeadingIconColor = stStyle.contentColor,
              ),
            modifier = Modifier.weight(1f).testTag("status_option_${statusOption.name.lowercase()}"),
          )
        }
      }
    }
  }
}
