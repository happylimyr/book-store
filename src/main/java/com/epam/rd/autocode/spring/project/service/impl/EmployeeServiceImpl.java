package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.EmployeeMapper;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;

    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<EmployeeDTO> employeeDTOS = employeeRepository.findAll().stream()
                .map(employeeMapper::toDto)
                .toList();
        return employeeDTOS;
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email: " + email + " not found"));
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employeeDTO) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("not found"));
        log.debug("Origin employee: {}", employee);

        log.debug("Origin encoded employee: {}", employee);


        employeeMapper.updateEmployee(employeeDTO, employee);

        if (employeeDTO.getPassword() != null && !employeeDTO.getPassword().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(employeeDTO.getPassword()));
        }

        Employee saved = employeeRepository.save(employee);

        log.debug("Updated employee: {}", saved);
        return employeeMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email) {
        employeeRepository.deleteByEmail(email);
    }

    @Override
    @Transactional
    public EmployeeDTO addEmployee(EmployeeDTO employeeDTO) {
        Employee employee = employeeMapper.toEntity(employeeDTO);

        employee.setPassword(passwordEncoder.encode(employee.getPassword()));

        if (employeeDTO.getRole() == null) {
            employee.setRole(Role.EMPLOYEE);
        } else {
            employee.setRole(employeeDTO.getRole());
        }

        employee.setAccountNonLocked(true);

        log.info("Creating new client: {}", employee.getEmail());
        try {
            Employee saved = employeeRepository.save(employee);
            log.info("Successfully created client: {}", saved.getEmail());

            return employeeMapper.toDto(saved);
        } catch (Exception e) {
            log.error("something went wrong");
            throw e;
        }
    }
}
