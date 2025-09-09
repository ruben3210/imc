package com.example.imc.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.imc.MainActivity
import com.example.imc.data.PreferencesManager
import com.example.imc.databinding.ActivityHomeBinding

class HomeActivity : ComponentActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PreferencesManager(this)

        // Si ya hay nombre, lo prellenamos
        binding.etName.setText(prefs.activeUser.orEmpty())

        binding.btnContinue.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etName.error = "Ingresa tu nombre"
                return@setOnClickListener
            }
            // Guardar nombre
            prefs.activeUser = name

            // Ir a calcular IMC
            startActivity(Intent(this, MainActivity::class.java))
            finish() // opcional: para que no vuelva a Home con back
        }

        // Acceso directo al historial si ya hay nombre
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}
