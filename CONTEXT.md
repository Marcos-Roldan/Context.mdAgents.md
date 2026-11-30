# CONTEXTO

Aplicación Java para un proyecto de gasolinera: datos se guardan en SQLite, acceso mediante DAO y se trabajan en JSON y CSV.

## Estructura del proyecto

RA2-JDBC/
├── gasolinera.db                    # Base de datos SQLite en uso
├── identifier.sqlite
├── sqlite-jdbc-3.45.1.0.jar         # Driver JDBC (requiere slf4j-api)
├── slf4j-api-2.0.13.jar             # Necesario para que arranque el driver
├── Conexiones_BBDD.iml              # Módulo de IntelliJ IDEA
├── AGENTS.md                        # Instrucciones y decisiones corregidas
├── CONTEXT.md                       # Estructura del proyecto
├── CONTEXT2.md                      # Lo que está hecho, lo que se ha corregido y lo que queda pendiente
├── README.md
├── sql/
│   ├── 01_esquema.sql               # Tablas SQLite (configuración, ventas, pagos, ...)
│   ├── 02_triggers.sql              # Trigger historial_precio
│   ├── 03_datos.sql                 # Datos de prueba
│   ├── 04_comprobaciones.sql        # Consultas y pruebas de error
│   └── EjecutarScripts.java         # Lanzador de los scripts dentro de la base de datos SQLite 
├── datos/
│   ├── clientes.json                # Guardamos los clientes en formato json
│   └── pagos.json                   # Guardamos los pagos en formato json
└── src/
    ├── Main.java                    # Menú de consola
    ├── Conexion.java                # Conexión original (abre/cierra en cada llamada, por lo que esperas menos y hay menos carga)
    ├── ConexionUnica.java           # Conexión que se usa para trabajar con la base de datos SQLite
    ├── ClienteDAO.java              # DAO donde se gurdan los métodos cliente de JSON
    ├── ClienteDAOSQLite.java        # DAO JDBC por donde acceder a la base de datos SQLite
    ├── PagosDAO.java                # DAO donde se gurdan los métodos pagos de JSON
    ├── PagosDAOSQLite.java          # DAO JDBC por donde acceder a la base de datos SQLite
    ├── ExportadorSQLiteJSON.java    # SQLite -> DAO -> JSON (Recoge los datos de SQLite)
    ├── Almacenamiento.java          
    ├── AlmacenamientoJSON.java      # Lectura/escritura JSON
    ├── AlmacenamientoJSONMasivo.java# Escritura/escritura JSON
    ├── Almacenamiento_EN_CSV.java   # Lectura/escritura CSV
    ├── MigraCSVToJson.java          # Contrato de migración CSV -> JSON
    ├── Traductora.java              # Migración CSV -> JSON al arrancar
    ├── PruebaModelo.java            # Prueba del modelo de dominio
    ├── Pagos.java                   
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

## Capas

- **Base de datos:** `gasolinera.db` y los scripts de `sql/`. El esquema normalizado define estaciones, empleados, clientes, productos, ventas, líneas, pagos, devoluciones e incidencias. La tabla `historial_precio` se alimenta mediante el trigger `trg_historial_precio`.
- **Acceso a datos:** los DAO (`ClienteDAOSQLite`, `PagosDAOSQLite`) son el único punto que ejecuta SQL y usan la conexión compartida de `ConexionUnica`.
- **Almacenamiento:** `AlmacenamientoJSON`, `AlmacenamientoJSONMasivo` y `Almacenamiento_EN_CSV` implementan `Almacenamiento`(interfaz). Solo manejan ficheros; no abren conexiones.
- **Aplicación:** `Main` ofrece el menú, `Traductora` gestiona la migración inicial y `ExportadorSQLiteJSON` coordina el flujo SQLite → DAO → JSON.

## Flujo de exportación a JSON

1. `ExportadorSQLiteJSON` obtiene la conexión de `ConexionUnica`.
2. `ClienteDAOSQLite` y `PagosDAOSQLite` consultan SQLite y devuelven entidades.
3. `AlmacenamientoJSONMasivo` escribe `clientes.json` y `pagos.json` de forma ordenada.

## Estado real de la base de datos

Tras la ejecución original de `Conexion.primeraConexion()`, `gasolinera.db` contiene únicamente `clientes(id, nombre)` y está vacía. El esquema completo de `sql/01_esquema.sql` solo estará presente después de ejecutar los scripts con `sql/EjecutarScripts.java`. `ClienteDAOSQLite` amplía automáticamente `clientes` con `telefono` y `matricula` para poder trabajar con la entidad `Cliente` sin perder los datos existentes.

## Cómo leer esta documentación

- `AGENTS.md` manda; `CONTEXT.md` explica la estructura; `CONTEXT2.md` registra correcciones y lo que queda pendiente; `style.md` resume mi forma de trabajar. Los cuatro están en la raíz de `RA2-JDBC/`.
- `src/model/CONTEXT2.md.txt` es un borrador histórico con una propuesta de subpaquetes (`personas/`, `productos/`, `ventas/`, `instalaciones/`) que **no está aplicada**: los modelos están planos en `src/model/`.
- Las clases antiguas (`Conexion`, `ClienteDAO`, `PagosDAO`, `AlmacenamientoJSON`) se conservan por compatibilidad con el menú original; las versiones SQLite son `ConexionUnica`, `ClienteDAOSQLite`, `PagosDAOSQLite` y `AlmacenamientoJSONMasivo`.
