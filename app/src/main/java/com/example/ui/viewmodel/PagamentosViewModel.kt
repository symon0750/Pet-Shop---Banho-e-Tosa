package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PetShopRepository
import com.example.data.repository.ResultadoPagamento
import com.example.data.repository.ResultadoPix
import com.example.model.Atendimento
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PagamentosUiState(
  val atendimentosPendentes: List<Atendimento> = emptyList(),
  val atendimentoSelecionado: Atendimento? = null,
  val codigoPixGerado: String? = null,
  val contagemRegressivaSegundos: Int? = null,
  val mensagemSucesso: String? = null,
  val mensagemAviso: String? = null,
)

class PagamentosViewModel(private val repository: PetShopRepository) : ViewModel() {

  private val atendimentoSelecionadoId = MutableStateFlow<Long?>(null)
  private val codigoPixAtual = MutableStateFlow<String?>(null)
  private val contagemRegressiva = MutableStateFlow<Int?>(null)
  private val mensagemSucesso = MutableStateFlow<String?>(null)
  private val mensagemAviso = MutableStateFlow<String?>(null)

  private var jobContagem: Job? = null

  val uiState: StateFlow<PagamentosUiState> =
    combine(
        repository.todosAtendimentos,
        atendimentoSelecionadoId,
        codigoPixAtual,
        contagemRegressiva,
        mensagemSucesso,
      ) { atendimentos, selecionadoId, pix, contagem, sucesso ->
        val pendentes = atendimentos.filter { !it.pagamentoPago }
        val selecionado =
          selecionadoId?.let { id -> atendimentos.firstOrNull { it.id == id } }
        PagamentosUiState(
          atendimentosPendentes = pendentes,
          atendimentoSelecionado = selecionado,
          codigoPixGerado = pix,
          contagemRegressivaSegundos = contagem,
          mensagemSucesso = sucesso,
          mensagemAviso = mensagemAviso.value,
        )
      }
      .combine(mensagemAviso) { state, aviso -> state.copy(mensagemAviso = aviso) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PagamentosUiState(),
      )

  fun selecionarAtendimento(atendimento: Atendimento) {
    if (contagemRegressiva.value != null) return
    mensagemSucesso.value = null
    mensagemAviso.value = null

    if (atendimento.pagamentoPago) {
      mensagemAviso.value = "Não existe pagamento pendente para este atendimento."
      return
    }
    atendimentoSelecionadoId.value = atendimento.id
    codigoPixAtual.value = atendimento.pagamento?.codigoPixFicticio
  }

  fun gerarCodigoPix() {
    val atual = uiState.value.atendimentoSelecionado ?: return
    if (contagemRegressiva.value != null) return

    mensagemSucesso.value = null
    mensagemAviso.value = null

    if (atual.pagamentoPago) {
      codigoPixAtual.value = null
      mensagemAviso.value = "Não existe pagamento pendente para este atendimento."
      return
    }

    viewModelScope.launch {
      when (val resultado = repository.gerarCodigoPixFicticio(atual.id)) {
        is ResultadoPix.CodigoGerado -> {
          codigoPixAtual.value = resultado.codigoPix
        }
        is ResultadoPix.SemPendencia -> {
          codigoPixAtual.value = null
          mensagemAviso.value = "Não existe pagamento pendente para este atendimento."
        }
        is ResultadoPix.Erro -> {
          mensagemAviso.value = resultado.mensagem
        }
      }
    }
  }

  fun copiarCodigoEIniciarSimulacao(onCopiarParaAreaTransferencia: (String) -> Unit) {
    val atual = uiState.value.atendimentoSelecionado ?: return
    val codigo = codigoPixAtual.value ?: return
    if (contagemRegressiva.value != null) return

    if (atual.pagamentoPago) {
      codigoPixAtual.value = null
      mensagemAviso.value = "Não existe pagamento pendente para este atendimento."
      return
    }

    onCopiarParaAreaTransferencia(codigo)
    mensagemSucesso.value = null
    mensagemAviso.value = null

    jobContagem?.cancel()
    jobContagem =
      viewModelScope.launch {
        for (segundo in 5 downTo 1) {
          contagemRegressiva.value = segundo
          delay(1_000L)
        }
        contagemRegressiva.value = null
        when (val resultado = repository.confirmarPagamentoSimulado(atual.id)) {
          is ResultadoPagamento.Sucesso -> {
            codigoPixAtual.value = null
            atendimentoSelecionadoId.value = null
            mensagemSucesso.value = "Pagamento realizado com sucesso, volte sempre!"
          }
          is ResultadoPagamento.JaPago -> {
            codigoPixAtual.value = null
            atendimentoSelecionadoId.value = null
            mensagemAviso.value = "Não existe pagamento pendente para este atendimento."
          }
          is ResultadoPagamento.Erro -> {
            mensagemAviso.value = resultado.mensagem
          }
        }
      }
  }

  override fun onCleared() {
    super.onCleared()
    jobContagem?.cancel()
  }
}
