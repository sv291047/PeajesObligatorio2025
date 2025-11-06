package ort.da.peajes.peajes.modelo.entidades;
import java.util.Date;

public class Sesion {
    private Date fechaIngreso = new Date();
    private Administrador administrador;
    private Propietario propietario;

    public Sesion(Administrador admin) {
        this.administrador = admin;
    }

    public Sesion(Propietario propietario) {
        this.propietario = propietario;
    }

    public Date getFechaIngreso() {
        return fechaIngreso;
    }

    public boolean esAdmin() {
        return administrador != null;
    }

    public Administrador getAdministrador() {
        return administrador;
    }

    public Propietario getPropietario() {
        return propietario;
    }
}
