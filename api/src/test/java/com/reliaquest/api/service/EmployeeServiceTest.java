package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.dto.EmployeeRequest;
import com.reliaquest.api.dto.EmployeeResponse;
import com.reliaquest.api.exception.EmployeeCreationException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.mapper.EmployeeMapper;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeDeleteRequest;
import com.reliaquest.api.model.EmployeeMockRequest;
import com.reliaquest.api.model.MockResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {

    @Mock
    private MockEmployeeClient mockEmployeeClient;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeService employeeService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Should return employee list from getAllEmployees")
    void testGetAllEmployees() {
        List<Employee> employeeList = List.of(new Employee("1", "John", 5000, 30, "Dev", "john@gmail.com"));
        MockResponse<List<Employee>> response = new MockResponse<>(employeeList, "success");

        when(mockEmployeeClient.getAllEmployees()).thenReturn(response);
        when(employeeMapper.mapEmployeeToEmployeeResponse(any())).thenReturn(
                new EmployeeResponse("1", "John", 5000, 30, "Dev", "john@gmail.com")
        );

        List<EmployeeResponse> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("John");
    }

    @Test
    @DisplayName("Should throw exception when getAllEmployees returns null")
    void testGetAllEmployees_NullData() {
        when(mockEmployeeClient.getAllEmployees()).thenReturn(new MockResponse<>(null, "error"));

        assertThatThrownBy(() -> employeeService.getAllEmployees())
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("No employees found");
    }

    @Test
    @DisplayName("Should use fallback and return empty list on failure")
    void testFallbackGetAllEmployees() {
        List<EmployeeResponse> fallbackList = employeeService.fallbackGetAllEmployees(new RuntimeException("fail"));
        assertThat(fallbackList).isEmpty();
    }

    @Test
    @DisplayName("Should filter employees by name")
    void testGetEmployeesByNameSearch() {
        EmployeeResponse emp1 = new EmployeeResponse("1", "Alice", 3000, 25, "Dev", "a@gmail.com");
        EmployeeResponse emp2 = new EmployeeResponse("2", "Bob", 4000, 28, "QA", "b@gmail.com");

        when(mockEmployeeClient.getAllEmployees()).thenReturn(new MockResponse<>(
                List.of(new Employee("1", "Alice", 3000, 25, "Dev", "alice@gmail.com"),
                        new Employee("2", "Bob", 4000, 28, "QA", "bob@gmail.com")), "success"));

        when(employeeMapper.mapEmployeeToEmployeeResponse(any(Employee.class)))
                .thenReturn(emp1, emp2);

        List<EmployeeResponse> filtered = employeeService.getEmployeesByNameSearch("ali");

        assertThat(filtered).hasSize(1);
        assertThat(filtered.get(0).getName()).containsIgnoringCase("ali");
    }

    @Test
    @DisplayName("Should return employee by ID")
    void testGetEmployeeById() {
        String id = "123";
        Employee emp = new Employee(id, "Jane", 6000, 35, "PM", "jane@gmail.com");

        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(new MockResponse<>(emp, "success"));
        when(employeeMapper.mapEmployeeToEmployeeResponse(emp)).thenReturn(
                new EmployeeResponse(id, "Jane", 6000, 35, "PM", "jane@gmail.com")
        );

        EmployeeResponse response = employeeService.getEmployeeById(id);

        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getName()).isEqualTo("Jane");
    }

    @Test
    @DisplayName("Should throw EmployeeNotFoundException for 404 in getEmployeeById")
    void testGetEmployeeById_404() {
        String id = "404";
        WebClientResponseException ex = WebClientResponseException.create(
                404, "Not Found", null, null, StandardCharsets.UTF_8);

        when(mockEmployeeClient.getEmployeeById(id)).thenThrow(ex);

        assertThatThrownBy(() -> employeeService.getEmployeeById(id))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("Employee with id " + id + " not found");
    }

    @Test
    @DisplayName("Should use fallback for getEmployeeById")
    void testFallbackGetEmployeeById() {
        assertThatThrownBy(() -> employeeService.fallbackGetEmployeeById("xyz", new RuntimeException("fail")))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("Employee with id xyz not found");
    }

    @Test
    @DisplayName("Should return highest salary")
    void testGetHighestSalaryOfEmployees() {
        when(mockEmployeeClient.getAllEmployees()).thenReturn(new MockResponse<>(
                List.of(
                        new Employee("1", "A", 2000, 30, "Dev", "a@gmail.com"),
                        new Employee("2", "B", 4000, 28, "QA", "b@gmail.com")
                ), "success"));

        when(employeeMapper.mapEmployeeToEmployeeResponse(any()))
                .thenReturn(
                        new EmployeeResponse("1", "A", 2000, 30, "Dev", "a@gmail.com"),
                        new EmployeeResponse("2", "B", 4000, 28, "QA", "b@gmail.com")
                );

        int salary = employeeService.getHighestSalaryOfEmployees();
        assertThat(salary).isEqualTo(4000);
    }

    @Test
    @DisplayName("Should return top ten highest earning employee names")
    void testGetTopTenHighestEarningEmployeeNames() {
        when(mockEmployeeClient.getAllEmployees()).thenReturn(new MockResponse<>(
                List.of(
                        new Employee("1", "C", 3000, 30, "Dev", "c@gmail.com"),
                        new Employee("2", "A", 9000, 28, "QA", "a@gmail.com"),
                        new Employee("3", "B", 5000, 32, "Mgr", "b@gmail.com")
                ), "success"));

        when(employeeMapper.mapEmployeeToEmployeeResponse(any()))
                .thenReturn(
                        new EmployeeResponse("1", "C", 3000, 30, "Dev", "c@gmail.com"),
                        new EmployeeResponse("2", "A", 9000, 28, "QA", "a@gmail.com"),
                        new EmployeeResponse("3", "B", 5000, 32, "Mgr", "b@gmail.com")
                );

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertThat(result).containsExactly("A", "B", "C");
    }

    @Test
    @DisplayName("Should create employee successfully")
    void testCreateEmployee() {
        EmployeeRequest request = new EmployeeRequest("Eve", 7000, 26, "Eng");
        EmployeeMockRequest mockRequest = new EmployeeMockRequest("Eve", 7000, 26, "Eng");
        Employee emp = new Employee("123", "Eve", 7000, 26, "Eng", "eve@gmail.com");

        when(employeeMapper.mapEmployeeRequestToMockRequest(request)).thenReturn(mockRequest);
        when(mockEmployeeClient.createEmployee(mockRequest)).thenReturn(new MockResponse<>(emp, "success"));
        when(employeeMapper.mapEmployeeToEmployeeResponse(emp))
                .thenReturn(new EmployeeResponse("123", "Eve", 7000, 26, "Eng", "eve@gmail.com"));

        EmployeeResponse response = employeeService.createEmployee(request);

        assertThat(response.getName()).isEqualTo("Eve");
    }

    @Test
    @DisplayName("Should throw EmployeeCreationException when create fails")
    void testCreateEmployee_NullResponse() {
        EmployeeRequest request = new EmployeeRequest("Test", 1000, 24, "Dev");
        EmployeeMockRequest mockRequest = new EmployeeMockRequest("Test", 1000, 24, "Dev");

        when(employeeMapper.mapEmployeeRequestToMockRequest(request)).thenReturn(mockRequest);
        when(mockEmployeeClient.createEmployee(mockRequest)).thenReturn(null);

        assertThatThrownBy(() -> employeeService.createEmployee(request))
                .isInstanceOf(EmployeeCreationException.class)
                .hasMessageContaining("Failed to create employee");
    }

    @Test
    @DisplayName("Should delete employee by id successfully")
    void testDeleteEmployeeById() {
        String id = "1";
        Employee employee = new Employee(id, "John", 5000, 30, "Dev", "john@mail.com");
        EmployeeDeleteRequest deleteRequest = new EmployeeDeleteRequest("John");

        when(mockEmployeeClient.getEmployeeById(id)).thenReturn(new MockResponse<>(employee, "success"));
        when(employeeMapper.mapEmployeeToEmployeeDeleteRequest(any())).thenReturn(deleteRequest);

        employeeService.deleteEmployeeById(id);

        verify(mockEmployeeClient).deleteEmployeeByName(deleteRequest);
    }
}
