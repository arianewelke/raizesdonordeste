package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.SimulacaoPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PagamentoRequest(
        @NotNull(message = "O pedido é obrigatório.")
        Long pedidoId,

        @NotBlank(message = "A chave de idempotência é obrigatória.")
        @Size(max = 100, message = "A chave deve ter no máximo 100 caracteres.")
        String chaveIdempotencia,

        SimulacaoPagamento simulacao
) {
}
