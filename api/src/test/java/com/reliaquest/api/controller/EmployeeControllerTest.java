package com.reliaquest.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.RateLimitExceededException;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Nested
    @DisplayName("GET /api/v1/employee")
    class GetAllEmployeesTests {

        @Test
        @DisplayName("should return all employees")
        void shouldReturnAllEmployees() throws Exception {
            List<Employee> employees = List.of(
                    Employee.builder().name("John").salary(50000).build(),
                    Employee.builder().name("Jane").salary(60000).build());
            when(employeeService.getAllEmployees()).thenReturn(employees);

            mockMvc.perform(get("/api/v1/employee"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].name").value("John"));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/employee/search/{searchString}")
    class SearchTests {

        @Test
        @DisplayName("should return employees matching search")
        void shouldReturnMatchingEmployees() throws Exception {
            List<Employee> employees =
                    List.of(Employee.builder().name("John Smith").build());
            when(employeeService.getEmployeesByNameSearch("john")).thenReturn(employees);

            mockMvc.perform(get("/api/v1/employee/search/john"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].name").value("John Smith"));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/employee/{id}")
    class GetByIdTests {

        @Test
        @DisplayName("should return employee when found")
        void shouldReturnEmployeeWhenFound() throws Exception {
            UUID id = UUID.randomUUID();
            Employee employee =
                    Employee.builder().id(id).name("John").salary(50000).build();
            when(employeeService.getEmployeeById(id.toString())).thenReturn(employee);

            mockMvc.perform(get("/api/v1/employee/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("John"))
                    .andExpect(jsonPath("$.salary").value(50000));
        }

        @Test
        @DisplayName("should return 404 when not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(employeeService.getEmployeeById("invalid-id")).thenThrow(new EmployeeNotFoundException("invalid-id"));

            mockMvc.perform(get("/api/v1/employee/invalid-id")).andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/employee/highestSalary")
    class HighestSalaryTests {

        @Test
        @DisplayName("should return highest salary")
        void shouldReturnHighestSalary() throws Exception {
            when(employeeService.getHighestSalary()).thenReturn(150000);

            mockMvc.perform(get("/api/v1/employee/highestSalary"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").value(150000));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/employee/topTenHighestEarningEmployeeNames")
    class TopTenTests {

        @Test
        @DisplayName("should return top 10 names")
        void shouldReturnTop10Names() throws Exception {
            List<String> names = List.of("Alice", "Bob", "Charlie");
            when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

            mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0]").value("Alice"));
        }
    }

    @Nested
    @DisplayName("POST /api/v1/employee")
    class CreateTests {

        @Test
        @DisplayName("should create employee with valid input")
        void shouldCreateEmployee() throws Exception {
            CreateEmployeeInput input = CreateEmployeeInput.builder()
                    .name("John")
                    .salary(50000)
                    .age(30)
                    .title("Engineer")
                    .build();
            Employee created = Employee.builder()
                    .id(UUID.randomUUID())
                    .name("John")
                    .salary(50000)
                    .age(30)
                    .title("Engineer")
                    .build();
            when(employeeService.createEmployee(any(CreateEmployeeInput.class))).thenReturn(created);

            mockMvc.perform(post("/api/v1/employee")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(input)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("John"))
                    .andExpect(jsonPath("$.id").exists());
        }

        @Test
        @DisplayName("should return 400 for invalid input - missing name")
        void shouldReturn400ForMissingName() throws Exception {
            String invalidJson =
                    """
                    {"salary": 50000, "age": 30, "title": "Engineer"}
                    """;

            mockMvc.perform(post("/api/v1/employee")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 for invalid age")
        void shouldReturn400ForInvalidAge() throws Exception {
            String invalidJson =
                    """
                    {"name": "John", "salary": 50000, "age": 10, "title": "Engineer"}
                    """;

            mockMvc.perform(post("/api/v1/employee")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 for negative salary")
        void shouldReturn400ForNegativeSalary() throws Exception {
            String invalidJson =
                    """
                    {"name": "John", "salary": -100, "age": 30, "title": "Engineer"}
                    """;

            mockMvc.perform(post("/api/v1/employee")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/employee/{id}")
    class DeleteTests {

        @Test
        @DisplayName("should delete employee and return name")
        void shouldDeleteEmployee() throws Exception {
            when(employeeService.deleteEmployeeById("abc-123")).thenReturn("John Smith");

            mockMvc.perform(delete("/api/v1/employee/abc-123"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").value("John Smith"));
        }

        @Test
        @DisplayName("should return 404 when employee not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(employeeService.deleteEmployeeById("invalid-id"))
                    .thenThrow(new EmployeeNotFoundException("invalid-id"));

            mockMvc.perform(delete("/api/v1/employee/invalid-id")).andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Rate limiting")
    class RateLimitTests {

        @Test
        @DisplayName("should return 429 when rate limited")
        void shouldReturn429WhenRateLimited() throws Exception {
            when(employeeService.getAllEmployees())
                    .thenThrow(new RateLimitExceededException("Rate limit exceeded after 3 retries"));

            mockMvc.perform(get("/api/v1/employee")).andExpect(status().isTooManyRequests());
        }
    }
}
