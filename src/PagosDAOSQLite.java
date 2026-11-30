import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * DAO de pagos/repostajes sobre SQLite.
 *
 * Usa la tabla puente {@code pagos_repostaje}, con las mismas columnas que la
 * entidad {@link Pagos} y el formato exportado a JSON/CSV. No sustituye a la
 * tabla normalizada {@code pago} del esquema completo de {@code sql/01_esquema.sql}.
 */
public class PagosDAOSQLite {

    private final Connection conexion;

    public PagosDAOSQLite(Connection conexion) throws SQLException {
        this.conexion = Objects.requireNonNull(conexion, "La conexión no puede ser nula");
        prepararTabla();
    }

    private void prepararTabla() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pagos_repostaje (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_cliente INTEGER NOT NULL, " +
                "fecha TEXT NOT NULL, " +
                "importe NUMERIC NOT NULL CHECK (importe > 0), " +
                "litros NUMERIC NOT NULL CHECK (litros > 0), " +
                "combustible TEXT NOT NULL, " +
                "FOREIGN KEY (id_cliente) REFERENCES clientes(id))";
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(sql);
        }
    }

    public int insertar(Pagos pago) throws SQLException {
        String sql = "INSERT INTO pagos_repostaje " +
                "(id_cliente, fecha, importe, litros, combustible) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, pago.getId_cliente());
            sentencia.setString(2, pago.getFecha().toString());
            sentencia.setDouble(3, pago.getImporte());
            sentencia.setDouble(4, pago.getLitros());
            sentencia.setString(5, pago.getCombustible());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    pago.setId(id);
                    return id;
                }
            }
        }
        return 0;
    }

    /** Devuelve los pagos ordenados por fecha descendente y, a igual fecha, por id descendente. */
    public List<Pagos> listar() throws SQLException {
        String sql = "SELECT id, id_cliente, fecha, importe, litros, combustible " +
                "FROM pagos_repostaje ORDER BY fecha DESC, id DESC";
        List<Pagos> pagos = new ArrayList<>();
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {
            while (filas.next()) {
                pagos.add(new Pagos(
                        filas.getInt("id"),
                        filas.getInt("id_cliente"),
                        LocalDate.parse(filas.getString("fecha")),
                        filas.getDouble("importe"),
                        filas.getDouble("litros"),
                        filas.getString("combustible")));
            }
        }
        return pagos;
    }

    public List<Pagos> porCliente(int idCliente) throws SQLException {
        String sql = "SELECT id, id_cliente, fecha, importe, litros, combustible " +
                "FROM pagos_repostaje WHERE id_cliente = ? ORDER BY fecha DESC, id DESC";
        List<Pagos> pagos = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    pagos.add(new Pagos(
                            filas.getInt("id"),
                            filas.getInt("id_cliente"),
                            LocalDate.parse(filas.getString("fecha")),
                            filas.getDouble("importe"),
                            filas.getDouble("litros"),
                            filas.getString("combustible")));
                }
            }
        }
        return pagos;
    }

    public double totalRecaudado() throws SQLException {
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(
                     "SELECT COALESCE(SUM(importe), 0) FROM pagos_repostaje")) {
            filas.next();
            return filas.getDouble(1);
        }
    }
}
