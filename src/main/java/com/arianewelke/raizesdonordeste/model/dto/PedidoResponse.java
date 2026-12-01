package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.Pedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long pedidoId,
        StatusPedido status,
        CanalPedido canalPedido,
        Long unidadeId,
        BigDecimal total,
        LocalDateTime criadoEm,
        LocalDateTime expiraEm,
        List<ItemResponse> itens
) {
    public record ItemResponse(Long produtoId, String produto, Integer quantidade, BigDecimal precoUnitario) {
    }

    public static PedidoResponse de(Pedido p) {
        List<ItemResponse> itens = p.getItens().stream()
                .map(i -> new ItemResponse(i.getProduto().getProdutoId(), i.getProduto().getNome(),
                        i.getQuantidade(), i.getPrecoUnitario()))
                .toList();
        return new PedidoResponse(p.getPedidoId(), p.getStatus(), p.getCanalPedido(),
                p.getUnidade().getUnidadeId(), p.getTotal(), p.getCriadoEm(), p.getExpiraEm(), itens);
    }
}
