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
| GET | `/api/publicaciones` | Página de publicaciones activas, ordenada por ID descendente. |
| GET | `/api/publicaciones/{id}` | Una publicación activa. |
| GET | `/api/publicaciones/{id}/disponibilidad` | Estado actual del autor de una publicación activa. |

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

Empieza en `viewmodel/CatalogoViewModel.kt` y `data/model/Publicacion.kt`. Cuando tengas Inicio y Buscar en navegación, crea una instancia por destino. Si los alojas bajo el mismo propietario de ViewModels, usa claves distintas para que Buscar pueda filtrar sin cambiar Inicio.

```kotlin
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marponlac.logolling.viewmodel.CatalogoViewModel

val viewModel: CatalogoViewModel = viewModel(
    key = "buscar", factory = CatalogoViewModel.Factory
)
val estado by viewModel.estado.collectAsStateWithLifecycle()

// Pasa estado.publicaciones a LazyColumn y estado.categorias a LazyRow.
// onValueChange = viewModel::buscarPublicaciones
// onClick = { viewModel.seleccionarCategoria(categoria.id) }
// viewModel.seleccionarCategoria(null) vuelve a mostrar todas las categorías.
```

La primera carga es automática. Usa `cargando`, `error` y `sinResultados` para el listado, y `cargandoCategorias` y `errorCategorias` para categorías. Al acercarte al final, llama a `cargarSiguientePagina()` si `haySiguiente`. Usa `cargandoSiguiente` para indicar el progreso. Puedes volver a llamar a esa función tras un error de paginación o usar `recargar()` para volver a la primera página. Las búsquedas esperan 300 ms y cancelan la consulta anterior. El repositorio también permite recuperar el detalle por ID.

## Integración con el equipo

- El login de `Lucia` todavía tiene pendiente conectar la autenticación. La rama `markydev` tiene una entidad `Usuarios` sin integrar en `Alex`. Al incorporarla, mapea `id_usuario` como `Long` para coincidir con el `BIGINT` y conserva el flujo de hash seguro acordado por el equipo, con BCrypt o Argon2.
- `FavoritoService` ya prepara listado, comprobación, alta idempotente y baja con la clave usuario–publicación. Cuando entre la autenticación, el controlador debe extraer el ID del principal autenticado. Las rutas previstas son `GET /api/favoritos`, `POST /api/favoritos/{idPublicacion}` y `DELETE /api/favoritos/{idPublicacion}`. Define sus DTO y códigos 401/403 con el contrato de autenticación del equipo.
- Con las rutas autenticadas disponibles, conecta un repositorio Kotlin de favoritos con un único estado para la sesión, observado desde Inicio, Buscar y Favoritos. `CatalogoViewModel` cubre Inicio y Buscar. Favoritos sigue pendiente del servicio remoto autenticado.
- Revisa `application.properties` al integrar `markydev`, porque ambas ramas editan la conexión. `Lucia` y `Julian` trabajan sobre la estructura Android anterior y pueden requerir mover sus cambios a `android/app` al integrarlos.

## Pruebas

```bash
cd backend/logolling-api
./mvnw clean verify
```

Las pruebas Java usan JUnit 5, Mockito y MockMvc. Con Docker, Testcontainers levanta un MySQL 8.4 aislado, importa `database/sql/Logolling.sql` y prueba el recorrido con Hibernate en modo `validate`. Sin Docker se omite esa prueba de integración y se ejecutan las pruebas de controlador y servicio. Las pruebas no dependen de ZimaOS.

```bash
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

Las pruebas Kotlin usan JUnit, MockWebServer y el planificador de corrutinas de pruebas. Cubren contrato JSON, errores, filtros, carga, resultados vacíos, cancelación y paginación.
