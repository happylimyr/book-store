package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.*;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@Slf4j
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final BookService bookService;

    public OrderController(OrderService orderService, ClientService clientService, EmployeeService employeeService, BookService bookService) {
        this.orderService = orderService;
        this.clientService = clientService;
        this.employeeService = employeeService;
        this.bookService = bookService;
    }

//    @PreAuthorize("hasRole('EMPLOYEE')")
//    @GetMapping
//    public String getAllOrders(Model model) {
//        try {
//            List<OrderDTO> orders = orderService.getAllOrders();
//            List<ClientDTO> clients = clientService.getAllClients();
//            List<EmployeeDTO> employees = employeeService.getAllEmployees();
//            log.debug("Loaded {} orders", orders.size());
//            model.addAttribute("orders", orders);
//            model.addAttribute("clients", clients);
//            model.addAttribute("employees", employees);
//
//            Map<String, String> clientEmailToName = clients.stream()
//                    .collect(Collectors.toMap(ClientDTO::getEmail, ClientDTO::getName));
//
//            model.addAttribute("clientEmailToName", clientEmailToName);
//
//            Map<String, String> employeeEmailToName = employees.stream()
//                    .collect(Collectors.toMap(EmployeeDTO::getEmail, EmployeeDTO::getName));
//
//            model.addAttribute("employeeEmailToName", employeeEmailToName);
//
//            return "orders";
//        } catch (Exception e) {
//            log.error("Failed to load orders: {}", e.getMessage(), e);
//            throw e;
//        }
//    }

    @GetMapping
    public String getAllBooks(
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "sortField", defaultValue = "status") String sortField,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            Model model) {
        int pageSize = 10;
        Page<OrderDTO> page = orderService.findPaginatedAndSorted(pageNo, pageSize, sortField, sortDir);
        List<OrderDTO> ordersList = page.getContent();

        //
        List<ClientDTO> clients = clientService.getAllClients();
        List<EmployeeDTO> employees = employeeService.getAllEmployees();


        model.addAttribute("clients", clients);
        model.addAttribute("employees", employees);

        Map<String, String> clientEmailToName = clients.stream()
                .collect(Collectors.toMap(ClientDTO::getEmail, ClientDTO::getName));

        model.addAttribute("clientEmailToName", clientEmailToName);

        Map<String, String> employeeEmailToName = employees.stream()
                .collect(Collectors.toMap(EmployeeDTO::getEmail, EmployeeDTO::getName));

        model.addAttribute("employeeEmailToName", employeeEmailToName);
        //

        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("orders", ordersList);
        return "orders";
    }

    @PreAuthorize(("hasRole('EMPLOYEE')"))
    @PostMapping("/confirm")
    public ResponseEntity<Void> confirmOrder(@AuthenticationPrincipal UserDetails userDetails,
                                             @RequestBody OrderDTO order) {
        String worker = userDetails.getUsername();
        log.debug("In ordre controller");
//        OrderDTO orderDTO = orderService.getOrderById(order.getId());
        orderService.confirmOrder(worker, order);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/clients/{email}")
    @ResponseBody
    public List<OrderDTO> getClientOrders(@PathVariable String email) {
        List<OrderDTO> orderDTOS = orderService.getOrdersByClient(email);
        return orderDTOS;
    }

    @GetMapping("/employees/{email}")
    @ResponseBody
    public List<OrderDTO> getEmployeeOrders(@PathVariable String email) {
        List<OrderDTO> orderDTOS = orderService.getOrdersByEmployee(email);
        return orderDTOS;
    }
//
//    @PostMapping
//    public OrderDTO addOrder(@Valid @RequestBody OrderDTO orderDTO) {
//        return orderService.addOrder(orderDTO);
//    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public OrderDTO placeOrder(@RequestBody OrderDTO order) {
        log.info("Client placing new order for client : {}",
                order.getClientEmail() != null ? order.getClientEmail() : "unknown");

        OrderDTO savedOrder = orderService.addOrder(order);
        log.info("Order created successfully with ID: {}", savedOrder.getClientEmail());

        return savedOrder;
    }



}
