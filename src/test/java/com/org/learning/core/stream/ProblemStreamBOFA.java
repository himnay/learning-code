package com.org.learning.core.stream;

import com.org.learning.dto.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.*;
import static org.assertj.core.api.Assertions.assertThat;

//Initialize a List with employee set and using Java streams perform the following:
//1. Get Minimum & Maximum Salary Employee details across all departments
//2. Get Minimum & Maximum Salary Employee details in each department
//3. Get total salary by department
//4. Get Average salary by department
//5. Process dataset in parallel
//6. Create 2 groups i.e. GROUP 1 has employees who has salary < = 3000 and GROUP 2 has employees > 3000
public class ProblemStreamBOFA {

    private static final Comparator<Employee> BY_SALARY = Comparator.comparing(Employee::salary);

    private final Employee frank = new Employee("frank", "IT", 25, 3000.0, 9922001);
    private final Employee ace = new Employee("Ace", "IT", 24, 4000.0, 9922002);
    private final Employee keith = new Employee("Keith", "HR", 33, 2000.0, 9922323);
    private final Employee declan = new Employee("Declan", "Finance", 35, 5000.0, 9927652);
    private final Employee barry = new Employee("Barry", "Finance", 45, 8000.0, 9922876);

    private final List<Employee> employees = List.of(frank, ace, keith, declan, barry);

    @Test
    @DisplayName("1. lowest and highest paid employee across all departments")
    void minMaxSalary() {
        assertThat(employees.stream().min(BY_SALARY)).contains(keith);
        assertThat(employees.stream().max(BY_SALARY)).contains(barry);
    }

    @Test
    @DisplayName("2. lowest and highest paid employee in each department")
    void minMaxSalaryByDepartment() {
        Map<String, Optional<Employee>> lowest = employees.stream()
                .collect(groupingBy(Employee::department, minBy(BY_SALARY)));
        Map<String, Optional<Employee>> highest = employees.stream()
                .collect(groupingBy(Employee::department, maxBy(BY_SALARY)));

        assertThat(lowest).isEqualTo(
                Map.of("IT", Optional.of(frank), "HR", Optional.of(keith), "Finance", Optional.of(declan)));
        assertThat(highest).isEqualTo(
                Map.of("IT", Optional.of(ace), "HR", Optional.of(keith), "Finance", Optional.of(barry)));
    }

    @Test
    @DisplayName("3. and 4. total and average salary by department, 5. in parallel")
    void totalAndAverageSalaryByDepartment() {
        // groupingByConcurrent: all threads fill one shared map, instead of one map each that must be merged.
        // Five employees are far too few to gain anything from it.
        Map<String, Double> total = employees.parallelStream()
                .collect(groupingByConcurrent(Employee::department, summingDouble(Employee::salary)));
        Map<String, Double> average = employees.parallelStream()
                .collect(groupingByConcurrent(Employee::department, averagingDouble(Employee::salary)));

        assertThat(total).isEqualTo(Map.of("IT", 7000.0, "HR", 2000.0, "Finance", 13000.0));
        assertThat(average).isEqualTo(Map.of("IT", 3500.0, "HR", 2000.0, "Finance", 6500.0));
    }

    @Test
    @DisplayName("6. two groups: salary up to 3000, and above")
    void groupBySalaryLimit() {
        // option 1: any number of groups, with names
        Map<String, List<Employee>> named = employees.stream()
                .collect(groupingBy(e -> e.salary() <= 3000 ? "Low Salary" : "High Salary"));
        // option 2: exactly two groups, true and false, both always present
        Map<Boolean, List<Employee>> partitioned = employees.stream()
                .collect(partitioningBy(e -> e.salary() <= 3000));

        assertThat(named.get("Low Salary")).containsExactly(frank, keith);
        assertThat(named.get("High Salary")).containsExactly(ace, declan, barry);
        assertThat(partitioned.get(true)).containsExactly(frank, keith);
        assertThat(partitioned.get(false)).containsExactly(ace, declan, barry);
    }
}
