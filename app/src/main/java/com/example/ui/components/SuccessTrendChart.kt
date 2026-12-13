package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DailyPerformancePoint
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.PitchEmerald
import kotlin.math.max
import kotlin.math.min

private enum class ChartMetricMode(val label: String) {
  WIN_RATE("Win Rate %"),
  UNITS("Net Units"),
}

@Composable
fun SuccessTrendChart(
  points: List<DailyPerformancePoint>,
  modifier: Modifier = Modifier,
) {
  var mode by remember { mutableStateOf(ChartMetricMode.WIN_RATE) }
  val accentColor = if (mode == ChartMetricMode.WIN_RATE) PitchEmerald else ChampionshipGold
  val animProgress by animateFloatAsState(
    targetValue = 1f,
    animationSpec = tween(durationMillis = 650),
    label = "chart_anim",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              if (mode == ChartMetricMode.WIN_RATE) "14-Day Cumulative Hit Rate"
              else "14-Day Cumulative Units",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          val latest = points.lastOrNull()
          if (latest != null) {
            Text(
              text =
                if (mode == ChartMetricMode.WIN_RATE)
                  "Latest: ${formatPercent(latest.cumulativeWinRatePercent)}"
                else "Latest: ${formatUnits(latest.cumulativeUnitsProfit)}",
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ChartMetricMode.entries.forEach { entry ->
            FilterChip(
              selected = mode == entry,
              onClick = { mode = entry },
              label = {
                Text(
                  text = entry.label,
                  style = MaterialTheme.typography.labelSmall,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = accentColor.copy(alpha = 0.18f),
                  selectedLabelColor = accentColor,
                ),
              modifier = Modifier.testTag("chart_mode_${entry.name.lowercase()}"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (points.size < 2) {
        Text(
          text = "Settle at least two days of tips to plot trend history.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 32.dp),
        )
      } else {
        val values =
          points.map {
            if (mode == ChartMetricMode.WIN_RATE) it.cumulativeWinRatePercent
            else it.cumulativeUnitsProfit.toFloat()
          }
        val rawMin = values.minOrNull() ?: 0f
        val rawMax = values.maxOrNull() ?: 100f
        val minVal =
          if (mode == ChartMetricMode.WIN_RATE) min(30f, rawMin - 5f).coerceAtLeast(0f)
          else min(0f, rawMin - 2f)
        val maxVal =
          if (mode == ChartMetricMode.WIN_RATE) max(85f, rawMax + 5f).coerceAtMost(100f)
          else max(5f, rawMax + 2f)
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val gridColor = MaterialTheme.colorScheme.outlineVariant
        val refLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        val surfaceBg = MaterialTheme.colorScheme.surface

        Canvas(
          modifier =
            Modifier.fillMaxWidth().height(170.dp).padding(horizontal = 4.dp, vertical = 6.dp),
        ) {
          val w = size.width
          val h = size.height
          val stepX = w / (values.size - 1).coerceAtLeast(1)

          // Grid lines (top, mid, bottom)
          listOf(0.1f, 0.5f, 0.9f).forEach { ratio ->
            val y = h * ratio
            drawLine(
              color = gridColor,
              start = Offset(0f, y),
              end = Offset(w, y),
              strokeWidth = 1.dp.toPx(),
            )
          }

          // Reference benchmark line (50% win rate or 0 units)
          val benchmarkVal = if (mode == ChartMetricMode.WIN_RATE) 50f else 0f
          if (benchmarkVal in minVal..maxVal) {
            val refY = h - ((benchmarkVal - minVal) / range) * h
            drawLine(
              color = refLineColor,
              start = Offset(0f, refY),
              end = Offset(w, refY),
              strokeWidth = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            )
          }

          val coords =
            values.mapIndexed { index, v ->
              val x = index * stepX
              val normalized = ((v - minVal) / range).coerceIn(0f, 1f)
              val y = h - (normalized * h * animProgress)
              Offset(x, y)
            }

          val linePath = Path()
          val fillPath = Path()
          coords.forEachIndexed { idx, pt ->
            if (idx == 0) {
              linePath.moveTo(pt.x, pt.y)
              fillPath.moveTo(pt.x, h)
              fillPath.lineTo(pt.x, pt.y)
            } else {
              val prev = coords[idx - 1]
              val ctrlX = (prev.x + pt.x) / 2f
              linePath.cubicTo(ctrlX, prev.y, ctrlX, pt.y, pt.x, pt.y)
              fillPath.cubicTo(ctrlX, prev.y, ctrlX, pt.y, pt.x, pt.y)
            }
          }
          fillPath.lineTo(coords.last().x, h)
          fillPath.close()

          drawPath(
            path = fillPath,
            brush =
              Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
              ),
          )

          drawPath(
            path = linePath,
            color = accentColor,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
          )

          coords.forEachIndexed { idx, pt ->
            val radius = if (idx == coords.lastIndex) 5.dp.toPx() else 3.2.dp.toPx()
            drawCircle(color = surfaceBg, radius = radius + 1.5.dp.toPx(), center = pt)
            drawCircle(color = accentColor, radius = radius, center = pt)
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          val first = points.first()
          val mid = points[points.size / 2]
          val last = points.last()
          Text(
            text = first.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = mid.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${last.shortLabel} (Latest)",
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
