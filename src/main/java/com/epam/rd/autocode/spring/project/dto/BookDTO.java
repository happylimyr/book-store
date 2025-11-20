package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDTO {
    @NotBlank(message = "{book.validation.name}")
    @Size(min = 1, max = 255)
    private String name;
    @NotBlank(message = "{book.validation.genre}")
    @Size(max = 100)
    private String genre;
    @NotNull(message = "{book.validation.age}")
    private AgeGroup ageGroup;
    @NotNull(message = "{book.validation.price}")
    @DecimalMin(value = "0.0")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
    @PastOrPresent(message = "{book.validation.date.time}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "{book.validation.date}")
    private LocalDate publicationDate;
    @NotBlank(message = "{book.validation.author}")
    private String author;
    @NotNull(message = "{book.validation.pages}")
    @Min(value = 1)
    private Integer pages;
    @NotBlank(message = "{book.validation.characteristics}")
    @Size(max = 2000)
    private String characteristics;
    @NotBlank(message = "{book.validation.description}")
    @Size(max = 5000)
    private String description;
    @NotNull(message = "{book.validation.language}")
    private Language language;
}
