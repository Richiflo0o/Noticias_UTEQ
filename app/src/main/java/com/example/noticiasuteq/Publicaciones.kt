package com.example.noticiasuteq

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

enum class Seccion(val etiqueta: Int, val tabla: String, val columnas: String) {
    NOTICIAS(R.string.news, "noticias", "titulo,categoria,fecha_publicacion,imagen,url"),
    VIDEOS(R.string.videos, "videos_youtube", "titulo,fecha_publicacion,imagen,url"),
    REVISTAS(R.string.magazines, "revistas", "titulo,anio,mes,imagen,url")
}

data class Publicacion(
    val titulo: String?, val categoria: String?, val fecha: String?,
    val anio: String?, val mes: String?, val imagen: String?, val url: String?
)

object Publicaciones {
    private val cliente by lazy {
        createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY) {
            install(Postgrest)
        }
    }

    suspend fun recientes(seccion: Seccion): List<Publicacion> {
        val filas = cliente.from(seccion.tabla).select(Columns.raw(seccion.columnas)) {
            if (seccion == Seccion.REVISTAS) {
                order("anio", Order.DESCENDING)
                order("mes", Order.DESCENDING)
            } else {
                order("fecha_publicacion", Order.DESCENDING)
            }
            order("id", Order.DESCENDING)
            limit(10)
        }.decodeList<JsonObject>()
        return filas.map {
            Publicacion(it.texto("titulo"), it.texto("categoria"), it.texto("fecha_publicacion"),
                it.texto("anio"), it.texto("mes"), it.texto("imagen"), it.texto("url"))
        }
    }

    private fun JsonObject.texto(campo: String) =
        get(campo)?.jsonPrimitive?.contentOrNull?.trim()?.ifEmpty { null }
}
