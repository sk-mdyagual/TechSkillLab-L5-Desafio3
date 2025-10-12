import resources.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class Main {
    public static void main(String[] args) {
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        //////////////////////////////////////////////////////////////////////////////////////////////
        //Actividad 1
        //Cálculo de estadísticas de salario
        //Cálculo del salario mínimo
        Double salarioMinimo = empleados.stream()
                .min(Comparator.comparing(Empleado::getSalario))
                .map(e -> e.getSalario().doubleValue()).get();
        //Cálculo del salario máximo
        Double salarioMaximo = empleados.stream()
                .max(Comparator.comparing(Empleado::getSalario))
                .map(e -> e.getSalario().doubleValue()).get();

        //Cálculo del salario promedio
        Double salarioPromedio = empleados.stream()
                .mapToDouble(e -> e.getSalario().doubleValue())
                .average().getAsDouble();

        System.out.println("=== Calculo Estadísticas del Salario  ===");
        System.out.println("El salario minimo es: " + salarioMinimo);
        System.out.println("El salario máximo es: " + salarioMaximo);
        System.out.println("El salario promedio es: " + String.format("%.2f", salarioPromedio));

        //////////////////////////////////////////////////////////////////////////////////////////////
        //Actividad 2
        //Agrupar por género y departamento
        Map<String, List<Empleado>> mapaEmpleadosPorGeneroYDepartamento = empleados.stream()
                .collect(Collectors.groupingBy(e -> e.getGenero() + "-" + e.getDepartamento()));

        System.out.println("=== Mapa Empleados agrupados por género y departamento  ===");
        mapaEmpleadosPorGeneroYDepartamento.forEach((genero_departamento, listaEmpleadosPorGeneroYDepartamento) -> {
            System.out.println("Género Y Departamento: " + genero_departamento);
            listaEmpleadosPorGeneroYDepartamento.forEach(e ->
                    System.out.println("Empleado: " + e.getNombre() + " " + e.getApellido())
            );
            System.out.println();
        });

        //////////////////////////////////////////////////////////////////////////////////////////////
        //Actividad 3
        //Obtener los 3 empleados con más antigüedad

        List<Empleado> empleadosMayorAntiguedad = empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .collect(Collectors.toList());


        System.out.println("=== Los 3 Empleado con Mayor Antiguedad  ===");
        empleadosMayorAntiguedad.forEach(e ->
        System.out.println("Empleado: " + e.getNombre() + " " + e.getApellido() +
                " - Departamento: " + e.getDepartamento() + " - Cargo: " + e.getCargo() +
                " - Fecha de Ingreso: " + e.getFechaIng()));

        //////////////////////////////////////////////////////////////////////////////////////////////
        //Actividad Número 4
        //Generar un mapa <String,Double> con el porcentaje de empleados activos por departamento.
        Map<String,List<Empleado>> mapaEmpleadosPorDepartamento = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento));

        System.out.println("=== Porcentaje de empleados activos por departamento  ===");
        mapaEmpleadosPorDepartamento.forEach((departamento, listaEmpleadosPorDepartamento) -> {
            long numeroTotalEmpleadosPorDepto = listaEmpleadosPorDepartamento.stream().count();
            long numeroTotalEmpleadosActivosPorDepto = listaEmpleadosPorDepartamento.stream()
                    .filter(e -> e.getActive().equals(true))
                    .count();
            double porcentaje = (double)(numeroTotalEmpleadosActivosPorDepto*100/numeroTotalEmpleadosPorDepto);
            System.out.println("Departamento: " + departamento + " - " +
                            String.format("%.2f",porcentaje) + " %");
        });

        //////////////////////////////////////////////////////////////////////////////////////////////
        //Actividad Número 5
        //Generar un mapa <String,Double> con el porcentaje de empleados activos por departamento.
        /*
        * Compara el rendimiento entre .stream y parallemStream() (tiempo de ejecución) generando una
        * lista de 5 millones de empleados con datos aleatorios.
        *    -Calcular Salario Promedio(usando stream y parallelStream).
        *    -Cantidad de Empleados por departamento(collectors.groupby)
        * */
        List<Empleado> empleadosPruebaPerformance = IntStream.range(0, 5_000_000)
                .mapToObj(i -> new Empleado("Nombre" + i, "Apellido" + i, "Genero"+i, "TI", "Desarrollador",
                        new BigDecimal("2500"), LocalDate.now(), null, true))
                .toList();

        //Actividad Número 5.1
        //Cálculo del salario promedio
        //Secuencial
        Instant startSeq = Instant.now();
        Double salarioPromedioSecuencial = empleadosPruebaPerformance.stream()
                .mapToDouble(e -> e.getSalario().doubleValue())
                .average().getAsDouble();
        Instant endSeq = Instant.now();
        System.out.println("=== Calculo Salario Promedio - Performance  ===");
        System.out.println("Promedio secuencial: " + salarioPromedioSecuencial + " en " +
                Duration.between(startSeq, endSeq).toMillis() + " ms");

        //Paralelo
        Instant startPar = Instant.now();
        Double salarioPromedioParalelo = empleadosPruebaPerformance.parallelStream()
                .mapToDouble(e -> e.getSalario().doubleValue())
                .average().getAsDouble();
        Instant endPar = Instant.now();
        System.out.println("Promedio paralelo: " + salarioPromedioParalelo + " en " +
                Duration.between(startPar, endPar).toMillis() + " ms");

        System.out.println();
        //Actividad Número 5.2
        //Calculo del número de empleados por departamento
        //Secuencial
        Instant startSeq2 = Instant.now();
        Map<String,Long> mapaNumeroEmpleadosPorDeptoSeq = empleadosPruebaPerformance.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        System.out.println("=== Calculo Número de Empleados por Departamento - Performance  ===");
        mapaNumeroEmpleadosPorDeptoSeq.forEach((departamento, numeroEmpleadosPorDepto) -> {
            System.out.println("Departamento: " + departamento + " - Número de Empleados: " + numeroEmpleadosPorDepto);
        });

        Instant endSeq2 = Instant.now();
        System.out.println("Calculo Número de Empleados por Departamento -  secuencial: " + mapaNumeroEmpleadosPorDeptoSeq + " en " +
                Duration.between(startSeq2, endSeq2).toMillis() + " ms");

        //Paralelo
        Instant startPar2 = Instant.now();
        Map<String,Long> mapaNumeroEmpleadosPorDeptoPar = empleadosPruebaPerformance.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));

        mapaNumeroEmpleadosPorDeptoPar.forEach((departamento, numeroEmpleadosPorDepto) -> {
            System.out.println("Departamento: " + departamento + " - Número de Empleados: " + numeroEmpleadosPorDepto);
        });

        Instant endPar2 = Instant.now();
        System.out.println("Calculo Número de Empleados por Departamento -  paralelo: " + mapaNumeroEmpleadosPorDeptoPar + " en " +
                Duration.between(startPar2, endPar2).toMillis() + " ms");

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