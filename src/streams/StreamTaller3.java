package streams;

import resources.Empleado;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StreamTaller3 {
    public static void main (String[] args){
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        /**
         * Estadísticas de salario (mínimo, máximo, promedio)
         */
        BigDecimal salarioMin = empleados.stream()
                .map((Empleado::getSalario))
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal salarioMax = empleados.stream()
                .map(Empleado::getSalario)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        Double salarioAvg = empleados.stream()
                .collect(Collectors.averagingDouble(emp -> emp.getSalario().doubleValue()));
        System.out.println("---- Estadísticas de salario (mínimo, máximo, promedio) ----");
        System.out.println("Salario mínimo: " + salarioMin);
        System.out.println("Salario máximo: " + salarioMax);
        System.out.println("Salario promedio: " + salarioAvg);

        /**
         * Agrupar por género y departamento
         */
        Map<String, Map<String, List<Empleado>>> generoDepto = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento)
                ));

        System.out.println("---- Agrupar por género y departamento ----");
        generoDepto.forEach((genero, depto) -> {
            System.out.println("Género: " + genero);
            depto.forEach((deptos, empls) -> {
                System.out.println("  Departamento: " + deptos);
                empls.forEach(System.out::println);
            });
        });

        /**
         * Top 3 de empleados con más antigüedad
         */
        List<Empleado> topEmpleados = empleados.stream()
                .filter(empl -> empl.getActive().equals(Boolean.TRUE))
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("---- Top 3 de empleados con más antigüedad ----");
        topEmpleados.forEach(System.out::println);

        /**
         * Porcentaje de empleados activos por departamento
         */
        Map<String, Double> emplActivos = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.teeing(
                                Collectors.filtering(Empleado::getActive, Collectors.counting()),
                                Collectors.counting(),
                                (activos, total) -> (total == 0) ? 0.0 : (activos * 100) / total
                        )
                ));

        System.out.println("---- Porcentaje de empleados activos por departamento ----");
        emplActivos.forEach((depto, porcentaje) ->
                System.out.println("Departamento: " + depto + " - Porcentaje empleados activos: " + porcentaje + "%"));

        /**
         * Comparación rendimiento entre .stream() y .parallelStream()
         */

        List<Empleado> empleadosRandom = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < 5000000; i++) {
            empleadosRandom.add(new Empleado(
                    "Nombre" + i,
                    "Apellido" + i,
                    random.nextBoolean() ? "M" : "F",
                    "Depto" + (random.nextInt(5) + 1),
                    "Cargo" + (random.nextInt(5) + 1),
                    BigDecimal.valueOf(1000 + random.nextInt(4000)),
                    LocalDate.of(2000 + random.nextInt(24), 1 + random.nextInt(12), 1 + random.nextInt(28)),
                    null,
                    random.nextBoolean()
            ));
        }

        //Salario promedio .stream() vs .parallelStream()
        long iniStream = System.currentTimeMillis();
        double promedioStream = empleadosRandom.stream()
                .collect(Collectors.averagingDouble(e -> e.getSalario().doubleValue()));
        long finStream = System.currentTimeMillis();

        long iniParallel = System.currentTimeMillis();
        double promedioParallel = empleadosRandom.parallelStream()
                .collect(Collectors.averagingDouble(e -> e.getSalario().doubleValue()));
        long finParallel = System.currentTimeMillis();

        System.out.println("\n ---- Salario promedio .stream() vs .parallelStream() ----");
        System.out.println("Salario promedio con stream(): " + promedioStream + " - Tiempo: " + (finStream - iniStream) + " ms");
        System.out.println("Salario promedio con parallelStream(): " + promedioParallel + " - Tiempo: " + (finParallel - iniParallel) + " ms");

        //Cantidad de empleados por departamento
        long iniStream2 = System.currentTimeMillis();
        Map<String, Long> empDeptoStream = empleadosRandom.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        long finStream2 = System.currentTimeMillis();

        long iniParallel2 = System.currentTimeMillis();
        Map<String, Long> empDeptoParallel = empleadosRandom.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        long finParallel2 = System.currentTimeMillis();

        System.out.println("\n ---- Cantidad de empleados por departamento .stream() vs .parallelStream() ----");
        System.out.println("Cantidad empleados por departamento con stream() - Tiempo " + (finStream2 - iniStream2) + " ms");
        empDeptoStream.forEach((depto, total) -> {
            System.out.println("Departamento: " + depto + " - Empleados: " + total);
        });
        System.out.println("\nCantidad empleados por departamento con parallelStream() - Tiempo " + (finParallel2 - iniParallel2) + " ms");
        empDeptoParallel.forEach((depto, total) -> {
            System.out.println("Departamento: " + depto + " - Empleados: " + total);
        });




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
