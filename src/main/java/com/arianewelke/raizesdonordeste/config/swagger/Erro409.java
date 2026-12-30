package com.arianewelke.raizesdonordeste.config.swagger;

import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(responseCode = "409", description = "Conflito com uma regra de negócio ou com o estado atual do recurso",
        content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErroResponse.class),
                examples = @ExampleObject(name = "Transição inválida", value = ExemplosErro.TRANSICAO_INVALIDA)))
public @interface Erro409 {
}