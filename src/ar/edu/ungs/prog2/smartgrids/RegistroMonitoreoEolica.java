package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class RegistroMonitoreoEolica extends RegistroMonitoreo {
    private static final double MAX_VELOCIDAD_VIENTO = 100; // m/s, la define el grupo

    private double velocidadVientoPromedio;

    public RegistroMonitoreoEolica(Planta planta, LocalDateTime fechaHora,
            double energiaGenerada, int cantIncidencias, double velocidadVientoPromedio) {
        super(planta, fechaHora, energiaGenerada, cantIncidencias);
        this.velocidadVientoPromedio = velocidadVientoPromedio;
        if (!repOK()) {
            throw new IllegalArgumentException("Registro eolico invalido");
        }
    }

    @Override
    public boolean repOK() {
        return super.repOK()
            && velocidadVientoPromedio >= 0
            && velocidadVientoPromedio <= MAX_VELOCIDAD_VIENTO;
    }

    public double getVelocidadVientoPromedio() {
        return velocidadVientoPromedio;
    }

    @Override
    public String toString() {
        return super.toString() + ", viento=" + velocidadVientoPromedio + " m/s";
    }
}