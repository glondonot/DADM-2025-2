package com.glondonot.webservices.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.glondonot.webservices.R
import com.glondonot.webservices.model.PuntoPosconsumo

/**
 * Adapter para mostrar la lista de puntos de posconsumo en un RecyclerView
 */
class PuntoAdapter(
    private var puntos: List<PuntoPosconsumo> = emptyList()
) : RecyclerView.Adapter<PuntoAdapter.PuntoViewHolder>() {

    /**
     * ViewHolder para cada ítem de punto de posconsumo
     */
    class PuntoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombre)
        val txtDireccion: TextView = itemView.findViewById(R.id.txtDireccion)
        val txtMunicipio: TextView = itemView.findViewById(R.id.txtMunicipio)
        val txtDepartamento: TextView = itemView.findViewById(R.id.txtDepartamento)
        val txtTipo: TextView = itemView.findViewById(R.id.txtTipo)

        /**
         * Vincula los datos del punto con las vistas
         */
        fun bind(punto: PuntoPosconsumo) {
            txtNombre.text = punto.nombre
            txtDireccion.text = punto.direccion
            txtMunicipio.text = punto.municipio
            txtDepartamento.text = punto.departamento
            txtTipo.text = punto.tipo
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PuntoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_punto, parent, false)
        return PuntoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PuntoViewHolder, position: Int) {
        holder.bind(puntos[position])
    }

    override fun getItemCount(): Int = puntos.size

    /**
     * Actualiza la lista de puntos y notifica al adapter
     */
    fun updateData(newPuntos: List<PuntoPosconsumo>) {
        puntos = newPuntos
        notifyDataSetChanged()
    }

    /**
     * Limpia la lista de puntos
     */
    fun clearData() {
        puntos = emptyList()
        notifyDataSetChanged()
    }
}
