package com.example.encriptacioncesar

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.OutputStreamWriter

class EncryptActivity : AppCompatActivity() {

    private lateinit var entradaMensaje: EditText
    private lateinit var entradaDesplazamiento: EditText
    private lateinit var botonEncriptar: Button
    private lateinit var textoResultado: TextView
    private lateinit var botonGuardar: Button
    private lateinit var botonRegresar: Button
    private var encryptedMessageGlobal = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_encrypt)
        cargarBotones()
    }

    private fun cargarBotones() {

        entradaMensaje = findViewById(R.id.etOriginalPhrase)
        entradaDesplazamiento = findViewById(R.id.etShiftEncrypt)
        textoResultado = findViewById(R.id.tvEncryptedResult)
        botonGuardar = findViewById(R.id.btnSave)
        botonRegresar = findViewById(R.id.btnRegresar)

        botonRegresar.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }


        botonGuardar.setOnClickListener {

            val mensaje = entradaMensaje.text.toString()
            val desplazamiento = entradaDesplazamiento.text.toString().toIntOrNull()

            if (mensaje.isEmpty() || desplazamiento == null || desplazamiento <= 0) {
                Toast.makeText(this, "Datos inválidos coloque un mensaje valido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            encryptedMessageGlobal = encriptar(mensaje, desplazamiento)
            textoResultado.text = encryptedMessageGlobal

            guardarArchivo()
        }
    }

    private fun guardarArchivo() {

        if (encryptedMessageGlobal.isEmpty()) {
            Toast.makeText(this, "Primero encripta un mensaje", Toast.LENGTH_SHORT).show()
            return
        }

        val linea =
            "${entradaMensaje.text}|${entradaDesplazamiento.text}|$encryptedMessageGlobal\n"

        openFileOutput("mensajes.txt", Context.MODE_APPEND)
            .write(linea.toByteArray())

        Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show()
    }

    private fun encriptar (text: String, shift: Int):String{
        var resultado = ""// Es la variable Inicializada
        val offset = ('Z'-'A') +1
        if (shift <= 0){
            Toast.makeText(this,"Error no puede ser menor a 1", Toast.LENGTH_SHORT).show()
            return "Error"
        }
        for (i in 0 until text.length){ //Me recorro en todo mi texto
            if (text[i] in 'A'..'Z'|| text[i] in 'a'..'z') {
                val primerCaracterCodigo = if(text[i]in 'A'..'Z')'A'.toInt() else 'a'.toInt() //Es para que mi letra sea un numero

                val viejoCaraterCodigo = text[i].toInt() //El numero para buscarlo
                val viejoCaracterAlfabetico = viejoCaraterCodigo - primerCaracterCodigo //encontramos la letra del carácter ASCII
                val nuevoCaracterAlfabetico = (viejoCaracterAlfabetico+shift)% offset //nuevo carácter en el alfabeto
                val nuevoCaracter = (primerCaracterCodigo + nuevoCaracterAlfabetico).toChar() //ahora se recorre en el alfabeto
                resultado += nuevoCaracter
            } else {
                resultado += text[i]
            }
        }
        return resultado //lo que regreso
    }
}