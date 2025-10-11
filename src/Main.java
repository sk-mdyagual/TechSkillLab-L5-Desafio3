import resources.Empleado;
import resources.RandomEmpleados;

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

public class Main {
    public static void main(String[] args) {
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        //Desafio 3:
        //1. Calculo de estadisticas del salario: (minimo, maximo, promedio)
        //--- salario minimo
        Double salarioMinimo = empleados.stream()
                .map(Empleado::getSalario)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO)
                .doubleValue();

        System.out.println("--------------------------");
        System.out.println("RESULTADO: SALARIO MINIMO");
        System.out.println(salarioMinimo);
        //--- salario maximo
        Double salarioMaximo = empleados.stream()
                .map(Empleado::getSalario)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO)
                .doubleValue();
        System.out.println("--------------------------");
        System.out.println("RESULTADO: SALARIO MAXIMO");
        System.out.println(salarioMaximo);
        //--- Salario promedio
        Double salarioPromedio = empleados.stream()
                .map(Empleado::getSalario)
                .collect(Collectors.averagingDouble(BigDecimal::doubleValue));
        System.out.println("--------------------------");
        System.out.println("RESULTADO: SALARIO PROMEDIO");
        System.out.println(salarioPromedio);

        //2. Agrupar por genero y por departamento
        // empleados agrupados por genero
        Map<String, Integer> empleadosPorGenero = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getGenero,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                Long::intValue
                        )));
        // empleados agrupados por departamento
        Map<String, Integer> empleadosPorDepartamento = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                Long::intValue
                        )));
        // empleados agrupados por genero y departamento
        Map<String, Map<String, Integer>> empleadosPorGeneroYDepartamento = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento,
                                Collectors.collectingAndThen(
                                        Collectors.counting(),
                                        Long::intValue
                                ))));
        System.out.println("--------------------------");
        System.out.println("RESULTADO: EMPLEADOS POR GENERO Y DEPARTAMENTO");
        System.out.printf("Empleados agrupados por genero: %s%n", empleadosPorGenero);
        System.out.printf("Empleados agrupados por departamento: %s%n", empleadosPorDepartamento);
        System.out.printf("Empleados agrupados por genero y departamento: %s%n", empleadosPorGeneroYDepartamento);


        //3. Top 3 empleado con mas antiguedad
        List<Empleado> topTresEmpleadosMasAntiguos = empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .toList();
        System.out.println("--------------------------");
        System.out.println("RESULTADO: TOP 3 EMPLEADOS CON MAS ANTIGUEDAD");
        topTresEmpleadosMasAntiguos.forEach(System.out::println);

        //4. Mapa<String, Double> departamento de empleado - procentaje empleados activos
        Map<String, Double> empleadosDeptPorcentajeActivos = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    long totalEmpleados = list.size();
                                    long empleadosActivos = list.stream().filter(Empleado::getActive).count();
                                    return (empleadosActivos * 100.0) / totalEmpleados;
                                }
                        )));
        System.out.println("--------------------------");
        System.out.println("RESULTADO: PORCENTAJE DE EMPLEADOS ACTIVOS POR DEPARTAMENTO");
        System.out.println(empleadosDeptPorcentajeActivos);
        Map<String, Map<Boolean, Integer>> empleadosDeptContInactivosActivos = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento,
                        Collectors.groupingBy(Empleado::getActive,
                                Collectors.collectingAndThen(
                                        Collectors.counting(),
                                        Long::intValue
                                ))));
        System.out.println(empleadosDeptContInactivosActivos);
        //5. Rendimiento Stream() vs ParallelStream() (Tiempo de ejecucion)
        // ---- Lista de 5 millones de empleados
        List<Empleado> listaEmpleados5Millones = RandomEmpleados.empleadosBigList();
        // ------ Salario promedio
        // -------  tiempo de ejecucion con stream()
        Instant startSeq = Instant.now();
        Double bigSalarioPromedio = listaEmpleados5Millones.stream()
                .map(Empleado::getSalario)
                .collect(Collectors.averagingDouble(BigDecimal::doubleValue));
        Instant endSeq = Instant.now();
        System.out.println("Salario promedio secuencial: " + bigSalarioPromedio + " en " +
                Duration.between(startSeq, endSeq).toMillis() + " ms");
        // -------  tiempo de ejecucion con parallelStream()
        Instant startPar = Instant.now();
        Double bigSalarioPromedioPar = listaEmpleados5Millones.parallelStream()
                .map(Empleado::getSalario)
                .collect(Collectors.averagingDouble(BigDecimal::doubleValue));
        Instant endPar = Instant.now();
        System.out.println("Salario promedio paralelo: " + bigSalarioPromedioPar + " en " +
                Duration.between(startPar, endPar).toMillis() + " ms");

        // ------ Cantidad de empleados por departamento
        // -------  tiempo de ejecucion con stream()
        Instant startSeqDept = Instant.now();
        Map<String, Integer> bigEmpleadosPorDepartamento = listaEmpleados5Millones.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                Long::intValue
                        )));
        Instant endSeqDept = Instant.now();
        System.out.println("Empleados por departamento secuencial: " + bigEmpleadosPorDepartamento + " en " +
                Duration.between(startSeqDept, endSeqDept).toMillis() + " ms");
        // -------  tiempo de ejecucion con parallelStream()
        Instant startParDept = Instant.now();
        Map<String, Integer> bigEmpleadosPorDepartamentoPar = listaEmpleados5Millones.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                Long::intValue
                        )));
        Instant endParDept = Instant.now();
        System.out.println("Empleados por departamento paralelo: " + bigEmpleadosPorDepartamentoPar + " en " +
                Duration.between(startParDept, endParDept).toMillis() + " ms");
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