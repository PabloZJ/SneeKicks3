package com.example.sneekicks.ui.components

import java.text.NumberFormat
import java.util.Locale


fun formatPrice(price: Double): String {
    val locale = Locale.Builder().setLanguage("es").setRegion("CL").build()
    val format = NumberFormat.getCurrencyInstance(locale)
    return format.format(price)
}