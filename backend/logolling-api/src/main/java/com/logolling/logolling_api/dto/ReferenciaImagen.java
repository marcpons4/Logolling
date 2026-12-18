package com.logolling.logolling_api.dto;

import java.util.regex.Pattern;

/** Solo se publican rutas de la API para nombres asignados por el servidor. */
public final class ReferenciaImagen {
    private static final Pattern NOMBRE = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)");

    private ReferenciaImagen() {}

    public static boolean esNombre(String nombre) {
        return nombre != null && NOMBRE.matcher(nombre).matches();
    }

    public static String perfil(long id, String nombre) {
        return esNombre(nombre) ? "api/usuarios/" + id + "/foto/" + nombre : null;
    }

    public static String publicacion(long id, String nombre) {
        return esNombre(nombre) ? "api/publicaciones/" + id + "/imagen/" + nombre : null;
    }
}
