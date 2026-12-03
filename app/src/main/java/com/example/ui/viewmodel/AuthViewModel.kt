package com.example.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PetShopRepository
import com.example.data.repository.ResultadoAuth
import com.example.model.Atendente
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
  val email: String = "",
  val senha: String = "",
  val erro: String? = null,
  val carregando: Boolean = false,
)

data class CadastroUiState(
  val nome: String = "",
  val email: String = "",
  val senha: String = "",
  val confirmarSenha: String = "",
  val erro: String? = null,
  val carregando: Boolean = false,
)

class AuthViewModel(private val repository: PetShopRepository) : ViewModel() {

  private val _atendenteAutenticado = MutableStateFlow<Atendente?>(null)
  val atendenteAutenticado: StateFlow<Atendente?> = _atendenteAutenticado.asStateFlow()

  private val _loginUiState = MutableStateFlow(LoginUiState())
  val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

  private val _cadastroUiState = MutableStateFlow(CadastroUiState())
  val cadastroUiState: StateFlow<CadastroUiState> = _cadastroUiState.asStateFlow()

  fun onLoginEmailChange(valor: String) {
    _loginUiState.update { it.copy(email = valor, erro = null) }
  }

  fun onLoginSenhaChange(valor: String) {
    _loginUiState.update { it.copy(senha = valor, erro = null) }
  }

  fun entrar(onSucesso: () -> Unit) {
    val estado = _loginUiState.value
    if (estado.email.isBlank() || estado.senha.isBlank()) {
      _loginUiState.update {
        it.copy(erro = "Informe o e-mail e a senha para entrar.")
      }
      return
    }
    viewModelScope.launch {
      _loginUiState.update { it.copy(carregando = true, erro = null) }
      when (val resultado = repository.autenticar(estado.email, estado.senha)) {
        is ResultadoAuth.Sucesso -> {
          _atendenteAutenticado.value = resultado.atendente
          _loginUiState.value = LoginUiState()
          onSucesso()
        }
        is ResultadoAuth.Erro -> {
          _loginUiState.update { it.copy(carregando = false, erro = resultado.mensagem) }
        }
      }
    }
  }

  fun onCadastroNomeChange(valor: String) {
    _cadastroUiState.update { it.copy(nome = valor, erro = null) }
  }

  fun onCadastroEmailChange(valor: String) {
    _cadastroUiState.update { it.copy(email = valor, erro = null) }
  }

  fun onCadastroSenhaChange(valor: String) {
    _cadastroUiState.update { it.copy(senha = valor, erro = null) }
  }

  fun onCadastroConfirmarSenhaChange(valor: String) {
    _cadastroUiState.update { it.copy(confirmarSenha = valor, erro = null) }
  }

  fun limparErrosCadastro() {
    _cadastroUiState.update { it.copy(erro = null) }
  }

  fun criarConta(onSucesso: () -> Unit) {
    val estado = _cadastroUiState.value
    val nome = estado.nome.trim()
    val email = estado.email.trim()
    val senha = estado.senha
    val confirmar = estado.confirmarSenha

    val erroValidacao =
      when {
        nome.isBlank() -> "Informe o nome do atendente."
        email.isBlank() -> "Informe o e-mail."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Informe um e-mail válido."
        senha.isBlank() -> "Informe uma senha."
        senha.length < 4 -> "A senha deve ter pelo menos 4 caracteres."
        confirmar.isBlank() -> "Confirme a senha."
        senha != confirmar -> "A senha e a confirmação de senha não correspondem."
        else -> null
      }

    if (erroValidacao != null) {
      _cadastroUiState.update { it.copy(erro = erroValidacao) }
      return
    }

    viewModelScope.launch {
      _cadastroUiState.update { it.copy(carregando = true, erro = null) }
      when (val resultado = repository.cadastrarAtendente(nome, email, senha)) {
        is ResultadoAuth.Sucesso -> {
          _atendenteAutenticado.value = resultado.atendente
          _cadastroUiState.value = CadastroUiState()
          _loginUiState.value = LoginUiState()
          onSucesso()
        }
        is ResultadoAuth.Erro -> {
          _cadastroUiState.update { it.copy(carregando = false, erro = resultado.mensagem) }
        }
      }
    }
  }

  fun sairDaConta() {
    _atendenteAutenticado.value = null
    _loginUiState.value = LoginUiState()
    _cadastroUiState.value = CadastroUiState()
  }
}
