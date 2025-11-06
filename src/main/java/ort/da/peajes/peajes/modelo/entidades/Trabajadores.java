package ort.da.peajes.peajes.modelo.entidades;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

public class Trabajadores extends Bonificacion {

    public Trabajadores() { super("Trabajadores"); }

    @Override
    public int calcularDescuento(int montoBase, Propietario p, Puesto puesto) {
        LocalDateTime fh = p.getFechaHoraEnContexto(); // del CONTEXTO
        if (fh == null) return 0;
        DayOfWeek d = fh.getDayOfWeek();
        boolean habil = d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY;
        return habil ? (montoBase * 80) / 100 : 0;
    }
}
