package com.example.ternakku.ui.util

import java.text.NumberFormat
import java.util.Locale

// 25000000 -> "Rp 25.000.000"
fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(harga)}"
}