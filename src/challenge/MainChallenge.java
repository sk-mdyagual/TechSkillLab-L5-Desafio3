package challenge;

import java.util.Comparator;
import java.util.stream.Collectors;

public class MainChallenge {
    public static void main(String[] args) {
        //salaryStats();
        //groupByGenderAndDepartment();
        //topSeniorEmployees(3);
        activeEmployeesByDepartment();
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

    record SalaryStats(Double min, Double max, Double avg) {
    }

}















