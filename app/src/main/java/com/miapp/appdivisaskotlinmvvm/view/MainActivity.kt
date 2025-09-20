package com.miapp.appdivisaskotlinmvvm.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.miapp.appdivisaskotlinbasico.Retrofit.modelos.MindicadorApiService
import com.miapp.appdivisaskotlinmvvm.R
import com.miapp.appdivisaskotlinmvvm.model.CurrencyRepository
import com.miapp.appdivisaskotlinmvvm.viewmodel.MainViewModel
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    // Vistas de la UI
    private lateinit var etClp: EditText
    private lateinit var btCalcular: Button
    private lateinit var tvResultado: TextView
    private lateinit var progressBar: ProgressBar

    // --- Configuración de Dependencias ---
    private val retrofit: Retrofit by lazy {
        Log.d("MainActivity", "Creando instancia de Retrofit")
        Retrofit.Builder()
            .baseUrl("https://mindicador.cl/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val apiService: MindicadorApiService by lazy {
        Log.d("MainActivity", "Creando instancia de MindicadorApiService")
        retrofit.create(MindicadorApiService::class.java)
    }

    private val repository: CurrencyRepository by lazy {
        Log.d("MainActivity", "Creando instancia de CurrencyRepository")
        CurrencyRepository(apiService)
    }

    private val viewModel: MainViewModel by viewModels {
        Log.d("MainActivity", "Creando instancia de MainViewModel usando initializer")
        object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return MainViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
    // --- Fin de Configuración de Dependencias ---

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        Log.d("MainActivity", "onCreate - Vista inflada")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etClp = findViewById(R.id.etClp)
        btCalcular = findViewById(R.id.btCalcular)
        tvResultado = findViewById(R.id.tvResultado)
        progressBar = findViewById(R.id.progressBar)
        Log.d("MainActivity", "Vistas inicializadas")

        supportActionBar?.title = "Conversor MVVM (M-V-VM)"

        btCalcular.setOnClickListener {
            val montoClpString = etClp.text.toString()
            Log.d("MainActivity", "Botón 'Calcular' clickeado. Monto: '$montoClpString'")
            viewModel.convertCurrency(montoClpString)
        }

        setupObservers()
        Log.d("MainActivity", "onCreate completado")
    }

    private fun setupObservers() {
        viewModel.conversionResult.observe(this) { resultado ->
            Log.d("MainActivity", "Observador de conversionResult: '$resultado'")
            tvResultado.text = resultado
        }

        viewModel.isLoading.observe(this) { isLoading ->
            Log.d("MainActivity", "Observador de isLoading: $isLoading")
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.toastMessage.observe(this) { mensaje ->
            mensaje?.let {
                Log.d("MainActivity", "Observador de toastMessage: '$it'")
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearToastMessage()
            }
        }
        Log.d("MainActivity", "Observadores configurados")
    }
}