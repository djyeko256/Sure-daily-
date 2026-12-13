package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.TipPackage
import com.example.model.TipStatus
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldContainer
import com.example.ui.theme.CrimsonLoss
import com.example.ui.theme.CrimsonLossContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MegaRoseGold
import com.example.ui.theme.MegaRoseGoldContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldContainer
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.RoyalVioletContainer
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextSecondaryDark

data class PackageVisualStyle(
  val accent: Color,
  val container: Color,
  val icon: ImageVector,
)

@Composable
fun packageVisualStyle(tipPackage: TipPackage): PackageVisualStyle =
  when (tipPackage) {
    TipPackage.FREE_TIPS ->
      PackageVisualStyle(
        accent = PitchEmerald,
        container = PitchEmeraldContainer,
        icon = Icons.Rounded.Verified,
      )
    TipPackage.ODD_2_FREE ->
      PackageVisualStyle(
        accent = ElectricCyan,
        container = ElectricCyanContainer,
        icon = Icons.Rounded.Bolt,
      )
    TipPackage.ODD_4_PLUS ->
      PackageVisualStyle(
        accent = RoyalViolet,
        container = RoyalVioletContainer,
        icon = Icons.Rounded.LocalFireDepartment,
      )
    TipPackage.VIP_ODD_10_PLUS ->
      PackageVisualStyle(
        accent = ChampionshipGold,
        container = ChampionshipGoldContainer,
        icon = Icons.Rounded.AutoAwesome,
      )
    TipPackage.MEGA_VIP_ODD_50_PLUS ->
      PackageVisualStyle(
        accent = MegaRoseGold,
        container = MegaRoseGoldContainer,
        icon = Icons.Rounded.Diamond,
      )
  }

data class StatusVisualStyle(
  val contentColor: Color,
  val containerColor: Color,
)

fun statusVisualStyle(status: TipStatus): StatusVisualStyle =
  when (status) {
    TipStatus.WON -> StatusVisualStyle(PitchEmerald, PitchEmeraldContainer)
    TipStatus.LOST -> StatusVisualStyle(CrimsonLoss, CrimsonLossContainer)
    TipStatus.PENDING -> StatusVisualStyle(PendingAmber, PendingAmberContainer)
    TipStatus.VOID -> StatusVisualStyle(TextSecondaryDark, SlateElevated)
  }

fun formatOdds(odds: Double): String = String.format(java.util.Locale.US, "%.2f", odds)

fun formatPercent(value: Float): String = String.format(java.util.Locale.US, "%.1f%%", value)

fun formatUnits(units: Double): String {
  val prefix = if (units >= 0) "+" else ""
  return "$prefix${String.format(java.util.Locale.US, "%.2fu", units)}"
}
