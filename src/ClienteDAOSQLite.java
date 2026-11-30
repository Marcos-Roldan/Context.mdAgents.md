import model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * DAO de clientes que consulta SQLite usando la conexión compartida.
 *
 * Si la base de datos todavía tiene la tabla antigua {@code clientes(id, nombre)},
 * se amplía con {@code telefono} y {@code matricula} sin borrar las filas existentes.
 */
public class ClienteDAOSQLite {

    private final Connection conexion;

    public ClienteDAOSQLite(Connection conexion) throws SQLException {
        this.conexion = Objects.requireNonNull(conexion, "La conexión no puede ser nula");
        prepararTabla();
    }

    private void prepararTabla() throws SQLException {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE TABLE IF NOT EXISTS clientes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre TEXT NOT NULL)");
        }
        anadirColumnaSiFalta("telefono", "TEXT");
        anadirColumnaSiFalta("matricula", "TEXT");
    }

    private void anadirColumnaSiFalta(String columna, String tipo) throws SQLException {
        if (existeColumna(columna)) {
            return;
        }
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("ALTER TABLE clientes ADD COLUMN " + columna + " " + tipo);
        }
    }

    private boolean existeColumna(String columna) throws SQLException {
        try (Statement sentencia = conexion.createStatement();
             ResultSet columnas = sentencia.executeQuery("PRAGMA table_info(clientes)")) {
            while (columnas.next()) {
                if (columna.equalsIgnoreCase(columnas.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Inserta un cliente y devuelve el id generado por SQLite. */
    public int insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, telefono, matricula) VALUES (?, ?, ?)";
        cliente.setMatricula(cliente.getMatricula().toUpperCase());
        try (PreparedStatement sentencia = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getTelefono());
            sentencia.setString(3, cliente.getMatricula());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    cliente.setId(id);
                    return id;
                }
            }
        }
        try (Statement sentencia = conexion.createStatement();
             ResultSet ultimo = sentencia.executeQuery("SELECT last_insert_rowid()")) {
            ultimo.next();
            return ultimo.getInt(1);
        }
    }

    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT id, nombre, telefono, matricula FROM clientes " +
                "ORDER BY nombre COLLATE NOCASE, id";
        List<Cliente> clientes = new ArrayList<>();
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {
            while (filas.next()) {
                clientes.add(mapear(filas));
            }
        }
        return clientes;
    }

    public List<Cliente> buscar(String texto) throws SQLException {
        String sql = "SELECT id, nombre, telefono, matricula FROM clientes " +
                "WHERE LOWER(nombre) LIKE ? OR LOWER(telefono) LIKE ? OR LOWER(matricula) LIKE ? " +
                "ORDER BY nombre COLLATE NOCASE, id";
        String patron = "%" + texto.toLowerCase() + "%";
        List<Cliente> clientes = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            sentencia.setString(3, patron);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    clientes.add(mapear(filas));
                }
            }
        }
        return clientes;
    }

    public Optional<Cliente> porId(int id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT id, nombre, telefono, matricula FROM clientes WHERE id = ?")) {
            sentencia.setInt(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (filas.next()) {
                    return Optional.of(mapear(filas));
                }
            }
        }
        return Optional.empty();
    }

    public boolean existeMatricula(String matricula) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT 1 FROM clientes WHERE UPPER(matricula) = ? LIMIT 1")) {
            sentencia.setString(1, matricula.toUpperCase());
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next();
            }
        }
    }

    public int contar() throws SQLException {
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery("SELECT COUNT(*) FROM clientes")) {
            filas.next();
            return filas.getInt(1);
        }
    }

    private static Cliente mapear(ResultSet filas) throws SQLException {
        return new Cliente(
                filas.getInt("id"),
                texto(filas.getString("nombre")),
                texto(filas.getString("telefono")),
                texto(filas.getString("matricula")));
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
