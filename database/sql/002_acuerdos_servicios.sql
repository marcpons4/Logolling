-- MySQL 8.4. Ejecutar por pasos después de la 001 y de hacer una copia.
-- Si esta consulta devuelve filas, detenerse y conciliar esos acuerdos con sus participantes.
SELECT id_publicacion,id_solicitante,COUNT(*) FROM servicios
WHERE estado IN ('PENDIENTE','ACEPTADO') GROUP BY id_publicacion,id_solicitante HAVING COUNT(*) > 1;

-- ACEPTADO conserva su significado: el prestador aceptó, falta confirmar al solicitante.
ALTER TABLE servicios
    MODIFY estado ENUM('PENDIENTE','ACEPTADO','COMPLETADO','CANCELADO','EN_CURSO','RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
    ADD fecha_solicitud DATETIME NULL,
    ADD fecha_inicio DATETIME NULL,
    ADD ultima_actividad DATETIME NULL,
    ADD fin_solicitante BOOLEAN NOT NULL DEFAULT FALSE,
    ADD fin_prestador BOOLEAN NOT NULL DEFAULT FALSE,
    ADD activo_unico TINYINT GENERATED ALWAYS AS (IF(estado IN ('PENDIENTE','ACEPTADO','EN_CURSO'), 1, NULL)) STORED,
    ADD UNIQUE KEY uq_acuerdo_activo (id_publicacion,id_solicitante,activo_unico);

-- Conservamos como actividad la fecha conocida de los servicios históricos.
UPDATE servicios SET ultima_actividad = fecha_servicio WHERE fecha_servicio IS NOT NULL;

-- Enlazar acuerdos anteriores con su chat sin tocar los mensajes existentes.
INSERT INTO conversaciones (id_publicacion,id_interesado)
SELECT DISTINCT s.id_publicacion,s.id_solicitante FROM servicios s
WHERE NOT EXISTS (SELECT 1 FROM conversaciones c WHERE c.id_publicacion=s.id_publicacion
AND c.id_interesado=s.id_solicitante);

SHOW INDEX FROM servicios WHERE Key_name='uq_acuerdo_activo';
SELECT estado,COUNT(*) FROM servicios GROUP BY estado;

-- Debe devolver 0: cada acuerdo tiene una conversación para sus dos participantes.
SELECT COUNT(*) AS acuerdos_sin_chat
FROM servicios s LEFT JOIN conversaciones c ON c.id_publicacion = s.id_publicacion
    AND c.id_interesado = s.id_solicitante
WHERE c.id_conversacion IS NULL;

-- Reversión: con la API detenida, restaurar la copia previa de base y JAR.
-- Si hubo actividad posterior, guardarla antes de restaurar y conciliarla.
-- El esquema antiguo no representa EN_CURSO, RECHAZADO ni las confirmaciones.
