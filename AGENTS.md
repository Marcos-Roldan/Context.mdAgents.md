AGENTS.md — Proyecto Gasolinera JDBC

OBJETIVO

Hacer una aplicación en JAVA para programar una gasolinera, que está conectada a SQLite mediante JDBC, usando el patrón DAO y trabajo con datos en JSON y CSV.

INSTRUCCIONES

1. Cargo y dejo configurado el proyecto y el driver JDBC en el entorno de desarrollo.
2. Ejecuto cada uno de los scripts SQL (01_esquema.sql, 02_triggers.sql, 03_datos.sql, 04_comprobaciones.sql) sobre `gasolinera.db`(es la base de datos SQLite a la que conecta la aplicación Java). Los scripts están en sintaxis SQLite. Los triggers no crea tablas sino que reacciona cuando ocurre algo en una tabla que ya existe: `trg_historial_precio` registra automáticamente los cambios de `precio_venta` en la tabla `historial_precio`.
3. Utilizar y probar las clases de almacenamiento en JSON y CSV: comprobar que los DAO obtienen los datos de SQLite, que la exportación genera `datos/clientes.json` y `datos/pagos.json` ordenados, y que la migración desde CSV funciona.
4. Ante cualquier duda o contradicción entre la documentación y el código, la IA debe preguntarme o corregirme, y dejar constancia de la corrección en `CONTEXT2.md`.

ENTORNO DE DESARROLLO

- Lenguaje: Java 21.
- Base de datos: SQLite (`gasolinera.db`).
- Conectividad: `sqlite-jdbc-3.45.1.0.jar`. Dependencia obligatoria: `slf4j-api` (es portable y ordenado, permite cambiar de BBDD o actualizar el driver sin volver a poner el código de JAVA); sin ella el driver no se inicializa.
- IDE: IntelliJ IDEA.

PERMISOS

- Leer, escribir y ejecutar archivos y trabajar (me refiero a conectarme con la BBDD SQlite) con la base de datos SQLite
- Acceso a los datos (leer, escribir, ejecutar, ...) solo a través del patrón DAO.
- Lectura y escritura de `datos/*.json` y de los ficheros CSV (`clientes.csv`, `pagos_repostajes.csv`). Solo de JSON y CSV, de SQLite no tiene permisos.

DECISIONES CORREGIDAS (preguntas y respuestas)

1. Exportar de SQLite a JSON: primero un DAO (como ClienteDAOSQLite o PagosDAOSQLite) pide los datos a SQLite y SQLite se los devuelve. Después, ExportadorSQLiteJSON recoge esos datos y AlmacenamientoJSONMasivo los escribe ordenados en clientes.json y pagos.json. Antes los DAO hacían también la escritura en JSON; ahora cada clase tiene que hacer una cosa.
Migrar de CSV a JSON: los archivos CSV (clientes.csv, pagos_repostajes.csv) los lee y transforma a formato JSON la clase Traductora.

2. Gestión de la conexión. Una única CONEXIÓN (ConexionUnica.java) compartida durante todo el programa. JDBC la usa para consultar; las clases JSON y CSV no necesitan conexión porque solo manejan ficheros. No se abre una conexión nueva por cada consulta.

Lo que ya está funcionando y lo que falta por terminar o arreglar está apuntado en CONTEXT2.md.

ARCHIVOS DE TRABAJO Y ESTILO

- `AGENTS.md`, `CONTEXT.md`, `CONTEXT2.md`, `style.md` y `README.md` están en la raíz de `RA2-JDBC/`. El borrador antiguo `src/model/CONTEXT2.md.txt` no está vigente (lo he borrado).
- `style.md` resume cómo trabajo: organizació, estilo del código y forma de revisar los cambios. Léelo antes de proponer nada.
- Si digo «no hagas nada» o «deshaz lo hecho», revierte tus cambios y espera confirmación antes de continuar.
- Cuando pida documentación, suelo dictar yo el contenido: añade solo lo que falte para entender, sin reescribir lo que ya está bien.
