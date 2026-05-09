# Smart Energy Manager

Aplicacion de escritorio JavaFX para la gestion de dispositivos electricos, registro de lecturas de consumo y visualizacion de metricas/alertas energeticas.

## Descripcion del proyecto

El proyecto permite:

- Gestionar dispositivos (alta, edicion, eliminacion).
- Registrar lecturas de consumo (kWh y coste).
- Consultar dashboard con resumen mensual y grafico de consumo diario.
- Aplicar filtros por dispositivo y rango de fechas.
- Exportar lecturas filtradas a CSV.
- Mostrar alertas de consumo anomalo cuando una ultima lectura supera el 150% de la media historica del dispositivo.

Tecnologias principales:

- Java 17  o superior
- JavaFX 21
- Hibernate 6.x
- H2 Database
- Maven Wrapper (`mvnw`)

## Compilacion y ejecucion

Desde la raiz del proyecto:

```bash
./mvnw clean compile
./mvnw javafx:run
```

En Windows PowerShell tambien puedes usar:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd javafx:run
```

## Captura de pantalla

`docs/captura.png`
`docs/captura2.png`
`docs/captura3.png`

![Captura de la aplicacion en funcionamiento](docs/captura.png)


## Datos del alumno/a

- Nombre: **Mohamed Khddach**
- Grupo: **Individual**

