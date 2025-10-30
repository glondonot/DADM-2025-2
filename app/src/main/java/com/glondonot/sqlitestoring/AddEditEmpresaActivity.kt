package com.glondonot.sqlitestoring

import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddEditEmpresaActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvTitulo: TextView
    private lateinit var etNombre: TextInputEditText
    private lateinit var etUrl: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etProductos: TextInputEditText
    private lateinit var spinnerClasificacion: AutoCompleteTextView
    private lateinit var btnGuardar: MaterialButton
    private lateinit var btnCancelar: MaterialButton

    private var empresaId: Int = -1
    private var modoEdicion = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_empresa)

        // Inicializar base de datos
        dbHelper = DatabaseHelper(this)

        // Inicializar vistas
        initViews()

        // Configurar spinner de clasificación
        setupClasificacionSpinner()

        // Verificar si es modo edición
        empresaId = intent.getIntExtra("EMPRESA_ID", -1)
        modoEdicion = empresaId != -1

        if (modoEdicion) {
            tvTitulo.text = getString(R.string.editar_empresa)
            cargarDatosEmpresa()
        } else {
            tvTitulo.text = getString(R.string.agregar_empresa)
        }

        // Configurar botones
        btnGuardar.setOnClickListener {
            guardarEmpresa()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun initViews() {
        tvTitulo = findViewById(R.id.tvTitulo)
        etNombre = findViewById(R.id.etNombre)
        etUrl = findViewById(R.id.etUrl)
        etTelefono = findViewById(R.id.etTelefono)
        etEmail = findViewById(R.id.etEmail)
        etProductos = findViewById(R.id.etProductos)
        spinnerClasificacion = findViewById(R.id.spinnerClasificacion)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)
    }

    private fun setupClasificacionSpinner() {
        val clasificaciones = arrayOf(
            "Consultoría",
            "Desarrollo a la medida",
            "Fábrica de software"
        )
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, clasificaciones)
        spinnerClasificacion.setAdapter(adapter)
    }

    private fun cargarDatosEmpresa() {
        val empresa = dbHelper.getEmpresa(empresaId)
        empresa?.let {
            etNombre.setText(it.nombre)
            etUrl.setText(it.url)
            etTelefono.setText(it.telefono)
            etEmail.setText(it.email)
            etProductos.setText(it.productos)
            spinnerClasificacion.setText(it.clasificacion, false)
        }
    }

    private fun guardarEmpresa() {
        // Validar campos
        if (!validarCampos()) {
            return
        }

        val nombre = etNombre.text.toString().trim()
        val url = etUrl.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val productos = etProductos.text.toString().trim()
        val clasificacion = spinnerClasificacion.text.toString().trim()

        val empresa = Empresa(
            id = if (modoEdicion) empresaId else 0,
            nombre = nombre,
            url = url,
            telefono = telefono,
            email = email,
            productos = productos,
            clasificacion = clasificacion
        )

        val resultado = if (modoEdicion) {
            dbHelper.updateEmpresa(empresa).toLong()
        } else {
            dbHelper.insertEmpresa(empresa)
        }

        if (resultado > 0) {
            showToast(
                if (modoEdicion) 
                    getString(R.string.empresa_actualizada) 
                else 
                    getString(R.string.empresa_guardada)
            )
            setResult(RESULT_OK)
            finish()
        } else {
            showToast(getString(R.string.error_guardar))
        }
    }

    private fun validarCampos(): Boolean {
        var isValid = true

        // Validar nombre (obligatorio)
        if (etNombre.text.isNullOrEmpty()) {
            etNombre.error = getString(R.string.error_campo_obligatorio)
            isValid = false
        }

        // Validar email (formato)
        val email = etEmail.text.toString().trim()
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.error_email_invalido)
            isValid = false
        }

        // Validar URL (formato básico)
        val url = etUrl.text.toString().trim()
        if (url.isNotEmpty() && !Patterns.WEB_URL.matcher(url).matches()) {
            etUrl.error = getString(R.string.error_url_invalida)
            isValid = false
        }

        // Validar teléfono (solo números)
        val telefono = etTelefono.text.toString().trim()
        if (telefono.isNotEmpty() && !Patterns.PHONE.matcher(telefono).matches()) {
            etTelefono.error = getString(R.string.error_telefono_invalido)
            isValid = false
        }

        // Validar clasificación (obligatoria)
        if (spinnerClasificacion.text.isNullOrEmpty()) {
            (spinnerClasificacion.parent.parent as? TextInputLayout)?.error = 
                getString(R.string.error_campo_obligatorio)
            isValid = false
        } else {
            (spinnerClasificacion.parent.parent as? TextInputLayout)?.error = null
        }

        if (!isValid) {
            showToast(getString(R.string.error_validacion))
        }

        return isValid
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}
