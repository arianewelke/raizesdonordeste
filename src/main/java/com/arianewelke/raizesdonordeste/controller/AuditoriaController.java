package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.swagger.Erro403;
import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.AuditoriaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name= "Auditoria", description = "Auditoria de ações sensíveis")
@RestController
@RequestMapping("/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @Operation(summary = "Listar registros de auditoria",
                description = "Lista, do mais recente ao mais antigo, as ações sensíveis registradas (criação, status e cancelamento de pedido, pagamentos e ajustes de estoque). Perfil: Gerente")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Página de registros de auditoria",
            content = @Content(
            mediaType = "application/json",
    schema = @Schema(implementation = ErroResponse.class),
    examples = @ExampleObject(
            name = "ValidacaoInvalida",
            value = """
                {
                   "id": 2,
                   "usuarioId": 7,
                   "acao": "AJUSTE_ESTOQUE",
                   "entidade": "ESTOQUE",
                    "entidadeId": 1,
                    "valorAntes": "saldoFisico=39",
                    "valorDepois": "saldoFisico=49, tipo=ENTRADA, motivo=Reposição",
                    "criadoEm": "2026-12-15T23:01:33"
                }
                """
    )
                    )
                            )
})
    @Erro403
    @GetMapping
    @PreAuthorize("hasRole('GERENTE')")
    public PaginaResponse<AuditoriaResponse> listar(
            @Parameter(description = "Filtro opcional pela ação registrada", example = "CANCELAR_PEDIDO")
            @RequestParam(required = false) String acao,
            @Parameter(description = "Número da página, a partir de 1", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Itens por página (máximo 100)", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return auditoriaService.listar(acao, Math.max(page, 1), Math.min(Math.max(limit, 1), 100));
    }
}
