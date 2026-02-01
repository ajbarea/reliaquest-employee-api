package com.reliaquest.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.MockServerClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private MockServerClient mockServerClient;

    @InjectMocks
    private EmployeeService service;

    @Nested
    @DisplayName("getAllEmployees")
    class GetAllEmployeesTests {

        @Test
        @DisplayName("should return all employees from client")
        void shouldReturnAllEmployees() {
            List<Employee> employees = List.of(
                    Employee.builder().name("John").build(),
                    Employee.builder().name("Jane").build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<Employee> result = service.getAllEmployees();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(Employee::getName).containsExactly("John", "Jane");
        }
    }

    @Nested
    @DisplayName("getEmployeesByNameSearch")
    class NameSearchTests {

        @Test
        @DisplayName("should filter employees by name case-insensitively")
        void shouldSearchByNameCaseInsensitive() {
            List<Employee> employees = List.of(
                    Employee.builder().name("John Smith").build(),
                    Employee.builder().name("Jane Doe").build(),
                    Employee.builder().name("JOHNNY Appleseed").build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<Employee> result = service.getEmployeesByNameSearch("john");

            assertThat(result).hasSize(2);
            assertThat(result)
                    .extracting(Employee::getName)
                    .containsExactlyInAnyOrder("John Smith", "JOHNNY Appleseed");
        }

        @Test
        @DisplayName("should return empty list for blank search")
        void shouldReturnEmptyForBlankSearch() {
            assertThat(service.getEmployeesByNameSearch("")).isEmpty();
            assertThat(service.getEmployeesByNameSearch("   ")).isEmpty();
            assertThat(service.getEmployeesByNameSearch(null)).isEmpty();
        }

        @Test
        @DisplayName("should handle null names in employee list")
        void shouldHandleNullNames() {
            List<Employee> employees = List.of(
                    Employee.builder().name(null).build(),
                    Employee.builder().name("John").build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<Employee> result = service.getEmployeesByNameSearch("john");

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getEmployeeById")
    class GetByIdTests {

        @Test
        @DisplayName("should return employee when found")
        void shouldReturnEmployeeWhenFound() {
            Employee employee =
                    Employee.builder().id(UUID.randomUUID()).name("John").build();
            when(mockServerClient.getEmployeeById("abc-123")).thenReturn(Optional.of(employee));

            Employee result = service.getEmployeeById("abc-123");

            assertThat(result.getName()).isEqualTo("John");
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(mockServerClient.getEmployeeById("invalid-id")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getEmployeeById("invalid-id"))
                    .isInstanceOf(EmployeeNotFoundException.class)
                    .hasMessageContaining("invalid-id");
        }
    }

    @Nested
    @DisplayName("getHighestSalary")
    class HighestSalaryTests {

        @Test
        @DisplayName("should return highest salary")
        void shouldReturnHighestSalary() {
            List<Employee> employees = List.of(
                    Employee.builder().salary(50000).build(),
                    Employee.builder().salary(150000).build(),
                    Employee.builder().salary(75000).build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            Integer result = service.getHighestSalary();

            assertThat(result).isEqualTo(150000);
        }

        @Test
        @DisplayName("should return 0 when no employees")
        void shouldReturnZeroWhenEmpty() {
            when(mockServerClient.getAllEmployees()).thenReturn(List.of());

            Integer result = service.getHighestSalary();

            assertThat(result).isEqualTo(0);
        }

        @Test
        @DisplayName("should handle null salaries")
        void shouldHandleNullSalaries() {
            List<Employee> employees = List.of(
                    Employee.builder().salary(null).build(),
                    Employee.builder().salary(50000).build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            Integer result = service.getHighestSalary();

            assertThat(result).isEqualTo(50000);
        }
    }

    @Nested
    @DisplayName("getTopTenHighestEarningEmployeeNames")
    class TopTenTests {

        @Test
        @DisplayName("should return top 10 highest earning names sorted by salary")
        void shouldReturnTop10HighestEarners() {
            List<Employee> employees = IntStream.range(1, 16)
                    .mapToObj(i -> Employee.builder()
                            .name("Employee" + i)
                            .salary(i * 10000)
                            .build())
                    .toList();
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<String> result = service.getTopTenHighestEarningEmployeeNames();

            assertThat(result).hasSize(10);
            assertThat(result.get(0)).isEqualTo("Employee15");
            assertThat(result.get(9)).isEqualTo("Employee6");
        }

        @Test
        @DisplayName("should return fewer than 10 if not enough employees")
        void shouldReturnFewerThan10() {
            List<Employee> employees = List.of(
                    Employee.builder().name("John").salary(50000).build(),
                    Employee.builder().name("Jane").salary(60000).build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<String> result = service.getTopTenHighestEarningEmployeeNames();

            assertThat(result).hasSize(2);
            assertThat(result).containsExactly("Jane", "John");
        }

        @Test
        @DisplayName("should filter out null salaries and names")
        void shouldFilterNulls() {
            List<Employee> employees = List.of(
                    Employee.builder().name(null).salary(100000).build(),
                    Employee.builder().name("John").salary(null).build(),
                    Employee.builder().name("Jane").salary(50000).build());
            when(mockServerClient.getAllEmployees()).thenReturn(employees);

            List<String> result = service.getTopTenHighestEarningEmployeeNames();

            assertThat(result).hasSize(1);
            assertThat(result).containsExactly("Jane");
        }
    }

    @Nested
    @DisplayName("createEmployee")
    class CreateTests {

        @Test
        @DisplayName("should delegate creation to client")
        void shouldDelegateToClient() {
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
            when(mockServerClient.createEmployee(input)).thenReturn(created);

            Employee result = service.createEmployee(input);

            assertThat(result.getName()).isEqualTo("John");
            assertThat(result.getId()).isNotNull();
        }
    }

    @Nested
    @DisplayName("deleteEmployeeById")
    class DeleteTests {

        @Test
        @DisplayName("should fetch employee by ID then delete by name")
        void shouldDeleteByFetchingNameFirst() {
            Employee employee =
                    Employee.builder().id(UUID.randomUUID()).name("John Smith").build();
            when(mockServerClient.getEmployeeById("abc-123")).thenReturn(Optional.of(employee));

            String result = service.deleteEmployeeById("abc-123");

            assertThat(result).isEqualTo("John Smith");
            verify(mockServerClient).deleteEmployeeByName("John Smith");
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException if ID not found")
        void shouldThrowWhenIdNotFound() {
            when(mockServerClient.getEmployeeById("invalid-id")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.deleteEmployeeById("invalid-id"))
                    .isInstanceOf(EmployeeNotFoundException.class)
                    .hasMessageContaining("invalid-id");
        }
    }
}
