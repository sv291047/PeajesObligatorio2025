package ort.da.peajes.peajes.modelo.entidades;

import java.util.Objects;

/**
 * Vehiculo del sistema de peajes.
 * - La matrícula se normaliza (trim + upper) para evitar duplicados por mayúsc/minúsc.
 * - Un vehículo no puede pertenecer a más de un propietario.
 */
public class Vehiculo {

    private String matricula;
    private String modelo;
    private String color;
    private String categoria;      // si luego usás una clase/enum, cambiá el tipo
    private Propietario propietario;

    // =================== Constructores ===================

    public Vehiculo(String matricula, String modelo, String color, String categoria) {
        this.matricula = normMatricula(matricula);
        this.modelo = modelo;
        this.color = color;
        this.categoria = categoria;
    }

    public Vehiculo() { }

    // =================== Getters / Setters ===================

    public String getMatricula() { return matricula; }
    /** Normaliza la matrícula (trim + upper). */
    public void setMatricula(String matricula) { this.matricula = normMatricula(matricula); }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Propietario getPropietario() { return propietario; }

    /**
     * Asigna propietario una sola vez. Si ya tiene otro distinto, lanza excepción.
     * Permite poner null para desasociar explícitamente.
     */
    public void setPropietario(Propietario p) {
        if (p == null) {                // desasociar si corresponde
            this.propietario = null;
            return;
        }
        if (this.propietario == null) {
            this.propietario = p;
        } else if (this.propietario != p) {
            throw new IllegalStateException(
                "El vehículo " + (matricula == null ? "" : matricula) + " ya pertenece a otro propietario");
        }
    }

    // =================== Utilidades ===================

    private static String normMatricula(String m) {
        return (m == null) ? null : m.trim().toUpperCase();
    }

    // Igualdad por matrícula (case-insensitive)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo)) return false;
        Vehiculo that = (Vehiculo) o;
        if (this.matricula == null || that.matricula == null) return false;
        return this.matricula.equalsIgnoreCase(that.matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula == null ? null : matricula.toUpperCase());
    }

    @Override
    public String toString() {
        return "Vehiculo{" +
                "matricula='" + matricula + '\'' +
                ", modelo='" + modelo + '\'' +
                ", color='" + color + '\'' +
                ", categoria='" + categoria + '\'' +
                '}';
    }
}
