package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.LoginRequest;
import com.arianewelke.raizesdonordeste.model.dto.LoginResponse;
import com.arianewelke.raizesdonordeste.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticação", description = "Login e emissão do token JWT")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login",
            description = "Autentica o usuário (Cliente, Atendente, Cozinha ou Gerente) com e-mail e senha e devolve o token JWT, que deve ser enviado no cabeçalho Authorization das demais rotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado; devolve o token de acesso e os dados do usuário"),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(value = """
                                    {"error":"CREDENCIAIS_INVALIDAS","message":"E-mail ou senha inválidos.","details":[],"timestamp":"2026-12-16T12:00:00Z","path":"/auth/login"}
                                    """))),
            @ApiResponse(responseCode = "422", description = "Campos obrigatórios ausentes ou em formato inválido",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(
                                    name = "ValidacaoInvalida",
                                    value = """
                {
                  "error": "VALIDACAO_INVALIDA",
                  "message": "Há campos inválidos na requisição.",
                  "details": [
                    {
                      "field": "email",
                      "issue": "deve ser um endereço de e-mail bem formado"
                    }
                  ],
                  "timestamp": "2026-12-16T12:00:00Z",
                  "path": "/auth/login"
                }
                """
                            )
                    )
            )
    })
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
