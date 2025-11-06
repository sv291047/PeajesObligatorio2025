package ort.da.peajes.peajes.modelo.entidades;

public class Habilitado extends EstadoPropietario {
    @Override public boolean puedeTransitar() { return true; }
    @Override public boolean aplicaBonificaciones() { return true; }
    @Override public boolean recibeNotificaciones() { return true; }
    @Override public String nombre() { return "HABILITADO"; }
}
