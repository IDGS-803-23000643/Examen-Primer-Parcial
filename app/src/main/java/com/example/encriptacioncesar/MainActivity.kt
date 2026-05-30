package com.example.encriptacioncesar

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnGoToEncrypt = findViewById<Button>(R.id.btnGoToEncrypt)
        val btnGoToDecrypt = findViewById<Button>(R.id.btnGoToDecrypt)

        btnGoToEncrypt.setOnClickListener {
            val intent = Intent(this, EncryptActivity::class.java)
            startActivity(intent)
        }

        btnGoToDecrypt.setOnClickListener {
            val intent = Intent(this, DecryptActivity::class.java)
            startActivity(intent)
        }
    }
}