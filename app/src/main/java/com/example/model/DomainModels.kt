package com.example.model

import java.math.BigDecimal
import java.math.RoundingMode

data class Atendente(
  val id: Long = 0,
  val nome: String,
  val email: String,
  val senha: String = "",
)

data class Tutor(
  val id: Long = 0,
  val nome: String,
  val telefone: String,
)

data class Servico(
  val id: Long = 0,
  val nome: String,
)

data class Retirada(
  val id: Long = 0,
  val dataHoraRetirada: Long,
)

data class Pagamento(
  val id: Long = 0,
  val resultado: Boolean,
  val codigoPixFicticio: String? = null,
  val dataHoraPagamento: Long? = null,
)

data class Animal(
  val id: Long = 0,
  val nome: String,
  val porte: String,
  val preco: BigDecimal,
  val servicos: List<Servico>,
  val horarioEntrada: Long,
  val previsaoRetirada: Long,
  val retirada: Retirada? = null,
) {
  val estaPresente: Boolean
    get() = retirada == null
}

data class Atendimento(
  val id: Long = 0,
  val numeroIdentificacao: Int,
  val atendente: Atendente,
  val tutor: Tutor,
  val animais: List<Animal>,
  val dataHoraRegistro: Long,
  val pagamento: Pagamento? = null,
  var valorTotal: BigDecimal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
) {
  fun calcularValorTotal(): BigDecimal {
    val taxaDesconto = BigDecimal("0.1")
    valorTotal =
      animais
        .fold(BigDecimal.ZERO) { acumulador, animal ->
          val descontoAnimal = animal.preco.multiply(taxaDesconto)
          val precoComDesconto =
            animal.preco.subtract(descontoAnimal).setScale(2, RoundingMode.HALF_UP)
          acumulador.add(precoComDesconto)
        }
        .setScale(2, RoundingMode.HALF_UP)
    return valorTotal
  }

  fun calcularValorOriginal(): BigDecimal {
    return animais
      .fold(BigDecimal.ZERO) { acumulador, animal -> acumulador.add(animal.preco) }
      .setScale(2, RoundingMode.HALF_UP)
  }

  fun calcularDescontoTotal(): BigDecimal {
    return calcularValorOriginal().subtract(calcularValorTotal()).setScale(2, RoundingMode.HALF_UP)
  }

  val pagamentoPago: Boolean
    get() = pagamento?.resultado == true
}
