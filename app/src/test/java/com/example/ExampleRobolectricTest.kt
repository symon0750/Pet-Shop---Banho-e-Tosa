package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.config.PorteAnimal
import com.example.config.TipoServico
import com.example.data.local.PetShopDatabase
import com.example.data.repository.AnimalEntradaSolicitacao
import com.example.data.repository.PetShopRepository
import com.example.data.repository.ResultadoAuth
import com.example.data.repository.ResultadoPagamento
import com.example.data.repository.ResultadoPix
import com.example.data.repository.ResultadoRetirada
import java.math.BigDecimal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var database: PetShopDatabase
  private lateinit var repository: PetShopRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, PetShopDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository = PetShopRepository(database.petShopDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Pet Shop", appName)
  }

  @Test
  fun `fluxo completo cadastro atendimento retirada individual e pagamento simulado`() = runTest {
    // 1. Cadastro e bloqueio de e-mail duplicado
    val cadastro1 = repository.cadastrarAtendente("Mariana", "mariana@petshop.com", "1234")
    assertTrue(cadastro1 is ResultadoAuth.Sucesso)
    val atendente = (cadastro1 as ResultadoAuth.Sucesso).atendente

    val cadastroDuplicado = repository.cadastrarAtendente("Outra", "MARIANA@petshop.com", "5678")
    assertTrue(cadastroDuplicado is ResultadoAuth.Erro)

    // 2. Autenticação válida e inválida
    assertTrue(repository.autenticar("mariana@petshop.com", "errada") is ResultadoAuth.Erro)
    assertTrue(repository.autenticar("mariana@petshop.com", "1234") is ResultadoAuth.Sucesso)

    // 3. Registro de atendimento com 2 animais (50,00 + 175,00 = 225,00 -> com 10% = 202,50)
    val atendimento =
      repository.registrarAtendimento(
        atendente = atendente,
        tutorIdExistente = null,
        tutorNome = "João Silva",
        tutorTelefone = "(11) 98765-4321",
        animais =
          listOf(
            AnimalEntradaSolicitacao(
              nome = "Rex",
              porte = PorteAnimal.PEQUENO,
              servicos = setOf(TipoServico.BANHO),
            ),
            AnimalEntradaSolicitacao(
              nome = "Luna",
              porte = PorteAnimal.MEDIO,
              servicos = setOf(TipoServico.PACOTE_COMPLETO),
            ),
          ),
      )

    assertEquals(1, atendimento.numeroIdentificacao)
    assertEquals(BigDecimal("202.50"), atendimento.valorTotal)
    assertFalse(atendimento.pagamentoPago)
    assertEquals(2, atendimento.animais.size)

    // 4. Retirada individual de apenas um animal e bloqueio de retirada duplicada
    val rex = atendimento.animais.first { it.nome == "Rex" }
    val retiradaRex = repository.registrarRetiradaAnimal(rex.id, atendimento.id, rex.nome)
    assertTrue(retiradaRex is ResultadoRetirada.Sucesso)
    val retiradaDuplicada = repository.registrarRetiradaAnimal(rex.id, atendimento.id, rex.nome)
    assertTrue(retiradaDuplicada is ResultadoRetirada.JaRetirado)

    val aposRetirada = repository.todosAtendimentos.first().first()
    assertFalse(aposRetirada.animais.first { it.nome == "Rex" }.estaPresente)
    assertTrue(aposRetirada.animais.first { it.nome == "Luna" }.estaPresente)

    // 5. Geração de PIX fictício, pagamento simulado e bloqueio de pagamento duplicado
    val pix = repository.gerarCodigoPixFicticio(atendimento.id)
    assertTrue(pix is ResultadoPix.CodigoGerado)

    val pagamento = repository.confirmarPagamentoSimulado(atendimento.id)
    assertTrue(pagamento is ResultadoPagamento.Sucesso)

    val pagamentoDuplicado = repository.confirmarPagamentoSimulado(atendimento.id)
    assertTrue(pagamentoDuplicado is ResultadoPagamento.JaPago)

    val pixAposPago = repository.gerarCodigoPixFicticio(atendimento.id)
    assertTrue(pixAposPago is ResultadoPix.SemPendencia)

    val aposPagamento = repository.todosAtendimentos.first().first()
    assertTrue(aposPagamento.pagamentoPago)
  }
}
