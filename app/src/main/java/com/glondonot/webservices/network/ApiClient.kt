package com.glondonot.webservices.network

import android.util.Log
import com.glondonot.webservices.model.PuntoPosconsumo
import org.json.JSONArray
import org.json.JSONException
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Cliente API para consumir el webservice de datos.gov.co
 * Utiliza HttpURLConnection y procesamiento JSON nativo del SDK de Android
 */
object ApiClient {
    
    private const val TAG = "ApiClient"
    private const val BASE_URL = "https://www.datos.gov.co/resource/ysq6-ri4e.json"
    private const val TIMEOUT = 15000 // 15 segundos
    
    /**
     * Obtiene los puntos de posconsumo filtrados por departamento
     * @param departamento Nombre del departamento a buscar
     * @return Lista de PuntoPosconsumo o null en caso de error
     */
    fun fetchPuntos(departamento: String): List<PuntoPosconsumo>? {
        return try {
            val encodedDep = URLEncoder.encode(departamento, "UTF-8")
            // Usar comillas simples para evitar interpolación del $ en la query
            val urlString = BASE_URL + "?\$where=upper(departamento) like upper('%25" + encodedDep + "%25')"
            Log.d(TAG, "Consultando URL: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT
                readTimeout = TIMEOUT
                setRequestProperty("Accept", "application/json")
            }
            
            connection.connect()
            val responseCode = connection.responseCode
            Log.d(TAG, "Código de respuesta: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.use { it.readText() }
                Log.d(TAG, "Respuesta recibida: ${response.take(200)}...")
                
                val result = parseJsonResponse(response)
                connection.disconnect()
                result
            } else {
                val errorStream = connection.errorStream
                val errorMessage = if (errorStream != null) {
                    BufferedReader(InputStreamReader(errorStream)).use { it.readText() }
                } else {
                    "Sin mensaje de error"
                }
                Log.e(TAG, "Error HTTP $responseCode: $errorMessage")
                connection.disconnect()
                null
            }
        } catch (e: java.net.UnknownHostException) {
            Log.e(TAG, "Error de red - No se puede resolver el host: ${e.message}", e)
            null
        } catch (e: java.net.SocketTimeoutException) {
            Log.e(TAG, "Timeout - El servidor no responde: ${e.message}", e)
            null
        } catch (e: java.io.IOException) {
            Log.e(TAG, "Error de I/O: ${e.message}", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error inesperado al obtener datos: ${e.message}", e)
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Obtiene todos los puntos de posconsumo sin filtro
     * @return Lista de PuntoPosconsumo o null en caso de error
     */
    fun fetchAllPuntos(): List<PuntoPosconsumo>? {
        return try {
            val urlString = BASE_URL + "?\$limit=100"
            Log.d(TAG, "Consultando URL: $urlString")
            
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT
                readTimeout = TIMEOUT
                setRequestProperty("Accept", "application/json")
            }
            
            connection.connect()
            val responseCode = connection.responseCode
            Log.d(TAG, "Código de respuesta: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.use { it.readText() }
                Log.d(TAG, "Datos recibidos correctamente")
                
                val result = parseJsonResponse(response)
                connection.disconnect()
                result
            } else {
                val errorStream = connection.errorStream
                val errorMessage = if (errorStream != null) {
                    BufferedReader(InputStreamReader(errorStream)).use { it.readText() }
                } else {
                    "Sin mensaje de error"
                }
                Log.e(TAG, "Error HTTP $responseCode: $errorMessage")
                connection.disconnect()
                null
            }
        } catch (e: java.net.UnknownHostException) {
            Log.e(TAG, "Error de red - No se puede resolver el host: ${e.message}", e)
            null
        } catch (e: java.net.SocketTimeoutException) {
            Log.e(TAG, "Timeout - El servidor no responde: ${e.message}", e)
            null
        } catch (e: java.io.IOException) {
            Log.e(TAG, "Error de I/O: ${e.message}", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error inesperado: ${e.message}", e)
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Procesa la respuesta JSON del servidor
     * @param jsonString String con el JSON recibido
     * @return Lista de PuntoPosconsumo
     */
    private fun parseJsonResponse(jsonString: String): List<PuntoPosconsumo> {
        val puntos = mutableListOf<PuntoPosconsumo>()
        
        try {
            val jsonArray = JSONArray(jsonString)
            Log.d(TAG, "Total de elementos: ${jsonArray.length()}")
            
            for (i in 0 until jsonArray.length()) {
                try {
                    val jsonObject = jsonArray.getJSONObject(i)
                    
                    val punto = PuntoPosconsumo(
                        nombre = jsonObject.optString("nombre", "Sin nombre"),
                        direccion = jsonObject.optString("direccion", "Sin dirección"),
                        municipio = jsonObject.optString("municipio", "Sin municipio"),
                        departamento = jsonObject.optString("departamento", "Sin departamento"),
                        tipo = jsonObject.optString("tipo_elemento", "Sin tipo"),
                        latitud = if (jsonObject.has("latitud")) jsonObject.optString("latitud") else null,
                        longitud = if (jsonObject.has("longitud")) jsonObject.optString("longitud") else null
                    )
                    
                    puntos.add(punto)
                } catch (e: JSONException) {
                    Log.e(TAG, "Error al parsear elemento $i: ${e.message}")
                }
            }
            
            Log.d(TAG, "Puntos procesados: ${puntos.size}")
        } catch (e: JSONException) {
            Log.e(TAG, "Error al parsear JSON: ${e.message}", e)
        }
        
        return puntos
    }
}
