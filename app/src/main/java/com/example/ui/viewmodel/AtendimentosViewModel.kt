package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PetShopRepository
import com.example.model.Atendimento
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AtendimentosViewModel(repository: PetShopRepository) : ViewModel() {

  val atendimentos: StateFlow<List<Atendimento>> =
    repository.todosAtendimentos.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )
}

class PetShopViewModelFactory(private val repository: PetShopRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository) as T
      modelClass.isAssignableFrom(InicioViewModel::class.java) -> InicioViewModel(repository) as T
      modelClass.isAssignableFrom(RecebimentoViewModel::class.java) ->
        RecebimentoViewModel(repository) as T
      modelClass.isAssignableFrom(AnimaisViewModel::class.java) -> AnimaisViewModel(repository) as T
      modelClass.isAssignableFrom(PagamentosViewModel::class.java) ->
        PagamentosViewModel(repository) as T
      modelClass.isAssignableFrom(AtendimentosViewModel::class.java) ->
        AtendimentosViewModel(repository) as T
      else -> throw IllegalArgumentException("ViewModel desconhecido: ${modelClass.name}")
    }
  }
}
