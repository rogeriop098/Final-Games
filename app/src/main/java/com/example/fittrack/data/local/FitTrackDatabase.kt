package com.example.fittrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TreinoEntity::class,
        ExercicioEntity::class,
        SessaoEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FitTrackDatabase : RoomDatabase() {

    abstract fun treinoDao(): TreinoDao

    companion object {
        // Preserva as tabelas de treinos e exercícios existentes.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `sessoes` (
                    `id` TEXT NOT NULL, `treinoId` INTEGER NOT NULL,
                    `nomeTreino` TEXT NOT NULL, `finalizadoEm` INTEGER NOT NULL,
                    `duracaoSegundos` INTEGER NOT NULL, `totalExercicios` INTEGER NOT NULL,
                    `totalSeries` INTEGER NOT NULL, PRIMARY KEY(`id`))""")
            }
        }

        @Volatile
        private var INSTANCE: FitTrackDatabase? = null

        fun getInstance(context: Context): FitTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitTrackDatabase::class.java,
                    "fittrack.db"
                ).addMigrations(MIGRATION_1_2).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}