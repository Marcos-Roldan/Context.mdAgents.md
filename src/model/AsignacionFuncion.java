package model;

import java.time.LocalDate;

/**
 * Histórico de funciones asignadas a un empleado.
 * Corresponde a la tabla {@code asignacion_funcion}.
 */
public class AsignacionFuncion {

    // ATRIBUTOS
    private int id;
    private int idEmpleado;
    private String tipoFuncion; // CAJERO, EXPENDEDOR, RESPONSABLE_TIENDA, JEFE_ESTACION
    private LocalDate fechaInicio;
    private LocalDate fechaFin; // Opcional: null mientras la función siga activa
    private Double limiteDevolucion; // Opcional
    private String numAcreditacion; // Opcional
    private LocalDate caducidadAcreditacion; // Opcional
    private Double presupuestoCompras; // Opcional
    private Integer nivelAutorizacion; // Opcional

    // CONSTRUCTOR
    public AsignacionFuncion(int id, int idEmpleado, String tipoFuncion, LocalDate fechaInicio,
                             LocalDate fechaFin, Double limiteDevolucion, String numAcreditacion,
                             LocalDate caducidadAcreditacion, Double presupuestoCompras,
                             Integer nivelAutorizacion) {
        this.id = id;
        this.idEmpleado = idEmpleado;
        this.tipoFuncion = tipoFuncion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.limiteDevolucion = limiteDevolucion;
        this.numAcreditacion = numAcreditacion;
        this.caducidadAcreditacion = caducidadAcreditacion;
        this.presupuestoCompras = presupuestoCompras;
        this.nivelAutorizacion = nivelAutorizacion;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getTipoFuncion() {
        return tipoFuncion;
    }

    public void setTipoFuncion(String tipoFuncion) {
        this.tipoFuncion = tipoFuncion;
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

    public Double getLimiteDevolucion() {
        return limiteDevolucion;
    }

    public void setLimiteDevolucion(Double limiteDevolucion) {
        this.limiteDevolucion = limiteDevolucion;
    }

    public String getNumAcreditacion() {
        return numAcreditacion;
    }

    public void setNumAcreditacion(String numAcreditacion) {
        this.numAcreditacion = numAcreditacion;
    }

    public LocalDate getCaducidadAcreditacion() {
        return caducidadAcreditacion;
    }

    public void setCaducidadAcreditacion(LocalDate caducidadAcreditacion) {
        this.caducidadAcreditacion = caducidadAcreditacion;
    }

    public Double getPresupuestoCompras() {
        return presupuestoCompras;
    }

    public void setPresupuestoCompras(Double presupuestoCompras) {
        this.presupuestoCompras = presupuestoCompras;
    }

    public Integer getNivelAutorizacion() {
        return nivelAutorizacion;
    }

    public void setNivelAutorizacion(Integer nivelAutorizacion) {
        this.nivelAutorizacion = nivelAutorizacion;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", idEmpleado: " + idEmpleado + ", tipoFuncion: " + tipoFuncion
                + ", fechaInicio: " + fechaInicio + ", fechaFin: " + fechaFin;
    }
}
