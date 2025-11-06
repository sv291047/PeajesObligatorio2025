package ort.da.peajes.peajes.modelo.entidades;

public class Penalizado extends EstadoPropietario {
    @Override public boolean puedeTransitar() { return true; }
    @Override public boolean aplicaBonificaciones() { return false; }
    @Override public boolean recibeNotificaciones() { return false; }
    @Override public String nombre() { return "PENALIZADO"; }
   @Override public String mensajeNoTransito() {
       return "El propietario del vehículo está penalizado, no puede realizar tránsitos";
   }
}