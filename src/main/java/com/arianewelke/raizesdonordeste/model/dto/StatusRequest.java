package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull(message = "O status de destino é obrigatório.")
        StatusPedido status
) {
}
