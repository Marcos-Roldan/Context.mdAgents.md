package model;

import java.time.LocalDate;

/**
 * Tarjeta de fidelización. Corresponde a la tabla {@code tarjeta_fidelizacion}.
 * Una tarjeta puede estar sin asignar, por eso fechaAsignacion e idCliente son nulos.
 */
public class TarjetaFidelizacion {

    // ATRIBUTOS
    private int id;
    private String numeroTarjeta; // Obligatorio y único
    private LocalDate fechaEmision; // Obligatoria
    private LocalDate fechaAsignacion; // Opcional: null si la tarjeta está sin asignar
    private Integer idCliente; // Opcional: null si la tarjeta está sin asignar

    // CONSTRUCTOR
    public TarjetaFidelizacion(int id, String numeroTarjeta, LocalDate fechaEmision,
                               LocalDate fechaAsignacion, Integer idCliente) {
        this.id = id;
        this.numeroTarjeta = numeroTarjeta;
        this.fechaEmision = fechaEmision;
        this.fechaAsignacion = fechaAsignacion;
        this.idCliente = idCliente;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDate fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", numeroTarjeta: " + numeroTarjeta + ", fechaEmision: " + fechaEmision
                + ", fechaAsignacion: " + fechaAsignacion + ", idCliente: " + idCliente;
    }
}
