package com.uth.pm1examen10351

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var imgContacto: ImageView
    private lateinit var btnSeleccionarImagen: Button
    private lateinit var spPais: Spinner
    private lateinit var etNombre: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etNota: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnVerContactos: Button

    private lateinit var dbHelper: DBHelper

    private var imagenUriSeleccionada: String = ""

    private val paises = arrayOf(
        "Honduras (+504)",
        "Costa Rica (+506)",
        "Guatemala (+502)",
        "El Salvador (+503)"
    )

    private val seleccionarImagenLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                imagenUriSeleccionada = uri.toString()
                imgContacto.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgContacto = findViewById(R.id.imgContacto)
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen)
        spPais = findViewById(R.id.spPais)
        etNombre = findViewById(R.id.etNombre)
        etTelefono = findViewById(R.id.etTelefono)
        etNota = findViewById(R.id.etNota)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnVerContactos = findViewById(R.id.btnVerContactos)

        dbHelper = DBHelper(this)

        val adapterPais = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            paises
        )

        adapterPais.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spPais.adapter = adapterPais

        btnSeleccionarImagen.setOnClickListener {
            seleccionarImagenLauncher.launch(arrayOf("image/*"))
        }

        btnGuardar.setOnClickListener {
            guardarContacto()
        }

        btnVerContactos.setOnClickListener {
            val intent = Intent(this, ListaContactosActivity::class.java)
            startActivity(intent)
        }
    }

    private fun guardarContacto() {
        val paisSeleccionado = spPais.selectedItem.toString()
        val nombre = etNombre.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val nota = etNota.text.toString().trim()

        if (nombre.isEmpty()) {
            mostrarAlerta("Campo requerido", "Debe ingresar el nombre del contacto.")
            return
        }

        if (!nombre.matches(Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$"))) {
            mostrarAlerta("Nombre inválido", "El nombre solo debe contener letras y espacios.")
            return
        }

        if (telefono.isEmpty()) {
            mostrarAlerta("Campo requerido", "Debe ingresar el número de teléfono.")
            return
        }

        if (!telefono.matches(Regex("^[0-9]+$"))) {
            mostrarAlerta("Teléfono inválido", "El teléfono solo debe contener números.")
            return
        }

        if (telefono.length < 8) {
            mostrarAlerta("Teléfono inválido", "El teléfono debe tener al menos 8 dígitos.")
            return
        }

        if (nota.isEmpty()) {
            mostrarAlerta("Campo requerido", "Debe ingresar una nota para el contacto.")
            return
        }

        val pais = obtenerPais(paisSeleccionado)
        val codigoPais = obtenerCodigoPais(paisSeleccionado)

        val contacto = Contacto(
            id = 0,
            pais = pais,
            codigoPais = codigoPais,
            nombre = nombre,
            telefono = telefono,
            nota = nota,
            imagenUri = imagenUriSeleccionada
        )

        val resultado = dbHelper.insertarContacto(contacto)

        if (resultado) {
            mostrarAlerta("Éxito", "Contacto guardado correctamente.")
            limpiarCampos()
        } else {
            mostrarAlerta("Error", "No se pudo guardar el contacto.")
        }
    }

    private fun obtenerPais(texto: String): String {
        return when {
            texto.contains("Honduras") -> "Honduras"
            texto.contains("Costa Rica") -> "Costa Rica"
            texto.contains("Guatemala") -> "Guatemala"
            texto.contains("El Salvador") -> "El Salvador"
            else -> "Desconocido"
        }
    }

    private fun obtenerCodigoPais(texto: String): String {
        return when {
            texto.contains("+504") -> "+504"
            texto.contains("+506") -> "+506"
            texto.contains("+502") -> "+502"
            texto.contains("+503") -> "+503"
            else -> ""
        }
    }

    private fun limpiarCampos() {
        etNombre.text.clear()
        etTelefono.text.clear()
        etNota.text.clear()
        spPais.setSelection(0)
        imgContacto.setImageResource(R.mipmap.ic_launcher)
        imagenUriSeleccionada = ""
    }

    private fun mostrarAlerta(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}