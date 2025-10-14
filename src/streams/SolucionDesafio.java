package streams;

import resources.Empleado;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static streams.AdvancedStream.loadEmpleados;

public class SolucionDesafio {
    public static void main(String[] args) {
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);

        //Calcule estadísticas de salario (mínimo, máximo, promedio)
        DoubleSummaryStatistics stats = empleados.stream()
                .mapToDouble(empleado -> empleado.getSalario().doubleValue())
                .summaryStatistics();

        System.out.println("*** Estadísticas de salario *** \n");
        System.out.println("Salario mínimo: " + stats.getMin());
        System.out.println("Salario máximo: " + stats.getMax());
        System.out.println("Salario promedio: " + stats.getAverage());

        //Agrupar por género y departamento
        Map<String, Map<String, List<Empleado>>> grupoGeneroDepto = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento)
                ));

        System.out.println("*** Empleados agrupados por género y departamento *** \n");
        grupoGeneroDepto.forEach((genero, deptos) -> {
            System.out.println("Género: " + genero);
            deptos.forEach((depto, lista) -> {
                System.out.println(" Departamento: " + depto);
                lista.forEach(empleado -> System.out.println("  - " + empleado.getNombre() + " " + empleado.getApellido()));
            });
        });

        //Obtenga el top 3 de empleados con más antigüedad
        List<Empleado> top3EmpleadosAntiguos = empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("\n *** Top 3 de empleados más antiguos *** \n");
        top3EmpleadosAntiguos.forEach(empleado ->
                System.out.println(empleado.getNombre() + " " + empleado.getApellido() + " - Ingreso: " + empleado.getFechaIng()));

        //Genere un mapa Map <String, Double> con el porcentaje de empleados activos por departamento
        Map<String, Double> porcentajeActivos = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                lista -> {
                                    long total = lista.size();
                                    long activos = lista.stream().filter(Empleado::getActive).count();
                                    return (activos * 100.0) / total;
                                }
                        )
                ));

        System.out.println("\n *** Porcentaje de empleados activos por departamento ***");
        porcentajeActivos.forEach((d, p) ->
                System.out.printf("%s -> %.2f%% activos %n", d, p));

        //Compare el rendimiento entre stream( y paralle|Stream() (tiempo de ejecución)
        //generando una lista de 5 millones de empleados con datos aleatorios. Calcular:
        //a. Salario promedio (usando stream() y parallelStream()).
        //b. Cantidad de empleados por departamento (Collectors.groupingBy).
        List<Empleado> listaGrandeEmpleados = generarEmpleadosAleatorios(5_000_000);

        //a. Salario promedio (usando stream() y parallelStream()).
        //STREAM
        System.out.println("\n *** Comparación rendimiento entre Stream y parallelStream ***");

        Instant startSeq = Instant.now();
        double promedioStream = listaGrandeEmpleados.stream()
                .mapToDouble(empleado -> empleado.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        Instant endSeq = Instant.now();

        System.out.println("\n Salario promedio secuencial: " + promedioStream + " en " +
                Duration.between(startSeq, endSeq).toMillis() + " ms");

        //PARALLELSTREAM
        Instant startPar = Instant.now();
        double promedioParallel = listaGrandeEmpleados.parallelStream()
                .mapToDouble(empleado -> empleado.getSalario().doubleValue())
                .average()
                .orElse(0.0);
        Instant endPar = Instant.now();

        System.out.println("\n Salario promedio paralelo: " + promedioParallel + " en " +
                Duration.between(startSeq, endSeq).toMillis() + " ms");

        //b. Cantidad de empleados por departamento (Collectors.groupingBy).
        Map<String, Long> conteoPorDepartamento = listaGrandeEmpleados.parallelStream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.counting()
                ));

        System.out.println("\n Cantidad de empleados por departamento (lista grande)");
        conteoPorDepartamento.forEach((d, c) -> System.out.println(d + ": " + c));
    }
    // Método auxiliar
    private static List<Empleado> generarEmpleadosAleatorios(int cantidad) {
        Random rnd = new Random();
        List<String> departamentos = Arrays.asList("TI", "Contabilidad", "Recursos Humanos", "Ventas", "Marketing");
        List<String> generos = Arrays.asList("M", "F");
        List<Empleado> lista = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {
            String nombre = "Empleado" + i;
            String genero = generos.get(rnd.nextInt(generos.size()));
            String depto = departamentos.get(rnd.nextInt(departamentos.size()));
            BigDecimal salario = BigDecimal.valueOf(500 + rnd.nextInt(4500)); // 500–5000
            LocalDate fechaIng = LocalDate.of(2015 + rnd.nextInt(10), 1 + rnd.nextInt(12), 1 + rnd.nextInt(28));
            boolean activo = rnd.nextBoolean();

            lista.add(new Empleado(nombre, "Apellido" + i, genero, depto, "Cargo" + i, salario, fechaIng, null, activo));
        }
        return lista;
    }
}
