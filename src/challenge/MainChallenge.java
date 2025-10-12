package challenge;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MainChallenge {
    public static void main(String[] args) {
        salaryStats();
        groupByGenderAndDepartment();
        topSeniorEmployees(3);
        activeEmployeesByDepartment();

        System.out.println("\n==========PERFORMANCE==========");

        var employees = Utils.generateEmployees(5_000_000);
        measureAverageFunctionPerformance(employees, StreamType.PARALLEL);
        measureAverageFunctionPerformance(employees, StreamType.SEQUENTIAL);
        measureEmployeeGroupingPerformance(employees, StreamType.PARALLEL);
        measureEmployeeGroupingPerformance(employees, StreamType.SEQUENTIAL);
    }

    static void salaryStats() {
        System.out.println("\n==========SALARY STATS (MIN, MAX & AVG)==========");
        var employees = Utils.generateEmployees();

        System.out.println("\n----------ALL HISTORICAL STATS----------");
        var historicalStats = employees.stream()
                .collect(
                        Collectors.collectingAndThen(
                                Collectors.summarizingDouble(e -> e.salary().doubleValue()),
                                stats -> new SalaryStats(stats.getMin(), stats.getMax(), stats.getAverage())
                        )
                );
        System.out.println(historicalStats);

        System.out.println("\n----------ONLY ACTIVE EMPLOYEE STATS----------");
        var activeEmployeesStats = employees.stream()
                .filter(Employee::isActive)
                .collect(
                        Collectors.collectingAndThen(
                                Collectors.summarizingDouble(e -> e.salary().doubleValue()),
                                stats -> new SalaryStats(stats.getMin(), stats.getMax(), stats.getAverage())
                        )
                );
        System.out.println(activeEmployeesStats);
    }

    static void groupByGenderAndDepartment() {
        System.out.println("\n==========GROUP BY GENDER & DEPARTMENT==========");
        var baseEmployees = Utils.generateEmployees();

        var result = baseEmployees.stream()
                .filter(Employee::isActive)
                .collect(
                        Collectors.groupingBy(
                                Employee::department,
                                Collectors.groupingBy(Employee::gender)
                        )
                );

        result.forEach((department, genderListMap) -> {
            System.out.println("\n----------" + department + " DEPARTMENT----------");
            genderListMap.forEach((gender, employees) -> System.out.println(gender + " (" + employees.size() + "):\t" + employees));
        });
    }

    static void topSeniorEmployees(Integer maxSize) {
        System.out.println("\n==========TOP " + maxSize + " SENIOR EMPLOYEES==========");

        var baseEmployees = Utils.generateEmployees();

        var result = baseEmployees.stream()
                .filter(Employee::isActive)
                .sorted(Comparator.comparing(Employee::startDate))
                .limit(maxSize)
                .toList();

        result.forEach(System.out::println);
    }

    static void activeEmployeesByDepartment() {
        System.out.println("\n==========ACTIVE EMPLOYEES BY DEPARTMENT==========");

        var baseEmployees = Utils.generateEmployees();

        var result = baseEmployees.stream()
                .collect(
                        Collectors.groupingBy(
                                Employee::department,
                                Collectors.collectingAndThen(
                                        Collectors.groupingBy(
                                                Employee::isActive,
                                                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                                        ),
                                        statusesByDepartment -> {
                                            var totalEmployees = statusesByDepartment.values().stream().mapToInt(Integer::intValue).sum();
                                            var activeEmployees = statusesByDepartment.get(true);
                                            return totalEmployees == 0 ? 0 : activeEmployees * 100.00 / totalEmployees;
                                        }
                                )
                        )
                );

        System.out.println(result);
    }

    static void measureAverageFunctionPerformance(List<Employee> employees, StreamType streamType) {
        //var employees = Utils.generateEmployees(amountOfRegisters);

        Instant start = Instant.now();
        Stream<Employee> stream = streamType.equals(StreamType.PARALLEL) ? employees.parallelStream() : employees.stream();

        var result = stream.map(Employee::salary)
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElse(0);

        Instant end = Instant.now();

        System.out.println("[" + streamType.name() + "] Result: " + result + ". Calculated in " + Duration.between(start, end).toMillis() + " ms");
    }

    static void measureEmployeeGroupingPerformance(List<Employee> employees, StreamType streamType) {
        //var employees = Utils.generateEmployees(amountOfRegisters);

        Instant start = Instant.now();
        Stream<Employee> stream = streamType.equals(StreamType.PARALLEL) ? employees.parallelStream() : employees.stream();

        var result = stream.collect(
                Collectors.groupingBy(Employee::department, Collectors.counting())
        );

        Instant end = Instant.now();

        System.out.println("[" + streamType.name() + "] Result: " + result + ". Calculated in " + Duration.between(start, end).toMillis() + " ms");
    }

    enum StreamType {PARALLEL, SEQUENTIAL}

    record SalaryStats(Double min, Double max, Double avg) {
    }

}















