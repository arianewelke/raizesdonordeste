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
@ApiResponse(responseCode = "422", description = "Dados inválidos (campo obrigatório ausente, formato ou valor inválido)",
        content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErroResponse.class),
                examples = @ExampleObject(name = "Dados inválidos", value = ExemplosErro.VALIDACAO)))
public @interface Erro422 {
}