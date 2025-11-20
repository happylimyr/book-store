package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Order;
import org.springframework.data.domain.Page;

import java.util.*;

public interface OrderService {

    List<OrderDTO> getOrdersByClient(String clientEmail);

    List<OrderDTO> getOrdersByEmployee(String employeeEmail);

    OrderDTO addOrder(OrderDTO order);

    List<OrderDTO> getAllOrders();

    void confirmOrder(String email, OrderDTO order);

    Page<OrderDTO> findPaginatedAndSorted(int pageNo, int pageSize, String sortField, String sortDirection);
}
