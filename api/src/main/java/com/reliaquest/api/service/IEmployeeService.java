package com.reliaquest.api.service;

import com.reliaquest.api.model.EmployeeDao;
import com.reliaquest.api.model.CreateEmployeeInput;

import java.util.List;

public interface IEmployeeService {

    List<EmployeeDao> getAllEmployees();
    List<EmployeeDao> getEmployeesByNameSearch(String searchString);
    EmployeeDao getEmployeeById(String id);
    Integer getHighestSalaryOfEmployees();
    List<String> getTopTenHighestEarningEmployeeNames();
    EmployeeDao createEmployee(CreateEmployeeInput createEmployeeInput);
    String deleteEmployeeById(String id);
}
