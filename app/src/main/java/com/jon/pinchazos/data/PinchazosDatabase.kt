package com.jon.pinchazos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Pinchazo::class, Insulina::class], version = 3, exportSchema = true)
abstract class PinchazosDatabase : RoomDatabase() {
    abstract fun pinchazoDao(): PinchazoDao
    abstract fun insulinaDao(): InsulinaDao

    companion object {
        const val NOMBRE = "pinchazos.db"

        /**
         * 1 → 2: lista de insulinas. Entra Humalog Junior (la única que había, con id 1) y, por si
         * se importó algún CSV con otras, también las que ya tengan pinchazos.
         */
        val CON_INSULINAS = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                crearInsulinas(db)
                db.execSQL(
                    "INSERT OR IGNORE INTO insulinas (nombre, paso, maximo, archivada) " +
                        "SELECT insulina, 0.5, MAX(12.0, MAX(dosis)), 0 FROM pinchazos GROUP BY insulina",
                )
            }
        }

        /**
         * 2 → 3: tipo de insulina (rápida o basal). Todas empiezan como rápidas y pasan a basales las
         * que por su nombre lo son (Lantus, Tresiba…); el usuario puede corregirlo en Ajustes.
         */
        val CON_TIPO = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE insulinas ADD COLUMN tipo TEXT NOT NULL DEFAULT 'RAPIDA'")
                val condicion = TipoInsulina.TROZOS_BASALES.joinToString(" OR ") { "lower(nombre) LIKE '%$it%'" }
                db.execSQL("UPDATE insulinas SET tipo = 'BASAL' WHERE $condicion")
            }
        }

        private fun crearInsulinas(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `insulinas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, `paso` REAL NOT NULL, `maximo` REAL NOT NULL, `archivada` INTEGER NOT NULL)",
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_insulinas_nombre` ON `insulinas` (`nombre`)")
            // La tabla de la versión 2 aún no tiene la columna "tipo": la añade la migración 2 → 3.
            db.execSQL(
                "INSERT OR IGNORE INTO insulinas (nombre, paso, maximo, archivada) VALUES (?, 0.5, 12.0, 0)",
                arrayOf(Insulina.HUMALOG_JUNIOR),
            )
        }

        /**
         * Humalog Junior, como la app de siempre, en una base de datos recién creada. Solo lo usan los
         * tests: una instalación nueva empieza sin insulinas y la guía de inicio ayuda a dar de alta las suyas.
         */
        val SEMBRAR = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "INSERT OR IGNORE INTO insulinas (nombre, paso, maximo, archivada, tipo) VALUES (?, 0.5, 12.0, 0, 'RAPIDA')",
                    arrayOf(Insulina.HUMALOG_JUNIOR),
                )
            }
        }

        // Sin WAL: así el fichero .db siempre está completo y Auto Backup copia un estado coherente.
        // Una instalación nueva empieza sin insulinas: la guía de inicio ayuda a dar de alta las suyas.
        fun crear(context: Context): PinchazosDatabase =
            Room.databaseBuilder(context, PinchazosDatabase::class.java, NOMBRE)
                .setJournalMode(JournalMode.TRUNCATE)
                .addMigrations(CON_INSULINAS, CON_TIPO)
                .build()
    }
}
