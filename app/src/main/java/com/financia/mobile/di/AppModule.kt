package com.financia.mobile.di

import android.content.Context
import androidx.room.Room
import com.financia.mobile.data.local.database.AppDatabase
import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.dao.GoalDao
import com.financia.mobile.data.local.dao.BancoDao
import com.financia.mobile.data.preferences.SessionManager
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.data.repository.TransactionRepository // ✅ Importar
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
    @Singleton fun provideUserDao(db: AppDatabase) = db.userDao()
    @Provides
    @Singleton fun provideTransactionDao(db: AppDatabase) = db.transactionDao()
    @Provides
    @Singleton fun provideGoalDao(db: AppDatabase) = db.goalDao()
    @Provides
    @Singleton fun provideBancoDao(db: AppDatabase) = db.bancoDao()

    @Provides
    @Singleton fun provideSessionManager(@ApplicationContext ctx: Context) = SessionManager(ctx)
    @Provides
    @Singleton fun provideFirebaseAuth() = FirebaseAuth.getInstance()
    @Provides
    @Singleton fun provideFirebaseFirestore() = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuthRepository(
        session: SessionManager, auth: FirebaseAuth, firestore: FirebaseFirestore, userDao: UserDao
    ) = FirebaseAuthRepository(session, auth, firestore, userDao)

    // ✅ PROVEEDOR DEL NUEVO REPOSITORIO DE TRANSACCIONES
    @Provides
    @Singleton
    fun provideTransactionRepository(
        dao: TransactionDao,
        firestore: FirebaseFirestore
    ): TransactionRepository {
        return TransactionRepository(dao, firestore)
    }
}
