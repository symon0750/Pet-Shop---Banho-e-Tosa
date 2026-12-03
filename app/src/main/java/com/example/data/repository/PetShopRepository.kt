package com.example.data.repository

import com.example.config.ConfiguracaoServicos
import com.example.config.Formatadores
import com.example.config.PorteAnimal
import com.example.config.TipoServico
import com.example.data.local.AnimalParaPersistencia
import com.example.data.local.AtendenteEntity
import com.example.data.local.AtendimentoWithDetails
import com.example.data.local.PetShopDao
import com.example.data.local.RetiradaEntity
import com.example.model.Animal
import com.example.model.Atendente
import com.example.model.Atendimento
import com.example.model.Pagamento
import com.example.model.Retirada
import com.example.model.Servico
import com.example.model.Tutor
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface ResultadoAuth {
  data class Sucesso(val atendente: Atendente) : ResultadoAuth

  data class Erro(val mensagem: String) : ResultadoAuth
}

sealed interface ResultadoRetirada {
  data class Sucesso(val nomeAnimal: String, val dataHoraRetirada: Long) : ResultadoRetirada

  data object JaRetirado : ResultadoRetirada

  data class Erro(val mensagem: String) : ResultadoRetirada
}

sealed interface ResultadoPix {
  data class CodigoGerado(val codigoPix: String) : ResultadoPix

  data object SemPendencia : ResultadoPix

  data class Erro(val mensagem: String) : ResultadoPix
}

sealed interface ResultadoPagamento {
  data object Sucesso : ResultadoPagamento

  data object JaPago : ResultadoPagamento

  data class Erro(val mensagem: String) : ResultadoPagamento
}

data class AnimalEntradaSolicitacao(
  val nome: String,
  val porte: PorteAnimal,
  val servicos: Set<TipoServico>,
)

class PetShopRepository(private val dao: PetShopDao) {

  val todosAtendimentos: Flow<List<Atendimento>> =
    dao.observeAllAtendimentos().map { lista -> lista.map { it.toDomain() } }

  val todosTutores: Flow<List<Tutor>> =
    dao.observeAllTutores().map { lista ->
      lista.map { Tutor(id = it.id, nome = it.nome, telefone = it.telefone) }
    }

  suspend fun autenticar(email: String, senha: String): ResultadoAuth {
    val emailLimpo = email.trim()
    val entity = dao.getAtendenteByEmail(emailLimpo) ?: return ResultadoAuth.Erro(
      "Não foi possível realizar o login. Verifique e-mail e senha."
    )
    val hashInformado = Formatadores.gerarHashSenha(senha)
    if (entity.senhaHash != hashInformado) {
      return ResultadoAuth.Erro("Não foi possível realizar o login. Verifique e-mail e senha.")
    }
    return ResultadoAuth.Sucesso(
      Atendente(id = entity.id, nome = entity.nome, email = entity.email)
    )
  }

  suspend fun cadastrarAtendente(nome: String, email: String, senha: String): ResultadoAuth {
    val nomeLimpo = nome.trim()
    val emailLimpo = email.trim()
    if (dao.getAtendenteByEmail(emailLimpo) != null) {
      return ResultadoAuth.Erro("Já existe uma conta cadastrada com este e-mail.")
    }
    val hash = Formatadores.gerarHashSenha(senha)
    val id =
      dao.insertAtendente(
        AtendenteEntity(nome = nomeLimpo, email = emailLimpo, senhaHash = hash)
      )
    return ResultadoAuth.Sucesso(
      Atendente(id = id, nome = nomeLimpo, email = emailLimpo)
    )
  }

  suspend fun buscarTutorPorTelefone(telefone: String): Tutor? {
    val normalizado = Formatadores.normalizarTelefone(telefone)
    if (normalizado.isBlank()) return null
    return dao.findTutorByTelefoneNormalizado(normalizado)?.let {
      Tutor(id = it.id, nome = it.nome, telefone = it.telefone)
    }
  }

  suspend fun registrarAtendimento(
    atendente: Atendente,
    tutorIdExistente: Long?,
    tutorNome: String,
    tutorTelefone: String,
    animais: List<AnimalEntradaSolicitacao>,
    agoraMillis: Long = System.currentTimeMillis(),
  ): Atendimento {
    val animaisParaPersistencia =
      animais.map { item ->
        val preco = ConfiguracaoServicos.calcularPrecoAnimal(item.porte, item.servicos)
        val duracaoMinutos = ConfiguracaoServicos.calcularDuracaoTotalMinutos(item.servicos)
        val previsaoMillis = agoraMillis + duracaoMinutos * 60_000L
        AnimalParaPersistencia(
          nome = item.nome.trim(),
          porte = item.porte.label,
          precoCentavos = Formatadores.bigDecimalParaCentavos(preco),
          previsaoRetirada = previsaoMillis,
          servicos = item.servicos.map { it.label },
        )
      }

    // Utiliza o método de domínio calcularValorTotal() para aplicar os 10% sobre cada animal
    val modeloTemporario =
      Atendimento(
        numeroIdentificacao = 0,
        atendente = atendente,
        tutor = Tutor(nome = tutorNome.trim(), telefone = tutorTelefone.trim()),
        animais =
          animaisParaPersistencia.map { animalPersist ->
            Animal(
              nome = animalPersist.nome,
              porte = animalPersist.porte,
              preco = Formatadores.centavosParaBigDecimal(animalPersist.precoCentavos),
              servicos = animalPersist.servicos.map { Servico(nome = it) },
              horarioEntrada = agoraMillis,
              previsaoRetirada = animalPersist.previsaoRetirada,
            )
          },
        dataHoraRegistro = agoraMillis,
      )
    val totalComDesconto: BigDecimal = modeloTemporario.calcularValorTotal()

    val atendimentoId =
      dao.salvarAtendimentoCompleto(
        tutorIdExistente = tutorIdExistente,
        tutorNome = tutorNome.trim(),
        tutorTelefone = tutorTelefone.trim(),
        tutorTelefoneNormalizado = Formatadores.normalizarTelefone(tutorTelefone),
        atendenteId = atendente.id,
        dataHoraRegistro = agoraMillis,
        valorTotalCentavos = Formatadores.bigDecimalParaCentavos(totalComDesconto),
        animaisParaSalvar = animaisParaPersistencia,
      )

    return dao.getAtendimentoById(atendimentoId)?.toDomain()
      ?: modeloTemporario.copy(id = atendimentoId)
  }

  suspend fun registrarRetiradaAnimal(
    animalId: Long,
    atendimentoId: Long,
    nomeAnimal: String,
    agoraMillis: Long = System.currentTimeMillis(),
  ): ResultadoRetirada {
    val retiradaExistente = dao.getRetiradaByAnimalId(animalId)
    if (retiradaExistente != null) {
      return ResultadoRetirada.JaRetirado
    }
    dao.insertRetirada(
      RetiradaEntity(
        animalId = animalId,
        atendimentoId = atendimentoId,
        dataHoraRetirada = agoraMillis,
      )
    )
    return ResultadoRetirada.Sucesso(nomeAnimal = nomeAnimal, dataHoraRetirada = agoraMillis)
  }

  suspend fun gerarCodigoPixFicticio(atendimentoId: Long): ResultadoPix {
    val atendimento =
      dao.getAtendimentoById(atendimentoId)?.toDomain()
        ?: return ResultadoPix.Erro("Atendimento não encontrado.")
    if (atendimento.pagamentoPago) {
      return ResultadoPix.SemPendencia
    }
    val pagamentoAtual = dao.getPagamentoByAtendimentoId(atendimentoId)
    if (pagamentoAtual?.resultado == true) {
      return ResultadoPix.SemPendencia
    }
    val codigo =
      Formatadores.gerarCodigoPixFicticio(
        numeroIdentificacao = atendimento.numeroIdentificacao,
        valorTotal = atendimento.valorTotal,
      )
    dao.atualizarCodigoPix(atendimentoId, codigo)
    return ResultadoPix.CodigoGerado(codigo)
  }

  suspend fun confirmarPagamentoSimulado(
    atendimentoId: Long,
    agoraMillis: Long = System.currentTimeMillis(),
  ): ResultadoPagamento {
    val pagamento =
      dao.getPagamentoByAtendimentoId(atendimentoId)
        ?: return ResultadoPagamento.Erro("Registro de pagamento não encontrado.")
    if (pagamento.resultado) {
      return ResultadoPagamento.JaPago
    }
    dao.confirmarPagamento(atendimentoId = atendimentoId, dataHoraPagamento = agoraMillis)
    return ResultadoPagamento.Sucesso
  }

  private fun AtendimentoWithDetails.toDomain(): Atendimento {
    val atendenteDomain =
      Atendente(id = atendente.id, nome = atendente.nome, email = atendente.email)
    val tutorDomain = Tutor(id = tutor.id, nome = tutor.nome, telefone = tutor.telefone)
    val animaisDomain =
      animais.map { animalDetail ->
        Animal(
          id = animalDetail.animal.id,
          nome = animalDetail.animal.nome,
          porte = animalDetail.animal.porte,
          preco = Formatadores.centavosParaBigDecimal(animalDetail.animal.precoCentavos),
          servicos = animalDetail.servicos.map { Servico(id = it.id, nome = it.nome) },
          horarioEntrada = animalDetail.animal.horarioEntrada,
          previsaoRetirada = animalDetail.animal.previsaoRetirada,
          retirada =
            animalDetail.retirada?.let {
              Retirada(id = it.id, dataHoraRetirada = it.dataHoraRetirada)
            },
        )
      }
    val pagamentoDomain =
      pagamento?.let {
        Pagamento(
          id = it.id,
          resultado = it.resultado,
          codigoPixFicticio = it.codigoPixFicticio,
          dataHoraPagamento = it.dataHoraPagamento,
        )
      }
    return Atendimento(
      id = atendimento.id,
      numeroIdentificacao = atendimento.numeroIdentificacao,
      atendente = atendenteDomain,
      tutor = tutorDomain,
      animais = animaisDomain,
      dataHoraRegistro = atendimento.dataHoraRegistro,
      pagamento = pagamentoDomain,
      valorTotal = Formatadores.centavosParaBigDecimal(atendimento.valorTotalCentavos),
    )
  }
}
