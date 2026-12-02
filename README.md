# PSP Programa 7

Proyecto Java que implementa los cálculos PROBE del documento de la actividad:

- Correlación de Pearson y coeficiente de determinación.
- Significancia de la correlación mediante la distribución t de Student.
- Parámetros de regresión lineal `a` y `b`.
- Predicción para una estimación y su intervalo de predicción bilateral del 70%.

La aplicación de consola ejecuta los dos escenarios definidos del enunciado usando los datos históricos de la tabla. Ambos estiman para 386 LOC.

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
- **Test:** `mvn -B -ntp verify`, ejecuta siempre las pruebas 1 y 2, publica los resultados JUnit y falla si JaCoCo detecta menos del 100% en líneas o ramas.
- **Deliver:** ejecuta los dos escenarios definidos del PDF con Maven Exec.

Está escrito como Pipeline Scripted, con el checkout dentro de Build para evitar las etapas automáticas de Declarative Pipeline.
Las entradas de las pruebas se mantienen separadas:

- `src/test/resources/com/example/psp/prueba-1-tamano.txt`: estimación y datos de tamaño; alimenta la prueba 1.
- `src/test/resources/com/example/psp/prueba-2-horas.txt`: estimación y datos de tiempo; alimenta la prueba 2.
- `src/test/resources/com/example/psp/prueba-3-tamano.txt` y `prueba-4-horas.txt`: archivos vacíos reservados para completar manualmente. Aún no se leen ni se ejecutan como pruebas.

Los archivos de las pruebas 1 y 2 contienen primero la estimación y luego una fila por programa en formato `tamaño proxy estimado|valor real`. El conjunto de pruebas normal y Jenkins siempre ejecutan ambas. Para correr una sola manualmente:

```bash
mvn -Dtest=ProbeCalculatorTest#pdfTest1CalculatesAddedModifiedSize test
mvn -Dtest=ProbeCalculatorTest#pdfTest2CalculatesDevelopmentHours test
```

Los escenarios 3 y 4 no se ejecutan en JUnit, en la aplicación de consola ni en Jenkins. Sus archivos quedan vacíos, listos para que agregues los datos cuando quieras prepararlos para ejecución manual.

El job `psp-program-7` de Jenkins está conectado a este repositorio y ejecuta el `Jenkinsfile` desde `master`. Los artefactos incluyen el JAR y el informe HTML en `target/site/jacoco/index.html`.
