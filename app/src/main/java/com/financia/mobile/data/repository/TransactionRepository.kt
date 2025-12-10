package com.financia.mobile.data.repository

import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.entity.TransactionEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val firestore: FirebaseFirestore
) {

    // Obtener datos (Sigue siendo desde local para velocidad)
    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactions()
    }

    // ✅ GUARDAR: Local + Nube
    suspend fun saveTransaction(transaction: TransactionEntity) {
        try {
            // 1. Guardar en Room (Local)
            transactionDao.insertAll(listOf(transaction))

            // 2. Guardar en Firestore (Nube)
            val transactionMap = mapOf(
                "id" to transaction.id,
                "userId" to transaction.userId,
                "categoria" to transaction.categoria,
                "monto" to transaction.monto,
                "descripcion" to transaction.descripcion,
                "fecha" to transaction.fecha,
                "updatedAt" to System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(transaction.userId)
                .collection("transactions")
                .document(transaction.id)
                .set(transactionMap)
                .await()

            println("DEBUG - Transacción sincronizada con Firebase")

        } catch (e: Exception) {
            println("ERROR - Falló respaldo en nube: ${e.message}")
        }
    }

    // ✅ ELIMINAR: Local + Nube
    suspend fun deleteTransaction(id: String, userId: String) {
        try {
            transactionDao.deleteById(id)

            firestore.collection("users")
                .document(userId)
                .collection("transactions")
                .document(id)
                .delete()
                .await()

        } catch (e: Exception) {
            println("ERROR - Falló eliminación en nube: ${e.message}")
        }
    }
}
