package com.example

import com.example.config.ConfiguracaoServicos
import com.example.config.Formatadores
import com.example.config.PorteAnimal
import com.example.config.TipoServico
import com.example.model.Animal
import com.example.model.Atendente
import com.example.model.Atendimento
import com.example.model.Servico
import com.example.model.Tutor
import java.math.BigDecimal
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetShopBusinessLogicTest {

  @Test
  fun calcularValorTotal_aplicaDescontoDezPorCentoPorAnimal() {
    val atendimento =
      Atendimento(
        numeroIdentificacao = 1,
        atendente = Atendente(id = 1, nome = "Ana", email = "ana@petshop.com"),
        tutor = Tutor(id = 1, nome = "Carlos", telefone = "11999990000"),
        animais =
          listOf(
            Animal(
              nome = "Thor",
              porte = PorteAnimal.PEQUENO.label,
              preco = BigDecimal("50.00"),
              servicos = listOf(Servico(nome = TipoServico.BANHO.label)),
              horarioEntrada = 0L,
              previsaoRetirada = 0L,
            ),
            Animal(
              nome = "Mel",
              porte = PorteAnimal.MEDIO.label,
              preco = BigDecimal("175.00"),
              servicos = listOf(Servico(nome = TipoServico.PACOTE_COMPLETO.label)),
              horarioEntrada = 0L,
              previsaoRetirada = 0L,
            ),
          ),
        dataHoraRegistro = 0L,
      )

    val total = atendimento.calcularValorTotal()
    // 50.00 - 5.00 = 45.00; 175.00 - 17.50 = 157.50 => 202.50
    assertEquals(BigDecimal("202.50"), total)
    assertEquals(BigDecimal("225.00"), atendimento.calcularValorOriginal())
    assertEquals(BigDecimal("22.50"), atendimento.calcularDescontoTotal())
  }

  @Test
  fun validarCombinacaoServicos_bloqueiaPacoteCompletoComOutrosServicos() {
    assertFalse(
      ConfiguracaoServicos.validarCombinacaoServicos(
        setOf(TipoServico.PACOTE_COMPLETO, TipoServico.BANHO)
      )
    )
    assertTrue(
      ConfiguracaoServicos.validarCombinacaoServicos(setOf(TipoServico.PACOTE_COMPLETO))
    )
    assertTrue(
      ConfiguracaoServicos.validarCombinacaoServicos(
        setOf(TipoServico.BANHO, TipoServico.TOSA, TipoServico.HIDRATACAO)
      )
    )
    assertFalse(ConfiguracaoServicos.validarCombinacaoServicos(emptySet()))
  }

  @Test
  fun formatadores_moedaEDataSeguemPadraoBrasileiro() {
    assertEquals("R$ 0,00", Formatadores.formatarMoeda(BigDecimal.ZERO))
    assertEquals("R$ 202,50", Formatadores.formatarMoeda(BigDecimal("202.50")))

    val cal =
      Calendar.getInstance(TimeZone.getDefault()).apply {
        set(2026, Calendar.DECEMBER, 2, 14, 30, 0)
        set(Calendar.MILLISECOND, 0)
      }
    assertEquals("02/12/2026", Formatadores.formatarData(cal.timeInMillis))
  }
}
