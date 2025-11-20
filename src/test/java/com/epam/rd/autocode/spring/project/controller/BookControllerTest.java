package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.ui.Model;

import java.util.Collections;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class BookControllerTest {

    @Mock
    private BookService bookService;

    @Mock
    private Model model;

    @InjectMocks
    private BookController bookController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllBooks_NoSearch() {
        Pageable pageable = PageRequest.of(0, 12, Sort.by("name"));
        Page<Book> bookPage = new PageImpl<>(Collections.emptyList());

        when(bookService.findPaginated(pageable)).thenReturn(bookPage);

        String viewName = bookController.getAllBooks(pageable, model, null);

        assertEquals("books", viewName);
        verify(model).addAttribute("bookPage", bookPage);
        verify(model).addAttribute("isSearching", false);
    }

    @Test
    void testGetAllBooks_WithSearch() {
        Pageable pageable = PageRequest.of(0, 12, Sort.by("name"));
        String searchTerm = "Java";
        Page<BookDTO> searchResults = new PageImpl<>(Collections.emptyList());

        when(bookService.searchAcrossFields(searchTerm, pageable)).thenReturn(searchResults);

        String viewName = bookController.getAllBooks(pageable, model, searchTerm);

        assertEquals("books", viewName);
        verify(model).addAttribute("results", searchResults);
        verify(model).addAttribute("searchTerm", searchTerm);
        verify(model).addAttribute("isSearching", true);
    }


}