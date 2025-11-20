package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@Slf4j
public class RegistrationController {

    private final ClientService clientService;

    public RegistrationController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("client", new ClientDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerClient(@Valid @ModelAttribute("client") ClientDTO clientDTO,
                                 BindingResult bindingResult) {
        log.info("Registration for email: {}", clientDTO.getEmail());


        if (clientService.isAlreadyExist(clientDTO.getEmail())) {
            throw new AlreadyExistException(String.format("User with email: %s already exist", clientDTO.getEmail()));
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            clientService.addClient(clientDTO);
            log.info("Successfully registered");

            return "redirect:/books?registered";
        } catch (Exception e) {
            log.error("Registration failed: {}", clientDTO, e);
            return "redirect:/register?error";
        }
    }
}
