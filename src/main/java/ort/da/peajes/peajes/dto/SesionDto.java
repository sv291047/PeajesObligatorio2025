package ort.da.peajes.peajes.dto;
import ort.da.peajes.peajes.modelo.entidades.Sesion;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class SesionDto {

    private String fechaIngreso;
    private String ci;
    private String nombreCompleto;
    public SesionDto(Sesion sesion) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        this.fechaIngreso = sdf.format(sesion.getFechaIngreso());

        if (sesion.esAdmin()) {
            this.ci = sesion.getAdministrador().getCi();
            this.nombreCompleto = sesion.getAdministrador().getNombreCompleto();
        } else {
            
            this.ci = sesion.getPropietario().getCi();
            this.nombreCompleto = sesion.getPropietario().getNombreCompleto();
        }
    }

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public String getCi() {
        return ci;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

  

    public static List<SesionDto> listaSesionesDto(List<Sesion> sesiones) {
        List<SesionDto> dtos = new ArrayList<>();
        for (Sesion s : sesiones) {
            dtos.add(new SesionDto(s));
        }
        return dtos;
    }
}
