-- ============================================================================
-- SCRIPT 01: CREACIÓN DEL ESQUEMA DE BASE DE DATOS (GASOLINERA + TIENDA)
-- Motor: SQLite
-- ============================================================================

PRAGMA foreign_keys = ON;

-- Limpieza en orden seguro: primero los hijos, después los padres
DROP TRIGGER IF EXISTS trg_historial_precio;
DROP TABLE IF EXISTS incidencia;
DROP TABLE IF EXISTS devolucion;
DROP TABLE IF EXISTS pago;
DROP TABLE IF EXISTS linea_venta;
DROP TABLE IF EXISTS venta;
DROP TABLE IF EXISTS inscripcion_campana;
DROP TABLE IF EXISTS campana;
DROP TABLE IF EXISTS acuerdo_suministro;
DROP TABLE IF EXISTS proveedor;
DROP TABLE IF EXISTS historial_precio;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS tarjeta_fidelizacion;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS asignacion_funcion;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS surtidor;
DROP TABLE IF EXISTS estacion;
DROP TABLE IF EXISTS configuracion_facturacion;

-- 1. ESTACIONES, CONFIGURACIÓN DE FACTURACIÓN Y SURTIDORES
CREATE TABLE configuracion_facturacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_configuracion TEXT NOT NULL UNIQUE,
    serie_ticket TEXT NOT NULL,
    siguiente_numero INTEGER NOT NULL DEFAULT 1,
    texto_pie TEXT NOT NULL,
    CONSTRAINT chk_siguiente_num CHECK (siguiente_numero >= 1)
);

CREATE TABLE estacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_interno TEXT NOT NULL UNIQUE,
    nombre_comercial TEXT NOT NULL,
    direccion TEXT NOT NULL,
    telefono TEXT NOT NULL,
    email TEXT NOT NULL,
    fecha_apertura TEXT NOT NULL,
    hora_apertura TEXT NOT NULL,
    hora_cierre TEXT NOT NULL,
    abierta_24h INTEGER NOT NULL DEFAULT 0,
    id_configuracion INTEGER NOT NULL UNIQUE,
    CONSTRAINT chk_abierta_24h CHECK (abierta_24h IN (0, 1)),
    CONSTRAINT fk_estacion_config
        FOREIGN KEY (id_configuracion) REFERENCES configuracion_facturacion(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE surtidor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_equipo TEXT NOT NULL UNIQUE,
    numero_visible INTEGER NOT NULL,
    tipo_combustible TEXT NOT NULL,
    estado_servicio TEXT NOT NULL DEFAULT 'OPERATIVO',
    id_estacion INTEGER NOT NULL,
    CONSTRAINT chk_estado_surtidor
        CHECK (estado_servicio IN ('OPERATIVO', 'AVERIADO', 'MANTENIMIENTO')),
    CONSTRAINT uq_surtidor_estacion_num UNIQUE (id_estacion, numero_visible),
    CONSTRAINT fk_surtidor_estacion
        FOREIGN KEY (id_estacion) REFERENCES estacion(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 2. PERSONAL, SUPERVISIÓN Y FUNCIONES
CREATE TABLE empleado (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_interno TEXT NOT NULL UNIQUE,
    documento_identidad TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    email TEXT NOT NULL,
    fecha_incorporacion TEXT NOT NULL,
    id_estacion INTEGER NOT NULL,
    id_supervisor INTEGER NULL,
    CONSTRAINT fk_empleado_estacion
        FOREIGN KEY (id_estacion) REFERENCES estacion(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_empleado_supervisor
        FOREIGN KEY (id_supervisor) REFERENCES empleado(id)
            ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE asignacion_funcion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_empleado INTEGER NOT NULL,
    tipo_funcion TEXT NOT NULL,
    fecha_inicio TEXT NOT NULL,
    fecha_fin TEXT NULL,
    limite_devolucion NUMERIC(10,2) NULL,
    num_acreditacion TEXT NULL,
    caducidad_acreditacion TEXT NULL,
    presupuesto_compras NUMERIC(10,2) NULL,
    nivel_autorizacion INTEGER NULL,
    CONSTRAINT chk_tipo_funcion
        CHECK (tipo_funcion IN ('CAJERO', 'EXPENDEDOR', 'RESPONSABLE_TIENDA', 'JEFE_ESTACION')),
    CONSTRAINT chk_fechas_funcion CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT fk_asignacion_empleado
        FOREIGN KEY (id_empleado) REFERENCES empleado(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 3. CLIENTES Y TARJETAS
CREATE TABLE cliente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_cliente TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    telefono TEXT NULL,
    email TEXT NULL
);

CREATE TABLE tarjeta_fidelizacion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_tarjeta TEXT NOT NULL UNIQUE,
    fecha_emision TEXT NOT NULL,
    fecha_asignacion TEXT NULL,
    id_cliente INTEGER NULL UNIQUE,
    CONSTRAINT chk_fecha_tarjeta
        CHECK (fecha_asignacion IS NULL OR fecha_asignacion >= fecha_emision),
    CONSTRAINT fk_tarjeta_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente(id)
            ON DELETE SET NULL ON UPDATE CASCADE
);

-- 4. CATÁLOGO DE PRODUCTOS Y PROVEEDORES
CREATE TABLE producto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    referencia_comercial TEXT NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    precio_venta NUMERIC(10,2) NOT NULL,
    estado TEXT NOT NULL DEFAULT 'ACTIVO',
    modalidad TEXT NOT NULL,
    formato_envase TEXT NULL,
    precision_pesada NUMERIC(5,3) NULL,
    CONSTRAINT chk_estado_producto CHECK (estado IN ('ACTIVO', 'RETIRADO')),
    CONSTRAINT chk_precio_positivo CHECK (precio_venta > 0),
    CONSTRAINT chk_modalidad_producto CHECK (modalidad IN ('ENVASADO', 'GRANEL')),
    CONSTRAINT chk_modalidad_datos CHECK (
        (modalidad = 'ENVASADO' AND formato_envase IS NOT NULL AND precision_pesada IS NULL) OR
        (modalidad = 'GRANEL' AND precision_pesada IS NOT NULL AND precision_pesada > 0 AND formato_envase IS NULL)
    )
);

CREATE TABLE historial_precio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_producto INTEGER NOT NULL,
    precio_anterior NUMERIC(10,2) NOT NULL,
    precio_nuevo NUMERIC(10,2) NOT NULL,
    fecha_cambio TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_producto
        FOREIGN KEY (id_producto) REFERENCES producto(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE proveedor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_interno TEXT NOT NULL UNIQUE,
    nif TEXT NOT NULL UNIQUE,
    razon_social TEXT NOT NULL,
    telefono TEXT NOT NULL,
    email TEXT NOT NULL
);

CREATE TABLE acuerdo_suministro (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_proveedor INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,
    referencia_proveedor TEXT NOT NULL,
    precio_compra NUMERIC(10,2) NOT NULL,
    plazo_entrega_dias INTEGER NOT NULL,
    CONSTRAINT chk_precio_compra CHECK (precio_compra > 0),
    CONSTRAINT chk_plazo_entrega CHECK (plazo_entrega_dias >= 0),
    CONSTRAINT uq_proveedor_producto UNIQUE (id_proveedor, id_producto),
    CONSTRAINT fk_acuerdo_proveedor
        FOREIGN KEY (id_proveedor) REFERENCES proveedor(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_acuerdo_producto
        FOREIGN KEY (id_producto) REFERENCES producto(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 5. CAMPAÑAS PROMOCIONALES
CREATE TABLE campana (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_campana TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    descripcion TEXT NULL,
    fecha_inicio TEXT NOT NULL,
    fecha_fin TEXT NOT NULL,
    CONSTRAINT chk_fechas_campana CHECK (fecha_fin >= fecha_inicio)
);

CREATE TABLE inscripcion_campana (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_cliente INTEGER NOT NULL,
    id_campana INTEGER NOT NULL,
    fecha_inscripcion TEXT NOT NULL,
    CONSTRAINT uq_cliente_campana UNIQUE (id_cliente, id_campana),
    CONSTRAINT fk_inscripcion_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_inscripcion_campana
        FOREIGN KEY (id_campana) REFERENCES campana(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 6. VENTAS, LÍNEAS, PAGOS Y DEVOLUCIONES
CREATE TABLE venta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    referencia_ticket TEXT NOT NULL UNIQUE,
    fecha_hora TEXT NOT NULL,
    estado TEXT NOT NULL DEFAULT 'ABIERTA',
    id_estacion INTEGER NOT NULL,
    id_empleado INTEGER NOT NULL,
    id_cliente INTEGER NULL,
    CONSTRAINT chk_estado_venta CHECK (estado IN ('ABIERTA', 'PAGADA', 'ANULADA')),
    CONSTRAINT fk_venta_estacion
        FOREIGN KEY (id_estacion) REFERENCES estacion(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_venta_empleado
        FOREIGN KEY (id_empleado) REFERENCES empleado(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_venta_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE linea_venta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_venta INTEGER NOT NULL,
    numero_orden INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,
    cantidad NUMERIC(10,3) NOT NULL,
    precio_unitario_aplicado NUMERIC(10,3) NOT NULL,
    importe_linea NUMERIC(10,2) NOT NULL,
    CONSTRAINT chk_cantidad_positiva CHECK (cantidad > 0),
    CONSTRAINT chk_precio_linea CHECK (precio_unitario_aplicado > 0),
    CONSTRAINT chk_importe_linea CHECK (importe_linea > 0),
    CONSTRAINT uq_venta_orden UNIQUE (id_venta, numero_orden),
    CONSTRAINT fk_linea_venta
        FOREIGN KEY (id_venta) REFERENCES venta(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_linea_producto
        FOREIGN KEY (id_producto) REFERENCES producto(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE pago (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_venta INTEGER NOT NULL,
    fecha_hora TEXT NOT NULL,
    importe NUMERIC(10,2) NOT NULL,
    medio_pago TEXT NOT NULL,
    referencia_operacion TEXT NULL,
    CONSTRAINT chk_importe_pago CHECK (importe > 0),
    CONSTRAINT chk_medio_pago
        CHECK (medio_pago IN ('EFECTIVO', 'TARJETA', 'BIZUM', 'VALE')),
    CONSTRAINT fk_pago_venta
        FOREIGN KEY (id_venta) REFERENCES venta(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE devolucion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_linea_venta INTEGER NOT NULL,
    id_empleado INTEGER NOT NULL,
    fecha_hora TEXT NOT NULL,
    cantidad_devuelta NUMERIC(10,3) NOT NULL,
    importe_reintegrado NUMERIC(10,2) NOT NULL,
    motivo TEXT NOT NULL,
    apta_reventa INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT chk_cant_devuelta CHECK (cantidad_devuelta > 0),
    CONSTRAINT chk_imp_reintegrado CHECK (importe_reintegrado > 0),
    CONSTRAINT chk_apta_reventa CHECK (apta_reventa IN (0, 1)),
    CONSTRAINT fk_devolucion_linea
        FOREIGN KEY (id_linea_venta) REFERENCES linea_venta(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_devolucion_empleado
        FOREIGN KEY (id_empleado) REFERENCES empleado(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- 7. INCIDENCIAS DE TRABAJO
CREATE TABLE incidencia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    referencia TEXT NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    fecha_apertura TEXT NOT NULL,
    estado TEXT NOT NULL DEFAULT 'ABIERTA',
    id_estacion INTEGER NOT NULL,
    id_empleado_responsable INTEGER NULL,
    CONSTRAINT chk_estado_incidencia
        CHECK (estado IN ('ABIERTA', 'EN_CURSO', 'RESUELTA', 'CERRADA')),
    CONSTRAINT fk_incidencia_estacion
        FOREIGN KEY (id_estacion) REFERENCES estacion(id)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_incidencia_empleado
        FOREIGN KEY (id_empleado_responsable) REFERENCES empleado(id)
            ON DELETE SET NULL ON UPDATE CASCADE
);
