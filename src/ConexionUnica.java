import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Única conexión JDBC compartida por todo el programa.
 *
 * Las clases que solo manejan ficheros (JSON/CSV) no necesitan esta conexión:
 * la usan exclusivamente los DAO para hablar con SQLite.
 */
public final class ConexionUnica {

    private static ConexionUnica instancia;

    private final Connection conexion;

    private ConexionUnica(Path archivo) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Falta el driver SQLite (sqlite-jdbc-3.45.1.0.jar).", e);
        } catch (LinkageError e) {
            throw new SQLException(
                    "Falta slf4j-api en el classpath: el driver SQLite no puede inicializarse.", e);
        }

        this.conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath());
        try (Statement configuracion = conexion.createStatement()) {
            configuracion.execute("PRAGMA foreign_keys = ON;");
        }
    }

    /** Devuelve siempre la misma conexión mientras siga abierta. */
    public static synchronized ConexionUnica instancia(Path archivo) throws SQLException {
        if (instancia == null || instancia.getConexion().isClosed()) {
            instancia = new ConexionUnica(archivo);
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexion;
    }

    public boolean estaAbierta() {
        try {
            return !conexion.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /** Solo debe llamarse al cerrar la aplicación. */
    public synchronized void cerrar() throws SQLException {
        if (!conexion.isClosed()) {
            conexion.close();
        }
        instancia = null;
    }
}
