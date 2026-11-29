# PSP Programa 7

Proyecto Java que implementa los cálculos PROBE del documento de la actividad:

- Correlación de Pearson y coeficiente de determinación.
- Significancia de la correlación mediante la distribución t de Student.
- Parámetros de regresión lineal `a` y `b`.
- Predicción para una estimación y su intervalo de predicción bilateral del 70%.

La aplicación de consola ejecuta los cuatro escenarios del enunciado usando los datos históricos de la tabla. El escenario 1 y 2 estiman para 386 LOC; el 3 y 4 usan programas 3-6 para estimar el programa 7 con 95 LOC.

## Requisitos

- JDK 21
- Maven 3.9 o posterior

## Ejecutar

```bash
mvn clean verify
```

`verify` ejecuta las pruebas y falla si la cobertura JaCoCo de líneas o ramas del código de producción es inferior al 100%. El informe HTML se genera en `target/site/jacoco/index.html`.

Para ejecutar la aplicación:

```bash
mvn -q exec:java -Dexec.mainClass=com.example.psp.Main
```

La API principal es `ProbeCalculator.analyze(double[] x, double[] y, double estimate)`. Requiere al menos tres pares, variación en ambos conjuntos y valores finitos; los datos inválidos se reportan como `IllegalArgumentException`.

## Jenkins

El `Jenkinsfile` usa el agente disponible, ejecuta `mvn -B -ntp clean verify` y publica los resultados de JUnit y los artefactos del build y del informe JaCoCo. El build falla si JaCoCo detecta menos del 100% de cobertura en líneas o ramas.

El agente Maven del Jenkins Docker actual tiene JDK 21 y Maven instalados. Para usarlo, crea un job de tipo **Pipeline**, conecta el repositorio Git que contiene este proyecto y selecciona `Jenkinsfile` como definición de Pipeline. Jenkins debe poder acceder al repositorio desde el contenedor. Al terminar el build, abre **Artifacts** para consultar `site/jacoco/index.html` y descargar el JAR.

Esta carpeta todavía no está conectada a un repositorio Git. Jenkins no puede hacer checkout de ella desde su contenedor mientras no esté publicada en un repositorio accesible o se configure un montaje compartido.
