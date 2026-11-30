import model.Cliente;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/**
 * Orquesta el flujo acordado: SQLite -> DAO -> AlmacenamientoJSON -> ficheros JSON.
 *
 * Uso:
 *   java ExportadorSQLiteJSON [ruta_bd] [directorio_salida]
 * Por defecto: gasolinera.db y datos/.
 */
public class ExportadorSQLiteJSON {

    private final Path archivoBD;
    private final Path directorioSalida;

    public ExportadorSQLiteJSON(Path archivoBD, Path directorioSalida) {
        this.archivoBD = archivoBD;
        this.directorioSalida = directorioSalida;
    }

    public void exportar() throws SQLException {
        // Una única conexión para todo el programa.
        ConexionUnica conexionUnica = ConexionUnica.instancia(archivoBD);

        ClienteDAOSQLite clientesDAO = new ClienteDAOSQLite(conexionUnica.getConexion());
        PagosDAOSQLite pagosDAO = new PagosDAOSQLite(conexionUnica.getConexion());

        List<Cliente> clientes = clientesDAO.listar();
        List<Pagos> pagos = pagosDAO.listar();

        clientes.sort(Comparator.comparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(Cliente::getId));
        pagos.sort(Comparator.comparing(Pagos::getFecha).reversed()
                .thenComparing(Comparator.comparingInt(Pagos::getId).reversed()));

        AlmacenamientoJSONMasivo almacenamiento = new AlmacenamientoJSONMasivo(directorioSalida);
        boolean okClientes = almacenamiento.escribirClientes(clientes);
        boolean okPagos = almacenamiento.escribirPagos(pagos);

        if (!okClientes || !okPagos) {
            throw new SQLException("No se pudieron escribir los ficheros JSON en "
                    + directorioSalida.toAbsolutePath());
        }

        System.out.println("Exportación completada:");
        System.out.println("  Clientes: " + clientes.size() + " -> "
                + directorioSalida.resolve("clientes.json").toAbsolutePath());
        System.out.println("  Pagos:    " + pagos.size() + " -> "
                + directorioSalida.resolve("pagos.json").toAbsolutePath());
    }

    public static void main(String[] args) {
        Path bd = args.length > 0 ? Path.of(args[0]) : Path.of("gasolinera.db");
        Path salida = args.length > 1 ? Path.of(args[1]) : Path.of("datos");
        try {
            new ExportadorSQLiteJSON(bd, salida).exportar();
        } catch (Exception e) {
            System.err.println("Error en la exportación: " + e.getMessage());
            System.exit(1);
        }
    }
}
