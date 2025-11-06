package ort.da.peajes.peajes.servicios;

import java.util.ArrayList;
import java.util.List;
import ort.da.peajes.peajes.modelo.entidades.Puesto;
import ort.da.peajes.peajes.modelo.entidades.Tarifa;

public class ServicioPuestos {

    private static ServicioPuestos instancia = new ServicioPuestos();
    public static ServicioPuestos getInstancia() { return instancia; }
    private ServicioPuestos() { }

    private List<Puesto> puestos = new ArrayList<>();
    private List<Tarifa> tarifas = new ArrayList<>();

    public void agregarPuesto(Puesto p) {
        if (p != null) puestos.add(p);
    }

    public void agregarTarifa(Tarifa t) {
        if (t != null) tarifas.add(t);
    }

    public Puesto buscarPuestoPorNombre(String nombre) {
        if (nombre == null) return null;
        int i = 0;
        while (i < puestos.size()) {
            Puesto p = puestos.get(i);
            if (p.getNombre() != null && p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
            i++;
        }
        return null;
    }

    public Tarifa buscarTarifa(Puesto puesto, String categoria) {
        if (puesto == null || categoria == null) return null;
        int i = 0;
        while (i < tarifas.size()) {
            Tarifa t = tarifas.get(i);
            if (t.getPuesto() != null && t.getPuesto().getNombre() != null &&
                t.getPuesto().getNombre().equalsIgnoreCase(puesto.getNombre()) &&
                t.getCategoria() != null && t.getCategoria().equalsIgnoreCase(categoria)) {
                return t;
            }
            i++;
        }
        return null;
    }

    public List<Puesto> listarPuestos() { return puestos; }
    public List<Tarifa> listarTarifas() { return tarifas; }
}
