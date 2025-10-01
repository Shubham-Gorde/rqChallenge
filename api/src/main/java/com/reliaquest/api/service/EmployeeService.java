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
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class EmployeeService {

    private final MockEmployeeClient mockEmployeeClient;

    private final EmployeeMapper employeeMapper;

    public EmployeeService(MockEmployeeClient mockEmployeeClient, EmployeeMapper employeeMapper) {
        this.mockEmployeeClient = mockEmployeeClient;
        this.employeeMapper = employeeMapper;
    }

    @Retry(name = "employeeServiceRetry", fallbackMethod = "fallbackGetAllEmployees")
    @CircuitBreaker(name = "employeeServiceCircuitBreaker", fallbackMethod = "fallbackGetAllEmployees")
    public List<EmployeeResponse> getAllEmployees() {
        log.info("Fetching all employees from external client");

        var employees = mockEmployeeClient.getAllEmployees();
        if (employees == null || employees.getData() == null) {
            log.error("No employee data found in response from external client");
            throw new EmployeeNotFoundException("No employees found");
        }

        log.debug("Number of employee records fetched are : {} ", employees.getData().size());
        return employees
                .getData()
                .stream()
                .map(employeeMapper::mapEmployeeToEmployeeResponse)
                .toList();
    }

    public List<EmployeeResponse> fallbackGetAllEmployees(Throwable ex) {
        log.error("Fallback invoked for getAllEmployees due to: {}", ex.toString());
        return List.of();
    }

    public List<EmployeeResponse> getEmployeesByNameSearch(String name) {
        log.info("Searching employees with name containing: {}", name);

        return getAllEmployees()
                .stream()
                .filter(emp -> emp.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    @Retry(name = "employeeServiceRetry", fallbackMethod = "fallbackGetEmployeeById")
    @CircuitBreaker(name = "employeeServiceCircuitBreaker", fallbackMethod = "fallbackGetEmployeeById")
    public EmployeeResponse getEmployeeById(String id) {
        log.info("Fetching employee with id: {}", id);
        MockResponse<Employee> employee;

        try {
            employee = mockEmployeeClient.getEmployeeById(id);
        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                log.error("Employee with id {} not found", id);
                throw new EmployeeNotFoundException("Employee with id " + id + " not found");
            }
            throw ex;
        }

        return employeeMapper.mapEmployeeToEmployeeResponse(employee.getData());
    }

    public void fallbackGetEmployeeById(String id, Throwable ex) {
        log.error("Fallback invoked for getEmployeeById for id {} due to: {}", id, ex.toString());
        throw new EmployeeNotFoundException("Employee with id " + id + " not found");
    }

    public Integer getHighestSalaryOfEmployees() {
        log.info("Calculating highest salary among all employees");

        return getAllEmployees()
                .stream()
                .mapToInt(EmployeeResponse::getSalary)
                .max()
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employee names");

        return getAllEmployees()
                .stream()
                .sorted(Comparator.comparing(EmployeeResponse::getSalary).reversed())
                .limit(10)
                .map(EmployeeResponse::getName)
                .toList();
    }

    public EmployeeResponse createEmployee(EmployeeRequest employeeRequest) {
        log.info("Creating new employee: {}", employeeRequest.getName());

        EmployeeMockRequest employeeMockRequest = employeeMapper.mapEmployeeRequestToMockRequest(employeeRequest);
        var employee = mockEmployeeClient.createEmployee(employeeMockRequest);

        if (employee == null || employee.getData() == null) {
            log.error("Failed to create employee: {}", employeeRequest.getName());
            throw new EmployeeCreationException("Failed to create employee");
        }

        return employeeMapper.mapEmployeeToEmployeeResponse(employee.getData());
    }

    public void deleteEmployeeById(String id) {
        log.info("Deleting employee with id: {}", id);
        EmployeeResponse employee = getEmployeeById(id);

        EmployeeDeleteRequest employeeDeleteRequest = employeeMapper.mapEmployeeToEmployeeDeleteRequest(employee);
        mockEmployeeClient.deleteEmployeeByName(employeeDeleteRequest);

        log.info("Successfully deleted employee with id: {}", id);
    }
}
