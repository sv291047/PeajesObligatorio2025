package ort.da.peajes.peajes.servicios.fachada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.observador.Observable;
import ort.da.peajes.peajes.dto.*;
import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.*;
import ort.da.peajes.peajes.servicios.*;
import ort.da.peajes.peajes.utils.Respuesta; // <<— clave: usamos Respuesta

/**
 * Fachada del sistema de Peajes.
 * - Singleton
 * - ÚNICO punto de acceso desde la IU
 * - Sin lógica de negocio (solo delega a servicios)
 * - Emite eventos SSE con Respuesta{id, parametro}
 */
public class FachadaPeajes extends Observable {

    private static final FachadaPeajes instancia = new FachadaPeajes();
    public static FachadaPeajes getInstancia() { return instancia; }
    private FachadaPeajes() { }

    private final ServicioUsuarios     sistemaUsuarios     = ServicioUsuarios.getInstancia();
    private final ServicioPropietario  sistemaPropietario  = ServicioPropietario.getInstancia();
    private final ServicioPuestos      sistemaPuestos      = ServicioPuestos.getInstancia();
    private final ServicioBonificacion sistemaBonificacion = ServicioBonificacion.getInstancia();

    // ---------------- Autenticación ----------------

    public Administrador loginAdministrador(String usuario, String contrasenia) throws PeajeException {
        return sistemaUsuarios.autenticarAdmin(usuario, contrasenia);
    }

    public Propietario loginPropietario(String ci, String pass) throws PeajeException {
        return sistemaUsuarios.autenticarPropietario(ci, pass);
    }

    // ---------------- Cambiar estado (State) ----------------

    public PropietarioDto cambiarEstado(String ci, EstadoPropietario estado) {
    Propietario p = sistemaPropietario.cambiarEstado(ci, estado);
    PropietarioDto dto = PropietarioDto.from(p);
    avisar(new Respuesta("estadoActual", dto));
    return dto;
}
    // ---------------- Bonificaciones ----------------

    public BonificacionDto asignarBonificacion(String ci, String nombrePuesto, String tipo) throws PeajeException {
        sistemaBonificacion.asignarBonificacion(ci, nombrePuesto, tipo);
        BonificacionDto dto = new BonificacionDto(nombrePuesto, tipo, LocalDate.now());
        // SSE → refresco de bonificaciones en vistas abiertas
        avisar(new Respuesta("bonificacionAsignada", dto));
        return dto;
    }

    // ---------------- Emular tránsito (CU Admin) ----------------

    /** Firma “nueva”: usa matrícula + puesto + fecha/hora (como la letra). */
    public TransitoDto emularTransito(String matricula, String nombrePuesto, LocalDateTime fechaHora) throws PeajeException {
        Transito t = sistemaPropietario.emularTransito(matricula, nombrePuesto, fechaHora);
        TransitoDto dto = new TransitoDto(
            t.getFechaHora(),
            t.getPuesto().getNombre(),
            t.getVehiculo().getMatricula(),
            t.getVehiculo().getCategoria(),
            t.getMontoBase(),
            t.getBonificacionAplicada(),
            t.getMontoDescuento(),
            t.getMontoPagado()
        );
        // SSE → notifica “nuevoTransito”
        avisar(new Respuesta("nuevoTransito", dto));
        return dto;
    }

    /** Adaptador para compatibilidad: mantiene la firma vieja (con CI). */
    public TransitoDto emularTransito(String ci, String matricula, String nombrePuesto) throws PeajeException {
        return emularTransito(matricula, nombrePuesto, LocalDateTime.now());
    }

    // ---------------- Listados / utilitarios ----------------

    public List<PuestoDto> listarPuestos() {
        List<PuestoDto> res = new ArrayList<>();
        for (Puesto p : sistemaPuestos.listarPuestos()) {
            res.add(new PuestoDto(p.getNombre(), p.getDireccion()));
        }
        return res;
    }

    public void borrarNotificaciones(String ci) throws PeajeException {
        sistemaPropietario.borrarNotificaciones(ci);
        // (opcional) avisar para vaciar en otras vistas abiertas:
        // avisar(new Respuesta("notificaciones", List.of()));
    }
}
