package com.reliaquest.api.controller;

import com.reliaquest.api.model.EmployeeDao;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.api.util.EmployeeValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
public class EmployeeController implements IEmployeeController{

    @Autowired
    EmployeeService employeeService;

    @Override
    public ResponseEntity<List<EmployeeDao>> getAllEmployees() {
        log.info("Controller: GET request to retrieve all employees");
        List<EmployeeDao> employees = employeeService.getAllEmployees();
        log.info("Controller: Successfully retrieved {} employees", employees.size());
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<List<EmployeeDao>> getEmployeesByNameSearch(String searchString) {
        log.info("Controller: GET employees with name fragment '{}'", searchString);
        if (searchString == null || searchString.trim().isEmpty()) {
            throw new IllegalArgumentException("Search string cannot be empty.");
        }
        List<EmployeeDao> employees = employeeService.getEmployeesByNameSearch(searchString);
        log.info("Controller: Successfully retrieved {} employees", employees.size());
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<EmployeeDao> getEmployeeById(String id) {
        log.info("Controller: GET request to retrieve employee details");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Search id cannot be empty.");
        }
        EmployeeDao employee = employeeService.getEmployeeById(id);
        log.info("Controller: Successfully retrieved employee details");
        return ResponseEntity.ok(employee);
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Controller: GET request to retrieve the highest salary of employees.");
        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();
        log.info("Controller: Successfully retrieved the highest salary: {}", highestSalary);
        return ResponseEntity.ok(highestSalary);
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Controller: GET request to retrieve top 10 highest earning employee names.");
        List<String> topEarners = employeeService.getTopTenHighestEarningEmployeeNames();
        log.info("Controller: Successfully retrieved top {} earning employee names.", topEarners.size());
        return ResponseEntity.ok(topEarners);
    }

    @Override
    public ResponseEntity<EmployeeDao> createEmployee(CreateEmployeeInput createEmployeeInput) {
        log.info("Controller: POST request to create a new employee.");
        EmployeeValidator.validate(createEmployeeInput);
        EmployeeDao createdEmployee = employeeService.createEmployee(createEmployeeInput);
        log.info("Controller: Successfully created employee with ID: {}", createdEmployee.getId());
        return new ResponseEntity<>(createdEmployee, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.info("Controller: DELETE request to delete employee with ID: {}", id);
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty.");
        }
        String deletedEmployeeName = employeeService.deleteEmployeeById(id);
        log.info("Controller: Successfully deleted employee with ID: {}", deletedEmployeeName);
        return ResponseEntity.ok("Employee with name " + deletedEmployeeName + " has been deleted");
    }
}
