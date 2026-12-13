package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldContainer

private const val CUSTOMER_CARE_DISPLAY_NUMBER = "0749396000"
private const val CUSTOMER_CARE_WHATSAPP_E164 = "256749396000"

@Composable
fun CustomerCareCard(modifier: Modifier = Modifier) {
  val context = LocalContext.current

  Surface(
    modifier = modifier.fillMaxWidth().testTag("customer_care_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.4f)),
    tonalElevation = 2.dp,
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
            color = PitchEmeraldContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.4f)),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.SupportAgent,
                contentDescription = stringResource(R.string.cd_customer_care),
                tint = PitchEmerald,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Column {
            Text(
              text = stringResource(R.string.customer_care_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.customer_care_whatsapp_label, CUSTOMER_CARE_DISPLAY_NUMBER),
              style = MaterialTheme.typography.labelMedium,
              color = PitchEmerald,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        IconButton(
          onClick = { copyCareNumber(context) },
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("customer_care_copy_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.cd_copy_care_number),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(R.string.customer_care_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = { openWhatsAppCare(context) },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = PitchEmerald,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.4f).testTag("customer_care_whatsapp_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Chat,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_chat_whatsapp),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = { openDialerCare(context) },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.weight(0.9f).testTag("customer_care_call_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Call,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_call_care),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
fun CustomerCareCompactBar(modifier: Modifier = Modifier) {
  val context = LocalContext.current

  Surface(
    onClick = { openWhatsAppCare(context) },
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.4f)),
    modifier = modifier.fillMaxWidth().testTag("customer_care_compact_bar"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.SupportAgent,
          contentDescription = stringResource(R.string.cd_customer_care),
          tint = PitchEmerald,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = stringResource(R.string.customer_care_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.customer_care_whatsapp_label, CUSTOMER_CARE_DISPLAY_NUMBER),
            style = MaterialTheme.typography.labelSmall,
            color = PitchEmerald,
          )
        }
      }

      Surface(
        color = PitchEmeraldContainer,
        shape = RoundedCornerShape(8.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Chat,
            contentDescription = null,
            tint = PitchEmerald,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.action_whatsapp_short),
            style = MaterialTheme.typography.labelSmall,
            color = PitchEmerald,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

private fun openWhatsAppCare(context: Context) {
  val message = Uri.encode("Hello Sure Dally Customer Care, I need assistance.")
  val waUri = Uri.parse("https://wa.me/$CUSTOMER_CARE_WHATSAPP_E164?text=$message")
  val intent = Intent(Intent.ACTION_VIEW, waUri)
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    openDialerCare(context)
  }
}

private fun openDialerCare(context: Context) {
  val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$CUSTOMER_CARE_DISPLAY_NUMBER"))
  try {
    context.startActivity(dialIntent)
  } catch (_: ActivityNotFoundException) {
    copyCareNumber(context)
  }
}

private fun copyCareNumber(context: Context) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("WhatsApp Customer Care", CUSTOMER_CARE_DISPLAY_NUMBER))
  Toast.makeText(
    context,
    context.getString(R.string.toast_care_number_copied, CUSTOMER_CARE_DISPLAY_NUMBER),
    Toast.LENGTH_SHORT,
  ).show()
}
