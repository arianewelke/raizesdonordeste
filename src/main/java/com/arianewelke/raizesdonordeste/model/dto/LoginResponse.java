package com.arianewelke.raizesdonordeste.model.dto;

import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "3600") long expiresIn,
        UsuarioLogin user
) {
    public record UsuarioLogin(@Schema(example = "1") Long id,
                               @Schema(example = "Cliente Teste") String nome,
                               @Schema(example = "CLIENTE") UsuarioPerfil perfil) {
    }
}
