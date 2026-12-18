package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.Usuario;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import io.swagger.v3.oas.annotations.media.Schema;

public record UsuarioResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Cliente Teste") String nome,
        @Schema(example = "cliente@raizes.com") String email,
        @Schema(example = "CLIENTE") UsuarioPerfil perfil,
        @Schema(example = "true") boolean consentimentoLgpd
) {
    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getUsuarioId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.isConsentimentoLgpd()
        );
    }
}
