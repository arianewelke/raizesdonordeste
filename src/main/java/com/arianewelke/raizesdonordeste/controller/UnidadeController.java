package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.swagger.Erro404;
import com.arianewelke.raizesdonordeste.config.swagger.Erro422;
import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.*;
import com.arianewelke.raizesdonordeste.service.EstoqueService;
import com.arianewelke.raizesdonordeste.service.UnidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Unidades, cardápio e estoque",
        description = "Consulta de unidades e do cardápio disponível, e controle de estoque por unidade")
@RestController
@RequestMapping("/unidades")
@RequiredArgsConstructor
public class UnidadeController {

    private final UnidadeService unidadeService;
    private final EstoqueService estoqueService;

    @Operation(summary = "Listar unidades",
            description = "Lista as unidades ativas da rede, em ordem alfabética e paginadas. Qualquer perfil autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de unidades"),
    })
    @Erro422
    @GetMapping
    public PaginaResponse<UnidadeResponse> listar(
            @Parameter(description = "Número da página, a partir de 1", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Itens por página (máximo 100)", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return unidadeService.listar(Math.max(page, 1), Math.min(Math.max(limit, 1), 100));
    }

    @Operation(summary = "Consultar cardápio da unidade",
            description = "Lista os produtos disponíveis na unidade: ativos, ofertados ali e com saldo menos reservado maior que zero. Qualquer perfil autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página com os produtos disponíveis"),
    })
    @Erro404
    @Erro422
    @GetMapping("/{id}/cardapio")
    public PaginaResponse<CardapioItemResponse> cardapio(
            @Parameter(description = "Id da unidade", example = "1")
            @PathVariable Long id,
            @Parameter(description = "Número da página, a partir de 1", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Itens por página (máximo 100)", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return unidadeService.cardapio(id, Math.max(page, 1), Math.min(Math.max(limit, 1), 100));
    }

    @Operation(summary = "Consultar estoque da unidade",
            description = "Mostra saldo físico, quantidade reservada e disponível de cada produto da unidade, inclusive os zerados. Perfis: Cozinha e Gerente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estoque da unidade"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Unidade inexistente ou inativa",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))
            )
    })
    @Erro404
    @Erro422
    @GetMapping("/{id}/estoque")
    @PreAuthorize("hasAnyRole('COZINHA','GERENTE')")
    public List<EstoqueResponse> estoque(
            @Parameter(description = "Id da unidade", example = "1")
            @PathVariable Long id) {
        return unidadeService.estoque(id);
    }

    @Operation(summary = "Ajustar estoque (entrada ou saída)",
            description = "Registra uma entrada ou saída de saldo, com motivo obrigatório, e grava a ação na auditoria. Uma saída não pode deixar o saldo abaixo do que está reservado. Perfis: Cozinha e Gerente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estoque atualizado"),
            @ApiResponse(
                    responseCode = "409",
                    description = "Saída maior que o saldo disponível",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))
            ),
    })
    @Erro404
    @Erro422
    @PatchMapping("/{unidadeId}/estoque/{produtoId}")
    @PreAuthorize("hasAnyRole('COZINHA','GERENTE')")
    public EstoqueResponse ajustarEstoque(
            @Parameter(description = "Id da unidade", example = "1")
            @PathVariable Long unidadeId,
            @Parameter(description = "Id do produto", example = "1")
            @PathVariable Long produtoId,
            @Valid @RequestBody AjusteEstoqueRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return estoqueService.ajustar(unidadeId, produtoId, request, Long.valueOf(jwt.getSubject()));
    }
}
