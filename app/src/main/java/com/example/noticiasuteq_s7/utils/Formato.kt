package com.example.noticiasuteq_s7.utils

object Formato {
    private val meses = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )

    // "2026-08-06T10:00:00" -> "6 de agosto, 2026"
    fun fecha(valor: String?): String {
        val partes = valor.orEmpty().take(10).split("-")
        if (partes.size != 3) return valor.orEmpty()
        val mes = partes[1].toIntOrNull()?.let { meses.getOrNull(it - 1) }
        val dia = partes[2].toIntOrNull()
        if (mes == null || dia == null) return valor.orEmpty()
        return "$dia de $mes, ${partes[0]}"
    }

    // (2026, 8) -> "Agosto 2026"
    fun periodo(anio: Int?, mes: Int?): String {
        val nombre = mes?.let { meses.getOrNull(it - 1) }?.replaceFirstChar { it.uppercase() }
        return listOfNotNull(nombre, anio?.toString()).joinToString(" ")
    }
}
