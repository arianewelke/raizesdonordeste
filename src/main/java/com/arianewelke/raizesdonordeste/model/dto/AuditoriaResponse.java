package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.AuditoriaLog;

import java.time.LocalDateTime;

public record AuditoriaResponse(Long id, Long usuarioId, String acao, String entidade,
                                Long entidadeId, String valorAntes, String valorDepois,
                                LocalDateTime criadoEm) {
    public static AuditoriaResponse de(AuditoriaLog a) {
        return new AuditoriaResponse(a.getAuditoriaLogId(), a.getUsuario().getUsuarioId(), a.getAcao(),
                a.getEntidade(), a.getEntidadeId(), a.getValorAntes(), a.getValorDepois(), a.getCriadoEm());
    }
}
