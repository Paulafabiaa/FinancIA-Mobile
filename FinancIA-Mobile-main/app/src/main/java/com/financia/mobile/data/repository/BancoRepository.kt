package com.financia.mobile.data.repository

import com.financia.mobile.data.api.BancoService
import com.financia.mobile.data.local.dao.BancoDao
import com.financia.mobile.data.local.entity.BancoEntity
import com.financia.mobile.data.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

class BancoRepository @Inject constructor(
    private val bancoService: BancoService,
    private val bancoDao: BancoDao
) {
    private var lastFetchTime: LocalDateTime? = null
    private val CACHE_DURATION_MINUTES = 30L

    suspend fun getUFAndIPC(): Flow<Resource<BancoEntity>> = flow {
        emit(Resource.Loading)

        try {
            // Verificar si el caché es reciente
            val cached = bancoDao.getBancoData()
            val now = LocalDateTime.now()

            if (cached != null && lastFetchTime != null) {
                val minutesSinceLastFetch = ChronoUnit.MINUTES.between(lastFetchTime, now)
                if (minutesSinceLastFetch < CACHE_DURATION_MINUTES) {
                    println("DEBUG - Usando caché, minutos desde última actualización: $minutesSinceLastFetch")
                    emit(Resource.Success(cached))
                    return@flow
                }
            }

            // Intentar petición a la API
            println("DEBUG - Intentando obtener datos de la API...")
            val response = bancoService.getExchangeRates()

            if (response.isSuccessful) {
                val body = response.body()
                println("DEBUG - Respuesta exitosa: $body")

                if (body != null && body.rates != null && body.rates.isNotEmpty()) {
                    val usdValue = body.rates["USD"]?.toFloat() ?: 850f
                    val eurValue = body.rates["EUR"]?.toFloat() ?: 920f

                    println("DEBUG - USD: $usdValue, EUR: $eurValue")

                    val bancoEntity = BancoEntity(
                        ufValue = usdValue,
                        ipcValue = eurValue,
                        lastUpdated = LocalDate.now().toString()
                    )

                    bancoDao.insertBancoData(bancoEntity)
                    lastFetchTime = now
                    emit(Resource.Success(bancoEntity))
                } else {
                    // Body vacío, usar VALORES LOCALES
                    println("DEBUG - Body vacío, usando valores locales")
                    val defaultData = BancoEntity(
                        ufValue = 850f,
                        ipcValue = 920f,
                        lastUpdated = LocalDate.now().toString()
                    )
                    bancoDao.insertBancoData(defaultData)
                    lastFetchTime = now
                    emit(Resource.Success(defaultData))
                }
            } else {
                // Error HTTP, usar CACHÉ O VALORES LOCALES
                println("DEBUG - Error HTTP: ${response.code()}")
                val cachedData = bancoDao.getBancoData()
                if (cachedData != null) {
                    emit(Resource.Success(cachedData))
                } else {
                    // Si no hay caché, usar valores locales
                    val defaultData = BancoEntity(
                        ufValue = 850f,
                        ipcValue = 920f,
                        lastUpdated = LocalDate.now().toString()
                    )
                    bancoDao.insertBancoData(defaultData)
                    emit(Resource.Success(defaultData))
                }
            }
        } catch (e: Exception) {
            println("DEBUG - Exception: ${e.message}")
            println("DEBUG - Exception type: ${e.javaClass.simpleName}")
            e.printStackTrace()

            // Si hay excepción, usar CACHÉ O VALORES LOCALES
            val cached = bancoDao.getBancoData()
            if (cached != null) {
                println("DEBUG - Usando caché por excepción")
                emit(Resource.Success(cached))
            } else {
                // Valores locales por defecto
                println("DEBUG - Usando valores locales por defecto")
                val defaultData = BancoEntity(
                    ufValue = 850f,
                    ipcValue = 920f,
                    lastUpdated = LocalDate.now().toString()
                )
                bancoDao.insertBancoData(defaultData)
                emit(Resource.Success(defaultData))
            }
        }
    }
}
