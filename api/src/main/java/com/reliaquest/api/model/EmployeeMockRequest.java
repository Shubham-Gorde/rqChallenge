package com.reliaquest.api.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeMockRequest {

    private String name;

    private Integer salary;

    private Integer age;

    private String title;

}
