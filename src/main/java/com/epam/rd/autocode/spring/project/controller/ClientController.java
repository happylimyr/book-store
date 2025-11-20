package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.*;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final BookService bookService;
    private final OrderService orderService;

    public ClientController(ClientService clientService, BookService bookService, OrderService orderService) {
        this.clientService = clientService;
        this.bookService = bookService;
        this.orderService = orderService;
    }
//
//    @PreAuthorize("hasRole('EMPLOYEE')") // delete
//    @GetMapping("/all")
//    public String getAllClients(Model model) {
//        List<ClientDTO> clientDTOS = clientService.getAllClients();
//        model.addAttribute("clients", clientDTOS);
//        return "clients";
//    }
//
//    @GetMapping("/{email}")
//    public ClientDTO getClientByEmail(@PathVariable String email) {
//        ClientDTO clientDTO = clientService.getClientByEmail(email);
//        return clientDTO;
//    }
//
//    @PutMapping("/{email}")
//    public ClientDTO replaceClient(@PathVariable String email,
//                                   @RequestBody ClientDTO clientDTO) {
//        ClientDTO updated = clientService.updateClientByEmail(email, clientDTO);
//        return updated;
//    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteClient(@PathVariable String email) {
        log.info("DELETE /clients/{}", email);

        try {
            clientService.deleteClientByEmail(email);
            log.info("Successfully deleted client: {}", email);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            log.warn("Client to delete not found: {}", email);
            throw e;
        } catch (Exception e) {
            log.error("Failed to delete client: {}", email, e);
            throw e;
        }
    }

    @PostMapping
    @ResponseBody
    public ClientDTO addClient(@Valid @RequestBody ClientDTO clientDTO) {
        log.info("POST /clients/{}", clientDTO);
        return clientService.addClient(clientDTO);

    }

    // ___________________________________ bAKSET ______________________________________________________
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public String clientDashboard(
            @PageableDefault(size = 7, sort = "name") Pageable pageable,
            Model model,
            HttpSession session) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Loading dashboard for client with email: {}", email);

        try {
            ClientDTO client = clientService.getClientByEmail(email);
            model.addAttribute("client", client);

            log.info("Client found: {}", client.getEmail());

            List<BookDTO> books = bookService.getAllBooks();
            //
            Page<Book> bookPage = bookService.findPaginated(pageable);

            model.addAttribute("bookPage", bookPage);
            //

            model.addAttribute("books", books);
            log.debug("Loaded {} books for display", books.size());

            Map<String, Integer> basket = (Map<String, Integer>) session.getAttribute("basket");
            if (basket == null) {
                basket = new HashMap<>();
                session.setAttribute("basket", basket);
                log.debug("Created new basket for session");
            }

            List<OrderDTO> orderDTOS = orderService.getOrdersByClient(email);
            model.addAttribute("orders", orderDTOS);
            log.debug("Lodaed {} orders", orderDTOS.size());

            List<BasketDTO> basketItems = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (Map.Entry<String, Integer> entry : basket.entrySet()) {
                BookDTO book = bookService.getBookByName(entry.getKey());
                if (book != null) {
                    int quantity = entry.getValue();
                    BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(quantity));
                    basketItems.add(new BasketDTO(book, quantity, subtotal));
                    total = total.add(subtotal);
                    log.trace("Basket item: {} x {} = {}", book.getName(), quantity, subtotal);
                }
            }

            model.addAttribute("basketItems", basketItems);
            model.addAttribute("total", total);
            log.info("Basket contains {} items with total: {}", basketItems.size(), total);

            return "client";
        } catch (Exception e) {
            log.error("Error loading client dashboard for {}", email, e);
            throw e;
        }
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/basket/add/{name}")
    public String addToBasket(@PathVariable String name, HttpSession session) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Adding book {} to basket for client {}", name, email);

        try {
            Map<String, Integer> basket = (Map<String, Integer>) session.getAttribute("basket");
            if (basket == null) {
                basket = new HashMap<>();
                session.setAttribute("basket", basket);
                log.debug("Created new basket for session");
            }

            int newQuantity = basket.getOrDefault(name, 0) + 1;
            basket.put(name, newQuantity);
            log.info("Added book {} to basket. New quantity: {}", name, newQuantity);

            return "redirect:/clients";
        } catch (Exception e) {
            log.error("Error adding book {} to basket for client {}", name, email, e);
            throw e;
        }
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/basket/update/{name}")
    public String updateQuantity(@PathVariable String name, @RequestParam int quantity, HttpSession session) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Updating quantity for book {} to {} for client {}", name, quantity, email);

        if (quantity < 0) {
            log.warn("Invalid quantity {} requested for book {} by client {}", quantity, name, email);
            return "redirect:/clients";
        }

        try {
            Map<String, Integer> basket = (Map<String, Integer>) session.getAttribute("basket");
            if (basket != null) {
                if (quantity == 0) {
                    basket.remove(name);
                    log.info("Removed book {} from basket for client {}", name, email);
                } else {
                    basket.put(name, quantity);
                    log.info("Updated quantity for book {} to {} for client {}", name, quantity, email);
                }
            }
            return "redirect:/clients";
        } catch (Exception e) {
            log.error("Error updating quantity for book {} for client {}", name, email, e);
            throw e;
        }
    }

    @PostMapping("/basket/remove/{name}")
    public ResponseEntity<String> removeFromBasket(@PathVariable String name, HttpSession session) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Removing book {} from basket for client {}", name, email);

        try {
            Map<String, Integer> basket = (Map<String, Integer>) session.getAttribute("basket");
            if (basket != null) {
                basket.remove(name);
                session.setAttribute("basket", basket);
                log.info("Removed book {} from basket for client {}", name, email);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error removing book {} from basket for client {}", name, email, e);
            throw e;
        }
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/checkout")
    @ResponseBody
    public ResponseEntity<Map<String, String>> checkout(HttpSession session) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Processing checkout for client {}", email);

        try {
            ClientDTO client = clientService.getClientByEmail(email);

            Map<String, Integer> basket = (Map<String, Integer>) session.getAttribute("basket");
            if (basket == null || basket.isEmpty()) {
                log.warn("Checkout attempted with empty basket by client {}", email);
                return ResponseEntity.badRequest().body(Map.of("error", "Basket is empty"));
            }

            BigDecimal total = BigDecimal.ZERO;
            List<BookItemDTO> bookItemDTOS = new ArrayList<>();


            for (Map.Entry<String, Integer> entry : basket.entrySet()) {
                BookDTO book = bookService.getBookByName(entry.getKey());
                int quantity = entry.getValue();

                BookItemDTO bookItem = new BookItemDTO();
                bookItem.setBookName(book.getName());
                bookItem.setQuantity(quantity);
                bookItemDTOS.add(bookItem);

                total = total.add(book.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            }
            log.debug("Calculated checkout total: {} for client {}", total, email);

            if (client.getBalance().compareTo(total) < 0) {
                log.warn("Insufficient balance for client {}. Required: {}, Available: {}",
                        email, total, client.getBalance());
                return ResponseEntity.badRequest().body(Map.of("error", "Insufficient balance"));
            }


            OrderDTO orderDTO = OrderDTO.builder()
                    .clientEmail(email)
                    .employeeEmail(null)
                    .orderDate(LocalDateTime.now())
                    .price(total)
                    .bookItems(bookItemDTOS)
                    .build();

            OrderDTO createdOrder = orderService.addOrder(orderDTO);
            log.info("Order {} created successfully for client {}", createdOrder.toString(), email);

            // TODO: change balance
            log.debug("Client before checkout: {}", client);
            clientService.changeBalance(client, total);
            log.info("Checkout completed successfully for client {}. New balance: {}",
                    email, client.getBalance());

//            ClientDTO dto = clientService.getClientByEmail(email);
//            log.debug("Client after checkout: {}", dto);
            session.removeAttribute("basket");
            return ResponseEntity.ok(Map.of("message", "Checkout successful"));
        } catch (Exception e) {
            log.error("Checkout failed for client {}", email, e);
            throw e;
        }
    }

}

