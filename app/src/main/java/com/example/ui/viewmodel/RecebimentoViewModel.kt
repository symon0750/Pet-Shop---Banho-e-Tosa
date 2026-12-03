package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.ConfiguracaoServicos
import com.example.config.Formatadores
import com.example.config.PorteAnimal
import com.example.config.TipoServico
import com.example.data.repository.AnimalEntradaSolicitacao
import com.example.data.repository.PetShopRepository
import com.example.model.Atendente
import com.example.model.Atendimento
import com.example.model.Tutor
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalFormularioItem(
  val localId: Int,
  val nome: String = "",
  val porte: PorteAnimal? = null,
  val servicos: Set<TipoServico> = emptySet(),
  val avisoRegraServico: String? = null,
  val expandido: Boolean = true,
) {
  val precoIndividual: BigDecimal
    get() = ConfiguracaoServicos.calcularPrecoAnimal(porte, servicos)

  val duracaoMinutos: Int
    get() = ConfiguracaoServicos.calcularDuracaoTotalMinutos(servicos)

  val descontoIndividual: BigDecimal
    get() = ConfiguracaoServicos.calcularDescontoAnimal(precoIndividual)

  val precoComDesconto: BigDecimal
    get() = precoIndividual.subtract(descontoIndividual).setScale(2, RoundingMode.HALF_UP)
}

data class RecebimentoUiState(
  val tutorNome: String = "",
  val tutorTelefone: String = "",
  val tutorIdExistente: Long? = null,
  val tutorReconhecidoInfo: String? = null,
  val animais: List<AnimalFormularioItem> = listOf(AnimalFormularioItem(localId = 1)),
  val proximoLocalId: Int = 2,
  val erroValidacao: String? = null,
  val salvando: Boolean = false,
  val atendimentoConfirmado: Atendimento? = null,
) {
  val valorOriginalTotal: BigDecimal
    get() =
      animais
        .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.precoIndividual) }
        .setScale(2, RoundingMode.HALF_UP)

  val valorTotalComDesconto: BigDecimal
    get() =
      animais
        .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.precoComDesconto) }
        .setScale(2, RoundingMode.HALF_UP)

  val descontoTotal: BigDecimal
    get() = valorOriginalTotal.subtract(valorTotalComDesconto).setScale(2, RoundingMode.HALF_UP)
}

class RecebimentoViewModel(private val repository: PetShopRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(RecebimentoUiState())
  val uiState: StateFlow<RecebimentoUiState> = _uiState.asStateFlow()

  val tutoresCadastrados: StateFlow<List<Tutor>> =
    repository.todosTutores.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun onTutorNomeChange(nome: String) {
    _uiState.update { it.copy(tutorNome = nome, erroValidacao = null) }
  }

  fun onTutorTelefoneChange(telefone: String) {
    _uiState.update {
      it.copy(
        tutorTelefone = telefone,
        tutorIdExistente = null,
        tutorReconhecidoInfo = null,
        erroValidacao = null,
      )
    }
    val normalizado = Formatadores.normalizarTelefone(telefone)
    if (normalizado.length >= 8) {
      viewModelScope.launch {
        val encontrado = repository.buscarTutorPorTelefone(telefone)
        if (encontrado != null && Formatadores.normalizarTelefone(_uiState.value.tutorTelefone) == normalizado) {
          _uiState.update {
            it.copy(
              tutorIdExistente = encontrado.id,
              tutorNome = encontrado.nome,
              tutorReconhecidoInfo =
                "Tutor já cadastrado encontrado (${encontrado.nome}). Dados recuperados.",
            )
          }
        }
      }
    }
  }

  fun selecionarTutorExistente(tutor: Tutor) {
    _uiState.update {
      it.copy(
        tutorIdExistente = tutor.id,
        tutorNome = tutor.nome,
        tutorTelefone = tutor.telefone,
        tutorReconhecidoInfo = "Tutor existente selecionado: ${tutor.nome}.",
        erroValidacao = null,
      )
    }
  }

  fun desvincularTutorExistente() {
    _uiState.update {
      it.copy(
        tutorIdExistente = null,
        tutorReconhecidoInfo = null,
      )
    }
  }

  fun onAnimalNomeChange(localId: Int, nome: String) {
    _uiState.update { state ->
      state.copy(
        animais =
          state.animais.map { if (it.localId == localId) it.copy(nome = nome) else it },
        erroValidacao = null,
      )
    }
  }

  fun onAnimalPorteChange(localId: Int, porte: PorteAnimal) {
    _uiState.update { state ->
      state.copy(
        animais =
          state.animais.map { if (it.localId == localId) it.copy(porte = porte) else it },
        erroValidacao = null,
      )
    }
  }

  fun onAnimalServicoToggle(localId: Int, servico: TipoServico) {
    _uiState.update { state ->
      val animaisAtualizados =
        state.animais.map { item ->
          if (item.localId != localId) return@map item

          val selecionados = item.servicos
          if (selecionados.contains(servico)) {
            item.copy(
              servicos = selecionados - servico,
              avisoRegraServico = null,
            )
          } else {
            val tentativa = selecionados + servico
            if (!ConfiguracaoServicos.validarCombinacaoServicos(tentativa)) {
              val aviso =
                if (servico.isPacoteCompleto) {
                  "Combinação inválida: o Pacote completo não pode ser combinado com outros serviços."
                } else {
                  "Combinação inválida: com o Pacote completo selecionado, os demais serviços ficam bloqueados."
                }
              item.copy(avisoRegraServico = aviso)
            } else {
              item.copy(
                servicos = tentativa,
                avisoRegraServico = null,
              )
            }
          }
        }
      state.copy(animais = animaisAtualizados, erroValidacao = null)
    }
  }

  fun informarCombinacaoInvalida(localId: Int, servicoBloqueado: TipoServico) {
    _uiState.update { state ->
      val mensagem =
        if (servicoBloqueado.isPacoteCompleto) {
          "Não é possível selecionar Pacote completo enquanto houver serviços individuais marcados."
        } else {
          "O Pacote completo já inclui todos os cuidados e não pode ser combinado com serviços avulsos."
        }
      state.copy(
        animais =
          state.animais.map {
            if (it.localId == localId) it.copy(avisoRegraServico = mensagem) else it
          }
      )
    }
  }

  fun alternarExpansaoAnimal(localId: Int) {
    _uiState.update { state ->
      state.copy(
        animais =
          state.animais.map {
            if (it.localId == localId) it.copy(expandido = !it.expandido) else it
          }
      )
    }
  }

  fun adicionarAnimal() {
    _uiState.update { state ->
      val novoId = state.proximoLocalId
      val anteriores =
        state.animais.map { item ->
          val preenchido =
            item.nome.isNotBlank() && item.porte != null && item.servicos.isNotEmpty()
          if (preenchido) item.copy(expandido = false) else item
        }
      state.copy(
        animais = anteriores + AnimalFormularioItem(localId = novoId, expandido = true),
        proximoLocalId = novoId + 1,
        erroValidacao = null,
      )
    }
  }

  fun removerAnimal(localId: Int) {
    _uiState.update { state ->
      state.copy(
        animais = state.animais.filterNot { it.localId == localId },
        erroValidacao = null,
      )
    }
  }

  fun registrarAtendimento(atendente: Atendente?) {
    if (atendente == null) {
      _uiState.update {
        it.copy(erroValidacao = "Sessão do atendente inválida. Faça login novamente.")
      }
      return
    }

    val state = _uiState.value
    val nomeTutor = state.tutorNome.trim()
    val telefoneTutor = state.tutorTelefone.trim()
    val telefoneDigitos = Formatadores.normalizarTelefone(telefoneTutor)

    if (nomeTutor.isBlank()) {
      _uiState.update { it.copy(erroValidacao = "Informe o nome do tutor.") }
      return
    }
    if (telefoneDigitos.length < 8) {
      _uiState.update {
        it.copy(erroValidacao = "Informe um telefone válido para o tutor (mínimo 8 dígitos).")
      }
      return
    }
    if (state.animais.isEmpty()) {
      _uiState.update {
        it.copy(erroValidacao = "Adicione pelo menos um animal ao atendimento.")
      }
      return
    }

    state.animais.forEachIndexed { index, animal ->
      val ordem = index + 1
      if (animal.nome.isBlank()) {
        _uiState.update { it.copy(erroValidacao = "Informe o nome do animal #$ordem.") }
        return
      }
      if (animal.porte == null) {
        _uiState.update {
          it.copy(erroValidacao = "Selecione o porte do animal \"${animal.nome}\".")
        }
        return
      }
      if (animal.servicos.isEmpty()) {
        _uiState.update {
          it.copy(erroValidacao = "Selecione ao menos um serviço para \"${animal.nome}\".")
        }
        return
      }
      if (!ConfiguracaoServicos.validarCombinacaoServicos(animal.servicos)) {
        _uiState.update {
          it.copy(
            erroValidacao =
              "Combinação de serviços inválida para \"${animal.nome}\". O Pacote completo é exclusivo."
          )
        }
        return
      }
    }

    val solicitacoes =
      state.animais.map {
        AnimalEntradaSolicitacao(
          nome = it.nome.trim(),
          porte = it.porte!!,
          servicos = it.servicos,
        )
      }

    viewModelScope.launch {
      _uiState.update { it.copy(salvando = true, erroValidacao = null) }
      val salvo =
        repository.registrarAtendimento(
          atendente = atendente,
          tutorIdExistente = state.tutorIdExistente,
          tutorNome = nomeTutor,
          tutorTelefone = telefoneTutor,
          animais = solicitacoes,
        )
      _uiState.value =
        RecebimentoUiState(
          atendimentoConfirmado = salvo,
        )
    }
  }

  fun fecharConfirmacaoRegistro() {
    _uiState.update { it.copy(atendimentoConfirmado = null) }
  }
}
