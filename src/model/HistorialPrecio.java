package model;

import java.time.LocalDateTime;

/**
 * Registro histórico de los cambios de precio de un producto.
 * Corresponde a la tabla {@code historial_precio}, alimentada por el trigger
 * {@code trg_historial_precio} cuando cambia precio_venta.
 */
public class HistorialPrecio {

    // ATRIBUTOS
    private int id;
    private int idProducto;
    private double precioAnterior;
    private double precioNuevo;
    private LocalDateTime fechaCambio;

    // CONSTRUCTOR
    public HistorialPrecio(int id, int idProducto, double precioAnterior, double precioNuevo,
                           LocalDateTime fechaCambio) {
        this.id = id;
        this.idProducto = idProducto;
        this.precioAnterior = precioAnterior;
        this.precioNuevo = precioNuevo;
        this.fechaCambio = fechaCambio;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public double getPrecioAnterior() {
        return precioAnterior;
    }

    public void setPrecioAnterior(double precioAnterior) {
        this.precioAnterior = precioAnterior;
    }

    public double getPrecioNuevo() {
        return precioNuevo;
    }

    public void setPrecioNuevo(double precioNuevo) {
        this.precioNuevo = precioNuevo;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(LocalDateTime fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", idProducto: " + idProducto + ", precioAnterior: " + precioAnterior
                + ", precioNuevo: " + precioNuevo + ", fechaCambio: " + fechaCambio;
    }
}
