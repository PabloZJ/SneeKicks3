package com.example.sneekicks.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.sneekicks.data.local.dao.UserDao
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.data.local.dao.ProductDao
import com.example.sneekicks.data.local.model.Product
import com.example.sneekicks.data.local.dao.CartDao
import com.example.sneekicks.data.local.model.Cart

@Database(entities = [User::class, Product::class, Cart::class], version = 9)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sneekicks-db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}