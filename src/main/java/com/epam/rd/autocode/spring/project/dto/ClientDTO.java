package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {
    @Email(message = "{bs.validation.email}")
    @NotBlank(message = "{bs.email}")
    private String email;

    @NotBlank(message = "{bs.validation.password.notblank}")
    @Size(min = 8, message = "{bs.validation.password.size}")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&]).+$",
            message = "{bs.validation.password.pattern}"
    )
    private String password;

    @NotBlank
    private String name;
    //    @NotNull
    private BigDecimal balance;

    //    @NotNull
    private Role role;
    //    @NotNull
    private Boolean accountLocked;
}
