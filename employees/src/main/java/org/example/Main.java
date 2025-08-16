package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter CSV file path: ");
            String filePath = scanner.nextLine().trim();
            CSVDataLoader dataLoader = new CSVDataLoader();
            List<ProjectRecord> records = dataLoader.loadFromFile(filePath);

            if (records.isEmpty()) {
                System.out.println("No valid records found in the file.");
                return;
            }

            CollaborationCalculator calculator = new CollaborationCalculator();
            EmployeePair longestPair = calculator.findLongestCollaboratingPair(records);

            ResultDisplayService displayService = new ResultDisplayService();
            displayService.displayResult(longestPair);

            if (longestPair != null) {
                List<ProjectCollaboration> collaborations = calculator.getProjectCollaborations(
                        records, longestPair.getEmp1(), longestPair.getEmp2());

                displayService.displayProjectCollaborations(collaborations,
                        longestPair.getEmp1(),
                        longestPair.getEmp2());
            }

        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}