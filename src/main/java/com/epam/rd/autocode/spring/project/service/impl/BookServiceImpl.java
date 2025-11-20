package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookDTOMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final BookDTOMapper bookDTOMapper;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository, BookDTOMapper bookDTOMapper) {
        this.bookRepository = bookRepository;
        this.bookDTOMapper = bookDTOMapper;
        log.info("BookServiceImpl init with dependencies");
    }

    @Override
    public List<BookDTO> getAllBooks() {

        return bookRepository.findAll().stream()
                .map(bookDTOMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BookDTO getBookByName(String name) {
        Book book = bookRepository.findByName(name).orElseThrow(() -> new NotFoundException("in service not found"));
        return bookDTOMapper.toDTO(book);
    }

    @Override
    public BookDTO getBookById(Long id) {
        return bookDTOMapper.toDTO(bookRepository.findById(id).orElseThrow());
    }

    @Override
    @Transactional
    public BookDTO updateBookByName(String name, BookDTO bookDTO) {

        log.debug("Updating book: {} with new data: {}", name, bookDTO);
        try {
            Book book = bookRepository.findByName(name)
                    .orElseThrow(() -> {
                        log.warn("Book to update not found: {}", name);
                        return new NotFoundException("Book not found: " + name);
                    });

            log.debug("Original book data: {}", book);

            bookDTOMapper.updateBook(bookDTO, book);

            Book updatedBook = bookRepository.save(book);
            log.info("Successfully updated book: {}", name);
            return bookDTOMapper.toDTO(updatedBook);
        } catch (Exception e) {
            log.error("Error occurred while updating book: {}", name, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        bookRepository.deleteByName(name);

    }

    @Override
    @Transactional
    public BookDTO addBook(BookDTO bookDTO) {
        try {
            bookRepository.findByName(bookDTO.getName())
                    .ifPresent(book -> {
                        log.warn("Attempt to add duplicate book: {}", bookDTO.getName());
                        throw new AlreadyExistException("Book already exists with name: " + bookDTO.getName());
                    });

            Book book = bookDTOMapper.toEntity(bookDTO);

            Book saved = bookRepository.save(book);
            log.info("Successfully added new book: {}", bookDTO.getName());

            return bookDTOMapper.toDTO(saved);
        } catch (Exception e) {
            log.error("Error occurred while adding new book: {}", bookDTO.getName(), e);
            throw e;
        }
    }

    @Override
    public Page<Book> findPaginated(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

//    public Page<Book> findPaginatedAndSorted(int pageNo, int pageSize, String sortField, String sortDirection) {
//        Sort sort = sortDirection.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
//                Sort.by(sortField).ascending() :
//                Sort.by(sortField).descending();
//
//        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
//        return bookRepository.findAll(pageable);
//    }

    @Override
    public Page<BookDTO> searchAcrossFields(String term, Pageable pageable) {

        return bookRepository.searchAcrossFields(term, pageable)
                .map(bookDTOMapper::toDTO);
    }
}
