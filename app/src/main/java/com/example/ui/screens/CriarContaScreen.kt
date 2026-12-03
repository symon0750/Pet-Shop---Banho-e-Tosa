package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.TipoBanner
import com.example.ui.viewmodel.CadastroUiState

@Composable
fun CriarContaScreen(
  uiState: CadastroUiState,
  onNomeChange: (String) -> Unit,
  onEmailChange: (String) -> Unit,
  onSenhaChange: (String) -> Unit,
  onConfirmarSenhaChange: (String) -> Unit,
  onCriarContaClick: () -> Unit,
  onVoltarLoginClick: () -> Unit,
) {
  var senhaVisivel by remember { mutableStateOf(false) }
  var confirmarVisivel by remember { mutableStateOf(false) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.background,
              )
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .imePadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        IconButton(
          onClick = onVoltarLoginClick,
          modifier = Modifier.testTag("cadastro_voltar_icon_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Voltar ao login",
          )
        }
        Column {
          Text(
            text = "Criar conta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Pet Shop – Banho e Tosa",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = uiState.nome,
            onValueChange = onNomeChange,
            label = { Text("Nome") },
            placeholder = { Text("Nome do atendente") },
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Person, contentDescription = null)
            },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
              ),
            modifier = Modifier.fillMaxWidth().testTag("cadastro_nome_input"),
          )

          OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("E-mail") },
            placeholder = { Text("atendente@petshop.com") },
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Email, contentDescription = null)
            },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
              ),
            modifier = Modifier.fillMaxWidth().testTag("cadastro_email_input"),
          )

          OutlinedTextField(
            value = uiState.senha,
            onValueChange = onSenhaChange,
            label = { Text("Senha") },
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Lock, contentDescription = null)
            },
            trailingIcon = {
              IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                Icon(
                  imageVector =
                    if (senhaVisivel) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription =
                    if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                )
              }
            },
            visualTransformation =
              if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
              ),
            modifier = Modifier.fillMaxWidth().testTag("cadastro_senha_input"),
          )

          OutlinedTextField(
            value = uiState.confirmarSenha,
            onValueChange = onConfirmarSenhaChange,
            label = { Text("Confirmar senha") },
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Lock, contentDescription = null)
            },
            trailingIcon = {
              IconButton(onClick = { confirmarVisivel = !confirmarVisivel }) {
                Icon(
                  imageVector =
                    if (confirmarVisivel) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription =
                    if (confirmarVisivel) "Ocultar confirmação" else "Mostrar confirmação",
                )
              }
            },
            visualTransformation =
              if (confirmarVisivel) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
              ),
            keyboardActions = KeyboardActions(onDone = { onCriarContaClick() }),
            modifier = Modifier.fillMaxWidth().testTag("cadastro_confirmar_senha_input"),
          )

          AnimatedVisibility(visible = uiState.erro != null) {
            uiState.erro?.let { msg ->
              FeedbackBanner(
                mensagem = msg,
                tipo = TipoBanner.ERRO,
                modifier = Modifier.testTag("cadastro_error_banner"),
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Button(
            onClick = onCriarContaClick,
            enabled = !uiState.carregando,
            modifier =
              Modifier.fillMaxWidth().height(48.dp).testTag("cadastro_criar_button"),
          ) {
            if (uiState.carregando) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            } else {
              Text("Criar conta", style = MaterialTheme.typography.labelLarge)
            }
          }

          TextButton(
            onClick = onVoltarLoginClick,
            enabled = !uiState.carregando,
            modifier =
              Modifier.fillMaxWidth().height(48.dp).testTag("cadastro_voltar_login_button"),
          ) {
            Text("Já possui conta? Retornar ao login")
          }
        }
      }
    }
  }
}
