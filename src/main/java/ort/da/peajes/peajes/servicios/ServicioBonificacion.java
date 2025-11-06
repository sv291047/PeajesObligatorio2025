package ort.da.peajes.peajes.servicios;

import java.time.LocalDate;
import ort.da.peajes.peajes.modelo.entidades.Bonificacion;
import ort.da.peajes.peajes.modelo.entidades.Exonerados;
import ort.da.peajes.peajes.modelo.entidades.Frecuentes;
import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Puesto;
import ort.da.peajes.peajes.modelo.entidades.Trabajadores;

public class ServicioBonificacion {

    private static ServicioBonificacion instancia = new ServicioBonificacion();
    public static ServicioBonificacion getInstancia() { return instancia; }
    private ServicioBonificacion() { }

    private ServicioPropietario sistemaPropietario = ServicioPropietario.getInstancia();
    private ServicioPuestos sistemaPuestos = ServicioPuestos.getInstancia();

    // Asignar bonificación SIN fábrica: if/else directo por texto
    public void asignarBonificacion(String ci, String nombrePuesto, String tipo) {
        Propietario p = sistemaPropietario.buscarPorCi(ci);
        Puesto puesto = sistemaPuestos.buscarPuestoPorNombre(nombrePuesto);
        if (p == null || puesto == null || tipo == null) return;

        String t = tipo.trim().toUpperCase();
        Bonificacion b = null;
        if (t.equals("EXONERADOS")) {
            b = new Exonerados(LocalDate.now());
        } else if (t.equals("FRECUENTES")) {
            b = new Frecuentes(LocalDate.now());
        } else if (t.equals("TRABAJADORES")) {
            b = new Trabajadores(LocalDate.now());
        }

        if (b != null) {
            // guardamos el puesto dentro de la bonificación (sin RegistroBonificacion)
            b.setNombrePuesto(puesto.getNombre());
            p.asignarBonificacion(b, puesto); // respeta "una por puesto"
        }
    }

    public Bonificacion obtenerBonificacionPara(String ci, Puesto puesto) {
        Propietario p = sistemaPropietario.buscarPorCi(ci);
        if (p == null) return null;
        return p.obtenerBonificacionPara(puesto);
    }
}
