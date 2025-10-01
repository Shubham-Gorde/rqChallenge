package com.reliaquest.api.client;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeDeleteRequest;
import com.reliaquest.api.model.EmployeeMockRequest;
import com.reliaquest.api.model.MockResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MockEmployeeClient {

    private final HttpClient httpClient;
    private final String baseUrl;

    public MockEmployeeClient(HttpClient httpClient, @Value("${app.employee.baseUrl}") String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    public MockResponse<List<Employee>> getAllEmployees() {
        return this.httpClient.get(baseUrl, new ParameterizedTypeReference<MockResponse<List<Employee>>>() {
        });
    }

    public MockResponse<Employee> getEmployeeById(String id) {
        String url = baseUrl + "/" + id;
        return this.httpClient.get(url, new ParameterizedTypeReference<MockResponse<Employee>>() {
        });
    }

    public MockResponse<Employee> createEmployee(EmployeeMockRequest employeeRequest) {
        return this.httpClient.post(baseUrl, new ParameterizedTypeReference<EmployeeMockRequest>() {
        }, employeeRequest, new ParameterizedTypeReference<MockResponse<Employee>>() {
        });
    }

    public void deleteEmployeeByName(EmployeeDeleteRequest employeeDeleteRequest) {
        this.httpClient.delete(
                baseUrl,
                employeeDeleteRequest,
                new ParameterizedTypeReference<EmployeeDeleteRequest>() {
                },
                new ParameterizedTypeReference<Void>() {
                }
        );
    }
}
