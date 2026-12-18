package com.example.sporta.data

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.sporta.data.dao.RiwayatDao
import com.example.sporta.data.entity.RiwayatEntity

@Database(
    entities = [RiwayatEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun riwayatDao(): RiwayatDao

    companion object {
        private val migrasi1ke2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Versi lama belum mengenal akun, jadi seluruh catatannya milik Tamu.
                db.execSQL("ALTER TABLE riwayat_latihan ADD COLUMN pemilik TEXT NOT NULL DEFAULT 'guest'")
            }
        }

        private val migrasi2ke3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE riwayat_latihan ADD COLUMN idSesi TEXT")
                db.execSQL("ALTER TABLE riwayat_latihan ADD COLUMN durasiMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE riwayat_latihan ADD COLUMN detikTahan INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE riwayat_latihan ADD COLUMN repetisiSesi INTEGER")
                // SQLite mengizinkan banyak nilai NULL untuk catatan manual.
                db.execSQL("CREATE UNIQUE INDEX index_riwayat_latihan_idSesi ON riwayat_latihan(idSesi)")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton: seluruh aplikasi memakai satu objek database yang sama
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sporta_database"
                ).addMigrations(migrasi1ke2, migrasi2ke3).build().also { INSTANCE = it }
            }
    }
}