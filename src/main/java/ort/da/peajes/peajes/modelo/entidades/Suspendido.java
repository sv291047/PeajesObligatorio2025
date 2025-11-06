package ort.da.peajes.peajes.modelo.entidades;

public class Suspendido extends EstadoPropietario {
    @Override public boolean puedeTransitar() { return false; }
    @Override public boolean aplicaBonificaciones() { return true; }
    @Override public boolean recibeNotificaciones() { return true; }
    @Override public String nombre() { return "SUSPENDIDO"; }
    @Override public String mensajeNoTransito() {
        return "El propietario del vehículo está suspendido, no puede realizar tránsitos";
    }
}