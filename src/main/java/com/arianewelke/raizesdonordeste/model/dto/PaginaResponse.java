package com.arianewelke.raizesdonordeste.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaResponse<T>(
        List<T> itens,
        @Schema(example = "1") int page,
        @Schema(example = "10") int limit,
        @Schema(example = "1") long total,
        @Schema(example = "1") int totalPaginas
) {
    public static <T> PaginaResponse<T> de(Page<T> pagina) {
        return new PaginaResponse<>(pagina.getContent(), pagina.getNumber() + 1,
                pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
    }
}
