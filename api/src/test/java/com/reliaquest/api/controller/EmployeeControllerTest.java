package com.reliaquest.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.dto.EmployeeRequest;
import com.reliaquest.api.dto.EmployeeResponse;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private final String BASE_URL = "/api/v1/employees";

    @Test
    @DisplayName("Should return all employees successfully")
    void testGetAllEmployees() throws Exception {
        List<EmployeeResponse> mockList = List.of(
                new EmployeeResponse("1", "John Doe", 10000, 28, "Developer", "john@gmail.com"),
                new EmployeeResponse("2", "Jane Smith", 50000, 48, "Manager", "jane@gmail.com")
        );

        Mockito.when(employeeService.getAllEmployees()).thenReturn(mockList);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(2)))
                .andExpect(jsonPath("$[0].name", is("John Doe")));
    }

    @Test
    @DisplayName("Should return specific employee by ID")
    void testGetEmployeeById() throws Exception {
        String id = UUID.randomUUID().toString();
        EmployeeResponse response = new EmployeeResponse(id, "John Doe", 10000, 28, "Developer", "john@gmail.com");

        Mockito.when(employeeService.getEmployeeById(id)).thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id)))
                .andExpect(jsonPath("$.name", is("John Doe")));
    }

    @Test
    @DisplayName("Should return 404 when employee not found by ID")
    void testGetEmployeeById_NotFound() throws Exception {
        String id = "not-found";

        Mockito.when(employeeService.getEmployeeById(id))
                .thenThrow(new EmployeeNotFoundException("Employee with id " + id + " not found"));

        mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Employee with id " + id + " not found")));
    }

    @Test
    @DisplayName("Should return employees filtered by name")
    void testGetEmployeesByNameSearch() throws Exception {
        List<EmployeeResponse> mockList = List.of(
                new EmployeeResponse("1", "Alice Johnson", 4000, 28, "Analyst", "alice@gmail.com")
        );

        Mockito.when(employeeService.getEmployeesByNameSearch("Alice")).thenReturn(mockList);

        mockMvc.perform(get(BASE_URL + "/search/Alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(1)))
                .andExpect(jsonPath("$[0].name", containsString("Alice")));
    }

    @Test
    @DisplayName("Should return highest salary among employees")
    void testGetHighestSalaryOfEmployees() throws Exception {
        Mockito.when(employeeService.getHighestSalaryOfEmployees()).thenReturn(9000);

        mockMvc.perform(get(BASE_URL + "/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("9000"));
    }

    @Test
    @DisplayName("Should return top 10 highest earning employee names")
    void testGetTopTenHighestEarningEmployeeNames() throws Exception {
        List<String> names = List.of("Alice", "Bob", "Charlie");

        Mockito.when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

        mockMvc.perform(get(BASE_URL + "/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(3)))
                .andExpect(jsonPath("$[0]", is("Alice")));
    }

    @Test
    @DisplayName("Should create a new employee successfully")
    void testCreateEmployee() throws Exception {
        EmployeeRequest request = new EmployeeRequest("Emily", 10000, 28, "Engineer");
        EmployeeResponse response = new EmployeeResponse("123", "Emily", 10000, 28, "Engineer", "emily@gmail.com");

        Mockito.when(employeeService.createEmployee(request)).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return 400 when creating employee with invalid input")
    void testCreateEmployee_InvalidRequest_ShouldReturnBadRequest() throws Exception {
        EmployeeRequest invalidRequest = new EmployeeRequest("", 10000, 28, "Engineer");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("must not be blank")));
    }

    @Test
    @DisplayName("Should delete an employee by ID successfully")
    void testDeleteEmployeeById() throws Exception {
        String id = "abc-123";

        Mockito.doNothing().when(employeeService).deleteEmployeeById(id);

        mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Employee with id " + id + " deleted successfully")));
    }
}
