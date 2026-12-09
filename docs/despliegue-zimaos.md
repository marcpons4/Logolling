# Despliegue de la API en ZimaOS

El Compose arranca `logolling-api` en la red externa `logolling_net`, con 512 MB de límite y reinicio `unless-stopped`. La imagen compila con Maven y Java 21 y ejecuta el JAR como usuario sin privilegios. Spring valida el esquema de MySQL al arrancar.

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

La base `logolling` y las categorías deben existir. Usa el usuario `logolling` con sus credenciales en MySQL. Para este despliegue de catálogo solo necesita lectura de las tablas consultadas. Adminer sigue accesible desde la red privada en `http://100.114.119.37:8095`. El backend alcanza MySQL mediante el puerto 3306 dentro de la red Docker.

```bash
test -e .env || install -m 600 .env.example .env
chmod 600 .env
nano .env
```

Edita `DB_PASSWORD` con el valor real. Si la IP está en el host, coloca `API_BIND_IP=100.114.119.37` y conserva `API_PORT=8080`. La plantilla enlaza a `127.0.0.1` hasta que elijas la IP. Si usas caracteres `$` en la contraseña, usa comillas simples en el `.env` de Compose para que no se interpreten como interpolación. `API_TIME_ZONE` controla la disponibilidad actual. El ejemplo y el Dockerfile mantienen las credenciales fuera del repositorio y de la imagen.

## Arrancar y verificar

```bash
docker compose config --quiet
docker compose up -d --build
docker compose ps
docker compose logs --tail=100 api
docker compose logs -f api
```

Desde otro equipo unido a la misma tailnet, verifica el alcance permitido por sus reglas:

```bash
curl -fsS --connect-timeout 5 http://100.114.119.37:8080/api/tipos-servicio
curl -fsS --connect-timeout 5 http://100.114.119.37:8080/api/publicaciones
```

Las categorías deben coincidir con Adminer y el listado puede estar vacío si la base aún no tiene publicaciones activas. Si Spring falla al arrancar, consulta los logs de `api` y comprueba el alias de MySQL, la contraseña, los permisos del usuario y que se cargó el esquema original. Conserva el acceso dentro de la tailnet y mantén el puerto MySQL interno a Docker.

## Si Tailscale vive en otro contenedor

Compara las direcciones obtenidas en el host con `docker exec NOMBRE_TAILSCALE tailscale ip -4` y revisa el modo con `docker inspect NOMBRE_TAILSCALE --format '{{.HostConfig.NetworkMode}}'`. Si `100.114.119.37` existe solo en el espacio de red del contenedor, enlazar el puerto del host a esa IP no funcionará. Comprueba también si Tailscale usa una interfaz TUN o modo userspace.

Usa el proxy privado del nodo Tailscale existente para alcanzar la API. Si el daemon comparte red con el host, puedes mantener el puerto en loopback y configurar Tailscale Serve hacia `http://127.0.0.1:8080`. Si tiene un espacio de red separado, configura el proxy dentro de ese espacio y verifica que puede alcanzar su destino privado, por ejemplo `http://logolling-api:8080` si ambos contenedores comparten `logolling_net` y el proxy admite ese destino. Comprueba el acceso desde otro dispositivo de la tailnet y configura Android con la URL realmente publicada si difiere del valor predeterminado. [Tailscale Serve con Docker](https://tailscale.com/docs/solutions/host-private-server-docker), [red userspace](https://tailscale.com/docs/concepts/userspace-networking).

## Spring Boot fuera de Docker

Para desarrollo local, ejecuta desde `backend/logolling-api` con un MySQL de desarrollo y define `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD` en el entorno. En ejecución directa Spring también admite un `.env` con sintaxis Java Properties en ese directorio. Tras importar el SQL en tu instancia aislada:

```bash
./mvnw spring-boot:run
```

Hibernate usa `ddl-auto=validate` y detecta diferencias con el esquema sin generar DDL. El despliegue remoto se confirma ejecutando los comandos de verificación desde la tailnet.
