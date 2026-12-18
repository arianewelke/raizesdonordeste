package com.arianewelke.raizesdonordeste.exception;

import io.swagger.v3.oas.annotations.media.Schema;

public record DetalheErro(
        @Schema(description = "Campo relacionado ao erro")
        String field,

        @Schema(description = "Descrição do problema encontrado")
        String issue
) {}
