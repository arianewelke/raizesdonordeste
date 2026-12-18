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
@ApiResponse(responseCode = "403", description = "Sem permissão para esta ação",
        content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErroResponse.class),
                examples = @ExampleObject(name = "Sem Permissão", value = ExemplosErro.ACESSO_NEGADO)))

public @interface Erro403 {
}
