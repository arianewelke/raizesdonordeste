package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.SimulacaoPagamento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PagamentoRequest(
        @Schema(example = "1")
        @NotNull(message = "O pedido é obrigatório.")
        Long pedidoId,

        @Schema(example = "pedido-1-tentativa-1")
        @NotBlank(message = "A chave de idempotência é obrigatória.")
        @Size(max = 100, message = "A chave deve ter no máximo 100 caracteres.")
        String chaveIdempotencia,

        @Schema(description = "Somente para testes do mock", example = "APROVAR")
        SimulacaoPagamento simulacao
) {
}