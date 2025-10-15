package streams;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AdvancedStream {
    @@ -26,6 +25,13 @@ public static void main(String[] args) {
                .forEach(System.out::println);
        //System.out.println(empleados);

        empleados.stream()
                .filter(Empleado::getActive)
                .sorted(Comparator.comparing(Empleado::getSalario).reversed())
                .limit(5)
                .forEach(System.out::println);


        //Promedio de salario por departamento (usando groupingBy)
        System.out.println("Resultado prom x Dept");
        var promXDept = empleados.stream()
        @@ -35,12 +41,23 @@ public static void main(String[] args) {
                ));
            System.out.println(promXDept);

            Map<String, Double> avgSalaryByDept = empleados.stream()
                    .filter(Empleado::getActive)
                    .collect(Collectors.groupingBy(
                            Empleado::getDepartamento,
                            Collectors.averagingDouble(e -> e.getSalario().doubleValue())
                    ));

            System.out.println("Estadísticas del salario");
            //Estadísticas generales de salario (usando summarizingDouble)
            var stats = empleados.stream()
                    .collect(Collectors.summarizingDouble(emp -> emp.getSalario().doubleValue()));
            System.out.println(stats);

            var salaryStats = empleados.stream()
                    .filter(Empleado::getActive)
                    .collect(Collectors.summarizingDouble(e -> e.getSalario().doubleValue()));

            System.out.println("Empleados activos e inactivos");

            //Partición de empleados activos e inactivos
            @@ -51,6 +68,9 @@ public static void main(String[] args) {
                .collect(Collectors.partitioningBy(empleado -> empleado.getSalario().doubleValue() > 600));

                System.out.println(classif);

                Map<Boolean, List<Empleado>> partitionedByActive = empleados.stream()
                        .collect(Collectors.partitioningBy(Empleado::getActive));
                //ParallelStream

                System.out.println("Composiciones avanzadas");