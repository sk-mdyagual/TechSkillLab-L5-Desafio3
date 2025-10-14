package desafio;

import resources.Empleado;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Desafio {
    public static void main(String[] args) {
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        System.out.println("\n******** Ejecicio 1 estadisticas generales del salario: Min, Max, Average ********\n");
        var statistics = empleados.stream()
                .collect(Collectors.summarizingDouble(emp -> emp.getSalario().doubleValue()));

        System.out.println("Salario Max: " + statistics.getMax());
        System.out.println("Salario Min: " + statistics.getMin());
        System.out.println("Salario Avg: " + statistics.getAverage());
*/
        System.out.println("\n******** Ejecicio 2 agrupacion por genero y departamento ********\n");
        var groupByGenderAndDept = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento)
                ));
        System.out.println(groupByGenderAndDept);

        System.out.println("\n******** Ejecicio 3 top 3 empleados mas antiguos activos ********\n");
        var topOldestEmployees = empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .filter(Empleado::getActive)
                .limit(3)
                .toList();
        System.out.println(topOldestEmployees);

        System.out.println("\n******** Ejecicio 4 porcentaje de activos por departamento ********\n");
        Map<String,Double> activePercentageByDept = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.partitioningBy(Empleado::getActive, Collectors.counting()),
                                counts -> {
                                    long total = counts.values().stream().mapToLong(Long::longValue).sum();
                                    return total == 0 ? 0.0 : (counts.getOrDefault(true, 0L) * 100.0) / total;
                                }
                        )
                ));
        System.out.println(activePercentageByDept);

        System.out.println("\n******** Ejecicio 5 comparacion entre Stream y ParallelStream para calcular el promedio de" +
                " salario y cantidad de empleados por dpto ********\n");

        List<String> departamentos = List.of("TI", "Contabilidad", "Talento Humano", "Informática");
        List<Empleado> employeesNew = IntStream.range(0, 5_000_000)
                .mapToObj(i -> new Empleado("Nombre" + i, "Apellido" + i, "Genero" + i,
                        departamentos.get(ThreadLocalRandom.current().nextInt(departamentos.size())),
                        "Desarrollador", BigDecimal.valueOf(ThreadLocalRandom.current()
                        .nextInt(700, 3001)), LocalDate.now(), null, true))
                .toList();

        System.out.println("\n*** Promedio salarial ***\n");
        Instant startSeq = Instant.now();
        double avgSeq = employeesNew.stream()
                .map(Empleado::getSalario)
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElse(0);
        Instant endSeq = Instant.now();
        System.out.println("Promedio secuencial: " + avgSeq + " en " +
                Duration.between(startSeq, endSeq).toMillis() + " ms");

        Instant startPar = Instant.now();
        double avgParallel = employeesNew.parallelStream()
                .map(Empleado::getSalario)
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElse(0);
        Instant endPar = Instant.now();
        System.out.println("Promedio paralelo: " + avgParallel + " en " +
                Duration.between(startPar, endPar).toMillis() + " ms");

        System.out.println("\n*** Cantidad de empleados por departamento ***\n");
        Instant startSeqCount = Instant.now();
        Map<String,Long> countByDeptSeq = employeesNew.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        Instant endSeqCount = Instant.now();
        System.out.println("Conteo por departamento secuencial: " + countByDeptSeq + " en " +
                Duration.between(startSeqCount, endSeqCount).toMillis() + " ms");

        Instant startParCount = Instant.now();
        Map<String,Long> countByDeptPar = employeesNew.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        Instant endParCount = Instant.now();
        System.out.println("Conteo por departamento paralelo: " + countByDeptPar + " en " +
                Duration.between(startParCount, endParCount).toMillis() + " ms");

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
