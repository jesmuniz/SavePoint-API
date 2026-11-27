package com.savepointbase.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AuthCodeRequestDTO(

        @NotBlank(message = "O código de autenticação é obrigatório.")
        @Pattern(
                regexp = "^[A-Za-z0-9_-]{43}$",
                message = "O código de autenticação possui formato inválido."
        )
        String code

) {
}