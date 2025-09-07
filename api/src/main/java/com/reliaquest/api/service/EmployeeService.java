package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeFeignClientImpl;
import com.reliaquest.api.exception.EmployeeCreationException;
import com.reliaquest.api.exception.ResourceNotFoundException;
import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.EmployeeDao;
import com.reliaquest.api.model.CreateEmployeeInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EmployeeService implements IEmployeeService {

    @Autowired
    EmployeeFeignClientImpl employeeFeignClient;

    @Override
    public List<EmployeeDao> getAllEmployees() {

        log.info("Service: Getting all employees");

        ApiResponse<List<EmployeeDao>> response = employeeFeignClient.getAllEmployees();

        if (response != null && response.getData() != null) {
            List<EmployeeDao> employees = response.getData();
            log.info("Service: Successfully retrieved {} employees", employees.size());
            return employees;
        } else {
            log.warn("Service: Received null or empty response from API");
            return Collections.emptyList();
        }

    }

    @Override
    public List<EmployeeDao> getEmployeesByNameSearch(String searchString) {
        log.info("Service: Getting employees with name fragment '{}'", searchString);

        ApiResponse<List<EmployeeDao>> apiResponse = employeeFeignClient.getAllEmployees();

        if (apiResponse == null || apiResponse.getData() == null) {
            log.warn("Service: Failed to retrieve employee data from the API. Returning an empty list.");
            return Collections.emptyList();
        }

        String lowerCaseSearch = searchString.toLowerCase();
        List<EmployeeDao> matchingEmployees = apiResponse.getData().stream()
                .filter(employee -> employee.getName().toLowerCase().contains(lowerCaseSearch))
                .collect(Collectors.toList());

        log.info("Service: Found {} employees matching the name search.", matchingEmployees.size());
        return matchingEmployees;
    }

    @Override
    public EmployeeDao getEmployeeById(String id) {
        log.info("Service: Getting employee details");

        ApiResponse<EmployeeDao> response = employeeFeignClient.getEmployeeById(id);

        if (response != null && response.getData() != null) {
            EmployeeDao employee = response.getData();
            log.info("Service: Successfully retrieved employee details");
            return employee;
        } else {
            log.warn("Service: Received null or empty response from API");
            return null;
        }
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        log.info("Service: Calculating the highest salary among all employees.");

        ApiResponse<List<EmployeeDao>> apiResponse = employeeFeignClient.getAllEmployees();

        if (apiResponse == null || apiResponse.getData() == null || apiResponse.getData().isEmpty()) {
            log.warn("API response is empty or null. Returning 0 as the highest salary.");
            return 0;
        }

        Integer highestSalary = apiResponse.getData().stream()
                .map(EmployeeDao::getSalary)
                .max(Integer::compareTo)
                .orElse(0); // Return 0 if the list is empty

        log.info("Service: The highest salary found is {}", highestSalary);
        return highestSalary;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Service: Retrieving and sorting employees to find the top 10 highest earners.");

        ApiResponse<List<EmployeeDao>> apiResponse = employeeFeignClient.getAllEmployees();

        if (apiResponse == null || apiResponse.getData() == null || apiResponse.getData().isEmpty()) {
            log.warn("API response is empty or null. Returning an empty list.");
            return Collections.emptyList();
        }

        List<String> topEarners = apiResponse.getData().stream()
                .sorted(Comparator.comparing(EmployeeDao::getSalary).reversed())
                .limit(10)
                .map(EmployeeDao::getName)
                .collect(Collectors.toList());

        log.info("Service: Found {} top earning employees.", topEarners.size());
        return topEarners;
    }

    @Override
    public EmployeeDao createEmployee(CreateEmployeeInput createEmployeeInput) {
        log.info("Service: Creating employee with name: {}", createEmployeeInput.getName());

        ApiResponse<EmployeeDao> apiResponse = employeeFeignClient.createEmployee(createEmployeeInput);

        if (apiResponse == null || apiResponse.getData() == null) {
            log.error("API response for employee creation was null or empty.");
            throw new EmployeeCreationException("Failed to create employee.");
        }

        log.info("Service: Employee created successfully with ID: {}", apiResponse.getData().getId());
        return apiResponse.getData();

    }

    @Override
    public String deleteEmployeeById(String id) {
        log.info("Service: Deleting employee with ID: {}", id);
        EmployeeDao employee = getEmployeeById(id);
        ApiResponse<Boolean> response = employeeFeignClient.deleteEmployeeByName(new DeleteEmployeeInput(employee.getName()));
        if(response.getData()) {
            log.info("Service: Successfully deleted employee with ID: {}", id);
            return employee.getName();
        }
        else {
            throw new ResourceNotFoundException("Resource not found for deletion");
        }
    }
}
