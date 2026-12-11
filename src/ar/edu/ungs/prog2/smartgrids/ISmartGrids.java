package ar.edu.ungs.prog2.smartgrids;

import java.util.List;
import java.util.Map;

public interface ISmartGrids {
    void registrarPlantaSolar(String nombre, String direccion, double capacidadMaxima, String fechaPuestaEnFuncionamiento, String fuentePrimaria, double eficienciaPromedio, double superficieCubierta, int cantPaneles, double horasRadiacionDiaria);
    
    void registrarPlantaEolica(String nombre, String direccion, double capacidadMaxima, String fechaPuestaEnFuncionamiento, String fuentePrimaria, double eficienciaPromedio, int cantAerogeneradores, double alturaTorres, double velocidadMinimaViento);
    
    void registrarPlantaHidraulica(String nombre, String direccion, double capacidadMaxima, String fechaPuestaEnFuncionamiento, String fuentePrimaria, double eficienciaPromedio, int cantTurbinas, double capacidadEmbalse);
    
    void registrarPlantaTermica(String nombre, String direccion, double capacidadMaxima, String fechaPuestaEnFuncionamiento, String tipoCombustible, double objetivoEmisionesCO2Hora, double capacidadAlmacenamientoCombustible);
    
    List<String> consultarPlantas();
    
    void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias);
    void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias, double extra);
    
    double totalGenerado(String nombrePlanta);
    List<String> plantasOrdenadasPorEnergiaGenerada();
    int limpiarMonitoreosSinDatos();
    
    void desactivarPlanta(String nombrePlanta, String fechaHoraBaja);
    void activarPlanta(String nombrePlanta, String fechaHoraAlta);
    List<String> plantasInactivasEn(String fechaHora);
    
    double capacidadMinimaCuota(String nombrePlanta);
    int[] incidenciasPorHora(String nombrePlanta);
    int[] histogramaCumplimiento(String nombrePlanta, String fechaInicio, String fechaFin);
    
    Map<String, Integer> plantasRenovablesPorFuente();
    List<String> plantasQueNuncaCumplieronCuota();
    String horasSinVelocidadMinimaPorPlantaEolica();
    boolean estaActiva(String nombrePlanta);
    void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias, double co2Generado, double combustibleUtilizado);
}