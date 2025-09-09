package com.example.imc

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.imc.data.PreferencesManager
import com.example.imc.data.local.room.AppDatabase
import com.example.imc.data.local.room.entity.BmiRecord
import com.example.imc.data.local.room.entity.User
import com.example.imc.databinding.ActivityMainBinding
import com.example.imc.domain.BmiCalculator
import com.example.imc.ui.HistoryActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PreferencesManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Datos pendientes mientras pedimos permiso
    private data class PendingSave(
        val user: String,
        val w: Float,
        val h: Float,
        val bmi: Float,
        val cat: String
    )
    private var pending: PendingSave? = null

    private val locationPermissionLauncher =
        registerForActivityResult(RequestPermission()) { _ ->
            val p = pending
            pending = null
            if (p != null) {
                val fineGranted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val coarseGranted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {
                    fetchLocationAndSave(p)   // OK: tenemos al menos COARSE
                } else {
                    saveRecord(p, latitude = null, longitude = null) // sin GPS
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = PreferencesManager(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Prefill (SharedPreferences)
        binding.etUser.setText(prefs.activeUser.orEmpty())
        if (prefs.lastWeight > 0f) binding.etWeight.setText(prefs.lastWeight.toString())
        if (prefs.lastHeight > 0f) binding.etHeight.setText(prefs.lastHeight.toString())

        // Calcular y guardar
        binding.btnCalcSave.setOnClickListener {
            val user = binding.etUser.text.toString().trim()
            val w = binding.etWeight.text.toString().toFloatOrNull() ?: 0f
            val h = binding.etHeight.text.toString().toFloatOrNull() ?: 0f

            if (user.isEmpty() || w <= 0f || h <= 0f) {
                toast("Completa usuario, peso y estatura válidos")
                return@setOnClickListener
            }

            val bmi = BmiCalculator.fromMetric(w, h)
            val cat = BmiCalculator.category(bmi)
            binding.tvResult.text = "IMC: $bmi  •  Categoría: $cat"

            // Persistimos últimos valores (prefs)
            prefs.activeUser = user
            prefs.lastWeight = w
            prefs.lastHeight = h

            val p = PendingSave(user, w, h, bmi, cat)

            // Permiso de ubicación (FINE o COARSE)
            val fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (fineGranted || coarseGranted) {
                fetchLocationAndSave(p)
            } else {
                pending = p
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        // Ver historial
        binding.btnHistory.setOnClickListener {
            val u = binding.etUser.text.toString().trim()
            startActivity(Intent(this, HistoryActivity::class.java).putExtra("username", u))
        }
    }

    /** Obtiene ubicación actual (o última conocida) y guarda el registro */
    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    @SuppressLint("MissingPermission") // ya verificamos el permiso antes de llamar
    private fun fetchLocationAndSave(p: PendingSave) {
        val hasFine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) { saveRecord(p, null, null); return }

        val cts = CancellationTokenSource()
        try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cts.token
            ).addOnSuccessListener { loc ->
                if (loc != null) {
                    saveRecord(p, loc.latitude, loc.longitude)
                } else {
                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { last ->
                            if (last != null) saveRecord(p, last.latitude, last.longitude)
                            else saveRecord(p, null, null)
                        }
                        .addOnFailureListener { saveRecord(p, null, null) }
                }
            }.addOnFailureListener {
                saveRecord(p, null, null)
            }
        } catch (_: SecurityException) {
            saveRecord(p, null, null)
        }
    }

    /** Inserta en Room el registro de IMC (con o sin lat/long) */
    private fun saveRecord(p: PendingSave, latitude: Double?, longitude: Double?) {
        val db = AppDatabase.getInstance(this)
        lifecycleScope.launch {
            // Asegúrate de que UserDao tenga upsert() o usa insert con onConflict = REPLACE
            db.userDao().upsert(User(p.user))
            db.bmiRecordDao().insert(
                BmiRecord(
                    username = p.user,
                    weightKg = p.w,
                    heightM = p.h,
                    bmi = p.bmi,
                    category = p.cat,
                    timestamp = System.currentTimeMillis(),
                    latitude = latitude,
                    longitude = longitude
                )
            )
            toast("Registro guardado" + if (latitude != null) " con GPS" else " sin GPS")
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
