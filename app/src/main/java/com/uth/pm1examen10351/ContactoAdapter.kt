package com.uth.pm1examen10351

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class ContactoAdapter(
    private val context: Context,
    private val contactos: ArrayList<Contacto>
) : BaseAdapter() {

    override fun getCount(): Int {
        return contactos.size
    }

    override fun getItem(position: Int): Any {
        return contactos[position]
    }

    override fun getItemId(position: Int): Long {
        return contactos[position].id.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vista = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_contacto, parent, false)

        val imgItemContacto = vista.findViewById<ImageView>(R.id.imgItemContacto)
        val tvItemNombre = vista.findViewById<TextView>(R.id.tvItemNombre)
        val tvItemTelefono = vista.findViewById<TextView>(R.id.tvItemTelefono)
        val tvItemPais = vista.findViewById<TextView>(R.id.tvItemPais)

        val contacto = contactos[position]

        tvItemNombre.text = contacto.nombre
        tvItemTelefono.text = "${contacto.codigoPais} ${contacto.telefono}"
        tvItemPais.text = contacto.pais

        if (contacto.imagenUri.isNotEmpty()) {
            try {
                imgItemContacto.setImageURI(Uri.parse(contacto.imagenUri))
            } catch (e: Exception) {
                imgItemContacto.setImageResource(R.mipmap.ic_launcher)
            }
        } else {
            imgItemContacto.setImageResource(R.mipmap.ic_launcher)
        }

        return vista
    }
}