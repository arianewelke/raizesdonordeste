package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.swagger.Erro404;
import com.arianewelke.raizesdonordeste.config.swagger.Erro422;
import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioCadastroRequest;
import com.arianewelke.raizesdonordeste.model.dto.UsuarioResponse;
import com.arianewelke.raizesdonordeste.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Usuários", description = "Cadastro de clientes e consulta do usuário logado")
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Cadastrar cliente",
            description = "Cadastro público: sempre cria um usuário com perfil CLIENTE, mesmo que outro perfil seja enviado. A senha é guardada com hash BCrypt. O consentimento LGPD é opcional; quando dado, a data é registrada. Rota pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado (a resposta não inclui a senha)"),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(value = """
                                {"error":"EMAIL_JA_CADASTRADO","message":"E-mail já cadastrado.","details":[],"timestamp":"2026-12-16T12:00:00Z","path":"/usuarios"}
                                """))),
    })
    @Erro422
    @SecurityRequirements
    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioCadastroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(request));
    }

    @Operation(summary = "Consultar o usuário logado",
            description = "Devolve os dados do usuário dono do token (sem a senha). Qualquer perfil autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados do usuário"),
    })
    @Erro404
    @GetMapping("/me")
    public UsuarioResponse me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.buscarPorId(Long.valueOf(jwt.getSubject()));
    }
}
