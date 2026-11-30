-- ============================================================================
-- SCRIPT 04: COMPROBACIONES, PRUEBAS Y ERRORES DELIBERADOS
-- ============================================================================

PRAGMA foreign_keys = ON;

-- 1. COMPROBACIONES (ÉXITO)
SELECT e.codigo_interno, e.nombre_comercial, e.fecha_apertura, c.serie_ticket, c.texto_pie
FROM estacion e
         JOIN configuracion_facturacion c ON e.id_configuracion = c.id;

SELECT referencia_comercial, descripcion, modalidad, precio_venta, formato_envase, precision_pesada
FROM producto;

SELECT v.referencia_ticket, l.numero_orden, p.descripcion, l.cantidad, l.precio_unitario_aplicado, l.importe_linea
FROM venta v
         JOIN linea_venta l ON v.id = l.id_venta
         JOIN producto p ON l.id_producto = p.id;

-- 2. PRUEBA DEL TRIGGER DE HISTORIAL DE PRECIOS
SELECT id, referencia_comercial, precio_venta FROM producto WHERE id = 1;

UPDATE producto SET precio_venta = 1.719 WHERE id = 1;

UPDATE producto SET precio_venta = 1.719 WHERE id = 1;

UPDATE producto SET descripcion = 'Gasolina sin plomo 95 octanos optimizada' WHERE id = 1;

SELECT * FROM historial_precio WHERE id_producto = 1;

-- 3. ERRORES DELIBERADOS (DEBEN FALLAR)
-- Ejecuta una a una. Resultado esperado: UNIQUE constraint failed: empleado.documento_identidad
-- INSERT INTO empleado (numero_interno, documento_identidad, nombre, telefono, email, fecha_incorporacion, id_estacion)
-- VALUES ('EMP-999', '12345678A', 'Prueba Duplicado', '600000000', 'error@email.com', '2026-01-01', 1);

-- Resultado esperado: CHECK constraint failed: chk_precio_positivo
-- INSERT INTO producto (referencia_comercial, descripcion, precio_venta, estado, modalidad, formato_envase)
-- VALUES ('PROD-ERR', 'Producto erróneo', -2.50, 'ACTIVO', 'ENVASADO', 'Unidad');

-- Resultado esperado: FOREIGN KEY constraint failed
-- INSERT INTO surtidor (codigo_equipo, numero_visible, tipo_combustible, estado_servicio, id_estacion)
-- VALUES ('SURT-99', 99, 'Gasolina', 'OPERATIVO', 9999);
