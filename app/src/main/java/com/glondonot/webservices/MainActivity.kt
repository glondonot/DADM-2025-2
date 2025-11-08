package com.glondonot.webservices

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.glondonot.webservices.network.ApiClient
import com.glondonot.webservices.ui.PuntoAdapter
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * MainActivity - Actividad principal de la aplicación
 * Consume el webservice de datos.gov.co para mostrar puntos de posconsumo
 */
class MainActivity : AppCompatActivity() {

    // Componentes de UI
    private lateinit var inputDepartamento: TextInputEditText
    private lateinit var btnBuscar: Button
    private lateinit var btnCargarTodos: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var txtResultado: TextView
    
    // Adapter para el RecyclerView
    private lateinit var adapter: PuntoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        initViews()
        
        // Configurar RecyclerView
        setupRecyclerView()
        
        // Configurar listeners
        setupListeners()
    }

    /**
     * Inicializa las referencias a las vistas
     */
    private fun initViews() {
        inputDepartamento = findViewById(R.id.inputDepartamento)
        btnBuscar = findViewById(R.id.btnBuscar)
        btnCargarTodos = findViewById(R.id.btnCargarTodos)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        txtResultado = findViewById(R.id.txtResultado)
    }

    /**
     * Configura el RecyclerView con su adapter y layout manager
     */
    private fun setupRecyclerView() {
        adapter = PuntoAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    /**
     * Configura los listeners de los botones
     */
    private fun setupListeners() {
        btnBuscar.setOnClickListener {
            val departamento = inputDepartamento.text.toString().trim()
            
            if (departamento.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor ingrese un departamento",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            
            buscarPuntosPorDepartamento(departamento)
        }

        btnCargarTodos.setOnClickListener {
            cargarTodosLosPuntos()
        }
    }

    /**
     * Busca puntos de posconsumo filtrados por departamento
     */
    private fun buscarPuntosPorDepartamento(departamento: String) {
        // Mostrar indicador de carga
        showLoading(true)
        
        // Ejecutar la petición en un hilo secundario usando corrutinas
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val puntos = ApiClient.fetchPuntos(departamento)
                
                // Actualizar UI en el hilo principal
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    
                    if (puntos != null) {
                        if (puntos.isEmpty()) {
                            showMessage("No se encontraron puntos en $departamento")
                            adapter.clearData()
                        } else {
                            showMessage("Se encontraron ${puntos.size} punto(s) en $departamento")
                            adapter.updateData(puntos)
                        }
                    } else {
                        showError("Error al consultar el servicio. Verifica tu conexión.")
                        adapter.clearData()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("Error inesperado: ${e.message}")
                    adapter.clearData()
                }
            }
        }
    }

    /**
     * Carga todos los puntos de posconsumo sin filtro
     */
    private fun cargarTodosLosPuntos() {
        showLoading(true)
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val puntos = ApiClient.fetchAllPuntos()
                
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    
                    if (puntos != null) {
                        if (puntos.isEmpty()) {
                            showMessage("No se encontraron datos")
                            adapter.clearData()
                        } else {
                            showMessage("Se cargaron ${puntos.size} punto(s)")
                            adapter.updateData(puntos)
                        }
                    } else {
                        showError("Error al consultar el servicio. Verifica tu conexión.")
                        adapter.clearData()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("Error inesperado: ${e.message}")
                    adapter.clearData()
                }
            }
        }
    }

    /**
     * Muestra u oculta el indicador de carga
     */
    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnBuscar.isEnabled = !show
        btnCargarTodos.isEnabled = !show
    }

    /**
     * Muestra un mensaje de información
     */
    private fun showMessage(message: String) {
        txtResultado.text = message
        txtResultado.visibility = View.VISIBLE
        txtResultado.setTextColor(getColor(android.R.color.black))
    }

    /**
     * Muestra un mensaje de error
     */
    private fun showError(message: String) {
        txtResultado.text = message
        txtResultado.visibility = View.VISIBLE
        txtResultado.setTextColor(getColor(android.R.color.holo_red_dark))
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}