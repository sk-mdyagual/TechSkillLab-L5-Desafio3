package streams;

import resources.Empleado;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

public class AdvancedStream {
    public static void main(String[] args) {
        //Analítica avanzada de empleados
        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);


        DoubleSummaryStatistics stats = empleados.stream()
                .collect(Collectors.summarizingDouble(e -> e.getSalario().doubleValue()));
        System.out.println("1- Salario mínimo: " + stats.getMin());
        System.out.println("2- Salario máximo: " + stats.getMax());
        System.out.println("3- Salario promedio: " + stats.getAverage());

        //Agrupación por género y departamento
        var agrupado = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getGenero,
                        Collectors.groupingBy(Empleado::getDepartamento)));
        System.out.println("########### Agrupado por género y departamento: " + agrupado);

        //Top 3 empleados con más antiguedad
        var topAntiguedad = empleados.stream()
                .sorted(Comparator.comparing(Empleado::getFechaIng))
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("########### Top 3 antiguedad: " + topAntiguedad);

        //Porcentaje de empleados activos por departamento
        var totalPorDepto = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        var activosPorDepto = empleados.stream()
                .filter(e -> e.getActive())
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        var porcentajeActivos = new java.util.HashMap<String, Double>();
        totalPorDepto.forEach((depto, total) -> {
            long activos = activosPorDepto.getOrDefault(depto, 0L);
            porcentajeActivos.put(depto, total == 0 ? 0.0 : activos * 100.0 / total);
        });
        System.out.println("########### Porcentaje de activos por departamento: " + porcentajeActivos);

        //Comparación de rendimiento stream vs parallelStream
        List<Empleado> empleadosMasivos = generarEmpleadosAleatorios(5_000_000);
        long inicio = System.currentTimeMillis();
        double promedioStream = empleadosMasivos.stream()
                .collect(Collectors.averagingDouble(e -> e.getSalario().doubleValue()));
        long fin = System.currentTimeMillis();
        System.out.println("########### Promedio salario (stream): " + promedioStream + ", tiempo: " + (fin-inicio) + "ms");

        inicio = System.currentTimeMillis();
        double promedioParallel = empleadosMasivos.parallelStream()
                .collect(Collectors.averagingDouble(e -> e.getSalario().doubleValue()));
        fin = System.currentTimeMillis();
        System.out.println("########### Promedio salario (parallelStream): " + promedioParallel + ", tiempo: " + (fin-inicio) + "ms");

        inicio = System.currentTimeMillis();
        var conteoStream = empleadosMasivos.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        fin = System.currentTimeMillis();
        System.out.println("########### Conteo por departamento (stream): " + conteoStream + ", tiempo: " + (fin-inicio) + "ms");

        inicio = System.currentTimeMillis();
        var conteoParallel = empleadosMasivos.parallelStream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento, Collectors.counting()));
        fin = System.currentTimeMillis();
        System.out.println("########### Conteo por departamento (parallelStream): " + conteoParallel + ", tiempo: " + (fin-inicio) + "ms");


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
    // Método para generar empleados aleatorios
    public static List<Empleado> generarEmpleadosAleatorios(int cantidad) {
        List<Empleado> lista = new ArrayList<>(cantidad);
        String[] nombres = {"Ana", "Luis", "Pedro", "Sofía", "Miguel", "Lucía", "Carlos", "Valeria"};
        String[] apellidos = {"Pérez", "Gómez", "Ruiz", "Torres", "Ramírez", "Díaz", "Fernández", "Luna"};
        String[] generos = {"M", "F"};
        String[] departamentos = {"Contabilidad", "Informática", "Talento Humano"};
        String[] cargos = {"Asistente", "Supervisor", "Desarrollador", "Reclutador"};
        java.util.Random rnd = new java.util.Random();
        for (int i = 0; i < cantidad; i++) {
            String nombre = nombres[rnd.nextInt(nombres.length)];
            String apellido = apellidos[rnd.nextInt(apellidos.length)];
            String genero = generos[rnd.nextInt(generos.length)];
            String departamento = departamentos[rnd.nextInt(departamentos.length)];
            String cargo = cargos[rnd.nextInt(cargos.length)];
            BigDecimal salario = BigDecimal.valueOf(500 + rnd.nextInt(2000));
            LocalDate ingreso = LocalDate.of(2015 + rnd.nextInt(10), 1 + rnd.nextInt(12), 1 + rnd.nextInt(28));
            boolean activo = rnd.nextBoolean();
            if (activo) {
                lista.add(new Empleado(nombre, apellido, genero, departamento, cargo, salario, ingreso));
            } else {
                LocalDate salida = ingreso.plusDays(rnd.nextInt(365 * 5));
                lista.add(new Empleado(nombre, apellido, genero, departamento, cargo, salario, ingreso, salida, false));
            }
        }
        return lista;
    }
}
