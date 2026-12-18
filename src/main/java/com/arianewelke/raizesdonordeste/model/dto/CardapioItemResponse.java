package com.arianewelke.raizesdonordeste.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CardapioItemResponse(@Schema(example = "1") Long produtoId,
                                   @Schema(example = "Tapioca de queijo coalho") String nome,
                                   @Schema(example = "Tapioca recheada com queijo coalho") String descricao,
                                   @Schema(example = "12.50") BigDecimal precoBase,
                                   @Schema(example = "30") Integer disponivel) {
}
