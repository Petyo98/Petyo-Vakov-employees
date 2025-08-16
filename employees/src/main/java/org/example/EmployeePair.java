package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeePair {
    private int emp1;
    private int emp2;
    private long daysWorked;
}
