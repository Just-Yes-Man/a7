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

El `Jenkinsfile` define tres etapas siguiendo el pipeline de referencia:

- **Build:** `mvn -B -ntp -DskipTests clean package`.
- **Test:** `mvn -B -ntp verify`, publica los resultados JUnit y falla si JaCoCo detecta menos del 100% en líneas o ramas.
- **Deliver:** ejecuta la aplicación y sus cuatro escenarios con Maven Exec.

Está escrito como Pipeline Scripted, con el checkout dentro de Build para evitar las etapas automáticas de Declarative Pipeline.
Las cuatro pruebas del enunciado leen sus estimaciones y datos históricos desde `src/test/resources/com/example/psp/probe-tests.txt`. La etapa Test las ejecuta mediante `mvn verify`, publica los resultados JUnit y aplica la barrera de cobertura JaCoCo; no requiere pasos manuales adicionales en Jenkins.

El job `psp-program-7` de Jenkins está conectado a este repositorio y ejecuta el `Jenkinsfile` desde `master`. Los artefactos incluyen el JAR y el informe HTML en `target/site/jacoco/index.html`.
