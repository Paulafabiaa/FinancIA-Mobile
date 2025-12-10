package com.financia.mobile.di

import android.content.Context
import androidx.room.Room
import com.financia.mobile.data.local.database.AppDatabase
import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.dao.GoalDao
import com.financia.mobile.data.local.dao.BancoDao
import com.financia.mobile.data.api.BancoService
import com.financia.mobile.data.api.RetrofitClient
import com.financia.mobile.data.preferences.SessionManager
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.data.repository.BancoRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "financia.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideGoalDao(database: AppDatabase): GoalDao {
        return database.goalDao()
    }

    @Provides
    @Singleton
    fun provideBancoDao(database: AppDatabase): BancoDao {
        return database.bancoDao()
    }

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager {
        return SessionManager(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseAuthRepository(
        sessionManager: SessionManager,
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): FirebaseAuthRepository {
        return FirebaseAuthRepository(sessionManager, auth, firestore)
    }

    // ❌ COMENTADO - PROBLEMA CON SSL/TLS
    // @Provides
    // @Singleton
    // fun provideBancoService(): BancoService {
    //     return RetrofitClient.createBancoService()
    // }

    // ❌ COMENTADO - DEPENDE DE provideBancoService()
    // @Provides
    // @Singleton
    // fun provideBancoRepository(
    //     bancoService: BancoService,
    //     bancoDao: BancoDao
    // ): BancoRepository {
    //     return BancoRepository(bancoService, bancoDao)
    // }
}
