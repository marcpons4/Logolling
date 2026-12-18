package com.marponlac.logolling.data.model

// Las categorías Unicode coinciden con la comprobación de Spring Boot.
internal class ClaveNueva(clave: String) {
    val longitud = clave.length in 8..100
    val mayuscula = MAYUSCULA.containsMatchIn(clave)
    val numero = NUMERO.containsMatchIn(clave)
    val especial = ESPECIAL.containsMatchIn(clave)
    val valida get() = longitud && mayuscula && numero && especial

    private companion object {
        val MAYUSCULA = Regex("""\p{Lu}""")
        val NUMERO = Regex("""\p{Nd}""")
        val ESPECIAL = Regex("""[\p{P}\p{S}]""")
    }
}
