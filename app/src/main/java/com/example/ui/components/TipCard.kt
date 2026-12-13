package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BettingTipEntity
import com.example.data.DateUtils
import com.example.model.MatchLeg
import com.example.model.TipStatus

@Composable
fun TipCard(
  tip: BettingTipEntity,
  onClick: () -> Unit,
  onToggleBookmark: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pkgStyle = packageVisualStyle(tip.packageType)
  val statusStyle = statusVisualStyle(tip.status)

  Card(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().testTag("tip_card_${tip.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border =
      BorderStroke(
        width = if (tip.packageType.isVip) 1.2.dp else 1.dp,
        color =
          if (tip.packageType.isVip) pkgStyle.accent.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outline,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top Meta Row: Package Pill + Date + Odds + Bookmark
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = pkgStyle.container,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, pkgStyle.accent.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = pkgStyle.icon,
                contentDescription = stringResource(R.string.cd_package_icon),
                tint = pkgStyle.accent,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = tip.packageType.shortTitle,
                style = MaterialTheme.typography.labelSmall,
                color = pkgStyle.accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }

          Text(
            text = DateUtils.formatDisplayDate(tip.dateKey),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (tip.isAiGenerated) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = stringResource(R.string.ai_badge_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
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

          IconButton(
            onClick = onToggleBookmark,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("bookmark_button_${tip.id}"),
          ) {
            Icon(
              imageVector =
                if (tip.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.cd_bookmark_tip),
              tint =
                if (tip.isBookmarked) pkgStyle.accent
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Slip Title + Combined Odds Highlight
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = tip.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 12.dp),
        )

        Surface(
          color = pkgStyle.accent.copy(alpha = 0.14f),
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, pkgStyle.accent.copy(alpha = 0.45f)),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          ) {
            Text(
              text = "ODDS",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "@${formatOdds(tip.combinedOdds)}",
              style = MaterialTheme.typography.titleMedium,
              fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
              color = pkgStyle.accent,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(10.dp))

      // Match Legs (show up to 3 legs cleanly on card, + indicator if more)
      val visibleLegs = tip.legs.take(3)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        visibleLegs.forEach { leg -> MatchLegCompactRow(leg = leg, accent = pkgStyle.accent) }
        if (tip.legs.size > 3) {
          Text(
            text = "+${tip.legs.size - 3} more legs inside slip — tap to inspect",
            style = MaterialTheme.typography.bodySmall,
            color = pkgStyle.accent,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Confidence Meter + Legs Count
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Model Confidence",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${tip.confidencePercent}%",
              style = MaterialTheme.typography.labelSmall,
              color = pkgStyle.accent,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          LinearProgressIndicator(
            progress = { tip.confidencePercent / 100f },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = pkgStyle.accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
          )
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = if (tip.legs.size == 1) "1 Pick" else "${tip.legs.size}-Fold",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MatchLegCompactRow(
  leg: MatchLeg,
  accent: androidx.compose.ui.graphics.Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f).padding(end = 8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(7.dp).clip(CircleShape).background(accent),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = leg.matchName,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = leg.league,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(11.dp),
          )
          Text(
            text = leg.kickoffTime,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = leg.pick,
        style = MaterialTheme.typography.labelLarge,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "@${formatOdds(leg.odds)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
