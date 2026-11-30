-- ============================================================================
-- SCRIPT 02: TRIGGER OBLIGATORIO PARA EL HISTORIAL AUTOMÁTICO DE PRECIOS
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TRIGGER IF EXISTS trg_historial_precio;

CREATE TRIGGER trg_historial_precio
    BEFORE UPDATE OF precio_venta ON producto
    FOR EACH ROW
    WHEN OLD.precio_venta <> NEW.precio_venta
BEGIN
    INSERT INTO historial_precio (id_producto, precio_anterior, precio_nuevo, fecha_cambio)
    VALUES (OLD.id, OLD.precio_venta, NEW.precio_venta, datetime('now'));
END;
