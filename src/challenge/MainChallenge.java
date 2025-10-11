package challenge;

import java.util.stream.Collectors;

public class MainChallenge {
    public static void main(String[] args) {
        salaryStats();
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

    record SalaryStats (Double min, Double max, Double avg){}
}
