package ort.da.peajes.peajes.dto;

import java.util.ArrayList;
import java.util.List;

import ort.da.peajes.peajes.modelo.entidades.Propietario;
import ort.da.peajes.peajes.modelo.entidades.Vehiculo;
import ort.da.peajes.peajes.modelo.entidades.Notificacion;

public class PropietarioDto {
    private String ci;
    private String nombre;
    private int saldo;
    private int saldoMinimoAlerta;
    private List<VehiculoDto> vehiculos = new ArrayList<>();
    private List<NotificacionDto> notificaciones = new ArrayList<>();

    public PropietarioDto(String ci, String nombre, int saldo, int saldoMinimoAlerta) {
        this.ci = ci;
        this.nombre = nombre;
        this.saldo = saldo;
        this.saldoMinimoAlerta = saldoMinimoAlerta;
    }

    public PropietarioDto() { }

    // ---------- Factory estático (lo que faltaba) ----------
    public static PropietarioDto from(Propietario p) {
        if (p == null) return null;

        PropietarioDto dto = new PropietarioDto(
                p.getCi(),
                p.getNombre(),
                p.getSaldo(),
                p.getSaldoMinimoAlerta()
        );

        // Vehículos
        List<VehiculoDto> vDtos = new ArrayList<>();
        if (p.getVehiculos() != null) {
            for (Vehiculo v : p.getVehiculos()) {
                vDtos.add(new VehiculoDto(
                        v.getMatricula(),
                        v.getModelo(),
                        v.getColor(),
                        v.getCategoria()
                ));
            }
        }
        dto.setVehiculos(vDtos);

        // Notificaciones
        List<NotificacionDto> nDtos = new ArrayList<>();
        if (p.getNotificaciones() != null) {
            for (Notificacion n : p.getNotificaciones()) {
                nDtos.add(new NotificacionDto(
                        n.getFechaHora(),
                        n.getMensaje()
                ));
            }
        }
        dto.setNotificaciones(nDtos);

        return dto;
    }

    // ---------- Getters/Setters ----------
    public String getCi() { return ci; }
    public String getNombre() { return nombre; }
    public int getSaldo() { return saldo; }
    public int getSaldoMinimoAlerta() { return saldoMinimoAlerta; }
    public List<VehiculoDto> getVehiculos() { return vehiculos; }
    public List<NotificacionDto> getNotificaciones() { return notificaciones; }

    public void setCi(String ci) { this.ci = ci; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setSaldo(int saldo) { this.saldo = saldo; }
    public void setSaldoMinimoAlerta(int saldoMinimoAlerta) { this.saldoMinimoAlerta = saldoMinimoAlerta; }
    public void setVehiculos(List<VehiculoDto> vehiculos) { this.vehiculos = vehiculos; }
    public void setNotificaciones(List<NotificacionDto> notificaciones) { this.notificaciones = notificaciones; }
}
