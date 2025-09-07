package com.reliaquest.api.client;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.EmployeeDao;
import com.reliaquest.api.model.CreateEmployeeInput;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@FeignClient(value = "employeeClient", url = "http://localhost:8112/api/v1/employee")
public interface IEmployeeFeignClient {

    @RequestMapping(method = RequestMethod.GET)
    ApiResponse<List<EmployeeDao>> getAllEmployees();

    @RequestMapping(method = RequestMethod.GET, value = "/{id}")
    ApiResponse<EmployeeDao> getEmployeeById(@PathVariable("id") String id);

    @RequestMapping(method = RequestMethod.POST)
    ApiResponse<EmployeeDao> createEmployee(@RequestBody CreateEmployeeInput createEmployeeInput);

    @RequestMapping(method = RequestMethod.DELETE)
    ApiResponse<Boolean> deleteEmployee(@RequestBody DeleteEmployeeInput deleteEmployeeInput);
}
