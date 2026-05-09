# VIBECODING (Cursor)

## Sobre la experiencia con el agente

### 1) Dos momentos con código incorrecto o mejorable
- **Caso 1:** `main.fxml` tenía una etiqueta mal cerrada (`padding`).  
  - **Fallo:** error de XML.  
  - **Cómo lo vimos:** `javafx:run` dio `LoadException`.  
  - **Corrección:** cerrar bien `</padding>`.

- **Caso 2:** el filtro de fechas en lecturas no mostraba datos correctos.  
  - **Fallo:** límite de hora con nanosegundos.  
  - **Cómo lo vimos:** resultados raros en “hasta”.  
  - **Corrección:** usar fin de día `23:59:59`.

### 2) Evolución de prompts
- **Prompt inicial (débil):** “Haz la vista de lecturas”.  
- **Prompt mejorado:** “Crea lecturas.fxml con TableView, filtros por fecha/dispositivo, botón nueva lectura, coste automático y validaciones”.  
- **Aprendizaje:** la IA funciona mejor con instrucciones claras, pasos y reglas concretas.

### 3) Caso que funcionaba pero era tecnicamente mejorable

Si, un caso fue usar consultas de BD en el hilo de JavaFX.  
Compilaba y "funcionaba", pero puede bloquear la interfaz.  
Es mejor usar tareas en segundo plano.

## Sobre el proceso de desarrollo

### 4) Partes abordadas sin ayuda (o mínima ayuda)
* La configuración inicial de Git y configuración cursor .
* **¿Por qué?:** Es importante tener el control total del repositorio desde el principio para evitar conflictos después.

Razon: estas partes necesitan criterio humano y pruebas reales.

### 5) Vibecoding vs desarrollo tradicional
- **Más útil:** crear base del proyecto, CRUD, FXML, CSS, tests iniciales.  
- **Más difícil/confuso:** bugs de integración, diseño de arquitectura, calidad del código largo.

## Reflexión final

### 6. Conocimientos previos imprescindibles
* Es necesario saber **Programación Orientada a Objetos** y entender cómo funciona **JPA/Hibernate** (entidades y transacciones).
* **Sin estos conocimientos:** No podría detectar cuando la IA comete errores técnicos graves. Sería imposible corregir los "bugs" que la IA introduce.


### 7) Cómo cambia el perfil del desarrollador
- Menos tiempo escribiendo código repetitivo.
- Más importancia en:
  - análisis y diseño,
  - escribir buenos prompts,
  - revisar calidad y seguridad,
  - depurar y validar resultados de IA.
