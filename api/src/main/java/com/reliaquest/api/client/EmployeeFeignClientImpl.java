package com.reliaquest.api.client;

import com.reliaquest.api.exception.ApiClientException;
import com.reliaquest.api.exception.ResourceNotFoundException;
import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.EmployeeDao;
import com.reliaquest.api.model.CreateEmployeeInput;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeFeignClientImpl {

    private final IEmployeeFeignClient feignClient;

    public ApiResponse<List<EmployeeDao>> getAllEmployees() {
        log.info("Fetching all employees from Mock API using Feign");
        try {
            ApiResponse<List<EmployeeDao>> response = feignClient.getAllEmployees();
            log.info("Successfully retrieved {} employees", 
                    response.getData() != null ? response.getData().size() : 0);
            return response;
        } catch (Exception e) {
            log.error("Error fetching all employees: {}", e.getMessage());
            throw new ApiClientException("Failed to fetch employees", e);
        }
    }

    public ApiResponse<EmployeeDao> getEmployeeById(String id) {
        log.info("Fetching employee details with id: {} ", id);
        try {
            ApiResponse<EmployeeDao> response = feignClient.getEmployeeById(id);
            log.info("Successfully retrieved employee details");
            return response;
        }
        catch (FeignException.NotFound e) {
            log.info("The requested resource was not found.");
            throw new ResourceNotFoundException("The requested resource was not found.");
        }
        catch (Exception e) {
            log.error("Error fetching employee details: {}", e.getMessage());
            throw new ApiClientException("Failed to fetch employees", e);
        }
    }

    public ApiResponse<EmployeeDao> createEmployee(CreateEmployeeInput createEmployeeInput) {
        log.info("Creating employee details for: {} ", createEmployeeInput.getName());
        try {
            ApiResponse<EmployeeDao> response = feignClient.createEmployee(createEmployeeInput);
            log.info("Successfully created the employee");
            return response;
        }
        catch (Exception e) {
            log.error("Error while creating employee: {}", e.getMessage());
            throw new ApiClientException("Error while creating employee", e);
        }
    }

    public ApiResponse<Boolean> deleteEmployeeByName(DeleteEmployeeInput input) {
        log.info("Deleting employee details with name: {} ", input.getName());
        try {
            ApiResponse<Boolean> response = feignClient.deleteEmployee(input);
            if(response.getData()) {
                log.info("Successfully deleted employee details");
            }
            return response;
        }
        catch (FeignException.NotFound e) {
            log.info("The requested resource was not found.");
            throw new ResourceNotFoundException("The requested resource was not found.");
        }
        catch (Exception e) {
            log.error("Error deleting employee details: {}", e.getMessage());
            throw new ApiClientException("Failed to delete employees", e);
        }
    }
}