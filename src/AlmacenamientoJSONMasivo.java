import model.Cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Escritura completa y ordenada de los ficheros JSON.
 *
 * A diferencia de {@link AlmacenamientoJSON}, que añade un registro cada vez,
 * esta clase reemplaza el fichero entero con la lista que le entrega el DAO.
 * Mantiene el contrato {@link Almacenamiento} y escapa comillas y barras inversas.
 */
public class AlmacenamientoJSONMasivo implements Almacenamiento {

    private final Path directorio;
    private final Path archivoClientes;
    private final Path archivoPagos;

    public AlmacenamientoJSONMasivo() {
        this(Path.of("datos"));
    }

    public AlmacenamientoJSONMasivo(Path directorio) {
        this.directorio = directorio;
        this.archivoClientes = directorio.resolve("clientes.json");
        this.archivoPagos = directorio.resolve("pagos.json");
        try {
            Files.createDirectories(directorio);
            if (Files.notExists(archivoClientes)) {
                Files.writeString(archivoClientes, "[]");
            }
            if (Files.notExists(archivoPagos)) {
                Files.writeString(archivoPagos, "[]");
            }
        } catch (IOException e) {
            System.out.println("Error al inicializar el almacenamiento JSON: " + e.getMessage());
        }
    }

    /* -------------------- contrato Almacenamiento -------------------- */

    @Override
    public List<Cliente> leerClientes() {
        List<Cliente> lista = new ArrayList<>();
        for (String objeto : objetos(archivoClientes)) {
            String nombre = texto(objeto, "nombre");
            if (nombre.isEmpty()) {
                continue;
            }
            lista.add(new Cliente(
                    entero(objeto, "id"),
                    nombre,
                    texto(objeto, "telefono"),
                    texto(objeto, "matricula")));
        }
        return lista;
    }

    @Override
    public List<Cliente> cargarCliente() {
        return leerClientes();
    }

    @Override
    public List<Cliente> cargarPago() {
        return List.of();
    }

    @Override
    public boolean escribirCliente(Cliente cliente) {
        List<Cliente> lista = leerClientes();
        lista.add(cliente);
        return escribirClientes(lista);
    }

    @Override
    public List<Pagos> leerPagos() {
        List<Pagos> lista = new ArrayList<>();
        for (String objeto : objetos(archivoPagos)) {
            if (entero(objeto, "id") <= 0) {
                continue;
            }
            lista.add(new Pagos(
                    entero(objeto, "id"),
                    entero(objeto, "id_cliente"),
                    LocalDate.parse(texto(objeto, "fecha")),
                    decimal(objeto, "importe"),
                    decimal(objeto, "litros"),
                    texto(objeto, "combustible")));
        }
        return lista;
    }

    @Override
    public boolean escribirPagos(Pagos pago) {
        List<Pagos> lista = leerPagos();
        lista.add(pago);
        return escribirPagos(lista);
    }

    /* -------------------- escritura masiva -------------------- */

    public boolean escribirClientes(List<Cliente> clientes) {
        List<String> objetos = new ArrayList<>();
        for (Cliente c : clientes) {
            objetos.add("{ \"id\": " + c.getId()
                    + ", \"nombre\": \"" + escapar(c.getNombre()) + "\""
                    + ", \"telefono\": \"" + escapar(c.getTelefono()) + "\""
                    + ", \"matricula\": \"" + escapar(c.getMatricula()) + "\" }");
        }
        return escribir(archivoClientes, objetos);
    }

    public boolean escribirPagos(List<Pagos> pagos) {
        List<String> objetos = new ArrayList<>();
        for (Pagos p : pagos) {
            objetos.add("{ \"id\": " + p.getId()
                    + ", \"id_cliente\": " + p.getId_cliente()
                    + ", \"fecha\": \"" + p.getFecha() + "\""
                    + ", \"importe\": " + p.getImporte()
                    + ", \"litros\": " + p.getLitros()
                    + ", \"combustible\": \"" + escapar(p.getCombustible()) + "\" }");
        }
        return escribir(archivoPagos, objetos);
    }

    public Path getDirectorio() {
        return directorio;
    }

    private boolean escribir(Path archivo, List<String> objetos) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < objetos.size(); i++) {
            sb.append("  ").append(objetos.get(i));
            if (i < objetos.size() - 1) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("]\n");
        try {
            Files.writeString(archivo, sb.toString());
            return true;
        } catch (IOException e) {
            System.out.println("Error al escribir " + archivo + ": " + e.getMessage());
            return false;
        }
    }

    /* -------------------- lectura JSON -------------------- */

    private static List<String> objetos(Path archivo) {
        List<String> resultado = new ArrayList<>();
        if (Files.notExists(archivo)) {
            return resultado;
        }
        try {
            String contenido = Files.readString(archivo).trim();
            if (contenido.length() < 2) {
                return resultado;
            }
            contenido = contenido.substring(1, contenido.length() - 1).trim();
            if (contenido.isEmpty()) {
                return resultado;
            }
            for (String objeto : contenido.split("\\},\\s*\\{")) {
                resultado.add(objeto);
            }
        } catch (IOException e) {
            System.out.println("Error al leer " + archivo + ": " + e.getMessage());
        }
        return resultado;
    }

    private static String texto(String objeto, String clave) {
        Pattern patron = Pattern.compile(
                "\"" + Pattern.quote(clave) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = patron.matcher(objeto);
        return matcher.find() ? desescapar(matcher.group(1)) : "";
    }

    private static int entero(String objeto, String clave) {
        String valor = numero(objeto, clave);
        try {
            return valor.isEmpty() ? 0 : Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static double decimal(String objeto, String clave) {
        String valor = numero(objeto, clave);
        try {
            return valor.isEmpty() ? 0 : Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String numero(String objeto, String clave) {
        Pattern patron = Pattern.compile(
                "\"" + Pattern.quote(clave) + "\"\\s*:\\s*([^,}\\s]+)");
        Matcher matcher = patron.matcher(objeto);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String desescapar(String valor) {
        return valor.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}
