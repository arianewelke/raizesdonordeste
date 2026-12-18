package com.arianewelke.raizesdonordeste.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record EstoqueResponse(@Schema(example = "1") Long produtoId,
                              @Schema(example = "Tapioca de queijo coalho") String produto,
                              @Schema(example = "30") Integer saldoFisico,
                              @Schema(example = "2") Integer reservado,
                              @Schema(example = "28") Integer disponivel,
                              @Schema(example = "true") Boolean ofertadoNaUnidade) {
}
