//package com.epam.rd.autocode.spring.project.security;
//
//
////import com.epam.rd.autocode.spring.project.conf.jwt.JwtService;
//import com.epam.rd.autocode.spring.project.dto.ClientDTO;
//import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
//import com.epam.rd.autocode.spring.project.model.Client;
//import com.epam.rd.autocode.spring.project.model.Employee;
//import com.epam.rd.autocode.spring.project.repo.ClientRepository;
//import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class AuthenticationService {
//
//    private final ClientRepository clientRepository;
//    private final EmployeeRepository employeeRepository;
//    private final PasswordEncoder passwordEncoder;
////    private final JwtService jwtService;
//    private final AuthenticationManager authenticationManager;
//    private final UserDetailsService userDetailsService;
//
//    public AuthenticationResponse registerClient(ClientDTO request) {
//        var client = new Client(
//                null,
//                request.getEmail(),
//                passwordEncoder.encode(request.getPassword()),
//                request.getName(),
//                request.getBalance()
//        );
//        clientRepository.save(client);
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername(client.getEmail());
//        var jwtToken = jwtService.generateToken(userDetails);
//
//        return AuthenticationResponse.builder()
//                .token(jwtToken)
//                .build();
//    }
//
//    // TODO: add trim to email
//
//    public AuthenticationResponse registerEmployee(EmployeeDTO request) {
//        var employee = new Employee(
//                null,
//                request.getEmail().trim(),
//                passwordEncoder.encode(request.getPassword()),
//                request.getName(),
//                request.getPhone(),
//                request.getBirthDate()
//        );
//        employeeRepository.save(employee);
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername(employee.getEmail());
//        var jwtToken = jwtService.generateToken(userDetails);
//
//        return AuthenticationResponse.builder()
//                .token(jwtToken)
//                .build();
//    }
//
//    public AuthenticationResponse authenticate(AuthenticationRequest request) {
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail().trim(),
//                        request.getPassword()
//                )
//        );
//
//        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
//        var jwtToken = jwtService.generateToken(userDetails);
//
//        return AuthenticationResponse.builder()
//                .token(jwtToken)
//                .build();
//    }
//}