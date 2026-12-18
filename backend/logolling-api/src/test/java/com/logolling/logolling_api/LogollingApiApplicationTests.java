package com.logolling.logolling_api;

import com.logolling.logolling_api.service.FavoritosService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.MountableFile;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers(disabledWithoutDocker = true)
class LogollingApiApplicationTests {
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("logolling")
            .withCopyFileToContainer(MountableFile.forHostPath(Path.of("../../database/sql/Logolling.sql")
                    .toAbsolutePath().normalize()), "/docker-entrypoint-initdb.d/01-logolling.sql");

    @Test
    void validaSqlRealYRecorreCatalogoYFavoritos(@TempDir Path carpeta) throws Exception {
        // Spring Boot 4.2 usa JUnit 6 en su extensión de pruebas. Arrancar la app
        // directamente permite probar el contexto real manteniendo JUnit 5.
        try (var contexto = new SpringApplicationBuilder(LogollingApiApplication.class).run(
                "--spring.datasource.url=" + MYSQL.getJdbcUrl(),
                "--spring.datasource.username=" + MYSQL.getUsername(),
                "--spring.datasource.password=" + MYSQL.getPassword(),
                "--logolling.imagenes.directorio=" + carpeta,
                "--logolling.imagenes.perfiles=" + carpeta.resolve("perfiles"),
                "--logolling.imagenes.publicaciones=" + carpeta.resolve("publicaciones"),
                "--jwt.secret=" + ApiPrivadaTests.claveTemporal(),
                "--server.address=127.0.0.1",
                "--server.port=0")) {
            comprobarCatalogo((WebApplicationContext) contexto);
            ApiPrivadaTests.comprobar((WebApplicationContext) contexto, carpeta);
        }
    }

    private void comprobarCatalogo(WebApplicationContext web) throws Exception {
        var sql = web.getBean(JdbcTemplate.class);
        var favoritos = web.getBean(FavoritosService.class);
        sql.update("""
                insert into usuarios (nombre, apellidos, email, contrasena_hash) values
                ('Ana','Prueba','ana@example.test','valor-de-prueba'),
                ('Luis','Prueba','luis@example.test','valor-de-prueba')
                """);
        sql.update("insert into tipos_servicio (nombre, icono) values ('Tecnología','tecnologia'), ('Deporte','deporte')");
        sql.update("""
                insert into publicaciones (id_usuario,titulo,descripcion,modalidad,estado) values
                (1,'Java básico','Clases', 'ONLINE','ACTIVA'),
                (1,'Programar','JAVA avanzado', 'ONLINE','ACTIVA'),
                (1,'Java oculto','Clases', 'ONLINE','PAUSADA'),
                (1,'Java en deporte','Otra categoría', 'ONLINE','ACTIVA')
                """);
        sql.update("insert into publicaciones_tipos_servicio (id_publicacion,id_tipo_servicio) values (1,1),(2,1),(3,1),(4,2)");
        var mvc = MockMvcBuilders.webAppContextSetup(web).build();
        mvc.perform(get("/api/tipos-servicio")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Deporte"));
        mvc.perform(get("/api/publicaciones").param("texto", "java").param("categoria", "1").param("limite", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.elementos[0].id").value(2))
                .andExpect(jsonPath("$.haySiguiente").value(true));
        mvc.perform(get("/api/publicaciones").param("texto", "java").param("categoria", "1")
                        .param("limite", "1").param("pagina", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.elementos[0].id").value(1))
                .andExpect(jsonPath("$.haySiguiente").value(false));
        mvc.perform(get("/api/publicaciones/3")).andExpect(status().isNotFound());
        favoritos.agregar(1, 2);
        favoritos.agregar(1, 2);
        assertEquals(1, favoritos.listar(1, 0, 20).size());
        assertFalse(favoritos.contiene(2, 2));
        favoritos.quitar(2, 2);
        assertTrue(favoritos.contiene(1, 2));
        favoritos.quitar(1, 2);
        assertFalse(favoritos.contiene(1, 2));
    }
}
