package com.glondonot.sqlitestoring

/**
 * Clase modelo que representa una empresa de desarrollo de software
 */
data class Empresa(
    val id: Int = 0,
    val nombre: String,
    val url: String,
    val telefono: String,
    val email: String,
    val productos: String,
    val clasificacion: String
)
