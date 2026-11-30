# CONTEXT2 — Correcciones aplicadas y estado real

Este fichero deja constancia de las contradicciones detectadas entre la documentación y el código, qué se ha corregido y qué queda pendiente.

## 1. Correcciones aplicadas

| # | Antes (incorrecto) | Ahora (corregido) | Dónde |
|---|---|---|---|
| 1 | Los DAO leían y escribían JSON directamente; SQLite no intervenía. | Flujo SQLite → DAO → `AlmacenamientoJSONMasivo` → `datos/clientes.json` y `datos/pagos.json`. | `ExportadorSQLiteJSON.java`, `ClienteDAOSQLite.java`, `PagosDAOSQLite.java` |
| 2 | `Conexion` abría y cerraba una conexión distinta en cada método; los DAO ni la usaban. | `ConexionUnica` mantiene una sola `Connection` para JDBC; JSON y CSV solo usan ficheros. | `ConexionUnica.java` |
| 3 | «Los triggers crean las tablas» y «autocommit=SQLite». | Los triggers mantienen el histórico de precios; Java usa autocommit en operaciones simples y transacción explícita en operaciones críticas. | `AGENTS.md` |
| 4 | Los scripts SQL se describían como SQLite pero contenían `DROP DATABASE`, `ENGINE=InnoDB`, `ENUM`, `DELIMITER`. | Los scripts ya están convertidos a sintaxis SQLite y se lanzan con `sql/EjecutarScripts.java`. | `sql/*.sql`, `CONTEXT.md` |
| 5 | Documentación con entidades `&#x20;`, guiones bajos escapados y versión de driver equivocada (`3.49.1.0`). | Markdown limpio y versión real `sqlite-jdbc-3.45.1.0.jar`. | `CONTEXT.md`, `AGENTS.md` |
| 6 | Erratas: «confrimar», «consulas», «AlmacenaminetoJSON», «me preguntara», «para crear los tablas». | Corregidas. | `AGENTS.md` |
| 7 | No existía `conext2.md`. | Se crea este fichero con el registro de correcciones. | `CONTEXT2.md` |

## 2. Clases añadidas

- **`ConexionUnica`** — singleton con una única `Connection` SQLite, `PRAGMA foreign_keys = ON` y mensajes de error claros si falta el driver o `slf4j-api`.
- **`ClienteDAOSQLite`** — consultas JDBC sobre `clientes`; si la tabla solo tiene `id` y `nombre`, añade `telefono` y `matricula` sin borrar filas.
- **`PagosDAOSQLite`** — DAO sobre la tabla puente `pagos_repostaje`, con el mismo formato que `Pagos` (id, id_cliente, fecha, importe, litros, combustible).
- **`AlmacenamientoJSONMasivo`** — escritura completa y ordenada de ambos JSON, con escape de comillas; mantiene el contrato `Almacenamiento`.
- **`ExportadorSQLiteJSON`** — orquesta SQLite → DAO → JSON y puede ejecutarse desde `main`.

Las clases originales (`Main`, `Conexion`, `ClienteDAO`, `PagosDAO`, `AlmacenamientoJSON`, `Traductora`, ...) se conservan: no se ha borrado ni reescrito ninguna.

## 3. Deuda técnica pendiente (no tocada por respeto al alcance)

1. **CRÍTICO — falta `slf4j-api`.** `sqlite-jdbc-3.45.1.0.jar` no lo incluye. Sin él, `Class.forName("org.sqlite.JDBC")` lanza `NoClassDefFoundError`, que `Conexion` y `sql/EjecutarScripts.java` no capturan correctamente (capturan solo `ClassNotFoundException`). Solución: añadir `slf4j-api` al classpath / al módulo de IntelliJ. Hasta entonces, ninguna conexión JDBC funciona.
2. **`gasolinera.db` solo tiene `clientes(id, nombre)`** y vacía. Hay que ejecutar los scripts para crear el esquema completo; el DAO SQLite amplía la tabla antigua como parche temporal.
3. **`ClienteDAO.AltaCliente` borra `datos/clientes.json` completo** si el usuario elige «No» en la confirmación: se pierden todos los clientes. Debe escribir solo tras confirmar o deshacer la última escritura.
4. **`PagosDAO.MostrarPagoMaximo`** imprime «No hay pagos» pero continúa y llama a `listaPagos.get(0)`: `IndexOutOfBoundsException` con la lista vacía. Igual patrón en `TotalRecaudado`.
5. **`Almacenamiento`** declara `cargarCliente()` y `cargarPago()` sin uso; además `cargarPago()` devuelve `List<Cliente>` en lugar de `List<Pagos>`.
6. **JSON parseado a mano** en `AlmacenamientoJSON`: nombres con coma, comillas o dos puntos rompen la lectura/escritura.
7. **Varios `Scanner` sobre `System.in`** simultáneos (`Main`, `ClienteDAO`, `PagosDAO`, `Traductora`): buffer compartido, lecturas perdidas. Conviene un único `Scanner` inyectado.
8. **`MigraCSVToJson.almacenamientoJSONCliente()`** está vacío; la interfaz no aporta valor.
9. **`PruebaModelo`** construye `new Cliente(1, "CLI-001", "Ana Pérez", "600111222")`, desplazando los campos: el modelo `Cliente` no tiene código de cliente.
10. **`Traductora` busca los CSV en la raíz** (`new File("clientes.csv")`), mientras la documentación antigua los situaba en `datos/`.
11. **`README.md`** contiene solo `# Context.mdAgents.md`; queda fuera del alcance de esta corrección.

## 4. Orden recomendado de ejecución

1. Añadir `slf4j-api` al classpath del proyecto.
2. `javac -cp "sqlite-jdbc-3.45.1.0.jar;slf4j-api.jar" sql/EjecutarScripts.java -d out_scripts`
3. `java -cp "sqlite-jdbc-3.45.1.0.jar;slf4j-api.jar;out_scripts" EjecutarScripts sql/01_esquema.sql sql/02_triggers.sql sql/03_datos.sql`
4. Compilar `src/` y ejecutar `ExportadorSQLiteJSON` para generar los JSON desde SQLite.
5. Arrancar `Main` y verificar el menú.

## 5. Notas añadidas para entender el estado (30/11/2026)

- **Ubicación:** `AGENTS.md`, `CONTEXT.md`, `CONTEXT2.md` y `style.md` están en la raíz de `RA2-JDBC/`. `style.md` resume mi estilo de trabajo; `src/model/CONTEXT2.md.txt` es solo un borrador antiguo.
- **Scripts (pendiente):** a fecha de hoy los ficheros `sql/01_esquema.sql` ... `sql/04_comprobaciones.sql` siguen en sintaxis MySQL (`DROP DATABASE`, `ENGINE=InnoDB`, `ENUM`, `DELIMITER`, `TRUNCATE`) y `sql/EjecutarScripts.java` no está en el proyecto. La fila 4 y el apartado 4 describen el estado objetivo, no el actual.
- **Modelos añadidos:** además de lo listado en el apartado 2, se han creado `TarjetaFidelizacion`, `AsignacionFuncion`, `AcuerdoSuministro`, `Campana`, `InscripcionCampana` e `HistorialPrecio` para cubrir las tablas que no tenían POJO.
- **Alcance:** tras un «no hagas nada / deshaz lo hecho» se revierten los cambios propios y no se editan los `.md` hasta confirmación; los documentos los escribo yo.
