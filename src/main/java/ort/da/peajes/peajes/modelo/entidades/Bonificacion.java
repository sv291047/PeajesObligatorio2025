package ort.da.peajes.peajes.modelo.entidades;

import java.util.Objects;

/**
 * Strategy base para bonificaciones.
 * - Lleva el "nombre" de la estrategia (p.ej. "Frecuentes").
 * - Guarda el nombre del puesto al que está asignada (1 bonif por puesto).
 * - Cada subclase implementa el cálculo del descuento.
 *
 * Nota: se apoya en el CONTEXTO seteado en Propietario (vehículo, puesto, fecha y contador).
 */
public abstract class Bonificacion {

    private final String nombre;      // "Frecuentes", "Trabajadores", "Exonerados"...
    private String nombrePuesto;      // seteado por Propietario.asignarBonificacion(...)

    protected Bonificacion(String nombre) {
        this.nombre = Objects.requireNonNull(nombre, "nombre");
    }

    public final String nombre() { return nombre; }

    public final String getNombrePuesto() { return nombrePuesto; }
    public final void setNombrePuesto(String nombre) { this.nombrePuesto = nombre; }

    /**
     * Calcula el descuento en $ (no el porcentaje).
     * Contrato: 0 <= descuento <= montoBase
     */
    public abstract int calcularDescuento(int montoBase, Propietario p, Puesto puesto);
}
