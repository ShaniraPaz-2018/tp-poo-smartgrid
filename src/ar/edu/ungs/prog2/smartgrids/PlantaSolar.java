package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class PlantaSolar extends Planta {
    private static final double MAX_SUPERFICIE_CUBIERTA = 1000000; 
    private static final int MAX_CANT_PANELES = 10000000;          
    private static final double HORAS_POR_DIA = 24;

    private String fuentePrimaria;
    private double eficienciaPromedio;
    private double superficieCubierta;
    private int cantPaneles;
    private double horasRadiacionDiaria;

    public PlantaSolar(String nombre, String direccion, double capacidadMaxima, LocalDateTime fechaPuestaFuncionamiento, String fuentePrimaria, double eficienciaPromedio, double superficieCubierta, int cantPaneles, double horasRadiacionDiaria) {
        super(nombre, direccion, capacidadMaxima, fechaPuestaFuncionamiento);
        this.fuentePrimaria = fuentePrimaria;
        this.eficienciaPromedio = eficienciaPromedio;
        this.superficieCubierta = superficieCubierta;
        this.cantPaneles = cantPaneles;
        this.horasRadiacionDiaria = horasRadiacionDiaria;
        if (!repOK()) {
            throw new IllegalArgumentException("Planta solar invalida");
        }
    }

    @Override
    public boolean repOK() {
        return super.repOK() && fuentePrimaria != null && !fuentePrimaria.trim().isEmpty() && eficienciaPromedio > 0 && eficienciaPromedio <= 1 && superficieCubierta > 0 && superficieCubierta <= MAX_SUPERFICIE_CUBIERTA && cantPaneles > 0 && cantPaneles <= MAX_CANT_PANELES && horasRadiacionDiaria > 0 && horasRadiacionDiaria <= HORAS_POR_DIA;
    }

    @Override
    public boolean cumplioCuota(LocalDateTime fechaHora) {
        RegistroMonitoreo r = buscarRegistro(fechaHora);
        return r != null && r.getEnergiaGenerada() >= calcularCapacidadMinimaCuota();
    }

    // capacidad maxima x eficiencia x (horas de radiacion / 24)
    @Override
    public double calcularCapacidadMinimaCuota() {
        return getCapacidadMaxima() * eficienciaPromedio * (horasRadiacionDiaria / HORAS_POR_DIA);
    }

    @Override
    public boolean esRenovable() {
        return true;
    }

    @Override
    public String getFuentePrimaria() {
        return fuentePrimaria;
    }

    @Override
    public String toString() {
        return super.toString() + ", fuentePrimaria=" + fuentePrimaria + ", eficienciaPromedio=" + eficienciaPromedio + ", superficieCubierta=" + superficieCubierta + ", cantPaneles=" + cantPaneles + ", horasRadiacionDiaria=" + horasRadiacionDiaria;
    }
}
