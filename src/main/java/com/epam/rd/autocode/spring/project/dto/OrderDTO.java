package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    @NotNull
    private Long id;
    @NotBlank
    @Email(message = "Invalid client email")
    private String clientEmail;

    @Email(message = "Invalid employee email")
    private String employeeEmail;

    @JsonFormat(pattern = "dd.MM.yyyy HH:mm")
    private LocalDateTime orderDate;
    @NotNull(message = "Price can't be null")
    @DecimalMin(value = "0.0")
    private BigDecimal price;
    @NotEmpty(message = "Must be min 1 book")
    @Size(min = 1)
    private List<BookItemDTO> bookItems;

    @NotNull
    private OrderStatus status;
}

