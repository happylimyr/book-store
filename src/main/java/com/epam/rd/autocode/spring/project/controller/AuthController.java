//package com.epam.rd.autocode.spring.project.controller;
//
//import com.epam.rd.autocode.spring.project.dto.ClientDTO;
//import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
//import com.epam.rd.autocode.spring.project.security.AuthenticationRequest;
//import com.epam.rd.autocode.spring.project.security.AuthenticationService;
//import com.epam.rd.autocode.spring.project.security.AuthenticationResponse;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//@RequiredArgsConstructor
//public class AuthController {
//
//    private final AuthenticationService authenticationService;
//
//    @PostMapping("/register/client")
//    public ResponseEntity<AuthenticationResponse> registerClient(
//            @Valid @RequestBody ClientDTO request
//    ) {
//        return ResponseEntity.ok( authenticationService.registerClient(request));
//    }
//
//    @PostMapping("/register/employee")
//    public ResponseEntity<AuthenticationResponse> registerEmployee(
//            @Valid @RequestBody EmployeeDTO request
//    ) {
//        return ResponseEntity.ok( authenticationService.registerEmployee(request));
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<AuthenticationResponse> authenticate(
//            @Valid @RequestBody AuthenticationRequest request
//    ) {
//        return ResponseEntity.ok(authenticationService.authenticate(request));
//    }
//}