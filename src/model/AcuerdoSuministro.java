package model;

/**
 * Acuerdo de suministro entre un proveedor y un producto.
 * Corresponde a la tabla {@code acuerdo_suministro}.
 */
public class AcuerdoSuministro {

    // ATRIBUTOS
    private int id;
    private int idProveedor;
    private int idProducto;
    private String referenciaProveedor;
    private double precioCompra; // Debe ser mayor que cero
    private int plazoEntregaDias; // Debe ser mayor o igual que cero

    // CONSTRUCTOR
    public AcuerdoSuministro(int id, int idProveedor, int idProducto, String referenciaProveedor,
                             double precioCompra, int plazoEntregaDias) {
        this.id = id;
        this.idProveedor = idProveedor;
        this.idProducto = idProducto;
        this.referenciaProveedor = referenciaProveedor;
        this.precioCompra = precioCompra;
        this.plazoEntregaDias = plazoEntregaDias;
    }

    // GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getReferenciaProveedor() {
        return referenciaProveedor;
    }

    public void setReferenciaProveedor(String referenciaProveedor) {
        this.referenciaProveedor = referenciaProveedor;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public int getPlazoEntregaDias() {
        return plazoEntregaDias;
    }

    public void setPlazoEntregaDias(int plazoEntregaDias) {
        this.plazoEntregaDias = plazoEntregaDias;
    }

    // STRING
    @Override
    public String toString() {
        return "id: " + id + ", idProveedor: " + idProveedor + ", idProducto: " + idProducto
                + ", referenciaProveedor: " + referenciaProveedor + ", precioCompra: " + precioCompra
                + ", plazoEntregaDias: " + plazoEntregaDias;
    }
}
