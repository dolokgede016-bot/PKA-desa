package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConfigEntity::class,
        UserEntity::class,
        MasterRabEntity::class,
        SumberDanaTerminEntity::class,
        PencairanRpdEntity::class,
        SpjHeaderEntity::class,
        SpjItemEntity::class,
        SpjSurveiHargaEntity::class,
        SpjEvaluasiTpkEntity::class,
        SpjFotoProgresEntity::class,
        LogAktivitasEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun configDao(): ConfigDao
    abstract fun userDao(): UserDao
    abstract fun masterRabDao(): MasterRabDao
    abstract fun terminDao(): TerminDao
    abstract fun pencairanDao(): PencairanDao
    abstract fun spjDao(): SpjDao
    abstract fun logDao(): LogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pph23_15Enabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pph23_2Enabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pph21_5Enabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pajakMaminPersen REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pajakMaminNominal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pajakGalianCPersen REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE spj_header ADD COLUMN pajakGalianCNominal INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "simpka_dolokgede.db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
