package ar.edu.ungs.prog2.smartgrids;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public abstract class Planta {
    private static final double MAX_CAPACIDAD_MAXIMA = 1000000;

    private String nombre;
    private String direccion;
    private double capacidadMaxima;
    private boolean estado; // true = activa, false = inactiva
    private LocalDateTime fechaPuestaFuncionamiento;
    private List<RegistroMonitoreo> monitoreos;
    private List<PeriodoInactivo> inactividades;

    private static class PeriodoInactivo {
        private LocalDateTime desde;
        private LocalDateTime hasta;

        private PeriodoInactivo(LocalDateTime desde) {
            this.desde = desde;
        }
    }

    public Planta(String nombre, String direccion, double capacidadMaxima,
            LocalDateTime fechaPuestaFuncionamiento) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.capacidadMaxima = capacidadMaxima;
        this.fechaPuestaFuncionamiento = fechaPuestaFuncionamiento;
        this.estado = true;
        this.monitoreos = new ArrayList<>();
        this.inactividades = new ArrayList<>();
        if (!baseOK()) {
            throw new IllegalArgumentException("Planta invalida");
        }
    }
    
    private boolean baseOK() {
        if (nombre == null || nombre.trim().isEmpty() || direccion == null || direccion.trim().isEmpty() || !(capacidadMaxima > 0 && capacidadMaxima <= MAX_CAPACIDAD_MAXIMA) || fechaPuestaFuncionamiento == null || monitoreos == null || inactividades == null) {
            return false;
        }
        return inactividadesOK() && monitoreosOK();
    }


    public boolean repOK() {
        return baseOK();
    }


    public void activar(LocalDateTime fechaHora) {
        validarFechaCambio(fechaHora);
        if (estado) {
            return;
        }
        inactividades.get(inactividades.size() - 1).hasta = fechaHora;
        estado = true;
    }

    public void desactivar(LocalDateTime fechaHora) {
        validarFechaCambio(fechaHora);
        if (!estado) {
            return;
        }
        inactividades.add(new PeriodoInactivo(fechaHora));
        estado = false;
    }

    private void validarFechaCambio(LocalDateTime fechaHora) {
        if (fechaHora == null || fechaHora.isBefore(ultimoCambioDeEstado())) {
            throw new IllegalArgumentException("Fecha de cambio de estado invalida");
        }
    }

    public boolean estaActiva() {
        return estado;
    }


    public void registrarMonitoreo(LocalDateTime fechaHora, double energiaGenerada, int incidencias) {
        agregarRegistro(new RegistroMonitoreo(this, fechaHora, energiaGenerada, incidencias));
    }

    protected void agregarRegistro(RegistroMonitoreo r) {
        if (!estado) {
            throw new IllegalArgumentException("La planta esta inactiva");
        }
        LocalDateTime fh = r.getFechaHora();
        if (fh.isBefore(fechaPuestaFuncionamiento)) {
            throw new IllegalArgumentException("La fecha es anterior a la puesta en funcionamiento");
        }
        if (estuvoInactivaEn(fh)) {
            throw new IllegalArgumentException("La planta estaba inactiva en esa fecha");
        }
        if (buscarRegistro(fh) != null) {
            throw new IllegalArgumentException("Ya hay un registro para esa hora");
        }
        monitoreos.add(r);
    }

    protected RegistroMonitoreo buscarRegistro(LocalDateTime fechaHora) {
        for (RegistroMonitoreo r : monitoreos) {
            if (mismaHora(r.getFechaHora(), fechaHora)) {
                return r;
            }
        }
        return null;
    }

  
    public abstract boolean cumplioCuota(LocalDateTime fechaHora);

    public abstract boolean esRenovable();

    public abstract double calcularCapacidadMinimaCuota();

    public abstract String getFuentePrimaria();


    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public LocalDateTime getFechaPuestaFuncionamiento() {
        return fechaPuestaFuncionamiento;
    }

    public List<RegistroMonitoreo> getMonitoreos() {
        return monitoreos;
    }

 // Calcula el total de energía sumando todos sus registros de monitoreo
    public double calcularTotalGenerado() {
        double total = 0;
        for (RegistroMonitoreo r : monitoreos) {
            total += r.getEnergiaGenerada();
        }
        return total;
    }

    // Limpia los registros que no tengan energía generada (o estén vacíos) y devuelve cuántos borró
    public int limpiarRegistrosVacios() {
        int eliminados = 0;
        java.util.Iterator<RegistroMonitoreo> it = monitoreos.iterator();
        while (it.hasNext()) {
            RegistroMonitoreo r = it.next();
            if (r.getEnergiaGenerada() == 0 && r.getCantIncidencias() == 0) { 
                it.remove();
                eliminados++;
            }
        }
        return eliminados;
    }
    
    public boolean estuvoInactivaEn(LocalDateTime fechaHora) {
        for (PeriodoInactivo periodo : inactividades) {
            boolean despuesOIgualDesde = !fechaHora.isBefore(periodo.desde);
            boolean antesOIgualHasta = (periodo.hasta == null) || !fechaHora.isAfter(periodo.hasta);
            
            if (despuesOIgualDesde && antesOIgualHasta) {
                return true;
            }
        }
        return false;
    }
   
    
    private boolean inactividadesOK() {
        if (inactividades == null) {
            return false;
        }
        LocalDateTime ultimoHasta = fechaPuestaFuncionamiento;
        for (PeriodoInactivo periodo : inactividades) {
            if (periodo == null || periodo.desde == null) {
                return false;
            }
            // Valida que la inactividad no comience antes de que la planta empiece a funcionar
            if (periodo.desde.isBefore(fechaPuestaFuncionamiento)) {
                return false;
            }
            // Valida que el inicio no sea posterior al fin
            if (periodo.hasta != null && periodo.desde.isAfter(periodo.hasta)) {
                return false;
            }
            // Valida que los períodos no se solapen
            if (ultimoHasta != null && periodo.desde.isBefore(ultimoHasta)) {
                return false;
            }
            ultimoHasta = periodo.hasta;
        }
        return true;
    }

    private boolean monitoreosOK() {
        if (monitoreos == null) {
            return false;
        }
        for (RegistroMonitoreo r : monitoreos) {
            if (r == null) {
                return false;
            }
        }
        return true;
    }
    
    private boolean mismaHora(LocalDateTime h1, LocalDateTime h2) {
        if (h1 == null || h2 == null) {
            return false;
        }
        return h1.equals(h2);
    }
    
    public LocalDateTime ultimoCambioDeEstado() {
        if (inactividades == null || inactividades.isEmpty()) {
        	return getFechaPuestaFuncionamiento();
        }
        PeriodoInactivo ultimo = inactividades.get(inactividades.size() - 1);
        if (ultimo.hasta != null) {
            return ultimo.hasta;
        }
        return ultimo.desde;
    }
    
    public boolean nuncaCumplioCuota() {
        if (monitoreos.isEmpty()) {
            return true; // Si no tiene registros, nunca cumplió
        }
        for (RegistroMonitoreo r : monitoreos) {
            if (cumplioCuota(r.getFechaHora())) {
                return false; // Si al menos una vez cumplió, ya no es de las que "nunca" cumplieron
            }
        }
        return true; // Ningún monitoreo cumplió la cuota
    }
}    