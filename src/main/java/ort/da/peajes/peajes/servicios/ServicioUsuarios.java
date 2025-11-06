package ort.da.peajes.peajes.servicios;
import ort.da.peajes.peajes.exepciones.*;
import ort.da.peajes.peajes.modelo.entidades.Administrador;
import ort.da.peajes.peajes.modelo.entidades.Propietario;

public class ServicioUsuarios {

    private static ServicioUsuarios instancia = new ServicioUsuarios();
    public static ServicioUsuarios getInstancia() { return instancia; }
    private ServicioUsuarios() { }

    private ServicioPropietario servicioPropietario = ServicioPropietario.getInstancia();

    // Admin "hardcodeado" para pruebas (misma idea que Agenda)
    private String adminUsuario = "admin";
    private String adminPass = "admin";

    // ------------ ADMIN ------------
    public boolean loginAdmin(String usuario, String pass) {
        return adminUsuario.equals(usuario) && adminPass.equals(pass);
    }

    /** Devuelve el Administrador si las credenciales son correctas, o lanza PeajeException. */
    public Administrador autenticarAdmin(String usuario, String pass) throws PeajeException {
        if (!loginAdmin(usuario, pass)) {
            throw new PeajeException("Usuario o contraseña inválidos.");
        }
        // Si tenés admins en memoria, retorná el que corresponda.
        return new Administrador(usuario, pass, "Administrador del sistema");
    }

    // ------------ PROPIETARIO ------------
    /** Boolean simple de login de propietario (si lo necesitás en otros lugares). */
    public boolean loginPropietario(String ci, String pass) {
        Propietario p = servicioPropietario.buscarPorCi(ci);
        return p != null && p.getPassword() != null && p.getPassword().equals(pass);
    }

public Propietario autenticarPropietario(String ci, String pass) {
    Propietario p = servicioPropietario.buscarPorCi(ci);
    if (p == null || p.getPassword() == null || !p.getPassword().equals(pass)) {
        throw new PeajeException("Acceso denegado");
    }
    if (!p.getEstadoObj().permiteIngresar()) {
        throw new PeajeException("Usuario deshabilitado, no puede ingresar al sistema");
    }
    return p;
}

    // (Opcional) Si luego manejás admins por CI:
    public Administrador buscarAdminPorCi(String ci) {
        // Implementá si precargás admins en memoria; por ahora, sin fuente de datos real:
        return null;
    }
}
