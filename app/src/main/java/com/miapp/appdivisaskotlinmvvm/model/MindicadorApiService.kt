package com.miapp.appdivisaskotlinmvvm.model

// Asegúrate que este import sea correcto según la ubicación de tu MindicadorApiService
import com.miapp.appdivisaskotlinbasico.Retrofit.modelos.MindicadorApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

class CurrencyRepository(private val apiService: MindicadorApiService) {

    suspend fun getDollarValue(): Double? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("CurrencyRepository", "Intentando obtener indicadores desde la API...")
                val response = apiService.getIndicadores()
                if (response.isSuccessful) {
                    val dollarValue = response.body()?.dolar?.valor
                    Log.d("CurrencyRepository", "Valor del dólar obtenido de la API: $dollarValue")
                    dollarValue
                } else {
                    Log.e("CurrencyRepository", "Error de la API: Código ${response.code()} - Mensaje: ${response.message()}")
                    null
                }
            } catch (e: Exception) {
                Log.e("CurrencyRepository", "Excepción al obtener valor del dólar desde la API", e)
                null
            }
        }
    }
}