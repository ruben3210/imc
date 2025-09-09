package com.example.imc.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.imc.data.local.room.entity.BmiRecord
import com.example.imc.databinding.ItemBmiRecordBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BmiRecordAdapter : RecyclerView.Adapter<BmiRecordAdapter.VH>() {

    private val items = mutableListOf<BmiRecord>()
    private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun submit(list: List<BmiRecord>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemBmiRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBmiRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        val date = sdf.format(Date(r.timestamp))
        val bmiTxt = String.format(Locale.US, "%.1f", r.bmi)
        val wTxt  = String.format(Locale.US, "%.1f", r.weightKg)
        val hTxt  = String.format(Locale.US, "%.2f", r.heightM)

        val coord = if (r.latitude != null && r.longitude != null) {
            val lat = String.format(Locale.US, "%.5f", r.latitude)
            val lon = String.format(Locale.US, "%.5f", r.longitude)
            " • $lat, $lon"
        } else {
            " • sin GPS"
        }

        holder.binding.tvLine.text =
            "$date • IMC $bmiTxt (${r.category}) • ${wTxt}kg / ${hTxt}m$coord"
    }

    override fun getItemCount() = items.size
}
