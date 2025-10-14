import resources.Empleado;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) {
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        // Todo solución taller 3
        System.out.println("1. Calcule estadisticas de salario (minimo, maximo, promedio)");

        var stats = empleados.stream()
                .collect(Collectors.summarizingDouble(emp -> emp.getSalario().doubleValue()));

        System.out.println(
                "Mínimo: " + stats.getMin() + "\n" +
                "Máximo: " + stats.getMax() + "\n" +
                "Promedio: " + stats.getAverage()
        );

        System.out.println();
        System.out.println("2. Agrupe los empleados por genero y departamento");

        var agrupados = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento)));

        agrupados.forEach((genero, deptMap) -> {
            System.out.println("Género: " + genero);
            deptMap.forEach((dept, empList) -> {
                System.out.println(" Departamento: " + dept);
                empList.forEach(emp -> System.out.println("  * Nombre: " + emp.getNombre() + " " + emp.getApellido()));
            });
        });

        System.out.println();
        System.out.println("3. Obtenga el top 3 de empleados con mayor antiguedad");
        empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .forEach(emp -> System.out.println(
                        "Nombre: " + emp.getNombre() +
                        " " + emp.getApellido() +
                        ", Fecha Ingreso: " + emp.getFechaIng())
                );

        System.out.println();
        System.out.println("4. Genere un Map<String, Double> con el porcentaje de empleados activos por departamento");

        var porcentajeActivos = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.partitioningBy(Empleado::getActive, Collectors.counting()),
                                counts -> {
                                    long total = counts.values().stream().mapToLong(Long::longValue).sum();
                                    long activos = counts.getOrDefault(true, 0L);
                                    return total == 0 ? 0.0 : (activos * 100.0) / total;
                                }
                        )
                ));

        porcentajeActivos.forEach((dept, porcentaje) ->
                System.out.println("Departamento: " + dept + ", Porcentaje Activos: " + String.format("%.2f", porcentaje) + "%")
        );

        //Lista con 5M de empleados con datos aleatorios
        System.out.println();
        System.out.println("5. Comparar rendimiento stream() y parallelStream()");
        List<String> nombres = List.of("Ana", "Juan", "Pedro", "Maria", "Luis", "Carlos", "Marta", "Lucia", "Jose", "Alberto");
        List<String> apellidos = List.of("Perez", "Gomez", "Rodriguez", "Lopez", "Garcia", "Martinez", "Sanchez", "Diaz", "Fernandez", "Jimenez");
        List<String> generos = List.of("M", "F");
        List<String> departamentos = List.of("Ventas", "Marketing", "IT", "RRHH", "Finanzas");
        List<String> cargos = List.of("Analista", "Desarrollador", "Gerente", "Director", "Interno");
        List<Empleado> empleadosList = IntStream.range(0, 5_000_000)
                .mapToObj(i -> new Empleado(
                        nombres.get((int)(Math.random() * nombres.size())),
                        apellidos.get((int)(Math.random() * apellidos.size())),
                        generos.get((int)(Math.random() * generos.size())),
                        departamentos.get((int)(Math.random() * departamentos.size())),
                        cargos.get((int)(Math.random() * cargos.size())),
                        BigDecimal.valueOf((int)(Math.random() * 1000) + 300),
                        LocalDate.now().minusDays((int)(Math.random() * 3650))
                ))
                .toList();

        System.out.println("Salario Promedio");

        Instant start = Instant.now();
        double promedioSeq = empleadosList.stream()
                .mapToDouble(emp -> emp.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        Instant end = Instant.now();
        System.out.println("Promedio Secuencial: " + promedioSeq + ", Tiempo: "
                + Duration.between(start, end).toMillis() + " ms");

        start = Instant.now();
        double promedioPar = empleadosList.parallelStream()
                .mapToDouble(emp -> emp.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        end = Instant.now();
        System.out.println("Promedio Paralelo: " + promedioPar + ", Tiempo: "
                + Duration.between(start, end).toMillis() + " ms");

        System.out.println();
        System.out.println("Cantidad de empleados por departamento");

        start = Instant.now();
        var countSeq = empleadosList.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        end = Instant.now();
        System.out.println("Conteo Secuencial: " + countSeq + ", Tiempo: "
                + Duration.between(start, end).toMillis() + " ms");

        start = Instant.now();
        var countPar = empleadosList.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        end = Instant.now();
        System.out.println("Conteo Paralelo: " + countPar + ", Tiempo: "
                + Duration.between(start, end).toMillis() + " ms");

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