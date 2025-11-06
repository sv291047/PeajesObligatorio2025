
package ort.da.peajes.peajes.modelo.entidades;

public abstract class EstadoPropietario {
    public abstract boolean puedeTransitar();
    public abstract boolean aplicaBonificaciones();
    public abstract boolean recibeNotificaciones();
    public abstract String nombre();

    // NUEVO: login propietario
    public boolean permiteIngresar() { return true; }

    // NUEVO: texto de bloqueo de tránsito (la letra pide estos mensajes)
    public String mensajeNoTransito() { return "No puede realizar tránsitos"; }
}
