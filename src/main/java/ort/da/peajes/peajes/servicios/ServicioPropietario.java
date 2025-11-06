package ort.da.peajes.peajes.servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.exepciones.PeajeException;
import ort.da.peajes.peajes.modelo.entidades.*;

/**
 * ServicioPropietario
 * - Coordina operaciones del agregado Propietario (Experto).
 * - No expone colecciones mutables al exterior.
 * - Delegado por la Fachada (FachadaPeajes).
 */
public class ServicioPropietario {

    private static final ServicioPropietario instancia = new ServicioPropietario();
    public static ServicioPropietario getInstancia() { return instancia; }
    private ServicioPropietario() { }

    private final List<Propietario> propietarios = new ArrayList<>();

    private final ServicioPuestos sistemaPuestos = ServicioPuestos.getInstancia();
    private final ServicioBonificacion sistemaBonificacion = ServicioBonificacion.getInstancia();

    // -------- ABM BASICO --------
    public void agregarPropietario(Propietario p) {
        if (p != null) propietarios.add(p);
    }

    public Propietario buscarPorCi(String ci) {
        if (ci == null) return null;
        int i = 0;
        while (i < propietarios.size()) {
            Propietario p = propietarios.get(i);
            if (p.getCi() != null && p.getCi().equalsIgnoreCase(ci)) return p;
            i++;
        }
        return null;
    }

    public List<Propietario> listar() { return propietarios; }

    public void agregarVehiculo(String ci, Vehiculo v) {
        Propietario p = buscarPorCi(ci);
        if (p != null) p.agregarVehiculo(v);
    }

    public void borrarNotificaciones(String ci) {
        Propietario p = buscarPorCi(ci);
        if (p != null) p.borrarNotificaciones();
    }

    /**
     * Cambia el estado (State) del propietario indicado.
     * Reglas:
     * - Valida existencia de propietario y estado no-nulo.
     * - Setea el nuevo estado en el dominio.
     * - Registra notificación de cambio de estado (la letra lo exige).
     *
     * @return el Propietario actualizado (para mapping a DTO desde la Fachada si se desea).
     * @throws PeajeException si no existe el propietario o el estado es inválido.
     */
    public Propietario cambiarEstado(String ci, EstadoPropietario nuevoEstado) throws PeajeException {
        if (ci == null || ci.isBlank()) throw new PeajeException("Debe especificar cédula.");
        if (nuevoEstado == null) throw new PeajeException("Estado inválido.");

        Propietario p = buscarPorCi(ci);
        if (p == null) throw new PeajeException("No existe el propietario.");

        p.setEstado(nuevoEstado);

        // Notificación por cambio de estado (cumple la letra).
        // Si tu Estado define nombre(), usamos eso; si no, usamos el simpleName:
        String nombreEstado;
        try {
            nombreEstado = nuevoEstado.nombre();
        } catch (Throwable t) {
            nombreEstado = nuevoEstado.getClass().getSimpleName();
        }
        p.notificar(new Notificacion(LocalDateTime.now(), "Su estado ha cambiado a " + nombreEstado));

        return p;
    }

    // -------- CU: EMULAR TRANSITO --------
    // --- Versión correcta para el CU Admin: NO requiere CI y recibe fecha/hora ---
public Transito emularTransito(String matricula, String nombrePuesto, LocalDateTime fechaHora) {
    if (matricula == null || matricula.isBlank()) throw new PeajeException("Debe especificar matrícula.");
    if (nombrePuesto == null || nombrePuesto.isBlank()) throw new PeajeException("Debe especificar el puesto.");
    if (fechaHora == null) throw new PeajeException("Debe especificar fecha y hora.");

    Vehiculo veh = buscarVehiculoPorMatricula(matricula);
    if (veh == null) throw new PeajeException("No existe el vehículo");

    Propietario prop = veh.getPropietario();

    // BLOQUEO por State (sin if de strings): el estado devuelve su propio mensaje
    if (!prop.puedeTransitar()) {
        // Ej.: "El propietario del vehículo está deshabilitado, no puede realizar tránsitos"
        throw new PeajeException(prop.getEstadoObj().mensajeNoTransito());
    }

    Puesto puesto = sistemaPuestos.buscarPuestoPorNombre(nombrePuesto);
    if (puesto == null) throw new PeajeException("No existe el puesto");

    Tarifa tarifa = sistemaPuestos.buscarTarifa(puesto, veh.getCategoria());
    if (tarifa == null) throw new PeajeException("No existe tarifa para la categoría");

    // Crear tránsito con monto base de la tarifa
    Transito t = new Transito(fechaHora, puesto, veh, tarifa.getMonto());

    // Bonificación: sólo si el State lo permite
    Bonificacion bonif = null;
    if (prop.aplicaBonificaciones()) {
        bonif = sistemaBonificacion.obtenerBonificacionPara(prop.getCi(), puesto);
    }
    t.aplicarBonificacion(bonif, prop);  // dentro debe respetar aplicaBonificaciones()

    // Saldo suficiente antes de debitar
    if (prop.getSaldo() < t.getMontoPagado()) {
        throw new PeajeException("Saldo insuficiente: $" + prop.getSaldo());
    }
    prop.debitar(t.getMontoPagado());

    // Notificaciones según State (Penalizado -> false)
    if (prop.recibeNotificaciones()) {
        prop.notificar(new Notificacion(fechaHora,
            "Pasaste por el puesto " + puesto.getNombre() + " con el vehículo " + veh.getMatricula()));
        if (prop.getSaldo() < prop.getSaldoMinimoAlerta()) {
            prop.notificar(new Notificacion(fechaHora,
                "Tu saldo actual es $ " + prop.getSaldo() + " Te recomendamos hacer una recarga"));
        }
    }
    return t;
}

private Vehiculo buscarVehiculoPorMatricula(String matricula) {
    if (matricula == null || matricula.isBlank()) return null;
    for (Propietario p : propietarios) {
        for (Vehiculo v : p.getVehiculos()) {
            if (v.getMatricula() != null && v.getMatricula().equalsIgnoreCase(matricula)) {
                return v;
            }
        }
    }
    return null;
}
}
