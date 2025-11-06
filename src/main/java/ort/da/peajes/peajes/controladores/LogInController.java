package ort.da.peajes.peajes.controladores;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import ort.da.peajes.peajes.exepciones.*;
import ort.da.peajes.peajes.modelo.entidades.Administrador;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;

@RestController
@RequestMapping("/acceso")
public class LogInController {

    // --- claves de sesión
    private static final String SESION_ADMIN = "usuarioAdmin";
    private static final String SESION_APP   = "sesion"; // guardamos CI del propietario

    // ================== LOGIN ADMIN ==================
    @PostMapping("/loginAdmin")
    public List<Respuesta> loginAdmin(HttpSession http,
                                      @RequestParam String nombre,
                                      @RequestParam String contrasenia) {
        try {
            Administrador admin = FachadaPeajes.getInstancia().loginAdministrador(nombre, contrasenia);
            http.setAttribute(SESION_ADMIN, admin);
            return Respuesta.lista(new Respuesta("loginExitoso", "menuAdmin.html"));
        } catch (PeajeException e) {
            return Respuesta.lista(new Respuesta("errorLogin", e.getMessage()));
        }
    }

    @PostMapping("/logoutAdmin")
    public List<Respuesta> logoutAdmin(HttpSession http) {
        if (http.getAttribute(SESION_ADMIN) != null) {
            http.removeAttribute(SESION_ADMIN);
        }
        http.invalidate();
        return Respuesta.lista(new Respuesta("usuarioNoAutenticado", "index.html"));
    }

    // ================== LOGIN PROPIETARIO ==================
    @PostMapping("/loginApp")
    public List<Respuesta> loginApp(HttpSession http,
                                    @RequestParam String nombre,         // aquí va el CI
                                    @RequestParam String contrasenia) {
        try {
            Propietario p = FachadaPeajes.getInstancia().loginPropietario(nombre, contrasenia);
            // Guardamos SOLO el CI en la sesión (simple y robusto)
            http.setAttribute(SESION_APP, p.getCi());
            return Respuesta.lista(new Respuesta("loginExitoso", "menuApp.html"));
        } catch (PeajeException e) {
            return Respuesta.lista(new Respuesta("errorLogin", e.getMessage()));
        }
    }

    @PostMapping("/logoutApp")
    public List<Respuesta> logoutApp(HttpSession http) {
        if (http.getAttribute(SESION_APP) != null) {
            http.removeAttribute(SESION_APP);
        }
        http.invalidate();
        return Respuesta.lista(new Respuesta("usuarioNoAutenticado", "index.html"));
    }
}
