package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.Unidade;
import io.swagger.v3.oas.annotations.media.Schema;

public record UnidadeResponse( @Schema(example = "1") Long id,
                               @Schema(example = "Raízes Boa Viagem") String nome,
                               @Schema(example = "Recife") String cidade
) {
    public static UnidadeResponse de(Unidade u) {
        return new UnidadeResponse(u.getUnidadeId(), u.getNome(), u.getCidade());
    }
}
