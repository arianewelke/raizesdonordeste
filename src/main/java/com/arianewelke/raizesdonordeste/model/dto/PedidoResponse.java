package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.Pedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        @Schema(example = "1") Long pedidoId,
        @Schema(example = "AGUARDANDO_PAGAMENTO") StatusPedido status,
        @Schema(example = "APP") CanalPedido canalPedido,
        @Schema(example = "1") Long unidadeId,
        @Schema(example = "25.00") BigDecimal total,
        @Schema(example = "2026-12-16T12:00:00") LocalDateTime criadoEm,
        @Schema(example = "2026-12-16T12:15:00") LocalDateTime expiraEm,
        List<ItemResponse> itens
) {
    public record ItemResponse(
            @Schema(example = "1") Long produtoId,
            @Schema(example = "Tapioca de queijo coalho") String produto,
            @Schema(example = "2") Integer quantidade,
            @Schema(example = "12.50") BigDecimal precoUnitario
    ) {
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
