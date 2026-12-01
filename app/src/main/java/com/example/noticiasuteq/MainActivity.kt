package com.example.noticiasuteq

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var seccion = Seccion.NOTICIAS
    private var carga: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        seccion = Seccion.entries.getOrNull(savedInstanceState?.getInt("seccion") ?: 0) ?: Seccion.NOTICIAS
        val tabs = findViewById<TabLayout>(R.id.tabs)
        Seccion.entries.forEach { tabs.addTab(tabs.newTab().setText(it.etiqueta), it == seccion) }
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                seccion = Seccion.entries[tab.position]
                cargar()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
        findViewById<View>(R.id.retry).setOnClickListener { cargar() }
        cargar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("seccion", seccion.ordinal)
        super.onSaveInstanceState(outState)
    }

    private fun cargar() {
        carga?.cancel()
        val lista = findViewById<ListView>(R.id.list)
        lista.adapter = null
        findViewById<View>(R.id.channel).isVisible = seccion != Seccion.NOTICIAS
        findViewById<View>(R.id.status).isVisible = false
        if (BuildConfig.SUPABASE_KEY.isEmpty() || !BuildConfig.SUPABASE_URL.startsWith("https://")) {
            mensaje(R.string.configuration, false)
            return
        }
        findViewById<View>(R.id.loading).isVisible = true
        val actual = seccion
        carga = lifecycleScope.launch {
            try {
                val resultado = Publicaciones.recientes(actual)
                findViewById<View>(R.id.loading).isVisible = false
                if (resultado.isEmpty()) mensaje(R.string.empty, true)
                else lista.adapter = PublicacionAdapter(actual, resultado, ::abrir)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje(R.string.load_error, true)
            }
        }
    }

    private fun mensaje(texto: Int, reintentar: Boolean) {
        findViewById<View>(R.id.loading).isVisible = false
        findViewById<View>(R.id.status).isVisible = true
        findViewById<TextView>(R.id.message).setText(texto)
        findViewById<View>(R.id.retry).isVisible = reintentar
    }

    private fun abrir(url: String) {
        val uri = Uri.parse(url)
        if (uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank()) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                return
            } catch (_: ActivityNotFoundException) {
                // El dispositivo no tiene una aplicación que abra este enlace.
            }
        }
        Toast.makeText(this, R.string.link_error, Toast.LENGTH_SHORT).show()
    }
}
