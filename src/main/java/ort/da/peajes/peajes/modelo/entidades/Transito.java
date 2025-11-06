package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDateTime;

public class Transito {
    private LocalDateTime fechaHora;
    private Puesto puesto;
    private Vehiculo vehiculo;
    private int montoBase;
    private String bonificacionAplicada;
    private int montoDescuento;
    private int montoPagado;

    public Transito(LocalDateTime fechaHora, Puesto puesto, Vehiculo vehiculo, int montoBase) {
        this.fechaHora = fechaHora;
        this.puesto = puesto;
        this.vehiculo = vehiculo;
        this.montoBase = Math.max(0, montoBase);
        this.bonificacionAplicada = null;
        this.montoDescuento = 0;
        this.montoPagado = this.montoBase;
    }

    public Transito() { }

    /**
     * Aplica la bonificación en el contexto actual.
     * - Si no hay bonificación o el estado del propietario no permite bonificar, no descuenta.
     * - Clampea el descuento a [0, montoBase].
     */
    public void aplicarBonificacion(Bonificacion bonif, Propietario propietario) {
        if (bonif == null || propietario == null || !propietario.aplicaBonificaciones()) {
            bonificacionAplicada = null;
            montoDescuento = 0;
            montoPagado = montoBase;
            return;
        }
        int desc = bonif.calcularDescuento(montoBase, propietario, puesto);
        if (desc < 0) desc = 0;
        if (desc > montoBase) desc = montoBase;

        bonificacionAplicada = bonif.nombre(); // <--- antes era getNombre()
        montoDescuento = desc;
        montoPagado = montoBase - desc;
    }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public Puesto getPuesto() { return puesto; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public int getMontoBase() { return montoBase; }
    public String getBonificacionAplicada() { return bonificacionAplicada; }
    public int getMontoDescuento() { return montoDescuento; }
    public int getMontoPagado() { return montoPagado; }

    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public void setPuesto(Puesto puesto) { this.puesto = puesto; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public void setMontoBase(int montoBase) {
        this.montoBase = Math.max(0, montoBase);
        // si cambiás el monto base después, mantené consistencia
        if (montoDescuento > this.montoBase) {
            montoDescuento = this.montoBase;
        }
        montoPagado = this.montoBase - montoDescuento;
    }
}
