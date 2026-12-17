package com.logolling.logolling_api;

import com.logolling.logolling_api.repository.UsuariosRepository;
import com.logolling.logolling_api.security.JwtService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba los filtros JWT, las consultas JPA y el almacenamiento en una carpeta desechable. */
class ApiPrivadaTests {
    static String claveTemporal() {
        return Base64.getEncoder().encodeToString(new SecureRandom().generateSeed(32));
    }

    @Test
    void apiConSesionYBaseAislada(@TempDir Path carpeta) throws Exception {
        try (var contexto = new SpringApplicationBuilder(LogollingApiApplication.class).run(
                "--spring.datasource.url=jdbc:h2:mem:privada;MODE=MySQL",
                "--spring.datasource.username=sa", "--spring.datasource.password=",
                "--spring.jpa.hibernate.ddl-auto=create-drop",
                "--logolling.imagenes.directorio=" + carpeta, "--jwt.secret=" + claveTemporal(),
                "--server.address=127.0.0.1", "--server.port=0")) {
            comprobar((WebApplicationContext) contexto, carpeta);
        }
    }

    // Se ejecuta también contra el esquema MySQL migrado cuando Docker está disponible.
    static void comprobar(WebApplicationContext web, Path carpeta) throws Exception {
        var sql = web.getBean(JdbcTemplate.class);
        sql.update("""
            insert into usuarios (id_usuario, nombre, apellidos, email, contrasena_hash, activo, es_admin) values
            (71,'Clara','Soto Ruiz','c@example.test','-',true,false),
            (82,'David','Peña Gil','d@example.test','-',true,false),
            (93,'Eva','Pérez','e@example.test','-',true,false)
            """);
        sql.update("insert into tipos_servicio (id_tipo_servicio,nombre,icono) values (15,'Dibujo','manual')");
        sql.update("""
            insert into publicaciones (id_publicacion,id_usuario,id_tipo_servicio,titulo,descripcion,modalidad,estado)
            values (17,71,15,'Acuarela','Pintura','ONLINE','ACTIVA'), (18,82,15,'Óleo','Pintura','ONLINE','ACTIVA')
            """);
        sql.update("insert into conversaciones (id_conversacion,id_publicacion,id_interesado) values (31,17,82),(32,18,71),(33,18,93)");
        sql.update("""
            insert into servicios (id_servicio,id_publicacion,id_solicitante,estado,fecha_servicio) values
            (51,17,82,'COMPLETADO','2026-03-02 09:00:00'),(52,18,71,'COMPLETADO','2026-03-04 10:00:00'),
            (53,18,93,'COMPLETADO',null),(54,17,82,'PENDIENTE',null)
            """);
        var mvc = MockMvcBuilders.webAppContextSetup(web)
                .addFilters(web.getBean("springSecurityFilterChain", Filter.class)).build();
        comprobarRegistro(mvc, sql);
        var jwt = web.getBean(JwtService.class);
        var usuarios = web.getBean(UsuariosRepository.class);
        String autora = "Bearer " + jwt.generarToken(usuarios.findById(71L).orElseThrow());
        String interesado = "Bearer " + jwt.generarToken(usuarios.findById(82L).orElseThrow());
        String ajena = "Bearer " + jwt.generarToken(usuarios.findById(93L).orElseThrow());
        mvc.perform(get("/api/usuarios/me").header("Authorization", autora))
                .andExpect(status().isOk()).andExpect(jsonPath("$.idUsuario").value(71));
        mvc.perform(get("/api/favoritos/usuario/71").header("Authorization", ajena))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/publicaciones")).andExpect(status().isOk())
                .andExpect(jsonPath("$.elementos").isArray());
        mvc.perform(get("/api/publicaciones?pagina=0").header("Authorization", autora)).andExpect(status().isOk())
                .andExpect(jsonPath("$.elementos[0].tipoServicio.id").value(15));
        mvc.perform(get("/api/publicaciones").header("Authorization", autora)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPublicacion").isNumber());
        mvc.perform(get("/api/conversaciones")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/servicios/historial").header("Authorization","Bearer incorrecto"))
                .andExpect(status().isUnauthorized());
        String franja = """
                {"idUsuario":71,"diaSemana":7,"hora":"09:00","estado":"DISPONIBLE"}
                """;
        mvc.perform(put("/api/disponibilidad").header("Authorization", ajena)
                .contentType("application/json").content(franja)).andExpect(status().isForbidden());
        mvc.perform(put("/api/disponibilidad").header("Authorization", autora)
                .contentType("application/json").content(franja)).andExpect(status().isOk());
        mvc.perform(put("/api/disponibilidad").header("Authorization", autora)
                .contentType("application/json").content(franja.replace("DISPONIBLE", "PREGUNTAR")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/disponibilidad/usuario/71").header("Authorization", autora))
                .andExpect(jsonPath("$[0].estado").value("PREGUNTAR"));
        comprobarChat(mvc, autora, interesado, ajena, carpeta, sql);
        comprobarHistorial(mvc, autora, interesado, ajena);
        mvc.perform(post("/api/publicaciones").header("Authorization", autora)
                .contentType("application/json").content("""
                    {"idTipoServicio":15,"titulo":"Dibujo al natural","descripcion":"Sesión al aire libre","modalidad":"PRESENCIAL"}
                    """)).andExpect(status().isCreated()).andExpect(jsonPath("$.idUsuario").value(71));
        comprobarAcuerdo(mvc, autora, interesado);
    }

    private static void comprobarRegistro(MockMvc mvc, JdbcTemplate sql) throws Exception {
        String email = "registro@example.test";
        String clave = "ñ".repeat(99) + "a";
        String registro = """
                {"nombre":"Mar","apellidos":"Prueba","email":"%s","contrasena":"%s"}
                """;
        mvc.perform(post("/api/auth/register").contentType("application/json")
                .content(registro.formatted(email, "corta")))
                .andExpect(status().isBadRequest());
        var registroCreado = mvc.perform(post("/api/auth/register").contentType("application/json")
                .content(registro.formatted(email, clave)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.token").isString())
                .andReturn();
        String token = com.jayway.jsonpath.JsonPath.read(registroCreado.getResponse().getContentAsString(), "$.token");
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        mvc.perform(post("/api/auth/register").contentType("application/json")
                .content(registro.formatted(email, clave)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("El email ya está registrado"));
        String login = """
                {"email":"%s","contrasena":"%s"}
                """;
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(login.formatted(email, clave)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(login.formatted(email, "ñ".repeat(99) + "b")))
                .andExpect(status().isConflict());
        sql.update("update usuarios set contrasena_hash = ? where email = ?",
                new BCryptPasswordEncoder().encode("clave-existente"), "c@example.test");
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(login.formatted("c@example.test", "clave-existente")))
                .andExpect(status().isOk());
    }

    private static void comprobarAcuerdo(MockMvc mvc, String prestador, String solicitante) throws Exception {
        // Un reintento recupera la solicitud pendiente y su conversación sin fotografía.
        mvc.perform(post("/api/servicios/solicitar/17").header("Authorization", solicitante))
                .andExpect(status().isOk()).andExpect(jsonPath("$.servicio.idServicio").value(54))
                .andExpect(jsonPath("$.idConversacion").value(31));
        String ruta = "/api/servicios/54/estado";
        mvc.perform(patch(ruta).param("estado","ACEPTADO").header("Authorization", prestador))
                .andExpect(jsonPath("$.estado").value("ACEPTADO"));
        mvc.perform(patch(ruta).param("estado","EN_CURSO").header("Authorization", solicitante))
                .andExpect(jsonPath("$.estado").value("EN_CURSO"));
        // Un participante que repite su confirmación sigue esperando al otro.
        for (int intento = 0; intento < 2; intento++) {
            mvc.perform(patch(ruta).param("estado","COMPLETADO").header("Authorization", prestador))
                    .andExpect(jsonPath("$.estado").value("EN_CURSO"))
                    .andExpect(jsonPath("$.finSolicitante").value(false));
        }
        mvc.perform(patch(ruta).param("estado","COMPLETADO").header("Authorization", solicitante))
                .andExpect(jsonPath("$.estado").value("COMPLETADO")).andExpect(jsonPath("$.fechaServicio").isString());
        mvc.perform(get("/api/usuarios/71/perfil").header("Authorization", solicitante))
                .andExpect(status().isOk()).andExpect(jsonPath("$.media").value(4.0))
                .andExpect(jsonPath("$.email").doesNotExist());
        mvc.perform(post("/api/servicios/solicitar/17").header("Authorization", solicitante))
                .andExpect(status().isOk()).andExpect(jsonPath("$.servicio.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.idConversacion").value(31));
    }

    private static void comprobarChat(MockMvc mvc, String autora, String interesado, String ajena,
                                      Path carpeta, JdbcTemplate sql) throws Exception {
        String texto = """
                {"idConversacion":31,"idEmisor":82,"contenido":"Buenas tardes"}
                """;
        mvc.perform(post("/api/mensajes").header("Authorization", autora).contentType("application/json").content(texto))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/mensajes").header("Authorization", interesado).contentType("application/json").content(texto))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.fechaEnvio").isNotEmpty());
        mvc.perform(get("/api/conversaciones").header("Authorization", autora))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idConversacion").value(31)).andExpect(jsonPath("$[0].sinLeer").value(1))
                .andExpect(jsonPath("$[0].apellidos").value("Peña Gil")).andExpect(jsonPath("$[1].idConversacion").value(32));
        mvc.perform(get("/api/conversaciones/31").header("Authorization", interesado))
                .andExpect(jsonPath("$.nombre").value("Clara")).andExpect(jsonPath("$.apellidos").value("Soto Ruiz"))
                .andExpect(jsonPath("$.sinLeer").value(0));
        mvc.perform(get("/api/conversaciones/31").header("Authorization", ajena)).andExpect(status().isForbidden());
        mvc.perform(get("/api/mensajes/conversacion/31").header("Authorization", ajena)).andExpect(status().isForbidden());
        mvc.perform(get("/api/mensajes/conversacion/31?limite=1").header("Authorization", autora))
                .andExpect(jsonPath("$[0].contenido").value("Buenas tardes"));
        mvc.perform(patch("/api/mensajes/conversacion/31/leidos?hasta=1").header("Authorization", autora))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/conversaciones/31").header("Authorization", autora)).andExpect(jsonPath("$.sinLeer").value(0));

        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4,4,BufferedImage.TYPE_INT_RGB), "png", bytes);
        var imagen = new MockMultipartFile("imagen", "ejemplo.png", "image/png", bytes.toByteArray());
        mvc.perform(multipart("/api/mensajes/conversacion/31/imagen").file(imagen).header("Authorization", ajena))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/api/mensajes/conversacion/31/imagen").file(imagen).header("Authorization", autora))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.imagen").value("api/mensajes/2/imagen"));
        mvc.perform(get("/api/mensajes/conversacion/31?antesDe=2&limite=1").header("Authorization", autora))
                .andExpect(jsonPath("$[0].idMensaje").value(1));
        mvc.perform(get("/api/mensajes/conversacion/31?despuesDe=1").header("Authorization", interesado))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].idMensaje").value(2));
        String ruta = sql.queryForObject("select imagen from mensajes where id_mensaje=2", String.class);
        assertTrue(Files.isRegularFile(carpeta.resolve(ruta)));
        mvc.perform(get("/api/mensajes/2/imagen").header("Authorization", ajena)).andExpect(status().isForbidden());
        mvc.perform(get("/api/mensajes/2/imagen").header("Authorization", interesado))
                .andExpect(status().isOk()).andExpect(content().bytes(bytes.toByteArray()));
    }

    private static void comprobarHistorial(MockMvc mvc, String autora, String interesado, String ajena) throws Exception {
        mvc.perform(get("/api/servicios/historial").header("Authorization", autora))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idServicio").value(52)).andExpect(jsonPath("$[0].prestado").value(false))
                .andExpect(jsonPath("$[1].prestado").value(true)).andExpect(jsonPath("$[1].nombre").value("David"));
        String datos = """
                {"idServicio":51,"puntuacion":4}
                """;
        for (String token : new String[]{autora, ajena}) {
            mvc.perform(post("/api/valoraciones").header("Authorization", token).contentType("application/json").content(datos))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(post("/api/valoraciones").header("Authorization", interesado).contentType("application/json").content(datos))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.idServicio").value(51));
        mvc.perform(post("/api/valoraciones").header("Authorization", interesado).contentType("application/json").content(datos))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/valoraciones/51").header("Authorization", ajena)).andExpect(status().isForbidden());
        mvc.perform(get("/api/servicios/historial").header("Authorization", autora))
                .andExpect(jsonPath("$[1].puntuacion").value(4));
        mvc.perform(delete("/api/servicios/51").header("Authorization", autora)).andExpect(status().isMethodNotAllowed());
    }
}
