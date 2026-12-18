package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @Schema(description = "Próximo status do pedido", example = "EM_PREPARO")
        @NotNull(message = "O status de destino é obrigatório.")
        StatusPedido status
) {
}
