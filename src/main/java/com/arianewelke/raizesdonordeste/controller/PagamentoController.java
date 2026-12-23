package com.arianewelke.raizesdonordeste.controller;

import com.arianewelke.raizesdonordeste.config.swagger.*;
import com.arianewelke.raizesdonordeste.exception.ErroResponse;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoRequest;
import com.arianewelke.raizesdonordeste.model.dto.PagamentoResponse;
import com.arianewelke.raizesdonordeste.service.PagamentoService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Pagamentos", description = "Solicitação de pagamento via gateway mock")
@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @Operation(summary = "Solicitar pagamento",
            description = "Envia o pedido ao gateway de pagamento (mock). Se aprovado, baixa o estoque e confirma o pedido. "
                    + "A chave de idempotência evita cobrança duplicada: repetir a mesma chave devolve o resultado já registrado. "
                    + "O campo opcional 'simulacao' (APROVAR, RECUSAR ou TIMEOUT) existe só para testes do mock. "
                    + "Perfis: Cliente, Atendente e Gerente (somente o dono do pedido).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pagamento aprovado; pedido confirmado"),
            @ApiResponse(responseCode = "409", description = "Pedido já pago, pedido cancelado ou chave de idempotência usada em outro pedido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(value = ExemplosErro.PAGAMENTO_JA_REALIZADO))),
            @ApiResponse(
                    responseCode = "422",
                    description = "Pagamento recusado pelo gateway mock",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(
                                    name = "Pagamento recusado",
                                    value = """
                {
                  "error": "PAGAMENTO_RECUSADO",
                  "message": "O pagamento foi recusado pelo gateway.",
                  "details": [],
                  "timestamp": "2026-12-16T12:00:00Z",
                  "path": "/pagamentos"
                }
                """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "504",
                    description = "Gateway de pagamento sem resposta",
                    content = @Content(
                            schema = @Schema(implementation = ErroResponse.class),
                            examples = @ExampleObject(
                                    name = "Timeout",
                                    value = """
                    {
                      "error": "GATEWAY_TIMEOUT",
                      "message": "O gateway não respondeu no tempo limite. Tente novamente com uma nova chave de idempotência.",
                      "details": [],
                      "timestamp": "2026-12-16T12:00:00Z",
                      "path": "/pagamentos"
                    }
                    """
                            )
                    )
            )
    })
    @Erro401
    @Erro403
    @Erro404
    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE','ATENDENTE','GERENTE')")
    public ResponseEntity<PagamentoResponse> pagar(@Valid @RequestBody PagamentoRequest request,
                                                   @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        PagamentoResponse resposta = pagamentoService.pagar(request, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}
