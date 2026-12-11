package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class PlantaTermica extends Planta {
    private static final double MAX_OBJETIVO_EMISIONES_CO2 = 10000;           
    private static final double MAX_CAPACIDAD_ALMACENAMIENTO = 100000;      

    private String tipoCombustible;
    private double objetivoEmisionesCO2Hora;
    private double capacidadAlmacenamientoCombustible;

    public PlantaTermica(String nombre, String direccion, double capacidadMaxima, LocalDateTime fechaPuestaFuncionamiento, String tipoCombustible, double objetivoEmisionesCO2Hora, double capacidadAlmacenamientoCombustible) { 
    	super(nombre, direccion, capacidadMaxima, fechaPuestaFuncionamiento);
        this.tipoCombustible = tipoCombustible;
        this.objetivoEmisionesCO2Hora = objetivoEmisionesCO2Hora;
        this.capacidadAlmacenamientoCombustible = capacidadAlmacenamientoCombustible;
        if (!repOK()) {
            throw new IllegalArgumentException("Planta termica invalida");
        }
    }

    @Override
    public boolean repOK() {
        if (!(super.repOK() && tipoCombustible != null && !tipoCombustible.trim().isEmpty() && objetivoEmisionesCO2Hora >= 0 && objetivoEmisionesCO2Hora <= MAX_OBJETIVO_EMISIONES_CO2 && capacidadAlmacenamientoCombustible > 0 && capacidadAlmacenamientoCombustible <= MAX_CAPACIDAD_ALMACENAMIENTO)) {
            return false;
        }
        for (RegistroMonitoreo r : getMonitoreos()) {
            if (!(r instanceof RegistroMonitoreoTermica)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void registrarMonitoreo(LocalDateTime fechaHora, double energiaGenerada, int incidencias) {
        throw new IllegalArgumentException("Una planta termica requiere CO2 y combustible utilizado");
    }

    public void registrarMonitoreo(LocalDateTime fechaHora, double energiaGenerada, int incidencias,
            double co2Generado, double combustibleUtilizado) {
        agregarRegistro(new RegistroMonitoreoTermica(this, fechaHora, energiaGenerada,
                incidencias, co2Generado, combustibleUtilizado));
    }

    @Override
    public boolean cumplioCuota(LocalDateTime fechaHora) {
        RegistroMonitoreo r = buscarRegistro(fechaHora);
        if (r == null) {
            return false;
        }
        RegistroMonitoreoTermica t = (RegistroMonitoreoTermica) r;
        return t.getEnergiaGenerada() >= calcularCapacidadMinimaCuota() && t.getCo2Generado() < objetivoEmisionesCO2Hora;
    }

    @Override
    public double calcularCapacidadMinimaCuota() {
        return getCapacidadMaxima() * 0.5;
    }

    @Override
    public boolean esRenovable() {
        return false;
    }

    @Override
    public String getFuentePrimaria() {
        return tipoCombustible;
    }

    @Override
    public String toString() {
        return super.toString() + ", tipoCombustible=" + tipoCombustible + ", objetivoEmisionesCO2Hora=" + objetivoEmisionesCO2Hora + ", capacidadAlmacenamientoCombustible=" + capacidadAlmacenamientoCombustible;
    }
}