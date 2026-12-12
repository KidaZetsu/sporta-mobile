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
    version = 2,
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

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton: seluruh aplikasi memakai satu objek database yang sama
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sporta_database"
                ).addMigrations(migrasi1ke2).build().also { INSTANCE = it }
            }
    }
}