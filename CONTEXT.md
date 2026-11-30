# CONTEXTO

Aplicación Java para una gasolinera con tienda: datos persistidos en SQLite, acceso mediante DAO y exportación/importación en JSON y CSV.

## Estructura del proyecto

RA2-JDBC/
├── gasolinera.db                    # Base de datos SQLite en uso
├── identifier.sqlite
├── sqlite-jdbc-3.45.1.0.jar         # Driver JDBC (requiere slf4j-api)
├── slf4j-api-2.0.13.jar             # Necesario para que arranque el driver
├── Conexiones_BBDD.iml              # Módulo de IntelliJ IDEA
├── AGENTS.md                        # Instrucciones y decisiones corregidas
├── CONTEXT.md                       # Este fichero: estructura y capas
├── CONTEXT2.md                      # Estado real, correcciones y deuda técnica
├── README.md
├── sql/
│   ├── 01_esquema.sql               # Tablas SQLite (configuración, ventas, pagos, ...)
│   ├── 02_triggers.sql              # Trigger historial_precio
│   ├── 03_datos.sql                 # Datos de prueba
│   ├── 04_comprobaciones.sql        # Consultas y pruebas de error
│   └── EjecutarScripts.java         # Lanzador de los scripts sobre SQLite
├── datos/
│   ├── clientes.json                # Exportación de clientes
│   └── pagos.json                   # Exportación de pagos/repostajes
└── src/
    ├── Main.java                    # Menú de consola
    ├── Conexion.java                # Conexión original (abre/cierra en cada llamada)
    ├── ConexionUnica.java           # Conexión única compartida (singleton)
    ├── ClienteDAO.java              # DAO original sobre JSON
    ├── ClienteDAOSQLite.java        # DAO JDBC sobre SQLite
    ├── PagosDAO.java                # DAO original sobre JSON
    ├── PagosDAOSQLite.java          # DAO JDBC de pagos/repostajes
    ├── ExportadorSQLiteJSON.java    # SQLite -> DAO -> JSON
    ├── Almacenamiento.java          # Contrato de almacenamiento
    ├── AlmacenamientoJSON.java      # Lectura/escritura JSON
    ├── AlmacenamientoJSONMasivo.java# Escritura completa y ordenada de los JSON
    ├── Almacenamiento_EN_CSV.java   # Lectura/escritura CSV
    ├── MigraCSVToJson.java          # Contrato de migración CSV -> JSON
    ├── Traductora.java              # Migración CSV -> JSON al arrancar
    ├── PruebaModelo.java            # Prueba del modelo de dominio
    ├── Pagos.java                   # Entidad pago/repostaje
    └── model/
        ├── AcuerdoSuministro.java
        ├── AsignacionFuncion.java
        ├── Campana.java
        ├── Cliente.java
        ├── ConfiguracionFacturacion.java
        ├── Devolucion.java
        ├── Empleado.java
        ├── Estacion.java
        ├── HistorialPrecio.java
        ├── Incidencia.java
        ├── InscripcionCampana.java
        ├── LineaVenta.java
        ├── Producto.java
        ├── ProductoEnvasado.java
        ├── ProductoGranel.java
        ├── Proveedor.java
        ├── Surtidor.java
        ├── TarjetaFidelizacion.java
        └── Venta.java

Los ficheros CSV antiguos (`clientes.csv` y `pagos_repostajes.csv`) se leen desde la **raíz del proyecto**, no desde `datos/`; `Traductora` los usa solo como origen de migración.

## Capas

- **Base de datos:** `gasolinera.db` y los scripts de `sql/`. El esquema normalizado define estaciones, empleados, clientes, productos, ventas, líneas, pagos, devoluciones e incidencias. La tabla `historial_precio` se alimenta mediante el trigger `trg_historial_precio`.
- **Acceso a datos:** los DAO (`ClienteDAOSQLite`, `PagosDAOSQLite`) son el único punto que ejecuta SQL y usan la conexión compartida de `ConexionUnica`.
- **Almacenamiento:** `AlmacenamientoJSON`, `AlmacenamientoJSONMasivo` y `Almacenamiento_EN_CSV` implementan `Almacenamiento`. Solo manejan ficheros; no abren conexiones.
- **Aplicación:** `Main` ofrece el menú, `Traductora` gestiona la migración inicial y `ExportadorSQLiteJSON` coordina el flujo SQLite → DAO → JSON.

## Flujo de exportación a JSON

1. `ExportadorSQLiteJSON` obtiene la conexión de `ConexionUnica`.
2. `ClienteDAOSQLite` y `PagosDAOSQLite` consultan SQLite y devuelven entidades.
3. `AlmacenamientoJSONMasivo` escribe `datos/clientes.json` y `datos/pagos.json` completos y ordenados.

## Estado real de la base de datos

Tras la ejecución original de `Conexion.primeraConexion()`, `gasolinera.db` contiene únicamente `clientes(id, nombre)` y está vacía. El esquema completo de `sql/01_esquema.sql` solo estará presente después de ejecutar los scripts con `sql/EjecutarScripts.java`. `ClienteDAOSQLite` amplía automáticamente `clientes` con `telefono` y `matricula` para poder trabajar con la entidad `Cliente` sin perder los datos existentes.

## Cómo leer esta documentación

- `AGENTS.md` manda; `CONTEXT.md` explica la estructura; `CONTEXT2.md` registra correcciones y deuda técnica; `style.md` resume mi forma de trabajar. Los cuatro están en la raíz de `RA2-JDBC/`.
- `src/model/CONTEXT2.md.txt` es un borrador histórico con una propuesta de subpaquetes (`personas/`, `productos/`, `ventas/`, `instalaciones/`) que **no está aplicada**: los modelos están planos en `src/model/`.
- Las clases antiguas (`Conexion`, `ClienteDAO`, `PagosDAO`, `AlmacenamientoJSON`) se conservan por compatibilidad con el menú original; las versiones SQLite son `ConexionUnica`, `ClienteDAOSQLite`, `PagosDAOSQLite` y `AlmacenamientoJSONMasivo`.
