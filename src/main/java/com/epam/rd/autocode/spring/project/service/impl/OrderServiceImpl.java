package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookDTOMapper;
import com.epam.rd.autocode.spring.project.mapper.OrderDTOMapper;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final OrderDTOMapper orderDTOMapper;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, ClientRepository clientRepository, EmployeeRepository employeeRepository, OrderDTOMapper orderDTOMapper, BookDTOMapper bookDTOMapper, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.bookRepository = bookRepository;
        this.orderDTOMapper = orderDTOMapper;
    }

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        List<OrderDTO> orderDTOS = orderRepository.findAllByClientEmail(clientEmail).stream()
                .map(orderDTOMapper::toDTO)
                .toList();
        return orderDTOS;
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        List<OrderDTO> orderDTOS = orderRepository.findAllByEmployeeEmail(employeeEmail).stream()
                .map(orderDTOMapper::toDTO)
                .toList();
        return orderDTOS;
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO orderDTO) {
        Client client = clientRepository.findByEmail(orderDTO.getClientEmail())
                .orElseThrow(() -> new NotFoundException(
                        String.format("Client %s not found", orderDTO.getClientEmail())));
//        Employee employee = employeeRepository.findByEmail(orderDTO.getEmployeeEmail())
//                .orElseThrow(() -> new NotFoundException(
//                        String.format("Employee %s not found", orderDTO.getEmployeeEmail())));

        Order order = new Order();
        order.setClient(client);
//        order.setEmployee(employee);
        order.setEmployee(null);
        order.setOrderDate(orderDTO.getOrderDate());
        order.setPrice(orderDTO.getPrice());

        List<BookItem> bookItems = orderDTO.getBookItems().stream()
                .map(bookItemDTO -> {
                    Book book = bookRepository.findByName(bookItemDTO.getBookName())
                            .orElseThrow(() -> new NotFoundException("Book " + bookItemDTO.getBookName() + " not found"));
                    BookItem bookItem = new BookItem();
                    bookItem.setOrder(order);
                    bookItem.setBook(book);
                    bookItem.setQuantity(bookItemDTO.getQuantity());
                    return bookItem;
                })
                .toList();

        order.setBookItems(bookItems);
        order.setStatus(OrderStatus.PROCESSING);

        Order saved = orderRepository.save(order);

        return orderDTOMapper.toDTO(saved);
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderDTOMapper::toDTO)
                .toList();

    }

    @Override
    public void confirmOrder(String email, OrderDTO orderDTO) {
        try {
            Order order = orderRepository.findById(orderDTO.getId())
                    .orElseThrow(() -> new NotFoundException("Order not found"));
            Employee employee = employeeRepository.findByEmail(email)
                    .orElseThrow();
            log.debug("Confirm by: {}, order: {}", employee, orderDTO);
            order.setEmployee(employee);
            order.setStatus(OrderStatus.COMPLETED);
            log.debug("Status order status changed by: {}, order: {}", employee, order);

            orderRepository.save(order);
            log.debug("Order saved {}", order);

        } catch (Exception e) {
            log.warn("Something went wrong");
            throw e;
        }

    }

    @Override
    public Page<OrderDTO> findPaginatedAndSorted(int pageNo, int pageSize, String sortField, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        Page<Order> page = orderRepository.findAll(pageable);

        return page.map(orderDTOMapper::toDTO);
    }
}
