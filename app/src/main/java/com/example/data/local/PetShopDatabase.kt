package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      AtendenteEntity::class,
      TutorEntity::class,
      AtendimentoEntity::class,
      AnimalEntity::class,
      ServicoEntity::class,
      RetiradaEntity::class,
      PagamentoEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class PetShopDatabase : RoomDatabase() {
  abstract fun petShopDao(): PetShopDao

  companion object {
    @Volatile private var INSTANCE: PetShopDatabase? = null

    fun getInstance(context: Context): PetShopDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                PetShopDatabase::class.java,
                "pet_shop_banho_tosa.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
