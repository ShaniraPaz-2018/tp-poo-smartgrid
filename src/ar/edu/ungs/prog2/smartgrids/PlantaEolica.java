package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

public class PlantaEolica extends Planta {
    private static final int MAX_CANT_AEROGENERADORES = 10000; 
    private static final double MAX_ALTURA_TORRES = 500;      
    private static final double MAX_VELOCIDAD_VIENTO = 100;    

    private String fuentePrimaria;
    private double eficienciaPromedio;
    private int cantAerogeneradores;
    private double alturaTorres;
    private double velocidadMinimaViento;

    public PlantaEolica(String nombre, String direccion, double capacidadMaxima, LocalDateTime fechaPuestaFuncionamiento, String fuentePrimaria, double eficienciaPromedio, int cantAerogeneradores, double alturaTorres, double velocidadMinimaViento) {
        super(nombre, direccion, capacidadMaxima, fechaPuestaFuncionamiento);
        this.fuentePrimaria = fuentePrimaria;
        this.eficienciaPromedio = eficienciaPromedio;
        this.cantAerogeneradores = cantAerogeneradores;
        this.alturaTorres = alturaTorres;
        this.velocidadMinimaViento = velocidadMinimaViento;
        if (!repOK()) {
            throw new IllegalArgumentException("Planta eolica invalida");
        }
    }

    @Override
    public boolean repOK() {
        if (!(super.repOK() && fuentePrimaria != null && !fuentePrimaria.trim().isEmpty() && eficienciaPromedio > 0 && eficienciaPromedio <= 1 && cantAerogeneradores > 0 && cantAerogeneradores <= MAX_CANT_AEROGENERADORES && alturaTorres > 0 && alturaTorres <= MAX_ALTURA_TORRES && velocidadMinimaViento >= 0 && velocidadMinimaViento <= MAX_VELOCIDAD_VIENTO)) {
            return false;
        }
        for (RegistroMonitoreo r : getMonitoreos()) {
            if (!(r instanceof RegistroMonitoreoEolica)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void registrarMonitoreo(LocalDateTime fechaHora, double energiaGenerada, int incidencias) {
        throw new IllegalArgumentException("Una planta eolica requiere la velocidad del viento");
    }

    public void registrarMonitoreo(LocalDateTime fechaHora, double energiaGenerada, int incidencias,
            double velocidadViento) {
        agregarRegistro(new RegistroMonitoreoEolica(this, fechaHora, energiaGenerada, incidencias, velocidadViento));
    }

    @Override
    public boolean cumplioCuota(LocalDateTime fechaHora) {
        RegistroMonitoreo r = buscarRegistro(fechaHora);
        return r != null && r.getEnergiaGenerada() >= calcularCapacidadMinimaCuota();
    }

    @Override
    public double calcularCapacidadMinimaCuota() {
        return getCapacidadMaxima() * eficienciaPromedio;
    }

    public Map<Integer, Double> obtenerHorasSinVientoMinimo() {
        Map<Integer, Double> maximoPorHora = new TreeMap<>();
        for (RegistroMonitoreo r : getMonitoreos()) {
            double viento = ((RegistroMonitoreoEolica) r).getVelocidadVientoPromedio();
            int hora = r.getFechaHora().getHour();
            Double maximo = maximoPorHora.get(hora);
            if (maximo == null || viento > maximo) {
                maximoPorHora.put(hora, viento);
            }
        }
        Map<Integer, Double> resultado = new TreeMap<>();
        for (Map.Entry<Integer, Double> e : maximoPorHora.entrySet()) {
            if (e.getValue() < velocidadMinimaViento) {
                resultado.put(e.getKey(), e.getValue());
            }
        }
        return resultado;
    }

    public double getVelocidadMinimaViento() {
        return velocidadMinimaViento;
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
        return super.toString() + ", fuentePrimaria=" + fuentePrimaria + ", eficienciaPromedio=" + eficienciaPromedio + ", cantAerogeneradores=" + cantAerogeneradores + ", alturaTorres=" + alturaTorres + ", velocidadMinimaViento=" + velocidadMinimaViento;
    }
}
