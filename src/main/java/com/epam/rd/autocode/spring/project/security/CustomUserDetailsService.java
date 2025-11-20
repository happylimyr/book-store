package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public CustomUserDetailsService(ClientRepository clientRepository, EmployeeRepository employeeRepository) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var clientOpt = clientRepository.findByEmail(email);
        if (clientOpt.isPresent()) {
            var client = clientOpt.get();

            if (!client.getAccountNonLocked()) {
                log.warn("Account disabled: {}", email);
                throw new UsernameNotFoundException("Account disabled");
            }

            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + client.getRole().name()));
            log.debug("Assigned {} to: {}", client.getRole(), email);

            return new User(
                    client.getEmail(),
                    client.getPassword(),
                    true,
                    true,
                    true,
                    client.getAccountNonLocked(),
                    authorities
            );
        }

        var employeeOpt = employeeRepository.findByEmail(email);
        if (employeeOpt.isPresent()) {
            var employee = employeeOpt.get();

            if (!employee.getAccountNonLocked()) {
                log.warn("Account disabled: {}", email);
                throw new UsernameNotFoundException("Account disabled");
            }

            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + employee.getRole().name()));
            log.debug("Assigned {} to: {}", employee.getRole(), email);

            return new User(
                    employee.getEmail(),
                    employee.getPassword(),
                    true,
                    true,
                    true,
                    employee.getAccountNonLocked(),
                    authorities
            );
        }

        throw new UsernameNotFoundException(String.format("User with email: %s not found", email));
    }
}
