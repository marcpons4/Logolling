package com.marponlac.logolling.ui.components

/** La API envía LocalDateTime en ISO. Conservamos la hora local guardada en MySQL. */
internal fun fechaLocal(iso: String?): String {
    val partes = iso?.substringBefore('T')?.split('-') ?: return "Sin fecha"
    if (partes.size != 3) return "Sin fecha"
    val dia = partes.reversed().joinToString("/")
    val hora = iso.substringAfter('T', "").take(5)
    return "$dia $hora".trim()
}
