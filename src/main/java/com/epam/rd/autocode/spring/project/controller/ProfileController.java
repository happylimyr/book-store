package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@Slf4j
public class ProfileController {

    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    public ProfileController(ClientService clientService, EmployeeService employeeService, PasswordEncoder passwordEncoder) {
        this.clientService = clientService;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }


    @GetMapping("/profile")
    public String getProfile(Model model,
//                             HttpSession session,
//                             @AuthenticationPrincipal UserDetails userDetails
                             @AuthenticationPrincipal Object principal) {

        if (principal instanceof OAuth2User oAuth2User) {
            String email = oAuth2User.getAttribute("email");
            ClientDTO clientDTO = clientService.getClientByEmail(email);
            model.addAttribute("user", clientDTO);
            return "customer-profile";
        }


        if (principal instanceof UserDetails userDetails) {
            String role = userDetails.getAuthorities().iterator().next().getAuthority();
            log.info("Profile controller {}", role);

            if (role.equals("ROLE_CUSTOMER")) {
                ClientDTO clientDTO = clientService.getClientByEmail(userDetails.getUsername());
                model.addAttribute("user", clientDTO);
                return "customer-profile";
            } else if (role.equals("ROLE_EMPLOYEE")) {
                EmployeeDTO employeeDTO = employeeService.getEmployeeByEmail(userDetails.getUsername());
                model.addAttribute("user", employeeDTO);
                return "employee-profile";
            }

            return "redirect:/";
        }
        return "redirect:/";
    }

    @PostMapping("/profile/edit/customer")
    public String editCustomerProfile(@ModelAttribute("user") ClientDTO clientDTO,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        try {

            clientService.updateClientByEmail(userDetails.getUsername(), clientDTO);
            redirectAttributes.addFlashAttribute("success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error");
        }
        return "redirect:/profile";
    }

    @GetMapping("/profile/confirm-delete")
    public String confirmDelete() {
        return "confirm-delete";
    }

    @PostMapping("/profile/delete")
    public String deleteAccount(@RequestParam("password") String password,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes,
                                Locale locale) {

        String email = userDetails.getUsername();

        try {
            ClientDTO clientDTO = clientService.getClientByEmail(email);


            if (!passwordEncoder.matches(password, clientDTO.getPassword())) {
                redirectAttributes.addFlashAttribute("error",
                        messageSource.getMessage("error.incorrect.password", null, locale));
//                        "Incorrect password. Account not deleted.");
                return "redirect:/profile/confirm-delete";
            }
            clientService.deleteClientByEmail(email);
            redirectAttributes.addFlashAttribute("success",
                    messageSource.getMessage("success.password", null, locale));
//                    "Your account has been deleted.");

            return "redirect:/logout";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting account: " + e.getMessage());
            return "redirect:/profile";
        }
//        try {
//            String email = userDetails.getUsername();
//
//            if (userDetails.getAuthorities().stream()
//                    .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"))) {
//                clientService.deleteClientByEmail(email);
//            }
////            else if (userDetails.getAuthorities().stream()
////                    .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE"))) {
////                employeeService.deleteEmployeeByEmail(email);
////            }
//
//            redirectAttributes.addFlashAttribute("success", "Account deleted successfully.");
//            return "redirect:/logout";
//        } catch (Exception e) {
//            redirectAttributes.addFlashAttribute("error", "Failed to delete account: " + e.getMessage());
//            return "redirect:/profile";
//        }
    }


    @PostMapping("/profile/edit/employee")
    public String editEmployeeProfile(@ModelAttribute("user") EmployeeDTO employeeDTO,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        try {
            employeeService.updateEmployeeByEmail(userDetails.getUsername(), employeeDTO);
            redirectAttributes.addFlashAttribute("success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error");
        }
        return "redirect:/profile";
    }


}
