package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.AuditoriaLog;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record AuditoriaResponse(@Schema(example = "1") Long id,
                                @Schema(example = "4") Long usuarioId,
                                @Schema(example = "CANCELAR_PEDIDO") String acao,
                                @Schema(example = "PEDIDO") String entidade,
                                @Schema(example = "1") Long entidadeId,
                                @Schema(example = "status=CONFIRMADO") String valorAntes,
                                @Schema(example = "status=CANCELADO, estorno simulado") String valorDepois,
                                @Schema(example = "2026-12-17T12:30:00") LocalDateTime criadoEm) {
    public static AuditoriaResponse de(AuditoriaLog a) {
        return new AuditoriaResponse(a.getAuditoriaLogId(), a.getUsuario().getUsuarioId(), a.getAcao(),
                a.getEntidade(), a.getEntidadeId(), a.getValorAntes(), a.getValorDepois(), a.getCriadoEm());
    }
}
