package com.example.noticiasuteq

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import com.bumptech.glide.Glide

class PublicacionAdapter(
    private val seccion: Seccion,
    private val publicaciones: List<Publicacion>,
    private val abrir: (String) -> Unit
) : BaseAdapter() {
    override fun getCount() = publicaciones.size
    override fun getItem(position: Int) = publicaciones[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val revista = seccion == Seccion.REVISTAS
        val layout = if (revista) R.layout.item_revista else R.layout.item_publicacion
        val fila = convertView ?: LayoutInflater.from(parent.context).inflate(layout, parent, false)
        val p = getItem(position)
        val ctx = parent.context
        val titulo = p.titulo ?: ctx.getString(R.string.no_title)
        fila.findViewById<TextView>(R.id.title).text = titulo
        fila.findViewById<TextView>(R.id.category)?.apply {
            text = p.categoria
            isVisible = p.categoria != null
        }
        fila.findViewById<TextView>(R.id.date).text = if (revista) {
            ctx.getString(R.string.edition, p.anio ?: "—", p.mes ?: "—")
        } else ctx.getString(R.string.published, p.fecha ?: "—")
        fila.findViewById<TextView>(R.id.link).apply {
            text = p.url
            isVisible = p.url != null
            paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
            setOnClickListener { p.url?.let(abrir) }
        }
        fila.findViewById<ImageView>(R.id.cover).apply {
            Glide.with(this).load(p.imagen).placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image).into(this)
            if (seccion == Seccion.VIDEOS && p.url != null) {
                contentDescription = ctx.getString(R.string.play, titulo)
                setOnClickListener { abrir(p.url) }
            } else {
                contentDescription = null
                setOnClickListener(null)
                isClickable = false
            }
        }
        return fila
    }
}
