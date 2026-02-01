package com.reliaquest.api.service;

import com.reliaquest.api.client.MockServerClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Service layer for employee business logic. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final MockServerClient mockServerClient;

    /**
     * Retrieves all employees from the mock server.
     *
     * @return list of all employees
     */
    public List<Employee> getAllEmployees() {
        return mockServerClient.getAllEmployees();
    }

    /**
     * Searches employees by name using case-insensitive substring matching.
     *
     * @param searchString the search term
     * @return list of employees whose names contain the search string
     */
    public List<Employee> getEmployeesByNameSearch(String searchString) {
        if (searchString == null || searchString.isBlank()) {
            return List.of();
        }

        String lowerSearch = searchString.toLowerCase();
        return getAllEmployees().stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(lowerSearch))
                .toList();
    }

    /**
     * Retrieves a single employee by ID.
     *
     * @param id the employee UUID string
     * @return the employee
     * @throws EmployeeNotFoundException if no employee exists with the given ID
     */
    public Employee getEmployeeById(String id) {
        return mockServerClient.getEmployeeById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    /**
     * Finds the highest salary among all employees.
     *
     * @return the highest salary, or 0 if no employees exist
     */
    public Integer getHighestSalary() {
        return getAllEmployees().stream()
                .map(Employee::getSalary)
                .filter(s -> s != null)
                .max(Integer::compareTo)
                .orElse(0);
    }

    /**
     * Gets names of the top 10 highest-earning employees.
     *
     * @return list of up to 10 names, sorted by salary descending
     */
    public List<String> getTopTenHighestEarningEmployeeNames() {
        return getAllEmployees().stream()
                .filter(e -> e.getSalary() != null && e.getName() != null)
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .toList();
    }

    /**
     * Creates a new employee.
     *
     * @param input the employee creation data
     * @return the created employee with generated ID
     */
    public Employee createEmployee(CreateEmployeeInput input) {
        return mockServerClient.createEmployee(input);
    }

    /**
     * Deletes an employee by ID.
     *
     * @param id the employee UUID string
     * @return the name of the deleted employee
     * @throws EmployeeNotFoundException if no employee exists with the given ID
     */
    public String deleteEmployeeById(String id) {
        // Server requires name for deletion, so fetch employee first
        Employee employee = getEmployeeById(id);
        mockServerClient.deleteEmployeeByName(employee.getName());
        return employee.getName();
    }
}
