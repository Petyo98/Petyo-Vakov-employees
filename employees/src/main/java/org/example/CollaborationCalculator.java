package org.example;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class CollaborationCalculator {

    public EmployeePair findLongestCollaboratingPair(List<ProjectRecord> records) {
        if (records == null || records.isEmpty()) {
            return null;
        }

        Map<String, Long> pairTotalDays = calculatePairCollaborationDays(records);

        return pairTotalDays.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> {
                    String[] ids = entry.getKey().split("-");
                    return new EmployeePair(Integer.parseInt(ids[0]),
                            Integer.parseInt(ids[1]),
                            entry.getValue());
                })
                .orElse(null);
    }

    public List<ProjectCollaboration> getProjectCollaborations(List<ProjectRecord> records,
                                                               int emp1Id, int emp2Id) {
        Map<Integer, List<ProjectRecord>> projectGroups = groupRecordsByProject(records);
        List<ProjectCollaboration> collaborations = new ArrayList<>();

        for (Map.Entry<Integer, List<ProjectRecord>> entry : projectGroups.entrySet()) {
            int projectId = entry.getKey();
            List<ProjectRecord> projectRecords = entry.getValue();

            Optional<ProjectRecord> emp1Record = findEmployeeRecord(projectRecords, emp1Id);
            Optional<ProjectRecord> emp2Record = findEmployeeRecord(projectRecords, emp2Id);

            if (emp1Record.isPresent() && emp2Record.isPresent()) {
                Optional<ProjectCollaboration> collaboration =
                        calculateProjectCollaboration(projectId, emp1Record.get(), emp2Record.get());
                collaboration.ifPresent(collaborations::add);
            }
        }

        return collaborations;
    }

    private Map<String, Long> calculatePairCollaborationDays(List<ProjectRecord> records) {
        Map<String, Long> pairDays = new HashMap<>();
        Map<Integer, List<ProjectRecord>> projectGroups = groupRecordsByProject(records);

        for (List<ProjectRecord> projectRecords : projectGroups.values()) {
            for (int i = 0; i < projectRecords.size(); i++) {
                for (int j = i + 1; j < projectRecords.size(); j++) {
                    ProjectRecord record1 = projectRecords.get(i);
                    ProjectRecord record2 = projectRecords.get(j);

                    if (record1.getEmpId() != record2.getEmpId()) {
                        long overlapDays = calculateOverlapDays(record1, record2);

                        if (overlapDays > 0) {
                            String pairKey = createPairKey(record1.getEmpId(), record2.getEmpId());
                            pairDays.merge(pairKey, overlapDays, Long::sum);
                        }
                    }
                }
            }
        }

        return pairDays;
    }

    private Map<Integer, List<ProjectRecord>> groupRecordsByProject(List<ProjectRecord> records) {
        return records.stream()
                .collect(Collectors.groupingBy(ProjectRecord::getProjectId));
    }

    private Optional<ProjectRecord> findEmployeeRecord(List<ProjectRecord> records, int employeeId) {
        return records.stream()
                .filter(record -> record.getEmpId() == employeeId)
                .findFirst();
    }

    private Optional<ProjectCollaboration> calculateProjectCollaboration(int projectId,
                                                                         ProjectRecord emp1Record,
                                                                         ProjectRecord emp2Record) {
        long overlapDays = calculateOverlapDays(emp1Record, emp2Record);

        if (overlapDays > 0) {
            LocalDate overlapStart = emp1Record.getDateFrom().isAfter(emp2Record.getDateFrom())
                    ? emp1Record.getDateFrom() : emp2Record.getDateFrom();
            LocalDate overlapEnd = emp1Record.getDateTo().isBefore(emp2Record.getDateTo())
                    ? emp1Record.getDateTo() : emp2Record.getDateTo();

            return Optional.of(new ProjectCollaboration(projectId, overlapDays, overlapStart, overlapEnd));
        }

        return Optional.empty();
    }

    private long calculateOverlapDays(ProjectRecord record1, ProjectRecord record2) {
        LocalDate overlapStart = record1.getDateFrom().isAfter(record2.getDateFrom())
                ? record1.getDateFrom() : record2.getDateFrom();
        LocalDate overlapEnd = record1.getDateTo().isBefore(record2.getDateTo())
                ? record1.getDateTo() : record2.getDateTo();

        if (overlapStart.isAfter(overlapEnd)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(overlapStart, overlapEnd) + 1;
    }

    private String createPairKey(int emp1Id, int emp2Id) {
        int minId = Math.min(emp1Id, emp2Id);
        int maxId = Math.max(emp1Id, emp2Id);
        return minId + "-" + maxId;
    }
}
