package com.example.imc.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.imc.data.PreferencesManager
import com.example.imc.data.local.room.AppDatabase
import com.example.imc.data.local.room.entity.BmiRecord
import com.example.imc.databinding.ActivityHistoryBinding
import com.example.imc.ui.adapter.BmiRecordAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class HistoryActivity : ComponentActivity() {
    private lateinit var binding: ActivityHistoryBinding
    private val adapter = BmiRecordAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBack.setOnClickListener { finish() }


        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter


        val username = intent.getStringExtra("username")
            ?: PreferencesManager(this).activeUser
            ?: return

        val dao = AppDatabase.getInstance(this).bmiRecordDao()

        lifecycleScope.launch {
            dao.getByUser(username).collectLatest { list: List<BmiRecord> ->
                adapter.submit(list)
            }
        }
    }
}
