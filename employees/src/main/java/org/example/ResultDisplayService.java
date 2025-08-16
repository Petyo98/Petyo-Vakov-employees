package org.example;

import java.util.List;

public class ResultDisplayService {

    public void displayResult(EmployeePair longestPair) {
        if (longestPair == null) {
            System.out.println("No employees worked together on common projects.");
            return;
        }

        System.out.println("\n" + "=".repeat(50));
        System.out.println("LONGEST COLLABORATING EMPLOYEE PAIR");
        System.out.println("=".repeat(50));
        System.out.println("Result: " + longestPair);
        System.out.printf("Employees %d and %d worked together for %d days total%n",
                longestPair.getEmp1(),
                longestPair.getEmp2(),
                longestPair.getDaysWorked());
    }

    public void displayProjectCollaborations(List<ProjectCollaboration> collaborations,
                                             int emp1Id, int emp2Id) {
        if (collaborations.isEmpty()) {
            System.out.printf("No common projects found between employees %d and %d%n", emp1Id, emp2Id);
            return;
        }

        System.out.println("\n" + "-".repeat(80));
        System.out.printf("DETAILED COLLABORATION BREAKDOWN (Employees %d & %d)%n", emp1Id, emp2Id);
        System.out.println("-".repeat(80));
        System.out.printf("%-12s %-12s %-12s %-10s %-25s%n",
                "Employee 1", "Employee 2", "Project ID", "Days", "Period");
        System.out.println("-".repeat(80));

        for (ProjectCollaboration collaboration : collaborations) {
            System.out.printf("%-12d %-12d %-12d %-10d %s to %s%n",
                    emp1Id, emp2Id,
                    collaboration.getProjectId(),
                    collaboration.getDaysWorked(),
                    collaboration.getOverlapStart(),
                    collaboration.getOverlapEnd());
        }

        long totalDays = collaborations.stream()
                .mapToLong(ProjectCollaboration::getDaysWorked)
                .sum();

        System.out.println("-".repeat(80));
        System.out.printf("TOTAL COLLABORATION DAYS: %d%n", totalDays);
    }
}
