# Taller práctico clase 3 Programación funcional

En el presente repositorio se realiza la solución al ejercicio planteado con las respectivas evidencias. Para la
realización de este ejercicio y los siguientes
se toma la decisión de crear nuevas clases las cuales se encuentran bajo el paquete `challenge`. En este se creó una
nueva clase main y una nueva clase
para representar a los empleados. Ya que en el taller priorizamos la inmutabilidad se decidió utilizar un Java Record.

- [Enunciado](#enunciado)

## Enunciado

Implementar un programa que, usando **Streams** y **Lambdas**, realice lo siguiente:

1. Calcule **estadísticas de salario** (mínimo, máximo, promedio).
2. Agrupe por **género** y **departamento**.
3. Obtenga el **top 3 de empleados con más antigüedad**.
4. Genere un mapa `Map<String, Double>` con el **porcentaje de empleados activos por departamento**.
5. Compare el **rendimiento** entre `.stream()` y `.parallelStream()` (tiempo de ejecución) generando una lista de **5
   millones de empleados** con datos aleatorios.

    * a. Calcular **salario promedio** (usando `stream()` y `parallelStream()`).
    * b. Calcular **cantidad de empleados por departamento** (usando `Collectors.groupingBy`).

### Criterios de evaluación

| Criterio                                                                                      | Puntos  |
|-----------------------------------------------------------------------------------------------|---------|
| Actividad #1                                                                                  | 15      |
| Actividad #2                                                                                  | 15      |
| Actividad #3                                                                                  | 15      |
| Actividad #4                                                                                  | 15      |
| Actividad #5                                                                                  | 20      |
| Captura de pantalla que muestra los puntos anteriores funcionando correctamente en la consola | 20      |
| **Total**                                                                                     | **100** |

---

## Estadísticas de salario (mínimo, máximo, promedio)

La solución a este punto se encuentra en `MainChallenge.salaryStats()`.

![Salary stats](./images/output-salary-stats.png)

## Agrupación por género y departamento

La solución a este punto se encuentra en `MainChallenge.groupByGenderAndDepartment()`.

![Group by gender & department](./images/output-grouped.png)

## Top 3 empleados más antiguos

La solución a este punto se encuentra en `MainChallenge.topSeniorEmployees()`.

![Top 3 senior](./images/output-top-senior.png)

## Porcentaje de empleados activos por departamento

La solución a este punto se encuentra en `MainChallenge.activeEmployeesByDepartment()`.

![Active percentage by department](./images/output-active-by-dept.png)

## Rendimiento

### Rendimiento de la función de promedio

La solución a este punto se encuentra en `MainChallenge.measureAverageFunctionPerformance()`. Para este punto se
realizan
multiples ejecuciones del programa e inicialmente se identificó que en la mayoría de los casos es más rápida la
ejecución secuencial que la paralela.
Aunque en algunos casos la paralela era casi igual de rápida o incluso más rápida que la paralela.

![Test 1](./images/performance-avg-1.png)

![Test 2](./images/performance-avg-2.png)

![Test 3](./images/performance-avg-3.png)

No obstante, se realizaron más validaciones, como aumentando la cantidad de registros. Donde la ejecución paralela es
más rápida. Pero siempre esta primera "ejecución" después de cambiar los parámetros es significativamente más lenta que
las demás y al re-ejecutar los tiempos se igualan.

![Test 4](./images/performance-avg-4.png)

Haciendo más ajustes se realiza la prueba de primero ejecutar las secuenciales que las paralelas, y se evidencia que en
su mayoría ahora las secuenciales son más lentas. Y si se vuelve a invertir el orden, las secuenciales vuelven a ser más
lentas. Por lo cual este escenario no es el ideal para medir correctamente el performance de ambas opciones, ambas son
igualmente válidas.

![Test 5](./images/performance-avg-5.png)

### Rendimiento de la función de agrupación

La solución a este punto se encuentra en `MainChallenge.measureEmployeeGroupingPerformance()`. Para este punto se
realizan
multiples ejecuciones del programa e inicialmente se identificó que en la totalidad de los casos, la ejecución paralela
es más rápida.

![Test 1](./images/performance-group-1.png)

![Test 2](./images/performance-group-2.png)

![Test 3](./images/performance-group-3.png)

Incluso al cambiar el orden, sigue siendo más rápida la paralela:

![Test 4](./images/performance-group-4.png)

Y al aumentar la cantidad de registros se evidencia aún más la eficiencia de la ejecución paralela.

![Test 5](./images/performance-group-5.png)

## Output completo

```
==========SALARY STATS (MIN, MAX & AVG)==========

----------ALL HISTORICAL STATS----------
SalaryStats[min=1000.0, max=30000.0, avg=9829.5]

----------ONLY ACTIVE EMPLOYEE STATS----------
SalaryStats[min=1000.0, max=23000.0, avg=8599.333333333334]

==========GROUP BY GENDER & DEPARTMENT==========

----------IT DEPARTMENT----------
MALE (2):	[Employee[name=Gabriel, lastName=Ronaldo, gender=MALE, department=IT, position=Software Engineer, salary=10000, startDate=2024-09-01, terminationDate=null, isActive=true, isSupervisor=true], Employee[name=Esteban, lastName=Moreno, gender=MALE, department=IT, position=Software Engineer, salary=9800, startDate=2023-09-01, terminationDate=null, isActive=true, isSupervisor=false]]

----------ADMINISTRATIVE DEPARTMENT----------
FEMALE (2):	[Employee[name=Laura, lastName=Chicharito, gender=FEMALE, department=ADMINISTRATIVE, position=CEO, salary=23000, startDate=2020-09-01, terminationDate=null, isActive=true, isSupervisor=false], Employee[name=John, lastName=Unoe, gender=FEMALE, department=ADMINISTRATIVE, position=Cool dude, salary=2000, startDate=2023-03-03, terminationDate=null, isActive=true, isSupervisor=false]]

----------DATA DEPARTMENT----------
FEMALE (2):	[Employee[name=Luisa, lastName=Benzema, gender=FEMALE, department=DATA, position=Data Analyst, salary=10200, startDate=2020-09-06, terminationDate=null, isActive=true, isSupervisor=false], Employee[name=John, lastName=Doe, gender=FEMALE, department=DATA, position=Cool dude that knows python, salary=6000, startDate=2023-03-03, terminationDate=null, isActive=true, isSupervisor=false]]
MALE (1):	[Employee[name=Pablo, lastName=Bale, gender=MALE, department=DATA, position=Data Engineer, salary=15540, startDate=2023-01-02, terminationDate=null, isActive=true, isSupervisor=true]]

----------HUMAN_RESOURCES DEPARTMENT----------
FEMALE (2):	[Employee[name=Maria José, lastName=Yamal, gender=FEMALE, department=HUMAN_RESOURCES, position=Psychologist, salary=5500, startDate=2025-06-10, terminationDate=null, isActive=true, isSupervisor=true], Employee[name=Jane, lastName=Doe, gender=FEMALE, department=HUMAN_RESOURCES, position=Talent Acquisitor, salary=6000, startDate=2023-03-03, terminationDate=null, isActive=true, isSupervisor=false]]
MALE (1):	[Employee[name=John, lastName=Mbappe, gender=MALE, department=HUMAN_RESOURCES, position=Psychologist, salary=3400, startDate=2024-08-01, terminationDate=null, isActive=true, isSupervisor=false]]

----------SECURITY DEPARTMENT----------
FEMALE (2):	[Employee[name=Sofia, lastName=Messi, gender=FEMALE, department=SECURITY, position=Security Analyst, salary=8500, startDate=2024-07-21, terminationDate=null, isActive=true, isSupervisor=true], Employee[name=Super, lastName=Man, gender=FEMALE, department=SECURITY, position=Super, salary=1000, startDate=2023-03-03, terminationDate=null, isActive=true, isSupervisor=false]]

----------ACCOUNTING DEPARTMENT----------
FEMALE (3):	[Employee[name=Pepita, lastName=Falcao, gender=FEMALE, department=ACCOUNTING, position=Accountant, salary=7300, startDate=2022-09-01, terminationDate=null, isActive=true, isSupervisor=true], Employee[name=Gabriela, lastName=Rooney, gender=FEMALE, department=ACCOUNTING, position=Accountant, salary=13750, startDate=2021-09-01, terminationDate=null, isActive=true, isSupervisor=false], Employee[name=Jane, lastName=Unoe, gender=FEMALE, department=ACCOUNTING, position=Master of books, salary=7000, startDate=2023-03-03, terminationDate=null, isActive=true, isSupervisor=false]]

==========TOP 3 SENIOR EMPLOYEES==========
Employee[name=Laura, lastName=Chicharito, gender=FEMALE, department=ADMINISTRATIVE, position=CEO, salary=23000, startDate=2020-09-01, terminationDate=null, isActive=true, isSupervisor=false]
Employee[name=Luisa, lastName=Benzema, gender=FEMALE, department=DATA, position=Data Analyst, salary=10200, startDate=2020-09-06, terminationDate=null, isActive=true, isSupervisor=false]
Employee[name=Gabriela, lastName=Rooney, gender=FEMALE, department=ACCOUNTING, position=Accountant, salary=13750, startDate=2021-09-01, terminationDate=null, isActive=true, isSupervisor=false]

==========ACTIVE EMPLOYEES BY DEPARTMENT==========
{IT=50.0, ADMINISTRATIVE=100.0, DATA=75.0, HUMAN_RESOURCES=75.0, SECURITY=100.0, ACCOUNTING=75.0}

==========PERFORMANCE==========
[PARALLEL] Result: 777.0. Calculated in 36 ms
[SEQUENTIAL] Result: 777.0. Calculated in 20 ms
[PARALLEL] Result: {IT=2500000, DATA=833333, HUMAN_RESOURCES=1666667}. Calculated in 55 ms
[SEQUENTIAL] Result: {IT=2500000, DATA=833333, HUMAN_RESOURCES=1666667}. Calculated in 157 ms
```
