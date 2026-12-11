# tp-poo-smartgrid
Sistema en Java para gestionar plantas de energía solares, eólicas, hidráulicas y térmicas (POO, herencia, JUnit)

# SmartGrids: Gestión de plantas de energía en Java

Trabajo práctico de **Programación Orientada a Objetos** (Java).
Sistema que registra y monitorea plantas de generación de energía (solares, eólicas, hidráulicas y térmicas) y permite consultar estadísticas sobre su funcionamiento.

## Qué hace

- Registra plantas de cuatro tipos y evita nombres duplicados.
- Registra **monitoreos** (fecha y hora, energía generada, incidencias y datos propios de cada tipo, como CO₂ o combustible en las térmicas).
- Permite **activar y desactivar** plantas, guardando el historial de períodos de inactividad.
- Consultas disponibles:
  - total de energía generado por planta
  - ranking de plantas por energía generada
  - plantas inactivas en un momento dado
  - incidencias por hora
  - histograma de cumplimiento de cuota
  - plantas renovables agrupadas por fuente
  - plantas que nunca cumplieron la cuota
  - horas sin la velocidad mínima de viento en las plantas eólicas

## Diseño

- **Herencia y polimorfismo**: la clase abstracta `Planta` se extiende en `PlantaSolar`, `PlantaEolica`, `PlantaHidraulica` y `PlantaTermica`. Los registros de monitoreo siguen la misma idea (`RegistroMonitoreo`, `RegistroMonitoreoEolica`, `RegistroMonitoreoTermica`).
- **Interfaz** `ISmartGrids`, implementada por la clase `SmartGrids`, que administra las plantas con un `Map`.
- **Invariantes de representación** (`repOK`) en cada clase, para validar siempre un estado consistente.
- **Sobrecarga de métodos** en `registrarMonitoreo`, según el tipo de planta.
- Uso de `java.time` (`LocalDateTime`) para el manejo de fechas.

## Estructura

```
src/ar/edu/ungs/prog2/smartgrids/
├── ISmartGrids.java
├── SmartGrids.java
├── Planta.java
├── PlantaSolar.java / PlantaEolica.java / PlantaHidraulica.java / PlantaTermica.java
├── RegistroMonitoreo.java / RegistroMonitoreoEolica.java / RegistroMonitoreoTermica.java
├── CodigoCliente.java
└── SmartGridsTest.java      # tests con JUnit
```

## Cómo ejecutarlo

1. Abrí el proyecto en Eclipse (File → Import → Existing Projects into Workspace) o en tu IDE de Java preferido.
2. Ejecutá los tests de `SmartGridsTest.java` con JUnit.

## Tecnologías

Java · POO · JUnit · Eclipse

## Autores

Trabajo realizado en grupo por Lautaro, Shanira y Rocio.
