package com.arianewelke.raizesdonordeste.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Formato padrão de erro devolvido por todos os endpoints")
public record ErroResponse(
        @Schema(description = "Código identificador do erro")
        String error,

        @Schema(description = "Mensagem explicativa do erro")
        String message,

        List<DetalheErro> details,

        @Schema(description = "Data e hora da ocorrência")
        Instant timestamp,

        @Schema(description = "Caminho da requisição")
        String path

) {
    public static ErroResponse of(
            String error,
            String message,
            List<DetalheErro> details,
            String path
    ) {
        return new ErroResponse(error, message, details, Instant.now(), path);
    }
}
