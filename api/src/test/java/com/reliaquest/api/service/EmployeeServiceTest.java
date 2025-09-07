package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeFeignClientImpl;
import com.reliaquest.api.exception.EmployeeCreationException;
import com.reliaquest.api.exception.ResourceNotFoundException;
import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.EmployeeDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeFeignClientImpl employeeFeignClient;

    @InjectMocks
    private EmployeeService employeeService;

    private List<EmployeeDao> mockEmployees;
    private EmployeeDao mockEmployee1;
    private EmployeeDao mockEmployee2;
    private EmployeeDao mockEmployee3;

    @BeforeEach
    void setUp() {
        mockEmployee1 = new EmployeeDao();
        mockEmployee1.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"));
        mockEmployee1.setName("John Doe");
        mockEmployee1.setSalary(50000);

        mockEmployee2 = new EmployeeDao();
        mockEmployee2.setId(UUID.fromString("650e8400-e29b-41d4-a716-446655440001"));
        mockEmployee2.setName("Jane Smith");
        mockEmployee2.setSalary(75000);

        mockEmployee3 = new EmployeeDao();
        mockEmployee3.setId(UUID.fromString("750e8400-e29b-41d4-a716-446655440001"));
        mockEmployee3.setName("Bob Johnson");
        mockEmployee3.setSalary(60000);

        mockEmployees = Arrays.asList(mockEmployee1, mockEmployee2, mockEmployee3);
    }

    // Tests for getAllEmployees()
    @Test
    void getAllEmployees_ShouldReturnEmployeeList_WhenApiResponseIsValid() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getAllEmployees();

        // Then
        assertEquals(3, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        assertEquals("Bob Johnson", result.get(2).getName());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployees_ShouldReturnEmptyList_WhenApiResponseIsNull() {
        // Given
        when(employeeFeignClient.getAllEmployees()).thenReturn(null);

        // When
        List<EmployeeDao> result = employeeService.getAllEmployees();

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployees_ShouldReturnEmptyList_WhenApiResponseDataIsNull() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getAllEmployees();

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    // Tests for getEmployeesByNameSearch()
    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees_WhenSearchStringMatches() {
        // Given
        String searchString = "John";
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getEmployeesByNameSearch(searchString);

        // Then
        assertEquals(2, result.size()); // John Doe and Bob Johnson
        assertTrue(result.stream().anyMatch(emp -> emp.getName().equals("John Doe")));
        assertTrue(result.stream().anyMatch(emp -> emp.getName().equals("Bob Johnson")));
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees_CaseInsensitive() {
        // Given
        String searchString = "jane";
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getEmployeesByNameSearch(searchString);

        // Then
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnEmptyList_WhenNoMatches() {
        // Given
        String searchString = "xyz";
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getEmployeesByNameSearch(searchString);

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnEmptyList_WhenApiResponseIsNull() {
        // Given
        String searchString = "John";
        when(employeeFeignClient.getAllEmployees()).thenReturn(null);

        // When
        List<EmployeeDao> result = employeeService.getEmployeesByNameSearch(searchString);

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnEmptyList_WhenApiResponseDataIsNull() {
        // Given
        String searchString = "John";
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<EmployeeDao> result = employeeService.getEmployeesByNameSearch(searchString);

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    // Tests for getEmployeeById()
    @Test
    void getEmployeeById_ShouldReturnEmployee_WhenEmployeeExists() {
        // Given
        String employeeId = "550e8400-e29b-41d4-a716-446655440001";
        ApiResponse<EmployeeDao> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployee1);
        when(employeeFeignClient.getEmployeeById(employeeId)).thenReturn(apiResponse);

        // When
        EmployeeDao result = employeeService.getEmployeeById(employeeId);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"), result.getId());
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeById_ShouldReturnNull_WhenApiResponseIsNull() {
        // Given
        String employeeId = "1";
        when(employeeFeignClient.getEmployeeById(employeeId)).thenReturn(null);

        // When
        EmployeeDao result = employeeService.getEmployeeById(employeeId);

        // Then
        assertNull(result);
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeById_ShouldReturnNull_WhenApiResponseDataIsNull() {
        // Given
        String employeeId = "1";
        ApiResponse<EmployeeDao> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        when(employeeFeignClient.getEmployeeById(employeeId)).thenReturn(apiResponse);

        // When
        EmployeeDao result = employeeService.getEmployeeById(employeeId);

        // Then
        assertNull(result);
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId);
    }

    // Tests for getHighestSalaryOfEmployees()
    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary_WhenEmployeesExist() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertEquals(75000, result); // Jane Smith has the highest salary
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnZero_WhenApiResponseIsNull() {
        // Given
        when(employeeFeignClient.getAllEmployees()).thenReturn(null);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertEquals(0, result);
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnZero_WhenEmployeeListIsEmpty() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(Collections.emptyList());
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertEquals(0, result);
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnZero_WhenApiResponseDataIsNull() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Then
        assertEquals(0, result);
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    // Tests for getTopTenHighestEarningEmployeeNames()
    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnSortedNames_WhenEmployeesExist() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(mockEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertEquals(3, result.size());
        assertEquals("Jane Smith", result.get(0)); // Highest salary (75000)
        assertEquals("Bob Johnson", result.get(1)); // Second highest (60000)
        assertEquals("John Doe", result.get(2)); // Lowest (50000)
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnEmptyList_WhenApiResponseIsNull() {
        // Given
        when(employeeFeignClient.getAllEmployees()).thenReturn(null);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnEmptyList_WhenEmployeeListIsEmpty() {
        // Given
        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(Collections.emptyList());
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertTrue(result.isEmpty());
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldLimitToTen_WhenMoreThanTenEmployeesExist() {
        // Given
        List<EmployeeDao> fifteenEmployees = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            EmployeeDao emp = new EmployeeDao();
            emp.setId(UUID.randomUUID());
            emp.setName("Employee " + i);
            emp.setSalary(i * 10000); // Salaries from 10000 to 150000
            fifteenEmployees.add(emp);
        }

        ApiResponse<List<EmployeeDao>> apiResponse = new ApiResponse<>();
        apiResponse.setData(fifteenEmployees);
        when(employeeFeignClient.getAllEmployees()).thenReturn(apiResponse);

        // When
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Then
        assertEquals(10, result.size());
        assertEquals("Employee 15", result.get(0)); // Highest salary
        assertEquals("Employee 6", result.get(9)); // 10th highest salary
        verify(employeeFeignClient, times(1)).getAllEmployees();
    }

    // Tests for createEmployee()
    @Test
    void createEmployee_ShouldReturnCreatedEmployee_WhenCreationSuccessful() {
        // Given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        input.setSalary(55000);

        EmployeeDao createdEmployee = new EmployeeDao();
        createdEmployee.setId(UUID.fromString("850e8400-e29b-41d4-a716-446655440001"));
        createdEmployee.setName("New Employee");
        createdEmployee.setSalary(55000);

        ApiResponse<EmployeeDao> apiResponse = new ApiResponse<>();
        apiResponse.setData(createdEmployee);
        when(employeeFeignClient.createEmployee(input)).thenReturn(apiResponse);

        // When
        EmployeeDao result = employeeService.createEmployee(input);

        // Then
        assertNotNull(result);
        assertEquals(UUID.fromString("850e8400-e29b-41d4-a716-446655440001"), result.getId());
        assertEquals("New Employee", result.getName());
        assertEquals(55000, result.getSalary());
        verify(employeeFeignClient, times(1)).createEmployee(input);
    }

    @Test
    void createEmployee_ShouldThrowEmployeeCreationException_WhenApiResponseIsNull() {
        // Given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        when(employeeFeignClient.createEmployee(input)).thenReturn(null);

        // When & Then
        EmployeeCreationException exception = assertThrows(
                EmployeeCreationException.class,
                () -> employeeService.createEmployee(input)
        );
        assertEquals("Failed to create employee.", exception.getMessage());
        verify(employeeFeignClient, times(1)).createEmployee(input);
    }

    @Test
    void createEmployee_ShouldThrowEmployeeCreationException_WhenApiResponseDataIsNull() {
        // Given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");

        ApiResponse<EmployeeDao> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        when(employeeFeignClient.createEmployee(input)).thenReturn(apiResponse);

        // When & Then
        EmployeeCreationException exception = assertThrows(
                EmployeeCreationException.class,
                () -> employeeService.createEmployee(input)
        );
        assertEquals("Failed to create employee.", exception.getMessage());
        verify(employeeFeignClient, times(1)).createEmployee(input);
    }

    // Tests for deleteEmployeeById()
    @Test
    void deleteEmployeeById_ShouldReturnEmployeeName_WhenDeletionSuccessful() {
        // Given
        UUID employeeId = mockEmployee1.getId();

        // Mock getEmployeeById call
        ApiResponse<EmployeeDao> getResponse = new ApiResponse<>();
        getResponse.setData(mockEmployee1);
        when(employeeFeignClient.getEmployeeById(employeeId.toString())).thenReturn(getResponse);

        // Mock deleteEmployeeByName call
        ApiResponse<Boolean> deleteResponse = new ApiResponse<>();
        deleteResponse.setData(true);
        when(employeeFeignClient.deleteEmployeeByName(any(DeleteEmployeeInput.class))).thenReturn(deleteResponse);

        // When
        String result = employeeService.deleteEmployeeById(employeeId.toString());

        // Then
        assertEquals("John Doe", result);
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId.toString());
        verify(employeeFeignClient, times(1)).deleteEmployeeByName(any(DeleteEmployeeInput.class));
    }

    @Test
    void deleteEmployeeById_ShouldThrowResourceNotFoundException_WhenDeletionFails() {
        // Given
        UUID employeeId = mockEmployee1.getId();

        // Mock getEmployeeById call
        ApiResponse<EmployeeDao> getResponse = new ApiResponse<>();
        getResponse.setData(mockEmployee1);
        when(employeeFeignClient.getEmployeeById(employeeId.toString())).thenReturn(getResponse);

        // Mock deleteEmployeeByName call to return false
        ApiResponse<Boolean> deleteResponse = new ApiResponse<>();
        deleteResponse.setData(false);
        when(employeeFeignClient.deleteEmployeeByName(any(DeleteEmployeeInput.class))).thenReturn(deleteResponse);

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.deleteEmployeeById(employeeId.toString())
        );
        assertEquals("Resource not found for deletion", exception.getMessage());
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId.toString());
        verify(employeeFeignClient, times(1)).deleteEmployeeByName(any(DeleteEmployeeInput.class));
    }

    @Test
    void deleteEmployeeById_ShouldThrowException_WhenEmployeeNotFound() {
        // Given
        String employeeId = "550e8400-e29b-41d4-a716-446655440999";
        when(employeeFeignClient.getEmployeeById(employeeId)).thenReturn(null);

        // When & Then
        // This will cause a NullPointerException when trying to access employee.getName()
        assertThrows(NullPointerException.class, () -> employeeService.deleteEmployeeById(employeeId));
        verify(employeeFeignClient, times(1)).getEmployeeById(employeeId);
        verify(employeeFeignClient, never()).deleteEmployeeByName(any(DeleteEmployeeInput.class));
    }

    @Test
    void deleteEmployeeById_ShouldPassCorrectEmployeeName_ToDeletionCall() {
        // Given
        UUID employeeId = mockEmployee2.getId();

        // Mock getEmployeeById call
        ApiResponse<EmployeeDao> getResponse = new ApiResponse<>();
        getResponse.setData(mockEmployee2);
        when(employeeFeignClient.getEmployeeById(employeeId.toString())).thenReturn(getResponse);

        // Mock deleteEmployeeByName call
        ApiResponse<Boolean> deleteResponse = new ApiResponse<>();
        deleteResponse.setData(true);
        when(employeeFeignClient.deleteEmployeeByName(any(DeleteEmployeeInput.class))).thenReturn(deleteResponse);

        // When
        String result = employeeService.deleteEmployeeById(employeeId.toString());

        // Then
        assertEquals("Jane Smith", result);
        verify(employeeFeignClient).deleteEmployeeByName(argThat(input ->
                input.getName().equals("Jane Smith")
        ));
    }
}