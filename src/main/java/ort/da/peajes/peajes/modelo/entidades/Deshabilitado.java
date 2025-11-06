package ort.da.peajes.peajes.modelo.entidades;

public class Deshabilitado extends EstadoPropietario {
    @Override public boolean puedeTransitar() { return false; }
    @Override public boolean aplicaBonificaciones() { return true; }
    @Override public boolean recibeNotificaciones() { return true; }
    @Override public String nombre() { return "DESHABILITADO"; }
    @Override public boolean permiteIngresar() { return false; } // clave para login
    @Override public String mensajeNoTransito() {
        return "El propietario del vehículo está deshabilitado, no puede realizar tránsitos";
    }
}