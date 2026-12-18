# Imágenes de Logolling en ZimaOS

La API guarda JPEG y PNG de hasta 5 MiB. El límite es de 8192 píxeles por lado y 20 millones de píxeles en total. MySQL conserva solo el nombre UUID y su extensión. Android usa rutas de la API con el JWT de la sesión. Las fotos y los adjuntos quedan fuera de los recursos públicos del servidor. [Photo Picker de Android](https://developer.android.com/training/data-storage/shared/photo-picker).

| Uso | Carpeta de ZimaOS | Ruta en el contenedor |
|---|---|---|
| Perfil | `/DATA/AppData/logolling-api/imagenes-perfil` | `/app/datos/perfiles` |
| Publicación | `/DATA/AppData/logolling-api/imagenes-publicaciones` | `/app/datos/publicaciones` |
| Chat | `/DATA/AppData/logolling-api/imagenes` | `/app/datos/chat` |

Los montajes persistentes son de tipo bind. La API elimina las imágenes sustituidas después de confirmar el cambio en MySQL. Un proceso diario limpia los archivos con nombre UUID que llevan más de 24 horas sin referencia. Las publicaciones eliminadas lógicamente conservan su referencia. [Montajes bind de Docker](https://docs.docker.com/engine/storage/bind-mounts/).

## 1. Compilar y dejar el JAR en ZimaOS

Desde el terminal de tu equipo:

```bash
cd ~/AndroidStudioProjects/Logolling/backend/logolling-api
```

```bash
bash mvnw clean verify
```

```bash
sha256sum target/logolling-api-0.0.1-SNAPSHOT.jar
```

```bash
read -r -p 'Usuario SSH de ZimaOS: ' ZIMA_USUARIO
```

```bash
scp target/logolling-api-0.0.1-SNAPSHOT.jar "${ZIMA_USUARIO}@100.114.119.37:logolling-api.jar.nuevo"
```

Si tu ZimaOS carece de SSH, copia el mismo archivo a tu carpeta personal con el gestor de archivos. A continuación usa el terminal de ZimaOS con ese mismo usuario. Comprueba el hash y compáralo con el del equipo.

```bash
sha256sum "$HOME/logolling-api.jar.nuevo"
```

## 2. Identificar y proteger el almacenamiento existente

Exporta la base desde Adminer y conserva una copia del JAR y de las carpetas de imágenes con la API detenida. Esta mejora utiliza las columnas `usuarios.foto_perfil`, `publicaciones.imagen` y `mensajes.imagen`. Si aún está pendiente la migración 003 del catálogo, aplícala siguiendo [la guía de Adminer](despliegue-zimaos.md#migración-003-en-adminer).

Ejecuta cada bloque en el mismo terminal de ZimaOS. La variable `API_DIR` apunta al directorio de datos descrito para este despliegue.

```bash
API_DIR=/DATA/AppData/logolling-api
```

```bash
docker inspect logolling-api --format '{{range .Mounts}}{{println .Source " -> " .Destination}}{{end}}'
```

```bash
docker inspect logolling-api --format '{{index .Config.Labels "com.docker.compose.project.working_dir"}}'
```

```bash
docker inspect logolling-api --format '{{index .Config.Labels "com.docker.compose.service"}}'
```

```bash
docker inspect logolling-api --format '{{range .Config.Env}}{{println .}}{{end}}' | sed -n '/^CHAT_IMAGES_DIR=/p'
```

Usa el directorio de trabajo de Compose que mostró Docker. Los comandos siguientes usan `/DATA/AppData/logolling-api` y el servicio `api`, como en la plantilla del repositorio. Si el Compose activo está en otra ruta, cambia el argumento de `cd`. Si el servicio tiene otro nombre, asigna ese nombre a `SERVICIO_API`.

```bash
cd /DATA/AppData/logolling-api
```

```bash
SERVICIO_API=api
```

```bash
MARCA=$(date +%Y%m%d-%H%M%S)
```

```bash
sudo cp -a compose.yaml "compose.yaml.anterior.$MARCA"
```

```bash
sudo cp -a "$API_DIR/app.jar" "$API_DIR/app.jar.anterior.$MARCA"
```

```bash
docker compose stop "$SERVICIO_API"
```

Introduce exactamente el valor `Source` mostrado por Docker para el chat, incluso si ya apunta a `$API_DIR/imagenes`. Detente si no puedes identificar el origen de los adjuntos.

```bash
read -r -p 'Ruta de origen del chat mostrada por Docker: ' CHAT_ORIGEN
```

```bash
sudo test -d "$CHAT_ORIGEN"
```

```bash
sudo cp -a "$CHAT_ORIGEN" "$API_DIR/backup-imagenes-$MARCA"
```

```bash
sudo install -d -o 10001 -g 10001 -m 0750 "$API_DIR/imagenes"
```

Solo si el origen anterior y el destino son distintos, copia respetando los archivos que ya estén en el destino y verifica los checksums. Si uno falla, revisa ese adjunto antes de arrancar la API. Conserva la carpeta original.

```bash
sudo cp -an "$CHAT_ORIGEN/." "$API_DIR/imagenes/"
```

```bash
sudo sh -c 'cd "$1" && find . -type f -exec sha256sum {} +' sh "$CHAT_ORIGEN" > "$HOME/logolling-chat-$MARCA.sha256"
```

```bash
if test -s "$HOME/logolling-chat-$MARCA.sha256"; then sudo sh -c 'cd "$1" && sha256sum --quiet -c "$2"' sh "$API_DIR/imagenes" "$HOME/logolling-chat-$MARCA.sha256"; fi
```

## 3. Preparar permisos y editar el Compose activo

```bash
sudo install -d -o 10001 -g 10001 -m 0750 "$API_DIR/imagenes-perfil"
```

```bash
sudo install -d -o 10001 -g 10001 -m 0750 "$API_DIR/imagenes-publicaciones"
```

```bash
sudo install -d -o 10001 -g 10001 -m 0750 "$API_DIR/imagenes"
```

```bash
sudo find "$API_DIR/imagenes" "$API_DIR/imagenes-perfil" "$API_DIR/imagenes-publicaciones" -type f -exec chown 10001:10001 {} +
```

```bash
sudo find "$API_DIR/imagenes" "$API_DIR/imagenes-perfil" "$API_DIR/imagenes-publicaciones" -type f -exec chmod 0640 {} +
```

```bash
sudo nano compose.yaml
```

Integra este bloque en el servicio de la API que ya está en uso. Conserva `image: eclipse-temurin:21-jre`, `user: "10001:10001"`, el comando Java que arranca el JAR, las variables de MySQL y JWT, la IP, los puertos y `logolling_net`. Conserva también su montaje de `app.jar`. Sustituye el montaje antiguo del chat por el mostrado abajo, de forma que cada destino de contenedor aparezca una sola vez. Si el servicio ya monta todo `$API_DIR` en `/app`, conserva ese montaje.

```yaml
    environment:
      CHAT_IMAGES_DIR: /app/datos/chat
      PROFILE_IMAGES_DIR: /app/datos/perfiles
      PUBLICATION_IMAGES_DIR: /app/datos/publicaciones
    volumes:
      - type: bind
        source: /DATA/AppData/logolling-api/imagenes
        target: /app/datos/chat
        bind:
          create_host_path: false
      - type: bind
        source: /DATA/AppData/logolling-api/imagenes-perfil
        target: /app/datos/perfiles
        bind:
          create_host_path: false
      - type: bind
        source: /DATA/AppData/logolling-api/imagenes-publicaciones
        target: /app/datos/publicaciones
        bind:
          create_host_path: false
```

La plantilla del repositorio usa las variables de ruta del host `CHAT_IMAGES_HOST`, `PROFILE_IMAGES_HOST` y `PUBLICATION_IMAGES_HOST`. El bloque anterior muestra las rutas directamente para el Compose ya desplegado.

```bash
docker compose config --quiet
```

## 4. Sustituir el JAR y recrear solo la API

```bash
sudo install -o 10001 -g 10001 -m 0640 "$HOME/logolling-api.jar.nuevo" "$API_DIR/app.jar.nuevo"
```

```bash
sudo mv "$API_DIR/app.jar.nuevo" "$API_DIR/app.jar"
```

```bash
docker compose up -d --no-deps --force-recreate "$SERVICIO_API"
```

```bash
docker compose ps "$SERVICIO_API"
```

```bash
docker compose logs --tail=80 "$SERVICIO_API"
```

```bash
docker exec logolling-api sh -c 'id; test -w "$CHAT_IMAGES_DIR" && test -w "$PROFILE_IMAGES_DIR" && test -w "$PUBLICATION_IMAGES_DIR"'
```

```bash
curl -fsS 'http://100.114.119.37:8080/api/tipos-servicio'
```

Desde Android comprueba una foto de perfil, una publicación con imagen y una imagen de chat anterior y otra nueva. Cierra y vuelve a entrar con ambos participantes. Comprueba el adjunto tras recrear la API y verifica que una tercera cuenta no puede leerlo. Si existían referencias antiguas a archivos del móvil o a webs externas, repón esas fotos desde el selector de Android. Los valores antiguos permanecen en MySQL hasta que se editen o eliminen desde la app.

Ante un fallo de arranque, compara los montajes con el resultado inicial de `docker inspect`. Para volver al JAR anterior, para solo la API, restaura la copia del JAR y confirma que el montaje del chat sigue apuntando a la carpeta que conserva los archivos. Mantén las carpetas nuevas y la base de datos si ha habido escrituras.
