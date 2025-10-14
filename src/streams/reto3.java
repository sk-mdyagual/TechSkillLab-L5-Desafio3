package streams;

import resources.Empleado;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;


public class reto3 {
    public static void main(String[] args) {

        List<Empleado> empleados = new ArrayList<>();
        loadEmpleados(empleados);


        double min = Double.MAX_VALUE, max = Double.MIN_VALUE, sum = 0;
        for (Empleado emp : empleados) {
            double salario = emp.getSalario().doubleValue();
            if (salario < min) min = salario;
            if (salario > max) max = salario;
            sum += salario;
        }
        double avg = empleados.isEmpty() ? 0 : sum / empleados.size();


        System.out.println("maximo Salary: " + max);
        System.out.println("minomo Salary: " + min);
        System.out.println("Avg Salary: " + avg);


        Map<String, Map<String, List<Empleado>>> agrupado = new HashMap<>();
        for (Empleado emp : empleados) {
            String genero = emp.getGenero();
            String depto = emp.getDepartamento();

            agrupado.putIfAbsent(genero, new HashMap<>());
            Map<String, List<Empleado>> deptMap = agrupado.get(genero);
            deptMap.putIfAbsent(depto, new ArrayList<>());
            deptMap.get(depto).add(emp);
        }


        System.out.println(agrupado);


        List<Empleado> activos = new ArrayList<>();
        for (Empleado emp : empleados) {
            if (emp.getActive()) activos.add(emp);
        }
        activos.sort(Comparator.comparing(Empleado::getFechaIng));
        List<Empleado> top3 = activos.subList(0, Math.min(3, activos.size()));


        System.out.println(top3);


        Map<String, Integer> totalPorDepto = new HashMap<>();
        Map<String, Integer> activosPorDepto = new HashMap<>();

        for (Empleado emp : empleados) {
            String depto = emp.getDepartamento();
            totalPorDepto.put(depto, totalPorDepto.getOrDefault(depto, 0) + 1);
            if (emp.getActive()) {
                activosPorDepto.put(depto, activosPorDepto.getOrDefault(depto, 0) + 1);
            }
        }

        Map<String, Double> porcentajeActivos = new HashMap<>();
        for (String depto : totalPorDepto.keySet()) {
            int total = totalPorDepto.get(depto);
            int activosDepto = activosPorDepto.getOrDefault(depto, 0);
            double porcentaje = total == 0 ? 0.0 : (activosDepto * 100.0) / total;
            porcentajeActivos.put(depto, porcentaje);
        }

        System.out.println(porcentajeActivos);

        List<String> departamentos = List.of("TI", "Contabilidad", "Talento Humano", "Informática");
        List<Empleado> empleadosMasivos = new ArrayList<>();
        for (int i = 0; i < 5_000_000; i++) {
            String depto = departamentos.get(ThreadLocalRandom.current().nextInt(departamentos.size()));
            BigDecimal salario = BigDecimal.valueOf(ThreadLocalRandom.current().nextInt(700, 3001));
            empleadosMasivos.add(new Empleado("Nombre" + i, "Apellido" + i, "Genero" + i, depto, "Desarrollador", salario, LocalDate.now(), null, true));
        }
        
        Instant inicioSec = Instant.now();
        double sumaSec = 0;
        for (Empleado emp : empleadosMasivos) {
            sumaSec += emp.getSalario().doubleValue();
        }
        double promedioSec = empleadosMasivos.isEmpty() ? 0 : sumaSec / empleadosMasivos.size();
        Instant finSec = Instant.now();
        System.out.println("Promedio secuencial: " + promedioSec + " en " + Duration.between(inicioSec, finSec).toMillis() + " ms");


        Instant inicioConteoSec = Instant.now();
        Map<String, Integer> conteoDeptoSec = new HashMap<>();
        for (Empleado emp : empleadosMasivos) {
            String depto = emp.getDepartamento();
            conteoDeptoSec.put(depto, conteoDeptoSec.getOrDefault(depto, 0) + 1);
        }
        Instant finConteoSec = Instant.now();
        System.out.println("Conteo por departamento secuencial: " + conteoDeptoSec + " en " + Duration.between(inicioConteoSec, finConteoSec).toMillis() + " ms");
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
