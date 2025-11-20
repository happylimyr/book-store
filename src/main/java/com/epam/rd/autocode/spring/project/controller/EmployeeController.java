package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@Slf4j
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    private final ClientService clientService;
    private final BookService bookService;
    private final MessageSource messageSource;

    @Autowired
    public EmployeeController(EmployeeService employeeService, ClientService clientService, BookService bookService, MessageSource messageSource) {
        this.employeeService = employeeService;
        this.clientService = clientService;
        this.bookService = bookService;
        this.messageSource = messageSource;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping
    public String getEmployeeDashboard(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            Model model) {
        try {
            Page<Book> bookPage = bookService.findPaginated(pageable);

            model.addAttribute("clients", clientService.getAllClients());
            model.addAttribute("books", bookService.getAllBooks());
            model.addAttribute("bookPage", bookPage);

            return "employee";
        } catch (Exception e) {
            throw e;
        }
    }

//    @GetMapping
//    @ResponseBody
//    public List<EmployeeDTO> getAllEmployees() {
//        return employeeService.getAllEmployees();
//    }

    @GetMapping("/{email}")
    @ResponseBody
    public ResponseEntity<EmployeeDTO> getEmployeeByEmail(@PathVariable String email) {
        EmployeeDTO employeeDTO = employeeService.getEmployeeByEmail(email);

        return ResponseEntity.ok(employeeDTO);
    }

    @PutMapping("/{email}")
    @ResponseBody
    public ResponseEntity<EmployeeDTO> updateEmployeeByEmail(@PathVariable String email,
                                                             @Valid @RequestBody EmployeeDTO employeeDTO) {
        log.info("PUT /employees/{}", email);
        log.debug("Update details: {}", employeeDTO);

        try {
            EmployeeDTO updated = employeeService.updateEmployeeByEmail(email, employeeDTO);
            log.info("Successfully updated employee");
            return ResponseEntity.ok(updated);
        } catch (NotFoundException e) {
            log.warn("Employee not found: {}", email);
            throw e;
        } catch (Exception e) {
            log.error("Failed to update: {}", email, e);
            throw e;
        }
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteByEmail(@PathVariable String email) {
        try {
            employeeService.deleteEmployeeByEmail(email);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            log.warn("Employee not found: {}", email);
            throw e;
        } catch (Exception e) {
            log.error("Failed to delete: {}", email, e);
            throw e;
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        model.addAttribute("roles", Role.values());
        return "employee-create";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createEmployee(@ModelAttribute("employee") EmployeeDTO employeeDTO,
                                 RedirectAttributes redirectAttributes) {
        try {
            EmployeeDTO employeeDTO1 = employeeService.addEmployee(employeeDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully!");
            return "redirect:/employees";
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }
    }

    /* Books */

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/book/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("isEdit", false);
        return "edit-book";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/book/add")
    public String addBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                          BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "edit-book";
        }
        bookService.addBook(bookDTO);
        return "redirect:/employees";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/book/edit/{name}")
    public String showEditForm(@PathVariable String name,
                               Model model) {
        log.info("Attempting to edit book with ID: {}", name);
        BookDTO bookDTO = bookService.getBookByName(name);
        model.addAttribute("book", bookDTO);
        model.addAttribute("isEdit", true);
        return "edit-book";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/book/edit/{name}")
    public String editBook(@PathVariable String name,
                           @Valid @ModelAttribute("book") BookDTO bookDTO,
                           BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "edit-book";
        }

        log.info("Editing book: {}", name);
        bookService.updateBookByName(name, bookDTO);
        return "redirect:/employees";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/book/delete/{name}")
    public String deleteBook(@PathVariable String name,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {
        log.info("Attempting to delete book with ID: {}", name);
        try {
            bookService.deleteBookByName(name);
            redirectAttributes.addFlashAttribute("successMessage",
                    messageSource.getMessage("book.deleted.success", null, locale));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("book.deleted.error", null, locale));
        }

        log.warn("Book deleted successfully: {}", name);
        return "redirect:/employees";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("client/lock/{email}")
    public String lockClient(@PathVariable String email) {
        clientService.lockAccount(email);
        return "redirect:/employees";
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("client/unlock/{email}")
    public String unlockClient(@PathVariable String email) {
        clientService.unlockAccount(email);
        return "redirect:/employees";
    }

}
