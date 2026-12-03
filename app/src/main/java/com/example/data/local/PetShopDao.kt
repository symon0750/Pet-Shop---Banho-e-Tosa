package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PetShopDao {

  @Query("SELECT * FROM atendentes WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun getAtendenteByEmail(email: String): AtendenteEntity?

  @Query("SELECT * FROM atendentes WHERE id = :id LIMIT 1")
  suspend fun getAtendenteById(id: Long): AtendenteEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertAtendente(atendente: AtendenteEntity): Long

  @Query("SELECT * FROM tutores ORDER BY nome ASC")
  fun observeAllTutores(): Flow<List<TutorEntity>>

  @Query("SELECT * FROM tutores WHERE telefoneNormalizado = :telefoneNormalizado LIMIT 1")
  suspend fun findTutorByTelefoneNormalizado(telefoneNormalizado: String): TutorEntity?

  @Query("SELECT * FROM tutores WHERE id = :id LIMIT 1")
  suspend fun findTutorById(id: Long): TutorEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTutor(tutor: TutorEntity): Long

  @Update
  suspend fun updateTutor(tutor: TutorEntity)

  @Query("SELECT MAX(numeroIdentificacao) FROM atendimentos")
  suspend fun getMaxNumeroIdentificacao(): Int?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertAtendimento(atendimento: AtendimentoEntity): Long

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertAnimal(animal: AnimalEntity): Long

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertServicos(servicos: List<ServicoEntity>)

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertPagamento(pagamento: PagamentoEntity): Long

  @Transaction
  @Query("SELECT * FROM atendimentos ORDER BY dataHoraRegistro DESC, numeroIdentificacao DESC")
  fun observeAllAtendimentos(): Flow<List<AtendimentoWithDetails>>

  @Transaction
  @Query("SELECT * FROM atendimentos WHERE id = :atendimentoId LIMIT 1")
  suspend fun getAtendimentoById(atendimentoId: Long): AtendimentoWithDetails?

  @Query("SELECT * FROM retiradas WHERE animalId = :animalId LIMIT 1")
  suspend fun getRetiradaByAnimalId(animalId: Long): RetiradaEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertRetirada(retirada: RetiradaEntity): Long

  @Query("SELECT * FROM pagamentos WHERE atendimentoId = :atendimentoId LIMIT 1")
  suspend fun getPagamentoByAtendimentoId(atendimentoId: Long): PagamentoEntity?

  @Query("UPDATE pagamentos SET codigoPixFicticio = :codigoPix WHERE atendimentoId = :atendimentoId")
  suspend fun atualizarCodigoPix(atendimentoId: Long, codigoPix: String?)

  @Query(
    "UPDATE pagamentos SET resultado = 1, codigoPixFicticio = NULL, dataHoraPagamento = :dataHoraPagamento WHERE atendimentoId = :atendimentoId"
  )
  suspend fun confirmarPagamento(atendimentoId: Long, dataHoraPagamento: Long)

  @Transaction
  suspend fun salvarAtendimentoCompleto(
    tutorIdExistente: Long?,
    tutorNome: String,
    tutorTelefone: String,
    tutorTelefoneNormalizado: String,
    atendenteId: Long,
    dataHoraRegistro: Long,
    valorTotalCentavos: Long,
    animaisParaSalvar: List<AnimalParaPersistencia>,
  ): Long {
    val tutorId =
      if (tutorIdExistente != null) {
        val existente = findTutorById(tutorIdExistente)
        if (existente != null) {
          updateTutor(
            existente.copy(
              nome = tutorNome,
              telefone = tutorTelefone,
              telefoneNormalizado = tutorTelefoneNormalizado,
            )
          )
          existente.id
        } else {
          insertTutor(
            TutorEntity(
              nome = tutorNome,
              telefone = tutorTelefone,
              telefoneNormalizado = tutorTelefoneNormalizado,
            )
          )
        }
      } else {
        val porTelefone =
          if (tutorTelefoneNormalizado.isNotBlank()) {
            findTutorByTelefoneNormalizado(tutorTelefoneNormalizado)
          } else {
            null
          }
        if (porTelefone != null) {
          updateTutor(
            porTelefone.copy(
              nome = tutorNome,
              telefone = tutorTelefone,
            )
          )
          porTelefone.id
        } else {
          insertTutor(
            TutorEntity(
              nome = tutorNome,
              telefone = tutorTelefone,
              telefoneNormalizado = tutorTelefoneNormalizado,
            )
          )
        }
      }

    val proximoNumero = (getMaxNumeroIdentificacao() ?: 0) + 1
    val atendimentoId =
      insertAtendimento(
        AtendimentoEntity(
          numeroIdentificacao = proximoNumero,
          atendenteId = atendenteId,
          tutorId = tutorId,
          dataHoraRegistro = dataHoraRegistro,
          valorTotalCentavos = valorTotalCentavos,
        )
      )

    for (animalInput in animaisParaSalvar) {
      val animalId =
        insertAnimal(
          AnimalEntity(
            atendimentoId = atendimentoId,
            nome = animalInput.nome,
            porte = animalInput.porte,
            precoCentavos = animalInput.precoCentavos,
            horarioEntrada = dataHoraRegistro,
            previsaoRetirada = animalInput.previsaoRetirada,
          )
        )
      val servicosEntities =
        animalInput.servicos.map { nomeServico ->
          ServicoEntity(animalId = animalId, nome = nomeServico)
        }
      insertServicos(servicosEntities)
    }

    insertPagamento(
      PagamentoEntity(
        atendimentoId = atendimentoId,
        resultado = false,
        codigoPixFicticio = null,
        dataHoraPagamento = null,
      )
    )

    return atendimentoId
  }
}

data class AnimalParaPersistencia(
  val nome: String,
  val porte: String,
  val precoCentavos: Long,
  val previsaoRetirada: Long,
  val servicos: List<String>,
)
