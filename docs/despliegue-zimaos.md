# Despliegue de la API en ZimaOS

El Compose arranca `logolling-api` en la red externa `logolling_net`, con 512 MB de límite y reinicio `unless-stopped`. La imagen compila con Maven y Java 21 y ejecuta el JAR como usuario sin privilegios. Spring valida el esquema de MySQL al arrancar.

Para el JAR y los tres volúmenes del despliegue actual, sigue la [guía de imágenes en ZimaOS](imagenes-zimaos.md).

## Preparar el host

Desde una terminal de ZimaOS, en una copia del proyecto con estos cambios:

```bash
cd backend/logolling-api
docker network inspect logolling_net --format '{{range .Containers}}{{println .Name}}{{end}}'
docker inspect logolling-mysql --format '{{json (index .NetworkSettings.Networks "logolling_net").Aliases}}'
ip -brief -4 addr show
ss -ltn 'sport = :8080'
```

Comprueba que MySQL aparece como miembro de la red, que su alias incluye `mysql` y que TCP 8080 está libre en la IP elegida. Si el alias disponible es `logolling-mysql`, usa ese nombre en `DB_HOST`. Elige `100.114.119.37` como `API_BIND_IP` solo si esa dirección aparece en las interfaces del host donde Docker publica el puerto.

La base `logolling` y las categorías deben existir. Usa el usuario `logolling` con sus credenciales en MySQL. Comprueba que la cuenta de la API tiene permisos para las lecturas y escrituras de sus operaciones, en particular SELECT e INSERT de mensajes y valoraciones y UPDATE de lecturas. El cambio de esquema se aplica por separado con una cuenta autorizada. Adminer sigue accesible desde la red privada en `http://100.114.119.37:8095`. El backend alcanza MySQL mediante el puerto 3306 dentro de la red Docker.

```bash
test -e .env || install -m 600 .env.example .env
chmod 600 .env
nano .env
```

Conserva las credenciales existentes. Si preparas un entorno nuevo, configura `DB_PASSWORD` con el valor ya asignado a la API. Si la IP está en el host, coloca `API_BIND_IP=100.114.119.37` y conserva `API_PORT=8080`. La plantilla enlaza a `127.0.0.1` hasta que elijas la IP. Si usas caracteres `$` en la contraseña, usa comillas simples en el `.env` de Compose para que no se interpreten como interpolación. `API_TIME_ZONE` controla la disponibilidad actual. El ejemplo y el Dockerfile mantienen las credenciales fuera del repositorio y de la imagen.

## Actualización manual de MySQL y adjuntos

1. Guarda una copia de seguridad de la base y de la carpeta de adjuntos si ya existe. Conserva la imagen anterior de la API para poder volver atrás. No recrees MySQL ni su volumen.
2. En Adminer selecciona la base `logolling` y comprueba la columna con `SHOW COLUMNS FROM mensajes LIKE 'imagen';`. Si falta, revisa y ejecuta **una sola vez** [001_mensajes_imagen.sql](../database/sql/001_mensajes_imagen.sql). Añade `imagen VARCHAR(64) NULL`. Si ya existe, verifica su tipo y longitud antes de continuar. No vuelvas a importar el esquema inicial en una base existente.
3. Comprueba que `valoraciones.id_servicio` sigue siendo clave primaria y que la puntuación admite 1 a 5. Para la versión con acuerdos, ejecuta la migración 002 tras la comprobación de duplicados. Consulta la [guía de actualización y reversión](acuerdos-y-perfiles.md). Hibernate sigue en modo `validate` y el backend no ejecuta migraciones.
4. En el `.env` privado conserva el `JWT_SECRET` Base64 de main (al menos 32 bytes decodificados) y la duración de sesión acordada en `JWT_EXPIRATION_MS`. Si no se define la duración, se usa una hora. No copies el secreto a Android. La app solo recibe tokens de usuario.
5. Elige una ruta persistente privada del host y define `CHAT_IMAGES_HOST` en `.env`. Para un entorno nuevo, el siguiente ejemplo coincide con la plantilla. En un entorno existente, conserva el origen de los adjuntos o cópialos siguiendo la [guía de imágenes en ZimaOS](imagenes-zimaos.md).

```bash
sudo install -d -o 10001 -g 10001 -m 0750 /DATA/AppData/logolling-api/imagenes
```

Compose monta esa carpeta en `/app/datos/chat` solo en el contenedor de la API. No la publiques como directorio web. MySQL conserva únicamente nombres UUID con extensión. Los adjuntos son JPEG o PNG de hasta 5 MiB, 20 millones de píxeles y 8192 píxeles por lado. Si hay proxy, admite peticiones multipart de 6 MiB. Incluye carpeta y base de datos en la misma estrategia de copias.

## Arrancar y verificar

```bash
docker compose config --quiet
docker compose up -d --no-deps --build api
docker compose ps
docker compose logs --tail=100 api
docker compose logs -f api
```

Desde otro equipo unido a la misma tailnet, verifica el alcance permitido por sus reglas:

```bash
curl -fsS --connect-timeout 5 http://100.114.119.37:8080/api/tipos-servicio
curl -fsS --connect-timeout 5 'http://100.114.119.37:8080/api/publicaciones?pagina=0'
curl -sS -o /dev/null -w '%{http_code}\n' http://100.114.119.37:8080/api/conversaciones
```

La última comprobación debe devolver 401 sin token. Con dos cuentas de prueba, comprueba la bandeja, envía una imagen y consulta el adjunto desde la otra cuenta. Un tercero debe recibir 403. Tras recrear solo la API, comprueba que la imagen anterior sigue disponible. Si es necesario volver a la imagen anterior, conserva la columna nullable y los archivos.

Las categorías deben coincidir con Adminer y el listado puede estar vacío si la base aún no tiene publicaciones activas. Si Spring falla al arrancar, consulta los logs de `api` y comprueba el alias de MySQL, la contraseña, los permisos del usuario y que se cargó el esquema original. Conserva el acceso dentro de la tailnet y mantén el puerto MySQL interno a Docker.

## Si Tailscale vive en otro contenedor

Compara las direcciones obtenidas en el host con `docker exec NOMBRE_TAILSCALE tailscale ip -4` y revisa el modo con `docker inspect NOMBRE_TAILSCALE --format '{{.HostConfig.NetworkMode}}'`. Si `100.114.119.37` existe solo en el espacio de red del contenedor, enlazar el puerto del host a esa IP no funcionará. Comprueba también si Tailscale usa una interfaz TUN o modo userspace.

Usa el proxy privado del nodo Tailscale existente para alcanzar la API. Si el daemon comparte red con el host, puedes mantener el puerto en loopback y configurar Tailscale Serve hacia `http://127.0.0.1:8080`. Si tiene un espacio de red separado, configura el proxy dentro de ese espacio y verifica que puede alcanzar su destino privado, por ejemplo `http://logolling-api:8080` si ambos contenedores comparten `logolling_net` y el proxy admite ese destino. Comprueba el acceso desde otro dispositivo de la tailnet y configura Android con la URL realmente publicada si difiere del valor predeterminado. [Tailscale Serve con Docker](https://tailscale.com/docs/solutions/host-private-server-docker), [red userspace](https://tailscale.com/docs/concepts/userspace-networking).

## Spring Boot fuera de Docker

Para desarrollo local, ejecuta desde `backend/logolling-api` con un MySQL de desarrollo y define `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` y `CHAT_IMAGES_DIR` en el entorno. En ejecución local la carpeta predeterminada es `./datos/chat`. En ejecución directa Spring también admite un `.env` con sintaxis Java Properties en ese directorio. En una base vacía aislada, el esquema de instalación actualizado ya incorpora las migraciones 001, 002 y 003.

```bash
./mvnw spring-boot:run
```

Hibernate usa `ddl-auto=validate` y detecta diferencias con el esquema sin generar DDL. El despliegue remoto se confirma ejecutando los comandos de verificación desde la tailnet.

## JAR verificable

Desde `backend/logolling-api` ejecuta `bash mvnw clean verify`. El JAR ejecutable se genera en `target/`. Usa las variables del apartado anterior si lo arrancas con `java -jar`. Tras autenticarte, comprueba también que `GET /api/usuarios/me` devuelve tu identidad.

## Comprobación de la versión desplegada

El 17 de diciembre de 2026 la dirección de desarrollo respondió con diez categorías y una página de publicaciones en formato JSON. La petición sin JWT a `/api/usuarios/me` devolvió 404. Tras actualizar el contenedor, comprueba que esa misma petición devuelve 401 y que el login con una cuenta de prueba permite consultar el perfil. Desde Android, guarda una franja semanal, un favorito y una valoración con cuentas de prueba y comprueba su persistencia al volver a entrar.

## Migración 003 en Adminer

1. Exporta una copia de la base de datos desde Adminer y conserva el JAR que está en uso. Detén la API durante la copia de las categorías para que no se creen ni editen publicaciones en paralelo.
2. En la base de datos `logolling`, abre **Comando SQL** y ejecuta el paso 1 de [003_publicaciones_categorias.sql](../database/sql/003_publicaciones_categorias.sql). Comprueba que `categorias_sin_copiar` devuelve `0`. Si la copia se interrumpió antes del ALTER, puedes repetir este primer paso.
3. Ejecuta el paso 2 por separado. MySQL confirma los cambios de estructura de forma independiente. Comprueba con `SHOW CREATE TABLE publicaciones_tipos_servicio` que existe la clave primaria compuesta y que el catálogo conserva las categorías anteriores antes de volver a abrir el servicio.
4. Arranca la nueva versión de Spring Boot después de aplicar el paso 2. En una instalación vacía usa el esquema [Logolling.sql](../database/sql/Logolling.sql), que ya incluye la tabla intermedia. Las instalaciones existentes que están al día solo requieren la 003.
