package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.Pagamento;
import com.arianewelke.raizesdonordeste.entity.StatusPagamento;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long pagamentoId,
        Long pedidoId,
        StatusPagamento status,
        BigDecimal valor,
        String mensagem,
        StatusPedido statusPedido,
        LocalDateTime criadoEm
) {
    public static PagamentoResponse de(Pagamento p) {
        return new PagamentoResponse(p.getPagamentoId(), p.getPedido().getPedidoId(), p.getStatus(),
                p.getValor(), p.getRespostaGateway(), p.getPedido().getStatus(), p.getCriadoEm());
    }
}
