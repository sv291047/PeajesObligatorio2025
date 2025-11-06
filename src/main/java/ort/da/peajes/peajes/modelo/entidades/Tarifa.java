package ort.da.peajes.peajes.modelo.entidades;

public class Tarifa {
    private Puesto puesto;
    private String categoria; // "LIVIANO", "PESADO", "MOTO"
    private int monto;

    public Tarifa(Puesto puesto, String categoria, int monto) {
        this.puesto = puesto;
        this.categoria = categoria;
        this.monto = monto;
    }

    public Tarifa() { }

    public Puesto getPuesto() { return puesto; }
    public String getCategoria() { return categoria; }
    public int getMonto() { return monto; }
    public void setPuesto(Puesto puesto) { this.puesto = puesto; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setMonto(int monto) { this.monto = monto; }
}
