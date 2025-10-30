package com.glondonot.sqlitestoring

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var empresaAdapter: EmpresaAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyView: TextView
    private lateinit var etBuscar: TextInputEditText
    private lateinit var spinnerClasificacion: AutoCompleteTextView
    private lateinit var btnLimpiarFiltros: MaterialButton
    private lateinit var fabAgregar: ExtendedFloatingActionButton

    private var clasificacionSeleccionada: String? = null

    companion object {
        const val REQUEST_CODE_ADD_EDIT = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar base de datos
        dbHelper = DatabaseHelper(this)

        // Insertar datos de prueba (solo si la BD está vacía)
        // Comentar esta línea si no deseas datos de prueba
        DataSeeder.seedDatabase(this)

        // Inicializar vistas
        initViews()

        // Configurar RecyclerView
        setupRecyclerView()

        // Configurar filtros
        setupFilters()

        // Cargar empresas
        loadEmpresas()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewEmpresas)
        tvEmptyView = findViewById(R.id.tvEmptyView)
        etBuscar = findViewById(R.id.etBuscar)
        spinnerClasificacion = findViewById(R.id.spinnerClasificacion)
        btnLimpiarFiltros = findViewById(R.id.btnLimpiarFiltros)
        fabAgregar = findViewById(R.id.fabAgregar)

        fabAgregar.setOnClickListener {
            val intent = Intent(this, AddEditEmpresaActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_ADD_EDIT)
        }

        btnLimpiarFiltros.setOnClickListener {
            etBuscar.text?.clear()
            spinnerClasificacion.setText("", false)
            clasificacionSeleccionada = null
            loadEmpresas()
        }
    }

    private fun setupRecyclerView() {
        empresaAdapter = EmpresaAdapter(
            empresas = emptyList(),
            onEditClick = { empresa ->
                val intent = Intent(this, AddEditEmpresaActivity::class.java).apply {
                    putExtra("EMPRESA_ID", empresa.id)
                }
                startActivityForResult(intent, REQUEST_CODE_ADD_EDIT)
            },
            onDeleteClick = { empresa ->
                showDeleteConfirmationDialog(empresa)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = empresaAdapter
        }
    }

    private fun setupFilters() {
        // Configurar spinner de clasificación
        val clasificaciones = arrayOf(
            "Todas",
            "Consultoría",
            "Desarrollo a la medida",
            "Fábrica de software"
        )
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, clasificaciones)
        spinnerClasificacion.setAdapter(adapter)
        
        spinnerClasificacion.setOnItemClickListener { _, _, position, _ ->
            clasificacionSeleccionada = if (position == 0) null else clasificaciones[position]
            aplicarFiltros()
        }

        // Configurar búsqueda por nombre
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                aplicarFiltros()
            }
        })
    }

    private fun aplicarFiltros() {
        val nombre = etBuscar.text?.toString()
        val empresas = dbHelper.getEmpresasByFiltro(nombre, clasificacionSeleccionada)
        updateUI(empresas)
    }

    private fun loadEmpresas() {
        val empresas = dbHelper.getAllEmpresas()
        updateUI(empresas)
    }

    private fun updateUI(empresas: List<Empresa>) {
        if (empresas.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmptyView.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmptyView.visibility = View.GONE
            empresaAdapter.updateEmpresas(empresas)
        }
    }

    private fun showDeleteConfirmationDialog(empresa: Empresa) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirmar_eliminacion)
            .setMessage(getString(R.string.mensaje_confirmar_eliminacion, empresa.nombre))
            .setPositiveButton(R.string.si) { _, _ ->
                deleteEmpresa(empresa)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun deleteEmpresa(empresa: Empresa) {
        val deleted = dbHelper.deleteEmpresa(empresa.id)
        if (deleted > 0) {
            loadEmpresas()
            showToast(getString(R.string.empresa_eliminada))
        } else {
            showToast(getString(R.string.error_eliminar))
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_ADD_EDIT && resultCode == RESULT_OK) {
            loadEmpresas()
        }
    }

    override fun onResume() {
        super.onResume()
        loadEmpresas()
    }
}