# style.md — Cómo trabajo yo en este proyecto

Este fichero está en la raíz de `RA2-JDBC/`, junto a `AGENTS.md`, `CONTEXT.md`, `CONTEXT2.md` y `README.md`. Resume mis decisiones y mi forma de trabajar para que la IA pueda seguir el mismo estilo.

## Dónde están mis archivos


AGENTS.md` | Raíz de `RA2-JDBC/` | Reglas, entorno, permisos y decisiones corregidas |
CONTEXT.md` | Raíz de `RA2-JDBC/` | Estructura del proyecto, capas y flujo de exportación |
CONTEXT2.md` | Raíz de `RA2-JDBC/` | Correcciones aplicadas, clases añadidas y deuda técnica |
style.md` | Raíz de `RA2-JDBC/` | Este resumen de cómo trabajo |
README.md` | Raíz de `RA2-JDBC/` | Pendiente de contenido propio |
src/model/CONTEXT2.md.txt` | `src/model/` | Borrador antiguo, **no vigente** | Borrado porque estaba mal, solo tenía las tablas de cómo se organizaba la carpeta.

El código va en `src/` y `src/model/`, los scripts en `sql/`, y los archivos generados en `datos/`.

## Cómo organizo el proyecto

- Trabajo por capas separadas: **SQLite** (`gasolinera.db` + scripts), **Java** (menú, DAO, modelo), **almacenamiento** (JSON/CSV) y **documentación** en la raíz.
- Hay una única `Connection` compartida (`ConexionUnica`). Las clases JSON y CSV no abren conexiones: solo manejan ficheros.
- El acceso a datos va siempre por DAO. El flujo correcto es SQLite → DAO → exportador JSON → `datos/clientes.json` y `datos/pagos.json`, ordenados.
- Los CSV (`clientes.csv`, `pagos_repostajes.csv`) son el origen legacy; `Traductora` los migra a JSON al arrancar si hace falta. Se leen desde la raíz, no desde `datos/`.
- Java controla el `autocommit` para consultas y altas simples, y usa `setAutoCommit(false)` / `commit()` / `rollback()` en operaciones críticas (ventas, pagos, devoluciones).
- SQLite aporta las restricciones (`CHECK`, `FOREIGN KEY`) y el trigger `trg_historial_precio`. Los triggers no crean tablas ni sustituyen a las transacciones.

## Cómo escribo el código

- Los modelos son POJOs en `src/model/`: campos privados, constructor, getters/setters y `toString()`.
- Nombres y comentarios en español, con los bloques `// ATRIBUTOS`, `// CONSTRUCTOR`, `// GETTERS Y SETTERS` y `// STRING`.
- Prefiero bucles clásicos para ordenar en los DAO, y métodos con nombres en español (`AltaCliente`, `ListarCliente`, `ConsultarPagos`, `TotalRecaudado`).
- Conservo las clases originales aunque añada una versión corregida; no borro trabajo previo sin preguntar.
- La documentación la escribo en Markdown limpio, sin entidades HTML, y uso tablas para registrar correcciones.

## Cómo trabajo contigo

- Si hay duda o contradicción entre la documentación y el código, quiero que me lo preguntes o me lo corrijas, y que quede constancia en `CONTEXT2.md`.
- Si digo «no hagas nada» o «deshaz lo hecho», revierte tus cambios y espera confirmación antes de continuar.
- Cuando pida documentación, suelo dictar yo el contenido: añade solo lo que falte para entender, sin reescribir lo que ya está bien.
- Prefiero que los cambios sean pequeños y verificables; dime qué has tocado y qué queda pendiente al final.
