package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.Book;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasketDTO {
    private BookDTO book;
    private int quantity;
    private BigDecimal subtotal;

}
