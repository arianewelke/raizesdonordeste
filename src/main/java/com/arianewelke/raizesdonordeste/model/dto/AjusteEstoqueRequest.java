package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.TipoMovimentacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AjusteEstoqueRequest(
        @Schema(example = "ENTRADA")
        @NotNull(message = "O tipo da movimentação é obrigatório.")
            TipoMovimentacao tipo,

        @Schema(example = "10")
        @NotNull(message = "A quantidade é obrigatória.")
        @Min(value = 10, message = "A quantidade deve ser maior que zero.")
        Integer quantidade,

        @Schema(example = "Reposição de estoque")
        @NotBlank(message = "O motivo é obrigatório.")
        @Size(max = 200, message = "O motivo deve ter no máximo 200 caracteres.")
        String motivo
) {
}


