package com.uth.pm1examen10351

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class LlamarActivity : AppCompatActivity() {

    private lateinit var btnAtrasLlamar: Button
    private lateinit var tvNumero: TextView
    private lateinit var btnRealizarLlamada: Button

    private var numero: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_llamar)

        btnAtrasLlamar = findViewById(R.id.btnAtrasLlamar)
        tvNumero = findViewById(R.id.tvNumero)
        btnRealizarLlamada = findViewById(R.id.btnRealizarLlamada)

        numero = intent.getStringExtra("numero") ?: ""
        val nombre = intent.getStringExtra("nombre") ?: "Contacto"

        tvNumero.text = "$nombre\n$numero"

        btnAtrasLlamar.setOnClickListener {
            finish()
        }

        btnRealizarLlamada.setOnClickListener {
            verificarPermisoYLlamar()
        }
    }

    private fun verificarPermisoYLlamar() {
        if (numero.isEmpty()) {
            mostrarAlerta("Error", "No hay número disponible para llamar.")
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                100
            )
        } else {
            realizarLlamada()
        }
    }

    private fun realizarLlamada() {
        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$numero")
        startActivity(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                realizarLlamada()
            } else {
                mostrarAlerta(
                    "Permiso denegado",
                    "Debe permitir llamadas para usar esta función."
                )
            }
        }
    }

    private fun mostrarAlerta(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}