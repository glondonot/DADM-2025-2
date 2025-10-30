package com.glondonot.sqlitestoring

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Helper para gestionar la base de datos SQLite de empresas
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "EmpresasDB"
        private const val TABLE_EMPRESAS = "empresas"

        // Columnas de la tabla
        private const val KEY_ID = "id"
        private const val KEY_NOMBRE = "nombre"
        private const val KEY_URL = "url"
        private const val KEY_TELEFONO = "telefono"
        private const val KEY_EMAIL = "email"
        private const val KEY_PRODUCTOS = "productos"
        private const val KEY_CLASIFICACION = "clasificacion"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_EMPRESAS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_NOMBRE TEXT NOT NULL,
                $KEY_URL TEXT,
                $KEY_TELEFONO TEXT,
                $KEY_EMAIL TEXT,
                $KEY_PRODUCTOS TEXT,
                $KEY_CLASIFICACION TEXT
            )
        """.trimIndent()
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_EMPRESAS")
        onCreate(db)
    }

    /**
     * Inserta una nueva empresa en la base de datos
     * @return ID de la empresa insertada, o -1 si falla
     */
    fun insertEmpresa(empresa: Empresa): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NOMBRE, empresa.nombre)
            put(KEY_URL, empresa.url)
            put(KEY_TELEFONO, empresa.telefono)
            put(KEY_EMAIL, empresa.email)
            put(KEY_PRODUCTOS, empresa.productos)
            put(KEY_CLASIFICACION, empresa.clasificacion)
        }

        val id = db.insert(TABLE_EMPRESAS, null, values)
        db.close()
        return id
    }

    /**
     * Obtiene todas las empresas de la base de datos
     * @return Lista de empresas
     */
    fun getAllEmpresas(): List<Empresa> {
        val empresaList = mutableListOf<Empresa>()
        val selectQuery = "SELECT * FROM $TABLE_EMPRESAS ORDER BY $KEY_NOMBRE ASC"
        val db = this.readableDatabase
        val cursor: Cursor? = db.rawQuery(selectQuery, null)

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val empresa = Empresa(
                        id = it.getInt(it.getColumnIndexOrThrow(KEY_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(KEY_NOMBRE)),
                        url = it.getString(it.getColumnIndexOrThrow(KEY_URL)),
                        telefono = it.getString(it.getColumnIndexOrThrow(KEY_TELEFONO)),
                        email = it.getString(it.getColumnIndexOrThrow(KEY_EMAIL)),
                        productos = it.getString(it.getColumnIndexOrThrow(KEY_PRODUCTOS)),
                        clasificacion = it.getString(it.getColumnIndexOrThrow(KEY_CLASIFICACION))
                    )
                    empresaList.add(empresa)
                } while (it.moveToNext())
            }
        }
        db.close()
        return empresaList
    }

    /**
     * Obtiene una empresa específica por su ID
     * @return Empresa o null si no existe
     */
    fun getEmpresa(id: Int): Empresa? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_EMPRESAS,
            null,
            "$KEY_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var empresa: Empresa? = null
        cursor?.use {
            if (it.moveToFirst()) {
                empresa = Empresa(
                    id = it.getInt(it.getColumnIndexOrThrow(KEY_ID)),
                    nombre = it.getString(it.getColumnIndexOrThrow(KEY_NOMBRE)),
                    url = it.getString(it.getColumnIndexOrThrow(KEY_URL)),
                    telefono = it.getString(it.getColumnIndexOrThrow(KEY_TELEFONO)),
                    email = it.getString(it.getColumnIndexOrThrow(KEY_EMAIL)),
                    productos = it.getString(it.getColumnIndexOrThrow(KEY_PRODUCTOS)),
                    clasificacion = it.getString(it.getColumnIndexOrThrow(KEY_CLASIFICACION))
                )
            }
        }
        db.close()
        return empresa
    }

    /**
     * Busca empresas por nombre o clasificación
     * @param nombre Texto a buscar en el nombre (opcional)
     * @param clasificacion Clasificación específica a filtrar (opcional)
     * @return Lista de empresas que coinciden con los criterios
     */
    fun getEmpresasByFiltro(nombre: String? = null, clasificacion: String? = null): List<Empresa> {
        val empresaList = mutableListOf<Empresa>()
        val db = this.readableDatabase
        
        val selection = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (!nombre.isNullOrEmpty()) {
            selection.add("$KEY_NOMBRE LIKE ?")
            selectionArgs.add("%$nombre%")
        }

        if (!clasificacion.isNullOrEmpty()) {
            selection.add("$KEY_CLASIFICACION = ?")
            selectionArgs.add(clasificacion)
        }

        val whereClause = if (selection.isNotEmpty()) selection.joinToString(" AND ") else null
        val whereArgs = if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null

        val cursor = db.query(
            TABLE_EMPRESAS,
            null,
            whereClause,
            whereArgs,
            null,
            null,
            "$KEY_NOMBRE ASC"
        )

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val empresa = Empresa(
                        id = it.getInt(it.getColumnIndexOrThrow(KEY_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(KEY_NOMBRE)),
                        url = it.getString(it.getColumnIndexOrThrow(KEY_URL)),
                        telefono = it.getString(it.getColumnIndexOrThrow(KEY_TELEFONO)),
                        email = it.getString(it.getColumnIndexOrThrow(KEY_EMAIL)),
                        productos = it.getString(it.getColumnIndexOrThrow(KEY_PRODUCTOS)),
                        clasificacion = it.getString(it.getColumnIndexOrThrow(KEY_CLASIFICACION))
                    )
                    empresaList.add(empresa)
                } while (it.moveToNext())
            }
        }
        db.close()
        return empresaList
    }

    /**
     * Actualiza una empresa existente
     * @return Número de filas afectadas
     */
    fun updateEmpresa(empresa: Empresa): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NOMBRE, empresa.nombre)
            put(KEY_URL, empresa.url)
            put(KEY_TELEFONO, empresa.telefono)
            put(KEY_EMAIL, empresa.email)
            put(KEY_PRODUCTOS, empresa.productos)
            put(KEY_CLASIFICACION, empresa.clasificacion)
        }

        val rowsAffected = db.update(
            TABLE_EMPRESAS,
            values,
            "$KEY_ID = ?",
            arrayOf(empresa.id.toString())
        )
        db.close()
        return rowsAffected
    }

    /**
     * Elimina una empresa de la base de datos
     * @return Número de filas eliminadas
     */
    fun deleteEmpresa(id: Int): Int {
        val db = this.writableDatabase
        val rowsDeleted = db.delete(
            TABLE_EMPRESAS,
            "$KEY_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return rowsDeleted
    }

    /**
     * Obtiene el número total de empresas
     */
    fun getEmpresasCount(): Int {
        val countQuery = "SELECT COUNT(*) FROM $TABLE_EMPRESAS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(countQuery, null)
        var count = 0
        cursor?.use {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
        }
        db.close()
        return count
    }
}
