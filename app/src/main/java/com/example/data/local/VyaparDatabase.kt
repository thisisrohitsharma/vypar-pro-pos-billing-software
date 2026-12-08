package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ShopSettingsEntity::class,
        ProductEntity::class,
        PartyEntity::class,
        InvoiceEntity::class,
        PaymentRecordEntity::class,
        ExpenseEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class VyaparDatabase : RoomDatabase() {
    abstract fun vyaparDao(): VyaparDao

    companion object {
        @Volatile
        private var INSTANCE: VyaparDatabase? = null

        fun getInstance(context: Context): VyaparDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VyaparDatabase::class.java,
                    "vyaparpro_ultimate.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
