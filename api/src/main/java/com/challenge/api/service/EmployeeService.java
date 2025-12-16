package com.challenge.api.service;

import com.challenge.api.dto.CreateEmployeeRequest;
import com.challenge.api.model.DefaultEmployee;
import com.challenge.api.model.Employee;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeService {
    private final Map<UUID, Employee> employees = new ConcurrentHashMap<>();

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    public Employee getEmployeeByUuid(UUID uuid) {
        Employee employee = employees.get(uuid);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return employee;
    }

    public Employee createEmployee(CreateEmployeeRequest requestBody) {
        if (requestBody == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing request body");
        }

        DefaultEmployee employee = new DefaultEmployee();
        employee.setUuid(UUID.randomUUID());

        if (requestBody.firstName == null || requestBody.lastName == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing name");
        }

        employee.setFirstName(requestBody.firstName);
        employee.setLastName(requestBody.lastName);
        employee.setEmail(requestBody.email);
        employee.setAge(requestBody.age);
        employee.setSalary(requestBody.salary);
        employee.setJobTitle(requestBody.jobTitle);

        employees.put(employee.getUuid(), employee);
        return employee;
    }
}
