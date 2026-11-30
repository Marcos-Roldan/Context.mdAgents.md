package model;

import java.time.LocalDate;

/**
 * Inscripción de un cliente en una campaña promocional.
 * Corresponde a la tabla {@code inscripcion_campana}.
 */
public class InscripcionCampana {

    // ATRIBUTOS
    private int id;
    private int idCliente;
    private int idCampana;
    private LocalDate fechaInscripcion;

    // CONSTRUCTOR
    public InscripcionCampana(int id, int idCliente, int idCampana, LocalDate fechaInscripcion) {
        this.id = id;
        this.idCliente = idCliente;
        this.idCampana = idCampana;
        this.fechaInscripcion = fechaInscripcion;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdCampana() {
        return idCampana;
    }

    public void setIdCampana(int idCampana) {
        this.idCampana = idCampana;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", idCliente: " + idCliente + ", idCampana: " + idCampana
                + ", fechaInscripcion: " + fechaInscripcion;
    }
}
