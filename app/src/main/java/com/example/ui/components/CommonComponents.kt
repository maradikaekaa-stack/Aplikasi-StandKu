package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MarginHealth
import com.example.domain.StandSummary
import com.example.domain.formatCompactRupiah
import com.example.ui.theme.LossRed
import com.example.ui.theme.LossRedSoft
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenSoft
import com.example.ui.theme.StandTagColors
import com.example.ui.theme.ThinAmber
import com.example.ui.theme.ThinAmberSoft

fun standColorForIndex(index: Int): Color {
  return StandTagColors[index.mod(StandTagColors.size)]
}

@Composable
fun StandBadgeChip(name: String, colorIndex: Int, modifier: Modifier = Modifier) {
  val accent = standColorForIndex(colorIndex)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = accent.copy(alpha = 0.14f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
      Text(
        text = name,
        style = MaterialTheme.typography.labelMedium,
        color = accent,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun MarginHealthBadge(health: MarginHealth, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (health) {
      MarginHealth.HEALTHY -> ProfitGreenSoft to ProfitGreen
      MarginHealth.THIN -> ThinAmberSoft to ThinAmber
      MarginHealth.LOSS -> LossRedSoft to LossRed
    }
  Surface(modifier = modifier, shape = RoundedCornerShape(999.dp), color = bg) {
    Text(
      text = health.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun EmptyStandOnboardingCard(
  title: String,
  subtitle: String,
  primaryActionLabel: String,
  onPrimaryAction: () -> Unit,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_stand),
        contentDescription = "Ilustrasi stand pakaian",
        modifier =
          Modifier.fillMaxWidth().height(170.dp).clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onPrimaryAction,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("empty_primary_action"),
      ) {
        Text(primaryActionLabel)
      }
      if (secondaryActionLabel != null && onSecondaryAction != null) {
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onSecondaryAction,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("empty_secondary_action"),
        ) {
          Text(secondaryActionLabel)
        }
      }
    }
  }
}

@Composable
fun StandComparisonChart(summaries: List<StandSummary>, modifier: Modifier = Modifier) {
  if (summaries.isEmpty()) return
  val maxRevenue =
    summaries.maxOfOrNull { maxOf(it.totalRevenue, it.totalMargin, 1L) }?.coerceAtLeast(1L) ?: 1L
  val revenueColor = MaterialTheme.colorScheme.primary
  val marginColor = MaterialTheme.colorScheme.secondary
  val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Perbandingan Omset & Margin",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          LegendDot(color = revenueColor, label = "Omset")
          LegendDot(color = marginColor, label = "Margin")
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
        val groupCount = summaries.size.coerceAtLeast(1)
        val groupWidth = size.width / groupCount
        val barWidth = (groupWidth * 0.26f).coerceIn(12.dp.toPx(), 36.dp.toPx())
        val gap = 6.dp.toPx()
        val chartHeight = size.height - 8.dp.toPx()

        // Horizontal baseline & mid gridline
        drawLine(
          color = gridLineColor,
          start = Offset(0f, chartHeight),
          end = Offset(size.width, chartHeight),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = gridLineColor.copy(alpha = 0.25f),
          start = Offset(0f, chartHeight * 0.5f),
          end = Offset(size.width, chartHeight * 0.5f),
          strokeWidth = 1.dp.toPx(),
        )

        summaries.forEachIndexed { index, summary ->
          val centerX = groupWidth * index + groupWidth / 2f
          val revRatio = (summary.totalRevenue.toFloat() / maxRevenue.toFloat()).coerceIn(0f, 1f)
          val revHeight = (chartHeight * revRatio).coerceAtLeast(if (summary.totalRevenue > 0) 6.dp.toPx() else 2.dp.toPx())
          drawRoundRect(
            color = revenueColor,
            topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - revHeight),
            size = Size(barWidth, revHeight),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
          )

          val marginVal = summary.totalMargin.coerceAtLeast(0L)
          val marRatio = (marginVal.toFloat() / maxRevenue.toFloat()).coerceIn(0f, 1f)
          val marHeight = (chartHeight * marRatio).coerceAtLeast(if (marginVal > 0) 6.dp.toPx() else 2.dp.toPx())
          drawRoundRect(
            color = marginColor,
            topLeft = Offset(centerX + gap / 2f, chartHeight - marHeight),
            size = Size(barWidth, marHeight),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Row(modifier = Modifier.fillMaxWidth()) {
        summaries.forEach { summary ->
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = summary.stand.name,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = formatCompactRupiah(summary.totalRevenue),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
fun SectionHeaderRow(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      Surface(
        onClick = onAction,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.height(36.dp),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }
  }
}

@Composable
fun InfoStatTile(
  label: String,
  value: String,
  subValue: String? = null,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier.border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium,
      ),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subValue != null) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subValue,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
