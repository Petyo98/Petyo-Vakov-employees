package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProjectCollaboration {
    private final int projectId;
    private final long daysWorked;
    private final LocalDate overlapStart;
    private final LocalDate overlapEnd;


    @Override
    public String toString() {
        return String.format("Project %d: %d days (%s to %s)",
                projectId, daysWorked, overlapStart, overlapEnd);
    }
}
