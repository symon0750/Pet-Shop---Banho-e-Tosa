package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Atendente
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusPendingText
import com.example.ui.viewmodel.InicioResumoUiState

@Composable
fun InicioScreen(
  atendente: Atendente,
  resumo: InicioResumoUiState,
  onAbrirRecebimento: () -> Unit,
  onAbrirAnimais: () -> Unit,
  onAbrirPagamentos: () -> Unit,
  onAbrirAtendimentos: () -> Unit,
  onSairDaConta: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Saudação compacta
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    colors =
                      listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                      )
                  )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
          ) {
            Text(
              text = "Olá, ${atendente.nome}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "Pet Shop – Banho e Tosa",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Indicadores em faixa única compacta
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ResumoIndicadorCard(
            titulo = "Presentes",
            valor = resumo.animaisPresentes.toString(),
            icon = Icons.Filled.Pets,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_resumo_presentes"),
          )
          ResumoIndicadorCard(
            titulo = "Atendimentos",
            valor = resumo.atendimentosRegistrados.toString(),
            icon = Icons.Filled.ReceiptLong,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_resumo_atendimentos"),
          )
          ResumoIndicadorCard(
            titulo = "Pag. pendentes",
            valor = resumo.pagamentosPendentes.toString(),
            icon = Icons.Filled.Schedule,
            containerColor = StatusPendingContainer,
            contentColor = StatusPendingText,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_resumo_pendentes"),
          )
        }

        Text(
          text = "Funcionalidades",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )

        // Grade 2x2 compacta para melhor aproveitamento de espaço
        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FuncionalidadeGradeCard(
            titulo = "Recebimento",
            descricao = "Registrar entrada, serviços e valores",
            icon = Icons.Filled.AddCircleOutline,
            destaquePrimario = true,
            onClick = onAbrirRecebimento,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_card_recebimento"),
          )
          FuncionalidadeGradeCard(
            titulo = "Animais",
            descricao = "Presentes, retirados e baixas",
            icon = Icons.Filled.Pets,
            destaquePrimario = false,
            onClick = onAbrirAnimais,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_card_animais"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FuncionalidadeGradeCard(
            titulo = "Pagamentos",
            descricao = "Pendências e PIX simulado",
            icon = Icons.Filled.Payments,
            destaquePrimario = false,
            onClick = onAbrirPagamentos,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_card_pagamentos"),
          )
          FuncionalidadeGradeCard(
            titulo = "Atendimentos registrados",
            descricao = "Histórico completo do sistema",
            icon = Icons.AutoMirrored.Filled.Assignment,
            destaquePrimario = false,
            onClick = onAbrirAtendimentos,
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("inicio_card_atendimentos"),
          )
        }

        OutlinedButton(
          onClick = onSairDaConta,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("inicio_sair_button"),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sair da conta", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun ResumoIndicadorCard(
  titulo: String,
  valor: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = valor,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = contentColor,
        )
      }
      Text(
        text = titulo,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.9f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FuncionalidadeGradeCard(
  titulo: String,
  descricao: String,
  icon: ImageVector,
  destaquePrimario: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (destaquePrimario) 1.5.dp else 1.dp,
        color =
          if (destaquePrimario) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color =
          if (destaquePrimario) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(40.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            if (destaquePrimario) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(9.dp),
        )
      }
      Text(
        text = titulo,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = descricao,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
