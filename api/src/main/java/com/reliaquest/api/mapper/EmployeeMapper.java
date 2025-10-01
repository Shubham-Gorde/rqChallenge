package com.reliaquest.api.mapper;

import com.reliaquest.api.dto.EmployeeRequest;
import com.reliaquest.api.dto.EmployeeResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeDeleteRequest;
import com.reliaquest.api.model.EmployeeMockRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    EmployeeMockRequest mapEmployeeRequestToMockRequest(EmployeeRequest employeeRequest);

    EmployeeResponse mapEmployeeToEmployeeResponse(Employee employee);

    EmployeeDeleteRequest mapEmployeeToEmployeeDeleteRequest(EmployeeResponse employee);
}
