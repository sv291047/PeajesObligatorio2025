package ort.da.peajes.peajes.modelo.entidades;

public class Frecuentes extends Bonificacion {

    public Frecuentes() { super("Frecuentes"); }

    @Override
    public int calcularDescuento(int montoBase, Propietario p, Puesto puesto) {
        long previos = p.getTransitosPreviosHoyMismoVehiculoYPuesto(); // del CONTEXTO
        return previos >= 1 ? (montoBase * 50) / 100 : 0;
    }
}
