package com.uth.pm1examen10351

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class ListaContactosActivity : AppCompatActivity() {

    private lateinit var btnAtras: Button
    private lateinit var etBuscar: EditText
    private lateinit var listContactos: ListView
    private lateinit var btnLlamar: Button
    private lateinit var btnCompartir: Button
    private lateinit var btnVerImagen: Button
    private lateinit var btnActualizar: Button
    private lateinit var btnEliminar: Button

    private lateinit var dbHelper: DBHelper
    private var listaContactos = ArrayList<Contacto>()
    private var contactoSeleccionado: Contacto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_contactos)

        btnAtras = findViewById(R.id.btnAtras)
        etBuscar = findViewById(R.id.etBuscar)
        listContactos = findViewById(R.id.listContactos)
        btnLlamar = findViewById(R.id.btnLlamar)
        btnCompartir = findViewById(R.id.btnCompartir)
        btnVerImagen = findViewById(R.id.btnVerImagen)
        btnActualizar = findViewById(R.id.btnActualizar)
        btnEliminar = findViewById(R.id.btnEliminar)

        dbHelper = DBHelper(this)

        cargarContactos()

        btnAtras.setOnClickListener {
            finish()
        }

        listContactos.setOnItemClickListener { _, _, position, _ ->
            contactoSeleccionado = listaContactos[position]

            mostrarAlerta(
                "Contacto seleccionado",
                "Seleccionaste a ${contactoSeleccionado!!.nombre}"
            )
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                buscarContactos(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnLlamar.setOnClickListener {
            llamarContacto()
        }

        btnCompartir.setOnClickListener {
            compartirContacto()
        }

        btnVerImagen.setOnClickListener {
            verImagenContacto()
        }

        btnActualizar.setOnClickListener {
            mostrarDialogoActualizar()
        }

        btnEliminar.setOnClickListener {
            eliminarContacto()
        }
    }

    private fun cargarContactos() {
        listaContactos = dbHelper.obtenerContactos()

        val adapter = ContactoAdapter(this, listaContactos)
        listContactos.adapter = adapter
    }

    private fun buscarContactos(texto: String) {
        listaContactos = if (texto.isEmpty()) {
            dbHelper.obtenerContactos()
        } else {
            dbHelper.buscarContactos(texto)
        }

        val adapter = ContactoAdapter(this, listaContactos)
        listContactos.adapter = adapter
    }

    private fun llamarContacto() {
        val contacto = contactoSeleccionado

        if (contacto == null) {
            mostrarAlerta("Aviso", "Seleccione un contacto primero.")
            return
        }

        val intent = Intent(this, LlamarActivity::class.java)
        intent.putExtra("numero", contacto.codigoPais + contacto.telefono)
        intent.putExtra("nombre", contacto.nombre)
        startActivity(intent)
    }

    private fun compartirContacto() {
        val contacto = contactoSeleccionado

        if (contacto == null) {
            mostrarAlerta("Aviso", "Seleccione un contacto primero.")
            return
        }

        val texto = """
            Contacto: ${contacto.nombre}
            País: ${contacto.pais}
            Teléfono: ${contacto.codigoPais} ${contacto.telefono}
            Nota: ${contacto.nota}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, texto)

        startActivity(Intent.createChooser(intent, "Compartir contacto"))
    }

    private fun verImagenContacto() {
        val contacto = contactoSeleccionado

        if (contacto == null) {
            mostrarAlerta("Aviso", "Seleccione un contacto primero.")
            return
        }

        val imageView = ImageView(this)
        imageView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            600
        )
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP

        if (contacto.imagenUri.isNotEmpty()) {
            imageView.setImageURI(Uri.parse(contacto.imagenUri))
        } else {
            imageView.setImageResource(R.mipmap.ic_launcher)
        }

        AlertDialog.Builder(this)
            .setTitle("Imagen de ${contacto.nombre}")
            .setView(imageView)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun mostrarDialogoActualizar() {
        val contacto = contactoSeleccionado

        if (contacto == null) {
            mostrarAlerta("Aviso", "Seleccione un contacto primero.")
            return
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 10)

        val etNombreNuevo = EditText(this)
        etNombreNuevo.hint = "Nombre"
        etNombreNuevo.setText(contacto.nombre)

        val etTelefonoNuevo = EditText(this)
        etTelefonoNuevo.hint = "Teléfono"
        etTelefonoNuevo.setText(contacto.telefono)

        val etNotaNueva = EditText(this)
        etNotaNueva.hint = "Nota"
        etNotaNueva.setText(contacto.nota)

        layout.addView(etNombreNuevo)
        layout.addView(etTelefonoNuevo)
        layout.addView(etNotaNueva)

        AlertDialog.Builder(this)
            .setTitle("Actualizar contacto")
            .setView(layout)
            .setPositiveButton("Actualizar") { _, _ ->

                val nombre = etNombreNuevo.text.toString().trim()
                val telefono = etTelefonoNuevo.text.toString().trim()
                val nota = etNotaNueva.text.toString().trim()

                if (nombre.isEmpty() || telefono.isEmpty() || nota.isEmpty()) {
                    mostrarAlerta("Error", "No debe dejar campos vacíos.")
                    return@setPositiveButton
                }

                if (!nombre.matches(Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$"))) {
                    mostrarAlerta("Error", "El nombre solo debe contener letras.")
                    return@setPositiveButton
                }

                if (!telefono.matches(Regex("^[0-9]+$"))) {
                    mostrarAlerta("Error", "El teléfono solo debe contener números.")
                    return@setPositiveButton
                }

                val contactoActualizado = Contacto(
                    id = contacto.id,
                    pais = contacto.pais,
                    codigoPais = contacto.codigoPais,
                    nombre = nombre,
                    telefono = telefono,
                    nota = nota,
                    imagenUri = contacto.imagenUri
                )

                val resultado = dbHelper.actualizarContacto(contactoActualizado)

                if (resultado) {
                    mostrarAlerta("Éxito", "Contacto actualizado correctamente.")
                    contactoSeleccionado = contactoActualizado
                    cargarContactos()
                } else {
                    mostrarAlerta("Error", "No se pudo actualizar el contacto.")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarContacto() {
        val contacto = contactoSeleccionado

        if (contacto == null) {
            mostrarAlerta("Aviso", "Seleccione un contacto primero.")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Eliminar contacto")
            .setMessage("¿Desea eliminar a ${contacto.nombre}?")
            .setPositiveButton("Sí") { _, _ ->
                val resultado = dbHelper.eliminarContacto(contacto.id)

                if (resultado) {
                    mostrarAlerta("Éxito", "Contacto eliminado correctamente.")
                    contactoSeleccionado = null
                    cargarContactos()
                } else {
                    mostrarAlerta("Error", "No se pudo eliminar el contacto.")
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun mostrarAlerta(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}