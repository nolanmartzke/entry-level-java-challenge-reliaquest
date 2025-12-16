package com.challenge.api.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.challenge.api.dto.CreateEmployeeRequest;
import com.challenge.api.model.DefaultEmployee;
import com.challenge.api.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllEmployees_returnsList() throws Exception {
        DefaultEmployee employee = new DefaultEmployee();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName("Nolan");
        employee.setLastName("Martzke");

        when(employeeService.getAllEmployees()).thenReturn(List.of(employee));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Nolan"))
                .andExpect(jsonPath("$[0].lastName").value("Martzke"));
    }

    @Test
    void getEmployeeByUuid_returnsEmployee() throws Exception {
        UUID uuid = UUID.randomUUID();

        DefaultEmployee employee = new DefaultEmployee();
        employee.setUuid(uuid);
        employee.setFirstName("Nolan");
        employee.setLastName("Martzke");

        when(employeeService.getEmployeeByUuid(uuid)).thenReturn(employee);

        mockMvc.perform(get("/api/v1/employee/{uuid}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.firstName").value("Nolan"));
    }

    @Test
    void createEmployee_returnsCreatedEmployee() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.firstName = "Nolan";
        request.lastName = "Martzke";
        request.email = "nolan@example.com";

        DefaultEmployee employee = new DefaultEmployee();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName("Nolan");
        employee.setLastName("Martzke");

        when(employeeService.createEmployee(org.mockito.ArgumentMatchers.any(CreateEmployeeRequest.class)))
                .thenReturn(employee);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Nolan"))
                .andExpect(jsonPath("$.lastName").value("Martzke"));
    }

    @Test
    void getEmployeeByUuid_notFound() throws Exception {
        UUID uuid = UUID.randomUUID();

        when(employeeService.getEmployeeByUuid(uuid))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/v1/employee/{uuid}", uuid)).andExpect(status().isNotFound());
    }
}
