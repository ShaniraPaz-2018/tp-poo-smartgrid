package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class RegistroMonitoreoTermica extends RegistroMonitoreo {
    private static final double MAX_CO2 = 10000;          // la define el grupo
    private static final double MAX_COMBUSTIBLE = 100000; // la define el grupo

    private double co2Generado;
    private double combustibleUtilizado;

    public RegistroMonitoreoTermica(Planta planta, LocalDateTime fechaHora,
            double energiaGenerada, int cantIncidencias,
            double co2Generado, double combustibleUtilizado) {
        super(planta, fechaHora, energiaGenerada, cantIncidencias);
        this.co2Generado = co2Generado;
        this.combustibleUtilizado = combustibleUtilizado;
        if (!repOK()) {
            throw new IllegalArgumentException("Registro termico invalido");
        }
    }

    @Override
    public boolean repOK() {
        return super.repOK()
            && co2Generado >= 0
            && co2Generado <= MAX_CO2
            && combustibleUtilizado >= 0
            && combustibleUtilizado <= MAX_COMBUSTIBLE;
    }

    public double getCo2Generado() {
        return co2Generado;
    }

    public double getCombustibleUtilizado() {
        return combustibleUtilizado;
    }

    @Override
    public String toString() {
        return super.toString() + ", co2=" + co2Generado
             + ", combustible=" + combustibleUtilizado;
    }
}