package com.example.imc.domain

object BmiCalculator {
    fun fromMetric(weightKg: Float, heightM: Float): Float {
        if (heightM <= 0f) return 0f
        val bmi = weightKg / (heightM * heightM)
        return (kotlin.math.round(bmi * 10f)) / 10f  // 1 decimal
    }

    fun category(bmi: Float): String = when {
        bmi == 0f   -> "N/A"
        bmi < 18.5f -> "Bajo peso"
        bmi < 25f   -> "Normal"
        bmi < 30f   -> "Sobrepeso"
        else        -> "Obesidad"
    }
}
