package com.example.encriptacioncesar

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class DecryptActivity : AppCompatActivity() {

    private lateinit var spinner: Spinner
    private lateinit var entradaDesplazamiento: EditText
    private lateinit var botonDesencriptar: Button
    private lateinit var textoDesencriptado: TextView
    private lateinit var textoOriginal: TextView
    private lateinit var estado: TextView

    private lateinit var botonRegresar: Button

    private val registros = ArrayList<Triple<String, String, String>>()
    private val frasesEncriptadas = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_decrypt)

        inicializar()
        cargarArchivo()
        configurarSpinner()
        cargarBotones()
    }

    private fun inicializar() {
        spinner = findViewById(R.id.spinnerFrases)
        entradaDesplazamiento = findViewById(R.id.etDesplazamiento)
        botonDesencriptar = findViewById(R.id.btnDesencriptar)

        textoDesencriptado = findViewById(R.id.tvFraseDesencriptada)
        textoOriginal = findViewById(R.id.tvFraseOriginal)
        estado = findViewById(R.id.tvEstado)
    }

    private fun cargarArchivo() {
        try {
            if (!fileList().contains("mensajes.txt")) return

            val archivo = openFileInput("mensajes.txt")
                .bufferedReader()
                .readText()

            // Corregido: Limpiar las listas antes de cargar para evitar duplicados si se vuelve a llamar
            registros.clear()
            frasesEncriptadas.clear()

            val lineas = archivo.split("\n")

            for (linea in lineas) {
                val partes = linea.split("|")

                if (partes.size >= 3) {
                    registros.add(Triple(partes[0], partes[1], partes[2]))
                    frasesEncriptadas.add(partes[2])
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun configurarSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            frasesEncriptadas
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun cargarBotones() {
        botonDesencriptar.setOnClickListener {
            if (frasesEncriptadas.isEmpty()) return@setOnClickListener

            val posicion = spinner.selectedItemPosition
            val registro = registros[posicion]

            val desplazamiento =
                entradaDesplazamiento.text.toString().toIntOrNull()

            if (desplazamiento == null || desplazamiento <= 0) {
                Toast.makeText(this, "No puede ser menor a 1", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val resultado =
                desencriptar(registro.third, desplazamiento)

            textoDesencriptado.text = "Texto desencriptado: " + resultado
            textoOriginal.text = "Texto original: "+registro.first

            if (resultado.trim() == registro.first.trim()) {
                estado.text = "Correcto"
                estado.setTextColor(android.graphics.Color.GREEN)
            } else {
                estado.text = "Incorrecto"
                estado.setTextColor(android.graphics.Color.RED)
            }
        }

        botonRegresar = findViewById(R.id.btnRegresar)

        botonRegresar.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun desencriptar(text: String, shift: Int): String {
        var resultado = ""
        val offset = ('Z' - 'A') + 1

        if (shift <= 0) {
            Toast.makeText(this, "Error no puede ser menor a 1", Toast.LENGTH_SHORT).show()
            return "Error"
        }

        for (i in 0 until text.length) {
            if (text[i] in 'A'..'Z' || text[i] in 'a'..'z') {

                val primerCaracterCodigo =
                    if (text[i] in 'A'..'Z') 'A'.toInt() else 'a'.toInt()

                val viejoCaraterCodigo = text[i].toInt()
                val viejoCaracterAlfabetico =
                    viejoCaraterCodigo - primerCaracterCodigo

                val nuevoCaracterAlfabetico =
                    ((viejoCaracterAlfabetico - shift) % offset + offset) % offset

                val nuevoCaracter =
                    (primerCaracterCodigo + nuevoCaracterAlfabetico).toChar()

                resultado += nuevoCaracter

            } else {
                resultado += text[i]
            }
        }

        return resultado
    }
}