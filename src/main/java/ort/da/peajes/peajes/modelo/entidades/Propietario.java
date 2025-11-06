package ort.da.peajes.peajes.modelo.entidades;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Propietario extends UsuarioSistema {

    private EstadoPropietario estado = new Habilitado();

    private int saldo;
    private int saldoMinimoAlerta;

    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final List<Bonificacion> bonificaciones = new ArrayList<>();
    private final List<Notificacion> notificaciones = new ArrayList<>();

    private transient Vehiculo vehiculoEnContexto;
    private transient Puesto puestoEnContexto;
    private transient LocalDateTime fechaHoraEnContexto;
    private transient long transitosPreviosHoyMismoVehiculoYPuesto;

    // ----------------- Constructores -----------------
    public Propietario(String ci, String password, String nombre, int saldoInicial, int saldoMinimoAlerta) {
        super(ci, nombre, password);
        this.saldo = Math.max(0, saldoInicial);
        this.saldoMinimoAlerta = Math.max(0, saldoMinimoAlerta);
    }

    public Propietario() {
        super("", "", "");
    }

    // ----------------- Vehículos -----------------
    public void agregarVehiculo(Vehiculo v) {
        if (v == null || v.getMatricula() == null) return;
        for (Vehiculo actual : vehiculos) {
            if (actual.getMatricula() != null &&
                actual.getMatricula().equalsIgnoreCase(v.getMatricula())) {
                return; // ya existe
            }
        }
        vehiculos.add(v);
        try { v.setPropietario(this); } catch (Throwable ignored) {}
    }

    public void setVehiculos(List<Vehiculo> lista) {
        vehiculos.clear();
        if (lista != null) for (Vehiculo v : lista) agregarVehiculo(v);
    }

    public List<Vehiculo> getVehiculos() { return vehiculos; }

    // ----------------- Bonificaciones -----------------
    public void asignarBonificacion(Bonificacion bonif, Puesto puesto) {
        if (bonif == null || puesto == null) return;
        if (tieneBonificacionPara(puesto)) return;
        bonif.setNombrePuesto(puesto.getNombre());
        bonificaciones.add(bonif);
    }

    public boolean tieneBonificacionPara(Puesto puesto) {
        if (puesto == null) return false;
        for (Bonificacion b : bonificaciones) {
            if (b.getNombrePuesto() != null &&
                b.getNombrePuesto().equalsIgnoreCase(puesto.getNombre())) return true;
        }
        return false;
    }

    public Bonificacion obtenerBonificacionPara(Puesto puesto) {
        if (puesto == null) return null;
        for (Bonificacion b : bonificaciones) {
            if (b.getNombrePuesto() != null &&
                b.getNombrePuesto().equalsIgnoreCase(puesto.getNombre())) return b;
        }
        return null;
    }

    public List<Bonificacion> getBonificaciones() { return bonificaciones; }

    // ----------------- Saldo / Notificaciones -----------------
    public boolean debitarSiAlcanza(int monto) {
        if (monto < 0) return false;
        if (saldo >= monto) { saldo -= monto; return true; }
        return false;
    }

    public void debitar(int monto) {
        if (monto < 0) return;
        if (saldo < monto) throw new IllegalStateException("Saldo insuficiente: " + saldo);
        saldo -= monto;
    }

    public void acreditar(int monto) {
        if (monto >= 0) saldo += monto;
    }

    public boolean saldoPorDebajoDeAlerta() {
        return saldo < saldoMinimoAlerta;
    }

    public void notificar(Notificacion n) {
        if (n != null) notificaciones.add(n);
    }

    public void borrarNotificaciones() {
        notificaciones.clear();
    }

    public List<Notificacion> getNotificaciones() {
        return notificaciones;
    }

    // ----------------- Estado (State) -----------------
    public boolean puedeTransitar() { return estado.puedeTransitar(); }
    public boolean aplicaBonificaciones() { return estado.aplicaBonificaciones(); }
    public boolean recibeNotificaciones() { return estado.recibeNotificaciones(); }

    public String getEstado() { return estado.nombre(); }
    public EstadoPropietario getEstadoObj() { return estado; }
    public void setEstado(EstadoPropietario nuevo) { if (nuevo != null) this.estado = nuevo; }

    // ----------------- Getters básicos -----------------
    public int getSaldo() { return saldo; }
    public int getSaldoMinimoAlerta() { return saldoMinimoAlerta; }

    public void setSaldo(int saldo) { this.saldo = Math.max(0, saldo); }
    public void setSaldoMinimoAlerta(int saldoMinimoAlerta) {
        this.saldoMinimoAlerta = Math.max(0, saldoMinimoAlerta);
    }

    // ----------------- Contexto (Strategy) -----------------
    public Vehiculo getVehiculoEnContexto() { return vehiculoEnContexto; }
    public void setVehiculoEnContexto(Vehiculo v) { this.vehiculoEnContexto = v; }

    public Puesto getPuestoEnContexto() { return puestoEnContexto; }
    public void setPuestoEnContexto(Puesto p) { this.puestoEnContexto = p; }

    public LocalDateTime getFechaHoraEnContexto() { return fechaHoraEnContexto; }
    public void setFechaHoraEnContexto(LocalDateTime fh) { this.fechaHoraEnContexto = fh; }

    public long getTransitosPreviosHoyMismoVehiculoYPuesto() {
        return transitosPreviosHoyMismoVehiculoYPuesto;
    }
    public void setTransitosPreviosHoyMismoVehiculoYPuesto(long v) {
        this.transitosPreviosHoyMismoVehiculoYPuesto = v;
    }

    public void limpiarContextoBonificacion() {
        vehiculoEnContexto = null;
        puestoEnContexto = null;
        fechaHoraEnContexto = null;
        transitosPreviosHoyMismoVehiculoYPuesto = 0L;
    }

    @Override
    public String getNombreCompleto() {
        return nombre;
    }
}
