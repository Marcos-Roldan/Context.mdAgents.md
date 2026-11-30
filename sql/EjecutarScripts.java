import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Lanza los scripts SQL sobre gasolinera.db
// Uso: java -cp "sqlite-jdbc-3.45.1.0.jar;slf4j-api-2.0.13.jar;out_scripts" EjecutarScripts sql/01_esquema.sql ...
public class EjecutarScripts {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Uso: java EjecutarScripts <script1.sql> [script2.sql ...]");
            return;
        }

        String url = "jdbc:sqlite:gasolinera.db";

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("No se encuentra el driver de SQLite: " + e.getMessage());
            System.exit(1);
        }

        try (Connection conexion = DriverManager.getConnection(url);
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute("PRAGMA foreign_keys = ON;");

            for (String ruta : args) {
                String contenido = Files.readString(Path.of(ruta), StandardCharsets.UTF_8);
                List<String> statements = separarSentencias(contenido);
                int ejecutadas = 0;

                for (String sql : statements) {
                    try {
                        boolean tieneResultado = sentencia.execute(sql);
                        if (tieneResultado) {
                            imprimirResultado(sentencia.getResultSet());
                        }
                        ejecutadas++;
                    } catch (SQLException e) {
                        System.err.println("ERROR en " + ruta + ":");
                        System.err.println(sql);
                        throw e;
                    }
                }
                System.out.println("OK -> " + ruta + " (" + ejecutadas + " sentencias)");
            }

        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            System.exit(1);
        }
    }

    // Separa las sentencias; respeta comillas, comentarios -- y BEGIN...END de los triggers
    private static List<String> separarSentencias(String sql) {
        List<String> resultado = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComilla = false;
        boolean enTrigger = false;

        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);

            if (c == '\'') {
                enComilla = !enComilla;
                actual.append(c);
                continue;
            }

            if (!enComilla && c == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-') {
                while (i < sql.length() && sql.charAt(i) != '\n') {
                    i++;
                }
                if (i < sql.length()) {
                    actual.append('\n');
                }
                continue;
            }

            if (!enComilla && c == ';') {
                actual.append(c);
                String sentencia = actual.toString().trim();
                String mayusculas = sentencia.toUpperCase(Locale.ROOT);

                if (mayusculas.startsWith("CREATE TRIGGER")) {
                    enTrigger = true;
                }
                boolean finTrigger = enTrigger && mayusculas.matches("(?s).*\\bEND\\s*;");

                if (!enTrigger || finTrigger) {
                    if (!sentencia.isEmpty()) {
                        resultado.add(sentencia);
                    }
                    actual.setLength(0);
                    enTrigger = false;
                }
                continue;
            }

            actual.append(c);
        }

        String ultima = actual.toString().trim();
        if (!ultima.isEmpty()) {
            resultado.add(ultima);
        }
        return resultado;
    }

    private static void imprimirResultado(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnas = meta.getColumnCount();

        StringBuilder cabecera = new StringBuilder();
        for (int i = 1; i <= columnas; i++) {
            if (i > 1) cabecera.append(" | ");
            cabecera.append(meta.getColumnLabel(i));
        }
        System.out.println(cabecera);

        int filas = 0;
        while (rs.next()) {
            StringBuilder fila = new StringBuilder();
            for (int i = 1; i <= columnas; i++) {
                if (i > 1) fila.append(" | ");
                fila.append(rs.getString(i));
            }
            System.out.println(fila);
            filas++;
        }
        System.out.println("(" + filas + " filas)");
    }
}
