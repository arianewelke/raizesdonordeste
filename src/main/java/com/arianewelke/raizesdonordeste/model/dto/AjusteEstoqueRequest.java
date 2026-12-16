package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.TipoMovimentacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AjusteEstoqueRequest(
        @NotNull(message = "O tipo da movimentação é obrigatório.")
            TipoMovimentacao tipo,

                @NotNull(message = "A quantidade é obrigatória.")
                @Min(value = 1, message = "A quantidade deve ser maior que zero.")
                Integer quantidade,

                @NotBlank(message = "O motivo é obrigatório.")
                @Size(max = 200, message = "O motivo deve ter no máximo 200 caracteres.")
                String motivo
) {
}


