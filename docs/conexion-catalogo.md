# Catálogo de Logolling

MySQL → Hibernate → repositorio Java → servicio → controlador REST → JSON → Retrofit → repositorio Kotlin → ViewModel → Compose.

## Estructura

| Carpeta | Responsabilidad |
| --- | --- |
| `database/sql` | Esquema original de MySQL, con claves y restricciones. |
| `backend/logolling-api` | Proyecto Maven existente, configuración de Spring Boot y despliegue. |
| `entity` y `repository` | Mapeo JPA de tipos de servicio, publicaciones, favoritos y disponibilidad semanal. Consultas y filtros en MySQL. |
| `service`, `dto`, `controller` | Operaciones de catálogo, validación, contrato JSON y rutas HTTP. |
| `config` y `exception` | Zona horaria e informes de error de la API. |
| `android/app/src/main/java/com/marponlac/logolling/data` | Modelos Kotlin, DTO, cliente Retrofit y repositorio de catálogo. |
| `android/app/src/main/java/com/marponlac/logolling/viewmodel` | Estado inmutable y acciones de pantallas. |
| `android/app/src/main/java/com/marponlac/logolling/ui` | Aquí puedes añadir tus pantallas y componentes Compose. |

## API

| Método | Ruta | Respuesta |
| --- | --- | --- |
| GET | `/api/tipos-servicio` | Array de categorías ordenado por nombre. |
| GET | `/api/publicaciones?pagina=0` | Página de publicaciones activas, ordenada por ID descendente. |
| GET | `/api/publicaciones/{id}` | Una publicación activa. |
| GET | `/api/publicaciones/{id}/disponibilidad` | Estado actual del autor de una publicación activa. |

El cliente del catálogo siempre envía `pagina`. Una petición autenticada sin parámetros mantiene el array de publicaciones de main. La respuesta pública sin parámetros sigue paginada. Las categorías incluyen también `idTipoServicio` y el detalle incluye los identificadores de main.

Los cuatro parámetros de listado se pueden combinar. `texto` busca un fragmento literal sin distinguir mayúsculas en título y descripción, con un máximo de 200 caracteres no blancos tras recortar los extremos. `categoria` acepta un ID positivo. `pagina` empieza en 0. `limite` empieza en 20 y admite de 1 a 100. Una consulta sin coincidencias devuelve una página vacía con HTTP 200.

```text
GET /api/publicaciones?texto=java&categoria=3&pagina=0&limite=20
```

Categoría devuelta por `/api/tipos-servicio` como elemento del array:

```json
{"id":3,"nombre":"Tecnología","icono":"tecnologia"}
```

Ejemplo de página:

```json
{
  "elementos": [{
    "id": 8000000000,
    "idUsuario": 2,
    "tipoServicio": {"id": 3, "nombre": "Tecnología", "icono": "tecnologia"},
    "titulo": "Clases de Java",
    "descripcion": "Puedo ayudarte a programar",
    "imagen": null,
    "modalidad": "PRESENCIAL",
    "ubicacion": "Valencia",
    "estado": "ACTIVA"
  }],
  "pagina": 0,
  "haySiguiente": false
}
```

La ruta de detalle devuelve directamente el objeto de publicación. La respuesta de disponibilidad es independiente y tiene esta forma:

```json
{"diaSemana":1,"hora":"17:00","zonaHoraria":"Europe/Madrid","estado":"PREGUNTAR"}
```

Las franjas empiezan en la hora en punto y la semana en lunes (día 1). Spring usa `API_TIME_ZONE`, con `Europe/Madrid` como zona inicial. Una franja ausente se interpreta como `NO_DISPONIBLE`. Desde Kotlin puedes llamar a `CatalogoRepository.obtenerDisponibilidad(idPublicacion)` para una publicación seleccionada. El estado de la publicación pertenece a otro enum. Para calcular distancia habrá que acordar la procedencia de las coordenadas y cómo almacenarlas. `ubicacion` contiene texto.

Los errores devuelven un objeto como `{"estado":400,"mensaje":"Parámetros de la petición incorrectos"}`. Un ID inexistente o una publicación que dejó de estar activa devuelve 404. La API registra los errores internos en el servidor y devuelve un mensaje genérico con 500.

## Android y Compose

Abre la carpeta `android/` en Android Studio. Usa el SDK indicado por Gradle y configura `ANDROID_HOME` o `android/local.properties` si el IDE aún no ha guardado la ruta. El cliente Retrofit usa `BuildConfig.API_URL`, Gson y OkHttp. La compilación debug permite HTTP y usa por defecto `http://100.114.119.37:8080/`. Para cambiar la dirección:

```bash
./gradlew :app:assembleDebug -PlogollingApiUrl=http://100.114.119.37:8080/
```

Para release configura un servidor HTTPS con `-PlogollingApiUrlRelease=https://tu-servidor/`. Si omites la propiedad, la compilación lleva una URL de marcador reservada e inutilizable. En Android 17, prueba con la VPN de Tailscale activa. Si configuras una IP de una LAN Wi-Fi o Ethernet para pruebas, Android puede requerir el permiso de red local. [Permiso ACCESS_LOCAL_NETWORK](https://developer.android.com/reference/android/Manifest.permission#ACCESS_LOCAL_NETWORK).

Inicio, Buscar y Favoritos comparten un `CatalogoViewModel` por sesión. Los filtros y las listas conservan el comportamiento de Alex. Las búsquedas esperan 300 ms y cancelan la consulta anterior. El repositorio también permite recuperar el detalle por ID.

## Integración con el equipo

Consulta [sesión, contratos y navegación](../android/INTEGRACION_MAIN.md). El catálogo usa las entidades comunes de main y mantiene los DTO de lectura necesarios para Android.

## Pruebas

```bash
cd backend/logolling-api
./mvnw clean verify
```

Las pruebas Java usan JUnit 5, Mockito y MockMvc. Con Docker, Testcontainers levanta un MySQL 8.4 aislado, importa `database/sql/Logolling.sql`, aplica `001_mensajes_imagen.sql` y prueba el recorrido con Hibernate en modo `validate`. Sin Docker se omite esa prueba de integración y se ejecutan las pruebas de controlador, servicio e integración con H2 y JWT. Las pruebas no dependen de ZimaOS.

```bash
cd android
./gradlew :app:test :app:assembleDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest
```

Las pruebas Kotlin usan JUnit, MockWebServer y el planificador de corrutinas de pruebas. Cubren contrato JSON, errores, filtros, carga, resultados vacíos, cancelación y paginación.
