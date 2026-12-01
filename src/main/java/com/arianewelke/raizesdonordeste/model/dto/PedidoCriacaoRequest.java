package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoCriacaoRequest(
        @NotNull(message = "A unidade é obrigatória.")
        Long unidadeId,

        @NotNull(message = "O canal do pedido é obrigatório.")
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
