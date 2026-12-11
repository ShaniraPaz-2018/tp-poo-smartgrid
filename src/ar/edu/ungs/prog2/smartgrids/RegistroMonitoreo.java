package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class RegistroMonitoreo {
    private Planta planta;
    private LocalDateTime fechaHora;
    private double energiaGenerada;
    private int cantIncidencias;

    public RegistroMonitoreo(Planta planta, LocalDateTime fechaHora,
                             double energiaGenerada, int cantIncidencias) {
        this.planta = planta;
        this.fechaHora = fechaHora;
        this.energiaGenerada = energiaGenerada;
        this.cantIncidencias = cantIncidencias;
        if (!baseOK()) {
            throw new IllegalArgumentException("Registro de monitoreo invalido");
        }
    }

    private boolean baseOK() {
        return planta != null
            && fechaHora != null
            && cantIncidencias >= 0
            && energiaGenerada >= 0
            && energiaGenerada <= planta.getCapacidadMaxima();
    }

    public boolean repOK() {
        return baseOK();
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public double getEnergiaGenerada() {
        return energiaGenerada;
    }

    public int getCantIncidencias() {
        return cantIncidencias;
    }

    @Override
    public String toString() {
        return "Registro " + fechaHora + ": energia=" + energiaGenerada
             + ", incidencias=" + cantIncidencias;
    }
}