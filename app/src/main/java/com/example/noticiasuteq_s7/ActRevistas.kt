package com.example.noticiasuteq_s7

import android.graphics.Color
import android.os.Bundle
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
import com.example.noticiasuteq_s7.models.Revista
import com.example.noticiasuteq_s7.utils.Enlace
import com.example.noticiasuteq_s7.utils.ajustarBarras
import com.example.noticiasuteq_s7.utils.Formato
import com.example.noticiasuteq_s7.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ActRevistas : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_act_revistas)
        ajustarBarras()

        cargarRevistas()
    }

    private fun cargarRevistas() {
        lifecycleScope.launch {
            try {
                val revistas = SupabaseManager.client
                    .from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                val datos = revistas.map {
                    mapOf(
                        "titulo" to it.titulo.orEmpty(),
                        "imagen" to it.imagen.orEmpty(),
                        "periodo" to Formato.periodo(it.anio, it.mes),
                        "url" to it.url.orEmpty()
                    )
                }

                val adapter = SimpleAdapter(
                    this@ActRevistas,
                    datos,
                    R.layout.item_revista,
                    arrayOf("titulo", "imagen", "periodo", "url", "url"),
                    intArrayOf(R.id.txtTitulo, R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace, R.id.btnAbrir)
                )

                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when (view.id) {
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

                findViewById<ListView>(R.id.lvRevistas).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@ActRevistas, e)
            }
        }
    }
}