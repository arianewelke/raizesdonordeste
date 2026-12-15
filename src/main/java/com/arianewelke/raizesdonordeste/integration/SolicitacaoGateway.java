package com.arianewelke.raizesdonordeste.integration;

import com.arianewelke.raizesdonordeste.entity.SimulacaoPagamento;

import java.math.BigDecimal;

public record SolicitacaoGateway(Long pedidoId, BigDecimal valor, String chaveIdempotencia,
                                 SimulacaoPagamento simulacao) {
}
