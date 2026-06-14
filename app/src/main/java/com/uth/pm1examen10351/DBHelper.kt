package com.uth.pm1examen10351

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "contactos.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE contactos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pais TEXT NOT NULL,
                codigo_pais TEXT NOT NULL,
                nombre TEXT NOT NULL,
                telefono TEXT NOT NULL,
                nota TEXT NOT NULL,
                imagen_uri TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS contactos")
        onCreate(db)
    }

    fun insertarContacto(contacto: Contacto): Boolean {
        val db = writableDatabase
        val values = ContentValues()

        values.put("pais", contacto.pais)
        values.put("codigo_pais", contacto.codigoPais)
        values.put("nombre", contacto.nombre)
        values.put("telefono", contacto.telefono)
        values.put("nota", contacto.nota)
        values.put("imagen_uri", contacto.imagenUri)

        val resultado = db.insert("contactos", null, values)
        return resultado != -1L
    }

    fun obtenerContactos(): ArrayList<Contacto> {
        val lista = ArrayList<Contacto>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id, pais, codigo_pais, nombre, telefono, nota, imagen_uri FROM contactos ORDER BY id DESC",
            null
        )

        while (cursor.moveToNext()) {
            val contacto = Contacto(
                id = cursor.getInt(0),
                pais = cursor.getString(1),
                codigoPais = cursor.getString(2),
                nombre = cursor.getString(3),
                telefono = cursor.getString(4),
                nota = cursor.getString(5),
                imagenUri = cursor.getString(6) ?: ""
            )

            lista.add(contacto)
        }

        cursor.close()
        return lista
    }

    fun buscarContactos(texto: String): ArrayList<Contacto> {
        val lista = ArrayList<Contacto>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT id, pais, codigo_pais, nombre, telefono, nota, imagen_uri 
            FROM contactos 
            WHERE nombre LIKE ? OR telefono LIKE ? OR pais LIKE ?
            ORDER BY id DESC
            """.trimIndent(),
            arrayOf("%$texto%", "%$texto%", "%$texto%")
        )

        while (cursor.moveToNext()) {
            val contacto = Contacto(
                id = cursor.getInt(0),
                pais = cursor.getString(1),
                codigoPais = cursor.getString(2),
                nombre = cursor.getString(3),
                telefono = cursor.getString(4),
                nota = cursor.getString(5),
                imagenUri = cursor.getString(6) ?: ""
            )

            lista.add(contacto)
        }

        cursor.close()
        return lista
    }

    fun eliminarContacto(id: Int): Boolean {
        val db = writableDatabase

        val resultado = db.delete(
            "contactos",
            "id = ?",
            arrayOf(id.toString())
        )

        return resultado > 0
    }

    fun actualizarContacto(contacto: Contacto): Boolean {
        val db = writableDatabase
        val values = ContentValues()

        values.put("pais", contacto.pais)
        values.put("codigo_pais", contacto.codigoPais)
        values.put("nombre", contacto.nombre)
        values.put("telefono", contacto.telefono)
        values.put("nota", contacto.nota)
        values.put("imagen_uri", contacto.imagenUri)

        val resultado = db.update(
            "contactos",
            values,
            "id = ?",
            arrayOf(contacto.id.toString())
        )

        return resultado > 0
    }

    fun obtenerContactoPorId(id: Int): Contacto? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT id, pais, codigo_pais, nombre, telefono, nota, imagen_uri 
            FROM contactos 
            WHERE id = ?
            """.trimIndent(),
            arrayOf(id.toString())
        )

        var contacto: Contacto? = null

        if (cursor.moveToFirst()) {
            contacto = Contacto(
                id = cursor.getInt(0),
                pais = cursor.getString(1),
                codigoPais = cursor.getString(2),
                nombre = cursor.getString(3),
                telefono = cursor.getString(4),
                nota = cursor.getString(5),
                imagenUri = cursor.getString(6) ?: ""
            )
        }

        cursor.close()
        return contacto
    }
}