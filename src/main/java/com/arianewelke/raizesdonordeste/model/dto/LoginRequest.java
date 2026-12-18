package com.arianewelke.raizesdonordeste.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "cliente@raizes.com")
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        String email,

        @Schema(example = "Senha@123")
        @NotBlank(message = "A senha é obrigatória.")
        String senha
) {
}