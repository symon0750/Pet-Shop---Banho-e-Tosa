package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.config.Formatadores
import com.example.model.Atendimento
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TipoBadgeStatus

@Composable
fun AtendimentosRegistradosScreen(
  atendimentos: List<Atendimento>,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (atendimentos.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.AutoMirrored.Filled.Assignment,
          titulo = "Não há atendimentos cadastrados",
          descricao = "Registre um novo recebimento para visualizar o histórico completo nesta tela.",
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        )
      }
    } else {
      items(atendimentos, key = { it.id }) { atendimento ->
        AtendimentoHistoricoCard(
          atendimento = atendimento,
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        )
      }
    }
  }
}

@Composable
private fun AtendimentoHistoricoCard(
  atendimento: Atendimento,
  modifier: Modifier = Modifier,
) {
  val todosServicos =
    atendimento.animais
      .flatMap { animal -> animal.servicos.map { it.nome } }
      .distinct()
      .joinToString(", ")

  Card(
    modifier = modifier.testTag("atendimento_card_${atendimento.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = "Atendimento #${atendimento.numeroIdentificacao}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = Formatadores.formatarDataHora(atendimento.dataHoraRegistro),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusBadge(
          tipo =
            if (atendimento.pagamentoPago) TipoBadgeStatus.PAGAMENTO_PAGO
            else TipoBadgeStatus.PAGAMENTO_PENDENTE
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CampoHistoricoCompacto(
          rotulo = "Tutor",
          valor = atendimento.tutor.nome,
          modifier = Modifier.weight(1.2f),
        )
        CampoHistoricoCompacto(
          rotulo = "Telefone",
          valor = atendimento.tutor.telefone,
          modifier = Modifier.weight(1f),
        )
      }

      CampoHistoricoCompacto(
        rotulo = "Animais (${atendimento.animais.size})",
        valor =
          atendimento.animais.joinToString(", ") { animal ->
            val situacao = if (animal.estaPresente) "Presente" else "Retirado"
            "${animal.nome} ($situacao)"
          },
        modifier = Modifier.fillMaxWidth(),
      )

      CampoHistoricoCompacto(
        rotulo = "Serviços solicitados",
        valor = todosServicos,
        modifier = Modifier.fillMaxWidth(),
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Valor total",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = Formatadores.formatarMoeda(atendimento.valorTotal),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun CampoHistoricoCompacto(
  rotulo: String,
  valor: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
    Text(
      text = rotulo,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = valor,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
