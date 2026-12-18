package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.Pagamento;
import com.arianewelke.raizesdonordeste.entity.StatusPagamento;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        @Schema(example = "1") Long pagamentoId,
        @Schema(example = "1") Long pedidoId,
        @Schema(example = "APROVADO") StatusPagamento status,
        @Schema(example = "25.00") BigDecimal valor,
        @Schema(example = "Pagamento aprovado") String mensagem,
        @Schema(example = "CONFIRMADO") StatusPedido statusPedido,
        @Schema(example = "2026-12-17T12:05:00") LocalDateTime criadoEm
) {
    public static PagamentoResponse de(Pagamento p) {
        return new PagamentoResponse(p.getPagamentoId(), p.getPedido().getPedidoId(), p.getStatus(),
                p.getValor(), p.getRespostaGateway(), p.getPedido().getStatus(), p.getCriadoEm());
    }
}
