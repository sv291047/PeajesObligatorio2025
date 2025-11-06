package ort.da.peajes.peajes.controladores;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.dto.*;
import ort.da.peajes.peajes.exepciones.*;
import ort.da.peajes.peajes.modelo.entidades.*; // EstadoPropietario, Habilitado, Suspendido, etc.
import ort.da.peajes.peajes.servicios.fachada.FachadaPeajes;
import ort.da.peajes.peajes.utils.Respuesta;


@RestController
@RequestMapping("/administradores")
public class EmuladorController {

    private static final String SESION_KEY = "sesion";
    private static final String ROL_ADMIN = "ADMIN";

    private final FachadaPeajes fachada = FachadaPeajes.getInstancia();

    // ===================== CU: Ingresar a la aplicación (Administrador) =====================
    @PostMapping("/login")
    public List<Respuesta> login(@RequestParam String usuario,
                                 @RequestParam String contrasenia,
                                 HttpSession session) {
        SesionDto sesion = fachada.loginAdministrador(usuario, contrasenia);
        if (sesion == null) {
            throw new PeajeException("Usuario o contraseña inválidos");
        }
        session.setAttribute(SESION_KEY, sesion);
        return List.of(new Respuesta("loginOk", sesion));
    }

    // ===================== Ping inicial de la vista (primer submit de la página) =====================
    @PostMapping("/vistaConectada")
    public List<Respuesta> vistaConectada(HttpSession session) {
        validarAdmin(session);
        List<PuestoDto> puestos = fachada.listarPuestos();
        SesionDto sesion = (SesionDto) session.getAttribute(SESION_KEY);

        List<Respuesta> out = new ArrayList<>();
        out.add(new Respuesta("cargar_puestos", puestos));
        out.add(new Respuesta("mostrar_admin", sesion));
        return out;
    }

    // ===================== Soporte: llenar combos (si tu vista lo pide explícito) =====================
    @GetMapping("/puestos")
    public List<Respuesta> puestos(HttpSession session) {
        validarAdmin(session);
        return List.of(new Respuesta("cargar_puestos", fachada.listarPuestos()));
    }

    // ===================== CU: Emular tránsito =====================
    @PostMapping("/emularTransito")
    public List<Respuesta> emularTransito(@RequestParam String ci,
                                          @RequestParam String matricula,
                                          @RequestParam String nombrePuesto,
                                          HttpSession session) {
        validarAdmin(session);
        TransitoDto t = fachada.emularTransito(ci, matricula, nombrePuesto);
        return List.of(new Respuesta("transitoOk", t));
    }

    // ===================== CU: Asignar bonificaciones =====================
    @PostMapping("/asignarBonificacion")
    public List<Respuesta> asignarBonificacion(@RequestParam String ci,
                                               @RequestParam String nombrePuesto,
                                               @RequestParam String tipo,
                                               HttpSession session) {
        validarAdmin(session);
        BonificacionDto dto = fachada.asignarBonificacion(ci, nombrePuesto, tipo);
        return List.of(new Respuesta("bonificacionAsignada", dto));
    }

    // ===================== CU: Cambiar el estado actual de un propietario =====================
    @PostMapping("/cambiarEstado")
    public List<Respuesta> cambiarEstado(@RequestParam String ci,
                                         @RequestParam String nuevoEstado,
                                         HttpSession session) {
        validarAdmin(session);

        EstadoPropietario estado = parseEstado(nuevoEstado);
        if (estado == null) {
            throw new PeajeException("Estado inválido: " + nuevoEstado);
        }

        // Llamamos a la fachada con el nombre (String) para máxima compatibilidad
        PropietarioDto dto = fachada.cambiarEstado(ci, estado);

        return List.of(
            new Respuesta("estadoActualizado", dto),
            new Respuesta("notificacionesRefrescadas", dto)
        );
    }

    // ===================== CU: Salir de la aplicación (Administrador) =====================
    @PostMapping("/salir")
    public List<Respuesta> salir(HttpSession session) {
        session.invalidate();
        return List.of(new Respuesta("salirOk", "OK"));
    }

    // ======================================================================================
    // ================================== Helpers privados ==================================
    // ======================================================================================

    private void validarAdmin(HttpSession session) {
        Object o = session.getAttribute(SESION_KEY);
        if (!(o instanceof SesionDto)) {
            throw new PeajeException("Sesión no iniciada");
        }
        SesionDto s = (SesionDto) o;
        if (!ROL_ADMIN.equals(s.getRol())) {
            throw new PeajeException("Acceso denegado");
        }
    }

   
}
