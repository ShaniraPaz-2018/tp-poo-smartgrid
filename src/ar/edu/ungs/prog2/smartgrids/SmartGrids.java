package ar.edu.ungs.prog2.smartgrids;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class SmartGrids implements ISmartGrids {
    private Map<String, Planta> plantas;

    public SmartGrids() {
    	this.plantas = new LinkedHashMap<>();
    }

    @Override
    public void registrarPlantaSolar(String nombre, String direccion, double capacidadMaxima, 
                                     String fechaPuestaEnFuncionamiento, String fuentePrimaria, 
                                     double eficienciaPromedio, double superficieCubierta, 
                                     int cantPaneles, double horasRadiacionDiaria) {
    	if (plantas.containsKey(nombre)) {
    	    throw new RuntimeException("Ya existe una planta con ese nombre.");
    	}
        // 1. Convertimos el String de la fecha a LocalDateTime
        LocalDateTime fechaParsed = LocalDateTime.parse(fechaPuestaEnFuncionamiento);
        
        // 2. Creamos la planta solar pasándole la fecha convertida
        PlantaSolar p = new PlantaSolar(nombre, direccion, capacidadMaxima, fechaParsed, 
                                        fuentePrimaria, eficienciaPromedio, superficieCubierta, cantPaneles, horasRadiacionDiaria);
        
        // 3. La guardamos en el mapa
        plantas.put(nombre, p);
    }
    @Override
    public void registrarPlantaEolica(String nombre, String direccion, double capacidadMaxima, 
                                     String fechaPuestaEnFuncionamiento, String fuentePrimaria, 
                                     double eficienciaPromedio, int cantAerogeneradores, 
                                     double alturaTorres, double velocidadMinimaViento) {
    	if (plantas.containsKey(nombre)) {
    	    throw new RuntimeException("Ya existe una planta con ese nombre.");
    	}
        LocalDateTime fechaParsed = LocalDateTime.parse(fechaPuestaEnFuncionamiento);
        PlantaEolica p = new PlantaEolica(nombre, direccion, capacidadMaxima, fechaParsed, 
                                          fuentePrimaria, eficienciaPromedio, cantAerogeneradores, alturaTorres, velocidadMinimaViento);
        plantas.put(nombre, p);
    }
    
    @Override
    public void registrarPlantaHidraulica(String nombre, String direccion, double capacidadMaxima, 
                                         String fechaPuestaEnFuncionamiento, String fuentePrimaria, 
                                         double eficienciaPromedio, int cantTurbinas, double capacidadEmbalse) {
    	if (plantas.containsKey(nombre)) {
    	    throw new RuntimeException("Ya existe una planta con ese nombre.");
    	}
        
        LocalDateTime fechaParsed = LocalDateTime.parse(fechaPuestaEnFuncionamiento);
        PlantaHidraulica p = new PlantaHidraulica(nombre, direccion, capacidadMaxima, fechaParsed, fuentePrimaria, eficienciaPromedio, cantTurbinas, capacidadEmbalse);
       
        plantas.put(nombre, p);
       
        
    }
    @Override
    public void registrarPlantaTermica(String nombre, String direccion, double capacidadMaxima, 
                                        String fechaPuestaEnFuncionamiento, String tipoCombustible, 
                                        double objetivoEmisionesCO2Hora, double capacidadAlmacenamientoCombustible) {
    	if (plantas.containsKey(nombre)) {
    	    throw new RuntimeException("Ya existe una planta con ese nombre.");
    	}
        
        LocalDateTime fechaParsed = LocalDateTime.parse(fechaPuestaEnFuncionamiento);
        PlantaTermica p = new PlantaTermica(nombre, direccion, capacidadMaxima, fechaParsed, 
                                             tipoCombustible, objetivoEmisionesCO2Hora, capacidadAlmacenamientoCombustible);
        plantas.put(nombre, p);
    }
    
 // Sobrecarga para monitoreos específicos (Eólica)
    @Override
    public void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias, double velocidadViento) {
        if (plantas.containsKey(nombrePlanta)) {
            Planta p = plantas.get(nombrePlanta);
            
            if (!p.estaActiva()) {
                throw new RuntimeException("No se puede registrar monitoreo en una planta inactiva.");
            }
            
            // Validamos que la planta sea efectivamente eólica
            if (!(p instanceof PlantaEolica)) {
                throw new RuntimeException("Tipo de monitoreo incorrecto para esta planta.");
            }
            
            LocalDateTime fechaParsed = LocalDateTime.parse(fechaHora);
            ((PlantaEolica) p).registrarMonitoreo(fechaParsed, energiaGenerada, cantIncidencias, velocidadViento);
            
        } else {
            throw new RuntimeException("La planta no existe.");
        }
    }

    @Override
    public void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias, double co2Generado, double combustibleUtilizado) {
        if (plantas.containsKey(nombrePlanta)) {
            Planta p = plantas.get(nombrePlanta);
            
            if (!p.estaActiva()) {
                throw new RuntimeException("No se puede registrar monitoreo en una planta inactiva.");
            }
            
            // Validamos que la planta sea efectivamente térmica
            if (!(p instanceof PlantaTermica)) {
                throw new RuntimeException("Tipo de monitoreo incorrecto para esta planta.");
            }
            
            LocalDateTime fechaParsed = LocalDateTime.parse(fechaHora);
            ((PlantaTermica) p).registrarMonitoreo(fechaParsed, energiaGenerada, cantIncidencias, co2Generado, combustibleUtilizado);
            
        } else {
            throw new RuntimeException("La planta no existe.");
        }
    }
    // (Aquí irán luego los métodos para hidráulica y térmica cuando tus compañeros o tú los terminen)

    @Override
    public List<String> consultarPlantas() {
        List<String> resultado = new ArrayList<>();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        for (Planta p : plantas.values()) {
            String estadoStr = p.estaActiva() ? "ACTIVA" : "INACTIVA";
            String fechaFormateada = p.getFechaPuestaFuncionamiento().format(formatter);
            resultado.add(p.getNombre() + " (" + estadoStr + "): " + fechaFormateada);
        }
        return resultado;
    }

   
    @Override
    public void registrarMonitoreo(String nombrePlanta, String fechaHora, double energiaGenerada, int cantIncidencias) {
        if (plantas.containsKey(nombrePlanta)) {
            Planta p = plantas.get(nombrePlanta);
            
            // 1. Validamos que la planta esté activa
            if (!p.estaActiva()) {
                throw new RuntimeException("No se puede registrar monitoreo en una planta inactiva.");
            }
            
            // 2. Convertimos el String de la fecha a LocalDateTime
            LocalDateTime fechaParsed = LocalDateTime.parse(fechaHora);
            
            // 3. Delegamos en la planta (si es solar/hidráulica funcionará; 
            // si es eólica/térmica, su propio método lanzará la excepción pidiendo los datos faltantes)
            p.registrarMonitoreo(fechaParsed, energiaGenerada, cantIncidencias);
            
        } else {
            throw new RuntimeException("La planta no existe.");
        }
    }

    // Sobrecarga para monitoreos específicos (ej. Eólica con velocidad de viento)
  

    @Override
    public double totalGenerado(String nombrePlanta) {
        if (plantas.containsKey(nombrePlanta)) {
            return plantas.get(nombrePlanta).calcularTotalGenerado();
        }
        throw new RuntimeException("La planta no existe.");
    }

    @Override
    public List<String> plantasOrdenadasPorEnergiaGenerada() {
        List<Planta> lista = new ArrayList<>(plantas.values());
        lista.sort((p1, p2) -> Double.compare(p2.calcularTotalGenerado(), p1.calcularTotalGenerado()));
        
        List<String> resultado = new ArrayList<>();
        for (Planta p : lista) {
            resultado.add(p.getNombre() + ": " + p.calcularTotalGenerado());
        }
        return resultado;
    }

    @Override
    public int limpiarMonitoreosSinDatos() {
        int borrados = 0;
        for (Planta p : plantas.values()) {
            borrados += p.limpiarRegistrosVacios();
        }
        return borrados;
    }

    @Override
    public void desactivarPlanta(String nombrePlanta, String fechaHoraBaja) {
        if (plantas.containsKey(nombrePlanta)) {
            Planta p = plantas.get(nombrePlanta);
            
            // 1. Convertimos el String a LocalDateTime
            LocalDateTime fechaParsed = LocalDateTime.parse(fechaHoraBaja);
            
            // 2. Llamamos al método correcto que programó tu compañera en Planta
            p.desactivar(fechaParsed);
            
        } else {
            throw new RuntimeException("La planta no existe.");
        }
    }

    @Override
    public List<String> plantasInactivasEn(String fechaHora) {
        LocalDateTime fechaParsed = LocalDateTime.parse(fechaHora);
        List<String> resultado = new ArrayList<>();
        for (Planta p : plantas.values()) {
            if (p.estuvoInactivaEn(fechaParsed)) {
                resultado.add(p.getNombre());
            }
        }
        return resultado;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SISTEMA SMARTGRIDS ===\n");
        for (String info : consultarPlantas()) {
            sb.append(info).append("\n");
        }
        return sb.toString();
    }

	@Override
	public void activarPlanta(String nombrePlanta, String fechaHoraAlta) {
		if (plantas.containsKey(nombrePlanta)) {
			Planta p = plantas.get(nombrePlanta);
			
			// 1. Convertimos el String a LocalDateTime
			LocalDateTime fechaParsed = LocalDateTime.parse(fechaHoraAlta);
			
			// 2. Llamamos al método activar de la planta
			p.activar(fechaParsed);
			
		} else {
			throw new RuntimeException("La planta no existe.");
		}
		
	}

	@Override
	public double capacidadMinimaCuota(String nombrePlanta) {
		if (plantas.containsKey(nombrePlanta)) {
            return plantas.get(nombrePlanta).calcularCapacidadMinimaCuota();
        }
        throw new RuntimeException("La planta no existe.");
	}

	@Override
	public int[] incidenciasPorHora(String nombrePlanta) {
		if (plantas.containsKey(nombrePlanta)) {
			Planta p = plantas.get(nombrePlanta);
			int[] incidencias = new int[24];
			for (RegistroMonitoreo r : p.getMonitoreos()) {
				int hora = r.getFechaHora().getHour();
				incidencias[hora] += r.getCantIncidencias();
			}
			return incidencias;
		}
		throw new RuntimeException("La planta no existe.");	
	}

	@Override
	public int[] histogramaCumplimiento(String nombrePlanta, String fechaInicio, String fechaFin) {
		if (plantas.containsKey(nombrePlanta)) {
			Planta p = plantas.get(nombrePlanta);
			
			LocalDateTime inicio;
			LocalDateTime fin;
			
			// Manejamos si la fecha viene solo como YYYY-MM-DD o con hora completa
			try {
				inicio = LocalDateTime.parse(fechaInicio);
			} catch (Exception e) {
				inicio = java.time.LocalDate.parse(fechaInicio).atStartOfDay();
			}
			
			try {
				fin = LocalDateTime.parse(fechaFin);
			} catch (Exception e) {
				fin = java.time.LocalDate.parse(fechaFin).atTime(23, 59, 59);
			}
			
			if (inicio.isAfter(fin)) {
				throw new RuntimeException("Fecha inicial posterior a la final");
			}
			
			int[] histograma = new int[24];
			for (RegistroMonitoreo r : p.getMonitoreos()) {
				LocalDateTime fechaReg = r.getFechaHora();
				if (!fechaReg.isBefore(inicio) && !fechaReg.isAfter(fin)) {
					if (p.cumplioCuota(fechaReg)) {
						int hora = fechaReg.getHour();
						histograma[hora]++;
					}
				}
			}
			return histograma;
		}
		throw new RuntimeException("La planta no existe.");
	
		
	}

	@Override
	public Map<String, Integer> plantasRenovablesPorFuente() {
		Map<String, Integer> resultado = new HashMap<>();
        for (Planta p : plantas.values()) {
            if (p.esRenovable()) {
                String fuente = p.getFuentePrimaria();
                resultado.put(fuente, resultado.getOrDefault(fuente, 0) + 1);
            }
        }
        return resultado;
		
	}

	@Override
	public List<String> plantasQueNuncaCumplieronCuota() {
		List<String> resultado = new ArrayList<>();
		for (Planta p : plantas.values()) {
			if (p.nuncaCumplioCuota()) {
				resultado.add(p.getNombre());
			}
		}
		return resultado;
	}

	
	@Override
	public String horasSinVelocidadMinimaPorPlantaEolica() {
		StringBuilder sb = new StringBuilder();
		for (Planta p : plantas.values()) {
			if (p instanceof PlantaEolica) {
				PlantaEolica eolica = (PlantaEolica) p;
				sb.append("Planta: ").append(eolica.getNombre()).append("\n");
				Map<Integer, Double> horas = eolica.obtenerHorasSinVientoMinimo();
				for (Map.Entry<Integer, Double> entry : horas.entrySet()) {
					// Formateamos la hora a 2 dígitos (ej: "02", "05") para que coincida con el test
					String horaStr = String.format("%02d", entry.getKey());
					sb.append(" - Hora: ").append(horaStr).append(" (Velocidad: ").append(entry.getValue()).append(")\n");
				}
			}
		}
		return sb.toString();
	}
	
	public boolean estaActiva(String nombrePlanta) {
        if (plantas.containsKey(nombrePlanta)) {
            return plantas.get(nombrePlanta).estaActiva();
        }
        throw new RuntimeException("La planta no existe.");
    }
}