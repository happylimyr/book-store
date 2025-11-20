package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class BookDTOMapper {

    private final ModelMapper modelMapper;

    public BookDTOMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public BookDTO toDTO(Book book) {
        return modelMapper.map(book, BookDTO.class);
    }

    public Book toEntity(BookDTO bookDTO) {
        return modelMapper.map(bookDTO, Book.class);
    }

    public void updateBook(BookDTO bookDTO, Book book) {
        modelMapper.map(bookDTO, book);
    }
}
