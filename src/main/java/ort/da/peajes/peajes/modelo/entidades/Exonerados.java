package ort.da.peajes.peajes.modelo.entidades;

public class Exonerados extends Bonificacion {

    public Exonerados() { super("Exonerados"); }

    @Override
    public int calcularDescuento(int montoBase, Propietario p, Puesto puesto) {
        return Math.max(0, montoBase); // 100%
    }
}
