package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoCriacaoRequest(
        @NotNull(message = "A unidade é obrigatória.")
        @Schema(example = "1")
        Long unidadeId,

        @NotNull(message = "O canal do pedido é obrigatório.")
        @Schema(example = "APP")
        CanalPedido canalPedido,

        @NotEmpty(message = "O pedido deve ter ao menos um item.")
        @Valid
        List<ItemRequest> itens
) {
    public record ItemRequest(
            @NotNull(message = "O produto é obrigatório.")
            Long produtoId,

            @NotNull(message = "A quantidade é obrigatória.")
            @Min(value = 1, message = "A quantidade deve ser maior que zero.")
            Integer quantidade
    ) {
    }
}
