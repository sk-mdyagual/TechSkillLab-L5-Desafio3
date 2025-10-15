package streams;

import java.math.BigDecimal;
import java.net.StandardSocketOptions;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class Exercises {
    public static void main(String[] args) {
        //Implementar un programa que usando Streams y Lambdas:
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        //1. Calcule estadisticas de salario (mínimo, máximo, promedio)
        System.out.println("\n------------------Punto 1--------------------------------");

        var stats= empleados.stream()
                .filter(Empleado::getActive)
                .map(Empleado::getSalario)
                .mapToDouble(BigDecimal::doubleValue)
                .summaryStatistics();
        System.out.println("Estadísticas de salario:");
        System.out.println("Mínimo: " + stats.getMin());
        System.out.println("Máximo: " + stats.getMax());
        System.out.println("Promedio: " + stats.getAverage());

        System.out.println("\n---------------------------------------------------");
        var sum= empleados.stream()
                        .filter(empleado -> empleado.getActive())
                                .map(empleado -> empleado.getSalario())
                                        .mapToDouble(BigDecimal::doubleValue)
                                                .sum();
        System.out.println("Suma de salarios: " + sum);


        var stats2 = empleados.stream()
                .filter(Empleado::getActive)
                .collect(Collectors.summarizingDouble(e -> e.getSalario().doubleValue()));

        System.out.println("Estadísticas de salario (método 2):");
        System.out.println("Mínimo: " + stats2.getMin());
        System.out.println("Máximo: " + stats2.getMax());
        System.out.println("Promedio: " + stats2.getAverage());

        //2. Agrupe por genero y departamento, y cuente el número de empleados en cada grupo
        System.out.println("\n------------------Punto 2--------------------------------");

        var grouped = empleados.stream()
                .filter(Empleado::getActive)
                .collect(Collectors.groupingBy(
                        e -> e.getGenero() + " - " + e.getDepartamento(),
                        Collectors.counting()
                ));
        System.out.println("\nNúmero de empleados por género y departamento:");
        grouped.forEach((key, count) ->
            System.out.println(key + ": " + count)
        );

        //3.Obtenga el top 3 de empleados con mas antiguedad
        System.out.println("\n------------------Punto 3--------------------------------");

        System.out.println("\nTop 3 empleados con más antigüedad:");
        empleados.stream()
                .filter(Empleado::getActive)
                //.sorted((e1, e2) -> e1.getFechaIng().compareTo(e2.getFechaIng()))
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .forEach(System.out::println);

        //4. Genere un mapa Map<String,Double> con el porcentaje de empleados activos por departamento
        System.out.println("\n------------------Punto 4--------------------------------");
        Map<String,Double> activePercentageByDept = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.partitioningBy(Empleado::getActive, Collectors.counting()),
                                counts -> {
                                    long activeCount = counts.getOrDefault(true, 0L);
                                    long totalCount = counts.values().stream().mapToLong(Long::longValue).sum();
                                    return totalCount == 0 ? 0.0 : (activeCount * 100.0) / totalCount;
                                }
                        )
                ));

        System.out.println("\nPorcentaje de empleados activos por departamento:");
        activePercentageByDept.forEach((dept, percentage) ->
            System.out.println(dept + ": " + percentage + "%")
        );

        // 5. Compare el rendimiento entre .stream() y parallelStream() (tiempo de ejecución)
        // generando una lista de 5 millones de empleados con datos aleatorios. Calcular
        // a. Salario promedio usando stream() y parallelStream()
        // b. Cantidad de empleados por departamento (Collector groupingBy)
        System.out.println("\n------------------Punto 5--------------------------------");

        //a.
        List<Empleado> largeList = new ArrayList<>();
        for (int i = 0; i < 5_000_000; i++) {
            largeList.add(new Empleado("Nombre" + i, "Apellido" + i, i % 2 == 0 ? "M" : "F",
                    "Dept" + (i % 10), "Puesto" + (i % 5),
                    BigDecimal.valueOf(500 + (i % 1500)),
                    LocalDate.now().minusDays(i % 3650)));
        }
        long startTime = System.currentTimeMillis();
        double avgSalaryStream = largeList.stream()
                .filter(Empleado::getActive)
                .mapToDouble(e -> e.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        long endTime = System.currentTimeMillis();
        System.out.println("\nSalario promedio usando stream(): " + avgSalaryStream +
                " (Tiempo: " + (endTime - startTime) + " ms)");
        startTime = System.currentTimeMillis();
        double avgSalaryParallel = largeList.parallelStream()
                .filter(Empleado::getActive)
                .mapToDouble(e -> e.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        endTime = System.currentTimeMillis();
        System.out.println("Salario promedio usando parallelStream(): " + avgSalaryParallel +
                " (Tiempo: " + (endTime - startTime) + " ms)");
        //b.
        startTime = System.currentTimeMillis();
        var countByDeptStream = largeList.stream()
                .filter(Empleado::getActive)
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.counting()
                ));
        endTime = System.currentTimeMillis();
        System.out.println("\nCantidad de empleados por departamento usando stream(): (Tiempo: " + (endTime - startTime) + " ms)");
        countByDeptStream.forEach((dept, count) ->
            System.out.println(dept + ": " + count)
        );
        startTime = System.currentTimeMillis();
        var countByDeptParallel = largeList.parallelStream()
                .filter(Empleado::getActive)
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.counting()
                ));
        endTime = System.currentTimeMillis();
        System.out.println("\nCantidad de empleados por departamento usando parallelStream(): (Tiempo: " + (endTime - startTime) + " ms)");
        countByDeptParallel.forEach((dept, count) ->
            System.out.println(dept + ": " + count)
        );

    }

    public static void loadEmpleados(List<Empleado> empleadoList){
        empleadoList.add(new Empleado("María", "Rodríguez", "F", "Contabilidad", "Asistente Contable", new BigDecimal(700), LocalDate.parse("2021-04-01")));
        empleadoList.add(new Empleado("Juan", "Gutierrez", "M", "Talento Humano", "Reclutador", new BigDecimal(500), LocalDate.parse("2023-03-11"), LocalDate.parse("2024-04-01"), false));
        empleadoList.add(new Empleado("José", "Albornoz", "M","Contabilidad", "Asistente Contable", new BigDecimal(800), LocalDate.parse("2020-08-15"), LocalDate.parse("2023-05-01"), false));
        empleadoList.add(new Empleado("Julián", "Flores", "M", "Informática", "Soporte TI", new BigDecimal(800), LocalDate.parse("2023-11-01")));
        empleadoList.add(new Empleado("Camila", "Mendoza","F", "Informática", "Desarrollador UI/UX", new BigDecimal(1000), LocalDate.parse("2021-07-08")));
        empleadoList.add(new Empleado("Camilo", "López", "M", "Contabilidad", "Supervisor Contable", new BigDecimal(1500), LocalDate.parse("2020-04-11")));
        empleadoList.add(new Empleado("Manuel", "Játiva", "M", "Contabilidad", "Asistente Contable", new BigDecimal(850), LocalDate.parse("2023-06-03")));
        empleadoList.add(new Empleado("Carlos", "Franco", "M", "Talento Humano", "Reclutador", new BigDecimal(650), LocalDate.parse("2023-01-07"), LocalDate.parse("2024-12-09"), false));
        empleadoList.add(new Empleado("Raúl", "Echeverría", "M", "Informática", "Infraestructura TI", new BigDecimal(950), LocalDate.parse("2020-02-14")));
        empleadoList.add(new Empleado("Estefanía", "Mendoza", "F", "Talento Humano", "Supervisora TH", new BigDecimal(1600), LocalDate.parse("2021-09-21")));
        empleadoList.add(new Empleado("Julie", "Flores", "F", "Informática", "Desarrollador", new BigDecimal(1200), LocalDate.parse("2021-12-10")));
        empleadoList.add(new Empleado("Melissa", "Morocho", "F","Contabilidad", "Asistente Contable", new BigDecimal(820), LocalDate.parse("2022-05-22"), LocalDate.parse("2023-07-09"), false));
        empleadoList.add(new Empleado("Camila", "Mendez", "F", "Contabilidad", "Asistente Cuentas", new BigDecimal(860), LocalDate.parse("2020-10-01")));
        empleadoList.add(new Empleado("José", "Rodríguez", "M","Informática", "Tester QA", new BigDecimal(1100), LocalDate.parse("2021-10-01")));
        empleadoList.add(new Empleado("Esteban", "Gutierrez","M", "Talento Humano", "Reclutador", new BigDecimal(700), LocalDate.parse("2023-04-01")));
        empleadoList.add(new Empleado("María", "López","F", "Contabilidad", "Asistente Contable", new BigDecimal(840), LocalDate.parse("2020-02-20"), LocalDate.parse("2024-07-15"), false));
        empleadoList.add(new Empleado("Cecilia", "Marín","F", "Informática", "Supervisora TI", new BigDecimal(2000), LocalDate.parse("2020-04-21")));
        empleadoList.add(new Empleado("Edison", "Cáceres","M", "Informática", "Desarrollador TI", new BigDecimal(1300), LocalDate.parse("2023-07-07")));
        empleadoList.add(new Empleado("María", "Silva", "F","Contabilidad", "Asistente Contable", new BigDecimal(900), LocalDate.parse("2021-11-15"), LocalDate.parse("2022-08-09"), false));

    }
}
