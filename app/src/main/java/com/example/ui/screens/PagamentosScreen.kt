package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.Formatadores
import com.example.model.Atendimento
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.StatusBadge
import com.example.ui.components.TipoBadgeStatus
import com.example.ui.components.TipoBanner
import com.example.ui.viewmodel.PagamentosUiState

@Composable
fun PagamentosScreen(
  uiState: PagamentosUiState,
  onSelecionarAtendimento: (Atendimento) -> Unit,
  onGerarCodigoPix: () -> Unit,
  onCopiarCodigoEConfirmar: ((String) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (uiState.mensagemSucesso != null || uiState.mensagemAviso != null) {
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AnimatedVisibility(visible = uiState.mensagemSucesso != null) {
            uiState.mensagemSucesso?.let { msg ->
              FeedbackBanner(
                mensagem = msg,
                tipo = TipoBanner.SUCESSO,
                modifier = Modifier.testTag("pagamentos_sucesso_banner"),
              )
            }
          }
          AnimatedVisibility(visible = uiState.mensagemAviso != null) {
            uiState.mensagemAviso?.let { msg ->
              FeedbackBanner(
                mensagem = msg,
                tipo = TipoBanner.AVISO,
                modifier = Modifier.testTag("pagamentos_aviso_banner"),
              )
            }
          }
        }
      }
    }

    // Painel de resumo e simulação PIX do atendimento selecionado
    uiState.atendimentoSelecionado?.let { selecionado ->
      item {
        Card(
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Atendimento #${selecionado.numeroIdentificacao}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              StatusBadge(
                tipo =
                  if (selecionado.pagamentoPago) TipoBadgeStatus.PAGAMENTO_PAGO
                  else TipoBadgeStatus.PAGAMENTO_PENDENTE
              )
            }

            Text(
              text =
                "Tutor: ${selecionado.tutor.nome} • Animais: ${selecionado.animais.joinToString(", ") { it.nome }}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Total devido:",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = Formatadores.formatarMoeda(selecionado.valorTotal),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            if (uiState.codigoPixGerado == null) {
              Button(
                onClick = onGerarCodigoPix,
                enabled = uiState.contagemRegressivaSegundos == null,
                modifier =
                  Modifier.fillMaxWidth().height(48.dp).testTag("pagamentos_gerar_pix_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.QrCode2,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gerar código PIX", style = MaterialTheme.typography.labelLarge)
              }
            } else {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

              Text(
                text =
                  "Código PIX fictício para demonstração acadêmica (sem transação real).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )

              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = uiState.codigoPixGerado,
                  style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(10.dp).testTag("pagamentos_codigo_pix_text"),
                )
              }

              AnimatedVisibility(visible = uiState.contagemRegressivaSegundos != null) {
                uiState.contagemRegressivaSegundos?.let { segundos ->
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = "Código copiado! Confirmando pagamento em ${segundos}s...",
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.testTag("pagamentos_contagem_text"),
                    )
                    LinearProgressIndicator(
                      progress = { (6 - segundos) / 5f },
                      modifier = Modifier.fillMaxWidth(),
                    )
                  }
                }
              }

              OutlinedButton(
                onClick = {
                  onCopiarCodigoEConfirmar { codigo ->
                    val clipboard =
                      context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Código PIX Fictício", codigo))
                  }
                },
                enabled = uiState.contagemRegressivaSegundos == null,
                modifier =
                  Modifier.fillMaxWidth()
                    .height(48.dp)
                    .testTag("pagamentos_copiar_codigo_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copiar código", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }

    if (uiState.atendimentosPendentes.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.Payments,
          titulo = "Não existem pagamentos pendentes",
          descricao = "Todos os atendimentos registrados já foram quitados ou não há cobranças em aberto.",
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        )
      }
    } else {
      item {
        Text(
          text = "Pagamentos pendentes (${uiState.atendimentosPendentes.size})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        )
      }

      items(uiState.atendimentosPendentes, key = { it.id }) { atendimento ->
        val estaSelecionado = uiState.atendimentoSelecionado?.id == atendimento.id
        PagamentoPendenteCard(
          atendimento = atendimento,
          selecionado = estaSelecionado,
          onClick = { onSelecionarAtendimento(atendimento) },
          modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        )
      }
    }
  }
}

@Composable
private fun PagamentoPendenteCard(
  atendimento: Atendimento,
  selecionado: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier.testTag("pagamento_card_${atendimento.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (selecionado) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = if (selecionado) 1.5.dp else 1.dp,
        color =
          if (selecionado) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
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
        Text(
          text = "#${atendimento.numeroIdentificacao} • ${atendimento.tutor.nome}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        StatusBadge(tipo = TipoBadgeStatus.PAGAMENTO_PENDENTE)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Animais: ${atendimento.animais.joinToString(", ") { it.nome }}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 8.dp),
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
