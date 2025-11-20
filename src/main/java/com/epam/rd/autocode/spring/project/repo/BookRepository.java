package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b WHERE b.name = :name")
    Optional<Book> findByName(@Param("name") String name); // make it optional

    void deleteByName(String name);

    Page<Book> findByNameContaining(String name, Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(b.description) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(b.characteristics) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(CAST(b.language AS string)) LIKE LOWER(CONCAT('%', :term, '%'))
            """)
    Page<Book> searchAcrossFields(@Param("term") String term, Pageable pageable);
//    List<Book> findByGenreContainingIgnoreCase(String genre);
}
