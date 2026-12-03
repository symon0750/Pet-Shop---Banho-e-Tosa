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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusPresentContainer
import com.example.ui.theme.StatusPresentText
import com.example.ui.theme.StatusRetiredContainer
import com.example.ui.theme.StatusRetiredText
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusSuccessText

enum class TipoBadgeStatus {
  PRESENTE,
  RETIRADO,
  PAGAMENTO_PENDENTE,
  PAGAMENTO_PAGO,
}

@Composable
fun StatusBadge(
  tipo: TipoBadgeStatus,
  modifier: Modifier = Modifier,
) {
  val (texto, containerColor, contentColor, icon) =
    when (tipo) {
      TipoBadgeStatus.PRESENTE ->
        Quadruple("Presente", StatusPresentContainer, StatusPresentText, Icons.Filled.Pets)
      TipoBadgeStatus.RETIRADO ->
        Quadruple("Retirado", StatusRetiredContainer, StatusRetiredText, Icons.Filled.TaskAlt)
      TipoBadgeStatus.PAGAMENTO_PENDENTE ->
        Quadruple("Pendente", StatusPendingContainer, StatusPendingText, Icons.Filled.Schedule)
      TipoBadgeStatus.PAGAMENTO_PAGO ->
        Quadruple("Pago", StatusSuccessContainer, StatusSuccessText, Icons.Filled.CheckCircle)
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
      )
    }
  }
}

enum class TipoBanner {
  ERRO,
  AVISO,
  SUCESSO,
  INFO,
}

@Composable
fun FeedbackBanner(
  mensagem: String,
  tipo: TipoBanner,
  modifier: Modifier = Modifier,
) {
  val (containerColor, contentColor, icon) =
    when (tipo) {
      TipoBanner.ERRO ->
        Triple(
          MaterialTheme.colorScheme.errorContainer,
          MaterialTheme.colorScheme.onErrorContainer,
          Icons.Filled.ErrorOutline,
        )
      TipoBanner.AVISO ->
        Triple(StatusPendingContainer, StatusPendingText, Icons.Filled.WarningAmber)
      TipoBanner.SUCESSO ->
        Triple(StatusSuccessContainer, StatusSuccessText, Icons.Filled.CheckCircle)
      TipoBanner.INFO ->
        Triple(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
          Icons.Filled.Info,
        )
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.small,
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = mensagem,
        style = MaterialTheme.typography.bodyMedium,
        color = contentColor,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  titulo: String,
  descricao: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(56.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(14.dp),
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = titulo,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = descricao,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private data class Quadruple<A, B, C, D>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
)
