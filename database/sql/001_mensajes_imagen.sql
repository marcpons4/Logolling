-- Comprobación previa: SHOW COLUMNS FROM mensajes LIKE 'imagen';
-- Ejecutar manualmente una sola vez sobre la base de Logolling, antes de actualizar la API.
-- Los mensajes anteriores siguen teniendo su contenido y la referencia queda a NULL.
ALTER TABLE mensajes ADD COLUMN imagen VARCHAR(64) NULL AFTER contenido;
