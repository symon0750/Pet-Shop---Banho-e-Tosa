package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PetShopRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class InicioResumoUiState(
  val animaisPresentes: Int = 0,
  val atendimentosRegistrados: Int = 0,
  val pagamentosPendentes: Int = 0,
)

class InicioViewModel(repository: PetShopRepository) : ViewModel() {

  val resumoUiState: StateFlow<InicioResumoUiState> =
    repository.todosAtendimentos
      .map { atendimentos ->
        val presentes = atendimentos.sumOf { atendimento -> atendimento.animais.count { it.estaPresente } }
        val totalAtendimentos = atendimentos.size
        val pendentes = atendimentos.count { !it.pagamentoPago }
        InicioResumoUiState(
          animaisPresentes = presentes,
          atendimentosRegistrados = totalAtendimentos,
          pagamentosPendentes = pendentes,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioResumoUiState(),
      )
}
