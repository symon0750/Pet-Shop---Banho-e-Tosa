package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.Formatadores
import com.example.data.repository.PetShopRepository
import com.example.data.repository.ResultadoRetirada
import com.example.model.Animal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FiltroAnimais(val label: String) {
  PRESENTES("Presentes"),
  RETIRADOS("Retirados"),
}

data class AnimalComTutorItem(
  val animal: Animal,
  val atendimentoId: Long,
  val numeroIdentificacao: Int,
  val tutorNome: String,
  val tutorTelefone: String,
)

data class AnimaisUiState(
  val filtro: FiltroAnimais = FiltroAnimais.PRESENTES,
  val animaisPresentes: List<AnimalComTutorItem> = emptyList(),
  val animaisRetirados: List<AnimalComTutorItem> = emptyList(),
  val animalAguardandoConfirmacao: AnimalComTutorItem? = null,
  val mensagemFeedback: String? = null,
  val mensagemAviso: String? = null,
)

class AnimaisViewModel(private val repository: PetShopRepository) : ViewModel() {

  private val filtroSelecionado = MutableStateFlow(FiltroAnimais.PRESENTES)
  private val animalParaConfirmar = MutableStateFlow<AnimalComTutorItem?>(null)
  private val feedbackSucesso = MutableStateFlow<String?>(null)
  private val feedbackAviso = MutableStateFlow<String?>(null)

  val uiState: StateFlow<AnimaisUiState> =
    combine(
        repository.todosAtendimentos,
        filtroSelecionado,
        animalParaConfirmar,
        feedbackSucesso,
        feedbackAviso,
      ) { atendimentos, filtro, confirmando, sucesso, aviso ->
        val todosAnimais =
          atendimentos.flatMap { atendimento ->
            atendimento.animais.map { animal ->
              AnimalComTutorItem(
                animal = animal,
                atendimentoId = atendimento.id,
                numeroIdentificacao = atendimento.numeroIdentificacao,
                tutorNome = atendimento.tutor.nome,
                tutorTelefone = atendimento.tutor.telefone,
              )
            }
          }
        AnimaisUiState(
          filtro = filtro,
          animaisPresentes = todosAnimais.filter { it.animal.estaPresente },
          animaisRetirados = todosAnimais.filter { !it.animal.estaPresente },
          animalAguardandoConfirmacao = confirmando,
          mensagemFeedback = sucesso,
          mensagemAviso = aviso,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnimaisUiState(),
      )

  fun selecionarFiltro(filtro: FiltroAnimais) {
    filtroSelecionado.value = filtro
  }

  fun solicitarRetirada(item: AnimalComTutorItem) {
    feedbackSucesso.value = null
    feedbackAviso.value = null
    if (!item.animal.estaPresente) {
      feedbackAviso.value =
        "A retirada de ${item.animal.nome} já foi registrada anteriormente."
      return
    }
    animalParaConfirmar.value = item
  }

  fun cancelarConfirmacaoRetirada() {
    animalParaConfirmar.value = null
  }

  fun confirmarRetirada() {
    val item = animalParaConfirmar.value ?: return
    animalParaConfirmar.value = null
    viewModelScope.launch {
      when (
        val resultado =
          repository.registrarRetiradaAnimal(
            animalId = item.animal.id,
            atendimentoId = item.atendimentoId,
            nomeAnimal = item.animal.nome,
          )
      ) {
        is ResultadoRetirada.Sucesso -> {
          val dataHora = Formatadores.formatarDataHora(resultado.dataHoraRetirada)
          feedbackSucesso.value =
            "Retirada de ${resultado.nomeAnimal} registrada em $dataHora."
        }
        is ResultadoRetirada.JaRetirado -> {
          feedbackAviso.value =
            "A retirada de ${item.animal.nome} já foi registrada anteriormente."
        }
        is ResultadoRetirada.Erro -> {
          feedbackAviso.value = resultado.mensagem
        }
      }
    }
  }

  fun limparMensagens() {
    feedbackSucesso.update { null }
    feedbackAviso.update { null }
  }
}
