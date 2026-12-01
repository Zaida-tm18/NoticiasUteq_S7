package com.example.noticiasuteq_s7

import android.os.Bundle
import android.content.res.ColorStateList
import android.graphics.Color
import androidx.core.graphics.toColorInt
import android.view.View
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.noticiasuteq_s7.data.SupabaseManager
import com.example.noticiasuteq_s7.models.Noticia
import com.example.noticiasuteq_s7.utils.Enlace
import com.example.noticiasuteq_s7.utils.ajustarBarras
import com.example.noticiasuteq_s7.utils.Formato
import com.example.noticiasuteq_s7.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class ActNoticias : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_act_noticias)
        ajustarBarras()

        cargarNoticias()
    }

    private fun cargarNoticias() {
        lifecycleScope.launch {
            try {
                val noticias = SupabaseManager.client
                    .from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        order("id", Order.ASCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                val datos = noticias.map {
                    mapOf(
                        "categoria" to (it.categoria.orEmpty() to colorCategoria(it)),
                        "titulo" to it.titulo.orEmpty().trim(),
                        "imagen" to it.imagen.orEmpty(),
                        "fecha" to "Publicado el: ${Formato.fecha(it.fecha_publicacion)}",
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@ActNoticias,
                    datos,
                    R.layout.item_noticia,
                    arrayOf("categoria", "titulo", "imagen", "fecha", "url", "url"),
                    intArrayOf(R.id.txtCategoria, R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace, R.id.btnAbrir)
                )

                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
                        R.id.txtCategoria -> {
                            val (nombre, color) = data as Pair<*, *>
                            (view as TextView).text = nombre as String
                            // el círculo del encabezado usa el color de la categoría
                            (view.parent as View).findViewById<View>(R.id.circuloCategoria)
                                .backgroundTintList = ColorStateList.valueOf(color as Int)
                            true
                        }
                        R.id.imgPortada -> {
                            Glide.with(view)
                                .load(data as String)
                                .placeholder(R.color.verde_suave)
                                .error(R.drawable.logouteq)
                                .into(view as ImageView)
                            true
                        }
                        R.id.txtEnlace -> {
                            (view as TextView).text = data as String
                            Enlace.asignar(view, data)
                            true
                        }
                        R.id.btnAbrir -> {
                            Enlace.asignar(view, data as String)
                            true
                        }
                        else -> false
                    }
                }

                findViewById<ListView>(R.id.lvNoticias).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@ActNoticias, e)
            }
        }
    }

    // La categoría trae su color en datos_api.objCategoriaNotc.gtColorIdentf
    private fun colorCategoria(noticia: Noticia): Int {
        val categoria = noticia.datos_api?.get("objCategoriaNotc") as? JsonObject
        val hex = (categoria?.get("gtColorIdentf") as? JsonPrimitive)?.contentOrNull
        return try {
            hex?.toColorInt() ?: Color.DKGRAY
        } catch (e: IllegalArgumentException) {
            Color.DKGRAY
        }
    }
}