package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
  tableName = "atendentes",
  indices = [Index(value = ["email"], unique = true)],
)
data class AtendenteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nome: String,
  val email: String,
  val senhaHash: String,
)

@Entity(tableName = "tutores")
data class TutorEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nome: String,
  val telefone: String,
  val telefoneNormalizado: String,
)

@Entity(
  tableName = "atendimentos",
  foreignKeys =
    [
      ForeignKey(
        entity = AtendenteEntity::class,
        parentColumns = ["id"],
        childColumns = ["atendenteId"],
        onDelete = ForeignKey.RESTRICT,
      ),
      ForeignKey(
        entity = TutorEntity::class,
        parentColumns = ["id"],
        childColumns = ["tutorId"],
        onDelete = ForeignKey.RESTRICT,
      ),
    ],
  indices =
    [
      Index(value = ["numeroIdentificacao"], unique = true),
      Index(value = ["atendenteId"]),
      Index(value = ["tutorId"]),
    ],
)
data class AtendimentoEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val numeroIdentificacao: Int,
  val atendenteId: Long,
  val tutorId: Long,
  val dataHoraRegistro: Long,
  val valorTotalCentavos: Long,
)

@Entity(
  tableName = "animais",
  foreignKeys =
    [
      ForeignKey(
        entity = AtendimentoEntity::class,
        parentColumns = ["id"],
        childColumns = ["atendimentoId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["atendimentoId"])],
)
data class AnimalEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val atendimentoId: Long,
  val nome: String,
  val porte: String,
  val precoCentavos: Long,
  val horarioEntrada: Long,
  val previsaoRetirada: Long,
)

@Entity(
  tableName = "servicos",
  foreignKeys =
    [
      ForeignKey(
        entity = AnimalEntity::class,
        parentColumns = ["id"],
        childColumns = ["animalId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["animalId"])],
)
data class ServicoEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val animalId: Long,
  val nome: String,
)

@Entity(
  tableName = "retiradas",
  foreignKeys =
    [
      ForeignKey(
        entity = AnimalEntity::class,
        parentColumns = ["id"],
        childColumns = ["animalId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["animalId"], unique = true)],
)
data class RetiradaEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val animalId: Long,
  val atendimentoId: Long,
  val dataHoraRetirada: Long,
)

@Entity(
  tableName = "pagamentos",
  foreignKeys =
    [
      ForeignKey(
        entity = AtendimentoEntity::class,
        parentColumns = ["id"],
        childColumns = ["atendimentoId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["atendimentoId"], unique = true)],
)
data class PagamentoEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val atendimentoId: Long,
  val resultado: Boolean,
  val codigoPixFicticio: String? = null,
  val dataHoraPagamento: Long? = null,
)

data class AnimalWithDetails(
  @Embedded val animal: AnimalEntity,
  @Relation(parentColumn = "id", entityColumn = "animalId") val servicos: List<ServicoEntity>,
  @Relation(parentColumn = "id", entityColumn = "animalId") val retirada: RetiradaEntity?,
)

data class AtendimentoWithDetails(
  @Embedded val atendimento: AtendimentoEntity,
  @Relation(parentColumn = "atendenteId", entityColumn = "id") val atendente: AtendenteEntity,
  @Relation(parentColumn = "tutorId", entityColumn = "id") val tutor: TutorEntity,
  @Relation(entity = AnimalEntity::class, parentColumn = "id", entityColumn = "atendimentoId")
  val animais: List<AnimalWithDetails>,
  @Relation(parentColumn = "id", entityColumn = "atendimentoId") val pagamento: PagamentoEntity?,
)
