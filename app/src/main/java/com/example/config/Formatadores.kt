package com.example.config

import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatadores {

  private val localePtBr = Locale("pt", "BR")
  private val symbolsPtBr =
    DecimalFormatSymbols(localePtBr).apply {
      currencySymbol = "R$"
      monetaryDecimalSeparator = ','
      groupingSeparator = '.'
      decimalSeparator = ','
    }

  fun formatarMoeda(valor: BigDecimal): String {
    val df = DecimalFormat("R$ #,##0.00", symbolsPtBr)
    return df.format(valor.setScale(2, RoundingMode.HALF_UP))
  }

  fun formatarMoedaCentavos(centavos: Long): String {
    val valor = BigDecimal(centavos).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
    return formatarMoeda(valor)
  }

  fun bigDecimalParaCentavos(valor: BigDecimal): Long {
    return valor.setScale(2, RoundingMode.HALF_UP).multiply(BigDecimal(100)).toLong()
  }

  fun centavosParaBigDecimal(centavos: Long): BigDecimal {
    return BigDecimal(centavos).divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
  }

  fun formatarData(epochMillis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", localePtBr)
    return sdf.format(Date(epochMillis))
  }

  fun formatarHora(epochMillis: Long): String {
    val sdf = SimpleDateFormat("HH:mm", localePtBr)
    return sdf.format(Date(epochMillis))
  }

  fun formatarDataHora(epochMillis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", localePtBr)
    return sdf.format(Date(epochMillis))
  }

  fun normalizarTelefone(telefone: String): String {
    return telefone.filter { it.isDigit() }
  }

  fun gerarHashSenha(senha: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hashBytes = digest.digest(senha.toByteArray(Charsets.UTF_8))
    return hashBytes.joinToString("") { "%02x".format(it) }
  }

  fun gerarCodigoPixFicticio(numeroIdentificacao: Int, valorTotal: BigDecimal): String {
    val valorCentavos = bigDecimalParaCentavos(valorTotal)
    val sufixo = (1000..9999).random()
    return "00020126580014BR.GOV.BCB.PIX-FICTICIO-PETSHOP-ATD$numeroIdentificacao-$valorCentavos-$sufixo-DEMO"
  }
}
