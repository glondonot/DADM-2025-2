package com.glondonot.sqlitestoring

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

/**
 * Adaptador para mostrar la lista de empresas en un RecyclerView
 */
class EmpresaAdapter(
    private var empresas: List<Empresa>,
    private val onEditClick: (Empresa) -> Unit,
    private val onDeleteClick: (Empresa) -> Unit
) : RecyclerView.Adapter<EmpresaAdapter.EmpresaViewHolder>() {

    inner class EmpresaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvClasificacion: TextView = itemView.findViewById(R.id.tvClasificacion)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val btnEditar: MaterialButton = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: MaterialButton = itemView.findViewById(R.id.btnEliminar)

        fun bind(empresa: Empresa) {
            tvNombre.text = empresa.nombre
            tvClasificacion.text = empresa.clasificacion
            tvEmail.text = empresa.email
            tvTelefono.text = empresa.telefono

            btnEditar.setOnClickListener { onEditClick(empresa) }
            btnEliminar.setOnClickListener { onDeleteClick(empresa) }

            // Click en el item para ver detalles
            itemView.setOnClickListener {
                // Aquí podrías agregar navegación a una pantalla de detalle
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmpresaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_empresa, parent, false)
        return EmpresaViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmpresaViewHolder, position: Int) {
        holder.bind(empresas[position])
    }

    override fun getItemCount(): Int = empresas.size

    /**
     * Actualiza la lista de empresas y notifica el cambio
     */
    fun updateEmpresas(nuevasEmpresas: List<Empresa>) {
        empresas = nuevasEmpresas
        notifyDataSetChanged()
    }

    /**
     * Obtiene una empresa en una posición específica
     */
    fun getEmpresaAt(position: Int): Empresa = empresas[position]
}
