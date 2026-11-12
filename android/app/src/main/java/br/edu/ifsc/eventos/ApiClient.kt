package br.edu.ifsc.eventos

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {
    // Android Emulator -> host machine. For a physical device use http://<IP-DO-PC>:8080/api
    var authToken: String = ""
    private const val BASE_URL = "http://192.168.0.7:8080/api"
    fun get(path: String): JSONArray = request("GET", path, null) as JSONArray
    fun post(path: String, body: JSONObject): JSONObject = request("POST", path, body) as JSONObject
    fun patch(path: String): JSONObject = request("PATCH", path, JSONObject()) as JSONObject

    private fun request(method: String, path: String, body: JSONObject?): Any {
        val connection = URL("$BASE_URL$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            if (authToken.isNotBlank()) connection.setRequestProperty("Authorization", "Bearer $authToken")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) throw IllegalStateException("HTTP $code: $text")
            return if (text.trim().startsWith("[")) JSONArray(text) else JSONObject(if (text.isBlank()) "{}" else text)
        } finally { connection.disconnect() }
    }
}
