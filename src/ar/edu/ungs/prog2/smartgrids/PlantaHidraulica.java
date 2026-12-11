package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;

public class PlantaHidraulica extends Planta {
    private static final int MAX_CANT_TURBINAS = 1000;           
    private static final double MAX_CAPACIDAD_EMBALSE = 100000;  

    private String fuentePrimaria;
    private double eficienciaPromedio;
    private int cantTurbinas;
    private double capacidadEmbalse;

    public PlantaHidraulica(String nombre, String direccion, double capacidadMaxima, LocalDateTime fechaPuestaFuncionamiento, String fuentePrimaria, double eficienciaPromedio, int cantTurbinas, double capacidadEmbalse) {
        super(nombre, direccion, capacidadMaxima, fechaPuestaFuncionamiento);
        this.fuentePrimaria = fuentePrimaria;
        this.eficienciaPromedio = eficienciaPromedio;
        this.cantTurbinas = cantTurbinas;
        this.capacidadEmbalse = capacidadEmbalse;
        if (!repOK()) {
            throw new IllegalArgumentException("Planta hidraulica invalida");
        }
    }

    @Override
    public boolean repOK() {
        return super.repOK() && fuentePrimaria != null && !fuentePrimaria.trim().isEmpty() && eficienciaPromedio > 0 && eficienciaPromedio <= 1 && cantTurbinas > 0 && cantTurbinas <= MAX_CANT_TURBINAS && capacidadEmbalse > 0 && capacidadEmbalse <= MAX_CAPACIDAD_EMBALSE;
    }

    @Override
    public boolean cumplioCuota(LocalDateTime fechaHora) {
        RegistroMonitoreo r = buscarRegistro(fechaHora);
        return r != null && r.getEnergiaGenerada() >= calcularCapacidadMinimaCuota();
    }

    // capacidad maxima x eficiencia
    @Override
    public double calcularCapacidadMinimaCuota() {
        return getCapacidadMaxima() * eficienciaPromedio;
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
        return super.toString() + ", fuentePrimaria=" + fuentePrimaria + ", eficienciaPromedio=" + eficienciaPromedio + ", cantTurbinas=" + cantTurbinas + ", capacidadEmbalse=" + capacidadEmbalse;
    }
}
