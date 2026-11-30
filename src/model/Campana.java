package model;

import java.time.LocalDate;

/**
 * Campaña promocional. Corresponde a la tabla {@code campana}.
 */
public class Campana {

    // ATRIBUTOS
    private int id;
    private String codigoCampana; // Obligatorio y único
    private String nombre;
    private String descripcion; // Opcional
    private LocalDate fechaInicio;
    private LocalDate fechaFin; // Debe ser >= fechaInicio

    // CONSTRUCTOR
    public Campana(int id, String codigoCampana, String nombre, String descripcion,
                   LocalDate fechaInicio, LocalDate fechaFin) {
        this.id = id;
        this.codigoCampana = codigoCampana;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigoCampana() {
        return codigoCampana;
    }

    public void setCodigoCampana(String codigoCampana) {
        this.codigoCampana = codigoCampana;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", codigoCampana: " + codigoCampana + ", nombre: " + nombre
                + ", fechaInicio: " + fechaInicio + ", fechaFin: " + fechaFin;
    }
}
