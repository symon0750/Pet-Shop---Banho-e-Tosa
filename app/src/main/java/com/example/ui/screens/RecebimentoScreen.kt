package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.ConfiguracaoServicos
import com.example.config.Formatadores
import com.example.config.PorteAnimal
import com.example.config.TipoServico
import com.example.model.Atendente
import com.example.model.Atendimento
import com.example.model.Tutor
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.TipoBanner
import com.example.ui.theme.StatusSuccessText
import com.example.ui.viewmodel.AnimalFormularioItem
import com.example.ui.viewmodel.RecebimentoUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecebimentoScreen(
  atendente: Atendente,
  uiState: RecebimentoUiState,
  tutoresCadastrados: List<Tutor>,
  onTutorNomeChange: (String) -> Unit,
  onTutorTelefoneChange: (String) -> Unit,
  onSelecionarTutorExistente: (Tutor) -> Unit,
  onDesvincularTutorExistente: () -> Unit,
  onAnimalNomeChange: (Int, String) -> Unit,
  onAnimalPorteChange: (Int, PorteAnimal) -> Unit,
  onAnimalServicoToggle: (Int, TipoServico) -> Unit,
  onTentativaCombinacaoInvalida: (Int, TipoServico) -> Unit,
  onAlternarExpansaoAnimal: (Int) -> Unit,
  onAdicionarAnimal: () -> Unit,
  onRemoverAnimal: (Int) -> Unit,
  onRegistrarClick: () -> Unit,
  onFecharConfirmacao: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val agoraPreviewMillis = remember(uiState.animais) { System.currentTimeMillis() }

  LazyColumn(
    modifier = modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // 1. Dados do Tutor (compacto)
    item {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val usarDuasColunas = maxWidth >= 460.dp
            if (usarDuasColunas) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedTextField(
                  value = uiState.tutorNome,
                  onValueChange = onTutorNomeChange,
                  label = { Text("Tutor") },
                  placeholder = { Text("Nome do tutor") },
                  leadingIcon = {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                  },
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                  modifier =
                    Modifier.weight(1.2f).testTag("recebimento_tutor_nome_input"),
                )
                OutlinedTextField(
                  value = uiState.tutorTelefone,
                  onValueChange = onTutorTelefoneChange,
                  label = { Text("Telefone") },
                  placeholder = { Text("(11) 99999-9999") },
                  leadingIcon = {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                  modifier =
                    Modifier.weight(1f).testTag("recebimento_tutor_telefone_input"),
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = uiState.tutorNome,
                  onValueChange = onTutorNomeChange,
                  label = { Text("Tutor") },
                  placeholder = { Text("Nome do tutor") },
                  leadingIcon = {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                  },
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                  modifier =
                    Modifier.fillMaxWidth().testTag("recebimento_tutor_nome_input"),
                )
                OutlinedTextField(
                  value = uiState.tutorTelefone,
                  onValueChange = onTutorTelefoneChange,
                  label = { Text("Telefone") },
                  placeholder = { Text("(11) 99999-9999") },
                  leadingIcon = {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                  modifier =
                    Modifier.fillMaxWidth().testTag("recebimento_tutor_telefone_input"),
                )
              }
            }
          }

          AnimatedVisibility(visible = uiState.tutorReconhecidoInfo != null) {
            uiState.tutorReconhecidoInfo?.let { info ->
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = info,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                  )
                  IconButton(
                    onClick = onDesvincularTutorExistente,
                    modifier = Modifier.size(28.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Close,
                      contentDescription = "Limpar vínculo com tutor",
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
          }

          if (tutoresCadastrados.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Cadastrados:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically).padding(end = 2.dp),
              )
              tutoresCadastrados.take(5).forEach { tutor ->
                AssistChip(
                  onClick = { onSelecionarTutorExistente(tutor) },
                  label = { Text(tutor.nome, style = MaterialTheme.typography.labelSmall) },
                )
              }
            }
          }
        }
      }
    }

    // 2. Seção Animais em formato de tabela compacta expansível
    item {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Título e nota demonstrativa discreta
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Animais (${uiState.animais.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = "Valores/durações demonstrativos",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Cabeçalho tabular: Nome | Porte | Serviço | Preço
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Nome",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1.1f),
            )
            Text(
              text = "Porte",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(0.75f),
            )
            Text(
              text = "Serviço",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1.25f),
            )
            Text(
              text = "Preço",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(0.85f),
            )
            Spacer(modifier = Modifier.width(56.dp))
          }

          if (uiState.animais.isEmpty()) {
            Text(
              text = "Nenhum animal adicionado. Toque em \"+ Adicionar animal\" abaixo.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          } else {
            uiState.animais.forEachIndexed { index, animalItem ->
              if (index > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              }
              AnimalTabelaLinhaExpansivel(
                indice = index + 1,
                item = animalItem,
                agoraPreviewMillis = agoraPreviewMillis,
                onToggleExpandir = { onAlternarExpansaoAnimal(animalItem.localId) },
                onNomeChange = { onAnimalNomeChange(animalItem.localId, it) },
                onPorteChange = { onAnimalPorteChange(animalItem.localId, it) },
                onServicoToggle = { onAnimalServicoToggle(animalItem.localId, it) },
                onTentativaCombinacaoInvalida = {
                  onTentativaCombinacaoInvalida(animalItem.localId, it)
                },
                onRemoverClick = { onRemoverAnimal(animalItem.localId) },
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          // Botão + Adicionar animal integrado ao rodapé da tabela
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
          ) {
            OutlinedButton(
              onClick = onAdicionarAnimal,
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier =
                Modifier.defaultMinSize(minHeight = 44.dp)
                  .testTag("recebimento_adicionar_animal_button"),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("+ Adicionar animal", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // 3. Total e botão Registrar (compacto e direto)
    item {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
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
            Text(
              text = "Original: ${Formatadores.formatarMoeda(uiState.valorOriginalTotal)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Desconto (10%/animal): - ${Formatadores.formatarMoeda(uiState.descontoTotal)}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = StatusSuccessText,
            )
          }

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
              Column {
                Text(
                  text = "Total:",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "Atendente: ${atendente.nome}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                )
              }
              Text(
                text = Formatadores.formatarMoeda(uiState.valorTotalComDesconto),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("recebimento_valor_total_text"),
              )
            }
          }

          AnimatedVisibility(visible = uiState.erroValidacao != null) {
            uiState.erroValidacao?.let { msg ->
              FeedbackBanner(
                mensagem = msg,
                tipo = TipoBanner.ERRO,
                modifier = Modifier.testTag("recebimento_erro_banner"),
              )
            }
          }

          Button(
            onClick = onRegistrarClick,
            enabled = !uiState.salvando,
            modifier =
              Modifier.fillMaxWidth().height(48.dp).testTag("recebimento_registrar_button"),
          ) {
            if (uiState.salvando) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            } else {
              Text("Registrar", style = MaterialTheme.typography.titleMedium)
            }
          }
        }
      }
    }
  }

  uiState.atendimentoConfirmado?.let { confirmado ->
    ConfirmacaoRegistroDialog(
      atendimento = confirmado,
      onDismiss = onFecharConfirmacao,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimalTabelaLinhaExpansivel(
  indice: Int,
  item: AnimalFormularioItem,
  agoraPreviewMillis: Long,
  onToggleExpandir: () -> Unit,
  onNomeChange: (String) -> Unit,
  onPorteChange: (PorteAnimal) -> Unit,
  onServicoToggle: (TipoServico) -> Unit,
  onTentativaCombinacaoInvalida: (TipoServico) -> Unit,
  onRemoverClick: () -> Unit,
) {
  val pacoteSelecionado = item.servicos.any { it.isPacoteCompleto }
  val individualSelecionado = item.servicos.any { !it.isPacoteCompleto }

  val nomeResumo = item.nome.ifBlank { "Animal #$indice" }
  val porteResumo =
    when (item.porte) {
      PorteAnimal.PEQUENO -> "Pequeno"
      PorteAnimal.MEDIO -> "Médio"
      PorteAnimal.GRANDE -> "Grande"
      null -> "—"
    }
  val servicoResumo =
    if (item.servicos.isEmpty()) "—"
    else item.servicos.joinToString(", ") { it.label }

  Column(modifier = Modifier.fillMaxWidth()) {
    // Linha resumo compacta (clicável para expandir ou recolher)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clickable(onClick = onToggleExpandir)
          .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
          .testTag("recebimento_animal_linha_${item.localId}"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = nomeResumo,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (item.nome.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
        color =
          if (item.nome.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1.1f).padding(end = 4.dp),
      )
      Text(
        text = porteResumo,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(0.75f).padding(end = 4.dp),
      )
      Text(
        text = servicoResumo,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1.25f).padding(end = 4.dp),
      )
      Text(
        text = Formatadores.formatarMoeda(item.precoIndividual),
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        modifier = Modifier.weight(0.85f),
      )
      IconButton(
        onClick = onToggleExpandir,
        modifier = Modifier.size(32.dp),
      ) {
        Icon(
          imageVector =
            if (item.expandido) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription =
            if (item.expandido) "Recolher animal #$indice" else "Expandir animal #$indice",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(
        onClick = onRemoverClick,
        modifier =
          Modifier.size(32.dp).testTag("recebimento_remover_animal_${item.localId}"),
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = "Remover animal #$indice",
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    // Painel compacto de edição expandido sob a linha
    AnimatedVisibility(visible = item.expandido) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = item.nome,
          onValueChange = onNomeChange,
          label = { Text("Nome do animal #$indice") },
          placeholder = { Text("Ex.: Thor, Mel") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier =
            Modifier.fillMaxWidth().testTag("recebimento_animal_nome_input_${item.localId}"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Porte:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          PorteAnimal.entries.forEach { porte ->
            val selecionado = item.porte == porte
            FilterChip(
              selected = selecionado,
              onClick = { onPorteChange(porte) },
              label = { Text(porte.label, style = MaterialTheme.typography.labelSmall) },
              leadingIcon =
                if (selecionado) {
                  {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                } else null,
              modifier =
                Modifier.testTag("recebimento_porte_${item.localId}_${porte.name.lowercase()}"),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Serviços:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            TipoServico.entries.forEach { servico ->
              val selecionado = item.servicos.contains(servico)
              val bloqueadoPorExclusividade =
                (servico.isPacoteCompleto && individualSelecionado) ||
                  (!servico.isPacoteCompleto && pacoteSelecionado)
              val precoTag =
                item.porte?.let { porte ->
                  " (${Formatadores.formatarMoedaCentavos(ConfiguracaoServicos.obterPrecoServicoCentavos(porte, servico))})"
                } ?: ""

              Box(
                modifier =
                  if (bloqueadoPorExclusividade) {
                    Modifier.clickable(
                      interactionSource = remember { MutableInteractionSource() },
                      indication = null,
                    ) {
                      onTentativaCombinacaoInvalida(servico)
                    }
                  } else {
                    Modifier
                  }
              ) {
                FilterChip(
                  selected = selecionado,
                  enabled = !bloqueadoPorExclusividade,
                  onClick = { onServicoToggle(servico) },
                  label = {
                    Text("${servico.label}$precoTag", style = MaterialTheme.typography.labelSmall)
                  },
                  leadingIcon =
                    if (selecionado) {
                      {
                        Icon(
                          imageVector = Icons.Filled.Check,
                          contentDescription = null,
                          modifier = Modifier.size(14.dp),
                        )
                      }
                    } else null,
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier =
                    Modifier.testTag(
                      "recebimento_servico_${item.localId}_${servico.name.lowercase()}"
                    ),
                )
              }
            }
          }
        }

        AnimatedVisibility(visible = item.avisoRegraServico != null) {
          item.avisoRegraServico?.let { aviso ->
            FeedbackBanner(
              mensagem = aviso,
              tipo = TipoBanner.AVISO,
              modifier = Modifier.testTag("recebimento_aviso_exclusividade_${item.localId}"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(4.dp))
            val previsaoTexto =
              if (item.duracaoMinutos > 0) {
                val previsaoMillis = agoraPreviewMillis + item.duracaoMinutos * 60_000L
                "Retirada prev.: ${Formatadores.formatarHora(previsaoMillis)} (${item.duracaoMinutos}m)"
              } else {
                "Previsão: selecione serviço"
              }
            Text(
              text = previsaoTexto,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = "Preço: ${Formatadores.formatarMoeda(item.precoIndividual)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ConfirmacaoRegistroDialog(
  atendimento: Atendimento,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Filled.CheckCircle,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = "Atendimento #${atendimento.numeroIdentificacao} registrado",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Tutor: ${atendimento.tutor.nome} • ${atendimento.tutor.telefone}",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
        Text(
          text = "Registro: ${Formatadores.formatarDataHora(atendimento.dataHoraRegistro)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider()
        atendimento.animais.forEach { animal ->
          Text(
            text =
              "• ${animal.nome} (${animal.porte}) — ${animal.servicos.joinToString(", ") { it.nome }} • ${Formatadores.formatarMoeda(animal.preco)} (prev. ${Formatadores.formatarHora(animal.previsaoRetirada)})",
            style = MaterialTheme.typography.bodySmall,
          )
        }
        HorizontalDivider()
        Text(
          text = "Total (c/ 10% desc.): ${Formatadores.formatarMoeda(atendimento.valorTotal)}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Pagamento registrado como Pendente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.testTag("recebimento_confirmacao_ok_button"),
      ) {
        Text("Concluir")
      }
    },
  )
}
