package com.example.config

import java.math.BigDecimal
import java.math.RoundingMode

enum class PorteAnimal(val label: String) {
  PEQUENO("Pequeno"),
  MEDIO("Médio"),
  GRANDE("Grande");

  companion object {
    fun fromLabel(label: String): PorteAnimal? = entries.firstOrNull { it.label == label }
  }
}

enum class TipoServico(val label: String, val isPacoteCompleto: Boolean) {
  BANHO("Banho", false),
  TOSA("Tosa", false),
  HIDRATACAO("Hidratação", false),
  PACOTE_COMPLETO("Pacote completo", true);

  companion object {
    fun fromLabel(label: String): TipoServico? = entries.firstOrNull { it.label == label }
  }
}

/**
 * Configuração centralizada de preços e durações para o aplicativo.
 *
 * IMPORTANTE: Os valores e tempos abaixo são MERAMENTE DEMONSTRATIVOS (fictícios),
 * criados para demonstrar o funcionamento do sistema, pois a documentação do projeto
 * não define uma tabela oficial de preços ou durações. Edite os mapas abaixo para
 * ajustar os valores reais do estabelecimento.
 */
object ConfiguracaoServicos {

  const val AVISO_VALORES_DEMONSTRATIVOS =
    "Valores e durações meramente demonstrativos (configuração editável no sistema)."

  val DESCONTO_PERCENTUAL: BigDecimal = BigDecimal("0.10")

  // Tabela demonstrativa de preços em centavos organizada por Porte x Serviço
  val precosDemonstrativosCentavos: Map<PorteAnimal, Map<TipoServico, Long>> =
    mapOf(
      PorteAnimal.PEQUENO to
        mapOf(
          TipoServico.BANHO to 50_00L,
          TipoServico.TOSA to 60_00L,
          TipoServico.HIDRATACAO to 40_00L,
          TipoServico.PACOTE_COMPLETO to 130_00L,
        ),
      PorteAnimal.MEDIO to
        mapOf(
          TipoServico.BANHO to 70_00L,
          TipoServico.TOSA to 80_00L,
          TipoServico.HIDRATACAO to 55_00L,
          TipoServico.PACOTE_COMPLETO to 175_00L,
        ),
      PorteAnimal.GRANDE to
        mapOf(
          TipoServico.BANHO to 95_00L,
          TipoServico.TOSA to 110_00L,
          TipoServico.HIDRATACAO to 75_00L,
          TipoServico.PACOTE_COMPLETO to 240_00L,
        ),
    )

  // Tabela demonstrativa de durações em minutos por serviço
  val duracoesDemonstrativasMinutos: Map<TipoServico, Int> =
    mapOf(
      TipoServico.BANHO to 45,
      TipoServico.TOSA to 60,
      TipoServico.HIDRATACAO to 30,
      TipoServico.PACOTE_COMPLETO to 120,
    )

  fun obterPrecoServicoCentavos(porte: PorteAnimal, servico: TipoServico): Long {
    return precosDemonstrativosCentavos[porte]?.get(servico) ?: 0L
  }

  fun calcularPrecoAnimal(porte: PorteAnimal?, servicos: Set<TipoServico>): BigDecimal {
    if (porte == null || servicos.isEmpty()) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
    val totalCentavos = servicos.sumOf { obterPrecoServicoCentavos(porte, it) }
    return BigDecimal(totalCentavos)
      .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
  }

  fun calcularDescontoAnimal(preco: BigDecimal): BigDecimal {
    return preco.multiply(DESCONTO_PERCENTUAL).setScale(2, RoundingMode.HALF_UP)
  }

  fun calcularDuracaoTotalMinutos(servicos: Set<TipoServico>): Int {
    if (servicos.isEmpty()) return 0
    return servicos.sumOf { duracoesDemonstrativasMinutos[it] ?: 0 }
  }

  fun validarCombinacaoServicos(servicos: Set<TipoServico>): Boolean {
    if (servicos.isEmpty()) return false
    val contemPacote = servicos.any { it.isPacoteCompleto }
    return !(contemPacote && servicos.size > 1)
  }
}
