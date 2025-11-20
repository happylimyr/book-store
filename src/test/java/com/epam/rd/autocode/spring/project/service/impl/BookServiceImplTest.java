package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookDTOMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository repository;
    @Mock
    private BookDTOMapper mapper;
    @InjectMocks
    private BookServiceImpl service;

    private Book book;
    private BookDTO bookDTO;

    Book createBook() {
        return new Book(
                1L,
                "Spring in action 5th edition",
                "Programming",
                AgeGroup.ADULT,
                new BigDecimal("29.99"),
                LocalDate.of(2020, 1, 1),
                "Craig Walls",
                450,
                "Comprehensive Spring guide",
                "Deep dive into Spring 5 ecosystem",
                Language.ENGLISH
        );
    }

    BookDTO createBookDTO() {
        return BookDTO.builder()
                .name("Spring in action 5th edition")
                .genre("Programming")
                .ageGroup(AgeGroup.ADULT)
                .price(new BigDecimal("29.99"))
                .publicationDate(LocalDate.of(2020, 1, 1))
                .author("Craig Walls")
                .pages(450)
                .characteristics("Comprehensive Spring guide")
                .description("Deep dive into Spring 5 ecosystem")
                .language(Language.ENGLISH)
                .build();
    }

    @BeforeEach
    void setUp() {
        book = createBook();
        bookDTO = createBookDTO();
    }

    @Test
    void getAllBooks_ShouldReturnAllBooks() {
        when(repository.findAll()).thenReturn(List.of(book));
        when(mapper.toDTO(book)).thenReturn(bookDTO);

        List<BookDTO> result = service.getAllBooks();

        assertEquals(1, result.size());
        assertEquals(book.getName(), result.get(0).getName());
        verify(repository).findAll();
        verify(mapper).toDTO(book);
    }

    @Test
    void getBookByName_WhenBookExists_ShouldReturnBookDTO() {
        when(repository.findByName("Spring in action 5th edition")).thenReturn(Optional.of(book));
        when(mapper.toDTO(book)).thenReturn(bookDTO);

        BookDTO result = service.getBookByName("Spring in action 5th edition");

        assertNotNull(result);
        assertEquals("Spring in action 5th edition", result.getName());

        verify(mapper).toDTO(book);
    }

    @Test
    void getBookByName_WhenBookNotExists_ShouldThrowException() {
        when(repository.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                service.getBookByName("Unknown"));
        verifyNoInteractions(mapper);
    }

    @Test
    void addBook_WhenBookDoesNotExist_ShouldSaveBook() {
        when(repository.findByName("Spring in action 5th edition")).thenReturn(Optional.empty());
        when(mapper.toEntity(bookDTO)).thenReturn(book);
        when(repository.save(book)).thenReturn(book);
        when(mapper.toDTO(book)).thenReturn(bookDTO);

        BookDTO result = service.addBook(bookDTO);

        assertNotNull(result);
        verify(repository).save(book);
    }

    @Test
    void addBook_WhenBookExists_ShouldThrowException() {
        when(repository.findByName("Spring in action 5th edition")).thenReturn(Optional.of(book));

        assertThrows(AlreadyExistException.class, () ->
                service.addBook(bookDTO));
    }

    @Test
    void updateBook_ShouldUpdateBookByName() {
        BookDTO bookDTO = createBookDTO();
        Book bookEntity = createBook();

        when(repository.findByName("BOOK_NAME")).thenReturn(Optional.of(bookEntity));
        doNothing().when(mapper).updateBook(bookDTO, bookEntity);
        when(repository.save(bookEntity)).thenReturn(bookEntity);
        when(mapper.toDTO(bookEntity)).thenReturn(bookDTO);

//        assertDoesNotThrow(() -> service.updateBookByName("BOOK_NAME", bookDTO));

        BookDTO result = service.updateBookByName("BOOK_NAME", bookDTO);
        assertNotNull(result);
        assertEquals(bookDTO.getName(), result.getName());

        verify(repository).findByName("BOOK_NAME");
        verify(mapper).updateBook(bookDTO, bookEntity);
        verify(repository).save(bookEntity);
        verify(mapper).toDTO(bookEntity);
    }

    @Test
    void deleteBookByName_WhenBookExists_ShouldDeleteSuccessfully() {
        String name = "Spring in action 5th edition";
        service.deleteBookByName(name);
        verify(repository, times(1)).deleteByName(name);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void searchAcrossFields_ShouldReturnBooksMatchingTerm() {
        String searchTerm = "Spring";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> bookPage = new PageImpl<>(List.of(book));

        when(repository.searchAcrossFields(searchTerm, pageable)).thenReturn(bookPage);
        when(mapper.toDTO(book)).thenReturn(bookDTO);

        Page<BookDTO> result = service.searchAcrossFields(searchTerm, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(bookDTO.getName(), result.getContent().get(0).getName());
        verify(repository).searchAcrossFields(searchTerm, pageable);
        verify(mapper).toDTO(book);
    }
}