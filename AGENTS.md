# AGENTS.md — Proyecto Gasolinera JDBC

## OBJETIVO

Desarrollar una aplicación Java para gestionar una gasolinera con tienda, con acceso a datos mediante JDBC sobre SQLite, aplicando el patrón DAO y la exportación/importación de datos en JSON y CSV.

## INSTRUCCIONES

1. Cargar y configurar el proyecto y el driver JDBC en el entorno de desarrollo.
2. Ejecutar los scripts SQL (`sql/01_esquema.sql`, `sql/02_triggers.sql`, `sql/03_datos.sql`, `sql/04_comprobaciones.sql`) sobre `gasolinera.db`. Los scripts están en sintaxis SQLite. Los triggers **no crean tablas**: `trg_historial_precio` registra automáticamente los cambios de `precio_venta` en la tabla `historial_precio`.
3. Utilizar y probar las clases de almacenamiento en JSON y CSV: comprobar que los DAO obtienen los datos de SQLite, que la exportación genera `datos/clientes.json` y `datos/pagos.json` ordenados, y que la migración desde CSV funciona.
4. Ante cualquier duda o contradicción entre la documentación y el código, la IA debe preguntarme o corregirme, y dejar constancia de la corrección en `CONTEXT2.md`.

## ENTORNO DE DESARROLLO

- Lenguaje: Java 21 (JDK).
- Base de datos: SQLite (`gasolinera.db`).
- Conectividad: `sqlite-jdbc-3.45.1.0.jar`. **Dependencia obligatoria:** `slf4j-api` en el classpath; sin ella el driver no se inicializa (`NoClassDefFoundError: org/slf4j/LoggerFactory`).
- IDE: IntelliJ IDEA (módulo `Conexiones_BBDD.iml`).
- Ejecución de scripts: `sql/EjecutarScripts.java` acepta las rutas de los scripts como argumentos.

## PERMISOS

- Lectura, escritura y ejecución de archivos y de la base de datos SQLite.
- Acceso a los datos exclusivamente a través del patrón DAO.
- Lectura y escritura de `datos/*.json` y de los ficheros CSV (`clientes.csv`, `pagos_repostajes.csv`).

## DECISIONES CORREGIDAS (preguntas y respuestas)

1. **Importación/exportación JSON y CSV.** El flujo correcto es: los DAO piden los datos a SQLite → SQLite se los entrega → el almacenamiento JSON los recoge y los escribe ordenados en `clientes.json` y `pagos.json`. Antes los DAO leían y escribían JSON directamente; esa responsabilidad ahora está separada en `ExportadorSQLiteJSON` y `AlmacenamientoJSONMasivo`. Los CSV se mantienen como origen legacy que migra `Traductora`.
2. **Gestión de la conexión.** Una única `Connection` compartida durante todo el programa, gestionada por `ConexionUnica` (singleton). JDBC la usa para consultar; las clases JSON y CSV no necesitan conexión porque solo manejan ficheros. No se abre una conexión nueva por cada consulta.
3. **Control de transacciones.** Java mantiene el `autocommit` activo para consultas y altas simples. Las operaciones críticas (registrar ventas, pagos o devoluciones) deben agruparse con `setAutoCommit(false)`, `commit()` y `rollback()`. SQLite aporta las restricciones (`CHECK`, `FOREIGN KEY`) y los triggers (histórico de precios); los triggers no sustituyen a las transacciones.

> El estado real de implantación y la deuda técnica pendiente están documentados en `CONTEXT2.md`.

## ARCHIVOS DE TRABAJO Y ESTILO

- `AGENTS.md`, `CONTEXT.md`, `CONTEXT2.md`, `style.md` y `README.md` están en la raíz de `RA2-JDBC/`. El borrador antiguo `src/model/CONTEXT2.md.txt` no está vigente.
- `style.md` resume cómo trabajo: organización por capas, estilo del código y forma de revisar los cambios. Léelo antes de proponer nada.
- Si digo «no hagas nada» o «deshaz lo hecho», revierte tus cambios y espera confirmación antes de continuar.
- Cuando pida documentación, suelo dictar yo el contenido: añade solo lo que falte para entender, sin reescribir lo que ya está bien.
