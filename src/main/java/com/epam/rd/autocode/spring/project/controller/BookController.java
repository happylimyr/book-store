package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Slf4j
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String getAllBooks(
            @PageableDefault(size = 12, sort = "name") Pageable pageable,
            Model model,
            @RequestParam(value = "searchTerm", required = false) String searchTerm
    ) {
        try {

            boolean isSearching = (searchTerm != null && !searchTerm.isEmpty());

            if (isSearching) {
//                List<BookDTO> searchResults = bookService.searchAcrossFields(searchTerm,pageable);
                Page<BookDTO> searchResults = bookService.searchAcrossFields(searchTerm, pageable);


                log.debug("SEARCH is epmty {}", searchResults.isEmpty());
                model.addAttribute("results", searchResults);
                model.addAttribute("searchTerm", searchTerm);
                model.addAttribute("isSearching", true);
                return "books";
            }

            Page<Book> bookPage = bookService.findPaginated(pageable);

            model.addAttribute("bookPage", bookPage);
            model.addAttribute("isSearching", false);

            return "books";

        } catch (Exception e) {
            log.error("Failed to load books: {}", e.getMessage(), e);
            throw e;
        }
    }


    @GetMapping("/v2")
    public String getEmployees(Model model) {
        List<BookDTO> books = bookService.getAllBooks();
        model.addAttribute("all", books);
        return "books-datatables";
    }

    @GetMapping("/{name}")
    @ResponseBody
    public BookDTO getBookByName(@PathVariable String name,
                                 HttpServletRequest request) {
        try {
            BookDTO bookDTO = bookService.getBookByName(name);
            log.debug("Retrieved book details for: {}", name);
            return bookDTO;
        } catch (NotFoundException e) {
            log.warn("Book not found {}: {}", name, request.getRemoteAddr());
            throw e;
        } catch (Exception e) {
            log.error("Error fetching book {}: {}", name, request.getRemoteAddr(), e);
            throw e;
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public BookDTO getBookById(@PathVariable Long id,
                               HttpServletRequest request) {
        try {
            BookDTO bookDTO = bookService.getBookById(id);
            log.debug("Retrieved book details for: {}", id);
            return bookDTO;
        } catch (NotFoundException e) {
            log.warn("Book not found {}: {}", id, request.getRemoteAddr());
            throw e;
        } catch (Exception e) {
            log.error("Error fetching book {}: {}", id, request.getRemoteAddr(), e);
            throw e;
        }
    }


    @PutMapping("/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public BookDTO replaceBook(@Valid @RequestBody BookDTO bookDTO,
                               @PathVariable String name) {
        log.info("PUT /books/{} ", name);
        log.debug("Update details: NewName={}, Author={}",
                bookDTO.getName(), bookDTO.getAuthor());

        try {
            BookDTO updatedBook = bookService.updateBookByName(name, bookDTO);
            log.info("Successfully updated book: {} -> {}", name, updatedBook.getName());
            return updatedBook;
        } catch (NotFoundException e) {
            log.warn("Book to update not found: {} ",
                    name);
            throw e;
        } catch (Exception e) {
            log.error("Failed to update book {}: {}", name, e.getMessage(), e);
            throw e;
        }
    }


    @DeleteMapping("/{name}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<Void> deleteByName(@PathVariable String name,
                                             HttpServletRequest request) {
        log.info("DELETE /books/{} | Client: {}", name, request.getRemoteAddr());

        try {
            bookService.deleteBookByName(name);
            log.info("Successfully deleted book: {}", name);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            log.warn("Book to delete not found: {} | Client: {}", name, request.getRemoteAddr());
            throw e;
        } catch (Exception e) {
            log.error("Failed to delete book: {}", name, e);
            throw e;
        }
    }

    @PostMapping
    @ResponseBody
    @PreAuthorize("hasRole('EMPLOYEE')")
    public BookDTO addBook(@Valid @RequestBody BookDTO bookDTO,
                           HttpServletRequest request) {
        return bookService.addBook(bookDTO);
    }

    @GetMapping("/api/{name}")
    @ResponseBody
    public ResponseEntity<BookDTO> getBookAsJson(@PathVariable String name) {
        BookDTO book = bookService.getBookByName(name);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(book);
    }


}

//
//    @GetMapping
//    public String getAllBooks(
//            @PageableDefault(size = 12, sort = "name") Pageable pageable,
//            Model model, HttpServletRequest request) {
//        try {
//            Page<Book> bookPage = bookService.findPaginated(pageable);
//            log.debug("Book page:{}", bookPage);
//            List<BookDTO> bookDTOS = bookService.getAllBooks();
//            log.debug("Loaded {} books", bookDTOS.size());
////            bookPage.getTotalPages()
////            model.addAttribute("books", bookDTOS);
//            model.addAttribute("bookPage", bookPage);
//            return "books";
//        } catch (Exception e) {
//            log.error("Failed to load books: {}", e.getMessage(), e);
//            throw e;
//        }
//    }

//
//    @GetMapping
//    public String getAllBooks(
//            @PageableDefault(size = 12, sort = "name") Pageable pageable,
////            HttpServletRequest request,
//            Model model,
//            @RequestParam(value = "searchTerm", required = false) String searchTerm
//    ) {
//        try {
//
//            List<BookDTO> searchResults;
//
//            if (searchTerm != null && !searchTerm.isEmpty()) {
//                searchResults = bookService.searchAcrossFields(searchTerm);
//
//                model.addAttribute("results", searchResults);
//                model.addAttribute("searchTerm", searchTerm);
//                model.addAttribute("bookPage", Page.empty());
//                return "books";
//            }
//            Page<Book> bookPage = bookService.findPaginated(pageable);
//            log.debug("Book page:{}", bookPage);
//            List<BookDTO> bookDTOS = bookService.getAllBooks();
//            log.debug("Loaded {} books", bookDTOS.size());
////            bookPage.getTotalPages()
////            model.addAttribute("books", bookDTOS);
//
//
//            model.addAttribute("bookPage", bookPage);
//            return "books";
//        } catch (Exception e) {
//            log.error("Failed to load books: {}", e.getMessage(), e);
//            throw e;
//        }
//    }

//----------------------------------------------------------------------------------------

//    @GetMapping
//    public String getAllBooks(
//            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
//            @RequestParam(value = "sortField", defaultValue = "name") String sortField,
//            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
//            Model model) {
//
//        int pageSize = 10;
//        Page<Book> page = bookService.findPaginatedAndSorted(pageNo, pageSize, sortField, sortDir);
//        List<Book> booksList = page.getContent();
//
//        model.addAttribute("currentPage", pageNo);
//        model.addAttribute("totalPages", page.getTotalPages());
//        model.addAttribute("totalItems", page.getTotalElements());
//
//        model.addAttribute("sortField", sortField);
//        model.addAttribute("sortDir", sortDir);
//        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
//
//        model.addAttribute("books", booksList);
//
//        return "books";
//    }
