package com.miapp.appdivisaskotlinmvvm.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miapp.appdivisaskotlinmvvm.model.CurrencyRepository // <--- CAMBIO AQUÍ (import del nuevo paquete)
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import android.util.Log

class MainViewModel(private val repository: CurrencyRepository) : ViewModel() {

    private val _conversionResult = MutableLiveData<String>()
    val conversionResult: LiveData<String> = _conversionResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> = _toastMessage

    init {
        _conversionResult.value = "Resultado:"
    }

    fun convertCurrency(amountClpString: String) {
        Log.d("MainViewModel", "convertCurrency llamado con: '$amountClpString'")

        if (amountClpString.isBlank()) {
            _toastMessage.value = "Por favor, ingresa un monto"
            Log.w("MainViewModel", "Monto vacío o en blanco.")
            return
        }

        val amountClp: Double
        try {
            amountClp = amountClpString.toDouble()
            if (amountClp <= 0) {
                _toastMessage.value = "Por favor, ingresa un monto positivo"
                Log.w("MainViewModel", "Monto no positivo: $amountClp")
                return
            }
        } catch (e: NumberFormatException) {
            _toastMessage.value = "Por favor, ingresa un monto numérico válido"
            Log.w("MainViewModel", "Error de formato numérico: $amountClpString", e)
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _conversionResult.value = "Calculando..."
            Log.d("MainViewModel", "Iniciando corutina para conversión. isLoading = true")

            try {
                val dollarValue = repository.getDollarValue()
                Log.d("MainViewModel", "Valor del dólar recibido del repositorio: $dollarValue")

                if (dollarValue != null && dollarValue > 0) {
                    val amountUsd = amountClp / dollarValue
                    val df = DecimalFormat("#.##")
                    _conversionResult.value = "Resultado: ${df.format(amountUsd)} USD"
                    Log.i("MainViewModel", "Conversión exitosa: $amountClp CLP son ${df.format(amountUsd)} USD")
                } else {
                    _conversionResult.value = "No se pudo obtener el valor del dólar."
                    Log.e("MainViewModel", "Valor del dólar inválido o nulo: $dollarValue")
                }
            } catch (e: Exception) {
                _conversionResult.value = "Error en la conversión: ${e.localizedMessage}"
                Log.e("MainViewModel", "Excepción durante la conversión", e)
            } finally {
                _isLoading.value = false
                Log.d("MainViewModel", "Finalizando corutina de conversión. isLoading = false")
            }
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }
}