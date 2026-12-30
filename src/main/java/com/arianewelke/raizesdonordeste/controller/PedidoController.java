package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.swagger.*;
import com.arianewelke.raizesdonordeste.entity.CanalPedido;
import com.arianewelke.raizesdonordeste.entity.StatusPedido;
import com.arianewelke.raizesdonordeste.entity.UsuarioPerfil;
import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.PaginaResponse;
import com.arianewelke.raizesdonordeste.model.dto.PedidoCriacaoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PedidoResponse;
import com.arianewelke.raizesdonordeste.model.dto.StatusRequest;
import com.arianewelke.raizesdonordeste.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Pedidos", description = "Criação, consulta, avanço de status e cancelamento")
@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @Operation(summary = "Criar pedido",
            description = "Valida unidade e produtos, reserva o estoque por 15 minutos e registra o pedido aguardando pagamento. Perfis: Cliente, Atendente e Gerente.")
    @ApiResponse(responseCode = "201", description = "Pedido criado")
    @ApiResponse(responseCode = "409", description = "Estoque insuficiente ou produto indisponível",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErroResponse.class),
                    examples = @ExampleObject(value = ExemplosErro.ESTOQUE_INSUFICIENTE)))
    @Erro401
    @Erro403
    @Erro404
    @Erro422
    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','GERENTE')")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoCriacaoRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {

        PedidoResponse resposta = pedidoService.criar(
                request, Long.valueOf(jwt.getSubject())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @Operation(
            summary = "Listar pedidos",
            description = "Lista pedidos com filtros opcionais por canal, status e unidade. A paginação utiliza page e limit."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedidos listados com sucesso"),
    })
    @Erro401
    @Erro403
    @Erro422
    @GetMapping
    public PaginaResponse<PedidoResponse> listar(
            @Parameter(description = "Canal do pedido", example = "TOTEM")
            @RequestParam(required = false) CanalPedido canalPedido,

            @Parameter(description = "Status do pedido", example = "AGUARDANDO_PAGAMENTO")
            @RequestParam(required = false) StatusPedido status,

            @Parameter(description = "Identificador da unidade", example = "1")
            @RequestParam(required = false) Long unidadeId,

            @Parameter(description = "Número da página", example = "1")
            @RequestParam(defaultValue = "1") int page,

            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int limit,

            @AuthenticationPrincipal Jwt jwt) {

        return pedidoService.listar(
                canalPedido, status, unidadeId,
                Math.max(page, 1), Math.min(Math.max(limit, 1), 100),
                Long.valueOf(jwt.getSubject()), perfilDe(jwt)
        );
    }

    @Operation(
            summary = "Buscar pedido por ID",
            description = "Consulta os detalhes de um pedido. O acesso é validado conforme o perfil do usuário."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
    })
    @Erro401
    @Erro403
    @Erro404
    @GetMapping("/{id}")
    public PedidoResponse buscar(
            @Parameter(description = "Identificador do pedido", example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return pedidoService.buscarPorId(
                id, Long.valueOf(jwt.getSubject()), perfilDe(jwt)
        );
    }

    @Operation(summary = "Atualizar status do pedido",
            description = "Avança o pedido para o próximo status. Cozinha: Em preparo e Pronto. Atendente: Retirado. Gerente: todos.")
    @ApiResponse(responseCode = "200", description = "Status atualizado")
    @ApiResponse(responseCode = "409", description = "Transição inválida: só o próximo passo é permitido",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErroResponse.class),
                    examples = @ExampleObject(value = ExemplosErro.TRANSICAO_INVALIDA)))
    @Erro401
    @Erro403
    @Erro404
    @Erro422
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ATENDENTE','COZINHA','GERENTE')")
    public PedidoResponse avancarStatus(
            @Parameter(description = "Identificador do pedido", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return pedidoService.avancarStatus(
                id, request.status(), Long.valueOf(jwt.getSubject()), perfilDe(jwt)
        );
    }

    @Operation(
            summary = "Cancelar pedido",
            description = "description = \"Cancela o pedido enquanto ele ainda não entrou em preparo (AGUARDANDO_PAGAMENTO ou CONFIRMADO). Aguardando pagamento: libera a reserva. Confirmado: devolve os itens ao estoque e registra estorno simulado na auditoria. Perfis: Cliente (só os próprios pedidos), Atendente e Gerente.\""
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido cancelado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PedidoResponse.class),
                            examples = @ExampleObject(name = "PedidoCancelado", value = ExemplosPedido.CANCELADO))),
            @ApiResponse(responseCode = "409", description = "Pedido em um status que não permite cancelamento (EM_PREPARO, PRONTO, RETIRADO ou CANCELADO)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(value = ExemplosErro.CANCELAMENTO_INVALIDO))),
    })
    @Erro401
    @Erro403
    @Erro404
    @PostMapping("/{id}/cancelamento")
    @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','GERENTE')")
    public PedidoResponse cancelar(
            @Parameter(description = "Identificador do pedido", example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return pedidoService.cancelar(
                id, Long.valueOf(jwt.getSubject()), perfilDe(jwt)
        );
    }

    private UsuarioPerfil perfilDe(Jwt jwt) {
        return UsuarioPerfil.valueOf(jwt.getClaimAsString("perfil"));
    }
}
