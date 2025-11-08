package com.glondonot.webservices.model

/**
 * Modelo de datos para representar un punto de posconsumo
 * Basado en el dataset de datos.gov.co
 */
data class PuntoPosconsumo(
    val nombre: String,
    val direccion: String,
    val municipio: String,
    val departamento: String,
    val tipo: String,
    val latitud: String? = null,
    val longitud: String? = null
) {
    /**
     * Retorna una representación formateada del punto
     */
    fun getDescripcion(): String {
        return "$nombre\n$direccion - $municipio\nTipo: $tipo"
    }
}
