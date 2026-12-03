package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.Formatadores
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.StatusBadge
import com.example.ui.components.TipoBadgeStatus
import com.example.ui.components.TipoBanner
import com.example.ui.viewmodel.AnimaisUiState
import com.example.ui.viewmodel.AnimalComTutorItem
import com.example.ui.viewmodel.FiltroAnimais

@Composable
fun AnimaisScreen(
  uiState: AnimaisUiState,
  onSelecionarFiltro: (FiltroAnimais) -> Unit,
  onSolicitarRetirada: (AnimalComTutorItem) -> Unit,
  onConfirmarRetirada: () -> Unit,
  onCancelarRetirada: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val listaExibida =
    when (uiState.filtro) {
      FiltroAnimais.PRESENTES -> uiState.animaisPresentes
      FiltroAnimais.RETIRADOS -> uiState.animaisRetirados
    }

  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    TabRow(
      selectedTabIndex = uiState.filtro.ordinal,
      containerColor = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
    ) {
      Tab(
        selected = uiState.filtro == FiltroAnimais.PRESENTES,
        onClick = { onSelecionarFiltro(FiltroAnimais.PRESENTES) },
        text = { Text("Presentes (${uiState.animaisPresentes.size})") },
        modifier = Modifier.testTag("animais_tab_presentes"),
      )
      Tab(
        selected = uiState.filtro == FiltroAnimais.RETIRADOS,
        onClick = { onSelecionarFiltro(FiltroAnimais.RETIRADOS) },
        text = { Text("Retirados (${uiState.animaisRetirados.size})") },
        modifier = Modifier.testTag("animais_tab_retirados"),
      )
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (uiState.mensagemFeedback != null || uiState.mensagemAviso != null) {
        item {
          Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
            AnimatedVisibility(visible = uiState.mensagemFeedback != null) {
              uiState.mensagemFeedback?.let { msg ->
                FeedbackBanner(
                  mensagem = msg,
                  tipo = TipoBanner.SUCESSO,
                  modifier = Modifier.testTag("animais_sucesso_banner"),
                )
              }
            }
            AnimatedVisibility(visible = uiState.mensagemAviso != null) {
              uiState.mensagemAviso?.let { msg ->
                FeedbackBanner(
                  mensagem = msg,
                  tipo = TipoBanner.AVISO,
                  modifier = Modifier.testTag("animais_aviso_banner"),
                )
              }
            }
          }
        }
      }

      if (listaExibida.isEmpty()) {
        item {
          val (titulo, descricao, icon) =
            if (uiState.filtro == FiltroAnimais.PRESENTES) {
              Triple(
                "Nenhum animal presente no momento",
                "Os animais registrados na tela Recebimento aparecerão aqui enquanto estiverem no estabelecimento.",
                Icons.Filled.Pets,
              )
            } else {
              Triple(
                "Nenhum animal retirado ainda",
                "Quando você marcar um animal como retirado, o histórico de saída aparecerá nesta aba.",
                Icons.Filled.TaskAlt,
              )
            }
          EmptyStateCard(
            icon = icon,
            titulo = titulo,
            descricao = descricao,
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          )
        }
      } else {
        items(listaExibida, key = { it.animal.id }) { item ->
          AnimalStatusCard(
            item = item,
            onMarcarRetirado = { onSolicitarRetirada(item) },
            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
          )
        }
      }
    }
  }

  uiState.animalAguardandoConfirmacao?.let { item ->
    AlertDialog(
      onDismissRequest = onCancelarRetirada,
      icon = {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      title = { Text("Confirmar retirada") },
      text = {
        Text(
          text =
            "Deseja realmente registrar a retirada do animal \"${item.animal.nome}\" (Tutor: ${item.tutorNome})?",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      dismissButton = {
        TextButton(
          onClick = onCancelarRetirada,
          modifier = Modifier.testTag("animais_dialog_cancelar_button"),
        ) {
          Text("Cancelar")
        }
      },
      confirmButton = {
        Button(
          onClick = onConfirmarRetirada,
          modifier = Modifier.testTag("animais_dialog_confirmar_button"),
        ) {
          Text("Confirmar")
        }
      },
    )
  }
}

@Composable
private fun AnimalStatusCard(
  item: AnimalComTutorItem,
  onMarcarRetirado: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animal = item.animal
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = animal.nome,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Tutor: ${item.tutorNome} • Atendimento #${item.numeroIdentificacao}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        StatusBadge(
          tipo =
            if (animal.estaPresente) TipoBadgeStatus.PRESENTE else TipoBadgeStatus.RETIRADO
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ColunaCampoCompacto(
          rotulo = "Porte",
          valor = animal.porte,
          modifier = Modifier.weight(0.75f),
        )
        ColunaCampoCompacto(
          rotulo = "Serviços",
          valor = animal.servicos.joinToString(", ") { it.nome },
          modifier = Modifier.weight(1.45f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ColunaCampoCompacto(
          rotulo = "Entrada",
          valor = Formatadores.formatarDataHora(animal.horarioEntrada),
          modifier = Modifier.weight(1f),
        )
        ColunaCampoCompacto(
          rotulo = "Previsão de retirada",
          valor = Formatadores.formatarDataHora(animal.previsaoRetirada),
          modifier = Modifier.weight(1f),
        )
      }

      animal.retirada?.let { retirada ->
        ColunaCampoCompacto(
          rotulo = "Retirado em",
          valor = Formatadores.formatarDataHora(retirada.dataHoraRetirada),
          modifier = Modifier.fillMaxWidth(),
        )
      }

      if (animal.estaPresente) {
        OutlinedButton(
          onClick = onMarcarRetirado,
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .testTag("animal_retirar_button_${animal.id}"),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
          Icon(
            imageVector = Icons.Filled.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Marcar como retirado", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun ColunaCampoCompacto(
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
